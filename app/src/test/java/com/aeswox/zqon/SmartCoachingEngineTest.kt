package com.aeswox.zqon

import com.aeswox.zqon.data.BodyMeasurementEntry
import com.aeswox.zqon.data.BodyMeasurementSite
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExercisePersonalBest
import com.aeswox.zqon.data.ExerciseSessionPoint
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.GoalPace
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.PostWorkoutMood
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.SavedMealCombo
import com.aeswox.zqon.data.SavedMealItem
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.SupersetSetOutcome
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WeightLogEntry
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.buildSavedMealEntries
import com.aeswox.zqon.data.computeBarbellPlatesPerSide
import com.aeswox.zqon.data.computeDailyFuelingTargets
import com.aeswox.zqon.data.computeExerciseStrengthCurve
import com.aeswox.zqon.data.computeFatigueAssessment
import com.aeswox.zqon.data.computeMeasurementDeltaLabel
import com.aeswox.zqon.data.computeMuscleRecovery
import com.aeswox.zqon.data.computeStrengthStandards
import com.aeswox.zqon.data.computeSupersetLabels
import com.aeswox.zqon.data.computeSweatHydrationBonusMl
import com.aeswox.zqon.data.computeWarmUpSets
import com.aeswox.zqon.data.computeWeeklyCheckIn
import com.aeswox.zqon.data.computeWorkoutConsistency
import com.aeswox.zqon.data.defaultBarWeightDisplay
import com.aeswox.zqon.data.detectSessionPersonalRecords
import com.aeswox.zqon.data.estimateColdStartWeightKg
import com.aeswox.zqon.data.formatBodyMeasurement
import com.aeswox.zqon.data.formatPersonalRecordDelta
import com.aeswox.zqon.data.estimateRoutineDurationMinutes
import com.aeswox.zqon.data.linkSupersetWithNext
import com.aeswox.zqon.data.normalizeSupersetGroups
import com.aeswox.zqon.data.resolveSupersetSetCompletion
import com.aeswox.zqon.data.suggestExerciseSwaps
import com.aeswox.zqon.data.toSavedMealItem
import com.aeswox.zqon.data.toggleSupersetLinkBetween
import com.aeswox.zqon.data.trimRoutineForExpressDuration
import com.aeswox.zqon.notifications.ReminderCopyBuilder
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.MuscleVolumeGroup
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SmartCoachingEngineTest {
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
            id = "lateral_raise",
            name = "Lateral Raise",
            category = "Strength",
            muscles = listOf("Shoulders"),
            equipment = "Dumbbells",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Shoulders"),
            secondaryMuscles = emptyList(),
            defaultWeightKg = 8.0,
        ),
        ExerciseDefinition(
            id = "barbell_squat",
            name = "Barbell Squat",
            category = "Strength",
            muscles = listOf("Quadriceps", "Glutes"),
            equipment = "Barbell",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = listOf("Quadriceps"),
            secondaryMuscles = listOf("Glutes"),
            defaultWeightKg = 80.0,
        ),
    )

    private fun makeState(
        history: List<CompletedWorkoutLog> = emptyList(),
        bodyWeightKg: Double = 70.0,
        targetWeightKg: Double = 65.0,
        phase: TrainingPhase = TrainingPhase.Cut,
        trainingDayFueling: Boolean = false,
        calorieGoal: Int = 2200,
        carbsGoalG: Int = 240,
        gender: AthleteGender = AthleteGender.Male,
        ageYears: Int = 28,
        weights: List<WeightLogEntry> = emptyList(),
        exercisePbs: Map<String, ExercisePersonalBest> = emptyMap(),
        muscleTargets: List<MuscleTargetProgress> = emptyList(),
    ): ZyqonAppState = ZyqonAppState(
        currentDateIso = today.toString(),
        userName = "Alex",
        userEmail = "",
        userTier = "",
        totalLifetimeWorkouts = 0,
        streakDays = 0,
        bodyWeightKg = bodyWeightKg,
        targetWeightKg = targetWeightKg,
        ageYears = ageYears,
        routines = emptyList(),
        exerciseLibrary = library,
        weeklySplit = listOf(
            WeeklySplitDay(
                key = today.dayOfWeek.name.take(3).lowercase(),
                shortLabel = "W",
                fullName = "Today",
                title = "Push",
                focusLabel = "Chest",
                durationMinutes = 45,
                ctaLabel = "Start",
                isRecoveryOrRest = false,
                exercises = emptyList(),
            ),
            WeeklySplitDay(
                key = "sun",
                shortLabel = "S",
                fullName = "Sunday",
                title = "Rest",
                focusLabel = "Recovery",
                durationMinutes = 0,
                ctaLabel = "Rest",
                isRecoveryOrRest = true,
                exercises = emptyList(),
            ),
        ),
        history = history,
        muscleTargets = muscleTargets,
        exercisePbs = exercisePbs,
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
            calorieGoal = calorieGoal,
            proteinGoalG = 150,
            carbsGoalG = carbsGoalG,
            fatGoalG = 65,
            entries = emptyList(),
            catalog = emptyList(),
            currentDateIso = today.toString(),
        ),
        hydration = HydrationState(goalMl = 2500, entries = emptyList(), currentDateIso = today.toString()),
        weightHistory = weights,
        meditation = MeditationState(0, 0, 10, MeditationFocus.Breathwork),
        preferences = UserPreferencesState(
            athleteGender = gender,
            trainingPhase = phase,
            goalPace = GoalPace.Steady,
            trainingDayFueling = trainingDayFueling,
        ),
    )

    @Test
    fun sweatHydrationBonusScalesWithCategoryAndCaps() {
        val hiit = CompletedWorkoutLog("1", today.toString(), "WED", "HIIT", 40, 12, 400, listOf("Full Body"), category = WorkoutCategory.HIIT)
        val mobility = CompletedWorkoutLog("2", today.toString(), "WED", "Stretch", 20, 4, 80, listOf("Back"), category = WorkoutCategory.Mobility)
        assertEquals(400, computeSweatHydrationBonusMl(listOf(hiit), 70.0, today.toString()))
        assertEquals(0, computeSweatHydrationBonusMl(listOf(mobility), 70.0, today.toString()))
        val marathon = CompletedWorkoutLog("3", today.toString(), "WED", "Long HIIT", 150, 30, 1200, listOf("Legs"), category = WorkoutCategory.HIIT)
        assertEquals(1000, computeSweatHydrationBonusMl(listOf(marathon), 90.0, today.toString()))
    }

    @Test
    fun trainingDayFuelingShiftsCarbsAndRespectsToggle() {
        val disabled = computeDailyFuelingTargets(makeState(trainingDayFueling = false))
        assertEquals(0, disabled.calorieShift)
        assertNull(disabled.statusLabel)

        val enabled = computeDailyFuelingTargets(makeState(trainingDayFueling = true, calorieGoal = 2200, carbsGoalG = 240))
        assertTrue(enabled.isTrainingDay)
        assertEquals(150, enabled.calorieShift)
        assertEquals(2350, enabled.calorieGoal)
        assertEquals(278, enabled.carbsGoalG)
        assertTrue(enabled.statusLabel!!.contains("+150 kcal"))
    }

    @Test
    fun recoveryAdjustsForAgeAndSleep() {
        val log = CompletedWorkoutLog(
            id = "r1",
            dateIso = today.minusDays(1).toString(),
            dayBadge = "TUE",
            title = "Chest",
            durationMinutes = 40,
            setsCompleted = 6,
            calories = 300,
            muscles = listOf("Chest"),
            exerciseSets = mapOf("barbell_bench" to 6),
        )
        val lookup: (String) -> ExerciseDefinition? = { id -> library.firstOrNull { it.id == id } }
        val youngWellRested = computeMuscleRecovery(listOf(log), lookup, today, ageYears = 24, sleepScore = 90)
        val olderPoorSleep = computeMuscleRecovery(listOf(log), lookup, today, ageYears = 50, sleepScore = 50)
        assertTrue(
            olderPoorSleep.groupRecovery[MuscleVolumeGroup.Chest]!!.recoveryPercent <
                youngWellRested.groupRecovery[MuscleVolumeGroup.Chest]!!.recoveryPercent,
        )
    }

    @Test
    fun fatigueAssessmentTriggersDeloadOnDrainedSessions() {
        val drained1 = CompletedWorkoutLog("d1", today.minusDays(1).toString(), "TUE", "Push", 45, 12, 300, listOf("Chest"), mood = PostWorkoutMood.Drained)
        val drained2 = CompletedWorkoutLog("d2", today.minusDays(3).toString(), "SUN", "Pull", 45, 12, 300, listOf("Back"), mood = PostWorkoutMood.Drained)
        val goodSleep = SleepState(450, 85, "", "", 20, 20, 55, 5, emptyList(), 480, "")
        assertFalse(computeFatigueAssessment(listOf(drained1), goodSleep, ExperienceLevel.Intermediate, today).needsDeload)
        assertTrue(computeFatigueAssessment(listOf(drained1, drained2), goodSleep, ExperienceLevel.Intermediate, today).needsDeload)
    }

    @Test
    fun swapSuggestionsRespectEquipmentAndExcludeExisting() {
        val current = PlannedExercise("p1", "barbell_bench", "Barbell Bench Press", ExerciseTrackingMode.SetsReps, 3, 10, 60.0)
        val bwSwaps = suggestExerciseSwaps(
            current = current,
            existingExerciseIds = setOf("barbell_bench"),
            library = library,
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            experienceLevel = ExperienceLevel.Intermediate,
        )
        assertEquals(listOf("pushups"), bwSwaps.map { it.id })

        val homeSwaps = suggestExerciseSwaps(
            current = current,
            existingExerciseIds = setOf("barbell_bench", "pushups"),
            library = library,
            gymAccess = GymAccessMode.HomeGear,
            ownedEquipment = setOf("Dumbbells"),
            experienceLevel = ExperienceLevel.Intermediate,
        )
        assertEquals(listOf("db_bench"), homeSwaps.map { it.id })
    }

    @Test
    fun expressTrimmerReducesNonPriorityAndIsolationFirst() {
        val exercises = listOf(
            PlannedExercise("e1", "barbell_bench", "Barbell Bench Press", ExerciseTrackingMode.SetsReps, 4, 8, 60.0, restSeconds = 90),
            PlannedExercise("e2", "db_bench", "Dumbbell Bench Press", ExerciseTrackingMode.SetsReps, 4, 10, 20.0, restSeconds = 90),
            PlannedExercise("e3", "lateral_raise", "Lateral Raise", ExerciseTrackingMode.SetsReps, 4, 15, 8.0, restSeconds = 60),
            PlannedExercise("e4", "barbell_squat", "Barbell Squat", ExerciseTrackingMode.SetsReps, 4, 8, 80.0, restSeconds = 90),
        )
        val lookup: (String) -> ExerciseDefinition? = { id -> library.firstOrNull { it.id == id } }
        val trimmed = trimRoutineForExpressDuration(exercises, 20, setOf(PriorityMuscleGroup.Chest), lookup)
        assertTrue(estimateRoutineDurationMinutes(trimmed) < estimateRoutineDurationMinutes(exercises))
        assertTrue(trimmed.any { it.exerciseId == "barbell_bench" })
    }

    @Test
    fun coldStartWeightReturnsNullForBodyweightAndScalesForLifts() {
        val lookup: (String) -> ExerciseDefinition? = { id -> library.firstOrNull { it.id == id } }
        val pushup = library.first { it.id == "pushups" }
        assertNull(estimateColdStartWeightKg(pushup, 75.0, AthleteGender.Male, ExperienceLevel.Intermediate, emptyMap(), lookup, 2.5, true))

        val bench = library.first { it.id == "barbell_bench" }
        val maleEst = estimateColdStartWeightKg(bench, 80.0, AthleteGender.Male, ExperienceLevel.Intermediate, emptyMap(), lookup, 2.5, true)
        val femaleEst = estimateColdStartWeightKg(bench, 80.0, AthleteGender.Female, ExperienceLevel.Intermediate, emptyMap(), lookup, 2.5, true)
        assertNotNull(maleEst)
        assertNotNull(femaleEst)
        assertTrue(maleEst!! > femaleEst!!)
    }

    @Test
    fun strengthStandardsReportsRatioAndPushPullBalance() {
        val state = makeState(
            bodyWeightKg = 80.0,
            exercisePbs = mapOf("barbell_bench" to ExercisePersonalBest(weightKg = 80.0, reps = 5, dateLabel = "Dec 20")),
            muscleTargets = listOf(
                MuscleTargetProgress("chest", "Chest", 12, 12),
                MuscleTargetProgress("back", "Back", 4, 12),
            ),
        )
        val report = computeStrengthStandards(state)
        assertNotNull(report)
        assertEquals("barbell_bench", report!!.lifts.first().exerciseId)
        assertEquals("Push heavy", report.balanceHeadline)
    }

    @Test
    fun weeklyCheckInDetectsGoalReachedAndEta() {
        val reached = computeWeeklyCheckIn(
            makeState(
                bodyWeightKg = 65.1,
                targetWeightKg = 65.0,
                phase = TrainingPhase.Cut,
                weights = listOf(
                    WeightLogEntry(today.minusDays(10).toString(), 65.8),
                    WeightLogEntry(today.minusDays(2).toString(), 65.2),
                    WeightLogEntry(today.toString(), 65.1),
                ),
            ),
            today,
        )
        assertTrue(reached.goalReached)
        assertEquals(TrainingPhase.Maintain, reached.suggestedNextPhase)
        assertNull(reached.estimatedGoalDateLabel)

        val inProgress = computeWeeklyCheckIn(
            makeState(
                bodyWeightKg = 75.0,
                targetWeightKg = 70.0,
                phase = TrainingPhase.Cut,
                weights = listOf(
                    WeightLogEntry(today.minusDays(10).toString(), 75.5),
                    WeightLogEntry(today.minusDays(2).toString(), 75.0),
                    WeightLogEntry(today.toString(), 75.0),
                ),
            ),
            today,
        )
        assertFalse(inProgress.goalReached)
        assertNotNull(inProgress.estimatedGoalDateLabel)
        assertTrue(inProgress.estimatedGoalDateLabel!!.contains("Est."))
    }

    @Test
    fun reminderCopyBuilderIncludesLiveMetrics() {
        val (_, wBody) = ReminderCopyBuilder.buildWorkoutReminderCopy("Alex", "Push Day", false, "Chest focus: 4/16 sets.", 2, 4)
        assertTrue(wBody.contains("Chest focus"))
        assertTrue(wBody.contains("2/4"))

        val (_, mBody) = ReminderCopyBuilder.buildMealReminderCopy("Dinner", 1500, 2200, 95, 150)
        assertTrue(mBody.contains("55g protein"))

        val (_, hBody) = ReminderCopyBuilder.buildHydrationReminderCopy(1200, 2900, 400, true)
        assertTrue(hBody.contains("+400 ml"))
    }

    @Test
    fun regressionSevenDaySplitDisablesFuelingShift() {
        val allActive = (1..7).map { i ->
            WeeklySplitDay("d$i", "D", "Day $i", "Train", "All", 40, "Start", false, emptyList())
        }
        val state = makeState(trainingDayFueling = true).copy(weeklySplit = allActive)
        val targets = computeDailyFuelingTargets(state)
        assertEquals(0, targets.calorieShift)
        assertNull(targets.statusLabel)
    }

    @Test
    fun regressionDumbbellGradingAndPushPullBalance() {
        val state = makeState(
            bodyWeightKg = 80.0,
            exercisePbs = mapOf("db_bench" to ExercisePersonalBest(weightKg = 24.0, reps = 8, dateLabel = "Dec 20")),
            muscleTargets = listOf(
                MuscleTargetProgress("chest", "Chest", 10, 10),
                MuscleTargetProgress("shoulders", "Shoulders", 8, 8),
                MuscleTargetProgress("back", "Back", 10, 10),
            ),
        )
        val report = computeStrengthStandards(state)!!
        assertEquals("Balanced", report.balanceHeadline)
        assertTrue(report.lifts.first().tierLabel == "Intermediate" || report.lifts.first().tierLabel == "Proficient")
    }

    @Test
    fun regressionDayOneCutDoesNotTriggerGoalReached() {
        val state = makeState(
            bodyWeightKg = 75.0,
            targetWeightKg = 75.0,
            phase = TrainingPhase.Cut,
            weights = listOf(
                WeightLogEntry(today.minusDays(10).toString(), 75.0),
                WeightLogEntry(today.minusDays(2).toString(), 75.0),
                WeightLogEntry(today.toString(), 75.0),
            ),
        )
        val checkIn = computeWeeklyCheckIn(state, today)
        assertFalse(checkIn.goalReached)
    }

    @Test
    fun workoutConsistencyTracksForgivingStreakAndIntensity() {
        val week1Mon = LocalDate.of(2026, 12, 14) // 2 weeks ago
        val week2Mon = LocalDate.of(2026, 12, 21) // last week
        val week3Tue = LocalDate.of(2026, 12, 29) // this week (today = Dec 30)
        val logs = listOf(
            CompletedWorkoutLog("w1a", week1Mon.toString(), "MON", "Push", 45, 14, 300, listOf("Chest")),
            CompletedWorkoutLog("w1b", week1Mon.plusDays(2).toString(), "WED", "Pull", 65, 18, 420, listOf("Back")),
            CompletedWorkoutLog("w2a", week2Mon.toString(), "MON", "Legs", 30, 8, 220, listOf("Quads")),
            CompletedWorkoutLog("w2b", week2Mon.plusDays(3).toString(), "THU", "Push", 40, 12, 280, listOf("Chest")),
            CompletedWorkoutLog("w3a", week3Tue.toString(), "TUE", "Pull", 50, 15, 350, listOf("Back")),
        )
        val snap = computeWorkoutConsistency(logs, weeklyGoal = 2, today = today)
        // Current week has 1/2 so far, but grace keeps prior 2-week streak alive
        assertEquals(2, snap.forgivingWeeklyStreak)
        assertEquals(1, snap.thisWeekCount)
        assertEquals(5, snap.workoutsInMonth(java.time.YearMonth.of(2026, 12)))
        assertEquals(5, snap.activeDaysInMonth(java.time.YearMonth.of(2026, 12)))
        assertEquals(1.0f, snap.dateIntensityByDate[week1Mon.plusDays(2)]!!, 0.01f)
        assertEquals(0.75f, snap.dateIntensityByDate[week1Mon]!!, 0.01f)
        assertEquals(0.45f, snap.dateIntensityByDate[week2Mon]!!, 0.01f)

        // Hitting weeklyGoal this week increments the streak to 3
        val withCurrentMet = logs + CompletedWorkoutLog("w3b", today.toString(), "WED", "Legs", 45, 12, 320, listOf("Legs"))
        val snapMet = computeWorkoutConsistency(withCurrentMet, weeklyGoal = 2, today = today)
        assertEquals(3, snapMet.forgivingWeeklyStreak)
    }

    @Test
    fun workoutConsistencyBreaksStreakWhenPriorWeekMissedGoal() {
        val week1Mon = LocalDate.of(2026, 12, 14) // 2 weeks ago (hit goal 2)
        val week2Mon = LocalDate.of(2026, 12, 21) // last week (only 1, missed goal 2)
        val logs = listOf(
            CompletedWorkoutLog("w1a", week1Mon.toString(), "MON", "Push", 40, 12, 260, listOf("Chest")),
            CompletedWorkoutLog("w1b", week1Mon.plusDays(2).toString(), "WED", "Pull", 40, 12, 260, listOf("Back")),
            CompletedWorkoutLog("w2a", week2Mon.toString(), "MON", "Legs", 40, 12, 260, listOf("Legs")),
        )
        val snap = computeWorkoutConsistency(logs, weeklyGoal = 2, today = today)
        assertEquals(0, snap.forgivingWeeklyStreak)
    }

    @Test
    fun sessionPersonalRecordsDetectsOnlyBeatenPriorRecordsAndFormatsDeltas() {
        val lookup: (String) -> ExerciseDefinition? = { id -> library.firstOrNull { it.id == id } }
        val previous = mapOf(
            "barbell_bench" to ExercisePersonalBest(weightKg = 80.0, reps = 8, dateLabel = "Dec 20"),
            "pushups" to ExercisePersonalBest(weightKg = 0.0, reps = 15, dateLabel = "Dec 20"),
            "db_bench" to ExercisePersonalBest(weightKg = 24.0, reps = 10, dateLabel = "Dec 20"),
        )
        val performances = listOf(
            LoggedExercisePerformance("barbell_bench", 82.5, 8, ExerciseTrackingMode.SetsReps, 3, 3, 8), // weight PR
            LoggedExercisePerformance("pushups", 0.0, 17, ExerciseTrackingMode.SetsReps, 3, 3, 15), // rep PR
            LoggedExercisePerformance("db_bench", 24.0, 10, ExerciseTrackingMode.SetsReps, 3, 3, 10), // tie (not PR)
            LoggedExercisePerformance("barbell_squat", 100.0, 5, ExerciseTrackingMode.SetsReps, 3, 3, 5), // first-time (no prior PB)
            LoggedExercisePerformance("barbell_bench", 85.0, 6, ExerciseTrackingMode.SetsReps, 1, 1, 6), // better duplicate
        )
        val prs = detectSessionPersonalRecords(performances, previous, lookup)
        assertEquals(2, prs.size)
        val benchPr = prs.first { it.exerciseId == "barbell_bench" }
        assertEquals(85.0, benchPr.weightKg, 0.01)
        assertEquals("+5 kg", formatPersonalRecordDelta(benchPr, useMetricUnits = true))

        val pushupPr = prs.first { it.exerciseId == "pushups" }
        assertEquals("+2 reps", formatPersonalRecordDelta(pushupPr, useMetricUnits = true))
    }

    @Test
    fun barbellPlateCalculatorHandlesMetricImperialBarOnlyAndBelowBar() {
        val metric825 = computeBarbellPlatesPerSide(82.5, barWeightDisplay = 20.0, useMetricUnits = true)
        assertEquals("kg", metric825.unitLabel)
        assertEquals(listOf(25.0, 5.0, 1.25), metric825.platesPerSide)
        assertEquals(82.5, metric825.exactAchievedDisplay, 0.01)
        assertEquals(0.0, metric825.remainderDisplay, 0.01)
        assertFalse(metric825.isBarOnly)
        assertFalse(metric825.isBelowBar)

        val barOnly = computeBarbellPlatesPerSide(20.0, barWeightDisplay = 20.0, useMetricUnits = true)
        assertTrue(barOnly.isBarOnly)
        assertTrue(barOnly.platesPerSide.isEmpty())

        val belowBar = computeBarbellPlatesPerSide(15.0, barWeightDisplay = 20.0, useMetricUnits = true)
        assertTrue(belowBar.isBelowBar)
        assertTrue(belowBar.platesPerSide.isEmpty())

        val imperial135 = computeBarbellPlatesPerSide(61.235, barWeightDisplay = 45.0, useMetricUnits = false)
        assertEquals("lb", imperial135.unitLabel)
        assertEquals(listOf(45.0), imperial135.platesPerSide)
        assertEquals(135.0, imperial135.exactAchievedDisplay, 0.1)

        assertEquals(10.0, defaultBarWeightDisplay("EZ-Bar", useMetricUnits = true), 0.01)
        assertEquals(25.0, defaultBarWeightDisplay("EZ-Bar", useMetricUnits = false), 0.01)
        assertEquals(15.0, defaultBarWeightDisplay("Smith Machine", useMetricUnits = true), 0.01)
        assertEquals(35.0, defaultBarWeightDisplay("Smith Machine", useMetricUnits = false), 0.01)
        assertEquals(20.0, defaultBarWeightDisplay("Barbell", useMetricUnits = true), 0.01)
        assertEquals(45.0, defaultBarWeightDisplay("Barbell", useMetricUnits = false), 0.01)
    }

    @Test
    fun warmUpSetGeneratorBuildsDistinctRampSetsForWeightedAndBodyweight() {
        val barbell = computeWarmUpSets(
            workingWeightKg = 100.0,
            workingReps = 8,
            weightStepKg = 2.5,
            useMetricUnits = true,
            equipment = "Barbell",
        )
        assertEquals(3, barbell.size)
        assertEquals(listOf(1, 2, 3), barbell.map { it.index })
        assertTrue(barbell.all { it.weightKg >= 20.0 && it.weightKg < 100.0 })
        assertEquals(barbell.map { it.weightKg }, barbell.map { it.weightKg }.distinct().sorted())

        val lightDb = computeWarmUpSets(
            workingWeightKg = 10.0,
            workingReps = 10,
            weightStepKg = 2.5,
            useMetricUnits = true,
            equipment = "Dumbbell",
        )
        assertTrue(lightDb.isNotEmpty())
        assertTrue(lightDb.all { it.weightKg < 10.0 })
        assertEquals(lightDb.size, lightDb.map { it.weightKg }.distinct().size)

        val bodyweight = computeWarmUpSets(
            workingWeightKg = 0.0,
            workingReps = 12,
            weightStepKg = 2.5,
            useMetricUnits = true,
            equipment = "Bodyweight",
        )
        assertEquals(2, bodyweight.size)
        assertEquals(6, bodyweight[0].reps)
        assertEquals(8, bodyweight[1].reps)

        val lowRepBw = computeWarmUpSets(
            workingWeightKg = 0.0,
            workingReps = 3,
            weightStepKg = 2.5,
            useMetricUnits = true,
            equipment = "Bodyweight",
        )
        assertTrue(lowRepBw.isEmpty())
    }

    @Test
    fun savedMealComboAggregatesMacrosAndBuildsDistinctEntries() {
        val oats = LoggedFoodEntry(
            id = "e1",
            dateIso = "2026-12-29",
            mealType = MealType.Breakfast,
            name = "Oats",
            servings = 1.0,
            servingLabel = "bowl",
            gramsLogged = 80,
            calories = 300,
            proteinG = 10,
            carbsG = 54,
            fatG = 5,
        ).toSavedMealItem()
        val whey = SavedMealItem(
            name = "Whey Protein",
            servings = 1.0,
            servingLabel = "scoop",
            gramsLogged = 30,
            calories = 120,
            proteinG = 24,
            carbsG = 3,
            fatG = 1,
        )
        val combo = SavedMealCombo(
            id = "meal_1",
            name = "Morning Oats",
            defaultMealType = MealType.Breakfast,
            items = listOf(oats, whey),
        )
        assertEquals(420, combo.totalCalories)
        assertEquals(34, combo.totalProteinG)
        assertEquals(57, combo.totalCarbsG)
        assertEquals(6, combo.totalFatG)
        assertEquals(80, oats.gramsLogged)

        val entries = buildSavedMealEntries(combo, mealType = MealType.Lunch, dateIso = "2026-12-30")
        assertEquals(2, entries.size)
        assertEquals(2, entries.map { it.id }.distinct().size)
        assertTrue(entries.all { it.mealType == MealType.Lunch && it.dateIso == "2026-12-30" })
        assertEquals(420, entries.sumOf { it.calories })
        assertEquals(34, entries.sumOf { it.proteinG })
    }

    @Test
    fun supersetLinkingLabelsAndNormalizationHandlePairsTrisetsAndSingletons() {
        val base = listOf(
            PlannedExercise("p1", "barbell_bench", "Bench Press", ExerciseTrackingMode.SetsReps, sets = 3, reps = 8),
            PlannedExercise("p2", "barbell_row", "Barbell Row", ExerciseTrackingMode.SetsReps, sets = 3, reps = 8),
            PlannedExercise("p3", "db_bench", "DB Fly", ExerciseTrackingMode.SetsReps, sets = 3, reps = 12),
            PlannedExercise("p4", "plank", "Plank", ExerciseTrackingMode.TimeBased, rounds = 3, workSeconds = 45),
        )
        val paired = linkSupersetWithNext(base, 0)
        assertEquals(mapOf("p1" to "A1", "p2" to "A2"), computeSupersetLabels(paired))

        val triset = linkSupersetWithNext(paired, 1)
        assertEquals(mapOf("p1" to "A1", "p2" to "A2", "p3" to "A3"), computeSupersetLabels(triset))

        val unlinkedTail = toggleSupersetLinkBetween(triset, 1)
        assertEquals(mapOf("p1" to "A1", "p2" to "A2"), computeSupersetLabels(unlinkedTail))
        assertNull(unlinkedTail[2].supersetGroupId)

        val brokenPair = toggleSupersetLinkBetween(paired, 0)
        assertTrue(computeSupersetLabels(brokenPair).isEmpty())

        val singletonOnly = normalizeSupersetGroups(listOf(base[0].copy(supersetGroupId = "orphan")))
        assertNull(singletonOnly[0].supersetGroupId)
    }

    @Test
    fun supersetSetCompletionAlternatesWithoutRestThenRestsAtRoundEnd() {
        val pair = linkSupersetWithNext(
            listOf(
                PlannedExercise("p1", "barbell_bench", "Bench", ExerciseTrackingMode.SetsReps, sets = 2, reps = 8, restSeconds = 60),
                PlannedExercise("p2", "barbell_row", "Row", ExerciseTrackingMode.SetsReps, sets = 2, reps = 8, restSeconds = 60),
            ),
            0,
        )
        val o1 = resolveSupersetSetCompletion(pair, 0, mapOf("p1" to setOf(1)), autoStartRestTimer = true)
        assertEquals(SupersetSetOutcome.SwitchPartnerNoRest(1), o1)

        val o2 = resolveSupersetSetCompletion(pair, 1, mapOf("p1" to setOf(1), "p2" to setOf(1)), autoStartRestTimer = true)
        assertEquals(SupersetSetOutcome.StartRestAndJumpToStart(0, 60), o2)

        val o3 = resolveSupersetSetCompletion(pair, 0, mapOf("p1" to setOf(1, 2), "p2" to setOf(1)), autoStartRestTimer = true)
        assertEquals(SupersetSetOutcome.SwitchPartnerNoRest(1), o3)

        val o4 = resolveSupersetSetCompletion(pair, 1, mapOf("p1" to setOf(1, 2), "p2" to setOf(1, 2)), autoStartRestTimer = true)
        assertEquals(SupersetSetOutcome.CompleteGroupAndAdvance(listOf(0, 1), restSeconds = 60), o4)

        val unequal = linkSupersetWithNext(
            listOf(
                PlannedExercise("u1", "barbell_bench", "Bench", ExerciseTrackingMode.SetsReps, sets = 3, reps = 8, restSeconds = 60),
                PlannedExercise("u2", "barbell_row", "Row", ExerciseTrackingMode.SetsReps, sets = 2, reps = 8, restSeconds = 60),
            ),
            0,
        )
        val o5 = resolveSupersetSetCompletion(unequal, 0, mapOf("u1" to setOf(1, 2), "u2" to setOf(1, 2)), autoStartRestTimer = true)
        assertEquals(SupersetSetOutcome.StartRestStayHere(60), o5)
    }

    @Test
    fun exerciseStrengthCurveComputesEpley1RmDeduplicatesSameDayAndFormatsDelta() {
        val history = listOf(
            ExerciseSessionPoint("2026-12-20", 80.0, 5), // ~90.7 kg
            ExerciseSessionPoint("2026-12-20", 80.0, 8), // ~98.7 kg (same-day stronger)
            ExerciseSessionPoint("2026-12-27", 85.0, 8), // ~104.8 kg
        )
        val curve = computeExerciseStrengthCurve(history, ExerciseTrackingMode.SetsReps, useMetricUnits = true)
        assertNotNull(curve)
        assertEquals("Est. 1RM", curve!!.metricTitle)
        assertEquals("kg", curve.unitLabel)
        assertEquals(2, curve.points.size)
        assertEquals(99, kotlin.math.round(curve.points[0].value).toInt())
        assertEquals(105, kotlin.math.round(curve.points[1].value).toInt())
        assertEquals("+6 kg", curve.deltaLabel)

        val bwCurve = computeExerciseStrengthCurve(
            listOf(
                ExerciseSessionPoint("2026-12-20", 0.0, 12),
                ExerciseSessionPoint("2026-12-27", 0.0, 15),
            ),
            ExerciseTrackingMode.SetsReps,
            useMetricUnits = true,
        )
        assertEquals("Best Reps", bwCurve!!.metricTitle)
        assertEquals("+3 reps", bwCurve.deltaLabel)

        val timedCurve = computeExerciseStrengthCurve(
            listOf(ExerciseSessionPoint("2026-12-20", 0.0, 45, ExerciseTrackingMode.TimeBased)),
            ExerciseTrackingMode.TimeBased,
            useMetricUnits = true,
        )
        assertEquals("Best Hold", timedCurve!!.metricTitle)
        assertEquals("45s", timedCurve.latestDisplay)
        assertNull(timedCurve.deltaLabel)
        assertNull(computeExerciseStrengthCurve(emptyList(), ExerciseTrackingMode.SetsReps, true))
    }

    @Test
    fun bodyMeasurementDeltaComputesSignedMetricAndImperialChanges() {
        val entries = listOf(
            BodyMeasurementEntry(dateIso = "2026-12-01", waistCm = 85.0, chestCm = 98.0),
            BodyMeasurementEntry(dateIso = "2026-12-29", waistCm = 82.5, chestCm = 99.5),
        )
        assertEquals("-2.5 cm", computeMeasurementDeltaLabel(entries, BodyMeasurementSite.Waist, useMetricUnits = true))
        assertEquals("-1 in", computeMeasurementDeltaLabel(entries, BodyMeasurementSite.Waist, useMetricUnits = false))
        assertEquals("+1.5 cm", computeMeasurementDeltaLabel(entries, BodyMeasurementSite.Chest, useMetricUnits = true))
        assertNull(computeMeasurementDeltaLabel(entries.take(1), BodyMeasurementSite.Waist, useMetricUnits = true))
        assertEquals("82.5 cm", formatBodyMeasurement(82.5, useMetricUnits = true))
        assertEquals("32.5 in", formatBodyMeasurement(82.55, useMetricUnits = false))
    }

    @Test
    fun prDeltaAvoidsZeroImperialAndFloatNoise() {
        val state = makeState(
            exercisePbs = mapOf(
                "barbell_bench" to ExercisePersonalBest(
                    weightKg = 60.0,
                    reps = 8,
                    dateLabel = "Dec 20",
                ),
            ),
        )
        // Tiny float rounding noise (< 0.05 kg) must NOT trigger a fake PR.
        val tinyNoise = detectSessionPersonalRecords(
            performances = listOf(
                LoggedExercisePerformance(
                    exerciseId = "barbell_bench",
                    maxWeightKg = 60.02,
                    maxRepsOrSeconds = 8,
                    trackingMode = ExerciseTrackingMode.SetsReps,
                    completedSets = 3,
                ),
            ),
            previousPbs = state.exercisePbs,
            exerciseLookup = { id -> library.firstOrNull { it.id == id } },
        )
        assertTrue(tinyNoise.isEmpty())

        // Genuine 0.1 kg gain displays +1 lb minimum in imperial, never +0 lb.
        val smallGain = detectSessionPersonalRecords(
            performances = listOf(
                LoggedExercisePerformance(
                    exerciseId = "barbell_bench",
                    maxWeightKg = 60.1,
                    maxRepsOrSeconds = 8,
                    trackingMode = ExerciseTrackingMode.SetsReps,
                    completedSets = 3,
                ),
            ),
            previousPbs = state.exercisePbs,
            exerciseLookup = { id -> library.firstOrNull { it.id == id } },
        )
        assertEquals(1, smallGain.size)
        assertEquals("+0.1 kg", formatPersonalRecordDelta(smallGain[0], useMetricUnits = true))
        assertEquals("+1 lb", formatPersonalRecordDelta(smallGain[0], useMetricUnits = false))
    }

    @Test
    fun plateCalculatorAlignsImperialDisplayAndTracksUnloadableRemainder() {
        val unloadable = computeBarbellPlatesPerSide(
            totalWeightKg = 22.0,
            barWeightDisplay = 20.0,
            useMetricUnits = true,
        )
        assertTrue(unloadable.platesPerSide.isEmpty())
        assertFalse(unloadable.isBarOnly)
        assertTrue(unloadable.remainderDisplay > 0.5)

        val imperial = computeBarbellPlatesPerSide(
            totalWeightKg = 61.235, // ~135 lb
            barWeightDisplay = 45.0,
            useMetricUnits = false,
        )
        assertEquals(135.0, imperial.exactAchievedDisplay, 0.01)
        assertEquals(listOf(45.0), imperial.platesPerSide)
        assertEquals(0.0, imperial.remainderDisplay, 0.01)
    }

    @Test
    fun strengthCurveFiltersByTrackingModeAndFormatsTimedDeltaTightly() {
        val mixedHistory = listOf(
            ExerciseSessionPoint("2026-12-20", 0.0, 40, ExerciseTrackingMode.TimeBased),
            ExerciseSessionPoint("2026-12-27", 0.0, 45, ExerciseTrackingMode.TimeBased),
            ExerciseSessionPoint("2026-12-28", 60.0, 8, ExerciseTrackingMode.SetsReps),
        )
        val timedCurve = computeExerciseStrengthCurve(
            history = mixedHistory,
            trackingMode = ExerciseTrackingMode.TimeBased,
            useMetricUnits = true,
        )
        assertNotNull(timedCurve)
        assertEquals("Best Hold", timedCurve!!.metricTitle)
        assertEquals(2, timedCurve.points.size)
        assertEquals("+5s", timedCurve.deltaLabel)

        val repsCurve = computeExerciseStrengthCurve(
            history = mixedHistory,
            trackingMode = ExerciseTrackingMode.SetsReps,
            useMetricUnits = true,
        )
        assertNotNull(repsCurve)
        assertEquals("Est. 1RM", repsCurve!!.metricTitle)
        assertEquals(1, repsCurve.points.size)
    }
}
