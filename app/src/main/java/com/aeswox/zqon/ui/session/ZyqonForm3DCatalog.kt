package com.aeswox.zqon.ui.session

import androidx.compose.runtime.Immutable

enum class ScenePropType {
    NONE,
    WALL_PULL_UP_BAR,
    PLYO_BOX,
    UPRIGHT_DUMBBELL,
    OLYMPIC_FLAT_BENCH,
    EXERCISE_BALL,
    KETTLEBELL,
    DEPTH_JUMP_RIG,
    SUSPENDED_RACK,
    WALL_PULL_UP_BAR_WITH_BAND,
    WALL_PULL_UP_BAR_WITH_V_BAR,
    WALL_PULL_UP_BAR_WITH_DIP_BELT,
    CABLE_COLUMN_TRICEPS_PUSHDOWN,
    CABLE_COLUMN_TRICEPS_ROPE,
    CABLE_COLUMN_TRICEPS_VBAR,
    CABLE_COLUMN_REVERSE_TRICEPS_PUSHDOWN,
    CABLE_COLUMN_ONE_ARM_TRICEP_EXT,
    CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS,
    CABLE_COLUMN_KNEELING_TRICEPS_EXT,
    CABLE_COLUMN_INCLINE_TRICEPS_EXT,
    CABLE_COLUMN_LYING_TRICEPS_EXT,
    CABLE_COLUMN_LOW_TRICEPS_EXT,
    CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT,
    CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE,
    CABLE_COLUMN_HAMMER_CURLS_ROPE,
    CABLE_COLUMN_PREACHER_CURL,
    CABLE_CROSSOVER_HIGH_CURLS,
    CABLE_COLUMN_LYING_CURL,
    DUMBBELL_SQUAT,
    INVERTED_ROW_BAR,
    DUMBBELL_SQUAT_TO_A_BENCH,
    PLIE_DUMBBELL_SQUAT,
    SPLIT_SQUAT_WITH_DUMBBELLS,
    DUMBBELL_LUNGES,
    DUMBBELL_REAR_LUNGE,
    DUMBBELL_STEP_UPS,
    STANDING_DUMBBELL_CALF_RAISE,
    CALF_RAISE_ON_A_DUMBBELL,
    DUMBBELL_SEATED_ONE_LEG_CALF_RAISE,
    DONKEY_CALF_RAISES,
    FLAT_BENCH_LYING_LEG_RAISE,
}

@Immutable
data class ScenePropPlacement(
    val propType: ScenePropType = ScenePropType.NONE,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val offsetZ: Float = 0f,
    val yawRadians: Float = 0f,
    val scale: Float = 1f,
)

@Immutable
data class Form3DExerciseSpec(
    val id: String,
    val animationIndex: Int,
    val propPlacement: ScenePropPlacement = ScenePropPlacement(),
    val initialYawRadians: Float = -0.78f,
) {
    val isWallBarWorkout: Boolean
        get() = propPlacement.propType == ScenePropType.WALL_PULL_UP_BAR ||
            propPlacement.propType == ScenePropType.WALL_PULL_UP_BAR_WITH_BAND ||
            propPlacement.propType == ScenePropType.WALL_PULL_UP_BAR_WITH_V_BAR ||
            propPlacement.propType == ScenePropType.WALL_PULL_UP_BAR_WITH_DIP_BELT
}

object ZyqonForm3DCatalog {
    const val IDLE_CHARACTER_ASSET_PATH = "formview/models/idle_character.glbz"

    val specs: List<Form3DExerciseSpec> = listOf(
        Form3DExerciseSpec(id = "pushups", animationIndex = 4, propPlacement = ScenePropPlacement(), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "incline_push_up", animationIndex = 8, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.52f), initialYawRadians = -0.82f),
        Form3DExerciseSpec(id = "decline_push_up", animationIndex = 9, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetY = -0.008f, offsetZ = -1.44f), initialYawRadians = -0.82f),
        Form3DExerciseSpec(id = "push_up_wide", animationIndex = 10, propPlacement = ScenePropPlacement(), initialYawRadians = -0.52f),
        Form3DExerciseSpec(id = "pushups_close_and_wide_hand_positions", animationIndex = 11, propPlacement = ScenePropPlacement(), initialYawRadians = -0.45f),
        Form3DExerciseSpec(id = "incline_push_up_medium", animationIndex = 12, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.52f), initialYawRadians = -0.78f),
        Form3DExerciseSpec(id = "incline_push_up_wide", animationIndex = 13, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.52f), initialYawRadians = -0.52f),
        Form3DExerciseSpec(id = "incline_push_up_reverse_grip", animationIndex = 14, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.52f), initialYawRadians = -0.82f),
        Form3DExerciseSpec(id = "incline_push_up_close_grip", animationIndex = 15, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.52f), initialYawRadians = -0.56f),
        Form3DExerciseSpec(id = "push_ups_close_triceps_position", animationIndex = 16, propPlacement = ScenePropPlacement(), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "close_grip_push_up_off_of_a_dumbbell", animationIndex = 17, propPlacement = ScenePropPlacement(ScenePropType.UPRIGHT_DUMBBELL, offsetZ = 0.44f), initialYawRadians = -0.58f),
        Form3DExerciseSpec(id = "push_ups_with_feet_elevated", animationIndex = 18, propPlacement = ScenePropPlacement(ScenePropType.OLYMPIC_FLAT_BENCH, offsetX = -0.25f, offsetZ = -0.405f, scale = 1.1238446f), initialYawRadians = -0.78f),
        Form3DExerciseSpec(id = "push_ups_with_feet_on_an_exercise_ball", animationIndex = 19, propPlacement = ScenePropPlacement(ScenePropType.EXERCISE_BALL, offsetZ = -0.68f), initialYawRadians = -0.78f),
        Form3DExerciseSpec(id = "clock_push_up", animationIndex = 20, propPlacement = ScenePropPlacement(), initialYawRadians = -0.65f),
        Form3DExerciseSpec(id = "single_arm_push_up", animationIndex = 21, propPlacement = ScenePropPlacement(), initialYawRadians = -0.58f),
        Form3DExerciseSpec(id = "push_up_to_side_plank", animationIndex = 22, propPlacement = ScenePropPlacement(), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "plyo_push_up", animationIndex = 23, propPlacement = ScenePropPlacement(), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "plyo_kettlebell_pushups", animationIndex = 24, propPlacement = ScenePropPlacement(ScenePropType.KETTLEBELL, offsetZ = 0.435f, scale = 1.1238446f), initialYawRadians = -0.52f),
        Form3DExerciseSpec(id = "incline_push_up_depth_jump", animationIndex = 25, propPlacement = ScenePropPlacement(ScenePropType.DEPTH_JUMP_RIG), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "suspended_push_up", animationIndex = 26, propPlacement = ScenePropPlacement(ScenePropType.SUSPENDED_RACK, scale = 1.1238446f), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "handstand_push_ups", animationIndex = 27, propPlacement = ScenePropPlacement(), initialYawRadians = -0.78f),
        Form3DExerciseSpec(id = "pullups", animationIndex = 7, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = 0.0f),
        Form3DExerciseSpec(id = "chin_up", animationIndex = 28, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -0.58f),
        Form3DExerciseSpec(id = "band_assisted_pull_up", animationIndex = 29, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR_WITH_BAND), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "rocky_pull_ups_pulldowns", animationIndex = 30, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "v_bar_pullup", animationIndex = 31, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR_WITH_V_BAR), initialYawRadians = -0.64f),
        Form3DExerciseSpec(id = "weighted_pull_ups", animationIndex = 32, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR_WITH_DIP_BELT), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "wide_grip_rear_pull_up", animationIndex = 33, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -0.62f),
        Form3DExerciseSpec(id = "one_arm_chin_up", animationIndex = 34, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -0.58f),
        Form3DExerciseSpec(id = "scapular_pull_up", animationIndex = 35, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -0.6f),
        Form3DExerciseSpec(id = "triceps_pushdown", animationIndex = 36, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_TRICEPS_PUSHDOWN, scale = 1.1238446f), initialYawRadians = -0.78f),
        Form3DExerciseSpec(id = "triceps_pushdown_rope_attachment", animationIndex = 37, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_TRICEPS_ROPE, scale = 1.1238446f), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "triceps_pushdown_v_bar_attachment", animationIndex = 38, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_TRICEPS_VBAR, scale = 1.1238446f), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "reverse_grip_triceps_pushdown", animationIndex = 39, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_REVERSE_TRICEPS_PUSHDOWN, scale = 1.1238446f), initialYawRadians = -0.74f),
        Form3DExerciseSpec(id = "cable_one_arm_tricep_extension", animationIndex = 40, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_ONE_ARM_TRICEP_EXT, scale = 1.1238446f), initialYawRadians = -0.64f),
        Form3DExerciseSpec(id = "cable_rope_overhead_triceps_extension", animationIndex = 41, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS, scale = 1.1238446f), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "kneeling_cable_triceps_extension", animationIndex = 42, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_KNEELING_TRICEPS_EXT, scale = 1.1238446f), initialYawRadians = -0.74f),
        Form3DExerciseSpec(id = "cable_incline_triceps_extension", animationIndex = 43, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT, scale = 1.1238446f), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "cable_lying_triceps_extension", animationIndex = 44, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_LYING_TRICEPS_EXT, scale = 1.1238446f), initialYawRadians = -0.7f),
        Form3DExerciseSpec(id = "low_cable_triceps_extension", animationIndex = 45, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_LOW_TRICEPS_EXT, scale = 1.1238446f), initialYawRadians = -0.7f),
        Form3DExerciseSpec(id = "standing_low_pulley_one_arm_triceps_extension", animationIndex = 46, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT, scale = 1.1238446f), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "triceps_overhead_extension_with_rope", animationIndex = 47, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE, scale = 1.1238446f), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "cable_hammer_curls_rope_attachment", animationIndex = 48, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_HAMMER_CURLS_ROPE, scale = 1.1238446f), initialYawRadians = -1.95f),
        Form3DExerciseSpec(id = "cable_preacher_curl", animationIndex = 49, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_PREACHER_CURL, scale = 1.1238446f), initialYawRadians = -1.98f),
        Form3DExerciseSpec(id = "high_cable_curls", animationIndex = 50, propPlacement = ScenePropPlacement(ScenePropType.CABLE_CROSSOVER_HIGH_CURLS, scale = 1.1238446f), initialYawRadians = -0.35f),
        Form3DExerciseSpec(id = "lying_cable_curl", animationIndex = 51, propPlacement = ScenePropPlacement(ScenePropType.CABLE_COLUMN_LYING_CURL, scale = 1.1238446f), initialYawRadians = -0.85f),
        Form3DExerciseSpec(id = "bodyweight_squat", animationIndex = 52, propPlacement = ScenePropPlacement(), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "freehand_jump_squat", animationIndex = 53, propPlacement = ScenePropPlacement(), initialYawRadians = -0.72f),
        Form3DExerciseSpec(id = "split_squats", animationIndex = 54, propPlacement = ScenePropPlacement(), initialYawRadians = -1.05f),
        Form3DExerciseSpec(id = "sit_squats", animationIndex = 55, propPlacement = ScenePropPlacement(), initialYawRadians = -0.7f),
        Form3DExerciseSpec(id = "dumbbell_squat", animationIndex = 56, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_SQUAT, scale = 1.1238446f), initialYawRadians = -0.68f),
        Form3DExerciseSpec(id = "inverted_row", animationIndex = 57, propPlacement = ScenePropPlacement(ScenePropType.INVERTED_ROW_BAR, scale = 1.1238446f), initialYawRadians = -0.95f),
        Form3DExerciseSpec(id = "dumbbell_squat_to_a_bench", animationIndex = 58, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_SQUAT_TO_A_BENCH, scale = 1.1238446f), initialYawRadians = -0.88f),
        Form3DExerciseSpec(id = "plie_dumbbell_squat", animationIndex = 59, propPlacement = ScenePropPlacement(ScenePropType.PLIE_DUMBBELL_SQUAT, scale = 1.1238446f), initialYawRadians = -0.45f),
        Form3DExerciseSpec(id = "split_squat_with_dumbbells", animationIndex = 60, propPlacement = ScenePropPlacement(ScenePropType.SPLIT_SQUAT_WITH_DUMBBELLS, scale = 1.1238446f), initialYawRadians = -1.05f),
        Form3DExerciseSpec(id = "bodyweight_walking_lunge", animationIndex = 61, propPlacement = ScenePropPlacement(), initialYawRadians = -1.1f),
        Form3DExerciseSpec(id = "dumbbell_lunges", animationIndex = 62, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_LUNGES, scale = 1.1238446f), initialYawRadians = -0.95f),
        Form3DExerciseSpec(id = "dumbbell_rear_lunge", animationIndex = 63, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_REAR_LUNGE, scale = 1.1238446f), initialYawRadians = -0.95f),
        Form3DExerciseSpec(id = "crossover_reverse_lunge", animationIndex = 64, propPlacement = ScenePropPlacement(), initialYawRadians = -0.45f),
        Form3DExerciseSpec(id = "step_up_with_knee_raise", animationIndex = 65, propPlacement = ScenePropPlacement(ScenePropType.PLYO_BOX, offsetZ = 0.24f, scale = 0.78f), initialYawRadians = -0.92f),
        Form3DExerciseSpec(id = "dumbbell_step_ups", animationIndex = 66, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_STEP_UPS, scale = 1.1238446f), initialYawRadians = -0.92f),
        Form3DExerciseSpec(id = "standing_dumbbell_calf_raise", animationIndex = 67, propPlacement = ScenePropPlacement(ScenePropType.STANDING_DUMBBELL_CALF_RAISE, scale = 1.1238446f), initialYawRadians = -0.95f),
        Form3DExerciseSpec(id = "calf_raise_on_a_dumbbell", animationIndex = 68, propPlacement = ScenePropPlacement(ScenePropType.CALF_RAISE_ON_A_DUMBBELL, scale = 1.1238446f), initialYawRadians = -1.05f),
        Form3DExerciseSpec(id = "dumbbell_seated_one_leg_calf_raise", animationIndex = 69, propPlacement = ScenePropPlacement(ScenePropType.DUMBBELL_SEATED_ONE_LEG_CALF_RAISE, scale = 1.1238446f), initialYawRadians = -0.95f),
        Form3DExerciseSpec(id = "donkey_calf_raises", animationIndex = 70, propPlacement = ScenePropPlacement(ScenePropType.DONKEY_CALF_RAISES, scale = 1.1238446f), initialYawRadians = -1.12f),
        Form3DExerciseSpec(id = "flat_bench_lying_leg_raise", animationIndex = 71, propPlacement = ScenePropPlacement(ScenePropType.FLAT_BENCH_LYING_LEG_RAISE, scale = 1.1238446f), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "bent_knee_hip_raise", animationIndex = 72, propPlacement = ScenePropPlacement(), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "hanging_leg_raise", animationIndex = 73, propPlacement = ScenePropPlacement(ScenePropType.WALL_PULL_UP_BAR), initialYawRadians = -1.05f),
        Form3DExerciseSpec(id = "flutter_kicks", animationIndex = 74, propPlacement = ScenePropPlacement(ScenePropType.FLAT_BENCH_LYING_LEG_RAISE, scale = 1.1238446f), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "scissor_kick", animationIndex = 75, propPlacement = ScenePropPlacement(), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "leg_lift", animationIndex = 76, propPlacement = ScenePropPlacement(), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "side_leg_raises", animationIndex = 77, propPlacement = ScenePropPlacement(), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "flat_bench_leg_pull_in", animationIndex = 78, propPlacement = ScenePropPlacement(ScenePropType.FLAT_BENCH_LYING_LEG_RAISE, scale = 1.1238446f), initialYawRadians = -1.15f),
        Form3DExerciseSpec(id = "seated_flat_bench_leg_pull_in", animationIndex = 79, propPlacement = ScenePropPlacement(ScenePropType.FLAT_BENCH_LYING_LEG_RAISE, scale = 1.1238446f), initialYawRadians = -1.15f),
    )

    private val specsById: Map<String, Form3DExerciseSpec> = specs.associateBy { it.id }

    fun findById(exerciseId: String): Form3DExerciseSpec? = specsById[exerciseId]

    fun hasAnimation(exerciseId: String): Boolean = specsById.containsKey(exerciseId)
}
