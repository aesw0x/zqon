package com.aeswox.zqon

import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.WeeklyPlanPreset
import com.aeswox.zqon.data.WeeklySplitDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityMuscleSpecializationTest {

    private fun baseTargets(): List<MuscleTargetProgress> = listOf(
        MuscleTargetProgress(id = "chest", muscle = "Chest", completedSets = 0, targetSets = 10),
        MuscleTargetProgress(id = "back", muscle = "Back", completedSets = 0, targetSets = 10),
        MuscleTargetProgress(id = "shoulders", muscle = "Shoulders", completedSets = 0, targetSets = 8),
        MuscleTargetProgress(id = "arms", muscle = "Arms", completedSets = 0, targetSets = 8),
        MuscleTargetProgress(id = "core", muscle = "Core", completedSets = 0, targetSets = 6),
        MuscleTargetProgress(id = "legs_glutes", muscle = "Legs & Glutes", completedSets = 0, targetSets = 12),
    )

    private fun ex(
        id: String,
        name: String,
        primary: String,
        equipment: String = "Bodyweight",
    ) = ExerciseDefinition(
        id = id,
        name = name,
        category = "Strength",
        muscles = listOf(primary),
        equipment = equipment,
        pbWeightKg = 0.0,
        pbReps = 0,
        pbDate = "—",
        formCues = listOf("Keep form tight."),
        primaryMuscles = listOf(primary),
    )

    @Test
    fun emptyPriorityMuscles_setsAllTargetsEqualBaseline() {
        val result = OnboardingLogic.computeMuscleTargetsForOnboarding(
            baseTargets = baseTargets(),
            experience = ExperienceLevel.Intermediate,
            priorityMuscles = emptySet(),
        )
        assertTrue(result.all { it.targetSets == 12 })
    }

    @Test
    fun chestPriorityIntermediate_boostsChestProtectsBackAndTrimsOthers() {
        val result = OnboardingLogic.computeMuscleTargetsForOnboarding(
            baseTargets = baseTargets(),
            experience = ExperienceLevel.Intermediate,
            priorityMuscles = setOf(PriorityMuscleGroup.Chest),
        ).associateBy { it.id }

        assertEquals(16, result.getValue("chest").targetSets)
        assertEquals(12, result.getValue("back").targetSets) // protected antagonist
        assertEquals(10, result.getValue("shoulders").targetSets)
        assertEquals(10, result.getValue("arms").targetSets)
        assertEquals(10, result.getValue("core").targetSets)
        assertEquals(10, result.getValue("legs_glutes").targetSets)
    }

    @Test
    fun beginnerAndAdvancedScaling_respectCapsAndFloors() {
        val beginner = OnboardingLogic.computeMuscleTargetsForOnboarding(
            baseTargets = baseTargets(),
            experience = ExperienceLevel.Beginner,
            priorityMuscles = setOf(PriorityMuscleGroup.Shoulders),
        ).associateBy { it.id }
        assertEquals(10, beginner.getValue("shoulders").targetSets) // 8 + 2
        assertEquals(8, beginner.getValue("back").targetSets) // protected antagonist
        assertEquals(7, beginner.getValue("chest").targetSets) // 8 - 1

        val advanced = OnboardingLogic.computeMuscleTargetsForOnboarding(
            baseTargets = baseTargets(),
            experience = ExperienceLevel.Advanced,
            priorityMuscles = setOf(PriorityMuscleGroup.Quads),
        ).associateBy { it.id }
        assertEquals(20, advanced.getValue("legs_glutes").targetSets) // capped at 20
        assertEquals(14, advanced.getValue("chest").targetSets) // 16 - 2
    }

    @Test
    fun maxThreeCap_isEnforced() {
        val fourSelected = setOf(
            PriorityMuscleGroup.Chest,
            PriorityMuscleGroup.Back,
            PriorityMuscleGroup.Shoulders,
            PriorityMuscleGroup.Core,
        )
        val result = OnboardingLogic.computeMuscleTargetsForOnboarding(
            baseTargets = baseTargets(),
            experience = ExperienceLevel.Intermediate,
            priorityMuscles = fourSelected,
        ).associateBy { it.id }

        // Only first 3 (Chest, Back, Shoulders) are boosted; Core stays non-priority and trimmed.
        assertEquals(16, result.getValue("chest").targetSets)
        assertEquals(16, result.getValue("back").targetSets)
        assertEquals(16, result.getValue("shoulders").targetSets)
        assertEquals(10, result.getValue("core").targetSets)
    }

    @Test
    fun applyPriorityMusclesToPreset_bumpsReordersAndInjectsCompatibleExercise() {
        val library = listOf(
            ex("squat", "Bodyweight Squat", "Quadriceps", "Bodyweight"),
            ex("pushups", "Pushups", "Chest", "Bodyweight"),
            ex("bw_calf_raise", "Standing Calf Raise", "Calves", "Bodyweight"),
            ex("machine_calf_raise", "Machine Calf Raise", "Calves", "Machine"),
        )
        val preset = WeeklyPlanPreset(
            id = "test_split",
            name = "Test Split",
            description = "Test",
            days = listOf(
                WeeklySplitDay(
                    key = "mon",
                    shortLabel = "Mon",
                    fullName = "Monday",
                    focusLabel = "Full",
                    title = "Push & Legs",
                    durationMinutes = 30,
                    ctaLabel = "Start",
                    isRecoveryOrRest = false,
                    exercises = listOf(
                        PlannedExercise(
                            id = "p1",
                            exerciseId = "squat",
                            name = "Bodyweight Squat",
                            trackingMode = ExerciseTrackingMode.SetsReps,
                            sets = 3,
                            reps = 12,
                        ),
                        PlannedExercise(
                            id = "p2",
                            exerciseId = "pushups",
                            name = "Pushups",
                            trackingMode = ExerciseTrackingMode.SetsReps,
                            sets = 3,
                            reps = 12,
                        ),
                    ),
                ),
            ),
        )

        val updated = OnboardingLogic.applyPriorityMusclesToPreset(
            preset = preset,
            priorityMuscles = setOf(PriorityMuscleGroup.Chest, PriorityMuscleGroup.Calves),
            gymAccess = GymAccessMode.BodyweightOnly,
            ownedEquipment = emptySet(),
            exerciseLibrary = library,
            experience = ExperienceLevel.Intermediate,
        )
        val dayExercises = updated.days.first().exercises

        // Calves had 0 sets -> injected bodyweight calf raise first (not machine)
        assertEquals("bw_calf_raise", dayExercises.first().exerciseId)
        assertTrue(dayExercises.none { it.exerciseId == "machine_calf_raise" })
        // Chest (pushups) was boosted (+1 set) and reordered ahead of non-priority squat
        val pushupIdx = dayExercises.indexOfFirst { it.exerciseId == "pushups" }
        val squatIdx = dayExercises.indexOfFirst { it.exerciseId == "squat" }
        assertTrue(pushupIdx < squatIdx)
        assertEquals(4, dayExercises[pushupIdx].sets)
    }
}
