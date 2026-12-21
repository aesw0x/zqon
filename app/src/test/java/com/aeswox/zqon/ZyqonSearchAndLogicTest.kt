package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.DailyStepsEntry
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FoodCatalogItem
import com.aeswox.zqon.data.GoalPace
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.MartialArtStyle
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.TimedPrescription
import com.aeswox.zqon.data.TimedWorkoutPrescriptions
import com.aeswox.zqon.data.TrainingFocus
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.WaterLogEntry
import com.aeswox.zqon.data.WeeklyPlanPreset
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.ZyqonFoodSearch
import com.aeswox.zqon.data.ZyqonInitialData
import com.aeswox.zqon.data.computeAgeFromBirthday
import com.aeswox.zqon.data.estimateRoutineDurationMinutes
import com.aeswox.zqon.data.estimateSmartNutritionGoals
import com.aeswox.zqon.data.estimateWorkoutCalories
import com.aeswox.zqon.data.formatBirthdayDisplay
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.data.referenceBodyWeightKg
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZyqonSearchAndLogicTest {

    private fun ex(
        id: String,
        name: String,
        primary: List<String>,
        secondary: List<String> = emptyList(),
        equipment: String = "Bodyweight",
        category: String = "Strength",
        isCustom: Boolean = false,
    ) = ExerciseDefinition(
        id = id,
        name = name,
        category = "$category · ${primary.first()}",
        muscles = (primary + secondary).distinct(),
        equipment = equipment,
        pbWeightKg = 0.0,
        pbReps = 0,
        pbDate = "—",
        formCues = listOf("Keep core braced"),
        primaryMuscles = primary,
        secondaryMuscles = secondary,
        isCustom = isCustom,
    )

    private val sampleExercises = listOf(
        ex("push_up", "Push-Up", listOf("Chest"), listOf("Triceps", "Shoulders")),
        ex("incline_push_up", "Incline Push-Up", listOf("Chest"), listOf("Triceps")),
        ex("chin_up", "Chin-Up", listOf("Lats"), listOf("Biceps")),
        ex("pull_up", "Pullups", listOf("Lats"), listOf("Biceps")),
        ex("ab_machine", "Ab Crunch Machine", listOf("Abdominals"), equipment = "Machine"),
        ex("db_shoulder_press", "Dumbbell Shoulder Press", listOf("Shoulders"), listOf("Triceps"), equipment = "Dumbbells"),
        ex("oh_tri_ext", "Cable Rope Overhead Triceps Extension", listOf("Triceps"), equipment = "Cable"),
        ex("rdl", "Romanian Deadlift", listOf("Hamstrings"), listOf("Glutes", "Lower Back"), equipment = "Barbell"),
        ex("hurdle", "Hurdle Hops", listOf("Quadriceps"), category = "Plyometrics"),
        ex("calf_raise", "Barbell Seated Calf Raise", listOf("Calves"), equipment = "Barbell"),
        ex("bw_flyes", "Bodyweight Flyes", listOf("Chest"), listOf("Shoulders")),
        ex("butterfly", "Butterfly", listOf("Chest"), equipment = "Machine"),
        ex("swim_butterfly", "Swimming, Butterfly", listOf("Shoulders"), category = "Cardio"),
        ex("bb_throw", "Medicine Ball Throw", listOf("Chest"), equipment = "Medicine Ball", category = "Plyometrics"),
        ex("barbell_row", "Bent Over Barbell Row", listOf("Middle Back"), listOf("Lats", "Biceps"), equipment = "Barbell"),
        ex("glute_bridge", "Barbell Glute Bridge", listOf("Glutes"), listOf("Hamstrings"), equipment = "Barbell"),
        ex("incline_curl", "Incline Dumbbell Curl", listOf("Biceps"), equipment = "Dumbbells"),
    )

    @Test
    fun canonicalKey_normalizesSpacesHyphensAndPlurals() {
        val push = ZyqonMuscleCatalog.canonicalExerciseKey("Push-Up")
        assertEquals(push, ZyqonMuscleCatalog.canonicalExerciseKey("pushups"))
        assertEquals(push, ZyqonMuscleCatalog.canonicalExerciseKey("push ups"))
        assertEquals(push, ZyqonMuscleCatalog.canonicalExerciseKey("Push-Ups"))
        assertEquals("calf", ZyqonMuscleCatalog.canonicalExerciseKey("calves"))
        assertEquals("fly", ZyqonMuscleCatalog.canonicalExerciseKey("flyes"))
        assertEquals("fly", ZyqonMuscleCatalog.canonicalExerciseKey("flies"))
    }

    @Test
    fun search_avoidsMidWordFalsePositives() {
        val index = ZyqonMuscleCatalog.buildSearchIndex(sampleExercises)

        val chin = ZyqonMuscleCatalog.searchExercisesSmart(index, "chin", "All").matches.map { it.id }
        assertTrue("chin_up" in chin)
        assertFalse("ab_machine" in chin)

        val rdl = ZyqonMuscleCatalog.searchExercisesSmart(index, "rdl", "All").matches.map { it.id }
        assertEquals(listOf("rdl"), rdl)
        assertFalse("hurdle" in rdl)

        val row = ZyqonMuscleCatalog.searchExercisesSmart(index, "row", "All").matches.map { it.id }
        assertTrue("barbell_row" in row)
        assertFalse("bb_throw" in row)
    }

    @Test
    fun search_handlesPhraseSynonymsAndStopWords() {
        val index = ZyqonMuscleCatalog.buildSearchIndex(sampleExercises)

        val ohp = ZyqonMuscleCatalog.searchExercisesSmart(index, "ohp", "All").matches.map { it.id }
        assertTrue("db_shoulder_press" in ohp)
        assertFalse("oh_tri_ext" in ohp)

        val pecDeck = ZyqonMuscleCatalog.searchExercisesSmart(index, "pec deck", "All").matches.map { it.id }
        assertTrue("butterfly" in pecDeck)
        assertFalse("swim_butterfly" in pecDeck)

        val hipThrust = ZyqonMuscleCatalog.searchExercisesSmart(index, "hip thrust", "All").matches.map { it.id }
        assertTrue("glute_bridge" in hipThrust)

        val calves = ZyqonMuscleCatalog.searchExercisesSmart(index, "exercises for calves", "All").matches.map { it.id }
        assertTrue("calf_raise" in calves)
    }

    @Test
    fun search_handlesTyposAndPriorityTieBreak() {
        val index = ZyqonMuscleCatalog.buildSearchIndex(sampleExercises)

        val typo = ZyqonMuscleCatalog.searchExercisesSmart(index, "romnian deadlft", "All").matches.map { it.id }
        assertTrue("rdl" in typo)

        val homeChest = ZyqonMuscleCatalog.searchExercisesSmart(
            index = index,
            query = "home chest",
            muscleFilter = "All",
            priorityExerciseIds = setOf("bw_flyes"),
        ).matches.map { it.id }
        assertTrue("bw_flyes" in homeChest)
        assertTrue("push_up" in homeChest)
        assertEquals("bw_flyes", homeChest.first())
    }

    @Test
    fun search_returnsCrossFilterCountAndClosestMatches() {
        val index = ZyqonMuscleCatalog.buildSearchIndex(sampleExercises)

        val cross = ZyqonMuscleCatalog.searchExercisesSmart(index, "calf raise", "Chest")
        assertTrue(cross.matches.isEmpty())
        assertTrue(cross.crossFilterMatchCount >= 1)

        val closest = ZyqonMuscleCatalog.searchExercisesSmart(index, "seated barbell incline curl", "All")
        assertTrue(closest.matches.isEmpty())
        assertTrue(closest.closestMatches.any { it.id == "incline_curl" })
    }

    @Test
    fun duplicateDetection_isStrictlyLexical() {
        val exact = ZyqonMuscleCatalog.findDuplicateExercises(sampleExercises, "push ups")
        assertNotNull(exact.exactMatch)
        assertEquals("push_up", exact.exactMatch?.id)

        val synonymOnly = ZyqonMuscleCatalog.findDuplicateExercises(sampleExercises, "Barbell Hip Thrust")
        assertNull(synonymOnly.exactMatch)
    }

    @Test
    fun foodSearch_handlesAliasesPluralsTyposAndRecency() {
        val catalog = listOf(
            FoodCatalogItem("egg", "Boiled Egg", "1 egg", 50, 78, 6, 1, 5, listOf(MealType.Breakfast)),
            FoodCatalogItem("chicken", "Grilled Chicken Breast", "100 g", 100, 165, 31, 0, 4, listOf(MealType.Lunch)),
            FoodCatalogItem("curd", "Plain Curd", "1 bowl", 150, 98, 5, 7, 5, listOf(MealType.Lunch)),
            FoodCatalogItem("paneer_tikka", "Paneer Tikka", "100 g", 100, 260, 18, 6, 18, listOf(MealType.Dinner)),
        )
        val index = ZyqonFoodSearch.buildIndex(catalog)

        assertEquals("egg", ZyqonFoodSearch.search(index, "eggs", MealType.Lunch).first().id)
        assertEquals("chicken", ZyqonFoodSearch.search(index, "chiken", MealType.Lunch).first().id)
        assertEquals("curd", ZyqonFoodSearch.search(index, "yogurt", MealType.Lunch).first().id)
        assertEquals("paneer_tikka", ZyqonFoodSearch.search(index, "tikka panner", MealType.Lunch).first().id)

        val emptyWithRecent = ZyqonFoodSearch.search(index, "", MealType.Breakfast, recentFoodNames = listOf("Paneer Tikka"))
        assertEquals("paneer_tikka", emptyWithRecent.first().id)
    }

    @Test
    fun formatHelpers_returnExpectedLabels() {
        assertEquals("45s", formatDurationCompact(45))
        assertEquals("3m", formatDurationCompact(180))
        assertEquals("1h 15m", formatDurationCompact(4500))
        assertEquals("Off", formatRestSeconds(0))
        assertEquals("90s", formatRestSeconds(90))
        assertEquals("2m", formatRestSeconds(120))
        assertEquals("60 kg", formatWeight(60.0, useMetricUnits = true))
    }

    @Test
    fun starterWeeklyPresets_areValidAndDetectEdits() {
        val presets = ZyqonInitialData.buildStarterWeeklyPresets(sampleExercises)
        assertEquals(8, presets.size)
        presets.forEach { preset ->
            assertEquals(7, preset.days.size)
            assertTrue(preset.matchesSplit(preset.days))
        }
        val first = presets.first()
        val modified = first.days.mapIndexed { idx, day ->
            if (idx == 0) day.copy(title = "Custom Push") else day
        }
        assertFalse(first.matchesSplit(modified))
    }

    @Test
    fun hydrationAndSteps_reportUncappedPercentAndClampedBarProgress() {
        val today = "2026-12-20"

        val zeroHydration = HydrationState(goalMl = 2500, entries = emptyList(), currentDateIso = today)
        assertEquals(0f, zeroHydration.rawProgressFraction, 0.0001f)
        assertEquals(0f, zeroHydration.progressFraction, 0.0001f)
        assertEquals(0, zeroHydration.percentComplete)

        val partialHydration = HydrationState(
            goalMl = 2000,
            entries = listOf(WaterLogEntry(id = "w1", dateIso = today, amountMl = 500, timeLabel = "9:00 AM")),
            currentDateIso = today,
        )
        assertEquals(0.25f, partialHydration.rawProgressFraction, 0.0001f)
        assertEquals(0.25f, partialHydration.progressFraction, 0.0001f)
        assertEquals(25, partialHydration.percentComplete)

        val exactHydration = HydrationState(
            goalMl = 2000,
            entries = listOf(WaterLogEntry(id = "w1", dateIso = today, amountMl = 2000, timeLabel = "6:00 PM")),
            currentDateIso = today,
        )
        assertEquals(1f, exactHydration.rawProgressFraction, 0.0001f)
        assertEquals(1f, exactHydration.progressFraction, 0.0001f)
        assertEquals(100, exactHydration.percentComplete)

        val overHydration = HydrationState(
            goalMl = 2000,
            entries = listOf(WaterLogEntry(id = "w1", dateIso = today, amountMl = 2400, timeLabel = "8:00 PM")),
            currentDateIso = today,
        )
        assertEquals(1.2f, overHydration.rawProgressFraction, 0.0001f)
        assertEquals(1f, overHydration.progressFraction, 0.0001f)
        assertEquals(120, overHydration.percentComplete)

        val noGoalHydration = HydrationState(
            goalMl = 0,
            entries = listOf(WaterLogEntry(id = "w1", dateIso = today, amountMl = 500, timeLabel = "9:00 AM")),
            currentDateIso = today,
        )
        assertEquals(0f, noGoalHydration.rawProgressFraction, 0.0001f)
        assertEquals(0f, noGoalHydration.progressFraction, 0.0001f)
        assertEquals(0, noGoalHydration.percentComplete)

        val zeroSteps = StepsState(dailyGoal = 8000, entries = emptyList(), currentDateIso = today)
        assertEquals(0f, zeroSteps.rawProgressFraction, 0.0001f)
        assertEquals(0f, zeroSteps.progressFraction, 0.0001f)
        assertEquals(0, zeroSteps.percentComplete)

        val partialSteps = StepsState(
            dailyGoal = 8000,
            entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 4000)),
            currentDateIso = today,
        )
        assertEquals(0.5f, partialSteps.rawProgressFraction, 0.0001f)
        assertEquals(0.5f, partialSteps.progressFraction, 0.0001f)
        assertEquals(50, partialSteps.percentComplete)

        val exactSteps = StepsState(
            dailyGoal = 8000,
            entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 8000)),
            currentDateIso = today,
        )
        assertEquals(1f, exactSteps.rawProgressFraction, 0.0001f)
        assertEquals(1f, exactSteps.progressFraction, 0.0001f)
        assertEquals(100, exactSteps.percentComplete)

        val overSteps = StepsState(
            dailyGoal = 8000,
            entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 12000)),
            currentDateIso = today,
        )
        assertEquals(1.5f, overSteps.rawProgressFraction, 0.0001f)
        assertEquals(1f, overSteps.progressFraction, 0.0001f)
        assertEquals(150, overSteps.percentComplete)

        val noGoalSteps = StepsState(
            dailyGoal = 0,
            entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 5000)),
            currentDateIso = today,
        )
        assertEquals(0f, noGoalSteps.rawProgressFraction, 0.0001f)
        assertEquals(0f, noGoalSteps.progressFraction, 0.0001f)
        assertEquals(0, noGoalSteps.percentComplete)
    }

    @Test
    fun todayActiveMinutes_combinesTodayWorkoutsAndWalkingAboveThreshold() {
        val today = "2026-12-20"
        val yesterday = "2026-12-19"
        val base = ZyqonInitialData.createDefaultState(catalog = sampleExercises, foodCatalog = emptyList())

        // Casual steps below 2,500 contribute 0 walking active minutes; yesterday's workout is ignored.
        val casualState = base.copy(
            currentDateIso = today,
            steps = base.steps.copy(
                currentDateIso = today,
                entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 2000)),
            ),
            history = listOf(
                CompletedWorkoutLog(
                    id = "y1",
                    dateIso = yesterday,
                    dayBadge = "SAT",
                    title = "Yesterday Lift",
                    durationMinutes = 40,
                    setsCompleted = 12,
                    calories = 260,
                    muscles = listOf("Chest"),
                ),
            ),
        )
        assertEquals(0, casualState.todayWorkoutMinutes)
        assertEquals(0, casualState.todayWalkingActiveMinutes)
        assertEquals(0, casualState.todayActiveMinutes)
        assertEquals(0f, casualState.todayActiveMinutesProgress, 0.0001f)

        // Today: 20 min workout + 4,000 steps ((4000 - 2500) / 100 = 15 walking active min) = 35 / 30 min.
        val activeState = casualState.copy(
            steps = casualState.steps.copy(
                entries = listOf(DailyStepsEntry(dateIso = today, sensorSteps = 4000)),
            ),
            history = casualState.history + CompletedWorkoutLog(
                id = "t1",
                dateIso = today,
                dayBadge = "SUN",
                title = "Today Push",
                durationMinutes = 20,
                setsCompleted = 10,
                calories = 180,
                muscles = listOf("Chest"),
            ),
        )
        assertEquals(20, activeState.todayWorkoutMinutes)
        assertEquals(15, activeState.todayWalkingActiveMinutes)
        assertEquals(35, activeState.todayActiveMinutes)
        assertEquals(35f / 30f, activeState.todayActiveMinutesProgress, 0.0001f)
    }

    @Test
    fun foodSearch_deduplicatesServingSummaryAndRanksStaplesAboveAlcohol() {
        assertEquals("0.5 cup (114 g)", ZyqonFoodSearch.formatServingSummary("0.5 cup (114 g)", 114))
        assertEquals("1 cocktail · 60 g", ZyqonFoodSearch.formatServingSummary("1 cocktail (2 fl oz) (60 g)", 60))
        assertEquals("1 bowl · 180 g", ZyqonFoodSearch.formatServingSummary("1 bowl", 180))

        val catalog = listOf(
            FoodCatalogItem("usda_abiyuch", "Abiyuch (Raw)", "0.5 cup (114 g)", 114, 79, 2, 20, 0, listOf(MealType.Breakfast)),
            FoodCatalogItem("usda_beer", "Alcoholic Beverage Beer All", "1 fl oz (30 g)", 30, 13, 0, 1, 0, listOf(MealType.Breakfast)),
            FoodCatalogItem("eggs", "Whole Eggs", "2 large eggs", 100, 144, 13, 1, 10, listOf(MealType.Breakfast, MealType.Lunch)),
            FoodCatalogItem("idli", "Idli", "2 idlis", 120, 130, 4, 26, 1, listOf(MealType.Breakfast)),
        )
        val index = ZyqonFoodSearch.buildIndex(catalog)

        val defaultRanked = ZyqonFoodSearch.search(index, "", MealType.Breakfast).map { it.id }
        assertTrue(defaultRanked.indexOf("eggs") < defaultRanked.indexOf("usda_abiyuch"))
        assertTrue(defaultRanked.indexOf("idli") < defaultRanked.indexOf("usda_beer"))
        assertEquals("usda_beer", defaultRanked.last())

        val withFrequent = ZyqonFoodSearch.search(
            index = index,
            query = "",
            mealType = MealType.Breakfast,
            frequentMealFoodNames = listOf("Idli"),
        ).map { it.id }
        assertEquals("idli", withFrequent.first())
    }

    @Test
    fun onboardingEquipmentMatcherResolvesAliases() {
        assertTrue(OnboardingLogic.matchEquipmentQuery("db").contains("Dumbbells"))
        assertTrue(OnboardingLogic.matchEquipmentQuery("pullup bar").contains("Pull-up Bar"))
        assertTrue(OnboardingLogic.matchEquipmentQuery("resistance bands").contains("Bands"))
        assertTrue(OnboardingLogic.matchEquipmentQuery("kb").contains("Kettlebells"))
        assertTrue(OnboardingLogic.matchEquipmentQuery("boxing bag").contains("Heavy Bag"))
        assertTrue(OnboardingLogic.matchEquipmentQuery("").isEmpty())
    }

    @Test
    fun onboardingPresetRankingPrefersMatchingGearAndExperience() {
        fun preset(id: String, activeDays: Int): WeeklyPlanPreset = WeeklyPlanPreset(
            id = id,
            name = id,
            description = "",
            days = (1..7).map { idx ->
                WeeklySplitDay(
                    key = "d$idx",
                    shortLabel = "D$idx",
                    fullName = "Day $idx",
                    focusLabel = if (idx <= activeDays) "Full Body" else "Rest",
                    title = if (idx <= activeDays) "Train" else "Rest",
                    durationMinutes = 30,
                    ctaLabel = "Start",
                    isRecoveryOrRest = idx > activeDays,
                    exercises = emptyList(),
                )
            },
        )
        val presets = listOf(
            preset("preset_ppl_5d", 5),
            preset("preset_advanced_ppl_6d", 6),
            preset("preset_beginner_fb_3d", 3),
            preset("preset_home_db_4d", 4),
            preset("preset_home_bw_4d", 4),
            preset("preset_combat_5d", 5),
        )

        val beginnerBw = OnboardingLogic.rankWeeklyPresetsForOnboarding(
            presets = presets,
            experience = ExperienceLevel.Beginner,
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            weeklyDays = 3,
            goals = setOf(OnboardingGoal.GeneralFitness),
        )
        assertEquals("preset_home_bw_4d", beginnerBw.first().id)

        val homeDb = OnboardingLogic.rankWeeklyPresetsForOnboarding(
            presets = presets,
            experience = ExperienceLevel.Intermediate,
            gymAccess = GymAccessMode.HomeGear,
            ownedEquipment = setOf("Dumbbells"),
            weeklyDays = 4,
            goals = setOf(OnboardingGoal.BuildMuscle),
        )
        assertEquals("preset_home_db_4d", homeDb.first().id)

        val advGym = OnboardingLogic.rankWeeklyPresetsForOnboarding(
            presets = presets,
            experience = ExperienceLevel.Advanced,
            gymAccess = GymAccessMode.FullGym,
            ownedEquipment = emptySet(),
            weeklyDays = 6,
            goals = setOf(OnboardingGoal.BuildMuscle),
        )
        assertEquals("preset_advanced_ppl_6d", advGym.first().id)
    }

    @Test
    fun onboardingGoalWeeksAndCalorieFloorClampingWorkSafely() {
        assertNull(OnboardingLogic.estimateGoalWeeks(70.0, 70.5, GoalPace.Steady))
        // 75 -> 70 kg cut at Steady (0.75% BW/wk = 0.5625 kg/wk) => ceil(5 / 0.5625) = 9 wks
        assertEquals(9, OnboardingLogic.estimateGoalWeeks(75.0, 70.0, GoalPace.Steady))
        // 75 -> 70 kg cut at Gentle (0.50% BW/wk = 0.375 kg/wk) => ceil(5 / 0.375) = 14 wks
        assertEquals(14, OnboardingLogic.estimateGoalWeeks(75.0, 70.0, GoalPace.Gentle))
        // 70 -> 75 kg lean bulk at Focused (+350 kcal/day => ~0.318 kg/wk) => ceil(5 / 0.318) = 16 wks
        assertEquals(16, OnboardingLogic.estimateGoalWeeks(70.0, 75.0, GoalPace.Focused))

        val clampedFemale = estimateSmartNutritionGoals(
            gender = AthleteGender.Female,
            ageYears = 30,
            heightCm = 152,
            bodyWeightKg = 48.0,
            targetWeightKg = 44.0,
            weeklyWorkouts = 1,
            trainingFocus = TrainingFocus.ConditioningHiit,
            trainingPhase = TrainingPhase.Cut,
            overrideCalorieDelta = -900,
        )
        assertTrue(clampedFemale.calorieGoal >= 1200)
        assertTrue(clampedFemale.goalSummary.contains("Safe floor") || clampedFemale.goalSummary.contains("25% TDEE"))

        val clampedMale = estimateSmartNutritionGoals(
            gender = AthleteGender.Male,
            ageYears = 40,
            heightCm = 165,
            bodyWeightKg = 60.0,
            targetWeightKg = 55.0,
            weeklyWorkouts = 1,
            trainingFocus = TrainingFocus.ConditioningHiit,
            trainingPhase = TrainingPhase.Cut,
            overrideCalorieDelta = -1000,
        )
        assertTrue(clampedMale.calorieGoal >= 1500)
        assertTrue(clampedMale.goalSummary.contains("Safe floor") || clampedMale.goalSummary.contains("25% TDEE"))
    }

    @Test
    fun evidenceBasedNutritionRecompReferenceWeightMetAndPresetRankingWork() {
        // Asymmetric cut vs lean-bulk calorie deltas (Focused bulk = +350, not +550)
        assertEquals(
            350,
            OnboardingLogic.effectiveCalorieDelta(70.0, 76.0, TrainingPhase.Build, GoalPace.Focused),
        )
        val steadyCutDelta = OnboardingLogic.effectiveCalorieDelta(80.0, 72.0, TrainingPhase.Cut, GoalPace.Steady)
        assertTrue(steadyCutDelta in -700..-550)

        // Recomp: BuildMuscle + FatLoss at maintenance => slight -150 deficit + 2.2 g/kg protein
        val recompGoals = setOf(OnboardingGoal.BuildMuscle, OnboardingGoal.FatLoss)
        assertTrue(OnboardingLogic.isRecompSelection(70.0, 70.0, recompGoals))
        assertEquals(
            -150,
            OnboardingLogic.effectiveCalorieDelta(70.0, 70.0, TrainingPhase.Maintain, GoalPace.Steady, recompGoals),
        )
        val recompPlan = estimateSmartNutritionGoals(
            gender = AthleteGender.Male,
            ageYears = 25,
            heightCm = 175,
            bodyWeightKg = 70.0,
            targetWeightKg = 70.0,
            weeklyWorkouts = 4,
            trainingFocus = TrainingFocus.BuildStrength,
            trainingPhase = TrainingPhase.Maintain,
            overrideCalorieDelta = -150,
            isRecomp = true,
        )
        assertTrue(recompPlan.goalSummary.contains("Recomp"))
        assertEquals(154, recompPlan.proteinGoalG) // 70 * 2.2 = 154 g

        // High-BMI Adjusted Body Weight prevents over-prescribing protein on excess fat mass
        val refBw = referenceBodyWeightKg(bodyWeightKg = 120.0, heightCm = 170)
        assertTrue(refBw in 80.0..95.0)
        val highBmiCut = estimateSmartNutritionGoals(
            gender = AthleteGender.Male,
            ageYears = 30,
            heightCm = 170,
            bodyWeightKg = 120.0,
            targetWeightKg = 90.0,
            weeklyWorkouts = 3,
            trainingFocus = TrainingFocus.ConditioningHiit,
            trainingPhase = TrainingPhase.Cut,
        )
        assertTrue(highBmiCut.proteinGoalG <= 210)
        // Macro-to-calorie sum consistency (within rounding tolerance of ±50 kcal)
        val macroSum = highBmiCut.proteinGoalG * 4 + highBmiCut.fatGoalG * 9 + highBmiCut.carbsGoalG * 4
        assertTrue(kotlin.math.abs(highBmiCut.calorieGoal - macroSum) <= 50)
        // Hormone-safe dietary fat floor
        assertTrue(highBmiCut.fatGoalG >= 40)

        // Compendium MET workout calorie ordering (HIIT / Boxing > Strength > Core > Mobility)
        val hiitKcal = estimateWorkoutCalories(com.aeswox.zqon.ui.workouts.WorkoutCategory.HIIT, 70.0, 1800, 10)
        val boxingKcal = estimateWorkoutCalories(com.aeswox.zqon.ui.workouts.WorkoutCategory.HIIT, 70.0, 1800, 10, "Heavy Bag Boxing")
        val strengthKcal = estimateWorkoutCalories(com.aeswox.zqon.ui.workouts.WorkoutCategory.Strength, 70.0, 1800, 10)
        val coreKcal = estimateWorkoutCalories(com.aeswox.zqon.ui.workouts.WorkoutCategory.Core, 70.0, 1800, 10)
        val mobilityKcal = estimateWorkoutCalories(com.aeswox.zqon.ui.workouts.WorkoutCategory.Mobility, 70.0, 1800, 10)
        assertTrue(hiitKcal > strengthKcal && boxingKcal > strengthKcal)
        assertTrue(strengthKcal > coreKcal && coreKcal > mobilityKcal)

        // All-goals beginner at 3 days/wk should rank Full Body 3d #1, NOT Combat 5d
        fun makePreset(id: String, activeDays: Int) = WeeklyPlanPreset(
            id = id,
            name = id,
            description = id,
            days = (1..7).map { idx ->
                WeeklySplitDay(
                    key = "d$idx",
                    shortLabel = "D$idx",
                    fullName = "Day $idx",
                    focusLabel = if (idx <= activeDays) "Full Body" else "Rest",
                    title = if (idx <= activeDays) "Train" else "Rest",
                    durationMinutes = 30,
                    ctaLabel = "Start",
                    isRecoveryOrRest = idx > activeDays,
                    exercises = emptyList(),
                )
            },
        )
        val allGoalsRanked = OnboardingLogic.rankWeeklyPresetsForOnboarding(
            presets = listOf(makePreset("preset_combat_5d", 5), makePreset("preset_beginner_fb_3d", 3)),
            experience = ExperienceLevel.Beginner,
            gymAccess = GymAccessMode.FullGym,
            ownedEquipment = emptySet(),
            weeklyDays = 3,
            goals = OnboardingGoal.entries.toSet(),
        )
        assertEquals("preset_beginner_fb_3d", allGoalsRanked.first().id)
    }

    @Test
    fun birthdayAutoAgeComputationHandlesBoundariesAndFallback() {
        val today = java.time.LocalDate.of(2026, 12, 21)
        assertEquals(26, computeAgeFromBirthday("2000-06-15", 20, today))
        assertEquals(26, computeAgeFromBirthday("2000-12-21", 20, today))
        assertEquals(25, computeAgeFromBirthday("2000-12-22", 20, today))
        assertEquals(26, computeAgeFromBirthday("2000-02-29", 20, today))
        assertEquals(30, computeAgeFromBirthday(null, 30, today))
        assertEquals(30, computeAgeFromBirthday("not-a-date", 30, today))
        assertEquals("Jun 15, 2000", formatBirthdayDisplay("2000-06-15"))
        assertNull(formatBirthdayDisplay(null))
        assertNull(formatBirthdayDisplay("bad-date"))
    }

    @Test
    fun updateManagerVersionComparisonAbiSelectionAndChangelogWork() {
        assertTrue(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("1.1.0", "1.0.0"))
        assertTrue(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("v2.0.0", "1.9.9"))
        assertTrue(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("1.0.1", "1.0"))
        assertFalse(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("0.9.5", "1.0.0"))
        assertFalse(com.aeswox.zqon.updater.ZyqonUpdateManager.isNewerVersion("1.0.0-beta1", "1.0.0"))

        val assets = listOf(
            com.aeswox.zqon.updater.GitHubReleaseAsset("zqon-v1.1.0-armeabi-v7a.apk", "https://example.com/v7a"),
            com.aeswox.zqon.updater.GitHubReleaseAsset("zqon-v1.1.0-arm64-v8a.apk", "https://example.com/arm64"),
            com.aeswox.zqon.updater.GitHubReleaseAsset("zqon-v1.1.0-universal.apk", "https://example.com/univ"),
            com.aeswox.zqon.updater.GitHubReleaseAsset("checksums.txt", "https://example.com/txt"),
        )
        assertEquals(
            "https://example.com/arm64",
            com.aeswox.zqon.updater.ZyqonUpdateManager.selectBestApkAsset(assets, arrayOf("arm64-v8a", "armeabi-v7a"))?.downloadUrl,
        )
        assertEquals(
            "https://example.com/univ",
            com.aeswox.zqon.updater.ZyqonUpdateManager.selectBestApkAsset(assets, arrayOf("mips64"))?.downloadUrl,
        )
        assertNull(
            com.aeswox.zqon.updater.ZyqonUpdateManager.selectBestApkAsset(
                listOf(com.aeswox.zqon.updater.GitHubReleaseAsset("notes.txt", "https://example.com/n")),
                arrayOf("arm64-v8a"),
            ),
        )

        val raw = """
            ### What's New in v1.1.0
            * Added feature

            ### Which APK should I download?
            * arm64-v8a
        """.trimIndent()
        val cleaned = com.aeswox.zqon.updater.ZyqonUpdateManager.cleanReleaseChangelog(raw)
        assertTrue(cleaned.contains("Added feature"))
        assertFalse(cleaned.contains("Which APK should I download"))
    }

    @Test
    fun martialArtsIntegrationBundlesByMuscleGroupAndReplacesCombatPresetDefaults() {
        fun stubEx(id: String, name: String, primary: List<String>) = ExerciseDefinition(
            id = id,
            name = name,
            category = "Martial Arts",
            muscles = primary,
            equipment = "Bodyweight",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "",
            formCues = emptyList(),
            primaryMuscles = primary,
            secondaryMuscles = emptyList(),
        )
        val lib = listOf(
            stubEx("shadow_boxing", "Shadow Boxing", listOf("Shoulders")),
            stubEx("heavy_bag_boxing_rounds", "Heavy Bag Boxing Rounds", listOf("Shoulders")),
            stubEx("brazilian_jiu_jitsu", "Brazilian Jiu-Jitsu (BJJ)", listOf("Lats", "Forearms")),
            stubEx("kalaripayattu", "Kalaripayattu", listOf("Quadriceps", "Glutes")),
            stubEx("tai_chi", "Tai Chi", listOf("Quadriceps")),
            stubEx("muay_thai_knees_elbows", "Muay Thai Knees & Elbows", listOf("Abdominals")),
            stubEx("muay_thai_pads_clinch", "Muay Thai Pad Work & Clinch", listOf("Abdominals", "Quadriceps")),
            stubEx("wrestling_freestyle_greco", "Wrestling", listOf("Glutes", "Traps")),
            stubEx("bench", "Bench Press", listOf("Chest")),
            stubEx("row", "Barbell Row", listOf("Lats")),
            stubEx("squat", "Barbell Squat", listOf("Quadriceps")),
            stubEx("stretch", "Worlds Greatest Stretch", listOf("Quadriceps")),
        )
        val plannedBench = com.aeswox.zqon.data.PlannedExercise("p1", "bench", "Bench Press", com.aeswox.zqon.data.ExerciseTrackingMode.SetsReps, 3, 10, restSeconds = 60)
        val plannedRow = com.aeswox.zqon.data.PlannedExercise("p2", "row", "Barbell Row", com.aeswox.zqon.data.ExerciseTrackingMode.SetsReps, 3, 10, restSeconds = 60)
        val plannedSquat = com.aeswox.zqon.data.PlannedExercise("p3", "squat", "Barbell Squat", com.aeswox.zqon.data.ExerciseTrackingMode.SetsReps, 3, 10, restSeconds = 60)
        val plannedStretch = com.aeswox.zqon.data.PlannedExercise("p4", "stretch", "Worlds Greatest Stretch", com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased, 2, 10, rounds = 2, workSeconds = 45, restSeconds = 15)
        fun mkDay(key: String, title: String, isRec: Boolean, ex: List<com.aeswox.zqon.data.PlannedExercise>) =
            WeeklySplitDay(key, key, key, "Focus", title, 30, "Start", isRec, ex)

        val ppl = WeeklyPlanPreset(
            id = "preset_ppl_5d",
            name = "PPL",
            description = "PPL",
            days = listOf(
                mkDay("mon", "Push Day", false, listOf(plannedBench)),
                mkDay("tue", "Pull Day", false, listOf(plannedRow)),
                mkDay("wed", "Legs Day", false, listOf(plannedSquat)),
                mkDay("thu", "Active Recovery", true, listOf(plannedStretch)),
            ),
        )
        val arts = setOf(MartialArtStyle.Boxing, MartialArtStyle.BJJ, MartialArtStyle.Kalaripayattu, MartialArtStyle.TaiChi)
        val integratedGym = OnboardingLogic.integrateMartialArtsIntoPreset(
            preset = ppl,
            selectedArts = arts,
            gymAccess = GymAccessMode.FullGym,
            ownedEquipment = emptySet(),
            goals = setOf(OnboardingGoal.MartialArts, OnboardingGoal.FatLoss),
            exerciseLibrary = lib,
        )
        assertTrue(integratedGym.days.first { it.key == "mon" }.exercises.any { it.exerciseId == "heavy_bag_boxing_rounds" })
        assertTrue(integratedGym.days.first { it.key == "tue" }.exercises.any { it.exerciseId == "brazilian_jiu_jitsu" })
        assertTrue(integratedGym.days.first { it.key == "wed" }.exercises.any { it.exerciseId == "kalaripayattu" })
        assertTrue(integratedGym.days.first { it.key == "thu" }.exercises.any { it.exerciseId == "tai_chi" })

        val integratedBw = OnboardingLogic.integrateMartialArtsIntoPreset(
            preset = ppl,
            selectedArts = setOf(MartialArtStyle.Boxing),
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            goals = setOf(OnboardingGoal.MartialArts),
            exerciseLibrary = lib,
        )
        assertTrue(integratedBw.days.first { it.key == "mon" }.exercises.any { it.exerciseId == "shadow_boxing" })

        val combat = WeeklyPlanPreset(
            id = "preset_combat_5d",
            name = "Combat & Conditioning",
            description = "Boxing, martial arts & strength",
            days = listOf(
                mkDay("mon", "Boxing Rounds", false, listOf(com.aeswox.zqon.data.PlannedExercise("old1", "shadow_boxing", "Shadow Boxing", com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased, 3, 10, rounds = 3, workSeconds = 180, restSeconds = 60))),
                mkDay("tue", "Full-Body Strength", false, listOf(plannedSquat)),
                mkDay("wed", "Active Recovery", true, listOf(com.aeswox.zqon.data.PlannedExercise("old2", "tai_chi", "Tai Chi", com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased, 1, 1, rounds = 1, workSeconds = 900, restSeconds = 0), plannedStretch)),
                mkDay("thu", "Kalaripayattu & Core", false, listOf(com.aeswox.zqon.data.PlannedExercise("old3", "kalaripayattu", "Kalaripayattu", com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased, 3, 10, rounds = 3, workSeconds = 300, restSeconds = 60))),
                mkDay("fri", "Martial Arts & HIIT", false, listOf(com.aeswox.zqon.data.PlannedExercise("old4", "kalaripayattu", "Kalaripayattu", com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased, 3, 10, rounds = 3, workSeconds = 300, restSeconds = 60))),
            ),
        )
        val rebuiltCombat = OnboardingLogic.integrateMartialArtsIntoPreset(
            preset = combat,
            selectedArts = setOf(MartialArtStyle.MuayThai, MartialArtStyle.Wrestling),
            gymAccess = GymAccessMode.HomeGear,
            ownedEquipment = emptySet(),
            goals = setOf(OnboardingGoal.MartialArts),
            exerciseLibrary = lib,
        )
        val allCombatIds = rebuiltCombat.days.flatMap { d -> d.exercises.map { it.exerciseId } }.toSet()
        assertTrue("muay_thai_knees_elbows" in allCombatIds)
        assertTrue("wrestling_freestyle_greco" in allCombatIds)
        assertFalse("kalaripayattu" in allCombatIds)
        assertFalse("shadow_boxing" in allCombatIds)
        assertFalse("tai_chi" in allCombatIds)
        assertTrue(rebuiltCombat.description.contains("Muay Thai"))
        assertTrue(rebuiltCombat.description.contains("Wrestling"))
    }

    @Test
    fun timedPrescriptions_allMartialArtsMeetMinimumAndScaleWithExperience() {
        for (style in MartialArtStyle.entries) {
            for (isShared in listOf(false, true)) {
                val beg = TimedWorkoutPrescriptions.martialArtPrescriptionFor(style, ExperienceLevel.Beginner, isShared)
                val inter = TimedWorkoutPrescriptions.martialArtPrescriptionFor(style, ExperienceLevel.Intermediate, isShared)
                val adv = TimedWorkoutPrescriptions.martialArtPrescriptionFor(style, ExperienceLevel.Advanced, isShared)

                assertTrue("$style beg shared=$isShared work=${beg.totalWorkSeconds}s", beg.totalWorkSeconds >= 720)
                assertTrue("$style int shared=$isShared work=${inter.totalWorkSeconds}s", inter.totalWorkSeconds >= 720)
                assertTrue("$style adv shared=$isShared work=${adv.totalWorkSeconds}s", adv.totalWorkSeconds >= 720)

                assertTrue(
                    "$style shared=$isShared should scale Beg <= Int <= Adv (${beg.totalWorkSeconds}, ${inter.totalWorkSeconds}, ${adv.totalWorkSeconds})",
                    beg.totalWorkSeconds <= inter.totalWorkSeconds && inter.totalWorkSeconds <= adv.totalWorkSeconds,
                )
            }
        }
    }

    @Test
    fun timedPrescriptions_catalogDefaultsMatchResearchStandards() {
        assertEquals(
            TimedPrescription(rounds = 1, workSeconds = 1500, restSeconds = 0),
            TimedWorkoutPrescriptions.catalogDefaultFor("running_treadmill", "Cardio · Quadriceps", "Running, Treadmill"),
        )
        assertEquals(
            TimedPrescription(rounds = 1, workSeconds = 1500, restSeconds = 0),
            TimedWorkoutPrescriptions.catalogDefaultFor("swimming_freestyle", "Cardio · Lats", "Swimming, Freestyle"),
        )
        assertEquals(
            TimedPrescription(rounds = 1, workSeconds = 1200, restSeconds = 0),
            TimedWorkoutPrescriptions.catalogDefaultFor("tai_chi", "Stretching · Martial Arts", "Tai Chi"),
        )
        assertEquals(
            TimedPrescription(rounds = 6, workSeconds = 180, restSeconds = 60),
            TimedWorkoutPrescriptions.catalogDefaultFor("heavy_bag_boxing_rounds", "Boxing · Cardio", "Heavy Bag Boxing Rounds"),
        )
        assertEquals(
            TimedPrescription(rounds = 5, workSeconds = 300, restSeconds = 60),
            TimedWorkoutPrescriptions.catalogDefaultFor("brazilian_jiu_jitsu", "Combat · Grappling", "Brazilian Jiu-Jitsu (BJJ)"),
        )
        assertEquals(
            TimedPrescription(rounds = 3, workSeconds = 600, restSeconds = 60),
            TimedWorkoutPrescriptions.catalogDefaultFor("kalaripayattu", "Combat · Martial Arts", "Kalaripayattu"),
        )
        assertEquals(
            TimedPrescription(rounds = 5, workSeconds = 40, restSeconds = 20),
            TimedWorkoutPrescriptions.catalogDefaultFor("burpees", "Cardio · Quadriceps", "Burpees"),
        )
        assertEquals(
            TimedPrescription(rounds = 3, workSeconds = 45, restSeconds = 30),
            TimedWorkoutPrescriptions.catalogDefaultFor("plank", "Strength · Abdominals", "Plank"),
        )
        assertEquals(
            TimedPrescription(rounds = 3, workSeconds = 45, restSeconds = 15),
            TimedWorkoutPrescriptions.catalogDefaultFor("cat_stretch", "Stretching · Lower Back", "Cat Stretch"),
        )
        assertEquals(
            TimedPrescription(rounds = 2, workSeconds = 60, restSeconds = 15),
            TimedWorkoutPrescriptions.catalogDefaultFor("piriformis_smr", "Stretching · Glutes", "Piriformis-SMR"),
        )
        assertEquals(
            TimedPrescription(rounds = 3, workSeconds = 20, restSeconds = 20),
            TimedWorkoutPrescriptions.catalogDefaultFor("isometric_neck_exercise_sides", "Strength · Neck", "Isometric Neck Exercise - Sides"),
        )
    }

    @Test
    fun integrateMartialArts_boxingAndKalaripayattuSharedDayAndSolo() {
        fun stubEx(id: String, name: String, primary: List<String>, category: String) = ExerciseDefinition(
            id = id,
            name = name,
            category = category,
            muscles = primary,
            equipment = "Bodyweight",
            pbWeightKg = 0.0,
            pbReps = 0,
            pbDate = "—",
            formCues = emptyList(),
            primaryMuscles = primary,
        )
        val lib = listOf(
            stubEx("heavy_bag_boxing_rounds", "Heavy Bag Boxing Rounds", listOf("Shoulders"), "Boxing · Cardio"),
            stubEx("shadow_boxing", "Shadow Boxing", listOf("Shoulders"), "Cardio · Shoulders"),
            stubEx("kalaripayattu", "Kalaripayattu", listOf("Quadriceps"), "Combat · Martial Arts"),
            stubEx("brazilian_jiu_jitsu", "Brazilian Jiu-Jitsu (BJJ)", listOf("Lats"), "Combat · Grappling"),
            stubEx("muay_thai_pads_clinch", "Muay Thai Pad Work & Clinch", listOf("Quadriceps"), "Combat · Conditioning"),
            stubEx("muay_thai_knees_elbows", "Muay Thai Knees & Elbows", listOf("Abdominals"), "Combat · Conditioning"),
        )
        fun mkDay(key: String, title: String) = WeeklySplitDay(key, key, key, "Focus", title, 30, "Start", false, emptyList())
        val combat = WeeklyPlanPreset(
            id = "preset_combat_5d",
            name = "Combat & Conditioning",
            description = "Boxing, martial arts & strength",
            days = listOf(
                mkDay("mon", "Boxing Rounds"),
                mkDay("tue", "Full-Body Strength"),
                mkDay("wed", "Active Recovery"),
                mkDay("thu", "Kalaripayattu & Core"),
                mkDay("fri", "Martial Arts & HIIT"),
            ),
        )

        // 4 arts -> slot 0 gets 2 arts (shared day: Boxing + Kalaripayattu in mon/thu/fri distribution)
        val shared = OnboardingLogic.integrateMartialArtsIntoPreset(
            preset = combat,
            selectedArts = setOf(MartialArtStyle.Boxing, MartialArtStyle.Kalaripayattu, MartialArtStyle.BJJ, MartialArtStyle.MuayThai),
            gymAccess = GymAccessMode.FullGym,
            ownedEquipment = emptySet(),
            goals = setOf(OnboardingGoal.MartialArts),
            exerciseLibrary = lib,
            experience = ExperienceLevel.Intermediate,
        )
        val boxingEx = shared.days.flatMap { it.exercises }.first { it.exerciseId == "heavy_bag_boxing_rounds" }
        val kalariEx = shared.days.flatMap { it.exercises }.first { it.exerciseId == "kalaripayattu" }
        // Boxing shares a slot with another art -> 5 x 3m (15m work)
        assertEquals(5, boxingEx.rounds)
        assertEquals(180, boxingEx.workSeconds)
        assertTrue(kalariEx.rounds * kalariEx.workSeconds >= 900)

        // Solo Kalaripayattu -> 3 x 10m (30m work)
        val solo = OnboardingLogic.integrateMartialArtsIntoPreset(
            preset = combat,
            selectedArts = setOf(MartialArtStyle.Kalaripayattu),
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            goals = setOf(OnboardingGoal.MartialArts),
            exerciseLibrary = lib,
            experience = ExperienceLevel.Intermediate,
        )
        val soloKalari = solo.days.first { it.key == "mon" }.exercises.first { it.exerciseId == "kalaripayattu" }
        assertEquals(3, soloKalari.rounds)
        assertEquals(600, soloKalari.workSeconds)
    }

    @Test
    fun estimateRoutineDurationMinutes_omitsRestAfterFinalRound() {
        val boxing = com.aeswox.zqon.data.PlannedExercise(
            id = "b1",
            exerciseId = "heavy_bag_boxing_rounds",
            name = "Heavy Bag Boxing Rounds",
            trackingMode = com.aeswox.zqon.data.ExerciseTrackingMode.TimeBased,
            sets = 6,
            reps = 10,
            rounds = 6,
            workSeconds = 180,
            restSeconds = 60,
        )
        // 6 * 180s work (1080s) + 5 * 60s rest (300s) = 1380s = 23 min (NOT 24 min)
        assertEquals(23, estimateRoutineDurationMinutes(listOf(boxing)))
    }
}
