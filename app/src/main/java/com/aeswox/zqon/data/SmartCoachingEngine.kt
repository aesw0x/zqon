package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.session.ZyqonForm3DCatalog
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// #2 Sweat-Adjusted Daily Hydration Target
// ---------------------------------------------------------------------------

fun computeSweatHydrationBonusMl(
    history: List<CompletedWorkoutLog>,
    bodyWeightKg: Double,
    dateIso: String,
): Int {
    val todaySessions = history.filter { it.dateIso == dateIso && it.durationMinutes > 0 }
    if (todaySessions.isEmpty()) return 0
    val weightScale = (bodyWeightKg / 70.0).coerceIn(0.75, 1.45)
    val rawMl = todaySessions.sumOf { log ->
        val ratePerMin = when (log.category) {
            WorkoutCategory.HIIT -> 10.0
            WorkoutCategory.Mobility -> 4.0
            else -> 7.0
        }
        log.durationMinutes * ratePerMin * weightScale
    }
    val rounded = ((rawMl / 50.0).roundToInt() * 50).coerceIn(0, 1000)
    return if (rawMl < 100.0) 0 else rounded
}

fun computeSweatHydrationBonusMl(state: ZyqonAppState): Int =
    computeSweatHydrationBonusMl(
        history = state.history,
        bodyWeightKg = state.bodyWeightKg,
        dateIso = state.currentDateIso,
    )

fun effectiveHydrationGoalMl(state: ZyqonAppState): Int =
    (state.hydration.goalMl + computeSweatHydrationBonusMl(state)).coerceIn(750, 6500)

// ---------------------------------------------------------------------------
// #10 Training-Day vs. Rest-Day Fueling
// ---------------------------------------------------------------------------

@Immutable
data class DailyFuelingTargets(
    val calorieGoal: Int,
    val proteinGoalG: Int,
    val carbsGoalG: Int,
    val fatGoalG: Int,
    val isTrainingDay: Boolean,
    val calorieShift: Int,
    val statusLabel: String?,
)

fun computeDailyFuelingTargets(state: ZyqonAppState): DailyFuelingTargets {
    val food = state.food
    if (!state.preferences.trainingDayFueling) {
        return DailyFuelingTargets(
            calorieGoal = food.calorieGoal,
            proteinGoalG = food.proteinGoalG,
            carbsGoalG = food.carbsGoalG,
            fatGoalG = food.fatGoalG,
            isTrainingDay = !state.todaySplitDay.isRecoveryOrRest,
            calorieShift = 0,
            statusLabel = null,
        )
    }

    val rawActiveDays = state.weeklySplit.count { !it.isRecoveryOrRest }
    if (rawActiveDays <= 0 || rawActiveDays >= 7) {
        return DailyFuelingTargets(
            calorieGoal = food.calorieGoal,
            proteinGoalG = food.proteinGoalG,
            carbsGoalG = food.carbsGoalG,
            fatGoalG = food.fatGoalG,
            isTrainingDay = rawActiveDays >= 7,
            calorieShift = 0,
            statusLabel = null,
        )
    }

    val isTrainingDay = !state.todaySplitDay.isRecoveryOrRest ||
        state.history.any { it.dateIso == state.currentDateIso }
    val activeDays = rawActiveDays.coerceIn(1, 6)
    val restDays = (7 - activeDays).coerceAtLeast(1)
    val calorieFloor = if (state.preferences.athleteGender == AthleteGender.Female) 1400 else 1600

    val requestedShift = if (isTrainingDay) {
        150
    } else {
        -(((150.0 * activeDays / restDays).roundToInt() / 25) * 25).coerceIn(50, 250)
    }
    val adjustedCal = (food.calorieGoal + requestedShift).coerceIn(calorieFloor, 6000)
    val actualShift = adjustedCal - food.calorieGoal
    val carbsShift = (actualShift / 4.0).roundToInt()
    val adjustedCarbs = (food.carbsGoalG + carbsShift).coerceIn(20, 700)
    val label = if (actualShift == 0) {
        null
    } else if (actualShift > 0) {
        "Training day · +$actualShift kcal"
    } else {
        "Rest day · −${abs(actualShift)} kcal"
    }

    return DailyFuelingTargets(
        calorieGoal = adjustedCal,
        proteinGoalG = food.proteinGoalG,
        carbsGoalG = adjustedCarbs,
        fatGoalG = food.fatGoalG,
        isTrainingDay = isTrainingDay,
        calorieShift = actualShift,
        statusLabel = label,
    )
}

// ---------------------------------------------------------------------------
// #6 Smart Fatigue / Auto-Deload Detection
// ---------------------------------------------------------------------------

@Immutable
data class FatigueAssessment(
    val needsDeload: Boolean,
    val headline: String,
    val detail: String,
    val recommendedLoadScale: Float = 0.90f,
    val recommendedSetScale: Float = 0.75f,
)

fun computeFatigueAssessment(
    history: List<CompletedWorkoutLog>,
    sleep: SleepState,
    experienceLevel: ExperienceLevel,
    today: LocalDate = LocalDate.now(),
): FatigueAssessment {
    val weekStart = today.minusDays(6)
    val drainedLast7d = history.count { log ->
        val d = runCatching { LocalDate.parse(log.dateIso) }.getOrNull() ?: return@count false
        !d.isBefore(weekStart) && !d.isAfter(today) && log.mood == PostWorkoutMood.Drained
    }
    val poorSleep = sleep.durationMinutes > 0 && sleep.score < 60

    val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val countsByWeek = history.mapNotNull { log ->
        val d = runCatching { LocalDate.parse(log.dateIso) }.getOrNull() ?: return@mapNotNull null
        if (d.isAfter(today)) return@mapNotNull null
        val ws = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        ChronoUnit.WEEKS.between(ws, currentWeekStart).toInt()
    }.filter { it in 0..5 }.groupingBy { it }.eachCount()

    var consecutiveHardWeeks = 0
    val startOffset = if ((countsByWeek[0] ?: 0) >= 3) 0 else 1
    for (offset in startOffset..5) {
        if ((countsByWeek[offset] ?: 0) >= 3) {
            consecutiveHardWeeks++
        } else {
            break
        }
    }

    val weekThreshold = if (experienceLevel == ExperienceLevel.Advanced) 5 else 4
    val triggerMultipleDrained = drainedLast7d >= 2
    val triggerDrainedAndSleep = drainedLast7d >= 1 && poorSleep
    val triggerAccumulatedLoad = consecutiveHardWeeks >= weekThreshold && (poorSleep || drainedLast7d >= 1)

    return when {
        triggerMultipleDrained -> FatigueAssessment(
            needsDeload = true,
            headline = "Deload suggested",
            detail = "$drainedLast7d drained sessions this week — try −10% weight to recover.",
        )
        triggerDrainedAndSleep -> FatigueAssessment(
            needsDeload = true,
            headline = "Deload suggested",
            detail = "Drained session plus low sleep (${sleep.score}%) — lightening load helps recovery.",
        )
        triggerAccumulatedLoad -> FatigueAssessment(
            needsDeload = true,
            headline = "Deload week suggested",
            detail = "$consecutiveHardWeeks hard weeks in a row with rising fatigue — ease weight by 10%.",
        )
        else -> FatigueAssessment(
            needsDeload = false,
            headline = "Recovered",
            detail = "Training load and mood look sustainable.",
        )
    }
}

// ---------------------------------------------------------------------------
// #4 Equipment-Aware Exercise Swaps
// ---------------------------------------------------------------------------

fun suggestExerciseSwaps(
    current: PlannedExercise,
    existingExerciseIds: Set<String>,
    library: List<ExerciseDefinition>,
    gymAccess: GymAccessMode,
    ownedEquipment: Set<String>,
    experienceLevel: ExperienceLevel,
    limit: Int = 5,
): List<ExerciseDefinition> {
    val currentDef = library.firstOrNull { it.id == current.exerciseId }
    val sourcePrimaries = currentDef?.let {
        it.primaryMuscles.ifEmpty { it.muscles.take(1) }.map { m -> m.trim().lowercase() }.toSet()
    }.orEmpty()
    val sourceAll = currentDef?.let {
        (it.primaryMuscles + it.secondaryMuscles + it.muscles).map { m -> m.trim().lowercase() }.toSet()
    }.orEmpty()
    val targetDifficulty = experienceLevel.label.lowercase()

    val scored = library.mapNotNull { cand ->
        if (cand.id == current.exerciseId || cand.id in existingExerciseIds) return@mapNotNull null
        if (cand.defaultTrackingMode != current.trackingMode) return@mapNotNull null
        if (!OnboardingLogic.isExerciseEquipmentCompatible(cand, gymAccess, ownedEquipment)) return@mapNotNull null

        val candPrimaries = cand.primaryMuscles.ifEmpty { cand.muscles.take(1) }.map { it.trim().lowercase() }.toSet()
        val candAll = (cand.primaryMuscles + cand.secondaryMuscles + cand.muscles).map { it.trim().lowercase() }.toSet()
        val primaryOverlap = candPrimaries.count { it in sourcePrimaries }
        val allOverlap = candAll.count { it in sourceAll }
        val sameCategory = currentDef != null && cand.category.equals(currentDef.category, ignoreCase = true)

        if (currentDef != null && sourceAll.isNotEmpty() && primaryOverlap == 0 && allOverlap == 0) {
            return@mapNotNull null
        }

        var score = primaryOverlap * 50 + allOverlap * 15
        if (sameCategory) score += 12
        if (cand.difficulty.trim().lowercase() == targetDifficulty) score += 8
        if (ZyqonForm3DCatalog.hasAnimation(cand.id)) score += 5
        cand to score
    }

    return scored
        .sortedByDescending { it.second }
        .take(limit)
        .map { it.first }
}

// ---------------------------------------------------------------------------
// #8 "Short on Time" Express Session Trimmer
// ---------------------------------------------------------------------------

fun trimRoutineForExpressDuration(
    exercises: List<PlannedExercise>,
    targetMinutes: Int,
    priorityMuscles: Set<PriorityMuscleGroup>,
    exerciseLookup: (String) -> ExerciseDefinition?,
): List<PlannedExercise> {
    if (exercises.isEmpty() || estimateRoutineDurationMinutes(exercises) <= targetMinutes) {
        return exercises
    }

    val priorityKeywords = priorityMuscles.flatMap { it.muscleKeywords }.toSet()
    fun isPriority(ex: PlannedExercise): Boolean {
        if (priorityKeywords.isEmpty()) return false
        val def = exerciseLookup(ex.exerciseId) ?: return false
        val primaries = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
        return primaries.any { it.trim().lowercase() in priorityKeywords }
    }
    fun isIsolation(ex: PlannedExercise): Boolean {
        val def = exerciseLookup(ex.exerciseId) ?: return false
        return def.secondaryMuscles.isEmpty()
    }

    val working = exercises.toMutableList()
    var safety = 0
    while (estimateRoutineDurationMinutes(working) > targetMinutes && safety < 120) {
        safety++

        // 1. Reduce 1 set on non-priority isolation exercises (floor 2)
        val isoIdx = working.indexOfLast {
            it.trackingMode == ExerciseTrackingMode.SetsReps &&
                !isPriority(it) && isIsolation(it) && it.sets > 2
        }
        if (isoIdx >= 0) {
            val ex = working[isoIdx]
            working[isoIdx] = ex.copy(sets = ex.sets - 1)
            continue
        }

        // 2. Reduce 1 set/round on non-priority exercises (floor 2)
        val nonPrioIdx = working.indexOfLast {
            !isPriority(it) && (
                (it.trackingMode == ExerciseTrackingMode.SetsReps && it.sets > 2) ||
                    (it.trackingMode == ExerciseTrackingMode.TimeBased && it.rounds > 2)
                )
        }
        if (nonPrioIdx >= 0) {
            val ex = working[nonPrioIdx]
            working[nonPrioIdx] = if (ex.trackingMode == ExerciseTrackingMode.SetsReps) {
                ex.copy(sets = ex.sets - 1)
            } else {
                ex.copy(rounds = ex.rounds - 1)
            }
            continue
        }

        // 3. Drop last non-priority isolation (keep >= 3 exercises)
        if (working.size > 3) {
            val dropIsoIdx = working.indexOfLast { !isPriority(it) && isIsolation(it) }
            if (dropIsoIdx >= 0) {
                working.removeAt(dropIsoIdx)
                continue
            }
            val dropNonPrioIdx = working.indexOfLast { !isPriority(it) }
            if (dropNonPrioIdx >= 0) {
                working.removeAt(dropNonPrioIdx)
                continue
            }
        }

        // 4. Trim priority exercises down to floor 2 sets/rounds
        val prioIdx = working.indexOfLast {
            (it.trackingMode == ExerciseTrackingMode.SetsReps && it.sets > 2) ||
                (it.trackingMode == ExerciseTrackingMode.TimeBased && it.rounds > 2)
        }
        if (prioIdx >= 0) {
            val ex = working[prioIdx]
            working[prioIdx] = if (ex.trackingMode == ExerciseTrackingMode.SetsReps) {
                ex.copy(sets = ex.sets - 1)
            } else {
                ex.copy(rounds = ex.rounds - 1)
            }
            continue
        }

        break
    }

    return normalizeSupersetGroups(working)
}

// ---------------------------------------------------------------------------
// #9 Cold-Start Weight Estimator
// ---------------------------------------------------------------------------

private fun isLowerBodyDef(def: ExerciseDefinition): Boolean {
    val primaries = def.primaryMuscles.ifEmpty { def.muscles.take(1) }.map { it.trim().lowercase() }
    val lowerTerms = setOf("quadriceps", "quads", "hamstrings", "glutes", "calves", "abductors", "adductors")
    return primaries.any { p -> lowerTerms.any { it in p } }
}

private fun equipmentClassOf(equipment: String): String {
    val eq = equipment.trim().lowercase()
    return when {
        "barbell" in eq || "ez" in eq -> "barbell"
        "dumbbell" in eq || "kettlebell" in eq -> "free"
        "cable" in eq || "machine" in eq || "smith" in eq -> "machine"
        else -> "other"
    }
}

fun estimateColdStartWeightKg(
    def: ExerciseDefinition,
    bodyWeightKg: Double,
    gender: AthleteGender,
    experienceLevel: ExperienceLevel,
    exercisePbs: Map<String, ExercisePersonalBest>,
    exerciseLookup: (String) -> ExerciseDefinition?,
    weightStepKg: Double,
    useMetricUnits: Boolean,
): Double? {
    if (def.defaultTrackingMode != ExerciseTrackingMode.SetsReps) return null
    val eq = def.equipment.trim().lowercase()
    val nonWeighted = setOf("", "bodyweight", "none", "bands", "band", "foam roller", "jump rope", "heavy bag", "exercise ball")
    if (eq in nonWeighted) return null
    val eqClass = equipmentClassOf(eq)
    if (eqClass == "other") return null

    val isLower = isLowerBodyDef(def)
    val isIsolation = def.secondaryMuscles.isEmpty()

    val baseRatio = when {
        isIsolation -> when (eqClass) {
            "barbell" -> 0.22
            "free" -> 0.10
            else -> 0.18
        }
        isLower -> when (eqClass) {
            "barbell" -> 0.60
            "free" -> 0.22
            else -> 0.50
        }
        else -> when (eqClass) {
            "barbell" -> 0.40
            "free" -> 0.16
            else -> 0.30
        }
    }

    val genderFactor = if (gender == AthleteGender.Female) 0.70 else 1.0
    val expFactor = when (experienceLevel) {
        ExperienceLevel.Beginner -> 0.75
        ExperienceLevel.Intermediate -> 1.0
        ExperienceLevel.Advanced -> 1.25
    }
    val baseEstimate = bodyWeightKg.coerceIn(40.0, 160.0) * baseRatio * genderFactor * expFactor

    // Anchor 50% toward a related PB sharing primary muscle and equipment class
    val targetPrimaries = def.primaryMuscles.ifEmpty { def.muscles.take(1) }.map { it.trim().lowercase() }.toSet()
    val relatedPbWeight = exercisePbs.entries.mapNotNull { (exId, pb) ->
        if (exId == def.id || pb.weightKg <= 0.0) return@mapNotNull null
        val other = exerciseLookup(exId) ?: return@mapNotNull null
        if (equipmentClassOf(other.equipment) != eqClass) return@mapNotNull null
        val otherPrimaries = other.primaryMuscles.ifEmpty { other.muscles.take(1) }.map { it.trim().lowercase() }.toSet()
        if (otherPrimaries.any { it in targetPrimaries }) pb.weightKg else null
    }.maxOrNull()

    val blended = if (relatedPbWeight != null) {
        0.5 * baseEstimate + 0.5 * (relatedPbWeight * 0.85)
    } else {
        baseEstimate
    }

    val stepKg = if (useMetricUnits) {
        weightStepKg.coerceIn(1.0, 5.0)
    } else {
        5.0 / 2.2046226
    }
    val snapped = ((blended / stepKg).roundToInt() * stepKg).coerceIn(2.5, 200.0)
    return (snapped * 10.0).roundToInt() / 10.0
}

// ---------------------------------------------------------------------------
// #7 Relative Strength Standards & Push/Pull Balance
// ---------------------------------------------------------------------------

@Immutable
data class LiftStrengthStandard(
    val exerciseId: String,
    val name: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val estimated1RmKg: Double,
    val bodyWeightRatio: Double,
    val tierLabel: String,
)

@Immutable
data class StrengthStandardsReport(
    val lifts: List<LiftStrengthStandard>,
    val balanceHeadline: String,
    val balanceDetail: String,
)

fun computeStrengthStandards(state: ZyqonAppState): StrengthStandardsReport? {
    val bw = state.bodyWeightKg.coerceIn(35.0, 200.0)
    val genderFactor = if (state.preferences.athleteGender == AthleteGender.Female) 0.72 else 1.0
    val ageFactor = if (state.ageYears > 40) {
        (1.0 - (state.ageYears - 40) * 0.008).coerceAtLeast(0.80)
    } else {
        1.0
    }
    val scale = genderFactor * ageFactor

    val lifts = state.exercisePbs.entries.mapNotNull { (exId, pb) ->
        if (pb.weightKg <= 0.0) return@mapNotNull null
        val def = state.exerciseById(exId) ?: return@mapNotNull null
        val reps = pb.reps.coerceIn(1, 15)
        val est1Rm = if (reps > 1) pb.weightKg * (1.0 + (reps - 1) / 30.0) else pb.weightKg
        val ratio = est1Rm / bw
        val isLower = isLowerBodyDef(def)
        val isCompound = def.secondaryMuscles.isNotEmpty()
        val equipScale = if (equipmentClassOf(def.equipment) == "free") 0.45 else 1.0
        val effectiveScale = scale * equipScale

        val (intMin, profMin, advMin) = when {
            isLower && isCompound -> Triple(1.00 * effectiveScale, 1.45 * effectiveScale, 1.85 * effectiveScale)
            isCompound -> Triple(0.65 * effectiveScale, 1.00 * effectiveScale, 1.35 * effectiveScale)
            else -> Triple(0.25 * effectiveScale, 0.42 * effectiveScale, 0.60 * effectiveScale)
        }
        val tier = when {
            ratio >= advMin -> "Advanced"
            ratio >= profMin -> "Proficient"
            ratio >= intMin -> "Intermediate"
            else -> "Novice"
        }

        LiftStrengthStandard(
            exerciseId = exId,
            name = def.name,
            bestWeightKg = pb.weightKg,
            bestReps = pb.reps,
            estimated1RmKg = est1Rm,
            bodyWeightRatio = ratio,
            tierLabel = tier,
        )
    }.sortedByDescending { it.estimated1RmKg }.take(4)

    var pushWeighted = 0.0
    var pullWeighted = 0.0
    state.muscleTargets.forEach { target ->
        val id = target.id.lowercase()
        val label = target.muscle.lowercase()
        when {
            id == "chest" || "chest" in label -> pushWeighted += target.completedSets * 1.0
            id == "shoulders" || "shoulder" in label -> pushWeighted += target.completedSets * 0.5
            id == "triceps" || "tricep" in label -> pushWeighted += target.completedSets * 0.5
            id == "back" || "back" in label -> pullWeighted += target.completedSets * 1.0
            id == "biceps" || "bicep" in label -> pullWeighted += target.completedSets * 0.5
        }
    }
    if (pushWeighted == 0.0 && pullWeighted == 0.0) {
        state.thisWeekLogs.forEach { log ->
            val h = log.muscles.joinToString(" ").lowercase()
            if ("chest" in h) pushWeighted += log.setsCompleted * 1.0
            if ("shoulder" in h) pushWeighted += log.setsCompleted * 0.5
            if ("tricep" in h) pushWeighted += log.setsCompleted * 0.5
            if ("back" in h || "lat" in h) pullWeighted += log.setsCompleted * 1.0
            if ("bicep" in h) pullWeighted += log.setsCompleted * 0.5
        }
    }

    val pushDisplay = pushWeighted.roundToInt()
    val pullDisplay = pullWeighted.roundToInt()

    if (lifts.isEmpty() && pushDisplay == 0 && pullDisplay == 0) return null

    val (balanceHeadline, balanceDetail) = when {
        pushDisplay == 0 && pullDisplay == 0 -> "No sets yet" to "Log workouts this week to track push/pull balance."
        pullDisplay == 0 -> "Push heavy" to "$pushDisplay push sets vs 0 pull sets — add rows or pull-ups."
        pushDisplay == 0 -> "Pull heavy" to "$pullDisplay pull sets vs 0 push sets — add pressing work."
        pushWeighted > pullWeighted * 1.45 && (pushWeighted - pullWeighted) >= 4.0 ->
            "Push heavy" to "$pushDisplay push vs $pullDisplay pull sets this week — balance with rows."
        pullWeighted > pushWeighted * 1.45 && (pullWeighted - pushWeighted) >= 4.0 ->
            "Pull heavy" to "$pullDisplay pull vs $pushDisplay push sets this week — add pressing."
        else -> "Balanced" to "$pushDisplay push vs $pullDisplay pull sets logged this week."
    }

    return StrengthStandardsReport(
        lifts = lifts,
        balanceHeadline = balanceHeadline,
        balanceDetail = balanceDetail,
    )
}

// ---------------------------------------------------------------------------
// Workout Consistency & Forgiving Weekly Streak
// ---------------------------------------------------------------------------

@Immutable
data class WorkoutConsistencySnapshot(
    val workoutDates: Set<LocalDate>,
    val logsByDate: Map<LocalDate, List<CompletedWorkoutLog>>,
    val dateIntensityByDate: Map<LocalDate, Float>,
    val forgivingWeeklyStreak: Int,
    val thisWeekCount: Int,
    val weeklyGoal: Int,
) {
    fun workoutsInMonth(month: YearMonth): Int =
        logsByDate.entries.sumOf { (date, logs) ->
            if (YearMonth.from(date) == month) logs.size else 0
        }

    fun activeDaysInMonth(month: YearMonth): Int =
        workoutDates.count { YearMonth.from(it) == month }

    fun minutesInMonth(month: YearMonth): Int =
        logsByDate.entries.sumOf { (date, logs) ->
            if (YearMonth.from(date) == month) logs.sumOf { it.durationMinutes } else 0
        }
}

fun computeWorkoutConsistency(
    history: List<CompletedWorkoutLog>,
    weeklyGoal: Int,
    weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    today: LocalDate = LocalDate.now(),
): WorkoutConsistencySnapshot {
    val safeGoal = weeklyGoal.coerceAtLeast(1)
    val parsed = history.mapNotNull { log ->
        val date = runCatching { LocalDate.parse(log.dateIso) }.getOrNull() ?: return@mapNotNull null
        date to log
    }
    val logsByDate = parsed.groupBy({ it.first }, { it.second })
    val workoutDates = logsByDate.keys
    val dateIntensityByDate = logsByDate.mapValues { (_, logs) ->
        val totalMin = logs.sumOf { it.durationMinutes }
        val totalSets = logs.sumOf { it.setsCompleted }
        when {
            logs.size >= 2 || totalMin >= 60 -> 1.0f
            totalMin >= 40 || totalSets >= 12 -> 0.75f
            else -> 0.45f
        }
    }

    val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(weekStartDay))
    val countsByWeek = parsed.mapNotNull { (date, _) ->
        if (date.isAfter(today)) return@mapNotNull null
        val ws = date.with(TemporalAdjusters.previousOrSame(weekStartDay))
        ChronoUnit.WEEKS.between(ws, currentWeekStart).toInt()
    }.filter { it >= 0 }.groupingBy { it }.eachCount()

    val thisWeekCount = countsByWeek[0] ?: 0
    var streak = 0
    if (thisWeekCount >= safeGoal) {
        streak = 1
        var offset = 1
        while ((countsByWeek[offset] ?: 0) >= safeGoal) {
            streak++
            offset++
        }
    } else {
        // Current-week grace: keep the streak alive while the week is still in progress.
        var offset = 1
        while ((countsByWeek[offset] ?: 0) >= safeGoal) {
            streak++
            offset++
        }
    }

    return WorkoutConsistencySnapshot(
        workoutDates = workoutDates,
        logsByDate = logsByDate,
        dateIntensityByDate = dateIntensityByDate,
        forgivingWeeklyStreak = streak,
        thisWeekCount = thisWeekCount,
        weeklyGoal = safeGoal,
    )
}

// ---------------------------------------------------------------------------
// Session Personal Records Detection
// ---------------------------------------------------------------------------

@Immutable
data class SessionPersonalRecord(
    val exerciseId: String,
    val exerciseName: String,
    val trackingMode: ExerciseTrackingMode,
    val weightKg: Double,
    val repsOrSeconds: Int,
    val previousWeightKg: Double,
    val previousRepsOrSeconds: Int,
)

fun detectSessionPersonalRecords(
    performances: List<LoggedExercisePerformance>,
    previousPbs: Map<String, ExercisePersonalBest>,
    exerciseLookup: (String) -> ExerciseDefinition?,
): List<SessionPersonalRecord> {
    val bestById = linkedMapOf<String, SessionPersonalRecord>()
    performances.forEach { perf ->
        if (perf.maxRepsOrSeconds <= 0) return@forEach
        val prev = previousPbs[perf.exerciseId] ?: return@forEach
        if (prev.trackingMode != perf.trackingMode) return@forEach
        val isNewBest = if (perf.trackingMode == ExerciseTrackingMode.TimeBased) {
            perf.maxRepsOrSeconds > prev.reps
        } else {
            perf.maxWeightKg > prev.weightKg + 0.05 ||
                (kotlin.math.abs(perf.maxWeightKg - prev.weightKg) <= 0.05 && perf.maxRepsOrSeconds > prev.reps)
        }
        if (!isNewBest) return@forEach

        val existing = bestById[perf.exerciseId]
        val beatsExisting = existing == null || if (perf.trackingMode == ExerciseTrackingMode.TimeBased) {
            perf.maxRepsOrSeconds > existing.repsOrSeconds
        } else {
            perf.maxWeightKg > existing.weightKg + 0.05 ||
                (kotlin.math.abs(perf.maxWeightKg - existing.weightKg) <= 0.05 && perf.maxRepsOrSeconds > existing.repsOrSeconds)
        }
        if (beatsExisting) {
            bestById[perf.exerciseId] = SessionPersonalRecord(
                exerciseId = perf.exerciseId,
                exerciseName = exerciseLookup(perf.exerciseId)?.name ?: perf.exerciseId,
                trackingMode = perf.trackingMode,
                weightKg = perf.maxWeightKg,
                repsOrSeconds = perf.maxRepsOrSeconds,
                previousWeightKg = prev.weightKg,
                previousRepsOrSeconds = prev.reps,
            )
        }
    }
    return bestById.values.toList()
}

fun formatPersonalRecordDelta(
    pr: SessionPersonalRecord,
    useMetricUnits: Boolean,
): String = when {
    pr.trackingMode == ExerciseTrackingMode.TimeBased -> {
        val diff = (pr.repsOrSeconds - pr.previousRepsOrSeconds).coerceAtLeast(1)
        "+${diff}s"
    }
    pr.weightKg > pr.previousWeightKg + 0.05 -> {
        if (useMetricUnits) {
            val rounded = ((pr.weightKg - pr.previousWeightKg) * 10.0).roundToInt() / 10.0
            val formatted = if (rounded % 1.0 == 0.0) {
                rounded.roundToInt().toString()
            } else {
                "%.1f".format(java.util.Locale.US, rounded)
            }
            "+$formatted kg"
        } else {
            val newLb = (pr.weightKg * 2.20462).roundToInt()
            val prevLb = (pr.previousWeightKg * 2.20462).roundToInt()
            val lbDiff = (newLb - prevLb).coerceAtLeast(1)
            "+$lbDiff lb"
        }
    }
    else -> {
        val diff = (pr.repsOrSeconds - pr.previousRepsOrSeconds).coerceAtLeast(1)
        "+$diff rep${if (diff == 1) "" else "s"}"
    }
}

// ---------------------------------------------------------------------------
// Superset Linking & Active Workout Progression
// ---------------------------------------------------------------------------

fun normalizeSupersetGroups(exercises: List<PlannedExercise>): List<PlannedExercise> {
    if (exercises.isEmpty()) return exercises
    val result = exercises.toMutableList()
    val usedIds = mutableSetOf<String>()
    var i = 0
    while (i < result.size) {
        val rawId = result[i].supersetGroupId?.takeIf { it.isNotBlank() }
        if (rawId == null || result[i].trackingMode != ExerciseTrackingMode.SetsReps) {
            if (result[i].supersetGroupId != null) {
                result[i] = result[i].copy(supersetGroupId = null)
            }
            i++
            continue
        }
        var j = i + 1
        while (j < result.size &&
            result[j].supersetGroupId == rawId &&
            result[j].trackingMode == ExerciseTrackingMode.SetsReps
        ) {
            j++
        }
        val runLen = j - i
        if (runLen < 2) {
            result[i] = result[i].copy(supersetGroupId = null)
        } else {
            var assignedId = rawId
            if (!usedIds.add(assignedId)) {
                var suffix = 2
                while (!usedIds.add("${rawId}_$suffix")) {
                    suffix++
                }
                assignedId = "${rawId}_$suffix"
                for (k in i until j) {
                    result[k] = result[k].copy(supersetGroupId = assignedId)
                }
            }
        }
        i = j
    }
    return result
}

fun linkSupersetWithNext(
    exercises: List<PlannedExercise>,
    index: Int,
): List<PlannedExercise> {
    if (index !in 0 until exercises.lastIndex) return exercises
    val first = exercises[index]
    val second = exercises[index + 1]
    if (first.trackingMode != ExerciseTrackingMode.SetsReps ||
        second.trackingMode != ExerciseTrackingMode.SetsReps
    ) {
        return exercises
    }
    val existingSecondId = second.supersetGroupId?.takeIf { it.isNotBlank() }
    val targetGroupId = first.supersetGroupId?.takeIf { it.isNotBlank() }
        ?: existingSecondId
        ?: "ss_${java.util.UUID.randomUUID().toString().take(8)}"
    val updated = exercises.toMutableList()
    updated[index] = first.copy(supersetGroupId = targetGroupId)
    updated[index + 1] = second.copy(supersetGroupId = targetGroupId)
    if (existingSecondId != null && existingSecondId != targetGroupId) {
        var k = index + 2
        while (k < updated.size &&
            updated[k].supersetGroupId == existingSecondId &&
            updated[k].trackingMode == ExerciseTrackingMode.SetsReps
        ) {
            updated[k] = updated[k].copy(supersetGroupId = targetGroupId)
            k++
        }
    }
    return normalizeSupersetGroups(updated)
}

fun toggleSupersetLinkBetween(
    exercises: List<PlannedExercise>,
    index: Int,
): List<PlannedExercise> {
    if (index !in 0 until exercises.lastIndex) return exercises
    val currentId = exercises[index].supersetGroupId?.takeIf { it.isNotBlank() }
    val nextId = exercises[index + 1].supersetGroupId?.takeIf { it.isNotBlank() }
    if (currentId != null && currentId == nextId) {
        val updated = exercises.toMutableList()
        val splitId = "ss_${java.util.UUID.randomUUID().toString().take(8)}"
        var k = index + 1
        while (k < updated.size &&
            updated[k].supersetGroupId == currentId &&
            updated[k].trackingMode == ExerciseTrackingMode.SetsReps
        ) {
            updated[k] = updated[k].copy(supersetGroupId = splitId)
            k++
        }
        return normalizeSupersetGroups(updated)
    }
    return linkSupersetWithNext(exercises, index)
}

fun unlinkFromSuperset(
    exercises: List<PlannedExercise>,
    index: Int,
): List<PlannedExercise> {
    if (index !in exercises.indices) return exercises
    val updated = exercises.toMutableList()
    updated[index] = updated[index].copy(supersetGroupId = null)
    return normalizeSupersetGroups(updated)
}

fun computeSupersetLabels(exercises: List<PlannedExercise>): Map<String, String> {
    val normalized = normalizeSupersetGroups(exercises)
    val labels = linkedMapOf<String, String>()
    var groupIdx = 0
    var i = 0
    while (i < normalized.size) {
        val gid = normalized[i].supersetGroupId?.takeIf { it.isNotBlank() }
        if (gid == null) {
            i++
            continue
        }
        var j = i + 1
        while (j < normalized.size && normalized[j].supersetGroupId == gid) {
            j++
        }
        if (j - i >= 2) {
            val prefix = if (groupIdx < 26) ('A' + groupIdx).toString() else "S${groupIdx + 1}"
            for (k in i until j) {
                labels[normalized[k].id] = "$prefix${k - i + 1}"
            }
            groupIdx++
        }
        i = j
    }
    return labels
}

fun supersetGroupIndicesAt(
    exercises: List<PlannedExercise>,
    index: Int,
): List<Int> {
    if (index !in exercises.indices) return emptyList()
    val ex = exercises[index]
    val gid = ex.supersetGroupId?.takeIf { it.isNotBlank() } ?: return emptyList()
    if (ex.trackingMode != ExerciseTrackingMode.SetsReps) return emptyList()
    var start = index
    while (start > 0 &&
        exercises[start - 1].supersetGroupId == gid &&
        exercises[start - 1].trackingMode == ExerciseTrackingMode.SetsReps
    ) {
        start--
    }
    var end = index
    while (end < exercises.lastIndex &&
        exercises[end + 1].supersetGroupId == gid &&
        exercises[end + 1].trackingMode == ExerciseTrackingMode.SetsReps
    ) {
        end++
    }
    return if (end > start) (start..end).toList() else emptyList()
}

sealed interface SupersetSetOutcome {
    data class SwitchPartnerNoRest(val targetIndex: Int) : SupersetSetOutcome
    data class StartRestAndJumpToStart(val targetIndex: Int, val restSeconds: Int) : SupersetSetOutcome
    data class StartRestStayHere(val restSeconds: Int) : SupersetSetOutcome
    data class CompleteGroupAndAdvance(val completedIndices: List<Int>, val restSeconds: Int = 0) : SupersetSetOutcome
}

fun resolveSupersetSetCompletion(
    exercises: List<PlannedExercise>,
    currentIndex: Int,
    completedSetsByExercise: Map<String, Set<Int>>,
    autoStartRestTimer: Boolean,
): SupersetSetOutcome {
    val current = exercises.getOrNull(currentIndex)
        ?: return SupersetSetOutcome.CompleteGroupAndAdvance(emptyList())
    val restSec = if (autoStartRestTimer && current.restSeconds > 0) current.restSeconds else 0
    val group = supersetGroupIndicesAt(exercises, currentIndex)
    if (group.isEmpty()) {
        val doneCount = completedSetsByExercise[current.id]?.size ?: 0
        return if (doneCount >= current.sets) {
            SupersetSetOutcome.CompleteGroupAndAdvance(listOf(currentIndex), restSeconds = restSec)
        } else {
            SupersetSetOutcome.StartRestStayHere(restSec)
        }
    }
    val effectiveRestSec = if (autoStartRestTimer) {
        if (current.restSeconds > 0) current.restSeconds else group.maxOf { exercises[it].restSeconds }.coerceAtLeast(0)
    } else {
        0
    }
    val laterIncomplete = group.firstOrNull { idx ->
        idx > currentIndex && (completedSetsByExercise[exercises[idx].id]?.size ?: 0) < exercises[idx].sets
    }
    if (laterIncomplete != null) {
        return SupersetSetOutcome.SwitchPartnerNoRest(laterIncomplete)
    }
    val firstIncomplete = group.firstOrNull { idx ->
        (completedSetsByExercise[exercises[idx].id]?.size ?: 0) < exercises[idx].sets
    }
    return when {
        firstIncomplete == null -> SupersetSetOutcome.CompleteGroupAndAdvance(group, restSeconds = effectiveRestSec)
        firstIncomplete != currentIndex -> SupersetSetOutcome.StartRestAndJumpToStart(firstIncomplete, effectiveRestSec)
        else -> SupersetSetOutcome.StartRestStayHere(effectiveRestSec)
    }
}

// ---------------------------------------------------------------------------
// Per-Exercise Strength Curve & Body Tape Measurements
// ---------------------------------------------------------------------------

fun estimateOneRepMaxKg(weightKg: Double, reps: Int): Double {
    if (weightKg <= 0.0 || reps <= 0) return 0.0
    val r = reps.coerceIn(1, 30)
    return if (r > 1) weightKg * (1.0 + (r - 1) / 30.0) else weightKg
}

@Immutable
data class StrengthCurvePoint(
    val dateIso: String,
    val label: String,
    val value: Double,
    val weightKg: Double,
    val repsOrSeconds: Int,
)

@Immutable
data class StrengthCurveSummary(
    val metricTitle: String,
    val unitLabel: String,
    val latestDisplay: String,
    val deltaLabel: String?,
    val points: List<StrengthCurvePoint>,
)

fun computeExerciseStrengthCurve(
    history: List<ExerciseSessionPoint>,
    trackingMode: ExerciseTrackingMode,
    useMetricUnits: Boolean,
    maxPoints: Int = 12,
): StrengthCurveSummary? {
    val modeFiltered = history.filter { it.repsOrSeconds > 0 && it.dateIso.isNotBlank() && it.trackingMode == trackingMode }
    val valid = modeFiltered.ifEmpty {
        val fallbackMode = history.filter { it.repsOrSeconds > 0 && it.dateIso.isNotBlank() }.maxByOrNull { it.dateIso }?.trackingMode
            ?: return null
        history.filter { it.repsOrSeconds > 0 && it.dateIso.isNotBlank() && it.trackingMode == fallbackMode }
    }
    if (valid.isEmpty()) return null
    val effectiveMode = valid.first().trackingMode
    val isTimed = effectiveMode == ExerciseTrackingMode.TimeBased
    val isWeighted = !isTimed && valid.any { it.weightKg > 0.0 }
    val fmt = java.time.format.DateTimeFormatter.ofPattern("MMM d", java.util.Locale.US)

    fun metricValue(p: ExerciseSessionPoint): Double = when {
        isTimed -> p.repsOrSeconds.toDouble()
        isWeighted -> {
            val orm = estimateOneRepMaxKg(p.weightKg, p.repsOrSeconds)
            if (useMetricUnits) orm else orm * KgToLb
        }
        else -> p.repsOrSeconds.toDouble()
    }

    val bestPerDay = linkedMapOf<String, ExerciseSessionPoint>()
    valid.forEach { p ->
        val prev = bestPerDay[p.dateIso]
        if (prev == null || metricValue(p) > metricValue(prev)) {
            bestPerDay[p.dateIso] = p
        }
    }

    val points = bestPerDay.values
        .sortedBy { it.dateIso }
        .takeLast(maxPoints)
        .map { p ->
            val label = runCatching { LocalDate.parse(p.dateIso).format(fmt) }.getOrElse { p.dateIso }
            StrengthCurvePoint(
                dateIso = p.dateIso,
                label = label,
                value = metricValue(p),
                weightKg = p.weightKg,
                repsOrSeconds = p.repsOrSeconds,
            )
        }
    if (points.isEmpty()) return null

    val metricTitle = when {
        isTimed -> "Best Hold"
        isWeighted -> "Est. 1RM"
        else -> "Best Reps"
    }
    val unitLabel = when {
        isTimed -> "s"
        isWeighted -> if (useMetricUnits) "kg" else "lb"
        else -> "reps"
    }
    val latestVal = points.last().value.roundToInt()
    val latestDisplay = if (isTimed) "${latestVal}s" else "$latestVal $unitLabel"
    val deltaLabel = if (points.size >= 2) {
        val diff = points.last().value - points.first().value
        when {
            kotlin.math.abs(diff) < 0.5 -> "Steady"
            diff > 0 -> if (isTimed) "+${diff.roundToInt()}s" else "+${diff.roundToInt()} $unitLabel"
            else -> if (isTimed) "${diff.roundToInt()}s" else "${diff.roundToInt()} $unitLabel"
        }
    } else {
        null
    }
    return StrengthCurveSummary(
        metricTitle = metricTitle,
        unitLabel = unitLabel,
        latestDisplay = latestDisplay,
        deltaLabel = deltaLabel,
        points = points,
    )
}

enum class BodyMeasurementSite(
    val label: String,
    val defaultStartCm: Double,
    val selector: (BodyMeasurementEntry) -> Double?,
) {
    Waist("Waist", 80.0, { it.waistCm }),
    Chest("Chest", 95.0, { it.chestCm }),
    Arms("Arms", 34.0, { it.armsCm }),
    Thighs("Thighs", 55.0, { it.thighsCm }),
    Hips("Hips", 95.0, { it.hipsCm }),
}

fun computeMeasurementDeltaLabel(
    entries: List<BodyMeasurementEntry>,
    site: BodyMeasurementSite,
    useMetricUnits: Boolean,
): String? {
    val values = entries
        .sortedBy { it.dateIso }
        .mapNotNull { site.selector(it) }
    if (values.size < 2) return null
    val unit = if (useMetricUnits) "cm" else "in"
    val diffDisplay = if (useMetricUnits) {
        values.last() - values.first()
    } else {
        (values.last() - values.first()) / 2.54
    }
    if (kotlin.math.abs(diffDisplay) < 0.05) return "0 $unit"
    val rounded = (diffDisplay * 10.0).roundToInt() / 10.0
    val formatted = "%.1f".format(java.util.Locale.US, kotlin.math.abs(rounded)).trimEnd('0').trimEnd('.')
    val sign = if (rounded > 0) "+" else "-"
    return "$sign$formatted $unit"
}

// ---------------------------------------------------------------------------
// Barbell Plate Calculator
// ---------------------------------------------------------------------------

@Immutable
data class BarbellPlateBreakdown(
    val barWeightDisplay: Double,
    val unitLabel: String,
    val platesPerSide: List<Double>,
    val exactAchievedDisplay: Double,
    val remainderDisplay: Double,
    val isBarOnly: Boolean,
    val isBelowBar: Boolean,
)

private val MetricPlatesPerSideKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
private val ImperialPlatesPerSideLb = listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)
private const val KgToLb = 2.2046226
private const val MaxPlatesPerSide = 12

fun isBarbellLikeEquipment(equipment: String?): Boolean {
    val eq = equipment?.lowercase().orEmpty()
    return eq.contains("barbell") || eq.contains("ez") || eq.contains("smith")
}

fun defaultBarWeightDisplay(equipment: String?, useMetricUnits: Boolean): Double {
    val eq = equipment?.lowercase().orEmpty()
    return if (useMetricUnits) {
        when {
            eq.contains("ez") -> 10.0
            eq.contains("smith") -> 15.0
            else -> 20.0
        }
    } else {
        when {
            eq.contains("ez") -> 25.0
            eq.contains("smith") -> 35.0
            else -> 45.0
        }
    }
}

fun barWeightOptionsDisplay(useMetricUnits: Boolean): List<Double> =
    if (useMetricUnits) listOf(20.0, 15.0, 10.0) else listOf(45.0, 35.0, 25.0)

fun formatPlateWeight(value: Double): String {
    val rounded = (value * 100.0).roundToInt() / 100.0
    return if (rounded % 1.0 == 0.0) {
        rounded.roundToInt().toString()
    } else {
        "%.2f".format(java.util.Locale.US, rounded).trimEnd('0').trimEnd('.')
    }
}

fun computeBarbellPlatesPerSide(
    totalWeightKg: Double,
    barWeightDisplay: Double,
    useMetricUnits: Boolean,
): BarbellPlateBreakdown {
    val unitLabel = if (useMetricUnits) "kg" else "lb"
    val availablePlates = if (useMetricUnits) MetricPlatesPerSideKg else ImperialPlatesPerSideLb
    val totalDisplay = if (useMetricUnits) {
        (totalWeightKg * 20.0).roundToInt() / 20.0
    } else {
        (totalWeightKg * 2.20462).roundToInt().toDouble()
    }
    if (totalDisplay + 0.01 < barWeightDisplay) {
        return BarbellPlateBreakdown(
            barWeightDisplay = barWeightDisplay,
            unitLabel = unitLabel,
            platesPerSide = emptyList(),
            exactAchievedDisplay = barWeightDisplay,
            remainderDisplay = 0.0,
            isBarOnly = false,
            isBelowBar = true,
        )
    }
    val targetPerSide = (totalDisplay - barWeightDisplay) / 2.0
    if (targetPerSide < 0.01) {
        return BarbellPlateBreakdown(
            barWeightDisplay = barWeightDisplay,
            unitLabel = unitLabel,
            platesPerSide = emptyList(),
            exactAchievedDisplay = barWeightDisplay,
            remainderDisplay = 0.0,
            isBarOnly = true,
            isBelowBar = false,
        )
    }
    val plates = mutableListOf<Double>()
    var remaining = targetPerSide
    while (plates.size < MaxPlatesPerSide) {
        val next = availablePlates.firstOrNull { it <= remaining + 0.01 } ?: break
        plates.add(next)
        remaining -= next
    }
    val exactAchieved = barWeightDisplay + plates.sum() * 2.0
    val remainder = (totalDisplay - exactAchieved).coerceAtLeast(0.0)
    return BarbellPlateBreakdown(
        barWeightDisplay = barWeightDisplay,
        unitLabel = unitLabel,
        platesPerSide = plates,
        exactAchievedDisplay = exactAchieved,
        remainderDisplay = remainder,
        isBarOnly = plates.isEmpty() && remainder < 0.01,
        isBelowBar = false,
    )
}

// ---------------------------------------------------------------------------
// Warm-Up Set Generator
// ---------------------------------------------------------------------------

@Immutable
data class WarmUpSetPrescription(
    val index: Int,
    val weightKg: Double,
    val reps: Int,
    val percentOfWorking: Int,
)

fun computeWarmUpSets(
    workingWeightKg: Double,
    workingReps: Int,
    weightStepKg: Double,
    useMetricUnits: Boolean,
    equipment: String? = null,
): List<WarmUpSetPrescription> {
    if (workingWeightKg > 0.0) {
        val stepKg = if (useMetricUnits) {
            weightStepKg.coerceIn(0.5, 10.0)
        } else {
            (if (weightStepKg <= 1.5) 2.5 else 5.0) / KgToLb
        }
        val minKg = if (isBarbellLikeEquipment(equipment)) {
            val barDisplay = defaultBarWeightDisplay(equipment, useMetricUnits)
            val barKg = if (useMetricUnits) barDisplay else barDisplay / KgToLb
            if (workingWeightKg > barKg + 0.25) barKg else stepKg
        } else {
            stepKg
        }
        val upperKg = (workingWeightKg - stepKg).coerceAtLeast(minKg)
        val targets = listOf(40 to 8, 60 to 5, 80 to 3)
        val picked = mutableListOf<WarmUpSetPrescription>()
        for ((pct, reps) in targets) {
            val raw = workingWeightKg * pct / 100.0
            val snapped = (raw / stepKg).roundToInt() * stepKg
            val coerced = snapped.coerceIn(minKg, upperKg)
            val rounded = (coerced * 10.0).roundToInt() / 10.0
            if (rounded >= workingWeightKg - 0.05) continue
            if (picked.any { kotlin.math.abs(it.weightKg - rounded) < 0.05 }) continue
            picked.add(
                WarmUpSetPrescription(
                    index = picked.size + 1,
                    weightKg = rounded,
                    reps = reps,
                    percentOfWorking = pct,
                ),
            )
        }
        if (picked.isEmpty() && workingReps >= 6) {
            val w = (workingWeightKg * 10.0).roundToInt() / 10.0
            return listOf(
                WarmUpSetPrescription(
                    index = 1,
                    weightKg = w,
                    reps = (workingReps * 0.5).roundToInt().coerceIn(4, 8),
                    percentOfWorking = 100,
                ),
            )
        }
        return picked
    }

    if (workingReps < 4) return emptyList()
    if (workingReps <= 5) {
        return listOf(
            WarmUpSetPrescription(
                index = 1,
                weightKg = 0.0,
                reps = (workingReps - 2).coerceAtLeast(2),
                percentOfWorking = 60,
            ),
        )
    }
    val firstReps = (workingReps * 0.5).roundToInt().coerceAtLeast(3)
    val secondReps = (workingReps * 0.7).roundToInt().coerceAtMost(workingReps - 1)
    val result = mutableListOf(
        WarmUpSetPrescription(
            index = 1,
            weightKg = 0.0,
            reps = firstReps,
            percentOfWorking = 50,
        ),
    )
    if (secondReps > firstReps) {
        result.add(
            WarmUpSetPrescription(
                index = 2,
                weightKg = 0.0,
                reps = secondReps,
                percentOfWorking = 70,
            ),
        )
    }
    return result
}
