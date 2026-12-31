package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.ui.components.MuscleVolumeGroup
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

@Immutable
data class MuscleGroupRecovery(
    val group: MuscleVolumeGroup,
    val recoveryPercent: Int,
    val statusLabel: String,
    val setsLast72h: Int,
    val recoveryWindowHours: Int,
)

@Immutable
data class MuscleRecoverySnapshot(
    val fatigueByMuscleId: Map<Int, Float>,
    val groupRecovery: Map<MuscleVolumeGroup, MuscleGroupRecovery>,
    val freshestGroup: MuscleVolumeGroup?,
)

private fun recoveryWindowHoursForGroup(group: MuscleVolumeGroup): Int = when (group) {
    MuscleVolumeGroup.Legs,
    MuscleVolumeGroup.Back,
    -> 72
    MuscleVolumeGroup.Chest -> 48
    MuscleVolumeGroup.ShouldersAndArms,
    MuscleVolumeGroup.Core,
    -> 36
}

private fun muscleGroupForId(muscleId: Int): MuscleVolumeGroup? =
    MuscleVolumeGroup.entries.firstOrNull { muscleId in it.muscleIds }

fun computeMuscleRecovery(
    history: List<CompletedWorkoutLog>,
    exerciseLookup: (String) -> ExerciseDefinition?,
    today: LocalDate = LocalDate.now(),
    ageYears: Int = 26,
    sleepScore: Int? = null,
    proteinAdherenceRatio: Float? = null,
): MuscleRecoverySnapshot {
    val ageMult = if (ageYears > 35) 1f + ((ageYears - 35) * 0.008f).coerceAtMost(0.25f) else 1f
    val sleepMult = when {
        sleepScore == null -> 1f
        sleepScore < 60 -> 1.15f
        sleepScore < 75 -> 1.05f
        sleepScore >= 85 -> 0.92f
        else -> 1f
    }
    val proteinMult = when {
        proteinAdherenceRatio == null -> 1f
        proteinAdherenceRatio < 0.70f -> 1.08f
        proteinAdherenceRatio >= 0.95f -> 0.95f
        else -> 1f
    }
    val recoveryWindowMultiplier = (ageMult * sleepMult * proteinMult).coerceIn(0.85f, 1.35f)
    fun adjustedWindowHours(group: MuscleVolumeGroup): Int =
        (recoveryWindowHoursForGroup(group) * recoveryWindowMultiplier).roundToInt().coerceIn(24, 96)
    // Accumulate weighted sets per (muscleId, daysAgo) for daysAgo in 0..3
    val setsByMuscleAndDay = mutableMapOf<Int, FloatArray>()
    fun addSets(muscleId: Int, daysAgo: Int, amount: Float) {
        if (muscleId !in 1..17 || daysAgo !in 0..3 || amount <= 0f) return
        val arr = setsByMuscleAndDay.getOrPut(muscleId) { FloatArray(4) }
        arr[daysAgo] += amount
    }

    history.forEach { log ->
        val logDate = runCatching { LocalDate.parse(log.dateIso) }.getOrNull() ?: return@forEach
        val daysAgo = ChronoUnit.DAYS.between(logDate, today).toInt()
        if (daysAgo !in 0..3) return@forEach

        if (log.exerciseSets.isNotEmpty()) {
            log.exerciseSets.forEach { (exerciseId, rawSets) ->
                if (rawSets <= 0) return@forEach
                val def = exerciseLookup(exerciseId)
                if (def != null) {
                    val acts = ZyqonMuscleCatalog.activationsForExercise(def)
                    acts.forEach { (muscleId, weight) ->
                        addSets(muscleId, daysAgo, rawSets * weight)
                    }
                }
            }
        } else {
            if (log.setsCompleted <= 0) return@forEach
            val fallbackSets = log.setsCompleted.toFloat()
            val acts = ZyqonMuscleCatalog.activationsFromMuscleNames(log.muscles)
            acts.forEach { (muscleId, weight) ->
                addSets(muscleId, daysAgo, fallbackSets * weight)
            }
        }
    }

    val fatigueByMuscleId = mutableMapOf<Int, Float>()
    for (muscleId in 1..17) {
        val group = muscleGroupForId(muscleId)
        val windowHours = (group?.let(::adjustedWindowHours) ?: (48f * recoveryWindowMultiplier).roundToInt().coerceIn(24, 96)).toFloat()
        val daySets = setsByMuscleAndDay[muscleId]
        var totalFatigue = 0f
        if (daySets != null) {
            for (daysAgo in 0..3) {
                val sets = daySets[daysAgo]
                if (sets <= 0f) continue
                val elapsedHours = daysAgo * 24f
                val decay = (1f - elapsedHours / windowHours).coerceIn(0f, 1f)
                val dayFatigue = (sets / 6f).coerceIn(0f, 1f) * decay
                totalFatigue += dayFatigue
            }
        }
        fatigueByMuscleId[muscleId] = totalFatigue.coerceIn(0f, 1f)
    }

    val groupRecovery = MuscleVolumeGroup.entries.associateWith { group ->
        val windowHours = adjustedWindowHours(group)
        val avgFatigue = if (group.muscleIds.isEmpty()) {
            0f
        } else {
            group.muscleIds.map { fatigueByMuscleId[it] ?: 0f }.average().toFloat()
        }
        val recoveryPercent = ((1f - avgFatigue) * 100f).roundToInt().coerceIn(0, 100)
        val statusLabel = when {
            recoveryPercent >= 85 -> "Fresh"
            recoveryPercent >= 55 -> "Recovering"
            else -> "Fatigued"
        }
        val setsLast72h = group.muscleIds.maxOfOrNull { id ->
            val arr = setsByMuscleAndDay[id]
            if (arr != null) (arr[0] + arr[1] + arr[2]).roundToInt() else 0
        } ?: 0
        MuscleGroupRecovery(
            group = group,
            recoveryPercent = recoveryPercent,
            statusLabel = statusLabel,
            setsLast72h = setsLast72h,
            recoveryWindowHours = windowHours,
        )
    }

    val freshestGroup = groupRecovery.values
        .maxByOrNull { it.recoveryPercent }
        ?.group

    return MuscleRecoverySnapshot(
        fatigueByMuscleId = fatigueByMuscleId,
        groupRecovery = groupRecovery,
        freshestGroup = freshestGroup,
    )
}
