package com.aeswox.zqon.data

import kotlin.math.roundToInt

enum class SleepRestedFeeling(val label: String, val points: Int) {
    Refreshed("Refreshed", 25),
    Okay("Okay", 18),
    Tired("Tired", 9),
    Exhausted("Exhausted", 2),
}

enum class SleepWakeUps(val label: String, val points: Int) {
    None("None", 15),
    Once("Once", 11),
    Few("A few", 6),
    Restless("Restless", 1),
}

enum class SleepOnsetLatency(val label: String, val points: Int) {
    Quick("< 15m", 10),
    Normal("15–30m", 8),
    Slow("30–60m", 4),
    Struggled("60m+", 1),
}

data class SleepScoreEstimate(
    val score: Int,
    val ratingLabel: String,
    val summary: String,
)

fun computeSleepScore(
    durationMinutes: Int,
    targetMinutes: Int,
    bedtimeMinutesOfDay: Int,
    windDownMinutesOfDay: Int,
    feeling: SleepRestedFeeling,
    wakeUps: SleepWakeUps,
    onset: SleepOnsetLatency,
): SleepScoreEstimate {
    val safeTarget = targetMinutes.coerceIn(300, 660)
    val safeDuration = durationMinutes.coerceAtLeast(0)
    val ratio = safeDuration.toDouble() / safeTarget.toDouble()

    val durationPts = if (ratio >= 1.0) {
        val excessMin = (safeDuration - safeTarget).coerceAtLeast(0)
        val overPenalty = if (excessMin > 120) ((excessMin - 120) / 30).coerceAtMost(5) else 0
        45 - overPenalty
    } else {
        (45.0 * ratio * ratio).roundToInt().coerceIn(0, 45)
    }

    val targetBed = ((windDownMinutesOfDay % 1440) + 1440 + 30) % 1440
    val normalizedBed = ((bedtimeMinutesOfDay % 1440) + 1440) % 1440
    val diff = minOf(
        (normalizedBed - targetBed + 1440) % 1440,
        (targetBed - normalizedBed + 1440) % 1440,
    )
    val timingPts = when {
        diff <= 45 -> 5
        diff <= 90 -> 3
        diff <= 150 -> 1
        else -> 0
    }

    val score = (durationPts + feeling.points + wakeUps.points + onset.points + timingPts).coerceIn(20, 100)
    val ratingLabel = when {
        score >= 85 -> "Optimal"
        score >= 70 -> "Good"
        score >= 55 -> "Fair"
        else -> "Poor"
    }

    val durationPart = if (safeDuration >= safeTarget) {
        "Hit goal"
    } else {
        val shortMin = safeTarget - safeDuration
        val h = shortMin / 60
        val m = shortMin % 60
        val shortText = when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
        "$shortText short of goal"
    }

    val wakePart = when (wakeUps) {
        SleepWakeUps.None -> "Uninterrupted"
        SleepWakeUps.Once -> "1 wake-up"
        SleepWakeUps.Few -> "A few wake-ups"
        SleepWakeUps.Restless -> "Restless night"
    }

    return SleepScoreEstimate(
        score = score,
        ratingLabel = ratingLabel,
        summary = "$durationPart · $wakePart",
    )
}
