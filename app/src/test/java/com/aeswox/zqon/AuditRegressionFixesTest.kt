package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.DailyStepsEntry
import com.aeswox.zqon.data.ExercisePersonalBest
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.GoalNudgeAction
import com.aeswox.zqon.data.GoalPace
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.PostWorkoutMood
import com.aeswox.zqon.data.SleepOnsetLatency
import com.aeswox.zqon.data.SleepRestedFeeling
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.SleepWakeUps
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.SupersetSetOutcome
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.computeFatigueAssessment
import com.aeswox.zqon.data.computeGoalCoachingNudge
import com.aeswox.zqon.data.computeSleepScore
import com.aeswox.zqon.data.detectSessionPersonalRecords
import com.aeswox.zqon.data.resolveSupersetSetCompletion
import androidx.compose.ui.graphics.Color
import com.aeswox.zqon.notifications.ZyqonReminderScheduler
import com.aeswox.zqon.ui.session.skyboxColorForSrgbBackground
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.pow

class AuditRegressionFixesTest {

    @Test
    fun effectiveCalorieDeltaRespectsExplicitPhaseOverWeightDirection() {
        val buildDelta = OnboardingLogic.effectiveCalorieDelta(
            bodyWeightKg = 80.0,
            targetWeightKg = 70.0,
            phase = TrainingPhase.Build,
            pace = GoalPace.Steady,
        )
        assertTrue("Expected positive surplus for explicit Build phase, got $buildDelta", buildDelta > 0)

        val maintainDelta = OnboardingLogic.effectiveCalorieDelta(
            bodyWeightKg = 80.0,
            targetWeightKg = 70.0,
            phase = TrainingPhase.Maintain,
            pace = GoalPace.Steady,
        )
        assertEquals(0, maintainDelta)
    }

    @Test
    fun resolveSupersetSetCompletionReturnsRestOnCompleteGroupAndAdvance() {
        val single = listOf(
            PlannedExercise(
                id = "p1",
                exerciseId = "bench",
                name = "Bench Press",
                trackingMode = ExerciseTrackingMode.SetsReps,
                sets = 2,
                reps = 8,
                weightKg = 60.0,
                restSeconds = 60,
                iconKey = "fitness_center",
            ),
        )
        val singleOutcome = resolveSupersetSetCompletion(
            exercises = single,
            currentIndex = 0,
            completedSetsByExercise = mapOf("p1" to setOf(1, 2)),
            autoStartRestTimer = true,
        )
        assertEquals(
            SupersetSetOutcome.CompleteGroupAndAdvance(listOf(0), restSeconds = 60),
            singleOutcome,
        )

        val superset = listOf(
            PlannedExercise(
                id = "s1",
                exerciseId = "row",
                name = "Row",
                trackingMode = ExerciseTrackingMode.SetsReps,
                sets = 1,
                reps = 10,
                weightKg = 40.0,
                restSeconds = 75,
                iconKey = "fitness_center",
                supersetGroupId = "grp_1",
            ),
            PlannedExercise(
                id = "s2",
                exerciseId = "curl",
                name = "Curl",
                trackingMode = ExerciseTrackingMode.SetsReps,
                sets = 1,
                reps = 12,
                weightKg = 12.0,
                restSeconds = 0,
                iconKey = "fitness_center",
                supersetGroupId = "grp_1",
            ),
        )
        val supersetOutcome = resolveSupersetSetCompletion(
            exercises = superset,
            currentIndex = 1,
            completedSetsByExercise = mapOf("s1" to setOf(1), "s2" to setOf(1)),
            autoStartRestTimer = true,
        )
        assertEquals(
            SupersetSetOutcome.CompleteGroupAndAdvance(listOf(0, 1), restSeconds = 75),
            supersetOutcome,
        )
    }

    @Test
    fun detectSessionPersonalRecordsIgnoresCrossModeComparison() {
        val previousPbs = mapOf(
            "ex_1" to ExercisePersonalBest(
                weightKg = 40.0,
                reps = 10,
                dateLabel = "Dec 20",
                trackingMode = ExerciseTrackingMode.SetsReps,
            ),
        )
        val timePerf = listOf(
            LoggedExercisePerformance(
                exerciseId = "ex_1",
                maxWeightKg = 0.0,
                maxRepsOrSeconds = 90,
                trackingMode = ExerciseTrackingMode.TimeBased,
                completedSets = 1,
            ),
        )
        val records = detectSessionPersonalRecords(
            performances = timePerf,
            previousPbs = previousPbs,
            exerciseLookup = { null },
        )
        assertTrue(records.isEmpty())
    }

    @Test
    fun computeFatigueAssessmentPreservesConsecutiveHardWeeksAtNewWeekStart() {
        val monday = LocalDate.of(2026, 12, 28) // Monday with 0 workouts so far
        val history = mutableListOf<CompletedWorkoutLog>()
        for (weeksAgo in 1..4) {
            val ws = monday.minusWeeks(weeksAgo.toLong())
            for (dayOffset in 0..2) {
                val d = ws.plusDays(dayOffset.toLong())
                history += CompletedWorkoutLog(
                    id = "w_${weeksAgo}_$dayOffset",
                    dateIso = d.toString(),
                    dayBadge = "MON",
                    title = "Session",
                    durationMinutes = 45,
                    setsCompleted = 12,
                    calories = 300,
                    muscles = listOf("Chest"),
                    category = WorkoutCategory.Strength,
                    mood = PostWorkoutMood.Steady,
                )
            }
        }
        val assessment = computeFatigueAssessment(
            history = history,
            sleep = SleepState(
                durationMinutes = 360,
                score = 52,
                bedtime = "12:00 AM",
                wakeTime = "6:00 AM",
                deepPct = 15,
                remPct = 15,
                lightPct = 60,
                awakePct = 10,
                weeklyMinutes = emptyList(),
                targetMinutes = 480,
                windDownTime = "10:30 PM",
            ),
            experienceLevel = ExperienceLevel.Intermediate,
            today = monday,
        )
        assertTrue("Expected deload suggestion across 4 prior hard weeks", assessment.needsDeload)
    }

    @Test
    fun applyRawStepsToStateRebaselinesAcrossDateChange() {
        val prevDay = StepsState(
            dailyGoal = 8000,
            entries = listOf(DailyStepsEntry(dateIso = "2026-12-28", sensorSteps = 4500)),
            currentDateIso = "2026-12-28",
            lastRawSensorSteps = 10000,
            lastSensorDateIso = "2026-12-28",
        )
        val nextDay = ZyqonAppStore.applyRawStepsToState(
            current = prevDay,
            rawSinceBoot = 11200,
            nowDateIso = "2026-12-29",
        )
        assertEquals(0, nextDay.todaySteps)
        assertEquals(11200, nextDay.lastRawSensorSteps)
        assertEquals("2026-12-29", nextDay.lastSensorDateIso)
    }

    @Test
    fun hydrationTriggerWrapsLateEveningToTomorrowMorning() {
        val zone = ZoneId.of("UTC")
        val eightPm = ZonedDateTime.of(LocalDate.of(2026, 12, 29), LocalTime.of(20, 0), zone)
        val after4h = ZyqonReminderScheduler.computeNextHydrationTrigger(eightPm, intervalHours = 4)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 30), LocalTime.of(9, 0), zone),
            after4h,
        )

        val ninePm = ZonedDateTime.of(LocalDate.of(2026, 12, 29), LocalTime.of(21, 0), zone)
        val after3h = ZyqonReminderScheduler.computeNextHydrationTrigger(ninePm, intervalHours = 3)
        assertEquals(
            ZonedDateTime.of(LocalDate.of(2026, 12, 30), LocalTime.of(9, 0), zone),
            after3h,
        )
    }

    @Test
    fun skyboxColorRoundTripsThroughFilmicToneMapperAndSrgb() {
        fun filmic(x: Float): Float = (x * (2.51f * x + 0.03f)) / (x * (2.43f * x + 0.59f) + 0.14f)
        fun linearToSrgb(c: Float): Float = if (c <= 0.0031308f) {
            c * 12.92f
        } else {
            1.055f * c.pow(1f / 2.4f) - 0.055f
        }

        val dark = skyboxColorForSrgbBackground(Color(0xFF000000))
        assertEquals(0f, dark[0], 0.0001f)
        assertEquals(0f, dark[1], 0.0001f)
        assertEquals(0f, dark[2], 0.0001f)
        assertEquals(1f, dark[3], 0.0001f)

        val lightBg = Color(0xFFFCF8F9)
        val light = skyboxColorForSrgbBackground(lightBg)
        assertEquals(1f, light[3], 0.0001f)
        listOf(lightBg.red to light[0], lightBg.green to light[1], lightBg.blue to light[2]).forEach { (expected, hdr) ->
            assertTrue("Expected finite HDR value, got $hdr", hdr.isFinite() && hdr > 0f)
            val recovered = linearToSrgb(filmic(hdr))
            assertTrue(
                "Expected round-trip within 0.5/255: expected=$expected recovered=$recovered",
                abs(recovered - expected) <= 0.5f / 255f,
            )
        }
    }

    @Test
    fun sleepScoreCalculatorMatchesDurationAndQualityAnswers() {
        val optimal = computeSleepScore(
            durationMinutes = 480,
            targetMinutes = 480,
            bedtimeMinutesOfDay = 23 * 60,
            windDownMinutesOfDay = 22 * 60 + 30,
            feeling = SleepRestedFeeling.Refreshed,
            wakeUps = SleepWakeUps.None,
            onset = SleepOnsetLatency.Quick,
        )
        assertEquals(100, optimal.score)
        assertEquals("Optimal", optimal.ratingLabel)

        val shortTired = computeSleepScore(
            durationMinutes = 345, // 5h 45m
            targetMinutes = 480,
            bedtimeMinutesOfDay = 0, // 12:00 AM
            windDownMinutesOfDay = 22 * 60 + 30,
            feeling = SleepRestedFeeling.Tired,
            wakeUps = SleepWakeUps.Once,
            onset = SleepOnsetLatency.Normal,
        )
        assertTrue("Expected short tired night < 60, got ${shortTired.score}", shortTired.score < 60)

        val worst = computeSleepScore(
            durationMinutes = 180,
            targetMinutes = 480,
            bedtimeMinutesOfDay = 3 * 60,
            windDownMinutesOfDay = 22 * 60 + 30,
            feeling = SleepRestedFeeling.Exhausted,
            wakeUps = SleepWakeUps.Restless,
            onset = SleepOnsetLatency.Struggled,
        )
        assertEquals(20, worst.score)
        assertEquals("Poor", worst.ratingLabel)

        // Each question monotonically lowers the score when worsened
        val base = computeSleepScore(480, 480, 23 * 60, 22 * 60 + 30, SleepRestedFeeling.Refreshed, SleepWakeUps.None, SleepOnsetLatency.Quick).score
        val worseFeeling = computeSleepScore(480, 480, 23 * 60, 22 * 60 + 30, SleepRestedFeeling.Tired, SleepWakeUps.None, SleepOnsetLatency.Quick).score
        val worseWakeUps = computeSleepScore(480, 480, 23 * 60, 22 * 60 + 30, SleepRestedFeeling.Refreshed, SleepWakeUps.Few, SleepOnsetLatency.Quick).score
        val worseOnset = computeSleepScore(480, 480, 23 * 60, 22 * 60 + 30, SleepRestedFeeling.Refreshed, SleepWakeUps.None, SleepOnsetLatency.Slow).score
        assertTrue(worseFeeling < base)
        assertTrue(worseWakeUps < base)
        assertTrue(worseOnset < base)
    }

    @Test
    fun dismissedGoalNudgeRespectsCooldownAndOnlyAllowsNewContextualTriggers() {
        val day0 = LocalDate.of(2026, 12, 31)
        val baseState = ZyqonAppState(
            currentDateIso = day0.toString(),
            userName = "Test",
            userEmail = "",
            userTier = "",
            totalLifetimeWorkouts = 0,
            streakDays = 0,
            bodyWeightKg = 72.0,
            targetWeightKg = 72.0,
            routines = emptyList(),
            exerciseLibrary = emptyList(),
            weeklySplit = emptyList(),
            history = emptyList(),
            muscleTargets = emptyList(),
            sleep = SleepState(
                durationMinutes = 460,
                score = 84,
                bedtime = "11:00 PM",
                wakeTime = "6:40 AM",
                deepPct = 20,
                remPct = 22,
                lightPct = 53,
                awakePct = 5,
                weeklyMinutes = emptyList(),
                targetMinutes = 480,
                windDownTime = "10:30 PM",
            ),
            food = FoodState(
                calorieGoal = 2200,
                proteinGoalG = 150,
                carbsGoalG = 220,
                fatGoalG = 70,
                entries = emptyList(),
                catalog = emptyList(),
                currentDateIso = day0.toString(),
            ),
            hydration = HydrationState(goalMl = 2500, entries = emptyList(), currentDateIso = day0.toString()),
            weightHistory = emptyList(),
            meditation = MeditationState(
                streakDays = 0,
                totalSessionsLogged = 0,
                selectedDurationMinutes = 10,
                selectedFocus = MeditationFocus.Breathwork,
            ),
            preferences = UserPreferencesState(
                onboardingGoals = setOf(OnboardingGoal.MentalHealth, OnboardingGoal.Nutrition),
            ),
        )

        // Initially shows mindfulness nudge
        val initial = computeGoalCoachingNudge(baseState)
        assertEquals("nudge_mental_health", initial?.id)

        // Dismissed today -> stays quiet on same day (does NOT pop nutrition fallback immediately)
        val dismissedSameDay = baseState.copy(
            preferences = baseState.preferences.copy(
                dismissedGoalNudges = mapOf("nudge_mental_health" to day0.toString()),
                lastNudgeDismissedDateIso = day0.toString(),
            ),
        )
        assertEquals(null, computeGoalCoachingNudge(dismissedSameDay))

        // Genuinely new contextual trigger (low sleep < 60%) DOES break through even after dismissing today
        val lowSleepToday = dismissedSameDay.copy(
            sleep = dismissedSameDay.sleep.copy(durationMinutes = 300, score = 48),
        )
        val lowSleepNudge = computeGoalCoachingNudge(lowSleepToday)
        assertEquals("nudge_sleep_recovery", lowSleepNudge?.id)

        // Next day -> mental health stays on 3-day cooldown, so the NEW nutrition suggestion appears
        val day1 = day0.plusDays(1)
        val nextDayState = dismissedSameDay.copy(
            currentDateIso = day1.toString(),
            food = dismissedSameDay.food.copy(currentDateIso = day1.toString()),
        )
        val nextDayNudge = computeGoalCoachingNudge(nextDayState)
        assertEquals("nudge_nutrition_meal", nextDayNudge?.id)
        assertEquals(GoalNudgeAction.LogMeal, nextDayNudge?.action)

        // Fresh contextual protein gap breaks through after logging substantial calories with low protein
        val proteinGapState = dismissedSameDay.copy(
            food = dismissedSameDay.food.copy(
                entries = listOf(
                    LoggedFoodEntry(
                        id = "f1",
                        dateIso = day0.toString(),
                        mealType = MealType.Lunch,
                        name = "Pasta",
                        servings = 1.0,
                        servingLabel = "1 bowl",
                        calories = 1100,
                        proteinG = 25,
                        carbsG = 160,
                        fatG = 38,
                    ),
                ),
            ),
        )
        assertEquals("nudge_protein_gap", computeGoalCoachingNudge(proteinGapState)?.id)

        // After 3-day cooldown expires -> mental health nudge can resurface again
        val day3 = day0.plusDays(3)
        val afterCooldown = dismissedSameDay.copy(
            currentDateIso = day3.toString(),
            food = dismissedSameDay.food.copy(currentDateIso = day3.toString()),
        )
        assertEquals("nudge_mental_health", computeGoalCoachingNudge(afterCooldown)?.id)
    }
}
