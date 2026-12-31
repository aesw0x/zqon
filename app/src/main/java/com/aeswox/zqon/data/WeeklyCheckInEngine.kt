package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.ui.components.AthleteGender
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val KG_TO_LB_CHECKIN = 2.2046226

@Immutable
data class WeeklyCheckInSummary(
    val current7DayAvgKg: Double?,
    val previous7DayAvgKg: Double?,
    val weeklyWeightDeltaKg: Double?,
    val recentWeighInCount: Int,
    val proteinDaysHit: Int,
    val foodDaysLogged: Int,
    val workoutsThisWeek: Int,
    val weeklyWorkoutGoal: Int,
    val headline: String,
    val detail: String,
    val suggestedCalorieGoal: Int?,
    val suggestedCarbsGoalG: Int?,
    val actionLabel: String?,
    val trendPointsKg: List<Pair<String, Double>>,
    val estimatedGoalDateLabel: String? = null,
    val goalReached: Boolean = false,
    val suggestedNextPhase: TrainingPhase? = null,
)

fun computeWeeklyCheckIn(
    state: ZyqonAppState,
    today: LocalDate = state.currentDate,
): WeeklyCheckInSummary {
    val labelFmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    val currentStart = today.minusDays(6)
    val prevStart = today.minusDays(13)
    val prevEnd = today.minusDays(7)

    val parsedWeights = state.weightHistory.mapNotNull { entry ->
        val date = runCatching { LocalDate.parse(entry.dateIso) }.getOrNull() ?: return@mapNotNull null
        if (date.isAfter(today) || date.isBefore(prevStart)) return@mapNotNull null
        date to entry.weightKg
    }.sortedBy { it.first }

    val currentWeights = parsedWeights.filter { !it.first.isBefore(currentStart) }
    val prevWeights = parsedWeights.filter { !it.first.isBefore(prevStart) && !it.first.isAfter(prevEnd) }

    val currentAvg = currentWeights.takeIf { it.isNotEmpty() }?.map { it.second }?.average()
    val prevAvg = prevWeights.takeIf { it.isNotEmpty() }?.map { it.second }?.average()
    val deltaKg = if (currentAvg != null && prevAvg != null) currentAvg - prevAvg else null

    val trendPointsKg = parsedWeights.map { (date, kg) ->
        date.format(labelFmt) to kg
    }

    val foodByDay = state.food.entries.mapNotNull { entry ->
        val date = runCatching { LocalDate.parse(entry.dateIso) }.getOrNull() ?: return@mapNotNull null
        if (date.isAfter(today) || date.isBefore(currentStart)) return@mapNotNull null
        date to entry
    }.groupBy({ it.first }, { it.second })

    val foodDaysLogged = foodByDay.count { (_, entries) -> entries.sumOf { it.calories } > 0 }
    val proteinThreshold = (state.food.proteinGoalG * 0.90).roundToInt()
    val proteinDaysHit = foodByDay.count { (_, entries) ->
        entries.sumOf { it.proteinG } >= proteinThreshold
    }

    val workoutsThisWeek = state.thisWeekWorkoutsCount
    val weeklyGoal = state.preferences.weeklyGoal.coerceAtLeast(1)
    val useMetric = state.preferences.useMetricUnits
    val unitLabel = if (useMetric) "kg" else "lb"

    fun fmtWeight(kg: Double): String {
        val valNum = if (useMetric) kg else kg * KG_TO_LB_CHECKIN
        val rounded = (valNum * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) "${rounded.toInt()} $unitLabel" else "$rounded $unitLabel"
    }

    fun fmtSignedDelta(kgDelta: Double): String {
        val valNum = if (useMetric) kgDelta else kgDelta * KG_TO_LB_CHECKIN
        val rounded = (valNum * 10.0).roundToInt() / 10.0
        val sign = when {
            rounded > 0.0 -> "+"
            rounded < 0.0 -> "−"
            else -> ""
        }
        return "$sign${abs(rounded)} $unitLabel/wk"
    }

    val currentCalGoal = state.food.calorieGoal
    val calorieFloor = if (state.preferences.athleteGender == AthleteGender.Female) 1400 else 1600
    val calorieCeiling = 6000
    val isFatLoss = state.preferences.trainingPhase == TrainingPhase.Cut
    val isLeanGain = state.preferences.trainingPhase == TrainingPhase.Build

    var headline: String
    var detail: String
    var suggestedCal: Int? = null
    var actionLabel: String? = null

    if (currentWeights.size < 2 || prevAvg == null || deltaKg == null) {
        headline = if (currentAvg != null) {
            "7-day average is ${fmtWeight(currentAvg)}"
        } else {
            "Log a few weigh-ins to unlock trend advice"
        }
        detail = "Daily weigh-ins smooth out water-weight swings. Add at least 2 logs this week and 1 from last week for calorie adjustments."
    } else {
        val deltaLabel = fmtSignedDelta(deltaKg)
        val proteinNote = if (foodDaysLogged > 0) {
            "Protein hit $proteinDaysHit/$foodDaysLogged logged days."
        } else {
            "Log meals for sharper calorie guidance."
        }
        val pace = state.preferences.goalPace
        val bw = state.bodyWeightKg.coerceIn(40.0, 160.0)
        val maxSafeLossKg = when (pace) {
            GoalPace.Gentle -> -(bw * 0.008).coerceIn(0.45, 0.70)
            GoalPace.Steady -> -(bw * 0.0115).coerceIn(0.75, 1.00)
            GoalPace.Focused -> -(bw * 0.014).coerceIn(0.95, 1.25)
        }
        val minExpectedLossKg = when (pace) {
            GoalPace.Gentle -> -0.10
            GoalPace.Steady -> -0.15
            GoalPace.Focused -> -0.30
        }
        val minExpectedGainKg = when (pace) {
            GoalPace.Gentle -> 0.05
            GoalPace.Steady -> 0.10
            GoalPace.Focused -> 0.20
        }
        val maxExpectedGainKg = when (pace) {
            GoalPace.Gentle -> 0.30
            GoalPace.Steady -> 0.50
            GoalPace.Focused -> 0.65
        }
        when {
            isFatLoss -> when {
                deltaKg <= maxSafeLossKg -> {
                    headline = "Dropping quickly ($deltaLabel)"
                    val next = (currentCalGoal + 100).coerceIn(calorieFloor, calorieCeiling)
                    if (next > currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Ease deficit to ${formatCommaNumber(next)} kcal"
                        detail = "Faster than your ${pace.label} pace — easing helps protect muscle and energy. $proteinNote"
                    } else {
                        detail = "You're already at the upper calorie limit (${formatCommaNumber(calorieCeiling)} kcal). $proteinNote"
                    }
                }
                deltaKg in maxSafeLossKg..minExpectedLossKg -> {
                    headline = "Fat loss is right on track ($deltaLabel)"
                    detail = "Matches your ${pace.label} pace at ${formatCommaNumber(currentCalGoal)} kcal. $proteinNote"
                }
                foodDaysLogged >= 4 -> {
                    headline = "Weight plateaued ($deltaLabel)"
                    val next = (currentCalGoal - 100).coerceIn(calorieFloor, calorieCeiling)
                    if (next < currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Trim to ${formatCommaNumber(next)} kcal"
                        detail = "Trend stayed below your ${pace.label} pace across $foodDaysLogged tracked days. $proteinNote"
                    } else {
                        detail = "You're already at the safe calorie floor (${formatCommaNumber(calorieFloor)} kcal). Try adding daily steps instead. $proteinNote"
                    }
                }
                else -> {
                    headline = "Holding steady ($deltaLabel)"
                    detail = "Log at least 4 days of meals this week before trimming calories. $proteinNote"
                }
            }
            isLeanGain -> when {
                deltaKg >= maxExpectedGainKg -> {
                    headline = "Gaining faster than planned ($deltaLabel)"
                    val next = (currentCalGoal - 100).coerceIn(calorieFloor, calorieCeiling)
                    if (next < currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Trim surplus to ${formatCommaNumber(next)} kcal"
                        detail = "Faster than your ${pace.label} pace — slowing slightly keeps gains leaner. $proteinNote"
                    } else {
                        detail = "You're already at the safe calorie floor (${formatCommaNumber(calorieFloor)} kcal). $proteinNote"
                    }
                }
                deltaKg in minExpectedGainKg..maxExpectedGainKg -> {
                    headline = "Lean gain is right on track ($deltaLabel)"
                    detail = "Matches your ${pace.label} pace at ${formatCommaNumber(currentCalGoal)} kcal. $proteinNote"
                }
                foodDaysLogged >= 4 -> {
                    headline = "Gain stalled ($deltaLabel)"
                    val next = (currentCalGoal + 150).coerceIn(calorieFloor, calorieCeiling)
                    if (next > currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Raise to ${formatCommaNumber(next)} kcal"
                        detail = "Trend stayed below your ${pace.label} pace across $foodDaysLogged tracked days. $proteinNote"
                    } else {
                        detail = "You're already at the upper calorie limit (${formatCommaNumber(calorieCeiling)} kcal). $proteinNote"
                    }
                }
                else -> {
                    headline = "Holding steady ($deltaLabel)"
                    detail = "Log at least 4 days of meals this week before raising calories. $proteinNote"
                }
            }
            else -> when {
                deltaKg < -0.25 && foodDaysLogged >= 4 -> {
                    headline = "Trending down ($deltaLabel)"
                    val next = (currentCalGoal + 100).coerceIn(calorieFloor, calorieCeiling)
                    if (next > currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Raise to ${formatCommaNumber(next)} kcal"
                        detail = "Small bump to hold maintenance weight. $proteinNote"
                    } else {
                        detail = "You're already at the upper calorie limit (${formatCommaNumber(calorieCeiling)} kcal). $proteinNote"
                    }
                }
                deltaKg > 0.25 && foodDaysLogged >= 4 -> {
                    headline = "Trending up ($deltaLabel)"
                    val next = (currentCalGoal - 100).coerceIn(calorieFloor, calorieCeiling)
                    if (next < currentCalGoal) {
                        suggestedCal = next
                        actionLabel = "Trim to ${formatCommaNumber(next)} kcal"
                        detail = "Small trim to hold maintenance weight. $proteinNote"
                    } else {
                        detail = "You're already at the safe calorie floor (${formatCommaNumber(calorieFloor)} kcal). $proteinNote"
                    }
                }
                else -> {
                    headline = "Holding steady ($deltaLabel)"
                    detail = "Maintenance calories at ${formatCommaNumber(currentCalGoal)} kcal look solid. $proteinNote"
                }
            }
        }
    }

    if (suggestedCal != null && abs(suggestedCal - currentCalGoal) < 50) {
        suggestedCal = null
        actionLabel = null
    }

    val lastCheckInDate = state.preferences.lastCalorieCheckInDateIso
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val daysSinceCheckIn = lastCheckInDate?.let { java.time.temporal.ChronoUnit.DAYS.between(it, today).toInt() }
    if (suggestedCal != null && daysSinceCheckIn != null && daysSinceCheckIn in 0..6) {
        suggestedCal = null
        actionLabel = null
        val whenLabel = when (daysSinceCheckIn) {
            0 -> "today"
            1 -> "yesterday"
            else -> "$daysSinceCheckIn days ago"
        }
        detail = "Calories were adjusted $whenLabel — give it a full week to see the trend."
    }

    val suggestedCarbs = suggestedCal?.let { nextCal ->
        (state.food.carbsGoalG + (nextCal - currentCalGoal) / 4).coerceIn(20, 700)
    }

    val cutGoalReached = currentAvg != null &&
        prevAvg != null &&
        state.preferences.trainingPhase == TrainingPhase.Cut &&
        currentAvg <= state.targetWeightKg + 0.35 &&
        state.weightHistory.any { it.weightKg > state.targetWeightKg + 0.35 }
    val buildGoalReached = currentAvg != null &&
        prevAvg != null &&
        state.preferences.trainingPhase == TrainingPhase.Build &&
        currentAvg >= state.targetWeightKg - 0.35 &&
        state.weightHistory.any { it.weightKg < state.targetWeightKg - 0.35 }
    val goalReached = cutGoalReached || buildGoalReached
    val suggestedNextPhase = if (goalReached) TrainingPhase.Maintain else null

    if (goalReached) {
        headline = "Target weight reached (${fmtWeight(currentAvg!!)})"
        detail = "Your 7-day average hit ${fmtWeight(state.targetWeightKg)}. Switch to Maintenance to lock in your progress."
        suggestedCal = null
        actionLabel = null
    }

    val estimatedGoalDateLabel = if (goalReached) {
        null
    } else {
        val refWeight = currentAvg ?: state.bodyWeightKg
        val remainingKg = state.targetWeightKg - refWeight
        if (abs(remainingKg) < 0.5) {
            null
        } else {
            val movingRightWay = deltaKg != null && (
                (remainingKg < 0 && deltaKg <= -0.10) ||
                    (remainingKg > 0 && deltaKg >= 0.10)
                )
            val rateKgPerWk = if (movingRightWay) {
                abs(deltaKg)
            } else {
                state.preferences.goalPace.kgPerWeek.coerceAtLeast(0.15)
            }
            val rateSource = if (movingRightWay) {
                "at current trend"
            } else {
                "at ${state.preferences.goalPace.label} pace"
            }
            val weeks = ceil(abs(remainingKg) / rateKgPerWk).toInt().coerceIn(1, 104)
            val etaDate = today.plusWeeks(weeks.toLong())
            val etaFmt = if (weeks > 36) {
                DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)
            } else {
                DateTimeFormatter.ofPattern("MMM d", Locale.US)
            }
            "Est. ${etaDate.format(etaFmt)} (~$weeks wk${if (weeks == 1) "" else "s"} $rateSource)"
        }
    }

    return WeeklyCheckInSummary(
        current7DayAvgKg = currentAvg,
        previous7DayAvgKg = prevAvg,
        weeklyWeightDeltaKg = deltaKg,
        recentWeighInCount = currentWeights.size,
        proteinDaysHit = proteinDaysHit,
        foodDaysLogged = foodDaysLogged,
        workoutsThisWeek = workoutsThisWeek,
        weeklyWorkoutGoal = weeklyGoal,
        headline = headline,
        detail = detail,
        suggestedCalorieGoal = if (goalReached) null else suggestedCal,
        suggestedCarbsGoalG = if (goalReached) null else suggestedCarbs,
        actionLabel = if (goalReached) null else actionLabel,
        trendPointsKg = trendPointsKg,
        estimatedGoalDateLabel = estimatedGoalDateLabel,
        goalReached = goalReached,
        suggestedNextPhase = suggestedNextPhase,
    )
}
