package com.aeswox.zqon

import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeightLogEntry
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeWeeklyCheckIn
import com.aeswox.zqon.ui.components.AthleteGender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WeeklyCheckInEngineTest {
    private val today = LocalDate.of(2026, 12, 29)

    private fun makeState(
        bodyWeightKg: Double = 75.0,
        targetWeightKg: Double = 70.0,
        calorieGoal: Int = 2100,
        proteinGoalG: Int = 140,
        carbsGoalG: Int = 210,
        gender: AthleteGender = AthleteGender.Male,
        weights: List<WeightLogEntry>,
        foodDays: Int = 5,
        trainingPhase: TrainingPhase = when {
            targetWeightKg < bodyWeightKg - 0.5 -> TrainingPhase.Cut
            targetWeightKg > bodyWeightKg + 0.5 -> TrainingPhase.Build
            else -> TrainingPhase.Maintain
        },
    ): ZyqonAppState {
        val foodEntries = (0 until foodDays).map { offset ->
            LoggedFoodEntry(
                id = "f_$offset",
                dateIso = today.minusDays(offset.toLong()).toString(),
                mealType = MealType.Lunch,
                name = "Meal",
                servings = 1.0,
                servingLabel = "1 bowl",
                calories = calorieGoal,
                proteinG = proteinGoalG,
                carbsG = carbsGoalG,
                fatG = 65,
            )
        }
        return ZyqonAppState(
            currentDateIso = today.toString(),
            userName = "Test",
            userEmail = "",
            userTier = "",
            totalLifetimeWorkouts = 0,
            streakDays = 0,
            bodyWeightKg = bodyWeightKg,
            targetWeightKg = targetWeightKg,
            routines = emptyList(),
            exerciseLibrary = emptyList(),
            weeklySplit = emptyList(),
            history = emptyList(),
            muscleTargets = emptyList(),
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
                proteinGoalG = proteinGoalG,
                carbsGoalG = carbsGoalG,
                fatGoalG = 65,
                entries = foodEntries,
                catalog = emptyList(),
                currentDateIso = today.toString(),
            ),
            hydration = HydrationState(goalMl = 2500, entries = emptyList(), currentDateIso = today.toString()),
            weightHistory = weights,
            meditation = MeditationState(
                streakDays = 0,
                totalSessionsLogged = 0,
                selectedDurationMinutes = 10,
                selectedFocus = MeditationFocus.Breathwork,
            ),
            preferences = UserPreferencesState(
                athleteGender = gender,
                useMetricUnits = true,
                trainingPhase = trainingPhase,
            ),
        )
    }

    @Test
    fun fatLossOnTrackNeedsNoAdjustment() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.4),
            WeightLogEntry(today.minusDays(3).toString(), 75.0),
            WeightLogEntry(today.toString(), 75.0),
        )
        val result = computeWeeklyCheckIn(makeState(weights = weights), today)
        assertNull(result.suggestedCalorieGoal)
        assertTrue(result.headline.contains("on track"))
    }

    @Test
    fun fatLossPlateauTrimsCaloriesAndCarbs() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.0),
            WeightLogEntry(today.minusDays(3).toString(), 75.05),
            WeightLogEntry(today.toString(), 75.05),
        )
        val result = computeWeeklyCheckIn(makeState(calorieGoal = 2100, carbsGoalG = 210, weights = weights, foodDays = 5), today)
        assertEquals(2000, result.suggestedCalorieGoal)
        assertEquals(185, result.suggestedCarbsGoalG)
        assertNotNull(result.actionLabel)
    }

    @Test
    fun fatLossTooFastEasesDeficit() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 76.1),
            WeightLogEntry(today.minusDays(3).toString(), 75.0),
            WeightLogEntry(today.toString(), 75.0),
        )
        val result = computeWeeklyCheckIn(makeState(calorieGoal = 2000, weights = weights), today)
        assertEquals(2100, result.suggestedCalorieGoal)
        assertTrue(result.headline.contains("quickly"))
    }

    @Test
    fun respectsCalorieFloorForMale() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.0),
            WeightLogEntry(today.minusDays(2).toString(), 75.1),
            WeightLogEntry(today.toString(), 75.1),
        )
        val result = computeWeeklyCheckIn(makeState(calorieGoal = 1600, gender = AthleteGender.Male, weights = weights, foodDays = 5), today)
        assertNull(result.suggestedCalorieGoal)
        assertTrue(result.detail.contains("floor"))
    }

    @Test
    fun leanGainStallRaisesCalories() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 70.0),
            WeightLogEntry(today.minusDays(2).toString(), 70.0),
            WeightLogEntry(today.toString(), 70.0),
        )
        val result = computeWeeklyCheckIn(
            makeState(bodyWeightKg = 70.0, targetWeightKg = 75.0, calorieGoal = 2700, carbsGoalG = 320, weights = weights, foodDays = 5),
            today,
        )
        assertEquals(2850, result.suggestedCalorieGoal)
        assertEquals(357, result.suggestedCarbsGoalG)
    }

    @Test
    fun cooldownSuppressesConsecutiveCalorieTrims() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.0),
            WeightLogEntry(today.minusDays(3).toString(), 75.05),
            WeightLogEntry(today.toString(), 75.05),
        )
        val base = makeState(calorieGoal = 2100, carbsGoalG = 210, weights = weights, foodDays = 5)
        val withRecentCheckIn = base.copy(
            preferences = base.preferences.copy(lastCalorieCheckInDateIso = today.minusDays(2).toString()),
        )
        val result = computeWeeklyCheckIn(withRecentCheckIn, today)
        assertNull(result.suggestedCalorieGoal)
        assertTrue(result.detail.contains("2 days ago"))
    }

    @Test
    fun insufficientWeighInsPromptsUserWithoutAdjustment() {
        val weights = listOf(
            WeightLogEntry(today.toString(), 75.0),
        )
        val result = computeWeeklyCheckIn(makeState(weights = weights), today)
        assertNull(result.suggestedCalorieGoal)
        assertEquals(1, result.recentWeighInCount)
    }

    @Test
    fun explicitMaintainPhaseDoesNotPrescribeCutEvenWhenTargetWeightIsLower() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 80.0),
            WeightLogEntry(today.minusDays(2).toString(), 80.05),
            WeightLogEntry(today.toString(), 80.05),
        )
        val result = computeWeeklyCheckIn(
            makeState(
                bodyWeightKg = 80.0,
                targetWeightKg = 70.0,
                calorieGoal = 2400,
                weights = weights,
                foodDays = 5,
                trainingPhase = TrainingPhase.Maintain,
            ),
            today,
        )
        assertNull(result.suggestedCalorieGoal)
    }

    @Test
    fun calorieFloorNeverEmitsHigherSuggestedGoal() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 75.0),
            WeightLogEntry(today.minusDays(2).toString(), 75.1),
            WeightLogEntry(today.toString(), 75.1),
        )
        val result = computeWeeklyCheckIn(
            makeState(
                bodyWeightKg = 75.0,
                targetWeightKg = 70.0,
                calorieGoal = 1500,
                gender = AthleteGender.Male,
                weights = weights,
                foodDays = 5,
                trainingPhase = TrainingPhase.Cut,
            ),
            today,
        )
        assertNull(result.suggestedCalorieGoal)
    }

    @Test
    fun calorieCeilingNeverEmitsLowerSuggestedGoal() {
        val weights = listOf(
            WeightLogEntry(today.minusDays(10).toString(), 70.0),
            WeightLogEntry(today.minusDays(2).toString(), 70.0),
            WeightLogEntry(today.toString(), 70.0),
        )
        val result = computeWeeklyCheckIn(
            makeState(
                bodyWeightKg = 70.0,
                targetWeightKg = 75.0,
                calorieGoal = 6000,
                weights = weights,
                foodDays = 5,
                trainingPhase = TrainingPhase.Build,
            ),
            today,
        )
        assertNull(result.suggestedCalorieGoal)
    }
}
