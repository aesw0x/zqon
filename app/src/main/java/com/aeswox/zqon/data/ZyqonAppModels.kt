package com.aeswox.zqon.data

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

enum class ExerciseTrackingMode {
    SetsReps,
    TimeBased,
}

enum class MealType(val label: String) {
    Breakfast("Breakfast"),
    Lunch("Lunch"),
    Snack("Snack"),
    Dinner("Dinner"),
}

enum class MeditationFocus(val label: String) {
    Breathwork("Breathwork"),
    PostWorkout("Post-Workout"),
    WindDown("Wind Down"),
}

enum class BodyVisualStyle(val label: String) {
    Model("3D Model"),
    MuscleMap("Muscle Map"),
}

enum class ExperienceLevel(val label: String) {
    Beginner("Beginner"),
    Intermediate("Intermediate"),
    Advanced("Advanced"),
}

enum class ThemeMode(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

enum class OnboardingGoal(val label: String) {
    BuildMuscle("Build Muscle"),
    BuildStrength("Build Strength"),
    FatLoss("Fat Loss"),
    Endurance("Endurance"),
    MartialArts("Martial Arts"),
    Mobility("Mobility"),
    Nutrition("Nutrition"),
    MentalHealth("Mental Health"),
    GeneralFitness("General Fitness"),
}

enum class PriorityMuscleGroup(
    val label: String,
    val targetId: String,
    val muscleKeywords: Set<String>,
    val antagonistTargetId: String?,
) {
    Chest(
        label = "Chest",
        targetId = "chest",
        muscleKeywords = setOf("chest", "upper chest", "lower chest", "pectorals"),
        antagonistTargetId = "back",
    ),
    Back(
        label = "Back",
        targetId = "back",
        muscleKeywords = setOf("back", "lats", "middle back", "upper back", "traps"),
        antagonistTargetId = "chest",
    ),
    Shoulders(
        label = "Shoulders",
        targetId = "shoulders",
        muscleKeywords = setOf("shoulders", "front delts", "side delts", "rear delts", "deltoids"),
        antagonistTargetId = "back",
    ),
    Biceps(
        label = "Biceps",
        targetId = "arms",
        muscleKeywords = setOf("biceps", "forearms"),
        antagonistTargetId = "arms",
    ),
    Triceps(
        label = "Triceps",
        targetId = "arms",
        muscleKeywords = setOf("triceps"),
        antagonistTargetId = "arms",
    ),
    Quads(
        label = "Quads",
        targetId = "legs_glutes",
        muscleKeywords = setOf("quadriceps", "quads"),
        antagonistTargetId = "legs_glutes",
    ),
    GlutesAndHamstrings(
        label = "Glutes & Hamstrings",
        targetId = "legs_glutes",
        muscleKeywords = setOf("glutes", "hamstrings", "abductors", "adductors"),
        antagonistTargetId = "legs_glutes",
    ),
    Calves(
        label = "Calves",
        targetId = "legs_glutes",
        muscleKeywords = setOf("calves"),
        antagonistTargetId = null,
    ),
    Core(
        label = "Core",
        targetId = "core",
        muscleKeywords = setOf("abdominals", "abs", "core", "obliques", "lower back"),
        antagonistTargetId = null,
    ),
}

enum class GymAccessMode(val label: String, val subtitle: String) {
    FullGym("Full Gym", "Barbells, cables, machines & dumbbells"),
    HomeGear("Home / Own Gear", "Pick or type the equipment you have"),
    BodyweightOnly("Bodyweight Only", "No equipment needed"),
}

enum class MartialArtBucket {
    UpperPushStriking,
    LowerKickStriking,
    PullGrappling,
    HybridFullBody,
    RecoveryFlow,
}

enum class MartialArtStyle(
    val label: String,
    val bucket: MartialArtBucket,
    val popular: Boolean,
    val isHighIntensityFatBurn: Boolean,
    val primaryMuscleHint: String,
    val exerciseId: String,
    val bagExerciseId: String? = null,
    val secondaryExerciseId: String? = null,
) {
    Boxing("Boxing", MartialArtBucket.UpperPushStriking, true, true, "Shoulders & Core", "shadow_boxing", "heavy_bag_boxing_rounds", "boxing_footwork_drills"),
    MuayThai("Muay Thai", MartialArtBucket.LowerKickStriking, true, true, "Legs, Core & Shoulders", "muay_thai_knees_elbows", "muay_thai_pads_clinch"),
    Kickboxing("Kickboxing", MartialArtBucket.LowerKickStriking, true, true, "Quads & Core", "kickboxing_heavy_bag_rounds", null, "sanda_kickboxing"),
    BJJ("BJJ", MartialArtBucket.PullGrappling, true, true, "Lats, Forearms & Core", "brazilian_jiu_jitsu"),
    Wrestling("Wrestling", MartialArtBucket.PullGrappling, true, true, "Back, Glutes & Traps", "wrestling_freestyle_greco"),
    Judo("Judo", MartialArtBucket.PullGrappling, true, true, "Lats, Forearms & Legs", "judo"),
    MMA("MMA", MartialArtBucket.HybridFullBody, true, true, "Full Body & Conditioning", "mma_mixed_martial_arts"),
    Kalaripayattu("Kalaripayattu", MartialArtBucket.LowerKickStriking, true, true, "Legs, Core & Shoulders", "kalaripayattu"),
    Karate("Karate", MartialArtBucket.LowerKickStriking, true, true, "Legs, Core & Shoulders", "karate"),
    Taekwondo("Taekwondo", MartialArtBucket.LowerKickStriking, true, true, "Quads, Glutes & Calves", "taekwondo"),
    KravMaga("Krav Maga", MartialArtBucket.HybridFullBody, false, true, "Full Body & Core", "krav_maga"),
    KungFu("Kung Fu / Wushu", MartialArtBucket.LowerKickStriking, false, true, "Legs, Core & Shoulders", "kung_fu_wushu"),
    WingChun("Wing Chun", MartialArtBucket.UpperPushStriking, false, true, "Shoulders, Triceps & Forearms", "wing_chun"),
    Capoeira("Capoeira", MartialArtBucket.LowerKickStriking, false, true, "Legs, Shoulders & Core", "capoeira"),
    Sambo("Sambo", MartialArtBucket.PullGrappling, false, true, "Lats, Forearms & Legs", "sambo"),
    TaiChi("Tai Chi", MartialArtBucket.RecoveryFlow, false, false, "Balance & Mobility", "tai_chi"),
}

enum class GoalPace(
    val label: String,
    val kgPerWeek: Double,
    val calorieDeltaAbs: Int,
    val cutPctPerWeek: Double,
    val buildSurplusKcal: Int,
) {
    Gentle("Gentle", 0.25, 250, cutPctPerWeek = 0.005, buildSurplusKcal = 150),
    Steady("Steady", 0.5, 400, cutPctPerWeek = 0.0075, buildSurplusKcal = 250),
    Focused("Focused", 0.75, 550, cutPctPerWeek = 0.010, buildSurplusKcal = 350),
}

enum class PostWorkoutMood(val label: String) {
    Drained("Drained"),
    Steady("Steady"),
    Energized("Energized"),
    Great("Great"),
}

enum class TrainingPhase(
    val label: String,
    val subtitle: String,
    val calorieDelta: Int,
    val proteinPerKg: Double,
) {
    Build("Build", "Lean surplus (+250 kcal) · ~1.8 g/kg protein", 250, 1.8),
    Maintain("Maintain", "Maintenance calories · ~1.8 g/kg protein", 0, 1.8),
    Cut("Cut", "Moderate deficit (-400 kcal) · ~2.2 g/kg protein", -400, 2.2),
}

@Immutable
data class MeditationLogEntry(
    val dateIso: String,
    val durationMinutes: Int,
    val focus: MeditationFocus,
)

@Immutable
data class CardioFitnessSnapshot(
    val vo2Max: Double? = null,
    val vo2DateIso: String? = null,
    val restingHeartRateBpm: Int? = null,
    val restingHrDateIso: String? = null,
) {
    val hasAnyData: Boolean
        get() = vo2Max != null || restingHeartRateBpm != null
}

enum class WeekStartDay(
    val label: String,
    val dayOfWeek: DayOfWeek,
) {
    Monday("Monday", DayOfWeek.MONDAY),
    Sunday("Sunday", DayOfWeek.SUNDAY),
}

@Immutable
data class SmartNutritionSuggestion(
    val bmr: Int,
    val tdee: Int,
    val calorieGoal: Int,
    val proteinGoalG: Int,
    val carbsGoalG: Int,
    val fatGoalG: Int,
    val goalSummary: String,
)

enum class TrainingFocus(
    val title: String,
    val subtitle: String,
    val iconKey: String,
) {
    BuildStrength(
        title = "Build Strength",
        subtitle = "Progressive sets, reps, and load",
        iconKey = "fitness_center",
    ),
    ConditioningHiit(
        title = "Conditioning & HIIT",
        subtitle = "Timed intervals and recovery pacing",
        iconKey = "timer",
    ),
    StayConsistent(
        title = "Stay Consistent",
        subtitle = "Balanced full-body sessions weekly",
        iconKey = "self_improvement",
    ),
}

@Immutable
data class MuscleTargetProgress(
    val id: String,
    val muscle: String,
    val completedSets: Int,
    val targetSets: Int,
)

@Immutable
data class ExerciseDefinition(
    val id: String,
    val name: String,
    val category: String,
    val muscles: List<String>,
    val equipment: String,
    val pbWeightKg: Double,
    val pbReps: Int,
    val pbDate: String,
    val formCues: List<String>,
    val primaryMuscles: List<String> = muscles.take(1),
    val secondaryMuscles: List<String> = muscles.drop(1),
    val difficulty: String = "Intermediate",
    val defaultTrackingMode: ExerciseTrackingMode = ExerciseTrackingMode.SetsReps,
    val defaultSetsOrRounds: Int = 3,
    val defaultRepsOrSeconds: Int = 12,
    val defaultWeightKg: Double = 0.0,
    val defaultRestSeconds: Int = 60,
    val iconKey: String = "fitness_center",
    val bookmarked: Boolean = false,
    val isCustom: Boolean = false,
)

@Immutable
data class ActiveWorkoutDraft(
    val routineTitle: String,
    val muscles: List<String>,
    val exercises: List<PlannedExercise>,
    val category: WorkoutCategory? = null,
    val currentIndex: Int = 0,
    val isPaused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val completedExerciseIds: Set<String> = emptySet(),
    val completedSetsByExercise: Map<String, Set<Int>> = emptyMap(),
    val setWeightsByKey: Map<String, Double> = emptyMap(),
    val setRepsByKey: Map<String, Int> = emptyMap(),
    val timerPhaseByExercise: Map<String, String> = emptyMap(),
    val currentRoundByExercise: Map<String, Int> = emptyMap(),
    val phaseRemainingByExercise: Map<String, Int> = emptyMap(),
    val phaseTotalByExercise: Map<String, Int> = emptyMap(),
    val setsRestActive: Boolean = false,
    val setsRestRemainingSec: Int = 0,
    val savedAtEpochMs: Long = 0L,
    val completedWarmUpsByExercise: Map<String, Set<Int>> = emptyMap(),
    val deloadApplied: Boolean = false,
    val deloadDismissed: Boolean = false,
    val completedTimedRoundsByExercise: Map<String, Int> = emptyMap(),
    val bestTimedWorkSecByExercise: Map<String, Int> = emptyMap(),
)

@Immutable
data class PlannedExercise(
    val id: String,
    val exerciseId: String,
    val name: String,
    val trackingMode: ExerciseTrackingMode,
    val sets: Int = 3,
    val reps: Int = 12,
    val weightKg: Double = 0.0,
    val rounds: Int = 4,
    val workSeconds: Int = 45,
    val restSeconds: Int = 60,
    val iconKey: String = "fitness_center",
    val supersetGroupId: String? = null,
) {
    fun formattedDetail(useMetricUnits: Boolean): String = when (trackingMode) {
        ExerciseTrackingMode.SetsReps -> {
            val base = "$sets sets × $reps reps"
            if (weightKg > 0.0) "$base · ${formatWeight(weightKg, useMetricUnits)}" else base
        }
        ExerciseTrackingMode.TimeBased -> {
            val roundWord = if (rounds == 1) "round" else "rounds"
            val restPart = if (restSeconds > 0) " · ${formatRestSeconds(restSeconds)} rest" else ""
            "$rounds $roundWord × ${formatDurationCompact(workSeconds)} work$restPart"
        }
    }
}

@Immutable
data class WorkoutRoutine(
    val id: String,
    val title: String,
    val level: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val gear: String,
    val muscles: List<String>,
    val exercises: List<PlannedExercise>,
    val restedLabel: String? = null,
    val iconKey: String = "fitness_center",
    val isCustom: Boolean = false,
) {
    val summarySubtitle: String
        get() = "$durationMinutes min · ${muscles.take(2).joinToString(" & ")}"
}

@Immutable
data class WeeklySplitDay(
    val key: String,
    val shortLabel: String,
    val fullName: String,
    val focusLabel: String,
    val title: String,
    val durationMinutes: Int,
    val ctaLabel: String,
    val isRecoveryOrRest: Boolean,
    val exercises: List<PlannedExercise>,
) {
    val durationBadge: String
        get() = if (durationMinutes <= 0) "Rest" else "$durationMinutes min"

    val compactDuration: String
        get() = if (durationMinutes <= 0) "Rest" else "${durationMinutes}m"
}

@Immutable
data class WeeklyPlanPreset(
    val id: String,
    val name: String,
    val description: String,
    val days: List<WeeklySplitDay>,
    val isCustom: Boolean = false,
) {
    val activeDaysCount: Int
        get() = days.count { !it.isRecoveryOrRest }

    fun matchesSplit(split: List<WeeklySplitDay>): Boolean {
        if (days.size != split.size) return false
        return days.zip(split).all { (a, b) ->
            val labelsA = computeSupersetLabels(a.exercises)
            val labelsB = computeSupersetLabels(b.exercises)
            a.key == b.key &&
                a.title == b.title &&
                a.isRecoveryOrRest == b.isRecoveryOrRest &&
                a.exercises.size == b.exercises.size &&
                a.exercises.zip(b.exercises).all { (ea, eb) ->
                    ea.exerciseId == eb.exerciseId &&
                        ea.trackingMode == eb.trackingMode &&
                        ea.sets == eb.sets &&
                        ea.reps == eb.reps &&
                        ea.weightKg == eb.weightKg &&
                        ea.rounds == eb.rounds &&
                        ea.workSeconds == eb.workSeconds &&
                        ea.restSeconds == eb.restSeconds &&
                        labelsA[ea.id] == labelsB[eb.id]
                }
        }
    }
}

@Immutable
data class ExercisePersonalBest(
    val weightKg: Double,
    val reps: Int,
    val dateLabel: String,
    val trackingMode: ExerciseTrackingMode = ExerciseTrackingMode.SetsReps,
)

@Immutable
data class ExerciseLastSession(
    val weightKg: Double,
    val repsOrSeconds: Int,
    val setsCompleted: Int,
    val targetSets: Int,
    val targetReps: Int,
    val dateIso: String,
    val allSetsMetTarget: Boolean = true,
)

@Immutable
data class ExerciseSessionPoint(
    val dateIso: String,
    val weightKg: Double,
    val repsOrSeconds: Int,
    val trackingMode: ExerciseTrackingMode = ExerciseTrackingMode.SetsReps,
)

@Immutable
data class ProgressiveOverloadSuggestion(
    val lastSummary: String,
    val targetSummary: String,
    val suggestedWeightKg: Double,
    val suggestedReps: Int,
    val isWeightIncrease: Boolean,
)

fun computeProgressiveOverload(
    last: ExerciseLastSession?,
    pb: ExercisePersonalBest?,
    planned: PlannedExercise,
    weightStepKg: Double,
    useMetricUnits: Boolean,
    trainingFocus: TrainingFocus = TrainingFocus.BuildStrength,
    onboardingGoals: Set<OnboardingGoal> = emptySet(),
    experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
): ProgressiveOverloadSuggestion? {
    if (planned.trackingMode != ExerciseTrackingMode.SetsReps) return null
    if (last == null) return null

    fun fmt(weightKg: Double, reps: Int): String {
        val w = if (weightKg > 0.0) formatWeight(weightKg, useMetricUnits) else "BW"
        return "$w × $reps"
    }

    val stepKg = if (useMetricUnits) {
        weightStepKg.coerceIn(0.5, 10.0)
    } else {
        5.0 / 2.2046226
    }
    val targetSets = last.targetSets.coerceAtLeast(1)
    val targetReps = last.targetReps.coerceAtLeast(1)
    val hitAllSets = last.allSetsMetTarget && last.setsCompleted >= targetSets && last.repsOrSeconds >= targetReps

    val pureStrength = OnboardingGoal.BuildStrength in onboardingGoals &&
        OnboardingGoal.BuildMuscle !in onboardingGoals &&
        OnboardingGoal.Endurance !in onboardingGoals
    val pureEndurance = (OnboardingGoal.Endurance in onboardingGoals &&
        OnboardingGoal.BuildStrength !in onboardingGoals &&
        OnboardingGoal.BuildMuscle !in onboardingGoals) ||
        (onboardingGoals.isEmpty() && trainingFocus == TrainingFocus.ConditioningHiit)

    val bumpRepThreshold = when {
        pureStrength -> targetReps.coerceAtLeast(6)
        pureEndurance -> (targetReps + 3).coerceAtLeast(15)
        experienceLevel == ExperienceLevel.Beginner -> (targetReps + 1).coerceAtLeast(10)
        else -> (targetReps + 2).coerceAtLeast(12)
    }
    val bumpResetReps = when {
        pureStrength -> (targetReps - 2).coerceIn(5, 8)
        pureEndurance -> (targetReps - 2).coerceIn(12, 18)
        experienceLevel == ExperienceLevel.Beginner -> (targetReps - 2).coerceIn(6, 12)
        else -> (targetReps - 2).coerceIn(6, 15)
    }

    val readyForWeightBump = hitAllSets && last.weightKg > 0.0 && last.repsOrSeconds >= bumpRepThreshold

    val nextWeight: Double
    val nextReps: Int
    val targetSummary: String
    val isWeightIncrease: Boolean

    when {
        readyForWeightBump -> {
            nextWeight = ((last.weightKg + stepKg) * 10.0).roundToInt() / 10.0
            nextReps = bumpResetReps
            targetSummary = "Bump to ${fmt(nextWeight, nextReps)}"
            isWeightIncrease = true
        }
        hitAllSets -> {
            nextWeight = last.weightKg
            nextReps = (last.repsOrSeconds + 1).coerceAtMost(200)
            targetSummary = "Aim for ${fmt(nextWeight, nextReps)}"
            isWeightIncrease = false
        }
        else -> {
            nextWeight = last.weightKg
            nextReps = last.repsOrSeconds.coerceAtLeast(planned.reps).coerceAtMost(200)
            targetSummary = "Match ${fmt(nextWeight, nextReps)}"
            isWeightIncrease = false
        }
    }

    return ProgressiveOverloadSuggestion(
        lastSummary = "Last: ${fmt(last.weightKg, last.repsOrSeconds)}",
        targetSummary = targetSummary,
        suggestedWeightKg = nextWeight,
        suggestedReps = nextReps,
        isWeightIncrease = isWeightIncrease,
    )
}

@Immutable
data class LoggedExercisePerformance(
    val exerciseId: String,
    val maxWeightKg: Double,
    val maxRepsOrSeconds: Int,
    val trackingMode: ExerciseTrackingMode,
    val completedSets: Int = 0,
    val targetSets: Int = 0,
    val targetReps: Int = 0,
    val allSetsMetTarget: Boolean = true,
)

@Immutable
data class CompletedWorkoutLog(
    val id: String,
    val dateIso: String, // YYYY-MM-DD
    val dayBadge: String,
    val title: String,
    val durationMinutes: Int,
    val setsCompleted: Int,
    val calories: Int,
    val muscles: List<String>,
    val exerciseSets: Map<String, Int> = emptyMap(),
    val category: WorkoutCategory = WorkoutCategory.Strength,
    val totalVolumeKg: Double = 0.0,
    val mood: PostWorkoutMood? = null,
) {
    fun parsedDate(): LocalDate? = runCatching { LocalDate.parse(dateIso) }.getOrNull()

    fun weekOffsetFrom(
        today: LocalDate = LocalDate.now(),
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): Int {
        val logDate = parsedDate() ?: return 0
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val logWeekStart = logDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        return ChronoUnit.WEEKS.between(logWeekStart, currentWeekStart).toInt()
    }
}

@Immutable
data class SleepLogEntry(
    val dateIso: String,
    val durationMinutes: Int,
    val score: Int,
    val bedtime: String,
    val wakeTime: String,
    val deepPct: Int = 0,
    val remPct: Int = 0,
    val lightPct: Int = 0,
    val awakePct: Int = 0,
)

@Immutable
data class SleepState(
    val durationMinutes: Int,
    val score: Int,
    val bedtime: String,
    val wakeTime: String,
    val deepPct: Int,
    val remPct: Int,
    val lightPct: Int,
    val awakePct: Int,
    val weeklyMinutes: List<Int>, // Mon..Sun
    val targetMinutes: Int,
    val windDownTime: String,
    val logs: List<SleepLogEntry> = emptyList(),
    val currentDateIso: String = LocalDate.now().toString(),
) {
    val formattedDuration: String
        get() = "${durationMinutes / 60}h ${durationMinutes % 60}m"

    val formattedTarget: String
        get() {
            val h = targetMinutes / 60
            val m = targetMinutes % 60
            return "${h}h ${m.toString().padStart(2, '0')}m"
        }

    val targetProgressFraction: Float
        get() = if (targetMinutes <= 0) 0f else (durationMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f)

    val averageWeeklyFormatted: String
        get() {
            val nonZero = weeklyMinutes.filter { it > 0 }
            val avg = if (nonZero.isEmpty()) 0 else nonZero.average().roundToInt()
            return "${avg / 60}h ${avg % 60}m"
        }
}

@Immutable
data class FoodCatalogItem(
    val id: String,
    val name: String,
    val servingLabel: String,
    val servingGrams: Int = 100,
    val caloriesPerServing: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val suggestedMeals: List<MealType> = MealType.entries,
)

@Immutable
data class LoggedFoodEntry(
    val id: String,
    val dateIso: String = LocalDate.now().toString(),
    val mealType: MealType,
    val name: String,
    val servings: Double,
    val servingLabel: String,
    val gramsLogged: Int? = null,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)

@Immutable
data class SavedMealItem(
    val name: String,
    val servings: Double,
    val servingLabel: String,
    val gramsLogged: Int? = null,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)

@Immutable
data class SavedMealCombo(
    val id: String,
    val name: String,
    val defaultMealType: MealType = MealType.Breakfast,
    val items: List<SavedMealItem>,
) {
    val totalCalories: Int get() = items.sumOf { it.calories }
    val totalProteinG: Int get() = items.sumOf { it.proteinG }
    val totalCarbsG: Int get() = items.sumOf { it.carbsG }
    val totalFatG: Int get() = items.sumOf { it.fatG }
}

fun LoggedFoodEntry.toSavedMealItem(): SavedMealItem = SavedMealItem(
    name = name,
    servings = servings,
    servingLabel = servingLabel,
    gramsLogged = gramsLogged,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
)

fun buildSavedMealEntries(
    combo: SavedMealCombo,
    mealType: MealType = combo.defaultMealType,
    dateIso: String = LocalDate.now().toString(),
): List<LoggedFoodEntry> = combo.items.map { item ->
    LoggedFoodEntry(
        id = "food_${java.util.UUID.randomUUID()}",
        dateIso = dateIso,
        mealType = mealType,
        name = item.name,
        servings = item.servings.coerceAtLeast(0.05),
        servingLabel = item.servingLabel,
        gramsLogged = item.gramsLogged,
        calories = item.calories.coerceAtLeast(0),
        proteinG = item.proteinG.coerceAtLeast(0),
        carbsG = item.carbsG.coerceAtLeast(0),
        fatG = item.fatG.coerceAtLeast(0),
    )
}

@Immutable
data class FoodState(
    val calorieGoal: Int,
    val proteinGoalG: Int,
    val carbsGoalG: Int,
    val fatGoalG: Int,
    val entries: List<LoggedFoodEntry>,
    val catalog: List<FoodCatalogItem>,
    val savedMeals: List<SavedMealCombo> = emptyList(),
    val currentDateIso: String = LocalDate.now().toString(),
) {
    fun entriesForDate(dateIso: String = currentDateIso): List<LoggedFoodEntry> =
        entries.filter { it.dateIso == dateIso }

    fun caloriesOnDate(dateIso: String = currentDateIso): Int =
        entriesForDate(dateIso).sumOf { it.calories }

    fun proteinOnDate(dateIso: String = currentDateIso): Int =
        entriesForDate(dateIso).sumOf { it.proteinG }

    fun carbsOnDate(dateIso: String = currentDateIso): Int =
        entriesForDate(dateIso).sumOf { it.carbsG }

    fun fatOnDate(dateIso: String = currentDateIso): Int =
        entriesForDate(dateIso).sumOf { it.fatG }

    val totalCalories: Int get() = caloriesOnDate(currentDateIso)
    val totalProteinG: Int get() = proteinOnDate(currentDateIso)
    val totalCarbsG: Int get() = carbsOnDate(currentDateIso)
    val totalFatG: Int get() = fatOnDate(currentDateIso)
    val caloriesRemaining: Int get() = (calorieGoal - totalCalories).coerceAtLeast(0)

    fun entriesFor(mealType: MealType, dateIso: String = currentDateIso): List<LoggedFoodEntry> =
        entries.filter { it.dateIso == dateIso && it.mealType == mealType }

    fun caloriesFor(mealType: MealType, dateIso: String = currentDateIso): Int =
        entries.filter { it.dateIso == dateIso && it.mealType == mealType }.sumOf { it.calories }

    fun hasEntriesOn(dateIso: String): Boolean = entries.any { it.dateIso == dateIso }
}

@Immutable
data class WaterLogEntry(
    val id: String,
    val dateIso: String = LocalDate.now().toString(),
    val amountMl: Int,
    val timeLabel: String,
)

@Immutable
data class HydrationState(
    val goalMl: Int,
    val entries: List<WaterLogEntry>,
    val currentDateIso: String = LocalDate.now().toString(),
) {
    val todayEntries: List<WaterLogEntry>
        get() = entries.filter { it.dateIso == currentDateIso }

    val totalMl: Int get() = todayEntries.sumOf { it.amountMl }
    val rawProgressFraction: Float get() = if (goalMl <= 0) 0f else (totalMl.toFloat() / goalMl).coerceAtLeast(0f)
    val progressFraction: Float get() = rawProgressFraction.coerceIn(0f, 1f)
    val percentComplete: Int get() = (rawProgressFraction * 100f).roundToInt()
}

@Immutable
data class DailyStepsEntry(
    val dateIso: String,
    val sensorSteps: Int = 0,
    val manualSteps: Int = 0,
    val healthConnectSteps: Int? = null,
) {
    val totalSteps: Int
        get() = (maxOf(sensorSteps, healthConnectSteps ?: 0) + manualSteps).coerceAtLeast(0)
}

@Immutable
data class StepsState(
    val dailyGoal: Int = 8000,
    val entries: List<DailyStepsEntry> = emptyList(),
    val lastRawSensorSteps: Int? = null,
    val lastSensorDateIso: String? = null,
    val currentDateIso: String = LocalDate.now().toString(),
) {
    val todayEntry: DailyStepsEntry
        get() = entries.firstOrNull { it.dateIso == currentDateIso } ?: DailyStepsEntry(currentDateIso)

    val todaySteps: Int get() = todayEntry.totalSteps
    val todaySensorSteps: Int get() = todayEntry.sensorSteps
    val todayManualSteps: Int get() = todayEntry.manualSteps
    val todayHealthConnectSteps: Int get() = todayEntry.healthConnectSteps ?: 0

    val rawProgressFraction: Float
        get() = if (dailyGoal <= 0) 0f else (todaySteps.toFloat() / dailyGoal).coerceAtLeast(0f)

    val progressFraction: Float
        get() = rawProgressFraction.coerceIn(0f, 1f)

    val percentComplete: Int get() = (rawProgressFraction * 100f).roundToInt()

    fun estimatedDistanceKm(heightCm: Int): Double {
        val strideKmPerStep = (heightCm.coerceIn(120, 230) * 0.415) / 100_000.0
        return todaySteps * strideKmPerStep
    }

    fun estimatedCalories(bodyWeightKg: Double): Int =
        (todaySteps * 0.04 * (bodyWeightKg.coerceIn(35.0, 200.0) / 70.0)).roundToInt()

    fun weeklyDailySteps(firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY): List<Pair<String, Int>> {
        val today = runCatching { LocalDate.parse(currentDateIso) }.getOrElse { LocalDate.now() }
        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val byDate = entries.associateBy { it.dateIso }
        return (0..6).map { offset ->
            val d = weekStart.plusDays(offset.toLong())
            val label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US)
            label to (byDate[d.toString()]?.totalSteps ?: 0)
        }
    }
}

@Immutable
data class WeightLogEntry(
    val dateIso: String,
    val weightKg: Double,
)

@Immutable
data class BodyMeasurementEntry(
    val dateIso: String,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armsCm: Double? = null,
    val thighsCm: Double? = null,
    val hipsCm: Double? = null,
) {
    val hasAnyValue: Boolean
        get() = waistCm != null || chestCm != null || armsCm != null || thighsCm != null || hipsCm != null
}

fun formatBodyMeasurement(cm: Double, useMetricUnits: Boolean): String {
    val display = if (useMetricUnits) cm else cm / 2.54
    val formatted = "%.1f".format(Locale.US, display).trimEnd('0').trimEnd('.')
    return "$formatted ${if (useMetricUnits) "cm" else "in"}"
}

@Immutable
data class MeditationState(
    val streakDays: Int,
    val totalSessionsLogged: Int,
    val selectedDurationMinutes: Int,
    val selectedFocus: MeditationFocus,
    val lastSessionDateIso: String? = null,
    val recentLogs: List<MeditationLogEntry> = emptyList(),
) {
    fun thisWeekCooldownMinutes(
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): Int {
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        return recentLogs.sumOf { entry ->
            if (entry.focus != MeditationFocus.PostWorkout) return@sumOf 0
            val d = runCatching { LocalDate.parse(entry.dateIso) }.getOrNull() ?: return@sumOf 0
            val logWeekStart = d.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
            if (ChronoUnit.WEEKS.between(logWeekStart, currentWeekStart) == 0L) entry.durationMinutes else 0
        }
    }
}

@Immutable
data class UserPreferencesState(
    val darkMode: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
    val reduceMotion: Boolean = false,
    val useMetricUnits: Boolean = true,
    val restTimerSound: Boolean = true,
    val intervalAudioCues: Boolean = true,
    val hapticFeedback: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val autoStartRestTimer: Boolean = true,
    val weightStepKg: Double = 2.5,
    val weekStartDay: WeekStartDay = WeekStartDay.Monday,
    val defaultRestSeconds: Int = 60,
    val healthSync: Boolean = true,
    val healthConnectReadEnabled: Boolean = true,
    val healthConnectWriteEnabled: Boolean = true,
    val lastHealthConnectSyncLabel: String? = null,
    val lastCalorieCheckInDateIso: String? = null,
    val dismissedGoalNudges: Map<String, String> = emptyMap(),
    val lastNudgeDismissedDateIso: String? = null,
    val workoutReminders: Boolean = true,
    val weeklySummaryNotifications: Boolean = true,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val mealReminders: Boolean = true,
    val hydrationReminders: Boolean = true,
    val hydrationIntervalHours: Int = 3,
    val weeklyGoal: Int = 4,
    val hasCompletedOnboarding: Boolean = false,
    val hasSeenPermissionsPrompt: Boolean = false,
    val trainingFocus: TrainingFocus = TrainingFocus.BuildStrength,
    val trainingPhase: TrainingPhase = TrainingPhase.Maintain,
    val athleteGender: AthleteGender = AthleteGender.Male,
    val bodyVisualStyle: BodyVisualStyle = BodyVisualStyle.MuscleMap,
    val onboardingGoals: Set<OnboardingGoal> = emptySet(),
    val gymAccessMode: GymAccessMode = GymAccessMode.FullGym,
    val ownedEquipment: Set<String> = emptySet(),
    val selectedMartialArts: Set<MartialArtStyle> = emptySet(),
    val priorityMuscles: Set<PriorityMuscleGroup> = emptySet(),
    val goalPace: GoalPace = GoalPace.Steady,
    val trainingDayFueling: Boolean = false,
)

@Immutable
data class ZyqonAppState(
    val currentDateIso: String = LocalDate.now().toString(),
    val userName: String,
    val userEmail: String,
    val userTier: String,
    val totalLifetimeWorkouts: Int,
    val streakDays: Int,
    val lastWorkoutDateIso: String? = null,
    val bodyWeightKg: Double,
    val heightCm: Int = 175,
    val ageYears: Int = 26,
    val birthdayIso: String? = null,
    val targetWeightKg: Double = 70.0,
    val experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
    val routines: List<WorkoutRoutine>,
    val exerciseLibrary: List<ExerciseDefinition>,
    val exercisePbs: Map<String, ExercisePersonalBest> = emptyMap(),
    val lastExerciseSessions: Map<String, ExerciseLastSession> = emptyMap(),
    val exerciseNotes: Map<String, String> = emptyMap(),
    val exerciseHistory: Map<String, List<ExerciseSessionPoint>> = emptyMap(),
    val weeklySplit: List<WeeklySplitDay>,
    val weeklyPresets: List<WeeklyPlanPreset> = emptyList(),
    val activeWeeklyPresetId: String? = null,
    val history: List<CompletedWorkoutLog>,
    val muscleTargets: List<MuscleTargetProgress>,
    val sleep: SleepState,
    val food: FoodState,
    val hydration: HydrationState,
    val steps: StepsState = StepsState(),
    val weightHistory: List<WeightLogEntry> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntry> = emptyList(),
    val meditation: MeditationState,
    val cardioFitness: CardioFitnessSnapshot = CardioFitnessSnapshot(),
    val preferences: UserPreferencesState,
) {
    val currentDate: LocalDate
        get() = runCatching { LocalDate.parse(currentDateIso) }.getOrElse { LocalDate.now() }

    val thisWeekLogs: List<CompletedWorkoutLog>
        get() = history.filter { it.weekOffsetFrom(currentDate, preferences.weekStartDay.dayOfWeek) == 0 }

    val lastWeekLogs: List<CompletedWorkoutLog>
        get() = history.filter { it.weekOffsetFrom(currentDate, preferences.weekStartDay.dayOfWeek) == 1 }

    val thisWeekWorkoutsCount: Int
        get() = thisWeekLogs.size

    val thisWeekTotalMinutes: Int
        get() = thisWeekLogs.sumOf { it.durationMinutes }

    val lastWeekTotalMinutes: Int
        get() = lastWeekLogs.sumOf { it.durationMinutes }

    val thisWeekTotalCalories: Int
        get() = thisWeekLogs.sumOf { it.calories }

    val thisWeekTotalSets: Int
        get() = thisWeekLogs.sumOf { it.setsCompleted }

    val thisWeekTotalVolumeKg: Double
        get() = thisWeekLogs.sumOf { it.totalVolumeKg }

    val thisWeekStrengthDays: Int
        get() = thisWeekLogs
            .filter { it.category == WorkoutCategory.Strength || it.category == WorkoutCategory.Core }
            .map { it.dateIso }
            .distinct()
            .size

    val thisWeekStrengthMinutes: Int
        get() = thisWeekLogs
            .filter { it.category == WorkoutCategory.Strength || it.category == WorkoutCategory.Core }
            .sumOf { it.durationMinutes }

    val thisWeekHiitMinutes: Int
        get() = thisWeekLogs
            .filter { it.category == WorkoutCategory.HIIT }
            .sumOf { it.durationMinutes }

    val thisWeekMobilityMinutes: Int
        get() = thisWeekLogs
            .filter { it.category == WorkoutCategory.Mobility }
            .sumOf { it.durationMinutes } +
            meditation.thisWeekCooldownMinutes(currentDate, preferences.weekStartDay.dayOfWeek)

    val thisWeekWalkingAerobicMinutes: Int
        get() = steps.weeklyDailySteps(preferences.weekStartDay.dayOfWeek)
            .sumOf { (_, daySteps) -> ((daySteps - 2500).coerceAtLeast(0)) / 100 }

    val thisWeekWhoAerobicMinutes: Int
        get() = (thisWeekHiitMinutes * 2) + thisWeekWalkingAerobicMinutes

    val todayWorkoutMinutes: Int
        get() = history.filter { it.dateIso == currentDateIso }.sumOf { it.durationMinutes }

    val todayWalkingActiveMinutes: Int
        get() = ((steps.todaySteps - 2500).coerceAtLeast(0)) / 100

    val todayActiveMinutes: Int
        get() = todayWorkoutMinutes + todayWalkingActiveMinutes

    val dailyActiveMinutesGoal: Int
        get() = 30

    val todayActiveMinutesProgress: Float
        get() = (todayActiveMinutes.toFloat() / dailyActiveMinutesGoal).coerceAtLeast(0f)

    val muscleTargetsCompletedSets: Int
        get() = muscleTargets.sumOf { it.completedSets }

    val muscleTargetsGoalSets: Int
        get() = muscleTargets.sumOf { it.targetSets }.coerceAtLeast(1)

    val activeSplitDaysCount: Int
        get() = weeklySplit.count { !it.isRecoveryOrRest }

    val todaySplitDay: WeeklySplitDay
        get() {
            val todayKey = dayKeyFor(currentDate.dayOfWeek)
            return weeklySplit.firstOrNull { it.key == todayKey } ?: weeklySplit.first()
        }

    fun tomorrowSplitDay(): WeeklySplitDay {
        val tomorrowKey = dayKeyFor(currentDate.plusDays(1).dayOfWeek)
        return weeklySplit.firstOrNull { it.key == tomorrowKey } ?: weeklySplit.first()
    }

    val activeMuscleGroupsCount: Int
        get() = muscleTargets.count { it.completedSets > 0 }

    val bmi: Double
        get() {
            val heightM = (heightCm / 100.0).coerceAtLeast(0.5)
            return bodyWeightKg / (heightM * heightM)
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }

    fun weeklyDailyMinutes(): List<Pair<String, Int>> {
        val grouped = thisWeekLogs.groupBy { it.dayBadge.uppercase() }
            .mapValues { (_, logs) -> logs.sumOf { it.durationMinutes } }
        val base = listOf(
            "M" to (grouped["MON"] ?: 0),
            "T" to (grouped["TUE"] ?: 0),
            "W" to (grouped["WED"] ?: 0),
            "T" to (grouped["THU"] ?: 0),
            "F" to (grouped["FRI"] ?: 0),
            "S" to (grouped["SAT"] ?: 0),
        )
        return if (preferences.weekStartDay == WeekStartDay.Sunday) {
            listOf("S" to (grouped["SUN"] ?: 0)) + base
        } else {
            base + ("S" to (grouped["SUN"] ?: 0))
        }
    }

    fun restedLabelForRoutine(routine: WorkoutRoutine, today: LocalDate = currentDate): String {
        val routineMusclesLower = routine.muscles.map { it.lowercase() }.toSet()
        val lastMatching = history.firstOrNull { log ->
            log.title.equals(routine.title, ignoreCase = true) ||
                log.muscles.any { it.lowercase() in routineMusclesLower }
        }
        val logDate = lastMatching?.parsedDate() ?: return "Ready to train"
        val days = ChronoUnit.DAYS.between(logDate, today).toInt().coerceAtLeast(0)
        return when {
            days == 0 -> "Trained today"
            days == 1 -> "Rested 1 day"
            days in 2..14 -> "Rested $days days"
            else -> "Ready to train"
        }
    }

    fun recommendedRoutine(): WorkoutRoutine? {
        if (routines.isEmpty()) return null
        if (routines.size == 1) return routines.first()
        val ratioByTarget = muscleTargets.associate { target ->
            target.id to (target.completedSets.toFloat() / target.targetSets.coerceAtLeast(1))
        }
        val priorityTargetIds = preferences.priorityMuscles.map { it.targetId }.toSet()
        return routines.minByOrNull { routine ->
            val matchedRatios = routine.muscles.mapNotNull { muscle ->
                val targetId = targetIdForMuscleName(muscle)
                targetId?.let { ratioByTarget[it] }
            }
            val baseRatio = matchedRatios.minOrNull() ?: 1f
            val hitsPriority = priorityTargetIds.isNotEmpty() && routine.muscles.any { muscle ->
                targetIdForMuscleName(muscle) in priorityTargetIds
            }
            if (hitsPriority) baseRatio - 0.15f else baseRatio
        } ?: routines.first()
    }

    fun muscleTargetById(id: String): MuscleTargetProgress? = muscleTargets.firstOrNull { it.id == id }

    fun routineById(id: String): WorkoutRoutine? = routines.firstOrNull { it.id == id }

    fun exerciseById(id: String): ExerciseDefinition? {
        val def = exerciseLibrary.firstOrNull { it.id == id } ?: return null
        val pb = exercisePbs[id] ?: return def
        return def.copy(
            pbWeightKg = pb.weightKg,
            pbReps = pb.reps,
            pbDate = pb.dateLabel,
        )
    }

    fun priorityExerciseIds(): Set<String> = buildSet {
        exerciseLibrary.forEach { if (it.isCustom || it.bookmarked) add(it.id) }
        routines.forEach { r -> r.exercises.forEach { add(it.exerciseId) } }
        weeklySplit.forEach { d -> d.exercises.forEach { add(it.exerciseId) } }
        exercisePbs.forEach { (id, pb) -> if (pb.reps > 0 || pb.weightKg > 0.0) add(id) }
    }

    fun splitDayByKey(key: String): WeeklySplitDay =
        weeklySplit.firstOrNull { it.key == key } ?: weeklySplit.first()
}

fun dayKeyFor(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "mon"
    DayOfWeek.TUESDAY -> "tue"
    DayOfWeek.WEDNESDAY -> "wed"
    DayOfWeek.THURSDAY -> "thu"
    DayOfWeek.FRIDAY -> "fri"
    DayOfWeek.SATURDAY -> "sat"
    DayOfWeek.SUNDAY -> "sun"
}

fun targetIdForMuscleName(muscle: String): String? {
    val m = muscle.trim().lowercase()
    return when {
        "chest" in m -> "chest"
        "back" in m || "lat" in m || "trap" in m -> "back"
        "shoulder" in m || "delt" in m -> "shoulders"
        "arm" in m || "bicep" in m || "tricep" in m || "forearm" in m -> "arms"
        "core" in m || "ab" in m || "oblique" in m -> "core"
        "leg" in m || "glute" in m || "quad" in m || "hamstring" in m ||
            "calf" in m || "calves" in m || "abductor" in m || "adductor" in m -> "legs_glutes"
        else -> null
    }
}

fun estimateRoutineDurationMinutes(exercises: List<PlannedExercise>): Int {
    if (exercises.isEmpty()) return 0
    val exerciseSeconds = exercises.sumOf { ex ->
        when (ex.trackingMode) {
            ExerciseTrackingMode.SetsReps -> {
                val sets = ex.sets.coerceAtLeast(1)
                sets * 40 + (sets - 1) * ex.restSeconds.coerceAtLeast(0)
            }
            ExerciseTrackingMode.TimeBased -> {
                val rounds = ex.rounds.coerceAtLeast(1)
                rounds * ex.workSeconds.coerceAtLeast(1) + (rounds - 1) * ex.restSeconds.coerceAtLeast(0)
            }
        }
    }
    val transitionSeconds = (exercises.size - 1).coerceAtLeast(0) * 30
    return ((exerciseSeconds + transitionSeconds + 30) / 60).coerceAtLeast(1)
}

fun formatWeight(kg: Double, useMetricUnits: Boolean): String {
    return if (useMetricUnits) {
        if (kg % 1.0 == 0.0) "${kg.toInt()} kg" else "${"%.1f".format(kg)} kg"
    } else {
        val lb = (kg * 2.20462).roundToInt()
        "$lb lb"
    }
}

fun formatVolume(volumeKg: Double, useMetricUnits: Boolean): String {
    return if (useMetricUnits) {
        "${formatCommaNumber(volumeKg.roundToInt())} kg"
    } else {
        val lb = (volumeKg * 2.20462).roundToInt()
        "${formatCommaNumber(lb)} lb"
    }
}

fun formatRestSeconds(seconds: Int): String = when {
    seconds <= 0 -> "Off"
    seconds == 180 -> "3m"
    seconds == 120 -> "2m"
    else -> "${seconds}s"
}

fun formatDurationCompact(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    if (safe < 60) return "${safe}s"
    if (safe >= 3600) {
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return when {
            m == 0 && s == 0 -> "${h}h"
            s == 0 -> "${h}h ${m}m"
            else -> "${h}h ${m}m ${s}s"
        }
    }
    val m = safe / 60
    val s = safe % 60
    return if (s == 0) "${m}m" else "${m}m ${s}s"
}

fun inferWorkoutCategory(
    title: String,
    muscles: List<String> = emptyList(),
    exercises: List<PlannedExercise> = emptyList(),
    exerciseLookup: ((String) -> ExerciseDefinition?)? = null,
): WorkoutCategory {
    val normTitle = title.lowercase(Locale.US)
    val stretchTitleMatch = listOf("mobility", "stretch", "recovery", "yoga", "flow", "cooldown", "tai chi")
        .any { it in normTitle }
    val hiitTitleMatch = listOf("hiit", "cardio", "conditioning", "circuit", "sprint", "metcon")
        .any { it in normTitle }
    val coreTitleMatch = listOf("core", "abs", "plank").any { it in normTitle }

    val defs = if (exerciseLookup != null) {
        exercises.mapNotNull { exerciseLookup(it.exerciseId) }
    } else {
        emptyList()
    }
    val stretchingCount = defs.count { it.category.equals("Stretching", ignoreCase = true) }
    val timeBasedCount = exercises.count { it.trackingMode == ExerciseTrackingMode.TimeBased }

    return when {
        stretchTitleMatch || (defs.isNotEmpty() && stretchingCount * 2 >= defs.size) -> WorkoutCategory.Mobility
        hiitTitleMatch || (exercises.isNotEmpty() && timeBasedCount * 2 > exercises.size && stretchingCount == 0) -> {
            WorkoutCategory.HIIT
        }
        coreTitleMatch || (muscles.isNotEmpty() && muscles.all { it.equals("Core", ignoreCase = true) || it.equals("Abdominals", ignoreCase = true) }) -> {
            WorkoutCategory.Core
        }
        else -> WorkoutCategory.Strength
    }
}

fun formatHeight(cm: Int, useMetricUnits: Boolean): String {
    return if (useMetricUnits) {
        "$cm cm"
    } else {
        val totalInches = (cm / 2.54).roundToInt()
        val feet = totalInches / 12
        val inches = totalInches % 12
        "$feet'$inches\""
    }
}

fun formatCommaNumber(value: Int): String {
    val s = value.toString()
    if (s.length <= 3) return s
    val sb = StringBuilder()
    var count = 0
    for (i in s.length - 1 downTo 0) {
        sb.append(s[i])
        count++
        if (count % 3 == 0 && i > 0) sb.append(',')
    }
    return sb.reverse().toString()
}

fun formatWaterVolume(ml: Int, useMetricUnits: Boolean): String = if (useMetricUnits) {
    "${formatCommaNumber(ml)} ml"
} else {
    val oz = (ml / 29.5735).roundToInt().coerceAtLeast(0)
    "$oz oz"
}

fun formatWaterGoal(ml: Int, useMetricUnits: Boolean): String = if (useMetricUnits) {
    "%.1f L".format(ml / 1000f)
} else {
    val oz = (ml / 29.5735).roundToInt().coerceAtLeast(0)
    "$oz oz"
}

fun formatDistance(km: Double, useMetricUnits: Boolean): String = if (useMetricUnits) {
    "%.1f km".format(km)
} else {
    "%.1f mi".format(km * 0.621371)
}

fun formatClock12h(hour24: Int, minute: Int): String {
    val normH = ((hour24 % 24) + 24) % 24
    val normM = ((minute % 60) + 60) % 60
    val period = if (normH < 12) "AM" else "PM"
    val h12 = when {
        normH == 0 -> 12
        normH > 12 -> normH - 12
        else -> normH
    }
    return "$h12:${normM.toString().padStart(2, '0')} $period"
}

/**
 * Returns the reference body weight used for protein & hydration scaling.
 * For BMI > 27.5, uses clinical Adjusted Body Weight (IBW + 0.4 * (TBW - IBW))
 * to avoid over-prescribing protein on excess adipose tissue while still
 * supporting adaptive lean mass (ISSN 2017 / clinical sports dietetics).
 */
fun referenceBodyWeightKg(bodyWeightKg: Double, heightCm: Int): Double {
    val safeHeightCm = heightCm.coerceIn(120, 230)
    val heightM = safeHeightCm / 100.0
    val bmi = bodyWeightKg / (heightM * heightM)
    if (bmi <= 27.5) return bodyWeightKg
    val ibw = 24.0 * heightM * heightM
    val adjBw = ibw + 0.4 * (bodyWeightKg - ibw)
    return adjBw.coerceIn(ibw, bodyWeightKg)
}

/**
 * Estimates workout energy expenditure using 2024 Compendium of Physical Activities METs
 * and the ACSM metabolic equation: kcal/min = MET * 3.5 * bodyWeightKg / 200.
 */
fun estimateWorkoutCalories(
    category: WorkoutCategory,
    bodyWeightKg: Double,
    elapsedSeconds: Int,
    setsDone: Int,
    routineTitle: String = "",
): Int {
    if (setsDone <= 0 && elapsedSeconds < 10) return 0
    val normTitle = routineTitle.lowercase()
    val isCombat = listOf(
        "boxing",
        "kickboxing",
        "muay thai",
        "bjj",
        "judo",
        "karate",
        "taekwondo",
        "wrestling",
        "mma",
        "kalaripayattu",
        "martial",
        "shadowbox",
        "heavy bag",
    ).any { it in normTitle }
    val met = when {
        isCombat -> 7.8
        category == WorkoutCategory.HIIT -> 8.0
        category == WorkoutCategory.Strength -> 4.5
        category == WorkoutCategory.Core -> 3.8
        category == WorkoutCategory.Mobility -> 2.8
        else -> 4.5
    }
    val minutes = elapsedSeconds / 60.0
    return ((met * 3.5 * bodyWeightKg / 200.0) * minutes).roundToInt().coerceAtLeast(1)
}

fun estimateSmartNutritionGoals(
    gender: AthleteGender,
    ageYears: Int,
    heightCm: Int,
    bodyWeightKg: Double,
    targetWeightKg: Double,
    weeklyWorkouts: Int,
    trainingFocus: TrainingFocus,
    trainingPhase: TrainingPhase = TrainingPhase.Maintain,
    overrideCalorieDelta: Int? = null,
    isRecomp: Boolean = false,
): SmartNutritionSuggestion {
    val sexOffset = if (gender == AthleteGender.Male) 5.0 else -161.0
    val bmr = ((10.0 * bodyWeightKg) + (6.25 * heightCm) - (5.0 * ageYears) + sexOffset)
        .roundToInt()
        .coerceIn(1000, 3500)
    val activityMultiplier = when {
        weeklyWorkouts <= 1 -> 1.25
        weeklyWorkouts <= 3 -> 1.40
        weeklyWorkouts <= 5 -> 1.55
        else -> 1.70
    }
    val tdee = (bmr * activityMultiplier).roundToInt()
    val requestedDelta = overrideCalorieDelta ?: if (isRecomp) -150 else trainingPhase.calorieDelta
    val maxDeficit = -(tdee * 0.25).roundToInt()
    val wasDeficitCapped = requestedDelta < maxDeficit
    val calDelta = requestedDelta.coerceIn(maxDeficit, 500)
    val minFloor = if (gender == AthleteGender.Female) 1200 else 1500
    val unclamped = tdee + calDelta
    val rawCal = unclamped.coerceIn(minFloor, 5000)
    val baseCalorieGoal = ((rawCal + 25) / 50) * 50
    val wasClamped = unclamped < minFloor

    val refWeight = referenceBodyWeightKg(bodyWeightKg, heightCm)
    val baseProteinPerKg = if (isRecomp) 2.2 else trainingPhase.proteinPerKg
    val proteinPerKg = if (trainingFocus == TrainingFocus.StayConsistent && !isRecomp) {
        (baseProteinPerKg - 0.1).coerceAtLeast(1.6)
    } else {
        baseProteinPerKg
    }
    val proteinGoalG = (refWeight * proteinPerKg).roundToInt().coerceIn(50, 260)

    // Hormone-safe fat floor (Helms et al. 2014): >= ~0.6 g/kg reference BW (min 40g), targeting 25% kcal
    val minFatG = (refWeight * 0.6).roundToInt().coerceAtLeast(40)
    val targetFatG = ((baseCalorieGoal * 0.25) / 9.0).roundToInt()
    var fatGoalG = maxOf(targetFatG, minFatG).coerceIn(35, 160)

    val proteinCal = proteinGoalG * 4
    if (proteinCal + fatGoalG * 9 + 200 > baseCalorieGoal) {
        val trimMinFatG = (refWeight * 0.55).roundToInt().coerceAtLeast(35)
        val maxAllowedFatG = ((baseCalorieGoal - proteinCal - 200) / 9.0).roundToInt()
        fatGoalG = maxAllowedFatG.coerceIn(trimMinFatG, fatGoalG)
    }
    val remainingCal = (baseCalorieGoal - proteinCal - (fatGoalG * 9)).coerceAtLeast(200)
    val carbsGoalG = (remainingCal / 4.0).roundToInt().coerceIn(50, 650)

    // Reconcile displayed calorie target with final rounded macros so totals stay consistent
    val macroTotalKcal = proteinGoalG * 4 + fatGoalG * 9 + carbsGoalG * 4
    val calorieGoal = (((macroTotalKcal + 25) / 50) * 50).coerceIn(minFloor, 5000)

    val summary = buildString {
        if (isRecomp) {
            append("Recomp phase · Slight deficit (-150 kcal) · ~2.2 g/kg protein")
        } else {
            append("${trainingPhase.label} phase · ${trainingPhase.subtitle}")
        }
        if (wasDeficitCapped) {
            append(" · Deficit capped at 25% TDEE")
        }
        if (wasClamped) {
            append(" · Safe floor applied ($minFloor kcal)")
        }
    }

    return SmartNutritionSuggestion(
        bmr = bmr,
        tdee = tdee,
        calorieGoal = calorieGoal,
        proteinGoalG = proteinGoalG,
        carbsGoalG = carbsGoalG,
        fatGoalG = fatGoalG,
        goalSummary = summary,
    )
}

fun computeAgeFromBirthday(
    birthdayIso: String?,
    fallbackAge: Int,
    today: LocalDate = LocalDate.now(),
): Int {
    if (birthdayIso.isNullOrBlank()) return fallbackAge.coerceIn(13, 99)
    val dob = runCatching { LocalDate.parse(birthdayIso) }.getOrNull()
        ?: return fallbackAge.coerceIn(13, 99)
    return Period.between(dob, today).years.coerceIn(13, 99)
}

fun formatBirthdayDisplay(birthdayIso: String?): String? {
    if (birthdayIso.isNullOrBlank()) return null
    val dob = runCatching { LocalDate.parse(birthdayIso) }.getOrNull() ?: return null
    return dob.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US))
}
