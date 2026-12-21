package com.aeswox.zqon.data

import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.LocalDate

object ZyqonInitialData {
    val initialFoodCatalog: List<FoodCatalogItem> = listOf(
        FoodCatalogItem("oatmeal", "Steel-Cut Oatmeal", "1 cup cooked", 240, 160, 6, 28, 3, listOf(MealType.Breakfast, MealType.Snack)),
        FoodCatalogItem("eggs", "Whole Eggs", "2 large eggs", 100, 144, 13, 1, 10, listOf(MealType.Breakfast, MealType.Lunch)),
        FoodCatalogItem("greek_yogurt", "Plain Greek Yogurt", "170 g cup", 170, 100, 17, 6, 1, listOf(MealType.Breakfast, MealType.Snack)),
        FoodCatalogItem("banana", "Fresh Banana", "1 medium", 118, 105, 1, 27, 0, listOf(MealType.Breakfast, MealType.Snack)),
        FoodCatalogItem("chicken_rice", "Grilled Chicken & Rice", "1 bowl", 350, 500, 46, 52, 12, listOf(MealType.Lunch, MealType.Dinner)),
        FoodCatalogItem("salmon_quinoa", "Roasted Salmon & Quinoa", "1 plate", 360, 544, 42, 40, 24, listOf(MealType.Lunch, MealType.Dinner)),
        FoodCatalogItem("whey_protein", "Whey Protein Shake", "1 scoop", 32, 126, 25, 3, 2, listOf(MealType.Snack, MealType.Breakfast)),
        FoodCatalogItem("avocado_toast", "Sourdough Avocado Toast", "2 slices", 150, 310, 9, 34, 16, listOf(MealType.Breakfast, MealType.Lunch)),
    )

    val initialMuscleTargets: List<MuscleTargetProgress> = listOf(
        MuscleTargetProgress(id = "chest", muscle = "Chest", completedSets = 0, targetSets = 10),
        MuscleTargetProgress(id = "back", muscle = "Back", completedSets = 0, targetSets = 10),
        MuscleTargetProgress(id = "shoulders", muscle = "Shoulders", completedSets = 0, targetSets = 8),
        MuscleTargetProgress(id = "arms", muscle = "Arms", completedSets = 0, targetSets = 8),
        MuscleTargetProgress(id = "core", muscle = "Core", completedSets = 0, targetSets = 6),
        MuscleTargetProgress(id = "legs_glutes", muscle = "Legs & Glutes", completedSets = 0, targetSets = 12),
    )

    private data class PlannedSpec(
        val exerciseId: String,
        val sets: Int = 3,
        val reps: Int = 12,
        val weightKg: Double = 0.0,
        val rounds: Int = 3,
        val workSeconds: Int = 45,
        val restSeconds: Int = 60,
        val forceTimeBased: Boolean = false,
    )

    private fun resolvePlanned(
        byId: Map<String, ExerciseDefinition>,
        prefix: String,
        specs: List<PlannedSpec>,
    ): Pair<List<PlannedExercise>, List<ExerciseDefinition>> {
        val defs = mutableListOf<ExerciseDefinition>()
        val planned = specs.mapIndexedNotNull { idx, spec ->
            val def = byId[spec.exerciseId] ?: return@mapIndexedNotNull null
            defs += def
            val mode = if (spec.forceTimeBased) ExerciseTrackingMode.TimeBased else def.defaultTrackingMode
            PlannedExercise(
                id = "${prefix}_${idx + 1}",
                exerciseId = def.id,
                name = def.name,
                trackingMode = mode,
                sets = spec.sets,
                reps = spec.reps,
                weightKg = spec.weightKg,
                rounds = spec.rounds,
                workSeconds = spec.workSeconds,
                restSeconds = spec.restSeconds,
                iconKey = def.iconKey,
            )
        }
        return planned to defs
    }

    private fun buildRoutine(
        byId: Map<String, ExerciseDefinition>,
        id: String,
        title: String,
        category: WorkoutCategory,
        iconKey: String,
        specs: List<PlannedSpec>,
    ): WorkoutRoutine {
        val (planned, defs) = resolvePlanned(byId, id, specs)
        val primaryMuscles = defs.flatMap { it.primaryMuscles.ifEmpty { it.muscles.take(1) } }.distinct()
        val gearSet = defs.map { it.equipment }.distinct()
        val gear = when {
            gearSet.isEmpty() -> "Bodyweight"
            gearSet.size == 1 -> gearSet.first()
            else -> gearSet.filterNot { it == "Bodyweight" }.firstOrNull() ?: gearSet.first()
        }
        val level = defs.map { it.difficulty }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
            ?: "Intermediate"
        val focusSummary = primaryMuscles.take(2).joinToString(" & ").ifEmpty { "Full Body" }

        return WorkoutRoutine(
            id = id,
            title = title,
            level = "$level · $focusSummary",
            category = category,
            durationMinutes = estimateRoutineDurationMinutes(planned),
            gear = gear,
            muscles = primaryMuscles.ifEmpty { listOf("Full Body") },
            exercises = planned,
            restedLabel = null,
            iconKey = iconKey,
        )
    }

    fun buildStarterRoutines(catalog: List<ExerciseDefinition>): List<WorkoutRoutine> {
        val byId = catalog.associateBy { it.id }
        return listOf(
            buildRoutine(
                byId = byId,
                id = "leg_day_power",
                title = "Leg Day Power",
                category = WorkoutCategory.Strength,
                iconKey = "directions_run",
                specs = listOf(
                    PlannedSpec("goblet_squat", sets = 4, reps = 12, weightKg = 20.0, restSeconds = 60),
                    PlannedSpec("romanian_deadlift", sets = 4, reps = 10, weightKg = 30.0, restSeconds = 90),
                    PlannedSpec("split_squat_with_dumbbells", sets = 3, reps = 10, weightKg = 14.0, restSeconds = 60),
                    PlannedSpec("single_leg_glute_bridge", sets = 3, reps = 12, restSeconds = 45),
                    PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "hiit_burn",
                title = "HIIT Burn",
                category = WorkoutCategory.HIIT,
                iconKey = "flame",
                specs = listOf(
                    PlannedSpec("burpees", rounds = 5, workSeconds = 40, restSeconds = 20, forceTimeBased = true),
                    PlannedSpec("mountain_climbers", rounds = 5, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("jumping_jacks", rounds = 5, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 30, forceTimeBased = true),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "core_sculpt",
                title = "Core Sculpt",
                category = WorkoutCategory.Core,
                iconKey = "self_improvement",
                specs = listOf(
                    PlannedSpec("plank", rounds = 4, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
                    PlannedSpec("dead_bug", sets = 3, reps = 12, restSeconds = 45),
                    PlannedSpec("russian_twist", sets = 3, reps = 20, restSeconds = 45),
                    PlannedSpec("hanging_leg_raise", sets = 3, reps = 12, restSeconds = 60),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "upper_push",
                title = "Upper Push",
                category = WorkoutCategory.Strength,
                iconKey = "fitness_center",
                specs = listOf(
                    PlannedSpec("dumbbell_bench_press", sets = 4, reps = 10, weightKg = 20.0, restSeconds = 90),
                    PlannedSpec("incline_push_up", sets = 3, reps = 15, restSeconds = 60),
                    PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 12, weightKg = 12.0, restSeconds = 60),
                    PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 8.0, restSeconds = 45),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "pull_back",
                title = "Pull & Back",
                category = WorkoutCategory.Strength,
                iconKey = "fitness_center",
                specs = listOf(
                    PlannedSpec("pullups", sets = 4, reps = 8, restSeconds = 90),
                    PlannedSpec("bent_over_two_dumbbell_row", sets = 4, reps = 12, weightKg = 18.0, restSeconds = 60),
                    PlannedSpec("dumbbell_bicep_curl", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
                    PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 8.0, restSeconds = 45),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "mobility_flow",
                title = "Mobility Flow",
                category = WorkoutCategory.Mobility,
                iconKey = "accessibility_new",
                specs = listOf(
                    PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("round_the_world_shoulder_stretch", rounds = 2, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                ),
            ),
            buildRoutine(
                byId = byId,
                id = "cardio_burst",
                title = "Cardio Burst",
                category = WorkoutCategory.HIIT,
                iconKey = "sprint",
                specs = listOf(
                    PlannedSpec("burpees", rounds = 5, workSeconds = 40, restSeconds = 20, forceTimeBased = true),
                    PlannedSpec("jumping_jacks", rounds = 5, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("mountain_climbers", rounds = 5, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                ),
            ),
        )
    }

    private fun buildSplitDay(
        byId: Map<String, ExerciseDefinition>,
        key: String,
        shortLabel: String,
        fullName: String,
        title: String,
        ctaLabel: String,
        isRecoveryOrRest: Boolean,
        specs: List<PlannedSpec>,
        idPrefix: String = key,
    ): WeeklySplitDay {
        val (planned, defs) = resolvePlanned(byId, idPrefix, specs)
        val focusSummary = defs
            .flatMap { it.primaryMuscles.ifEmpty { it.muscles.take(1) } }
            .distinct()
            .take(2)
            .joinToString(" & ")
            .ifEmpty { if (isRecoveryOrRest) "Recovery" else "Full Body" }

        return WeeklySplitDay(
            key = key,
            shortLabel = shortLabel,
            fullName = fullName,
            focusLabel = "$fullName · $focusSummary",
            title = title,
            durationMinutes = estimateRoutineDurationMinutes(planned),
            ctaLabel = ctaLabel,
            isRecoveryOrRest = isRecoveryOrRest,
            exercises = planned,
        )
    }

    fun buildInitialWeeklySplit(catalog: List<ExerciseDefinition>): List<WeeklySplitDay> {
        val byId = catalog.associateBy { it.id }

        fun splitDay(
            key: String,
            shortLabel: String,
            fullName: String,
            title: String,
            ctaLabel: String,
            isRecoveryOrRest: Boolean,
            specs: List<PlannedSpec>,
        ): WeeklySplitDay = buildSplitDay(byId, key, shortLabel, fullName, title, ctaLabel, isRecoveryOrRest, specs, key)

        return listOf(
            splitDay(
                key = "mon",
                shortLabel = "Mon",
                fullName = "Monday",
                title = "Push Day",
                ctaLabel = "Start Push Day",
                isRecoveryOrRest = false,
                specs = listOf(
                    PlannedSpec("dumbbell_bench_press", sets = 4, reps = 10, weightKg = 20.0, restSeconds = 90),
                    PlannedSpec("incline_push_up", sets = 3, reps = 15, restSeconds = 60),
                    PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 12, weightKg = 12.0, restSeconds = 60),
                    PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 8.0, restSeconds = 45),
                ),
            ),
            splitDay(
                key = "tue",
                shortLabel = "Tue",
                fullName = "Tuesday",
                title = "Pull Day",
                ctaLabel = "Start Pull Day",
                isRecoveryOrRest = false,
                specs = listOf(
                    PlannedSpec("pullups", sets = 4, reps = 8, restSeconds = 90),
                    PlannedSpec("bent_over_two_dumbbell_row", sets = 4, reps = 12, weightKg = 18.0, restSeconds = 60),
                    PlannedSpec("dumbbell_bicep_curl", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
                    PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 8.0, restSeconds = 45),
                ),
            ),
            splitDay(
                key = "wed",
                shortLabel = "Wed",
                fullName = "Wednesday",
                title = "Active Recovery",
                ctaLabel = "Start Recovery",
                isRecoveryOrRest = true,
                specs = listOf(
                    PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
                    PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                ),
            ),
            splitDay(
                key = "thu",
                shortLabel = "Thu",
                fullName = "Thursday",
                title = "Lower Body Power",
                ctaLabel = "Start Lower Body",
                isRecoveryOrRest = false,
                specs = listOf(
                    PlannedSpec("goblet_squat", sets = 4, reps = 12, weightKg = 20.0, restSeconds = 60),
                    PlannedSpec("romanian_deadlift", sets = 4, reps = 10, weightKg = 30.0, restSeconds = 90),
                    PlannedSpec("split_squat_with_dumbbells", sets = 3, reps = 10, weightKg = 14.0, restSeconds = 60),
                ),
            ),
            splitDay(
                key = "fri",
                shortLabel = "Fri",
                fullName = "Friday",
                title = "Upper Hypertrophy",
                ctaLabel = "Start Upper Body",
                isRecoveryOrRest = false,
                specs = listOf(
                    PlannedSpec("incline_push_up", sets = 3, reps = 15, restSeconds = 60),
                    PlannedSpec("bent_over_two_dumbbell_row", sets = 3, reps = 12, weightKg = 18.0, restSeconds = 60),
                    PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 14, weightKg = 12.0, restSeconds = 60),
                ),
            ),
            splitDay(
                key = "sat",
                shortLabel = "Sat",
                fullName = "Saturday",
                title = "HIIT & Core",
                ctaLabel = "Start HIIT & Core",
                isRecoveryOrRest = false,
                specs = listOf(
                    PlannedSpec("burpees", rounds = 4, workSeconds = 40, restSeconds = 20, forceTimeBased = true),
                    PlannedSpec("mountain_climbers", rounds = 4, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                    PlannedSpec("plank", rounds = 3, workSeconds = 60, restSeconds = 15, forceTimeBased = true),
                ),
            ),
            splitDay(
                key = "sun",
                shortLabel = "Sun",
                fullName = "Sunday",
                title = "Rest Day",
                ctaLabel = "Start Light Mobility",
                isRecoveryOrRest = true,
                specs = listOf(
                    PlannedSpec("worlds_greatest_stretch", rounds = 2, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                ),
            ),
        )
    }

    fun buildStarterWeeklyPresets(catalog: List<ExerciseDefinition>): List<WeeklyPlanPreset> {
        val byId = catalog.associateBy { it.id }
        fun day(
            prefix: String,
            key: String,
            shortLabel: String,
            fullName: String,
            title: String,
            ctaLabel: String,
            isRecoveryOrRest: Boolean,
            specs: List<PlannedSpec>,
        ) = buildSplitDay(
            byId = byId,
            key = key,
            shortLabel = shortLabel,
            fullName = fullName,
            title = title,
            ctaLabel = ctaLabel,
            isRecoveryOrRest = isRecoveryOrRest,
            specs = specs,
            idPrefix = "${prefix}_$key",
        )

        val pplDays = buildInitialWeeklySplit(catalog)
        val upperLowerDays = listOf(
            day("ul", "mon", "Mon", "Monday", "Upper Strength", "Start Upper Strength", false, listOf(
                PlannedSpec("barbell_bench_press_medium_grip", sets = 4, reps = 6, weightKg = 40.0, restSeconds = 120),
                PlannedSpec("bent_over_barbell_row", sets = 4, reps = 8, weightKg = 40.0, restSeconds = 90),
                PlannedSpec("dumbbell_shoulder_press", sets = 3, reps = 10, weightKg = 14.0, restSeconds = 90),
                PlannedSpec("pullups", sets = 3, reps = 8, restSeconds = 90),
            )),
            day("ul", "tue", "Tue", "Tuesday", "Lower Strength", "Start Lower Strength", false, listOf(
                PlannedSpec("barbell_squat", sets = 4, reps = 6, weightKg = 50.0, restSeconds = 120),
                PlannedSpec("romanian_deadlift", sets = 4, reps = 8, weightKg = 40.0, restSeconds = 90),
                PlannedSpec("barbell_glute_bridge", sets = 3, reps = 10, weightKg = 40.0, restSeconds = 90),
                PlannedSpec("standing_calf_raises", sets = 3, reps = 15, restSeconds = 45),
            )),
            day("ul", "wed", "Wed", "Wednesday", "Active Recovery", "Start Recovery", true, listOf(
                PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("ul", "thu", "Thu", "Thursday", "Upper Hypertrophy", "Start Upper Hypertrophy", false, listOf(
                PlannedSpec("incline_dumbbell_press", sets = 3, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("bent_over_two_dumbbell_row", sets = 3, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 8.0, restSeconds = 45),
                PlannedSpec("dumbbell_bicep_curl", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
                PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 12, weightKg = 12.0, restSeconds = 60),
            )),
            day("ul", "fri", "Fri", "Friday", "Lower Hypertrophy", "Start Lower Hypertrophy", false, listOf(
                PlannedSpec("goblet_squat", sets = 3, reps = 12, weightKg = 20.0, restSeconds = 60),
                PlannedSpec("dumbbell_lunges", sets = 3, reps = 12, weightKg = 12.0, restSeconds = 60),
                PlannedSpec("split_squat_with_dumbbells", sets = 3, reps = 10, weightKg = 12.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
            )),
            day("ul", "sat", "Sat", "Saturday", "Light Mobility", "Start Mobility", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("ul", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val fullBodyDays = listOf(
            day("fb", "mon", "Mon", "Monday", "Full Body A", "Start Full Body A", false, listOf(
                PlannedSpec("barbell_squat", sets = 4, reps = 8, weightKg = 45.0, restSeconds = 120),
                PlannedSpec("dumbbell_bench_press", sets = 4, reps = 10, weightKg = 18.0, restSeconds = 90),
                PlannedSpec("bent_over_two_dumbbell_row", sets = 3, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
            )),
            day("fb", "tue", "Tue", "Tuesday", "Rest Day", "Rest Day", true, emptyList()),
            day("fb", "wed", "Wed", "Wednesday", "Full Body B", "Start Full Body B", false, listOf(
                PlannedSpec("romanian_deadlift", sets = 4, reps = 10, weightKg = 35.0, restSeconds = 90),
                PlannedSpec("dumbbell_shoulder_press", sets = 3, reps = 10, weightKg = 14.0, restSeconds = 90),
                PlannedSpec("pullups", sets = 3, reps = 8, restSeconds = 90),
                PlannedSpec("dumbbell_bicep_curl", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
            )),
            day("fb", "thu", "Thu", "Thursday", "Rest Day", "Rest Day", true, emptyList()),
            day("fb", "fri", "Fri", "Friday", "Full Body C", "Start Full Body C", false, listOf(
                PlannedSpec("goblet_squat", sets = 3, reps = 12, weightKg = 20.0, restSeconds = 60),
                PlannedSpec("incline_push_up", sets = 3, reps = 15, restSeconds = 60),
                PlannedSpec("face_pull", sets = 3, reps = 15, restSeconds = 45),
                PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 12, weightKg = 12.0, restSeconds = 60),
            )),
            day("fb", "sat", "Sat", "Saturday", "Active Recovery", "Start Recovery", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 2, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("cat_stretch", rounds = 2, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("fb", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val homeBwDays = listOf(
            day("bw", "mon", "Mon", "Monday", "Push & Core", "Start Push & Core", false, listOf(
                PlannedSpec("pushups", sets = 4, reps = 15, restSeconds = 60),
                PlannedSpec("incline_push_up", sets = 3, reps = 15, restSeconds = 60),
                PlannedSpec("dips_chest_version", sets = 3, reps = 10, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 60, restSeconds = 20, forceTimeBased = true),
            )),
            day("bw", "tue", "Tue", "Tuesday", "Legs & Glutes", "Start Legs & Glutes", false, listOf(
                PlannedSpec("bodyweight_squat", sets = 4, reps = 20, restSeconds = 60),
                PlannedSpec("single_leg_glute_bridge", sets = 3, reps = 12, restSeconds = 60),
                PlannedSpec("standing_calf_raises", sets = 3, reps = 20, restSeconds = 45),
                PlannedSpec("mountain_climbers", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
            )),
            day("bw", "wed", "Wed", "Wednesday", "Active Recovery", "Start Recovery", true, listOf(
                PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("bw", "thu", "Thu", "Thursday", "Pull & Core", "Start Pull & Core", false, listOf(
                PlannedSpec("pullups", sets = 4, reps = 8, restSeconds = 90),
                PlannedSpec("chin_up", sets = 3, reps = 8, restSeconds = 90),
                PlannedSpec("inverted_row", sets = 3, reps = 12, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
            )),
            day("bw", "fri", "Fri", "Friday", "HIIT Conditioning", "Start HIIT", false, listOf(
                PlannedSpec("burpees", rounds = 4, workSeconds = 40, restSeconds = 20, forceTimeBased = true),
                PlannedSpec("mountain_climbers", rounds = 4, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("bodyweight_squat", sets = 3, reps = 20, restSeconds = 45),
            )),
            day("bw", "sat", "Sat", "Saturday", "Mobility", "Start Mobility", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("bw", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val combatDays = listOf(
            day("cb", "mon", "Mon", "Monday", "Boxing Rounds", "Start Boxing", false, listOf(
                PlannedSpec("shadow_boxing", rounds = 4, workSeconds = 180, restSeconds = 45, forceTimeBased = true),
                PlannedSpec("heavy_bag_boxing_rounds", rounds = 6, workSeconds = 180, restSeconds = 60, forceTimeBased = true),
                PlannedSpec("jump_rope", rounds = 4, workSeconds = 180, restSeconds = 45, forceTimeBased = true),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 30, forceTimeBased = true),
            )),
            day("cb", "tue", "Tue", "Tuesday", "Full-Body Strength", "Start Strength", false, listOf(
                PlannedSpec("goblet_squat", sets = 4, reps = 12, weightKg = 20.0, restSeconds = 60),
                PlannedSpec("dumbbell_bench_press", sets = 3, reps = 10, weightKg = 18.0, restSeconds = 90),
                PlannedSpec("pullups", sets = 3, reps = 8, restSeconds = 90),
                PlannedSpec("romanian_deadlift", sets = 3, reps = 10, weightKg = 30.0, restSeconds = 90),
            )),
            day("cb", "wed", "Wed", "Wednesday", "Active Recovery", "Start Recovery", true, listOf(
                PlannedSpec("tai_chi", rounds = 1, workSeconds = 1200, restSeconds = 0, forceTimeBased = true),
                PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("cb", "thu", "Thu", "Thursday", "Kalaripayattu & Core", "Start Kalaripayattu", false, listOf(
                PlannedSpec("kalaripayattu", rounds = 3, workSeconds = 600, restSeconds = 60, forceTimeBased = true),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 30, forceTimeBased = true),
                PlannedSpec("mountain_climbers", rounds = 5, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("cb", "fri", "Fri", "Friday", "Martial Arts & HIIT", "Start Martial Arts", false, listOf(
                PlannedSpec("muay_thai_pads_clinch", rounds = 5, workSeconds = 180, restSeconds = 60, forceTimeBased = true),
                PlannedSpec("brazilian_jiu_jitsu", rounds = 3, workSeconds = 300, restSeconds = 60, forceTimeBased = true),
                PlannedSpec("burpees", rounds = 5, workSeconds = 40, restSeconds = 20, forceTimeBased = true),
            )),
            day("cb", "sat", "Sat", "Saturday", "Mobility & Stretch", "Start Mobility", true, listOf(
                PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("cb", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val beginnerFbDays = listOf(
            day("bfb", "mon", "Mon", "Monday", "Full Body Foundations A", "Start Foundations A", false, listOf(
                PlannedSpec("goblet_squat", sets = 3, reps = 10, weightKg = 10.0, restSeconds = 90),
                PlannedSpec("pushups", sets = 3, reps = 10, restSeconds = 60),
                PlannedSpec("bent_over_two_dumbbell_row", sets = 3, reps = 10, weightKg = 10.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 2, workSeconds = 30, restSeconds = 30, forceTimeBased = true),
            )),
            day("bfb", "tue", "Tue", "Tuesday", "Rest Day", "Rest Day", true, emptyList()),
            day("bfb", "wed", "Wed", "Wednesday", "Full Body Foundations B", "Start Foundations B", false, listOf(
                PlannedSpec("dumbbell_bench_press", sets = 3, reps = 10, weightKg = 10.0, restSeconds = 90),
                PlannedSpec("bodyweight_squat", sets = 3, reps = 15, restSeconds = 60),
                PlannedSpec("dumbbell_shoulder_press", sets = 2, reps = 10, weightKg = 8.0, restSeconds = 60),
                PlannedSpec("cat_stretch", rounds = 2, workSeconds = 40, restSeconds = 15, forceTimeBased = true),
            )),
            day("bfb", "thu", "Thu", "Thursday", "Rest Day", "Rest Day", true, emptyList()),
            day("bfb", "fri", "Fri", "Friday", "Full Body Foundations C", "Start Foundations C", false, listOf(
                PlannedSpec("incline_push_up", sets = 3, reps = 12, restSeconds = 60),
                PlannedSpec("dumbbell_lunges", sets = 2, reps = 10, weightKg = 6.0, restSeconds = 60),
                PlannedSpec("dumbbell_bicep_curl", sets = 2, reps = 12, weightKg = 6.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 2, workSeconds = 30, restSeconds = 30, forceTimeBased = true),
            )),
            day("bfb", "sat", "Sat", "Saturday", "Light Mobility", "Start Mobility", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 2, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("bfb", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val homeDbDays = listOf(
            day("hdb", "mon", "Mon", "Monday", "DB Upper Push", "Start Upper Push", false, listOf(
                PlannedSpec("dumbbell_bench_press", sets = 4, reps = 10, weightKg = 16.0, restSeconds = 90),
                PlannedSpec("dumbbell_shoulder_press", sets = 3, reps = 10, weightKg = 12.0, restSeconds = 60),
                PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 6.0, restSeconds = 45),
                PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
            )),
            day("hdb", "tue", "Tue", "Tuesday", "DB Lower", "Start Lower", false, listOf(
                PlannedSpec("goblet_squat", sets = 4, reps = 12, weightKg = 18.0, restSeconds = 90),
                PlannedSpec("split_squat_with_dumbbells", sets = 3, reps = 10, weightKg = 12.0, restSeconds = 60),
                PlannedSpec("dumbbell_lunges", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
                PlannedSpec("standing_calf_raises", sets = 3, reps = 20, restSeconds = 45),
            )),
            day("hdb", "wed", "Wed", "Wednesday", "Active Recovery", "Start Recovery", true, listOf(
                PlannedSpec("kneeling_hip_flexor", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
                PlannedSpec("cat_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("hdb", "thu", "Thu", "Thursday", "DB Upper Pull", "Start Upper Pull", false, listOf(
                PlannedSpec("bent_over_two_dumbbell_row", sets = 4, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("incline_dumbbell_press", sets = 3, reps = 12, weightKg = 14.0, restSeconds = 60),
                PlannedSpec("dumbbell_bicep_curl", sets = 3, reps = 12, weightKg = 10.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 45, restSeconds = 20, forceTimeBased = true),
            )),
            day("hdb", "fri", "Fri", "Friday", "DB Full Body & Core", "Start Full Body", false, listOf(
                PlannedSpec("goblet_squat", sets = 3, reps = 12, weightKg = 18.0, restSeconds = 60),
                PlannedSpec("pushups", sets = 3, reps = 15, restSeconds = 60),
                PlannedSpec("bent_over_two_dumbbell_row", sets = 3, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("mountain_climbers", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("hdb", "sat", "Sat", "Saturday", "Mobility", "Start Mobility", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
            day("hdb", "sun", "Sun", "Sunday", "Rest Day", "Rest Day", true, emptyList()),
        )

        val advPplDays = listOf(
            day("appl", "mon", "Mon", "Monday", "Push Power", "Start Push Power", false, listOf(
                PlannedSpec("barbell_bench_press_medium_grip", sets = 4, reps = 6, weightKg = 60.0, restSeconds = 120),
                PlannedSpec("incline_dumbbell_press", sets = 4, reps = 10, weightKg = 22.0, restSeconds = 90),
                PlannedSpec("dumbbell_shoulder_press", sets = 4, reps = 10, weightKg = 18.0, restSeconds = 90),
                PlannedSpec("standing_dumbbell_triceps_extension", sets = 4, reps = 12, weightKg = 14.0, restSeconds = 60),
            )),
            day("appl", "tue", "Tue", "Tuesday", "Pull Power", "Start Pull Power", false, listOf(
                PlannedSpec("bent_over_barbell_row", sets = 4, reps = 6, weightKg = 60.0, restSeconds = 120),
                PlannedSpec("pullups", sets = 4, reps = 10, restSeconds = 90),
                PlannedSpec("face_pull", sets = 4, reps = 15, restSeconds = 45),
                PlannedSpec("dumbbell_bicep_curl", sets = 4, reps = 12, weightKg = 14.0, restSeconds = 60),
            )),
            day("appl", "wed", "Wed", "Wednesday", "Legs Power", "Start Legs Power", false, listOf(
                PlannedSpec("barbell_squat", sets = 4, reps = 6, weightKg = 80.0, restSeconds = 150),
                PlannedSpec("romanian_deadlift", sets = 4, reps = 8, weightKg = 60.0, restSeconds = 120),
                PlannedSpec("barbell_glute_bridge", sets = 4, reps = 10, weightKg = 60.0, restSeconds = 90),
                PlannedSpec("standing_calf_raises", sets = 4, reps = 15, restSeconds = 45),
            )),
            day("appl", "thu", "Thu", "Thursday", "Push Volume", "Start Push Volume", false, listOf(
                PlannedSpec("dumbbell_bench_press", sets = 4, reps = 12, weightKg = 22.0, restSeconds = 60),
                PlannedSpec("dips_chest_version", sets = 4, reps = 12, restSeconds = 60),
                PlannedSpec("side_lateral_raise", sets = 4, reps = 15, weightKg = 10.0, restSeconds = 45),
                PlannedSpec("standing_dumbbell_triceps_extension", sets = 3, reps = 14, weightKg = 14.0, restSeconds = 60),
            )),
            day("appl", "fri", "Fri", "Friday", "Pull Volume", "Start Pull Volume", false, listOf(
                PlannedSpec("chin_up", sets = 4, reps = 10, restSeconds = 90),
                PlannedSpec("bent_over_two_dumbbell_row", sets = 4, reps = 12, weightKg = 22.0, restSeconds = 60),
                PlannedSpec("side_lateral_raise", sets = 3, reps = 15, weightKg = 10.0, restSeconds = 45),
                PlannedSpec("dumbbell_bicep_curl", sets = 4, reps = 14, weightKg = 12.0, restSeconds = 60),
            )),
            day("appl", "sat", "Sat", "Saturday", "Legs Volume", "Start Legs Volume", false, listOf(
                PlannedSpec("goblet_squat", sets = 4, reps = 12, weightKg = 26.0, restSeconds = 60),
                PlannedSpec("split_squat_with_dumbbells", sets = 4, reps = 10, weightKg = 18.0, restSeconds = 60),
                PlannedSpec("dumbbell_lunges", sets = 3, reps = 12, weightKg = 16.0, restSeconds = 60),
                PlannedSpec("plank", rounds = 3, workSeconds = 60, restSeconds = 20, forceTimeBased = true),
            )),
            day("appl", "sun", "Sun", "Sunday", "Rest & Mobility", "Start Mobility", true, listOf(
                PlannedSpec("worlds_greatest_stretch", rounds = 3, workSeconds = 45, restSeconds = 15, forceTimeBased = true),
            )),
        )

        return listOf(
            WeeklyPlanPreset(
                id = "preset_beginner_fb_3d",
                name = "Beginner Full Body",
                description = "Foundational movements · lighter volume",
                days = beginnerFbDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_home_db_4d",
                name = "Home Dumbbells",
                description = "Upper / Lower with dumbbells & bodyweight",
                days = homeDbDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_advanced_ppl_6d",
                name = "Advanced PPL 6-Day",
                description = "High-volume Push / Pull / Legs × 2",
                days = advPplDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_ppl_5d",
                name = "Push / Pull / Legs",
                description = "Hypertrophy & conditioning",
                days = pplDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_upper_lower_4d",
                name = "Upper / Lower",
                description = "Balanced strength & recovery",
                days = upperLowerDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_full_body_3d",
                name = "Full Body 3-Day",
                description = "Efficient strength split",
                days = fullBodyDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_home_bw_4d",
                name = "Home Bodyweight",
                description = "Zero equipment",
                days = homeBwDays,
                isCustom = false,
            ),
            WeeklyPlanPreset(
                id = "preset_combat_5d",
                name = "Combat & Conditioning",
                description = "Boxing, martial arts & strength",
                days = combatDays,
                isCustom = false,
            ),
        )
    }

    fun createDefaultState(
        catalog: List<ExerciseDefinition>,
        foodCatalog: List<FoodCatalogItem> = initialFoodCatalog,
        preferences: UserPreferencesState = UserPreferencesState(),
    ): ZyqonAppState {
        val todayIso = LocalDate.now().toString()
        return ZyqonAppState(
            currentDateIso = todayIso,
            userName = "Athlete",
            userEmail = "",
            userTier = "",
            totalLifetimeWorkouts = 0,
            streakDays = 0,
            lastWorkoutDateIso = null,
            bodyWeightKg = 70.0,
            heightCm = 175,
            ageYears = 26,
            targetWeightKg = 70.0,
            experienceLevel = ExperienceLevel.Intermediate,
            routines = buildStarterRoutines(catalog),
            exerciseLibrary = catalog,
            exercisePbs = emptyMap(),
            weeklySplit = buildInitialWeeklySplit(catalog),
            weeklyPresets = buildStarterWeeklyPresets(catalog),
            activeWeeklyPresetId = "preset_ppl_5d",
            history = emptyList(),
            muscleTargets = initialMuscleTargets,
            sleep = SleepState(
                durationMinutes = 0,
                score = 0,
                bedtime = "—",
                wakeTime = "—",
                deepPct = 0,
                remPct = 0,
                lightPct = 0,
                awakePct = 0,
                weeklyMinutes = List(7) { 0 },
                targetMinutes = 480,
                windDownTime = "10:30 PM",
                logs = emptyList(),
                currentDateIso = todayIso,
            ),
            food = FoodState(
                calorieGoal = 2200,
                proteinGoalG = 160,
                carbsGoalG = 240,
                fatGoalG = 70,
                entries = emptyList(),
                catalog = foodCatalog,
                currentDateIso = todayIso,
            ),
            hydration = HydrationState(
                goalMl = 2500,
                entries = emptyList(),
                currentDateIso = todayIso,
            ),
            steps = StepsState(
                dailyGoal = 8000,
                entries = emptyList(),
                lastRawSensorSteps = null,
                lastSensorDateIso = null,
                currentDateIso = todayIso,
            ),
            weightHistory = emptyList(),
            meditation = MeditationState(
                streakDays = 0,
                totalSessionsLogged = 0,
                selectedDurationMinutes = 10,
                selectedFocus = MeditationFocus.Breathwork,
                lastSessionDateIso = null,
            ),
            preferences = preferences,
        )
    }
}
