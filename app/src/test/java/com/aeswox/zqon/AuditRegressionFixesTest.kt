package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.DailyStepsEntry
import com.aeswox.zqon.data.ExercisePersonalBest
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FoodCatalogItem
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
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.ZyqonFoodSearch
import com.aeswox.zqon.data.clearWeeklyDayExercisesState
import com.aeswox.zqon.data.computeFatigueAssessment
import com.aeswox.zqon.data.computeGoalCoachingNudge
import com.aeswox.zqon.data.computeSleepScore
import com.aeswox.zqon.data.detectSessionPersonalRecords
import com.aeswox.zqon.data.resolveSupersetSetCompletion
import androidx.compose.ui.graphics.Color
import com.aeswox.zqon.notifications.ZyqonReminderScheduler
import com.aeswox.zqon.ui.session.ZyqonForm3DCatalog
import com.aeswox.zqon.ui.session.isFloorBodyweightExercise
import com.aeswox.zqon.ui.session.primaryPropAssetPath
import com.aeswox.zqon.ui.session.secondaryPropAssetPath
import com.aeswox.zqon.ui.session.skyboxColorForSrgbBackground
import com.aeswox.zqon.ui.session.tertiaryPropAssetPath
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.zip.GZIPInputStream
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

    @Test
    fun clearWeeklyDayExercisesStateClearsOnlyTargetDayAndSetsRest() {
        val sampleExercise = PlannedExercise(
            id = "p_bench",
            exerciseId = "bench",
            name = "Dumbbell Bench Press",
            trackingMode = ExerciseTrackingMode.SetsReps,
            sets = 4,
            reps = 10,
            weightKg = 16.0,
            restSeconds = 60,
            iconKey = "fitness_center",
        )
        val mon = WeeklySplitDay(
            key = "mon",
            shortLabel = "Mon",
            fullName = "Monday",
            focusLabel = "Monday · Chest & Shoulders",
            title = "DB Upper Push",
            durationMinutes = 61,
            ctaLabel = "Start Upper Push",
            isRecoveryOrRest = false,
            exercises = listOf(sampleExercise, sampleExercise.copy(id = "p_press", name = "Shoulder Press")),
        )
        val tue = WeeklySplitDay(
            key = "tue",
            shortLabel = "Tue",
            fullName = "Tuesday",
            focusLabel = "Tuesday · Back & Biceps",
            title = "DB Upper Pull",
            durationMinutes = 48,
            ctaLabel = "Start Upper Pull",
            isRecoveryOrRest = false,
            exercises = listOf(sampleExercise.copy(id = "p_row", name = "Dumbbell Row")),
        )
        val day0 = LocalDate.of(2026, 12, 31)
        val state = ZyqonAppState(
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
            weeklySplit = listOf(mon, tue),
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
            preferences = UserPreferencesState(),
        )

        val cleared = clearWeeklyDayExercisesState(state, "mon")
        val clearedMon = cleared.weeklySplit.first { it.key == "mon" }
        val untouchedTue = cleared.weeklySplit.first { it.key == "tue" }

        assertTrue(clearedMon.exercises.isEmpty())
        assertTrue(clearedMon.isRecoveryOrRest)
        assertEquals(0, clearedMon.durationMinutes)
        assertEquals("Start Recovery", clearedMon.ctaLabel)
        assertEquals("Monday · Recovery", clearedMon.focusLabel)
        assertEquals("DB Upper Push", clearedMon.title)

        assertEquals(tue, untouchedTue)
    }

    @Test
    fun form3DCatalogMatchesExerciseCatalogAndAllAssetFilesExist() {
        val assetsRoot = listOf(File("src/main/assets"), File("app/src/main/assets"))
            .firstOrNull { it.isDirectory }
            ?: error("Could not locate app assets directory")

        val specs = ZyqonForm3DCatalog.specs
        assertEquals(139, specs.size)
        assertEquals("Duplicate IDs found in ZyqonForm3DCatalog", specs.size, specs.map { it.id }.toSet().size)
        assertEquals(129, ZyqonForm3DCatalog.findById("shadow_boxing")?.animationIndex)

        val catalogText = File(assetsRoot, "exercise_catalog.json").readText()
        val catalogIds = Regex(""""id"\s*:\s*"([^"]+)"""")
            .findAll(catalogText)
            .map { it.groupValues[1] }
            .toSet()
        val missingFromCatalog = specs.filterNot { it.id in catalogIds }.map { it.id }
        assertTrue("Missing from exercise_catalog.json: $missingFromCatalog", missingFromCatalog.isEmpty())

        val idleFile = File(assetsRoot, ZyqonForm3DCatalog.IDLE_CHARACTER_ASSET_PATH)
        assertTrue("Missing ${idleFile.path}", idleFile.isFile)
        val rawGlb = GZIPInputStream(idleFile.inputStream()).use { it.readBytes() }
        val headerBuf = ByteBuffer.wrap(rawGlb).order(ByteOrder.LITTLE_ENDIAN)
        val magic = headerBuf.getInt(0)
        assertEquals(0x46546C67, magic)
        val chunkLen = headerBuf.getInt(12)
        val gltfText = String(rawGlb, 20, chunkLen, Charsets.UTF_8)
        val animSectionStart = gltfText.indexOf("\"animations\"")
        assertTrue("Missing animations section in GLB JSON", animSectionStart >= 0)
        val animArrayStart = gltfText.indexOf('[', animSectionStart)
        var depth = 0
        var animArrayEnd = -1
        for (i in animArrayStart until gltfText.length) {
            when (gltfText[i]) {
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) {
                        animArrayEnd = i
                        break
                    }
                }
            }
        }
        assertTrue("Unterminated animations array in GLB JSON", animArrayEnd > animArrayStart)
        val animArrayText = gltfText.substring(animArrayStart, animArrayEnd + 1)
        val animNames = Regex(""""name"\s*:\s*"([^"]+)"""")
            .findAll(animArrayText)
            .map { it.groupValues[1] }
            .toList()
        val animCount = animNames.size
        assertEquals(145, animCount)
        assertEquals("ShadowBoxing", animNames[129])

        val outOfRange = specs.filter { it.animationIndex !in 0 until animCount }.map { "${it.id}:${it.animationIndex}" }
        assertTrue("Animation indices out of range: $outOfRange", outOfRange.isEmpty())

        val missingAssets = mutableListOf<String>()
        specs.forEach { spec ->
            val propType = spec.propPlacement.propType
            listOfNotNull(
                primaryPropAssetPath(propType),
                secondaryPropAssetPath(propType),
                tertiaryPropAssetPath(propType),
            ).forEach { relPath ->
                if (!File(assetsRoot, relPath).isFile) {
                    missingAssets.add("${spec.id} -> $relPath")
                }
            }
        }
        assertTrue("Missing 3D asset files: $missingAssets", missingAssets.isEmpty())
    }

    @Test
    fun floorBodyweightDetectionCoversNewFloorExercisesAndExcludesStanding() {
        val floorIds = listOf(
            "pushups",
            "push_up_wide",
            "sit_up",
            "3_4_sit_up",
            "crunches",
            "air_bike",
            "plank",
            "side_bridge",
            "butt_lift_bridge",
            "glute_kickback",
            "body_up",
            "toe_touchers",
            "alternate_heel_touchers",
            "scissor_kick",
            "leg_lift",
            "bent_knee_hip_raise",
        )
        floorIds.forEach { id ->
            assertTrue("Expected $id to be detected as floor exercise", isFloorBodyweightExercise(id))
        }

        val standingIds = listOf(
            "shadow_boxing",
            "handstand_push_ups",
            "burpees",
            "jumping_jacks",
            "bodyweight_squat",
        )
        standingIds.forEach { id ->
            assertFalse("Expected $id NOT to be detected as floor exercise", isFloorBodyweightExercise(id))
        }
    }

    @Test
    fun foodCatalogServingsAndNutritionAreRealisticAndConsistent() {
        val assetsRoot = listOf(File("src/main/assets"), File("app/src/main/assets"))
            .firstOrNull { it.isDirectory }
            ?: error("Could not locate app assets directory")
        val text = File(assetsRoot, "food_catalog.json").readText()
        val objRegex = Regex("""\{[^{}]*\}""")
        val idRegex = Regex(""""id"\s*:\s*"([^"]+)"""")
        val gramsRegex = Regex(""""servingGrams"\s*:\s*(-?\d+)""")
        val kcalRegex = Regex(""""caloriesPerServing"\s*:\s*(-?\d+)""")

        data class FoodRow(val id: String, val grams: Int, val kcal: Int)

        val rows = objRegex.findAll(text).mapNotNull { m ->
            val block = m.value
            val id = idRegex.find(block)?.groupValues?.get(1) ?: return@mapNotNull null
            val grams = gramsRegex.find(block)?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
            val kcal = kcalRegex.find(block)?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
            FoodRow(id, grams, kcal)
        }.toList()

        assertTrue("Expected 2200+ food rows, got ${rows.size}", rows.size >= 2200)
        assertEquals("Duplicate food IDs found", rows.size, rows.map { it.id }.toSet().size)

        val byId = rows.associateBy { it.id }
        assertEquals(50, byId["boiled_egg"]?.grams)
        assertEquals(50, byId["eggs"]?.grams)
        assertEquals(50, byId["ifct_m004"]?.grams)

        rows.filter { it.id.startsWith("ifct_t") }.forEach { row ->
            assertTrue("Expected oil/ghee ${row.id} <= 15 g, got ${row.grams}", row.grams <= 15)
        }
        assertTrue(
            "Expected ifct_n001 kcal in 180..210, got ${byId["ifct_n001"]?.kcal}",
            (byId["ifct_n001"]?.kcal ?: -1) in 180..210,
        )
        assertEquals(14, byId["usda_f_2758986"]?.grams)
        assertTrue((byId["usda_f_2758986"]?.kcal ?: 0) >= 80)
        assertTrue((byId["usda_f_2727581"]?.kcal ?: 0) >= 40)

        rows.forEach { row ->
            assertTrue("Invalid servingGrams for ${row.id}: ${row.grams}", row.grams >= 1)
            assertTrue("Excessive caloriesPerServing for ${row.id}: ${row.kcal}", row.kcal in 0..650)
        }
    }

    @Test
    fun keralaFoodsExistAndSearchAliasesWork() {
        val assetsRoot = listOf(File("src/main/assets"), File("app/src/main/assets"))
            .firstOrNull { it.isDirectory }
            ?: error("Could not locate app assets directory")
        val text = File(assetsRoot, "food_catalog.json").readText()
        val objRegex = Regex("""\{[^{}]*\}""")
        val idRegex = Regex(""""id"\s*:\s*"([^"]+)"""")
        val nameRegex = Regex(""""name"\s*:\s*"([^"]+)"""")
        val labelRegex = Regex(""""servingLabel"\s*:\s*"([^"]+)"""")
        val gramsRegex = Regex(""""servingGrams"\s*:\s*(-?\d+)""")
        val kcalRegex = Regex(""""caloriesPerServing"\s*:\s*(-?\d+)""")
        val proteinRegex = Regex(""""proteinG"\s*:\s*(-?\d+)""")
        val carbsRegex = Regex(""""carbsG"\s*:\s*(-?\d+)""")
        val fatRegex = Regex(""""fatG"\s*:\s*(-?\d+)""")

        val catalog = objRegex.findAll(text).mapNotNull { m ->
            val b = m.value
            val id = idRegex.find(b)?.groupValues?.get(1) ?: return@mapNotNull null
            FoodCatalogItem(
                id = id,
                name = nameRegex.find(b)?.groupValues?.get(1) ?: "",
                servingLabel = labelRegex.find(b)?.groupValues?.get(1) ?: "",
                servingGrams = gramsRegex.find(b)?.groupValues?.get(1)?.toInt() ?: 0,
                caloriesPerServing = kcalRegex.find(b)?.groupValues?.get(1)?.toInt() ?: 0,
                proteinG = proteinRegex.find(b)?.groupValues?.get(1)?.toInt() ?: 0,
                carbsG = carbsRegex.find(b)?.groupValues?.get(1)?.toInt() ?: 0,
                fatG = fatRegex.find(b)?.groupValues?.get(1)?.toInt() ?: 0,
                suggestedMeals = listOf(MealType.Breakfast, MealType.Lunch, MealType.Dinner, MealType.Snack),
            )
        }.toList()
        val byId = catalog.associateBy { it.id }

        val requiredKerala = listOf(
            "kerala_thattu_dosa", "coconut_chutney", "thenga_chammanthi", "avial",
            "kappa_puzhukku", "pazham_pori", "kerala_matta_rice",
            "kerala_chicken_stew", "kerala_meen_fry", "palada_payasam",
        )
        requiredKerala.forEach { fid ->
            val item = byId[fid]
            assertTrue("Missing Kerala food $fid", item != null)
            assertTrue("Expected $fid to match Indian filter", ZyqonFoodSearch.isIndianFood(item!!))
        }
        assertEquals(55, byId["appam"]?.servingGrams)
        assertEquals(55, byId["idiyappam"]?.servingGrams)
        assertEquals(55, byId["idli"]?.servingGrams)

        val index = ZyqonFoodSearch.buildIndex(catalog)
        assertEquals("appam", ZyqonFoodSearch.search(index, "aappam", MealType.Breakfast).firstOrNull()?.id)
        assertEquals("idiyappam", ZyqonFoodSearch.search(index, "idiyapppam", MealType.Breakfast).firstOrNull()?.id)
        assertEquals("kerala_thattu_dosa", ZyqonFoodSearch.search(index, "thattu dosa", MealType.Breakfast).firstOrNull()?.id)
        assertEquals("coconut_chutney", ZyqonFoodSearch.search(index, "coconut chutney", MealType.Breakfast).firstOrNull()?.id)
        val chammanthiIds = ZyqonFoodSearch.search(index, "chammanthi", MealType.Lunch).map { it.id }
        assertTrue("Expected chammanthi search to include thenga_chammanthi", "thenga_chammanthi" in chammanthiIds)
    }
}
