package com.aeswox.zqon.data

import android.content.Context
import org.json.JSONArray
import java.util.concurrent.atomic.AtomicReference

/**
 * Loads the bundled offline exercise catalog (887 exercises from free-exercise-db)
 * as the single source of truth for all exercises in zqon.
 */
object ZyqonExerciseCatalogLoader {
    private val cachedCatalog = AtomicReference<List<ExerciseDefinition>?>(null)

    fun load(context: Context): List<ExerciseDefinition> {
        cachedCatalog.get()?.let { return it }

        val seenIds = HashSet<String>(1024)
        val seenNames = HashSet<String>(1024)

        val loaded = runCatching {
            val raw = context.assets.open("exercise_catalog.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty()) continue
                    if (!seenIds.add(id.lowercase()) || !seenNames.add(normalizeName(name))) continue

                    val primary = decodeStringArray(obj.optJSONArray("primaryMuscles"))
                    val secondary = decodeStringArray(obj.optJSONArray("secondaryMuscles"))
                    val combinedMuscles = (primary + secondary).distinct().ifEmpty { listOf("Full Body") }
                    val cues = decodeStringArray(obj.optJSONArray("formCues")).ifEmpty {
                        listOf("Maintain controlled posture, steady breathing, and full range of motion.")
                    }

                    val mode = if (obj.optString("trackingMode") == ExerciseTrackingMode.TimeBased.name) {
                        ExerciseTrackingMode.TimeBased
                    } else {
                        ExerciseTrackingMode.SetsReps
                    }

                    add(
                        ExerciseDefinition(
                            id = id,
                            name = name,
                            category = obj.optString("category", "Strength"),
                            muscles = combinedMuscles,
                            equipment = obj.optString("equipment", "Bodyweight"),
                            pbWeightKg = 0.0,
                            pbReps = 0,
                            pbDate = "—",
                            formCues = cues,
                            primaryMuscles = primary.ifEmpty { combinedMuscles.take(1) },
                            secondaryMuscles = secondary,
                            difficulty = obj.optString("level", "Intermediate"),
                            defaultTrackingMode = mode,
                            defaultSetsOrRounds = 3,
                            defaultRepsOrSeconds = if (mode == ExerciseTrackingMode.TimeBased) 45 else 12,
                            defaultWeightKg = 0.0,
                            defaultRestSeconds = if (mode == ExerciseTrackingMode.TimeBased) 20 else 60,
                            iconKey = obj.optString("iconKey", "fitness_center"),
                            bookmarked = false,
                        ),
                    )
                }
            }
        }.getOrElse { emptyList() }

        cachedCatalog.compareAndSet(null, loaded)
        return cachedCatalog.get() ?: loaded
    }

    private fun decodeStringArray(arr: JSONArray?): List<String> {
        if (arr == null || arr.length() == 0) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    private fun normalizeName(name: String): String =
        name.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
}
