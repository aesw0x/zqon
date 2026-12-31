package com.aeswox.zqon

import com.aeswox.zqon.data.BodyMeasurementEntry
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
import com.aeswox.zqon.data.SavedMealCombo
import com.aeswox.zqon.data.SavedMealItem
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WorkoutRoutine
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.ZyqonBackupManager
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupHardeningTest {

    private fun sampleState(): ZyqonAppState {
        val orphanSuperset = PlannedExercise(
            id = "pe_orphan",
            exerciseId = "bench",
            name = "Bench Press",
            trackingMode = ExerciseTrackingMode.SetsReps,
            sets = 3,
            reps = 8,
            supersetGroupId = "ss_dead",
        )
        return ZyqonAppState(
            currentDateIso = "2026-12-30",
            userName = "Alex",
            userEmail = "",
            userTier = "",
            totalLifetimeWorkouts = 1,
            streakDays = 1,
            lastWorkoutDateIso = "2026-12-30",
            bodyWeightKg = 72.0,
            routines = listOf(
                WorkoutRoutine(
                    id = "r1",
                    title = "Push",
                    level = "Custom",
                    category = WorkoutCategory.Strength,
                    durationMinutes = 30,
                    gear = "Barbell",
                    muscles = listOf("Chest"),
                    exercises = listOf(orphanSuperset),
                ),
            ),
            exerciseLibrary = emptyList(),
            weeklySplit = listOf(
                WeeklySplitDay(
                    key = "mon",
                    shortLabel = "Mon",
                    fullName = "Monday",
                    focusLabel = "Push",
                    title = "Push",
                    durationMinutes = 30,
                    ctaLabel = "Start",
                    isRecoveryOrRest = false,
                    exercises = listOf(orphanSuperset),
                ),
            ),
            history = listOf(
                CompletedWorkoutLog(
                    id = "w1",
                    dateIso = "2026-12-30",
                    dayBadge = "WED",
                    title = "=SUM(A1:A2)",
                    durationMinutes = 40,
                    setsCompleted = 10,
                    calories = 280,
                    muscles = listOf("Chest"),
                    totalVolumeKg = 1234.5,
                ),
            ),
            muscleTargets = emptyList(),
            sleep = SleepState(
                durationMinutes = 450,
                score = 80,
                bedtime = "11:00 PM",
                wakeTime = "6:30 AM",
                deepPct = 20,
                remPct = 20,
                lightPct = 55,
                awakePct = 5,
                weeklyMinutes = emptyList(),
                targetMinutes = 480,
                windDownTime = "10:15 PM",
            ),
            food = FoodState(
                calorieGoal = 2200,
                proteinGoalG = 150,
                carbsGoalG = 240,
                fatGoalG = 65,
                entries = listOf(
                    LoggedFoodEntry(
                        id = "f1",
                        dateIso = "2026-12-30",
                        mealType = MealType.Breakfast,
                        name = "@Oats",
                        servings = 1.5,
                        servingLabel = "bowl",
                        calories = 300,
                        proteinG = 10,
                        carbsG = 50,
                        fatG = 6,
                    ),
                ),
                catalog = emptyList(),
                savedMeals = listOf(
                    SavedMealCombo(
                        id = "m1",
                        name = "Morning Oats",
                        defaultMealType = MealType.Breakfast,
                        items = listOf(SavedMealItem("Oats", 1.0, "bowl", 80, 300, 10, 50, 6)),
                    ),
                ),
            ),
            hydration = HydrationState(goalMl = 2500, entries = emptyList()),
            steps = StepsState(
                entries = listOf(DailyStepsEntry("2026-12-30", 5400)),
                lastRawSensorSteps = 98765,
            ),
            bodyMeasurements = listOf(
                BodyMeasurementEntry(dateIso = "2026-12-30", waistCm = 82.5),
            ),
            meditation = MeditationState(0, 0, 10, MeditationFocus.Breathwork),
            preferences = UserPreferencesState(
                hasCompletedOnboarding = false,
                lastHealthConnectSyncLabel = "Old Phone 9:00 AM",
            ),
        )
    }

    @Test
    fun preValidateBackupTextRejectsEmptyNonJsonAndOversizedAndStripsBom() {
        assertTrue(ZyqonBackupManager.preValidateBackupText("").isFailure)
        assertTrue(ZyqonBackupManager.preValidateBackupText("   \n ").isFailure)
        assertTrue(ZyqonBackupManager.preValidateBackupText("[1,2,3]").isFailure)
        assertTrue(ZyqonBackupManager.preValidateBackupText("hello world").isFailure)

        val bomJson = "\uFEFF  {\"app\":\"zqon\",\"state\":{}}  "
        val cleaned = ZyqonBackupManager.preValidateBackupText(bomJson).getOrThrow()
        assertEquals("{\"app\":\"zqon\",\"state\":{}}", cleaned)

        val oversized = "{" + "a".repeat(ZyqonBackupManager.MAX_BACKUP_BYTES) + "}"
        assertTrue(ZyqonBackupManager.preValidateBackupText(oversized).isFailure)
    }

    @Test
    fun validateBackupMetadataAndKeysRejectsForeignAppsFutureSchemasEmptyObjectsAndBadTypes() {
        val validKeys = setOf("preferences", "routines", "history")
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = validKeys,
                appTag = "zqon",
                schemaVersion = 2,
                hasExplicitStateKey = true,
                stateIsObject = true,
                arrayFieldsValid = true,
                prefsObjectValid = true,
            ).isSuccess,
        )
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = validKeys,
                appTag = "other_app",
                schemaVersion = 2,
                hasExplicitStateKey = true,
                stateIsObject = true,
                arrayFieldsValid = true,
                prefsObjectValid = true,
            ).isFailure,
        )
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = validKeys,
                appTag = "zqon",
                schemaVersion = 99,
                hasExplicitStateKey = true,
                stateIsObject = true,
                arrayFieldsValid = true,
                prefsObjectValid = true,
            ).isFailure,
        )
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = setOf("userName"),
                appTag = null,
                schemaVersion = null,
                hasExplicitStateKey = false,
                stateIsObject = true,
                arrayFieldsValid = true,
                prefsObjectValid = true,
            ).isFailure,
        )
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = validKeys,
                appTag = "zqon",
                schemaVersion = 2,
                hasExplicitStateKey = true,
                stateIsObject = true,
                arrayFieldsValid = false,
                prefsObjectValid = true,
            ).isFailure,
        )
        assertTrue(
            ZyqonBackupManager.validateBackupMetadataAndKeys(
                presentKeys = validKeys,
                appTag = "zqon",
                schemaVersion = 2,
                hasExplicitStateKey = true,
                stateIsObject = false,
                arrayFieldsValid = true,
                prefsObjectValid = true,
            ).isFailure,
        )
    }

    @Test
    fun sanitizeRestoredStateResetsSensorBaselineClearsOldHcLabelAndNormalizesSupersets() {
        val restored = ZyqonAppStore.sanitizeRestoredState(sampleState(), todayIso = "2026-12-30")
        assertNull(restored.steps.lastRawSensorSteps)
        assertTrue(restored.preferences.hasCompletedOnboarding)
        assertNull(restored.preferences.lastHealthConnectSyncLabel)
        assertNull(restored.routines[0].exercises[0].supersetGroupId)
        assertNull(restored.weeklySplit[0].exercises[0].supersetGroupId)
        assertEquals(5400, restored.steps.entries.first().totalSteps)
    }

    @Test
    fun csvExportsNeutralizeFormulaInjectionAndUseUsDecimalFormatting() {
        assertEquals("\"'=SUM(A1:A2)\"", ZyqonBackupManager.csvCell("=SUM(A1:A2)"))
        assertEquals("\"'+cmd\"", ZyqonBackupManager.csvCell("+cmd"))
        assertEquals("\"'-1+1\"", ZyqonBackupManager.csvCell("-1+1"))
        assertEquals("\"'@eval\"", ZyqonBackupManager.csvCell("@eval"))
        assertEquals("\"Oats \"\"Gold\"\"\"", ZyqonBackupManager.csvCell("Oats \"Gold\""))

        val workoutsCsv = ZyqonBackupManager.buildWorkoutsCsv(sampleState())
        assertTrue(workoutsCsv.contains("\"'=SUM(A1:A2)\""))
        assertTrue(workoutsCsv.contains(",1234.5,"))
        assertFalse(workoutsCsv.contains(",1234,5,"))

        val nutritionCsv = ZyqonBackupManager.buildNutritionCsv(sampleState())
        assertTrue(nutritionCsv.contains("\"'@Oats\""))
        assertTrue(nutritionCsv.contains(",1.50,"))
    }

    @Test
    fun formatRestoreSummaryIncludesCountsCleanly() {
        val summary = ZyqonBackupManager.formatRestoreSummary(sampleState())
        assertEquals("Restored 1 workouts & 1 routines, 1 saved meals, 1 tape logs", summary)
    }

    @Test
    fun validateSchemaVersionDistinguishesCorruptedFromNewer() {
        val validKeys = setOf("preferences", "routines", "weeklySplit")
        val corrupted = ZyqonBackupManager.validateBackupMetadataAndKeys(
            presentKeys = validKeys,
            appTag = "zqon",
            schemaVersion = 0,
            hasExplicitStateKey = true,
            stateIsObject = true,
            arrayFieldsValid = true,
            prefsObjectValid = true,
        )
        assertTrue(corrupted.isFailure)
        assertTrue(corrupted.exceptionOrNull()?.message?.contains("corrupted") == true)

        val newer = ZyqonBackupManager.validateBackupMetadataAndKeys(
            presentKeys = validKeys,
            appTag = "zqon",
            schemaVersion = ZyqonBackupManager.CURRENT_SCHEMA_VERSION + 1,
            hasExplicitStateKey = true,
            stateIsObject = true,
            arrayFieldsValid = true,
            prefsObjectValid = true,
        )
        assertTrue(newer.isFailure)
        assertTrue(newer.exceptionOrNull()?.message?.contains("newer version") == true)
    }

    @Test
    fun readBoundedBackupTextRejectsOversizedStream() {
        val oversized = ByteArray(ZyqonBackupManager.MAX_BACKUP_BYTES + 1) { 'a'.code.toByte() }
        val result = runCatching {
            ZyqonBackupManager.readBoundedBackupText(java.io.ByteArrayInputStream(oversized))
        }
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ZyqonBackupManager.BackupValidationException)
    }
}
