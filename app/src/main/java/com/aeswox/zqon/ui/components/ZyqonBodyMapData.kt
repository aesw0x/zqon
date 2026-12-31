package com.aeswox.zqon.ui.components

import android.content.Context
import android.graphics.RectF
import android.graphics.Region
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathParser
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WorkoutRoutine
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class ExerciseDuplicateCheck(
    val exactMatch: ExerciseDefinition? = null,
    val similarMatches: List<ExerciseDefinition> = emptyList(),
)

@Immutable
data class IndexedExercise(
    val exercise: ExerciseDefinition,
    val nameLower: String,
    val nameTokens: List<String>,
    val boundaryCompounds: Set<String>,
    val nameCanonical: String,
    val primaryMetaTokens: Set<String>,
    val allMetaTokens: Set<String>,
)

@Immutable
data class ExerciseSearchIndex(
    val entries: List<IndexedExercise>,
)

@Immutable
data class ExerciseSearchResult(
    val matches: List<ExerciseDefinition>,
    val closestMatches: List<ExerciseDefinition> = emptyList(),
    val crossFilterMatchCount: Int = 0,
)

@Immutable
data class ZyqonAnatomicalPath(
    val pathKey: String,
    val muscleId: Int,
    val muscleSlug: String,
    val composePath: Path,
    val bounds: RectF,
    val centerX: Float,
    val centerY: Float,
    val isBackHalf: Boolean,
    val hitRegion: Region,
)

@Immutable
data class ZyqonBodyGeometry(
    val gender: AthleteGender,
    val paths: List<ZyqonAnatomicalPath>,
    val frontBounds: RectF,
    val backBounds: RectF,
    val fullBounds: RectF,
)

object ZyqonBodyGeometryLoader {
    private val cache = ConcurrentHashMap<AthleteGender, ZyqonBodyGeometry>()

    fun cached(gender: AthleteGender): ZyqonBodyGeometry? = cache[gender]

    fun load(context: Context, gender: AthleteGender): ZyqonBodyGeometry {
        cache[gender]?.let { return it }

        val assetName = when (gender) {
            AthleteGender.Male -> "male_body_paths.json"
            AthleteGender.Female -> "female_body_paths.json"
        }

        val rawJson = context.assets.open(assetName).bufferedReader().use { it.readText() }
        val root = JSONObject(rawJson)
        val pathArray = root.getJSONArray("paths")

        val parsedRaw = mutableListOf<Triple<String, Pair<Int, String>, Path>>()
        val rectList = mutableListOf<RectF>()

        for (i in 0 until pathArray.length()) {
            val obj = pathArray.getJSONObject(i)
            val pathKey = obj.getString("pathKey")
            val muscleId = obj.getInt("muscleId")
            val slug = obj.getString("muscleSlug")
            val d = obj.getString("d")

            val composePath = PathParser().parsePathString(d).toPath().apply {
                fillType = PathFillType.EvenOdd
            }
            val bounds = RectF()
            composePath.asAndroidPath().computeBounds(bounds, true)

            parsedRaw.add(Triple(pathKey, muscleId to slug, composePath))
            rectList.add(bounds)
        }

        // Split front and back figures along X using the largest horizontal gap
        val sortedXs = rectList.map { it.centerX() }.sorted()
        var splitX = Float.POSITIVE_INFINITY
        var maxGap = 0f
        for (i in 1 until sortedXs.size) {
            val gap = sortedXs[i] - sortedXs[i - 1]
            if (gap > maxGap) {
                maxGap = gap
                splitX = (sortedXs[i] + sortedXs[i - 1]) / 2f
            }
        }

        var frontMaxX = Float.NEGATIVE_INFINITY
        var backMinX = Float.POSITIVE_INFINITY
        rectList.forEach { r ->
            if (r.centerX() <= splitX) {
                if (r.right > frontMaxX) frontMaxX = r.right
            } else {
                if (r.left < backMinX) backMinX = r.left
            }
        }
        val desiredGap = 28f
        val backShiftX = if (frontMaxX.isFinite() && backMinX.isFinite()) {
            val currentGap = backMinX - frontMaxX
            if (currentGap > desiredGap) -(currentGap - desiredGap) else 0f
        } else {
            0f
        }

        val paths = mutableListOf<ZyqonAnatomicalPath>()
        val frontBounds = RectF()
        val backBounds = RectF()
        val fullBounds = RectF()
        var hasFront = false
        var hasBack = false
        var hasFull = false

        parsedRaw.forEachIndexed { index, (pathKey, meta, composePath) ->
            val rawBounds = rectList[index]
            val isBack = rawBounds.centerX() > splitX

            if (isBack && backShiftX != 0f) {
                composePath.translate(Offset(backShiftX, 0f))
            }

            val bounds = RectF()
            composePath.asAndroidPath().computeBounds(bounds, true)

            val clip = Region(
                bounds.left.toInt() - 1,
                bounds.top.toInt() - 1,
                bounds.right.toInt() + 1,
                bounds.bottom.toInt() + 1,
            )
            val hitRegion = Region()
            hitRegion.setPath(composePath.asAndroidPath(), clip)

            paths.add(
                ZyqonAnatomicalPath(
                    pathKey = pathKey,
                    muscleId = meta.first,
                    muscleSlug = meta.second,
                    composePath = composePath,
                    bounds = bounds,
                    centerX = bounds.centerX(),
                    centerY = bounds.centerY(),
                    isBackHalf = isBack,
                    hitRegion = hitRegion,
                ),
            )

            if (!hasFull) {
                fullBounds.set(bounds)
                hasFull = true
            } else {
                fullBounds.union(bounds)
            }
            if (isBack) {
                if (!hasBack) {
                    backBounds.set(bounds)
                    hasBack = true
                } else {
                    backBounds.union(bounds)
                }
            } else {
                if (!hasFront) {
                    frontBounds.set(bounds)
                    hasFront = true
                } else {
                    frontBounds.union(bounds)
                }
            }
        }

        frontBounds.inset(-3f, -3f)
        backBounds.inset(-3f, -3f)
        fullBounds.inset(-3f, -3f)

        val geometry = ZyqonBodyGeometry(
            gender = gender,
            paths = paths,
            frontBounds = frontBounds,
            backBounds = backBounds,
            fullBounds = fullBounds,
        )
        cache[gender] = geometry
        return geometry
    }
}

@Immutable
enum class MuscleVolumeGroup(
    val id: String,
    val label: String,
    val shortLabel: String,
    val muscleIds: Set<Int>,
) {
    Chest(id = "chest", label = "Chest", shortLabel = "Chest", muscleIds = setOf(1, 2)),
    Back(id = "back", label = "Back", shortLabel = "Back", muscleIds = setOf(7, 15, 17)),
    ShouldersAndArms(
        id = "shoulders_arms",
        label = "Shoulders & Arms",
        shortLabel = "Arms & Delts",
        muscleIds = setOf(3, 4, 5, 6, 8, 9),
    ),
    Legs(id = "legs", label = "Legs", shortLabel = "Legs", muscleIds = setOf(12, 13, 14, 16)),
    Core(id = "core", label = "Core", shortLabel = "Core", muscleIds = setOf(10, 11)),
}

@Immutable
data class MuscleGroupPlanProgress(
    val group: MuscleVolumeGroup,
    val workedSets: Int,
    val plannedSets: Int,
    val percent: Int?,
) {
    val displayLabel: String
        get() = when {
            percent != null -> "$percent%"
            plannedSets == 0 && workedSets > 0 -> "$workedSets sets"
            else -> "—"
        }
}

object ZyqonMuscleCatalog {
    val nameById: Map<Int, String> = mapOf(
        0 to "Head",
        1 to "Lower chest",
        2 to "Upper chest",
        3 to "Triceps",
        4 to "Front delts",
        5 to "Side delts",
        6 to "Biceps",
        7 to "Lats",
        8 to "Rear delts",
        9 to "Forearms",
        10 to "Abs",
        11 to "Obliques",
        12 to "Hamstrings",
        13 to "Quadriceps",
        14 to "Glutes",
        15 to "Traps",
        16 to "Calves",
        17 to "Lower back",
    )

    /**
     * Female SVG merges upper/lower chest under id 1 and front/side delts under id 5.
     * Combine those values gracefully so both male and female maps light up accurately.
     */
    fun effectiveActivation(
        muscleId: Int,
        gender: AthleteGender,
        activations: Map<Int, Float>,
    ): Float {
        if (muscleId == 0) return 0f
        val direct = activations[muscleId] ?: 0f
        if (gender == AthleteGender.Male) return direct
        return when (muscleId) {
            1 -> maxOf(direct, activations[2] ?: 0f)
            5 -> maxOf(direct, activations[4] ?: 0f)
            else -> direct
        }
    }

    fun activationsFromTargets(targets: List<MuscleTargetProgress>): Map<Int, Float> {
        val result = mutableMapOf<Int, Float>()
        targets.forEach { target ->
            val ratio = (target.completedSets.toFloat() / target.targetSets.coerceAtLeast(1)).coerceIn(0f, 1f)
            if (ratio <= 0f) return@forEach
            val ids = when (target.id) {
                "chest" -> listOf(1, 2)
                "back" -> listOf(7, 15, 17)
                "shoulders" -> listOf(4, 5, 8, 15)
                "arms" -> listOf(3, 6, 9)
                "core" -> listOf(10, 11, 17)
                "legs_glutes" -> listOf(12, 13, 14, 16)
                else -> emptyList()
            }
            ids.forEach { id ->
                result[id] = maxOf(result[id] ?: 0f, ratio)
            }
        }
        return result
    }

    private fun primaryActivationsForExercise(exercise: ExerciseDefinition): Map<Int, Float> {
        val nameLower = exercise.name.lowercase()
        val primary = exercise.primaryMuscles.ifEmpty { exercise.muscles.take(1) }
        val result = mutableMapOf<Int, Float>()
        primary.forEach { muscle ->
            muscleWeightsForName(muscle, nameLower).forEach { (id, baseWeight) ->
                result[id] = maxOf(result[id] ?: 0f, baseWeight)
            }
        }
        return result
    }

    /**
     * Highlights the anatomical muscles worked during the current week, with intensity scaled
     * against the planned weekly volume from [weeklySplit] (falling back to [muscleTargets]).
     */
    fun weeklyPlanActivations(
        thisWeekLogs: List<CompletedWorkoutLog>,
        weeklySplit: List<WeeklySplitDay>,
        muscleTargets: List<MuscleTargetProgress>,
        exerciseLookup: (String) -> ExerciseDefinition?,
    ): Map<Int, Float> {
        if (thisWeekLogs.isEmpty()) return emptyMap()

        val plannedByMuscleId = mutableMapOf<Int, Float>()
        weeklySplit.forEach { day ->
            day.exercises.forEach { planned ->
                val plannedSets = if (planned.trackingMode == ExerciseTrackingMode.TimeBased) {
                    planned.rounds.coerceAtLeast(1)
                } else {
                    planned.sets.coerceAtLeast(1)
                }
                val def = exerciseLookup(planned.exerciseId) ?: return@forEach
                primaryActivationsForExercise(def).forEach { (id, weight) ->
                    plannedByMuscleId[id] = (plannedByMuscleId[id] ?: 0f) + plannedSets * weight
                }
            }
        }

        val targetSetsByMuscleId = mutableMapOf<Int, Int>()
        muscleTargets.forEach { target ->
            val ids = when (target.id) {
                "chest" -> listOf(1, 2)
                "back" -> listOf(7, 15, 17)
                "shoulders" -> listOf(4, 5, 8)
                "arms" -> listOf(3, 6, 9)
                "core" -> listOf(10, 11)
                "legs_glutes" -> listOf(12, 13, 14, 16)
                else -> emptyList()
            }
            ids.forEach { id ->
                targetSetsByMuscleId[id] = maxOf(targetSetsByMuscleId[id] ?: 0, target.targetSets)
            }
        }

        val workedByMuscleId = mutableMapOf<Int, Float>()
        thisWeekLogs.forEach { log ->
            if (log.exerciseSets.isNotEmpty()) {
                log.exerciseSets.forEach { (exId, setsDone) ->
                    if (setsDone <= 0) return@forEach
                    val def = exerciseLookup(exId) ?: return@forEach
                    primaryActivationsForExercise(def).forEach { (id, weight) ->
                        workedByMuscleId[id] = (workedByMuscleId[id] ?: 0f) + setsDone * weight
                    }
                }
            } else if (log.setsCompleted > 0) {
                val act = activationsFromMuscleNames(log.muscles)
                if (act.isNotEmpty()) {
                    val perGroup = log.setsCompleted.toFloat() / log.muscles.size.coerceAtLeast(1)
                    act.forEach { (id, weight) ->
                        workedByMuscleId[id] = (workedByMuscleId[id] ?: 0f) + perGroup * weight
                    }
                }
            }
        }

        if (workedByMuscleId.isEmpty()) return emptyMap()

        val result = mutableMapOf<Int, Float>()
        workedByMuscleId.forEach { (id, worked) ->
            if (worked > 0f) {
                val planned = (plannedByMuscleId[id]?.takeIf { it >= 1f })
                    ?: targetSetsByMuscleId[id]?.toFloat()?.coerceAtLeast(1f)
                    ?: 8f
                result[id] = (worked / planned).coerceIn(0.01f, 1f)
            }
        }
        return result
    }

    private fun groupsForMuscleIds(ids: Collection<Int>): Set<MuscleVolumeGroup> {
        if (ids.isEmpty()) return emptySet()
        return ids.mapNotNullTo(linkedSetOf()) { id ->
            MuscleVolumeGroup.entries.firstOrNull { id in it.muscleIds }
        }
    }

    /**
     * Computes weekly primary-set completion for each of the 5 disjoint [MuscleVolumeGroup]s
     * against the user's [weeklySplit] plan.
     */
    fun weeklyGroupPlanProgress(
        thisWeekLogs: List<CompletedWorkoutLog>,
        weeklySplit: List<WeeklySplitDay>,
        exerciseLookup: (String) -> ExerciseDefinition?,
    ): Map<MuscleVolumeGroup, MuscleGroupPlanProgress> {
        val plannedSets = MuscleVolumeGroup.entries.associateWith { 0 }.toMutableMap()
        val workedSets = MuscleVolumeGroup.entries.associateWith { 0 }.toMutableMap()

        weeklySplit.forEach { day ->
            day.exercises.forEach { planned ->
                val sets = if (planned.trackingMode == ExerciseTrackingMode.TimeBased) {
                    planned.rounds.coerceAtLeast(1)
                } else {
                    planned.sets.coerceAtLeast(1)
                }
                val def = exerciseLookup(planned.exerciseId) ?: return@forEach
                val primary = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
                val nameLower = def.name.lowercase()
                val muscleIds = primary.flatMap { m -> muscleWeightsForName(m, nameLower).map { it.first } }
                groupsForMuscleIds(muscleIds).forEach { group ->
                    plannedSets[group] = (plannedSets[group] ?: 0) + sets
                }
            }
        }

        thisWeekLogs.forEach { log ->
            if (log.exerciseSets.isNotEmpty()) {
                log.exerciseSets.forEach { (exId, setsDone) ->
                    if (setsDone <= 0) return@forEach
                    val def = exerciseLookup(exId) ?: return@forEach
                    val primary = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
                    val nameLower = def.name.lowercase()
                    val muscleIds = primary.flatMap { m -> muscleWeightsForName(m, nameLower).map { it.first } }
                    groupsForMuscleIds(muscleIds).forEach { group ->
                        workedSets[group] = (workedSets[group] ?: 0) + setsDone
                    }
                }
            } else if (log.setsCompleted > 0) {
                val muscleIds = log.muscles.flatMap { m -> muscleWeightsForName(m).map { it.first } }
                val groups = groupsForMuscleIds(muscleIds)
                if (groups.isNotEmpty()) {
                    val perGroup = (log.setsCompleted.toFloat() / groups.size).roundToInt().coerceAtLeast(1)
                    groups.forEach { group ->
                        workedSets[group] = (workedSets[group] ?: 0) + perGroup
                    }
                }
            }
        }

        return MuscleVolumeGroup.entries.associateWith { group ->
            val worked = workedSets[group] ?: 0
            val planned = plannedSets[group] ?: 0
            val percent = if (planned > 0) {
                ((worked.toFloat() / planned) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                null
            }
            MuscleGroupPlanProgress(
                group = group,
                workedSets = worked,
                plannedSets = planned,
                percent = percent,
            )
        }
    }

    val muscleGroupFilters: List<String> = listOf(
        "All",
        "Chest",
        "Back",
        "Shoulders",
        "Arms",
        "Core",
        "Legs & Glutes",
        "Bookmarked",
    )

    private fun muscleWeightsForName(
        rawName: String,
        exerciseNameLower: String = "",
    ): List<Pair<Int, Float>> {
        return when (rawName.trim().lowercase()) {
            "chest" -> when {
                "incline" in exerciseNameLower -> listOf(2 to 1.0f, 1 to 0.55f)
                "decline" in exerciseNameLower || "dip" in exerciseNameLower -> listOf(1 to 1.0f, 2 to 0.55f)
                else -> listOf(1 to 0.95f, 2 to 0.90f)
            }
            "lower chest" -> listOf(1 to 1.0f)
            "upper chest" -> listOf(2 to 1.0f)
            "shoulders" -> when {
                "rear" in exerciseNameLower || "reverse" in exerciseNameLower || "face pull" in exerciseNameLower ->
                    listOf(8 to 1.0f, 5 to 0.50f)
                "lateral" in exerciseNameLower || "side" in exerciseNameLower ->
                    listOf(5 to 1.0f, 4 to 0.45f)
                else -> listOf(4 to 0.95f, 5 to 0.85f, 8 to 0.40f)
            }
            "front delts" -> listOf(4 to 1.0f)
            "side delts" -> listOf(5 to 1.0f)
            "rear delts" -> listOf(8 to 1.0f)
            "abdominals", "core", "abs" -> listOf(10 to 1.0f, 11 to 0.65f)
            "obliques" -> listOf(11 to 1.0f, 10 to 0.45f)
            "abductors" -> listOf(14 to 0.90f, 13 to 0.40f)
            "adductors" -> listOf(13 to 0.85f, 12 to 0.45f)
            "biceps" -> listOf(6 to 1.0f)
            "triceps" -> listOf(3 to 1.0f)
            "forearms" -> listOf(9 to 1.0f)
            "arms" -> listOf(3 to 0.95f, 6 to 0.95f, 9 to 0.60f)
            "calves" -> listOf(16 to 1.0f)
            "glutes" -> listOf(14 to 1.0f)
            "hamstrings" -> listOf(12 to 1.0f)
            "quadriceps", "quads" -> listOf(13 to 1.0f)
            "lats" -> listOf(7 to 1.0f)
            "middle back" -> listOf(7 to 0.90f, 15 to 0.75f, 8 to 0.45f)
            "lower back" -> listOf(17 to 1.0f)
            "upper back" -> listOf(7 to 0.90f, 15 to 0.90f, 8 to 0.60f)
            "back" -> listOf(7 to 1.0f, 15 to 0.80f, 17 to 0.70f)
            "traps" -> listOf(15 to 1.0f)
            "neck" -> listOf(15 to 0.75f)
            "hips", "hip flexors" -> listOf(13 to 0.80f, 14 to 0.75f, 10 to 0.55f)
            "full body" -> listOf(2 to 0.85f, 4 to 0.80f, 7 to 0.85f, 10 to 0.75f, 13 to 0.90f, 14 to 0.85f)
            else -> emptyList()
        }
    }

    fun activationsFromMuscleNames(muscles: List<String>): Map<Int, Float> {
        if (muscles.isEmpty()) return emptyMap()
        val result = mutableMapOf<Int, Float>()
        muscles.forEachIndexed { index, raw ->
            val scale = if (index == 0) 1.0f else 0.75f
            muscleWeightsForName(raw).forEach { (id, baseWeight) ->
                result[id] = maxOf(result[id] ?: 0f, baseWeight * scale)
            }
        }
        return result
    }

    fun activationsForExercise(exercise: ExerciseDefinition): Map<Int, Float> {
        val nameLower = exercise.name.lowercase()
        val primary = exercise.primaryMuscles.ifEmpty { exercise.muscles.take(1) }
        val secondary = exercise.secondaryMuscles.ifEmpty { exercise.muscles.drop(1) }
        val result = mutableMapOf<Int, Float>()

        primary.forEach { muscle ->
            muscleWeightsForName(muscle, nameLower).forEach { (id, baseWeight) ->
                result[id] = maxOf(result[id] ?: 0f, baseWeight)
            }
        }
        secondary.forEach { muscle ->
            muscleWeightsForName(muscle, nameLower).forEach { (id, baseWeight) ->
                result[id] = maxOf(result[id] ?: 0f, (baseWeight * 0.55f).coerceIn(0.25f, 0.70f))
            }
        }
        return result
    }

    fun activationsForRoutine(
        routine: WorkoutRoutine,
        exerciseLookup: (String) -> ExerciseDefinition?,
    ): Map<Int, Float> {
        val result = mutableMapOf<Int, Float>()
        routine.exercises.forEach { planned ->
            val def = exerciseLookup(planned.exerciseId)
            val act = if (def != null) {
                activationsForExercise(def)
            } else {
                emptyMap()
            }
            act.forEach { (id, weight) ->
                result[id] = maxOf(result[id] ?: 0f, weight)
            }
        }
        return if (result.isNotEmpty()) result else activationsFromMuscleNames(routine.muscles)
    }

    fun musclesForRoutine(
        routine: WorkoutRoutine,
        exerciseLookup: (String) -> ExerciseDefinition?,
    ): Pair<List<String>, List<String>> {
        val primaryCounts = linkedMapOf<String, Int>()
        val secondaryCounts = linkedMapOf<String, Int>()

        routine.exercises.forEach { planned ->
            val def = exerciseLookup(planned.exerciseId) ?: return@forEach
            val pList = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
            val sList = def.secondaryMuscles.ifEmpty { def.muscles.drop(1) }
            pList.forEach { m -> primaryCounts[m] = (primaryCounts[m] ?: 0) + 1 }
            sList.forEach { m -> secondaryCounts[m] = (secondaryCounts[m] ?: 0) + 1 }
        }

        if (primaryCounts.isEmpty()) {
            val fallbackPrimary = routine.muscles.ifEmpty { listOf("Full Body") }
            return fallbackPrimary to emptyList()
        }

        val orderedPrimary = primaryCounts.entries
            .sortedByDescending { it.value }
            .map { it.key }
        val primarySet = orderedPrimary.map { it.lowercase() }.toSet()
        val orderedSecondary = secondaryCounts.entries
            .filter { it.key.lowercase() !in primarySet }
            .sortedByDescending { it.value }
            .map { it.key }

        return orderedPrimary to orderedSecondary
    }

    fun preferredPoseForMuscles(muscles: List<String>): AthletePose {
        val primary = muscles.firstOrNull()?.trim()?.lowercase() ?: return AthletePose.Front
        return when (primary) {
            "back", "upper back", "middle back", "lower back", "hamstrings", "glutes",
            "lats", "traps", "rear delts", "calves", "triceps", "abductors", "neck",
            -> AthletePose.Back
            else -> AthletePose.Front
        }
    }

    fun matchesMuscleGroupFilter(exercise: ExerciseDefinition, filter: String): Boolean {
        if (filter == "All") return true
        if (filter == "Custom") return exercise.isCustom
        if (filter == "Bookmarked") return exercise.bookmarked
        val allLower = (exercise.primaryMuscles + exercise.secondaryMuscles + exercise.muscles)
            .map { it.trim().lowercase() }
        return when (filter) {
            "Chest" -> allLower.any { "chest" in it }
            "Back" -> allLower.any { it in setOf("back", "lats", "middle back", "lower back", "upper back", "traps", "neck") }
            "Shoulders" -> allLower.any { "shoulder" in it || "delt" in it }
            "Arms" -> allLower.any { it in setOf("biceps", "triceps", "forearms", "arms") }
            "Shoulders & Arms" -> allLower.any {
                "shoulder" in it || "delt" in it || it in setOf("biceps", "triceps", "forearms", "arms")
            }
            "Core" -> allLower.any { it in setOf("abdominals", "core", "abs", "obliques") }
            "Legs & Glutes" -> allLower.any {
                it in setOf("quadriceps", "quads", "hamstrings", "glutes", "calves", "abductors", "adductors", "hips", "hip flexors")
            }
            else -> true
        }
    }

    fun orderedFiltersFor(library: List<ExerciseDefinition>): List<String> {
        val hasCustom = library.any { it.isCustom }
        val hasBookmarked = library.any { it.bookmarked }
        return buildList {
            add("All")
            if (hasCustom) add("Custom")
            if (hasBookmarked) add("Bookmarked")
            addAll(muscleGroupFilters.filterNot { it == "All" || it == "Custom" || it == "Bookmarked" })
        }
    }

    private val nonAlnumRegex = Regex("[^a-z0-9]+")
    private val shortPluralExceptions = setOf("gas", "bus", "his", "has", "was", "yes", "its")
    private val queryStopWords = setOf(
        "for", "with", "the", "a", "an", "of", "and", "at", "my", "to",
        "exercise", "exercises", "workout", "workouts", "movement", "movements",
    )

    private val backMuscleNames = setOf("back", "lats", "middle back", "lower back", "upper back", "traps", "neck")
    private val armMuscleNames = setOf("biceps", "triceps", "forearms", "arms")
    private val coreMuscleNames = setOf("abdominals", "abs", "core", "obliques")
    private val legMuscleNames = setOf(
        "quadriceps", "quads", "hamstrings", "glutes", "calves",
        "abductors", "adductors", "hips", "hip flexors",
    )

    private data class PhraseSynonymRule(
        val phrase: String,
        val alternatives: List<List<String>>,
    )

    private val phraseSynonymRules = listOf(
        PhraseSynonymRule(
            phrase = "ohp",
            alternatives = listOf(
                listOf("overhead", "press"),
                listOf("shoulder", "press"),
                listOf("military", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "overhead press",
            alternatives = listOf(
                listOf("overhead", "press"),
                listOf("shoulder", "press"),
                listOf("military", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "military press",
            alternatives = listOf(
                listOf("military", "press"),
                listOf("shoulder", "press"),
                listOf("overhead", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "rdl",
            alternatives = listOf(listOf("romanian", "deadlift")),
        ),
        PhraseSynonymRule(
            phrase = "romanian deadlift",
            alternatives = listOf(listOf("romanian", "deadlift")),
        ),
        PhraseSynonymRule(
            phrase = "skull crusher",
            alternatives = listOf(
                listOf("skull", "crusher"),
                listOf("skullcrusher"),
                listOf("lying", "tricep", "extension"),
                listOf("lying", "tricep", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "skullcrushers",
            alternatives = listOf(
                listOf("skullcrusher"),
                listOf("skull", "crusher"),
                listOf("lying", "tricep", "extension"),
                listOf("lying", "tricep", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "skullcrusher",
            alternatives = listOf(
                listOf("skullcrusher"),
                listOf("skull", "crusher"),
                listOf("lying", "tricep", "extension"),
                listOf("lying", "tricep", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "skull crushers",
            alternatives = listOf(
                listOf("skull", "crusher"),
                listOf("skullcrusher"),
                listOf("lying", "tricep", "extension"),
                listOf("lying", "tricep", "press"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "hip thrust",
            alternatives = listOf(
                listOf("hip", "thrust"),
                listOf("glute", "bridge"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "hip thrusts",
            alternatives = listOf(
                listOf("hip", "thrust"),
                listOf("glute", "bridge"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "glute bridge",
            alternatives = listOf(
                listOf("glute", "bridge"),
                listOf("hip", "thrust"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "glute bridges",
            alternatives = listOf(
                listOf("glute", "bridge"),
                listOf("hip", "thrust"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "pec deck",
            alternatives = listOf(
                listOf("butterfly", "chest"),
                listOf("chest", "fly"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "leg curl",
            alternatives = listOf(
                listOf("leg", "curl"),
                listOf("hamstring", "curl"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "leg curls",
            alternatives = listOf(
                listOf("leg", "curl"),
                listOf("hamstring", "curl"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "leg extension",
            alternatives = listOf(
                listOf("leg", "extension"),
                listOf("quad", "extension"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "leg extensions",
            alternatives = listOf(
                listOf("leg", "extension"),
                listOf("quad", "extension"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "sit up",
            alternatives = listOf(
                listOf("sit", "up"),
                listOf("situp"),
                listOf("crunch"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "sit ups",
            alternatives = listOf(
                listOf("sit", "up"),
                listOf("situp"),
                listOf("crunch"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "situp",
            alternatives = listOf(
                listOf("situp"),
                listOf("sit", "up"),
                listOf("crunch"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "situps",
            alternatives = listOf(
                listOf("situp"),
                listOf("sit", "up"),
                listOf("crunch"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "lat pulldown",
            alternatives = listOf(
                listOf("lat", "pulldown"),
                listOf("pull", "down", "lat"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "lat pull down",
            alternatives = listOf(
                listOf("lat", "pulldown"),
                listOf("pull", "down", "lat"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "tricep pushdown",
            alternatives = listOf(
                listOf("tricep", "pushdown"),
                listOf("tricep", "pressdown"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "triceps pushdown",
            alternatives = listOf(
                listOf("tricep", "pushdown"),
                listOf("tricep", "pressdown"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "tricep pressdown",
            alternatives = listOf(
                listOf("tricep", "pushdown"),
                listOf("tricep", "pressdown"),
            ),
        ),
        PhraseSynonymRule(
            phrase = "triceps pressdown",
            alternatives = listOf(
                listOf("tricep", "pushdown"),
                listOf("tricep", "pressdown"),
            ),
        ),
    )

    private fun stemToken(raw: String): String {
        val w = raw.trim().lowercase()
        return when {
            w == "calves" -> "calf"
            w == "flyes" || w == "flies" -> "fly"
            w.length > 5 && w.endsWith("flyes") -> w.dropLast(2)
            w.length > 4 && w.endsWith("ies") -> w.dropLast(3) + "y"
            w.length > 4 && (
                w.endsWith("ches") || w.endsWith("shes") ||
                    w.endsWith("xes") || w.endsWith("zes") || w.endsWith("sses")
                ) -> w.dropLast(2)
            w.length >= 3 && w.endsWith("s") &&
                !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is") &&
                w !in shortPluralExceptions -> w.dropLast(1)
            else -> w
        }
    }

    fun canonicalExerciseKey(text: String): String {
        val joined = text.trim()
            .lowercase()
            .split(nonAlnumRegex)
            .filter { it.isNotEmpty() }
            .joinToString(separator = "") { stemToken(it) }
        return stemToken(joined)
    }

    private fun expandSearchAliases(token: String): List<String> = when (token) {
        "dumbell" -> listOf("dumbbell")
        "pressdown" -> listOf("pressdown", "pushdown")
        "pushdown" -> listOf("pushdown", "pressdown")
        "db" -> listOf("db", "dumbbell")
        "bb" -> listOf("bb", "barbell")
        "kb" -> listOf("kb", "kettlebell")
        "bw" -> listOf("bw", "bodyweight")
        "home" -> listOf("home", "bodyweight")
        "bi" -> listOf("bi", "bicep")
        "tri" -> listOf("tri", "tricep")
        "ab" -> listOf("ab", "abdominal", "core")
        "quad" -> listOf("quad", "quadricep")
        "ham" -> listOf("ham", "hamstring")
        "delt" -> listOf("delt", "shoulder")
        "pec" -> listOf("pec", "chest")
        else -> listOf(token)
    }

    private fun tier3SynonymsFor(token: String): List<String> = when (token) {
        "pullup" -> listOf("chinup")
        "chinup" -> listOf("pullup")
        else -> emptyList()
    }

    private fun addMuscleGroupTags(target: MutableSet<String>, rawMuscle: String) {
        val m = rawMuscle.trim().lowercase()
        when {
            "chest" in m -> target.addAll(listOf("chest", "pec", "upper", "push"))
            m in backMuscleNames -> target.addAll(listOf("back", "upper", "pull"))
            "shoulder" in m || "delt" in m -> target.addAll(listOf("shoulder", "delt", "upper", "push"))
            m in armMuscleNames -> {
                target.addAll(listOf("arm", "upper"))
                if (m == "biceps") target.add("bi")
                if (m == "triceps") target.add("tri")
            }
            m in coreMuscleNames -> target.addAll(listOf("core", "ab", "abdominal"))
            m in legMuscleNames -> {
                target.addAll(listOf("leg", "lower"))
                if (m == "quadriceps" || m == "quads") target.add("quad")
                if (m == "hamstrings") target.add("ham")
                if (m == "calves") target.add("calf")
            }
        }
    }

    private fun addEquipmentTags(target: MutableSet<String>, equipment: String) {
        when (equipment.trim().lowercase()) {
            "bodyweight" -> target.addAll(listOf("bodyweight", "bw", "home", "calisthenic"))
            "dumbbells" -> target.addAll(listOf("dumbbell", "db"))
            "barbell" -> target.addAll(listOf("barbell", "bb"))
            "kettlebells" -> target.addAll(listOf("kettlebell", "kb"))
            "bands" -> target.addAll(listOf("band", "resistance"))
            "cable" -> target.addAll(listOf("cable", "pulley"))
        }
    }

    private fun tokenizeStemmed(text: String): List<String> =
        text.lowercase()
            .split(nonAlnumRegex)
            .filter { it.isNotEmpty() }
            .map { stemToken(it) }

    fun buildSearchIndex(library: List<ExerciseDefinition>): ExerciseSearchIndex {
        val entries = library.map { ex ->
            val nameLower = ex.name.lowercase()
            val nameTokens = tokenizeStemmed(nameLower)
            val nameCanonical = canonicalExerciseKey(ex.name)
            val boundaryCompounds = buildSet {
                if (nameCanonical.isNotEmpty()) add(nameCanonical)
                val maxSpan = if (nameTokens.size <= 6) 4 else 3
                for (start in nameTokens.indices) {
                    val sb = StringBuilder(nameTokens[start])
                    for (end in (start + 1) until minOf(nameTokens.size, start + maxSpan)) {
                        sb.append(nameTokens[end])
                        val joined = sb.toString()
                        add(joined)
                        add(stemToken(joined))
                    }
                }
            }

            val primaryMeta = linkedSetOf<String>()
            ex.primaryMuscles.forEach { muscle ->
                primaryMeta.addAll(tokenizeStemmed(muscle))
                addMuscleGroupTags(primaryMeta, muscle)
            }
            primaryMeta.addAll(tokenizeStemmed(ex.equipment))
            addEquipmentTags(primaryMeta, ex.equipment)
            primaryMeta.addAll(tokenizeStemmed(ex.category))

            val allMeta = LinkedHashSet(primaryMeta)
            (ex.secondaryMuscles + ex.muscles).forEach { muscle ->
                allMeta.addAll(tokenizeStemmed(muscle))
                addMuscleGroupTags(allMeta, muscle)
            }

            IndexedExercise(
                exercise = ex,
                nameLower = nameLower,
                nameTokens = nameTokens,
                boundaryCompounds = boundaryCompounds,
                nameCanonical = nameCanonical,
                primaryMetaTokens = primaryMeta,
                allMetaTokens = allMeta,
            )
        }
        return ExerciseSearchIndex(entries)
    }

    private fun phraseAlternativesFor(spaceNorm: String): List<List<String>> {
        if (spaceNorm.isEmpty()) return emptyList()
        val results = mutableListOf<List<String>>()
        for (rule in phraseSynonymRules) {
            val phrase = rule.phrase
            val matched = spaceNorm == phrase ||
                spaceNorm.startsWith("$phrase ") ||
                spaceNorm.endsWith(" $phrase") ||
                spaceNorm.contains(" $phrase ")
            if (matched) {
                val remainder = (" $spaceNorm ")
                    .replace(" $phrase ", " ")
                    .trim()
                val remainderTokens = if (remainder.isEmpty()) {
                    emptyList()
                } else {
                    remainder.split(' ').filter { it.isNotEmpty() && it !in queryStopWords }.map { stemToken(it) }
                }
                rule.alternatives.forEach { alt ->
                    results.add((remainderTokens + alt).distinct())
                }
            }
        }
        return results
    }

    private fun damerauLevenshteinAtMost(a: String, b: String, maxDist: Int): Int {
        if (a == b) return 0
        if (abs(a.length - b.length) > maxDist) return maxDist + 1
        val m = a.length
        val n = b.length
        if (m == 0) return if (n <= maxDist) n else maxDist + 1
        if (n == 0) return if (m <= maxDist) m else maxDist + 1

        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var value = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost,
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    value = minOf(value, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = value
                if (value < rowMin) rowMin = value
            }
            if (rowMin > maxDist) return maxDist + 1
        }
        return dp[m][n]
    }

    private data class ScoredEntry(
        val entry: IndexedExercise,
        val tier: Int,
        val isExactCanonical: Boolean,
        val isPriority: Boolean,
    )

    private fun matchesWordBoundary(token: String, entry: IndexedExercise): Boolean =
        entry.nameTokens.any { it.startsWith(token) } ||
            (token.length >= 4 && entry.boundaryCompounds.any { it.startsWith(token) })

    private fun matchesTokenInSet(token: String, tokenSet: Set<String>): Boolean =
        if (token.length <= 2) token in tokenSet else tokenSet.any { it.startsWith(token) }

    fun searchExercisesSmart(
        index: ExerciseSearchIndex,
        query: String,
        muscleFilter: String,
        priorityExerciseIds: Set<String> = emptySet(),
    ): ExerciseSearchResult {
        val rawLower = query.trimStart().lowercase()
        val qLower = query.trim().lowercase()
        val groupFiltered = if (muscleFilter == "All") {
            index.entries
        } else {
            index.entries.filter { matchesMuscleGroupFilter(it.exercise, muscleFilter) }
        }
        if (qLower.isEmpty()) {
            return ExerciseSearchResult(matches = groupFiltered.map { it.exercise })
        }

        val endsWithSeparator = rawLower.isNotEmpty() && !rawLower.last().isLetterOrDigit()
        val preReplaced = qLower
            .replace(nonAlnumRegex, " ")
            .trim()
            .replace("no equipment", "bodyweight")
            .replace("at home", "bodyweight")
            .replace("upper body", "upper")
            .replace("lower body", "lower")
            .trim()
        val rawTokens = preReplaced.split(' ').filter { it.isNotEmpty() }
        val filteredRawTokens = if (rawTokens.size > 1) {
            rawTokens.filterIndexed { idx, tok ->
                val isTrailingActive = idx == rawTokens.lastIndex && !endsWithSeparator
                isTrailingActive || tok !in queryStopWords
            }.ifEmpty { rawTokens }
        } else {
            rawTokens
        }
        val effectiveTokens = filteredRawTokens.map { stemToken(it) }.filter { it.isNotEmpty() }
        val qCanonical = canonicalExerciseKey(filteredRawTokens.joinToString(" "))
        val expandedTokenGroups = effectiveTokens.map { expandSearchAliases(it) }
        val phraseAlternatives = phraseAlternativesFor(preReplaced)
        val hasSingleTokenSynonyms = effectiveTokens.any { tier3SynonymsFor(it).isNotEmpty() }
        val synonymGroups = if (hasSingleTokenSynonyms) {
            effectiveTokens.map { t -> expandSearchAliases(t) + tier3SynonymsFor(t) }
        } else {
            emptyList()
        }

        fun scoreEntry(entry: IndexedExercise): ScoredEntry? {
            val isExactCanonical = entry.nameCanonical == qCanonical
            val tier = when {
                isExactCanonical ||
                    entry.nameLower.startsWith(qLower) ||
                    (qCanonical.length >= 2 && entry.nameCanonical.startsWith(qCanonical)) -> 0

                qCanonical.isNotEmpty() && (
                    entry.nameTokens.any { it == qCanonical || it.startsWith(qCanonical) } ||
                        (qCanonical.length >= 4 && entry.boundaryCompounds.any { it == qCanonical || it.startsWith(qCanonical) })
                    ) -> 1

                expandedTokenGroups.isNotEmpty() && expandedTokenGroups.all { group ->
                    group.any { alias -> matchesWordBoundary(alias, entry) }
                } -> 2

                (
                    expandedTokenGroups.isNotEmpty() && expandedTokenGroups.all { group ->
                        group.any { alias ->
                            matchesWordBoundary(alias, entry) || matchesTokenInSet(alias, entry.primaryMetaTokens)
                        }
                    }
                    ) || phraseAlternatives.any { altTokens ->
                    altTokens.isNotEmpty() && altTokens.all { t ->
                        matchesWordBoundary(t, entry) || matchesTokenInSet(t, entry.primaryMetaTokens)
                    }
                } || (
                    synonymGroups.isNotEmpty() && synonymGroups.all { group ->
                        group.any { alias -> matchesWordBoundary(alias, entry) }
                    }
                    ) -> 3

                expandedTokenGroups.isNotEmpty() && expandedTokenGroups.all { group ->
                    group.any { alias ->
                        matchesWordBoundary(alias, entry) || matchesTokenInSet(alias, entry.allMetaTokens)
                    }
                } -> 4

                qCanonical.length >= 4 && (
                    run {
                        val maxD = if (qCanonical.length >= 7) 2 else 1
                        damerauLevenshteinAtMost(qCanonical, entry.nameCanonical, maxD) <= maxD ||
                            entry.boundaryCompounds.any { c -> damerauLevenshteinAtMost(qCanonical, c, maxD) <= maxD }
                    } || (
                        effectiveTokens.isNotEmpty() && effectiveTokens.all { t ->
                            if (t.length < 4) {
                                matchesWordBoundary(t, entry) || matchesTokenInSet(t, entry.primaryMetaTokens)
                            } else {
                                val maxD = if (t.length >= 7) 2 else 1
                                matchesWordBoundary(t, entry) || entry.nameTokens.any { nt ->
                                    damerauLevenshteinAtMost(t, nt, maxD) <= maxD
                                }
                            }
                        }
                        )
                    ) -> 5

                else -> null
            }
            return tier?.let {
                ScoredEntry(
                    entry = entry,
                    tier = it,
                    isExactCanonical = isExactCanonical,
                    isPriority = entry.exercise.id in priorityExerciseIds,
                )
            }
        }

        val matches = groupFiltered
            .mapNotNull(::scoreEntry)
            .sortedWith(
                compareBy<ScoredEntry>(
                    { it.tier },
                    { if (it.tier == 0 && it.isExactCanonical) 0 else 1 },
                    { if (it.isPriority) 0 else 1 },
                    { it.entry.exercise.name.length },
                    { it.entry.nameLower },
                ),
            )
            .map { it.entry.exercise }

        if (matches.isNotEmpty()) {
            return ExerciseSearchResult(matches = matches)
        }

        val crossFilterCount = if (muscleFilter != "All") {
            index.entries.count { scoreEntry(it) != null }
        } else {
            0
        }

        val closestMatches = if (effectiveTokens.size >= 2) {
            val minRequired = ((effectiveTokens.size + 1) / 2).coerceAtLeast(1)
            groupFiltered
                .mapNotNull { entry ->
                    var matchedCount = 0
                    var nameHits = 0
                    var primaryHits = 0
                    var validShortHit = true
                    expandedTokenGroups.forEach { group ->
                        val hitName = group.any { alias -> matchesWordBoundary(alias, entry) }
                        val hitPrimary = group.any { alias -> matchesTokenInSet(alias, entry.primaryMetaTokens) }
                        val hitAll = hitName || hitPrimary || group.any { alias -> matchesTokenInSet(alias, entry.allMetaTokens) }
                        if (hitAll) {
                            matchedCount++
                            if (hitName) nameHits++
                            if (hitPrimary) primaryHits++
                            if (effectiveTokens.size == 2 && group.all { it.length < 3 }) {
                                validShortHit = false
                            }
                        }
                    }
                    if (matchedCount >= minRequired && (nameHits > 0 || primaryHits > 0) && validShortHit) {
                        Triple(entry, matchedCount, nameHits)
                    } else {
                        null
                    }
                }
                .sortedWith(
                    compareByDescending<Triple<IndexedExercise, Int, Int>> { it.second }
                        .thenByDescending { it.third }
                        .thenBy { if (it.first.exercise.id in priorityExerciseIds) 0 else 1 }
                        .thenBy { it.first.exercise.name.length }
                        .thenBy { it.first.nameLower },
                )
                .take(6)
                .map { it.first.exercise }
        } else {
            emptyList()
        }

        return ExerciseSearchResult(
            matches = emptyList(),
            closestMatches = closestMatches,
            crossFilterMatchCount = crossFilterCount,
        )
    }

    fun searchExercises(
        library: List<ExerciseDefinition>,
        query: String,
        muscleFilter: String,
    ): List<ExerciseDefinition> =
        searchExercisesSmart(buildSearchIndex(library), query, muscleFilter).matches

    fun findDuplicateExercises(
        library: List<ExerciseDefinition>,
        name: String,
    ): ExerciseDuplicateCheck {
        val qCanonical = canonicalExerciseKey(name)
        if (qCanonical.length < 2) return ExerciseDuplicateCheck()

        val exact = library.firstOrNull { canonicalExerciseKey(it.name) == qCanonical }
        val qTokens = name.trim()
            .lowercase()
            .split(nonAlnumRegex)
            .filter { it.length >= 2 }
            .map { stemToken(it) }
            .toSet()

        val similar = library
            .asSequence()
            .filter { ex -> ex.id != exact?.id }
            .mapNotNull { ex ->
                val exCanonical = canonicalExerciseKey(ex.name)
                if (exCanonical.length < 2) return@mapNotNull null
                val score = when {
                    qCanonical.length >= 4 && (exCanonical.contains(qCanonical) || qCanonical.contains(exCanonical)) -> 0
                    qCanonical.length >= 5 && run {
                        val maxD = if (qCanonical.length >= 8) 2 else 1
                        damerauLevenshteinAtMost(qCanonical, exCanonical, maxD) <= maxD
                    } -> 1
                    qTokens.size >= 2 && qTokens.all { qt -> exCanonical.contains(qt) } -> 2
                    else -> null
                }
                score?.let { ex to it }
            }
            .sortedWith(
                compareBy<Pair<ExerciseDefinition, Int>>(
                    { it.second },
                    { it.first.name.length },
                    { it.first.name.lowercase() },
                ),
            )
            .take(3)
            .map { it.first }
            .toList()

        return ExerciseDuplicateCheck(
            exactMatch = exact,
            similarMatches = similar,
        )
    }

    fun mapToRoutineTargetMuscles(
        exercises: List<PlannedExercise>,
        library: List<ExerciseDefinition>,
    ): List<String> {
        if (exercises.isEmpty()) return listOf("Chest", "Core")
        val byId = library.associateBy { it.id }
        val mapped = linkedSetOf<String>()
        exercises.forEach { planned ->
            val def = byId[planned.exerciseId] ?: return@forEach
            val source = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
            source.forEach { raw ->
                when (raw.trim().lowercase()) {
                    "chest", "upper chest", "lower chest" -> mapped.add("Chest")
                    "back", "lats", "middle back", "lower back", "upper back", "traps", "neck" -> mapped.add("Back")
                    "shoulders", "front delts", "side delts", "rear delts" -> mapped.add("Shoulders")
                    "quadriceps", "quads", "calves" -> mapped.add("Quads")
                    "glutes", "abductors", "adductors" -> mapped.add("Glutes")
                    "hamstrings" -> mapped.add("Hamstrings")
                    "abdominals", "abs", "core", "obliques" -> mapped.add("Core")
                    "triceps" -> mapped.add("Triceps")
                    "biceps", "forearms" -> mapped.add("Biceps")
                }
            }
        }
        return if (mapped.isNotEmpty()) mapped.toList() else listOf("Core")
    }
}

@Immutable
data class BodyMapFocusZoom(
    val scale: Float = 1f,
    val centerNormY: Float = 0.5f,
) {
    val isZoomable: Boolean get() = scale > 1.05f
}

fun computeBodyMapFocusZoom(
    geometry: ZyqonBodyGeometry?,
    pose: AthletePose,
    activations: Map<Int, Float>,
): BodyMapFocusZoom {
    if (geometry == null || activations.isEmpty()) return BodyMapFocusZoom()
    val poseBounds = if (pose == AthletePose.Front) geometry.frontBounds else geometry.backBounds
    if (poseBounds.height() <= 0f) return BodyMapFocusZoom()
    val isBack = pose == AthletePose.Back
    val posePaths = geometry.paths.filter { it.isBackHalf == isBack }
    val primaryPaths = posePaths.filter { (activations[it.muscleId] ?: 0f) >= 0.45f }
    val activePaths = primaryPaths.ifEmpty {
        posePaths.filter { (activations[it.muscleId] ?: 0f) > 0.05f }
    }
    if (activePaths.isEmpty()) return BodyMapFocusZoom()

    val minY = activePaths.minOf { it.bounds.top }
    val maxY = activePaths.maxOf { it.bounds.bottom }
    val normTop = ((minY - poseBounds.top) / poseBounds.height()).coerceIn(0f, 1f)
    val normBottom = ((maxY - poseBounds.top) / poseBounds.height()).coerceIn(0f, 1f)
    val span = (normBottom - normTop).coerceAtLeast(0.08f)
    if (span >= 0.62f) return BodyMapFocusZoom(scale = 1f, centerNormY = 0.5f)
    val centerNormY = ((normTop + normBottom) * 0.5f).coerceIn(0.12f, 0.88f)
    return BodyMapFocusZoom(
        scale = (0.36f / span).coerceIn(1.16f, 1.32f),
        centerNormY = centerNormY,
    )
}
