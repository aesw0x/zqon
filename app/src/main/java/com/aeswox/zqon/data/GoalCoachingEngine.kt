package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

enum class GoalNudgeAction {
    OpenMindfulness,
    OpenNutrition,
    LogMeal,
    OpenSteps,
    OpenMuscleTargets,
    OpenWeeklyPlanner,
    QuickLogMobility,
}

@Immutable
data class GoalCoachingNudge(
    val id: String,
    val title: String,
    val detail: String,
    val actionLabel: String,
    val action: GoalNudgeAction,
    val iconKey: String,
)

private data class CandidateNudge(
    val nudge: GoalCoachingNudge,
    val cooldownDays: Long,
    val isFreshContextualTrigger: Boolean = false,
)

private fun isNudgeSuppressed(
    id: String,
    cooldownDays: Long,
    dismissed: Map<String, String>,
    today: LocalDate,
): Boolean {
    val dismissedIso = dismissed[id] ?: return false
    val dismissedDate = runCatching { LocalDate.parse(dismissedIso) }.getOrNull() ?: return false
    val daysSince = ChronoUnit.DAYS.between(dismissedDate, today)
    return daysSince in 0 until cooldownDays
}

fun computeGoalCoachingNudge(state: ZyqonAppState): GoalCoachingNudge? {
    val goals = state.preferences.onboardingGoals
    if (goals.isEmpty()) return null

    val todayIso = state.currentDateIso
    val today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }
    val weekLogs = state.thisWeekLogs
    val dismissed = state.preferences.dismissedGoalNudges
    val dismissedToday = state.preferences.lastNudgeDismissedDateIso == todayIso

    val meditatedToday = state.meditation.lastSessionDateIso == todayIso ||
        state.meditation.recentLogs.any { it.dateIso == todayIso }

    val candidates = mutableListOf<CandidateNudge>()

    // 1. Fresh contextual recovery reset after logging low sleep (< 60%)
    if (state.sleep.durationMinutes > 0 && state.sleep.score in 1..59 && !meditatedToday) {
        candidates += CandidateNudge(
            nudge = GoalCoachingNudge(
                id = "nudge_sleep_recovery",
                title = "Low sleep (${state.sleep.score}%) · 3 min reset",
                detail = "A quick breathwork session helps recovery after a rough night.",
                actionLabel = "Open Mindfulness",
                action = GoalNudgeAction.OpenMindfulness,
                iconKey = "spa",
            ),
            cooldownDays = 1,
            isFreshContextualTrigger = true,
        )
    }

    // 2. Mental health check-in if no meditation logged today
    if (OnboardingGoal.MentalHealth in goals && !meditatedToday) {
        candidates += CandidateNudge(
            nudge = GoalCoachingNudge(
                id = "nudge_mental_health",
                title = "Take 3 minutes to reset",
                detail = "A short breathwork or mindfulness break supports recovery and focus.",
                actionLabel = "Open Mindfulness",
                action = GoalNudgeAction.OpenMindfulness,
                iconKey = "spa",
            ),
            cooldownDays = 3,
        )
    }

    // 3. Mobility check-in if no mobility/stretch session logged this week
    if (OnboardingGoal.Mobility in goals) {
        val didMobility = weekLogs.any { log ->
            log.category == WorkoutCategory.Mobility ||
                log.title.contains("stretch", ignoreCase = true) ||
                log.title.contains("mobility", ignoreCase = true) ||
                log.title.contains("yoga", ignoreCase = true)
        }
        if (!didMobility) {
            candidates += CandidateNudge(
                nudge = GoalCoachingNudge(
                    id = "nudge_mobility",
                    title = "Keep your joints moving",
                    detail = "No mobility session logged this week yet. Add a quick stretch drill.",
                    actionLabel = "Log mobility drill",
                    action = GoalNudgeAction.QuickLogMobility,
                    iconKey = "self_improvement",
                ),
                cooldownDays = 7,
            )
        }
    }

    // 4. Priority muscle check for BuildMuscle users
    if (OnboardingGoal.BuildMuscle in goals && state.preferences.priorityMuscles.isNotEmpty()) {
        val priorityTargetIds = state.preferences.priorityMuscles.map { it.targetId }.toSet()
        val laggingTarget = state.muscleTargets
            .filter { it.id in priorityTargetIds && it.targetSets > 0 }
            .filter { it.completedSets.toDouble() / it.targetSets < 0.5 }
            .minByOrNull { it.completedSets.toDouble() / it.targetSets }
        if (laggingTarget != null) {
            candidates += CandidateNudge(
                nudge = GoalCoachingNudge(
                    id = "nudge_priority_${laggingTarget.id}",
                    title = "Focus check: ${laggingTarget.muscle}",
                    detail = "${laggingTarget.completedSets} of ${laggingTarget.targetSets} sets done this week.",
                    actionLabel = "View muscle targets",
                    action = GoalNudgeAction.OpenMuscleTargets,
                    iconKey = "fitness_center",
                ),
                cooldownDays = 7,
            )
        }
    }

    // 5. Fat loss daily step pace nudge
    if (OnboardingGoal.FatLoss in goals) {
        val stepThreshold = (state.steps.dailyGoal * 0.5).roundToInt()
        if (state.steps.dailyGoal > 0 && state.steps.todaySteps < stepThreshold) {
            val remaining = (state.steps.dailyGoal - state.steps.todaySteps).coerceAtLeast(0)
            candidates += CandidateNudge(
                nudge = GoalCoachingNudge(
                    id = "nudge_fat_loss_steps",
                    title = "Stay on pace for fat loss",
                    detail = "${formatCommaNumber(remaining)} steps left to reach today's ${formatCommaNumber(state.steps.dailyGoal)} goal.",
                    actionLabel = "View steps",
                    action = GoalNudgeAction.OpenSteps,
                    iconKey = "directions_walk",
                ),
                cooldownDays = 3,
            )
        }
    }

    // 6. Fresh contextual protein gap check once meals are logged today
    val hasNutritionGoal = OnboardingGoal.BuildMuscle in goals ||
        OnboardingGoal.FatLoss in goals ||
        OnboardingGoal.Nutrition in goals
    val loggedSubstantialCalories = state.food.totalCalories > 0 &&
        state.food.calorieGoal > 0 &&
        state.food.totalCalories >= (state.food.calorieGoal * 0.45).roundToInt()
    val laggingProtein = state.food.proteinGoalG > 0 &&
        state.food.totalProteinG < (state.food.proteinGoalG * 0.55).roundToInt()
    if (hasNutritionGoal && loggedSubstantialCalories && laggingProtein) {
        val remainingProtein = (state.food.proteinGoalG - state.food.totalProteinG).coerceAtLeast(0)
        candidates += CandidateNudge(
            nudge = GoalCoachingNudge(
                id = "nudge_protein_gap",
                title = "Protein check: ${remainingProtein}g to go",
                detail = "You've logged ${formatCommaNumber(state.food.totalCalories)} kcal today. Adding a high-protein meal keeps you on target.",
                actionLabel = "Open Nutrition",
                action = GoalNudgeAction.OpenNutrition,
                iconKey = "restaurant",
            ),
            cooldownDays = 2,
            isFreshContextualTrigger = true,
        )
    }

    // 7. Fat loss meal nudge
    if (OnboardingGoal.FatLoss in goals && state.food.totalCalories == 0) {
        candidates += CandidateNudge(
            nudge = GoalCoachingNudge(
                id = "nudge_fat_loss_meal",
                title = "Stay on pace for fat loss",
                detail = "Log meals to track your ${formatCommaNumber(state.food.calorieGoal)} kcal and ${state.food.proteinGoalG}g protein target.",
                actionLabel = "Log meal",
                action = GoalNudgeAction.LogMeal,
                iconKey = "restaurant",
            ),
            cooldownDays = 3,
        )
    }

    // 8. Nutrition meal nudge
    if (OnboardingGoal.Nutrition in goals && state.food.totalCalories == 0) {
        candidates += CandidateNudge(
            nudge = GoalCoachingNudge(
                id = "nudge_nutrition_meal",
                title = "Log your first meal",
                detail = "Daily target: ${formatCommaNumber(state.food.calorieGoal)} kcal · ${state.food.proteinGoalG}g protein",
                actionLabel = "Log meal",
                action = GoalNudgeAction.LogMeal,
                iconKey = "restaurant",
            ),
            cooldownDays = 3,
        )
    }

    // 9. Martial arts / Endurance conditioning check
    if (OnboardingGoal.MartialArts in goals || OnboardingGoal.Endurance in goals) {
        val didConditioning = weekLogs.any { log ->
            log.category == WorkoutCategory.HIIT ||
                log.title.contains("box", ignoreCase = true) ||
                log.title.contains("muay", ignoreCase = true) ||
                log.title.contains("kick", ignoreCase = true) ||
                log.title.contains("bjj", ignoreCase = true) ||
                log.title.contains("hiit", ignoreCase = true) ||
                log.title.contains("conditioning", ignoreCase = true) ||
                log.title.contains("cardio", ignoreCase = true)
        }
        if (!didConditioning) {
            candidates += CandidateNudge(
                nudge = GoalCoachingNudge(
                    id = "nudge_conditioning",
                    title = "Keep conditioning sharp",
                    detail = "No conditioning or martial arts session logged this week yet.",
                    actionLabel = "Open weekly plan",
                    action = GoalNudgeAction.OpenWeeklyPlanner,
                    iconKey = "timer",
                ),
                cooldownDays = 7,
            )
        }
    }

    val eligible = candidates.filterNot { candidate ->
        isNudgeSuppressed(candidate.nudge.id, candidate.cooldownDays, dismissed, today)
    }

    // Keep Home calm after the user dismisses a nudge today; only show genuinely fresh contextual triggers.
    val pool = if (dismissedToday) {
        eligible.filter { it.isFreshContextualTrigger }
    } else {
        eligible
    }

    return pool.firstOrNull()?.nudge
}
