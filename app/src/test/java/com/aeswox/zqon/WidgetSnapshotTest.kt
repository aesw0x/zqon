package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.DailyStepsEntry
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WaterLogEntry
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.widget.buildWidgetSnapshot
import com.aeswox.zqon.widget.formatWidgetDisplay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WidgetSnapshotTest {

    private val wednesday = LocalDate.of(2026, 12, 30) // DayOfWeek.WEDNESDAY -> "wed"

    private fun sampleState(
        isRestDay: Boolean = false,
        useMetric: Boolean = true,
    ): ZyqonAppState {
        val wedExercises = if (isRestDay) {
            emptyList()
        } else {
            listOf(
                PlannedExercise("p1", "bench", "Bench Press", ExerciseTrackingMode.SetsReps, 3, 8),
                PlannedExercise("p2", "row", "Barbell Row", ExerciseTrackingMode.SetsReps, 3, 8),
            )
        }
        return ZyqonAppState(
            currentDateIso = wednesday.toString(),
            userName = "Alex",
            userEmail = "",
            userTier = "",
            totalLifetimeWorkouts = 3,
            streakDays = 1,
            lastWorkoutDateIso = wednesday.toString(),
            bodyWeightKg = 72.0,
            routines = emptyList(),
            exerciseLibrary = emptyList(),
            weeklySplit = listOf(
                WeeklySplitDay(
                    key = "wed",
                    shortLabel = "Wed",
                    fullName = "Wednesday",
                    focusLabel = if (isRestDay) "Recovery" else "Upper",
                    title = if (isRestDay) "Rest Day" else "Push & Pull",
                    durationMinutes = if (isRestDay) 0 else 42,
                    ctaLabel = if (isRestDay) "Rest" else "Start",
                    isRecoveryOrRest = isRestDay,
                    exercises = wedExercises,
                ),
            ),
            history = listOf(
                CompletedWorkoutLog("h1", wednesday.toString(), "WED", "Push", 40, 12, 260, listOf("Chest")),
            ),
            muscleTargets = emptyList(),
            sleep = SleepState(450, 82, "11:00 PM", "6:30 AM", 20, 20, 55, 5, emptyList(), 480, "10:15 PM"),
            food = FoodState(
                calorieGoal = 2200,
                proteinGoalG = 150,
                carbsGoalG = 240,
                fatGoalG = 65,
                entries = listOf(
                    LoggedFoodEntry("f1", wednesday.toString(), MealType.Breakfast, "Oats", 1.0, "bowl", 80, 450, 18, 60, 10),
                ),
                catalog = emptyList(),
                currentDateIso = wednesday.toString(),
            ),
            hydration = HydrationState(
                goalMl = 2500,
                entries = listOf(
                    WaterLogEntry("w1", wednesday.toString(), 750, "9:00 AM"),
                ),
                currentDateIso = wednesday.toString(),
            ),
            steps = StepsState(
                dailyGoal = 8000,
                entries = listOf(DailyStepsEntry(wednesday.toString(), sensorSteps = 5400)),
                currentDateIso = wednesday.toString(),
            ),
            meditation = MeditationState(0, 0, 10, MeditationFocus.Breathwork),
            preferences = UserPreferencesState(
                weeklyGoal = 3,
                useMetricUnits = useMetric,
            ),
        )
    }

    @Test
    fun buildWidgetSnapshotCapturesTodayWorkoutConsistencyAndDailyTotals() {
        val snap = buildWidgetSnapshot(sampleState(isRestDay = false), wednesday)
        assertEquals("2026-12-30", snap.dateIso)
        assertEquals("Push & Pull", snap.todayWorkoutTitle)
        assertEquals("42m · 2 exercises", snap.todayWorkoutSubtitle)
        assertEquals("wed", snap.todayWorkoutDayKey)
        assertFalse(snap.isRestDay)
        assertEquals(1, snap.thisWeekWorkouts)
        assertEquals(450, snap.caloriesLogged)
        assertEquals(750, snap.waterMl)
        assertEquals(5400, snap.stepsToday)
    }

    @Test
    fun formatWidgetDisplayResetsStaleDayCountersAndFormatsMetricAndImperial() {
        val metricSnap = buildWidgetSnapshot(sampleState(useMetric = true), wednesday)
        val sameDay = formatWidgetDisplay(metricSnap, nowDateIso = "2026-12-30")
        assertEquals("Start", sameDay.primaryCtaLabel)
        assertEquals("450", sameDay.caloriesValue)
        assertEquals("5,400", sameDay.stepsValue)
        // 2500 ml base goal + 300 ml workout sweat bonus for the 40m logged workout.
        assertEquals("/ 2.8 L", sameDay.waterCaption)
        assertEquals("+250 ml", sameDay.quickWaterLabel)
        assertEquals(250, sameDay.quickWaterAmountMl)

        val nextDay = formatWidgetDisplay(metricSnap, nowDateIso = "2026-12-31")
        assertEquals("0", nextDay.caloriesValue)
        assertEquals("0", nextDay.stepsValue)
        assertTrue(nextDay.waterValue.startsWith("0"))

        val imperialSnap = buildWidgetSnapshot(sampleState(useMetric = false), wednesday)
        val imp = formatWidgetDisplay(imperialSnap, nowDateIso = "2026-12-30")
        assertEquals("+8 oz", imp.quickWaterLabel)
        assertEquals(237, imp.quickWaterAmountMl)
    }

    @Test
    fun formatWidgetDisplayShowsRestDayWorkoutsCtaWhenTodayIsRest() {
        val snap = buildWidgetSnapshot(sampleState(isRestDay = true), wednesday)
        val display = formatWidgetDisplay(snap, nowDateIso = "2026-12-30")
        assertTrue(snap.isRestDay)
        assertEquals("Workouts", display.primaryCtaLabel)
        assertEquals("Recovery day", display.workoutSubtitle)
    }
}
