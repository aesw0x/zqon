package com.aeswox.zqon.data

import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.time.Instant
import java.util.Locale

/**
 * Builds, validates, and parses full JSON backups as well as workout and nutrition CSV exports.
 */
object ZyqonBackupManager {

    const val CURRENT_SCHEMA_VERSION = 2
    const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

    internal val RecognizedStateKeys = setOf(
        "preferences",
        "routines",
        "weeklySplit",
        "history",
        "userName",
        "foodGoals",
        "foodEntries",
        "muscleTargets",
        "exercisePbs",
        "exerciseNotes",
        "exerciseHistory",
        "bodyMeasurements",
        "savedMeals",
    )

    private val ArrayStateKeys = listOf(
        "routines",
        "weeklySplit",
        "history",
        "muscleTargets",
        "foodEntries",
        "waterEntries",
        "weightHistory",
        "bodyMeasurements",
        "savedMeals",
    )

    private val ObjectStateKeys = listOf(
        "preferences",
        "foodGoals",
        "sleep",
        "steps",
        "meditation",
        "exercisePbs",
        "exerciseNotes",
        "exerciseHistory",
        "cardioFitness",
    )

    class BackupValidationException(message: String) : IllegalArgumentException(message)

    fun buildBackupDocument(store: ZyqonAppStore): String {
        val stateJson = JSONObject(store.exportRawStateJson())
        return JSONObject().apply {
            put("app", "zqon")
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("exportedAt", Instant.now().toString())
            put("state", stateJson)
        }.toString(2)
    }

    internal fun preValidateBackupText(rawContent: String): Result<String> {
        val clean = rawContent.removePrefix("\uFEFF").trim()
        return when {
            clean.isEmpty() -> Result.failure(BackupValidationException("Backup file is empty."))
            clean.length > MAX_BACKUP_BYTES -> Result.failure(BackupValidationException("Backup file is too large."))
            !clean.startsWith('{') || !clean.endsWith('}') -> {
                Result.failure(BackupValidationException("Invalid zqon backup file."))
            }
            else -> Result.success(clean)
        }
    }

    fun readBoundedBackupText(input: InputStream): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            total += read
            if (total > MAX_BACKUP_BYTES) {
                throw BackupValidationException("Backup file is too large.")
            }
            output.write(buffer, 0, read)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    internal fun validateBackupMetadataAndKeys(
        presentKeys: Set<String>,
        appTag: String?,
        schemaVersion: Int?,
        hasExplicitStateKey: Boolean,
        stateIsObject: Boolean,
        arrayFieldsValid: Boolean,
        prefsObjectValid: Boolean,
    ): Result<Unit> {
        if (appTag != null && !appTag.equals("zqon", ignoreCase = true)) {
            return Result.failure(BackupValidationException("This file is not a zqon backup."))
        }
        if (schemaVersion != null) {
            when {
                schemaVersion <= 0 -> {
                    return Result.failure(BackupValidationException("Backup data format is corrupted."))
                }
                schemaVersion > CURRENT_SCHEMA_VERSION -> {
                    return Result.failure(BackupValidationException("This backup requires a newer version of zqon."))
                }
            }
        }
        if (hasExplicitStateKey && !stateIsObject) {
            return Result.failure(BackupValidationException("Backup state payload is missing or corrupted."))
        }
        if (!arrayFieldsValid || !prefsObjectValid) {
            return Result.failure(BackupValidationException("Backup data format is corrupted."))
        }
        val recognizedCount = presentKeys.count { it in RecognizedStateKeys }
        if (recognizedCount < 2) {
            return Result.failure(BackupValidationException("File does not contain valid zqon backup data."))
        }
        return Result.success(Unit)
    }

    internal fun validateStateJsonObject(
        stateObj: JSONObject,
        appTag: String? = null,
        schemaVersion: Int? = null,
        hasExplicitStateKey: Boolean = false,
    ): Result<Unit> {
        val presentKeys = buildSet {
            val iter = stateObj.keys()
            while (iter.hasNext()) {
                add(iter.next())
            }
        }
        val arrayFieldsValid = ArrayStateKeys.all { key ->
            !stateObj.has(key) || stateObj.isNull(key) || stateObj.optJSONArray(key) != null
        }
        val objectsValid = ObjectStateKeys.all { key ->
            !stateObj.has(key) || stateObj.isNull(key) || stateObj.optJSONObject(key) != null
        }
        return validateBackupMetadataAndKeys(
            presentKeys = presentKeys,
            appTag = appTag,
            schemaVersion = schemaVersion,
            hasExplicitStateKey = hasExplicitStateKey,
            stateIsObject = true,
            arrayFieldsValid = arrayFieldsValid,
            prefsObjectValid = objectsValid,
        )
    }

    internal fun formatRestoreSummary(state: ZyqonAppState): String = buildString {
        append("Restored ${state.history.size} workouts & ${state.routines.size} routines")
        if (state.food.savedMeals.isNotEmpty()) {
            append(", ${state.food.savedMeals.size} saved meals")
        }
        if (state.bodyMeasurements.isNotEmpty()) {
            append(", ${state.bodyMeasurements.size} tape logs")
        }
    }

    fun restoreBackupDocument(store: ZyqonAppStore, content: String): Result<String> = runCatching {
        val clean = preValidateBackupText(content).getOrThrow()
        val root = try {
            JSONObject(clean)
        } catch (_: JSONException) {
            throw BackupValidationException("Invalid zqon backup file.")
        }
        val appTag = if (root.has("app")) root.optString("app", "") else null
        val schemaVersion = if (root.has("schemaVersion")) root.optInt("schemaVersion", -1) else null
        val hasExplicitStateKey = root.has("state")
        val stateObj = if (hasExplicitStateKey) root.optJSONObject("state") else root
        if (stateObj == null) {
            validateBackupMetadataAndKeys(
                presentKeys = emptySet(),
                appTag = appTag,
                schemaVersion = schemaVersion,
                hasExplicitStateKey = true,
                stateIsObject = false,
                arrayFieldsValid = false,
                prefsObjectValid = false,
            ).getOrThrow()
            throw BackupValidationException("Backup state payload is missing or corrupted.")
        }
        validateStateJsonObject(
            stateObj = stateObj,
            appTag = appTag,
            schemaVersion = schemaVersion,
            hasExplicitStateKey = hasExplicitStateKey,
        ).getOrThrow()
        store.importRawStateJson(stateObj.toString()).getOrThrow()
    }

    fun buildWorkoutsCsv(state: ZyqonAppState): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Day,Title,Category,Duration (min),Sets,Volume (kg),Calories,Mood,Muscles")
        state.history.forEach { log ->
            sb.append(csvCell(log.dateIso)).append(',')
            sb.append(csvCell(log.dayBadge)).append(',')
            sb.append(csvCell(log.title)).append(',')
            sb.append(csvCell(log.category.name)).append(',')
            sb.append(log.durationMinutes).append(',')
            sb.append(log.setsCompleted).append(',')
            sb.append(if (log.totalVolumeKg > 0.0) "%.1f".format(Locale.US, log.totalVolumeKg) else "").append(',')
            sb.append(log.calories).append(',')
            sb.append(csvCell(log.mood?.label.orEmpty())).append(',')
            sb.append(csvCell(log.muscles.joinToString(" | ")))
            sb.appendLine()
        }
        return sb.toString()
    }

    fun buildNutritionCsv(state: ZyqonAppState): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Meal,Food,Servings,Serving Label,Grams,Calories,Protein (g),Carbs (g),Fat (g)")
        state.food.entries.forEach { entry ->
            sb.append(csvCell(entry.dateIso)).append(',')
            sb.append(csvCell(entry.mealType.label)).append(',')
            sb.append(csvCell(entry.name)).append(',')
            sb.append("%.2f".format(Locale.US, entry.servings)).append(',')
            sb.append(csvCell(entry.servingLabel)).append(',')
            sb.append(entry.gramsLogged?.toString() ?: "").append(',')
            sb.append(entry.calories).append(',')
            sb.append(entry.proteinG).append(',')
            sb.append(entry.carbsG).append(',')
            sb.append(entry.fatG)
            sb.appendLine()
        }
        return sb.toString()
    }

    internal fun csvCell(raw: String): String {
        val sanitized = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        val escaped = sanitized.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
