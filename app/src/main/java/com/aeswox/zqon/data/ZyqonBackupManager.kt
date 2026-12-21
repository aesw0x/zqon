package com.aeswox.zqon.data

import org.json.JSONObject
import java.time.Instant

/**
 * Builds and parses full JSON backups as well as workout and nutrition CSV exports.
 */
object ZyqonBackupManager {

    fun buildBackupDocument(store: ZyqonAppStore): String {
        val stateJson = JSONObject(store.exportRawStateJson())
        return JSONObject().apply {
            put("app", "zqon")
            put("schemaVersion", 2)
            put("exportedAt", Instant.now().toString())
            put("state", stateJson)
        }.toString(2)
    }

    fun restoreBackupDocument(store: ZyqonAppStore, content: String): Result<String> = runCatching {
        val root = JSONObject(content.trim())
        val stateObj = root.optJSONObject("state") ?: root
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
            sb.append(if (log.totalVolumeKg > 0.0) "%.1f".format(log.totalVolumeKg) else "").append(',')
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
            sb.append("%.2f".format(entry.servings)).append(',')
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

    private fun csvCell(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
