package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.DailyStepsEntry
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseLastSession
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.GoalNudgeAction
import com.aeswox.zqon.data.GoalPace
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.TrainingFocus
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeeklyPlanPreset
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WeightLogEntry
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeGoalCoachingNudge
import com.aeswox.zqon.data.computeProgressiveOverload
import com.aeswox.zqon.data.computeWeeklyCheckIn
import com.aeswox.zqon.ui.components.AthleteGender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class OnboardingIntelligenceTest {
    private val today = LocalDate.of(2026, 12, 30)

    private val library = listOf(
        ExerciseDefinition(
            id = "barbell_bench",
            name = "Barbell Bench Press",
            category = "Strength",
            muscles = listOf("Chest", "Triceps"),
            equipment = "Barbell",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Chest"),
            secondaryMuscles = listOf("Triceps"),
            defaultWeightKg = 60.0,
        ),
        ExerciseDefinition(
            id = "db_bench",
            name = "Dumbbell Bench Press",
            category = "Strength",
            muscles = listOf("Chest", "Triceps"),
            equipment = "Dumbbells",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Chest"),
            secondaryMuscles = listOf("Triceps"),
            defaultWeightKg = 20.0,
        ),
        ExerciseDefinition(
            id = "pushups",
            name = "Push-Ups",
            category = "Strength",
            muscles = listOf("Chest", "Triceps"),
            equipment = "Bodyweight",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Chest"),
            secondaryMuscles = listOf("Triceps"),
            defaultWeightKg = 0.0,
        ),
        ExerciseDefinition(
            id = "cable_fly",
            name = "Cable Fly",
            category = "Strength",
            muscles = listOf("Chest"),
            equipment = "Cable",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Chest"),
            secondaryMuscles = emptyList(),
            defaultWeightKg = 15.0,
        ),
    )

    private fun makePreset(): WeeklyPlanPreset = WeeklyPlanPreset(
        id = "test_preset",
        name = "Push Test",
        description = "Test",
        days = listOf(
            WeeklySplitDay(
                key = "mon",
                shortLabel = "M",
                fullName = "Monday",
                title = "Push Day",
                focusLabel = "Chest",
                durationMinutes = 40,
                ctaLabel = "Start Push",
                isRecoveryOrRest = false,
                exercises = listOf(
                    PlannedExercise(
                        id = "p1",
                        exerciseId = "barbell_bench",
                        name = "Barbell Bench Press",
                        trackingMode = ExerciseTrackingMode.SetsReps,
                        sets = 3,
                        reps = 10,
                        weightKg = 60.0,
                    ),
                    PlannedExercise(
                        id = "p2",
                        exerciseId = "cable_fly",
                        name = "Cable Fly",
                        trackingMode = ExerciseTrackingMode.SetsReps,
                        sets = 3,
                        reps = 12,
                        weightKg = 15.0,
                    ),
                ),
            ),
        ),
    )

    private fun makeState(
        goals: Set<OnboardingGoal> = emptySet(),
        pace: GoalPace = GoalPace.Steady,
        priorityMuscles: Set<PriorityMuscleGroup> = emptySet(),
        weights: List<WeightLogEntry> = emptyList(),
        foodEntries: List<LoggedFoodEntry> = emptyList(),
        lastMeditationDateIso: String? = null,
        stepsToday: Int = 6000,
        stepsGoal: Int = 8000,
        muscleTargets: List<MuscleTargetProgress> = emptyList(),
        history: List<CompletedWorkoutLog> = emptyList(),
    ): ZyqonAppState = ZyqonAppState(
        currentDateIso = today.toString(),
        userName = "Alex",
        userEmail = "",
        userTier = "",
        totalLifetimeWorkouts = 0,
        streakDays = 0,
        bodyWeightKg = 75.0,
        targetWeightKg = 70.0,
        routines = emptyList(),
        exerciseLibrary = library,
        weeklySplit = emptyList(),
        history = history,
        muscleTargets = muscleTargets,
        sleep = SleepState(
            durationMinutes = 450,
            score = 85,
            bedtime = "11:00 PM",
            wakeTime = "6:30 AM",
            deepPct = 20,
            remPct = 22,
            lightPct = 53,
            awakePct = 5,
            weeklyMinutes = emptyList(),
            targetMinutes = 480,
            windDownTime = "10:15 PM",
        ),
        food = FoodState(
            calorieGoal = 2100,
            proteinGoalG = 150,
            carbsGoalG = 210,
            fatGoalG = 65,
            entries = foodEntries,
            catalog = emptyList(),
            currentDateIso = today.toString(),
        ),
        hydration = HydrationState(goalMl = 2500, entries = emptyList(), currentDateIso = today.toString()),
        steps = StepsState(
            dailyGoal = stepsGoal,
            entries = listOf(DailyStepsEntry(dateIso = today.toString(), manualSteps = stepsToday)),
            currentDateIso = today.toString(),
        ),
        weightHistory = weights,
        meditation = MeditationState(
            streakDays = 0,
            totalSessionsLogged = if (lastMeditationDateIso != null) 1 else 0,
            selectedDurationMinutes = 10,
            selectedFocus = MeditationFocus.Breathwork,
            lastSessionDateIso = lastMeditationDateIso,
        ),
        preferences = UserPreferencesState(
            athleteGender = AthleteGender.Male,
            useMetricUnits = true,
            trainingPhase = TrainingPhase.Cut,
            onboardingGoals = goals,
            goalPace = pace,
            priorityMuscles = priorityMuscles,
        ),
    )

    @Test
    fun adaptPresetSwapsForBodyweightAndResetsWeight() {
        val adapted = OnboardingLogic.adaptPresetForEquipment(
            preset = makePreset(),
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            exerciseLibrary = library,
        )
        val benchSwap = adapted.days.first().exercises.first()
        assertEquals("pushups", benchSwap.exerciseId)
        assertEquals(0.0, benchSwap.weightKg, 0.01)
    }

    @Test
    fun adaptPresetKeepsCompatibleHomeGearAndLeavesFullGymUntouched() {
        val preset = makePreset()
        val fullGym = OnboardingLogic.adaptPresetForEquipment(
            preset = preset,
            gymAccess = GymAccessMode.FullGym,
            ownedEquipment = emptySet(),
            exerciseLibrary = library,
        )
        assertEquals("barbell_bench", fullGym.days.first().exercises.first().exerciseId)

        val home = OnboardingLogic.adaptPresetForEquipment(
            preset = preset,
            gymAccess = GymAccessMode.HomeGear,
            ownedEquipment = setOf("Dumbbells"),
            exerciseLibrary = library,
        )
        val firstEx = home.days.first().exercises.first()
        assertEquals("db_bench", firstEx.exerciseId)
        assertEquals(20.0, firstEx.weightKg, 0.01)
    }

    @Test
    fun progressiveOverloadAdaptsToGoalAndExperience() {
        val strengthPlanned = PlannedExercise(
            id = "s1",
            exerciseId = "barbell_bench",
            name = "Bench Press",
            trackingMode = ExerciseTrackingMode.SetsReps,
            sets = 4,
            reps = 6,
            weightKg = 80.0,
        )
        val strengthLast = ExerciseLastSession(
            weightKg = 80.0,
            repsOrSeconds = 6,
            setsCompleted = 4,
            targetSets = 4,
            targetReps = 6,
            dateIso = today.minusDays(3).toString(),
        )
        val strengthRes = computeProgressiveOverload(
            last = strengthLast,
            pb = null,
            planned = strengthPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
            onboardingGoals = setOf(OnboardingGoal.BuildStrength),
            experienceLevel = ExperienceLevel.Intermediate,
        )
        assertNotNull(strengthRes)
        assertTrue(strengthRes!!.isWeightIncrease)
        assertEquals(82.5, strengthRes.suggestedWeightKg, 0.01)
        assertEquals(5, strengthRes.suggestedReps)

        val endurancePlanned = strengthPlanned.copy(reps = 12)
        val enduranceLast = strengthLast.copy(repsOrSeconds = 12, targetReps = 12)
        val enduranceRes = computeProgressiveOverload(
            last = enduranceLast,
            pb = null,
            planned = endurancePlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
            onboardingGoals = setOf(OnboardingGoal.Endurance),
            experienceLevel = ExperienceLevel.Intermediate,
        )
        assertNotNull(enduranceRes)
        assertFalse(enduranceRes!!.isWeightIncrease)
        assertEquals(13, enduranceRes.suggestedReps)

        val beginnerPlanned = strengthPlanned.copy(reps = 10)
        val beginnerLast = strengthLast.copy(repsOrSeconds = 11, targetReps = 10)
        val beginnerRes = computeProgressiveOverload(
            last = beginnerLast,
            pb = null,
            planned = beginnerPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
            onboardingGoals = setOf(OnboardingGoal.BuildMuscle),
            experienceLevel = ExperienceLevel.Beginner,
        )
        assertNotNull(beginnerRes)
        assertTrue(beginnerRes!!.isWeightIncrease)
    }

    @Test
    fun weeklyCheckInRespectsGoalPaceBands() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.65),
            WeightLogEntry(today.minusDays(3).toString(), 75.0),
            WeightLogEntry(today.toString(), 75.0),
        )
        val gentle = computeWeeklyCheckIn(makeState(pace = GoalPace.Gentle, weights = weights), today)
        assertTrue(gentle.headline.contains("quickly"))
        assertTrue(gentle.detail.contains("Gentle"))

        val steady = computeWeeklyCheckIn(makeState(pace = GoalPace.Steady, weights = weights), today)
        assertTrue(steady.headline.contains("on track"))
        assertTrue(steady.detail.contains("Steady"))

        val focused = computeWeeklyCheckIn(makeState(pace = GoalPace.Focused, weights = weights), today)
        assertTrue(focused.headline.contains("on track"))
        assertTrue(focused.detail.contains("Focused"))
    }

    @Test
    fun goalCoachingNudgeRespectsUserGoalsAndCompletion() {
        assertNull(computeGoalCoachingNudge(makeState(goals = emptySet())))

        val mentalNudge = computeGoalCoachingNudge(
            makeState(goals = setOf(OnboardingGoal.MentalHealth), lastMeditationDateIso = null),
        )
        assertEquals(GoalNudgeAction.OpenMindfulness, mentalNudge?.action)

        assertNull(
            computeGoalCoachingNudge(
                makeState(goals = setOf(OnboardingGoal.MentalHealth), lastMeditationDateIso = today.toString()),
            ),
        )

        val focusNudge = computeGoalCoachingNudge(
            makeState(
                goals = setOf(OnboardingGoal.BuildMuscle),
                priorityMuscles = setOf(PriorityMuscleGroup.Chest),
                muscleTargets = listOf(MuscleTargetProgress(id = "chest", muscle = "Chest", completedSets = 2, targetSets = 16)),
            ),
        )
        assertEquals(GoalNudgeAction.OpenMuscleTargets, focusNudge?.action)
        assertTrue(focusNudge!!.title.contains("Chest"))

        val fatLossSteps = computeGoalCoachingNudge(
            makeState(
                goals = setOf(OnboardingGoal.FatLoss),
                stepsToday = 2000,
                stepsGoal = 8000,
            ),
        )
        assertEquals(GoalNudgeAction.OpenSteps, fatLossSteps?.action)

        val mealEntry = LoggedFoodEntry(
            id = "m1",
            dateIso = today.toString(),
            mealType = MealType.Lunch,
            name = "Bowl",
            servings = 1.0,
            servingLabel = "1",
            calories = 600,
            proteinG = 45,
            carbsG = 60,
            fatG = 18,
        )
        val nutritionEmpty = computeGoalCoachingNudge(makeState(goals = setOf(OnboardingGoal.Nutrition)))
        assertEquals(GoalNudgeAction.LogMeal, nutritionEmpty?.action)

        assertNull(computeGoalCoachingNudge(makeState(goals = setOf(OnboardingGoal.Nutrition), foodEntries = listOf(mealEntry))))
    }

    @Test
    fun recommendedRestSecondsAdaptsToGoalsAndExperience() {
        assertEquals(
            120,
            OnboardingLogic.recommendedRestSecondsForGoals(
                goals = setOf(OnboardingGoal.BuildStrength),
                focus = TrainingFocus.BuildStrength,
                experience = ExperienceLevel.Intermediate,
            ),
        )
        assertEquals(
            90,
            OnboardingLogic.recommendedRestSecondsForGoals(
                goals = setOf(OnboardingGoal.BuildStrength),
                focus = TrainingFocus.BuildStrength,
                experience = ExperienceLevel.Beginner,
            ),
        )
        assertEquals(
            45,
            OnboardingLogic.recommendedRestSecondsForGoals(
                goals = setOf(OnboardingGoal.Endurance),
                focus = TrainingFocus.ConditioningHiit,
                experience = ExperienceLevel.Intermediate,
            ),
        )
        assertEquals(
            75,
            OnboardingLogic.recommendedRestSecondsForGoals(
                goals = setOf(OnboardingGoal.BuildMuscle),
                focus = TrainingFocus.BuildStrength,
                experience = ExperienceLevel.Intermediate,
            ),
        )
    }
}
