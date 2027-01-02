package com.aeswox.zqon.ui.session

import android.annotation.SuppressLint
import android.content.Context
import android.view.Choreographer
import android.view.MotionEvent
import android.view.TextureView
import android.view.ViewConfiguration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.filament.ColorGrading
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.Skybox
import com.google.android.filament.ToneMapper
import com.google.android.filament.View
import com.google.android.filament.android.UiHelper
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import com.google.android.filament.utils.Float3
import com.google.android.filament.utils.Manipulator
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val ASSET_PREFIX = "formview/"
private const val PULLUP_BAR_SINGLE_ASSET_PATH = "${ASSET_PREFIX}models/pullup_bar_single.glb"
private const val OLYMPIC_FLAT_BENCH_ASSET_PATH = "${ASSET_PREFIX}equipment/olympic-flat-bench.glbz"
private const val OLYMPIC_INCLINE_BENCH_ASSET_PATH = "${ASSET_PREFIX}equipment/olympic-incline-bench.glbz"
private const val ADJUSTABLE_BENCH_ASSET_PATH = "${ASSET_PREFIX}equipment/adjustable-bench.glbz"
private const val MILITARY_BENCH_ASSET_PATH = "${ASSET_PREFIX}equipment/military-bench.glbz"
private const val PREACHER_CURL_BENCH_ASSET_PATH = "${ASSET_PREFIX}equipment/preacher-curl-bench.glbz"
private const val CABLE_COLUMN_BASE_ASSET_PATH = "${ASSET_PREFIX}models/cable_column_base.glbz"
private const val CABLE_CROSSOVER_BASE_ASSET_PATH = "${ASSET_PREFIX}models/cable_crossover_base.glbz"

private const val STUDIO_MAT_TOP_HEIGHT = 0.008f
private const val SINGLE_BAR_PIVOT_Z = -1.840f
private const val SINGLE_BAR_SHIFT_Y = -0.52f
private const val SINGLE_BAR_FRAME_Z = -0.35f
private const val OVERHEAD_CABLE_PIVOT_Z = -0.13f
private const val OVERHEAD_CABLE_SHIFT_Y = -0.10f
private const val OVERHEAD_CABLE_SHIFT_Z = -0.80f
private const val STANDING_LOW_ONE_ARM_PIVOT_Z = -0.20f
private const val STANDING_LOW_ONE_ARM_SHIFT_Y = -0.18f
private const val STANDING_LOW_ONE_ARM_SHIFT_Z = -1.05f
private const val TRICEPS_OH_ROPE_PIVOT_Z = -0.18f
private const val TRICEPS_OH_ROPE_SHIFT_Y = -0.16f
private const val TRICEPS_OH_ROPE_SHIFT_Z = -0.95f
private const val HAMMER_CURL_ROPE_PIVOT_Z = -0.10f
private const val HAMMER_CURL_ROPE_SHIFT_Y = -0.10f
private const val HAMMER_CURL_ROPE_SHIFT_Z = -0.85f
private const val PREACHER_CURL_PIVOT_Z = -0.26f
private const val PREACHER_CURL_SHIFT_Y = -0.05f
private const val PREACHER_CURL_SHIFT_Z = -1.80f
private const val PREACHER_BENCH_OFFSET_Z_METERS = 0.680f
private const val PREACHER_BENCH_SCALE = 0.78f
private const val HIGH_CABLE_CURLS_SHIFT_Y = -0.12f
private const val HIGH_CABLE_CURLS_SHIFT_Z = -2.95f
private const val LYING_CURL_PIVOT_Z = -1.060f
private const val LYING_CURL_SHIFT_Y = -0.06f
private const val LYING_CURL_SHIFT_Z = -2.60f
private const val KNEELING_CABLE_PIVOT_Z = -0.49f
private const val KNEELING_CABLE_SHIFT_Y = 0.02f
private const val KNEELING_CABLE_SHIFT_Z = -2.05f
private const val INCLINE_CABLE_PIVOT_Z = -0.57f
private const val INCLINE_CABLE_SHIFT_Y = 0.02f
private const val INCLINE_CABLE_SHIFT_Z = -2.25f
private const val LYING_CABLE_PIVOT_Z = -0.57f
private const val LYING_CABLE_SHIFT_Y = 0.02f
private const val LYING_CABLE_SHIFT_Z = -2.25f
private const val INCLINE_BENCH_OFFSET_Z_METERS = 0.620f

// 60 FPS cap (skip frames closer than ~15.5 ms on 90/120 Hz screens)
private const val FRAME_INTERVAL_60FPS_NANOS = 15_500_000L

// Calm, bounded horizontal drag: 150 deg total sweep (±75 deg around initialYawRadians)
private const val HORIZONTAL_ROTATE_RAD_PER_PX = 0.0042f
private val MAX_YAW_OFFSET_RAD = (75.0 * PI / 180.0).toFloat()

private object ZyqonFilamentInit {
    init {
        Utils.init()
    }

    fun ensureInitialized() = Unit
}

private data class Form3DFraming(
    val scale: Float,
    val shiftY: Float,
)

private val FLOOR_BODYWEIGHT_TOKENS = listOf(
    "pushup",
    "push_up",
    "plank",
    "crunch",
    "sit_up",
    "situp",
    "mountain_climber",
    "bridge",
    "superman",
    "flutter_kick",
    "leg_raise",
    "hip_raise",
    "scissor_kick",
    "leg_lift",
    "air_bike",
    "russian_twist",
    "dead_bug",
    "bird_dog",
    "hollow",
    "v_up",
    "hip_thrust",
    "heel_toucher",
    "toe_toucher",
    "glute_kickback",
    "body_up",
)

internal fun isFloorBodyweightExercise(id: String): Boolean {
    val lower = id.lowercase()
    if (lower.contains("handstand") || lower.contains("burpee")) return false
    return FLOOR_BODYWEIGHT_TOKENS.any { lower.contains(it) }
}

private fun framingFor(spec: Form3DExerciseSpec): Form3DFraming = when {
    spec.isWallBarWorkout -> Form3DFraming(scale = 1.32f, shiftY = 0f)
    spec.propPlacement.propType == ScenePropType.NONE && isFloorBodyweightExercise(spec.id) ->
        Form3DFraming(scale = 1.42f, shiftY = 0f)
    spec.propPlacement.propType == ScenePropType.CABLE_CROSSOVER_HIGH_CURLS ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_PREACHER_CURL ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_LYING_TRICEPS_EXT ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_LOW_TRICEPS_EXT ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_LYING_CURL ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_KNEELING_TRICEPS_EXT ||
        spec.propPlacement.propType == ScenePropType.OLYMPIC_FLAT_BENCH ||
        spec.propPlacement.propType == ScenePropType.FLAT_BENCH_LYING_LEG_RAISE ||
        spec.propPlacement.propType == ScenePropType.DUMBBELL_BENCH_PRESS ||
        spec.propPlacement.propType == ScenePropType.DUMBBELL_FLYES ||
        spec.propPlacement.propType == ScenePropType.INCLINE_DUMBBELL_PRESS ||
        spec.propPlacement.propType == ScenePropType.ONE_ARM_DUMBBELL_ROW ||
        spec.propPlacement.propType == ScenePropType.DUMBBELL_SHOULDER_PRESS ||
        spec.propPlacement.propType == ScenePropType.ARNOLD_DUMBBELL_PRESS ||
        spec.propPlacement.propType == ScenePropType.REVERSE_FLYES ||
        spec.propPlacement.propType == ScenePropType.CONCENTRATION_CURLS ||
        spec.propPlacement.propType == ScenePropType.LYING_DUMBBELL_TRICEP_EXTENSION ||
        spec.propPlacement.propType == ScenePropType.BARBELL_BENCH_PRESS_MEDIUM_GRIP ||
        spec.propPlacement.propType == ScenePropType.BARBELL_INCLINE_BENCH_PRESS_MEDIUM_GRIP ||
        spec.propPlacement.propType == ScenePropType.CLOSE_GRIP_BARBELL_BENCH_PRESS ||
        spec.propPlacement.propType == ScenePropType.BARBELL_HIP_THRUST ||
        spec.propPlacement.propType == ScenePropType.BARBELL_GLUTE_BRIDGE ||
        spec.propPlacement.propType == ScenePropType.LEG_PRESS ||
        spec.propPlacement.propType == ScenePropType.LEG_EXTENSIONS
    -> Form3DFraming(scale = 1.0f, shiftY = 0f)
    spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_TRICEPS_PUSHDOWN ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_TRICEPS_ROPE ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_TRICEPS_VBAR ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_REVERSE_TRICEPS_PUSHDOWN ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_ONE_ARM_TRICEP_EXT ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE ||
        spec.propPlacement.propType == ScenePropType.CABLE_COLUMN_HAMMER_CURLS_ROPE ||
        spec.propPlacement.propType == ScenePropType.DEPTH_JUMP_RIG ||
        spec.propPlacement.propType == ScenePropType.SUSPENDED_RACK ||
        spec.propPlacement.propType == ScenePropType.PARALLEL_DIP_BARS ||
        spec.propPlacement.propType == ScenePropType.DUMBBELL_FLOOR_PRESS ||
        spec.propPlacement.propType == ScenePropType.SIDE_LATERAL_RAISE ||
        spec.propPlacement.propType == ScenePropType.BARBELL_SQUAT ||
        spec.propPlacement.propType == ScenePropType.FRONT_BARBELL_SQUAT ||
        spec.propPlacement.propType == ScenePropType.BARBELL_DEADLIFT ||
        spec.propPlacement.propType == ScenePropType.ROMANIAN_DEADLIFT ||
        spec.propPlacement.propType == ScenePropType.SUMO_DEADLIFT ||
        spec.propPlacement.propType == ScenePropType.BENT_OVER_BARBELL_ROW ||
        spec.propPlacement.propType == ScenePropType.STANDING_MILITARY_PRESS ||
        spec.propPlacement.propType == ScenePropType.BARBELL_SHRUG
    -> Form3DFraming(scale = 1.12f, shiftY = 0f)
    else -> Form3DFraming(scale = 1.32f, shiftY = 0f)
}

internal fun primaryPropAssetPath(propType: ScenePropType): String? = when (propType) {
    ScenePropType.PLYO_BOX -> "${ASSET_PREFIX}models/plyo_box.glb"
    ScenePropType.UPRIGHT_DUMBBELL -> "${ASSET_PREFIX}models/upright_dumbbell.glb"
    ScenePropType.OLYMPIC_FLAT_BENCH -> OLYMPIC_FLAT_BENCH_ASSET_PATH
    ScenePropType.EXERCISE_BALL -> "${ASSET_PREFIX}models/exercise_ball.glb"
    ScenePropType.KETTLEBELL -> "${ASSET_PREFIX}equipment/kettlebells.glbz"
    ScenePropType.DEPTH_JUMP_RIG -> "${ASSET_PREFIX}models/depth_jump_rig.glb"
    ScenePropType.SUSPENDED_RACK -> "${ASSET_PREFIX}models/suspension_straps.glb"
    ScenePropType.WALL_PULL_UP_BAR_WITH_BAND -> "${ASSET_PREFIX}models/pullup_assist_band.glb"
    ScenePropType.WALL_PULL_UP_BAR_WITH_V_BAR -> "${ASSET_PREFIX}models/v_bar_handle.glb"
    ScenePropType.WALL_PULL_UP_BAR_WITH_DIP_BELT -> "${ASSET_PREFIX}models/weighted_dip_belt.glb"
    ScenePropType.CABLE_COLUMN_TRICEPS_PUSHDOWN -> "${ASSET_PREFIX}models/cable_triceps_pushdown_rig.glbz"
    ScenePropType.CABLE_COLUMN_TRICEPS_ROPE -> "${ASSET_PREFIX}models/cable_triceps_rope_rig.glbz"
    ScenePropType.CABLE_COLUMN_TRICEPS_VBAR -> "${ASSET_PREFIX}models/cable_triceps_vbar_rig.glbz"
    ScenePropType.CABLE_COLUMN_REVERSE_TRICEPS_PUSHDOWN -> "${ASSET_PREFIX}models/cable_reverse_triceps_pushdown_rig.glbz"
    ScenePropType.CABLE_COLUMN_ONE_ARM_TRICEP_EXT -> "${ASSET_PREFIX}models/cable_one_arm_tricep_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS -> "${ASSET_PREFIX}models/cable_rope_overhead_triceps_rig.glbz"
    ScenePropType.CABLE_COLUMN_KNEELING_TRICEPS_EXT -> "${ASSET_PREFIX}models/cable_kneeling_triceps_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT -> "${ASSET_PREFIX}models/cable_incline_triceps_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_LYING_TRICEPS_EXT -> "${ASSET_PREFIX}models/cable_lying_triceps_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_LOW_TRICEPS_EXT -> "${ASSET_PREFIX}models/cable_low_triceps_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT -> "${ASSET_PREFIX}models/cable_standing_low_one_arm_triceps_ext_rig.glbz"
    ScenePropType.CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE -> "${ASSET_PREFIX}models/cable_triceps_overhead_rope_rig.glbz"
    ScenePropType.CABLE_COLUMN_HAMMER_CURLS_ROPE -> "${ASSET_PREFIX}models/cable_hammer_curls_rope_rig.glbz"
    ScenePropType.CABLE_COLUMN_PREACHER_CURL -> "${ASSET_PREFIX}models/cable_preacher_curl_rig.glbz"
    ScenePropType.CABLE_CROSSOVER_HIGH_CURLS -> "${ASSET_PREFIX}models/cable_high_curls_rig.glbz"
    ScenePropType.CABLE_COLUMN_LYING_CURL -> "${ASSET_PREFIX}models/cable_lying_curl_rig.glbz"
    ScenePropType.DUMBBELL_SQUAT -> "${ASSET_PREFIX}models/dumbbell_squat_rig.glbz"
    ScenePropType.INVERTED_ROW_BAR -> "${ASSET_PREFIX}models/inverted_row_bar.glbz"
    ScenePropType.DUMBBELL_SQUAT_TO_A_BENCH -> "${ASSET_PREFIX}models/dumbbell_squat_to_a_bench_rig.glbz"
    ScenePropType.PLIE_DUMBBELL_SQUAT -> "${ASSET_PREFIX}models/plie_dumbbell_squat_rig.glbz"
    ScenePropType.SPLIT_SQUAT_WITH_DUMBBELLS -> "${ASSET_PREFIX}models/split_squat_with_dumbbells_rig.glbz"
    ScenePropType.DUMBBELL_LUNGES -> "${ASSET_PREFIX}models/dumbbell_lunges_rig.glbz"
    ScenePropType.DUMBBELL_REAR_LUNGE -> "${ASSET_PREFIX}models/dumbbell_rear_lunge_rig.glbz"
    ScenePropType.DUMBBELL_STEP_UPS -> "${ASSET_PREFIX}models/dumbbell_step_ups_rig.glbz"
    ScenePropType.STANDING_DUMBBELL_CALF_RAISE -> "${ASSET_PREFIX}models/standing_dumbbell_calf_raise_rig.glbz"
    ScenePropType.CALF_RAISE_ON_A_DUMBBELL -> "${ASSET_PREFIX}models/calf_raise_on_a_dumbbell_rig.glbz"
    ScenePropType.DUMBBELL_SEATED_ONE_LEG_CALF_RAISE -> "${ASSET_PREFIX}models/dumbbell_seated_one_leg_calf_raise_rig.glbz"
    ScenePropType.DONKEY_CALF_RAISES -> "${ASSET_PREFIX}models/donkey_calf_raises_rig.glbz"
    ScenePropType.FLAT_BENCH_LYING_LEG_RAISE -> "${ASSET_PREFIX}models/flat_bench_lying_leg_raise_rig.glbz"
    ScenePropType.DUMBBELL_SIDE_BEND -> "${ASSET_PREFIX}models/dumbbell_side_bend_rig.glbz"
    ScenePropType.PARALLEL_DIP_BARS -> "${ASSET_PREFIX}models/parallel_dip_bars.glbz"
    ScenePropType.DUMBBELL_BENCH_PRESS -> "${ASSET_PREFIX}models/dumbbell_bench_press_rig.glbz"
    ScenePropType.DUMBBELL_FLOOR_PRESS -> "${ASSET_PREFIX}models/dumbbell_floor_press_rig.glbz"
    ScenePropType.DUMBBELL_FLYES -> "${ASSET_PREFIX}models/dumbbell_flyes_rig.glbz"
    ScenePropType.INCLINE_DUMBBELL_PRESS -> "${ASSET_PREFIX}models/incline_dumbbell_press_rig.glbz"
    ScenePropType.ONE_ARM_DUMBBELL_ROW -> "${ASSET_PREFIX}models/one_arm_dumbbell_row_rig.glbz"
    ScenePropType.BENT_OVER_TWO_DUMBBELL_ROW -> "${ASSET_PREFIX}models/bent_over_two_dumbbell_row_rig.glbz"
    ScenePropType.STIFF_LEGGED_DUMBBELL_DEADLIFT -> "${ASSET_PREFIX}models/stiff_legged_dumbbell_deadlift_rig.glbz"
    ScenePropType.DUMBBELL_SHRUG -> "${ASSET_PREFIX}models/dumbbell_shrug_rig.glbz"
    ScenePropType.DUMBBELL_SHOULDER_PRESS -> "${ASSET_PREFIX}models/dumbbell_shoulder_press_rig.glbz"
    ScenePropType.STANDING_DUMBBELL_PRESS -> "${ASSET_PREFIX}models/standing_dumbbell_press_rig.glbz"
    ScenePropType.ARNOLD_DUMBBELL_PRESS -> "${ASSET_PREFIX}models/arnold_dumbbell_press_rig.glbz"
    ScenePropType.SIDE_LATERAL_RAISE -> "${ASSET_PREFIX}models/side_lateral_raise_rig.glbz"
    ScenePropType.FRONT_DUMBBELL_RAISE -> "${ASSET_PREFIX}models/front_dumbbell_raise_rig.glbz"
    ScenePropType.REVERSE_FLYES -> "${ASSET_PREFIX}models/reverse_flyes_rig.glbz"
    ScenePropType.DUMBBELL_BICEP_CURL -> "${ASSET_PREFIX}models/dumbbell_bicep_curl_rig.glbz"
    ScenePropType.DUMBBELL_ALTERNATE_BICEP_CURL -> "${ASSET_PREFIX}models/dumbbell_alternate_bicep_curl_rig.glbz"
    ScenePropType.HAMMER_CURLS -> "${ASSET_PREFIX}models/hammer_curls_rig.glbz"
    ScenePropType.CONCENTRATION_CURLS -> "${ASSET_PREFIX}models/concentration_curls_rig.glbz"
    ScenePropType.STANDING_DUMBBELL_TRICEPS_EXTENSION -> "${ASSET_PREFIX}models/standing_dumbbell_triceps_extension_rig.glbz"
    ScenePropType.TRICEP_DUMBBELL_KICKBACK -> "${ASSET_PREFIX}models/tricep_dumbbell_kickback_rig.glbz"
    ScenePropType.LYING_DUMBBELL_TRICEP_EXTENSION -> "${ASSET_PREFIX}models/lying_dumbbell_tricep_extension_rig.glbz"
    ScenePropType.BARBELL_BENCH_PRESS_MEDIUM_GRIP -> "${ASSET_PREFIX}models/barbell_bench_press_medium_grip_rig.glbz"
    ScenePropType.BARBELL_INCLINE_BENCH_PRESS_MEDIUM_GRIP -> "${ASSET_PREFIX}models/barbell_incline_bench_press_medium_grip_rig.glbz"
    ScenePropType.CLOSE_GRIP_BARBELL_BENCH_PRESS -> "${ASSET_PREFIX}models/close_grip_barbell_bench_press_rig.glbz"
    ScenePropType.BARBELL_SQUAT -> "${ASSET_PREFIX}models/barbell_squat_rig.glbz"
    ScenePropType.FRONT_BARBELL_SQUAT -> "${ASSET_PREFIX}models/front_barbell_squat_rig.glbz"
    ScenePropType.BARBELL_DEADLIFT -> "${ASSET_PREFIX}models/barbell_deadlift_rig.glbz"
    ScenePropType.ROMANIAN_DEADLIFT -> "${ASSET_PREFIX}models/romanian_deadlift_rig.glbz"
    ScenePropType.SUMO_DEADLIFT -> "${ASSET_PREFIX}models/sumo_deadlift_rig.glbz"
    ScenePropType.BENT_OVER_BARBELL_ROW -> "${ASSET_PREFIX}models/bent_over_barbell_row_rig.glbz"
    ScenePropType.STANDING_MILITARY_PRESS -> "${ASSET_PREFIX}models/standing_military_press_rig.glbz"
    ScenePropType.BARBELL_HIP_THRUST -> "${ASSET_PREFIX}models/barbell_hip_thrust_rig.glbz"
    ScenePropType.BARBELL_GLUTE_BRIDGE -> "${ASSET_PREFIX}models/barbell_glute_bridge_rig.glbz"
    ScenePropType.BARBELL_SHRUG -> "${ASSET_PREFIX}models/barbell_shrug_rig.glbz"
    ScenePropType.LEG_PRESS -> "${ASSET_PREFIX}models/leg_press_rig.glbz"
    ScenePropType.LEG_EXTENSIONS -> "${ASSET_PREFIX}models/leg_extensions_rig.glbz"
    ScenePropType.NONE,
    ScenePropType.WALL_PULL_UP_BAR,
    -> null
}

internal fun secondaryPropAssetPath(propType: ScenePropType): String? = when (propType) {
    ScenePropType.CABLE_COLUMN_LYING_CURL -> CABLE_COLUMN_BASE_ASSET_PATH
    ScenePropType.CABLE_CROSSOVER_HIGH_CURLS -> CABLE_CROSSOVER_BASE_ASSET_PATH
    ScenePropType.BARBELL_BENCH_PRESS_MEDIUM_GRIP,
    ScenePropType.CLOSE_GRIP_BARBELL_BENCH_PRESS,
    -> OLYMPIC_FLAT_BENCH_ASSET_PATH
    ScenePropType.BARBELL_INCLINE_BENCH_PRESS_MEDIUM_GRIP -> OLYMPIC_INCLINE_BENCH_ASSET_PATH
    else -> null
}

internal fun tertiaryPropAssetPath(propType: ScenePropType): String? = when (propType) {
    ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT,
    ScenePropType.INCLINE_DUMBBELL_PRESS,
    ScenePropType.REVERSE_FLYES,
    -> ADJUSTABLE_BENCH_ASSET_PATH
    ScenePropType.DUMBBELL_SHOULDER_PRESS,
    ScenePropType.ARNOLD_DUMBBELL_PRESS,
    -> MILITARY_BENCH_ASSET_PATH
    ScenePropType.CABLE_COLUMN_PREACHER_CURL -> PREACHER_CURL_BENCH_ASSET_PATH
    else -> null
}

private class Form3DSceneHolder(
    val materialProvider: UbershaderProvider,
    val assetLoader: AssetLoader,
    val resourceLoader: ResourceLoader,
) {
    var keyLightEntity: Int = 0
    var fillLightEntity: Int = 0
    var rimLightEntity: Int = 0
    var currentIndirectLight: IndirectLight? = null
    var currentSkybox: Skybox? = null
    var currentColorGrading: ColorGrading? = null

    var activeBarPath: String? = null
    var activeBarAsset: FilamentAsset? = null

    var activePrimaryPath: String? = null
    var activePrimaryAsset: FilamentAsset? = null

    var activeSecondaryPath: String? = null
    var activeSecondaryAsset: FilamentAsset? = null

    var activeTertiaryPath: String? = null
    var activeTertiaryAsset: FilamentAsset? = null

    var stopChoreographer: (() -> Unit)? = null
    val isDisposed: AtomicBoolean = AtomicBoolean(false)
}

private class Form3DTurntableState {
    var baseCharMatrix: FloatArray? = null
    var baseRoomMatrix: FloatArray? = null
    var isWallBarWorkout: Boolean = false
    var propPlacement: ScenePropPlacement = ScenePropPlacement()
    var baseYawRadians: Float = -0.78f
    var yawRadians: Float = -0.78f
    var framingScale: Float = 1.32f
    var framingShiftY: Float = -0.04f
    var downX: Float = 0f
    var downY: Float = 0f
    var lastTouchX: Float = 0f
    var dragLockedHorizontal: Boolean? = null
    var activePointerId: Int = MotionEvent.INVALID_POINTER_ID
}

private fun multiplyMat4(a: FloatArray, b: FloatArray): FloatArray {
    val out = FloatArray(16)
    for (col in 0 until 4) {
        for (row in 0 until 4) {
            var sum = 0f
            for (k in 0 until 4) {
                sum += a[k * 4 + row] * b[col * 4 + k]
            }
            out[col * 4 + row] = sum
        }
    }
    return out
}

private fun translationMat4(tx: Float, ty: Float, tz: Float): FloatArray = floatArrayOf(
    1f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f,
    0f, 0f, 1f, 0f,
    tx, ty, tz, 1f,
)

private fun rotationYMat4(rad: Float): FloatArray {
    val c = cos(rad)
    val s = sin(rad)
    return floatArrayOf(
        c, 0f, -s, 0f,
        0f, 1f, 0f, 0f,
        s, 0f, c, 0f,
        0f, 0f, 0f, 1f,
    )
}

private fun scaleMat4(s: Float): FloatArray = floatArrayOf(
    s, 0f, 0f, 0f,
    0f, s, 0f, 0f,
    0f, 0f, s, 0f,
    0f, 0f, 0f, 1f,
)

private fun computeBaseFloorMatrix(
    modelViewer: ModelViewer,
    baseCharMatrix: FloatArray?,
): FloatArray? {
    val charAsset = modelViewer.asset ?: return null
    if (baseCharMatrix == null) return null
    val box = charAsset.boundingBox
    val center = box.center
    val half = box.halfExtent
    val lx = center[0]
    val ly = center[1] - half[1]
    val lz = center[2]
    val floorY = baseCharMatrix[1] * lx + baseCharMatrix[5] * ly + baseCharMatrix[9] * lz + baseCharMatrix[13]
    return translationMat4(0f, floorY - STUDIO_MAT_TOP_HEIGHT, 0f)
}

private fun computeAutoCenterShiftY(
    modelViewer: ModelViewer,
    holder: Form3DSceneHolder,
    animationIndex: Int,
): Float = runCatching {
    if (holder.isDisposed.get()) return 0f
    val charAsset = modelViewer.asset ?: return 0f
    val animator = modelViewer.animator
    val tm = modelViewer.engine.transformManager
    val rm = modelViewer.engine.renderableManager

    val animCount = animator?.animationCount ?: 0
    val safeIdx = if (animCount > 0) animationIndex.coerceIn(0, animCount - 1) else -1
    val duration = if (safeIdx >= 0) animator!!.getAnimationDuration(safeIdx) else 0f
    val sampleTimes = if (safeIdx >= 0 && duration > 0.05f) {
        floatArrayOf(0f, duration * 0.25f, duration * 0.5f, duration * 0.75f)
    } else {
        floatArrayOf(0f)
    }

    var minY = Float.POSITIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY
    val mat = FloatArray(16)

    for (t in sampleTimes) {
        if (safeIdx >= 0) {
            animator!!.applyAnimation(safeIdx, t)
            animator.updateBoneMatrices()
        }
        charAsset.entities.forEach { entity ->
            if (entity == charAsset.root) return@forEach
            if (rm.getInstance(entity) != 0) return@forEach
            val inst = tm.getInstance(entity)
            if (inst != 0) {
                tm.getWorldTransform(inst, mat)
                val y = mat[13]
                if (y.isFinite()) {
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
    }

    if (safeIdx >= 0) {
        animator!!.applyAnimation(safeIdx, 0f)
        animator.updateBoneMatrices()
    }

    val activeProps = listOfNotNull(
        holder.activeBarAsset,
        holder.activePrimaryAsset,
        holder.activeSecondaryAsset,
        holder.activeTertiaryAsset,
    )
    activeProps.forEach { prop ->
        val rootInst = tm.getInstance(prop.root)
        if (rootInst != 0) {
            tm.getWorldTransform(rootInst, mat)
            val box = prop.boundingBox
            val c = box.center
            val h = box.halfExtent
            val yLow = c[1] - h[1]
            val yHigh = c[1] + h[1]
            val wy1 = mat[1] * c[0] + mat[5] * yLow + mat[9] * c[2] + mat[13]
            val wy2 = mat[1] * c[0] + mat[5] * yHigh + mat[9] * c[2] + mat[13]
            if (wy1.isFinite()) {
                if (wy1 < minY) minY = wy1
                if (wy1 > maxY) maxY = wy1
            }
            if (wy2.isFinite()) {
                if (wy2 < minY) minY = wy2
                if (wy2 > maxY) maxY = wy2
            }
        }
    }

    if (!minY.isFinite() || !maxY.isFinite() || maxY <= minY) return 0f
    val midY = (minY + maxY) * 0.5f
    (-midY).coerceIn(-0.55f, 0.65f)
}.getOrDefault(0f)

private fun applySceneTransforms(
    modelViewer: ModelViewer,
    turntable: Form3DTurntableState,
    holder: Form3DSceneHolder,
) {
    if (holder.isDisposed.get()) return
    val charAsset = modelViewer.asset ?: return
    val baseChar = turntable.baseCharMatrix ?: return
    val baseFloor = turntable.baseRoomMatrix

    runCatching {
        val tm = modelViewer.engine.transformManager
        val charRootInst = tm.getInstance(charAsset.root)
        val rotY = rotationYMat4(turntable.yawRadians)
        val framingMat = multiplyMat4(
            translationMat4(0f, turntable.framingShiftY, 0f),
            scaleMat4(turntable.framingScale),
        )

        if (turntable.isWallBarWorkout) {
            val toOrigin = translationMat4(0f, 0f, -SINGLE_BAR_PIVOT_Z)
            val toFrame = translationMat4(0f, SINGLE_BAR_SHIFT_Y, SINGLE_BAR_FRAME_Z)
            val sceneMat = multiplyMat4(framingMat, multiplyMat4(toFrame, multiplyMat4(rotY, toOrigin)))

            if (charRootInst != 0) {
                tm.setTransform(charRootInst, multiplyMat4(sceneMat, baseChar))
            }
            if (baseFloor != null) {
                val roomMat = multiplyMat4(sceneMat, baseFloor)
                holder.activeBarAsset?.let { bar ->
                    val barRootInst = tm.getInstance(bar.root)
                    if (barRootInst != 0) tm.setTransform(barRootInst, roomMat)
                }
                holder.activePrimaryAsset?.let { prop ->
                    val propRootInst = tm.getInstance(prop.root)
                    if (propRootInst != 0) tm.setTransform(propRootInst, roomMat)
                }
            }
        } else {
            val pivotZ = when (turntable.propPlacement.propType) {
                ScenePropType.CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS -> OVERHEAD_CABLE_PIVOT_Z
                ScenePropType.CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT -> STANDING_LOW_ONE_ARM_PIVOT_Z
                ScenePropType.CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE -> TRICEPS_OH_ROPE_PIVOT_Z
                ScenePropType.CABLE_COLUMN_HAMMER_CURLS_ROPE -> HAMMER_CURL_ROPE_PIVOT_Z
                ScenePropType.CABLE_COLUMN_PREACHER_CURL -> PREACHER_CURL_PIVOT_Z
                ScenePropType.CABLE_COLUMN_LYING_CURL -> LYING_CURL_PIVOT_Z
                ScenePropType.CABLE_COLUMN_KNEELING_TRICEPS_EXT -> KNEELING_CABLE_PIVOT_Z
                ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT -> INCLINE_CABLE_PIVOT_Z
                ScenePropType.CABLE_COLUMN_LYING_TRICEPS_EXT,
                ScenePropType.CABLE_COLUMN_LOW_TRICEPS_EXT,
                -> LYING_CABLE_PIVOT_Z
                else -> 0f
            }
            val pivotMat = if (pivotZ != 0f) {
                multiplyMat4(rotY, translationMat4(0f, 0f, pivotZ))
            } else {
                rotY
            }
            val frameMat = when (turntable.propPlacement.propType) {
                ScenePropType.CABLE_COLUMN_ROPE_OVERHEAD_TRICEPS ->
                    translationMat4(0f, OVERHEAD_CABLE_SHIFT_Y, OVERHEAD_CABLE_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_STANDING_LOW_ONE_ARM_TRICEPS_EXT ->
                    translationMat4(0f, STANDING_LOW_ONE_ARM_SHIFT_Y, STANDING_LOW_ONE_ARM_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_TRICEPS_OVERHEAD_ROPE ->
                    translationMat4(0f, TRICEPS_OH_ROPE_SHIFT_Y, TRICEPS_OH_ROPE_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_HAMMER_CURLS_ROPE ->
                    translationMat4(0f, HAMMER_CURL_ROPE_SHIFT_Y, HAMMER_CURL_ROPE_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_PREACHER_CURL ->
                    translationMat4(0f, PREACHER_CURL_SHIFT_Y, PREACHER_CURL_SHIFT_Z)
                ScenePropType.CABLE_CROSSOVER_HIGH_CURLS ->
                    translationMat4(0f, HIGH_CABLE_CURLS_SHIFT_Y, HIGH_CABLE_CURLS_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_LYING_CURL ->
                    translationMat4(0f, LYING_CURL_SHIFT_Y, LYING_CURL_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_KNEELING_TRICEPS_EXT ->
                    translationMat4(0f, KNEELING_CABLE_SHIFT_Y, KNEELING_CABLE_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT ->
                    translationMat4(0f, INCLINE_CABLE_SHIFT_Y, INCLINE_CABLE_SHIFT_Z)
                ScenePropType.CABLE_COLUMN_LYING_TRICEPS_EXT,
                ScenePropType.CABLE_COLUMN_LOW_TRICEPS_EXT,
                -> translationMat4(0f, LYING_CABLE_SHIFT_Y, LYING_CABLE_SHIFT_Z)
                else -> null
            }

            if (charRootInst != 0) {
                val charWorld = multiplyMat4(pivotMat, baseChar)
                val charFramed = if (frameMat != null) multiplyMat4(frameMat, charWorld) else charWorld
                tm.setTransform(charRootInst, multiplyMat4(framingMat, charFramed))
            }
            if (baseFloor != null) {
                val roomWorld = if (frameMat != null) multiplyMat4(frameMat, baseFloor) else baseFloor
                holder.activeBarAsset?.let { bar ->
                    val barRootInst = tm.getInstance(bar.root)
                    if (barRootInst != 0) tm.setTransform(barRootInst, multiplyMat4(framingMat, roomWorld))
                }
                holder.activePrimaryAsset?.let { prop ->
                    val propRootInst = tm.getInstance(prop.root)
                    if (propRootInst != 0) {
                        val placement = turntable.propPlacement
                        val propLocal = multiplyMat4(
                            translationMat4(
                                placement.offsetX,
                                STUDIO_MAT_TOP_HEIGHT + placement.offsetY,
                                placement.offsetZ,
                            ),
                            multiplyMat4(
                                rotationYMat4(placement.yawRadians),
                                scaleMat4(placement.scale),
                            ),
                        )
                        val propRotated = multiplyMat4(pivotMat, multiplyMat4(baseFloor, propLocal))
                        val propMat = if (frameMat != null) multiplyMat4(frameMat, propRotated) else propRotated
                        tm.setTransform(propRootInst, multiplyMat4(framingMat, propMat))

                        holder.activeSecondaryAsset?.let { secProp ->
                            val secRootInst = tm.getInstance(secProp.root)
                            if (secRootInst != 0) {
                                val secMat = when (placement.propType) {
                                    ScenePropType.CABLE_COLUMN_LYING_CURL ->
                                        multiplyMat4(propMat, translationMat4(0f, -STUDIO_MAT_TOP_HEIGHT / placement.scale, 0f))
                                    else -> propMat
                                }
                                tm.setTransform(secRootInst, multiplyMat4(framingMat, secMat))
                            }
                        }
                        holder.activeTertiaryAsset?.let { tertProp ->
                            val tertRootInst = tm.getInstance(tertProp.root)
                            if (tertRootInst != 0) {
                                val tertMat = when (placement.propType) {
                                    ScenePropType.CABLE_COLUMN_INCLINE_TRICEPS_EXT ->
                                        multiplyMat4(propMat, translationMat4(0f, 0f, INCLINE_BENCH_OFFSET_Z_METERS))
                                    ScenePropType.CABLE_COLUMN_PREACHER_CURL ->
                                        multiplyMat4(
                                            propMat,
                                            multiplyMat4(
                                                translationMat4(0f, 0f, PREACHER_BENCH_OFFSET_Z_METERS),
                                                multiplyMat4(
                                                    rotationYMat4(PI.toFloat()),
                                                    scaleMat4(PREACHER_BENCH_SCALE),
                                                ),
                                            ),
                                        )
                                    else -> propMat
                                }
                                tm.setTransform(tertRootInst, multiplyMat4(framingMat, tertMat))
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun readGlbBuffer(context: Context, assetPath: String): ByteBuffer? = withContext(Dispatchers.IO) {
    runCatching {
        val rawBytes = context.assets.open(assetPath).use { it.readBytes() }
        val isGzipped = rawBytes.size >= 2 &&
            rawBytes[0] == 0x1f.toByte() &&
            rawBytes[1] == 0x8b.toByte()
        val bytes = if (isGzipped) {
            GZIPInputStream(rawBytes.inputStream()).use { it.readBytes() }
        } else {
            rawBytes
        }
        ByteBuffer.allocateDirect(bytes.size).apply {
            order(ByteOrder.nativeOrder())
            put(bytes)
            rewind()
        }
    }.getOrNull()
}

private fun destroyPropAsset(modelViewer: ModelViewer, holder: Form3DSceneHolder, asset: FilamentAsset?) {
    if (asset == null || holder.isDisposed.get()) return
    runCatching { modelViewer.scene.removeEntities(asset.entities) }
    runCatching { modelViewer.engine.flushAndWait() }
    runCatching { holder.assetLoader.destroyAsset(asset) }
}

private fun destroyPropAssetUnflushed(modelViewer: ModelViewer, holder: Form3DSceneHolder, asset: FilamentAsset?) {
    if (asset == null) return
    runCatching { modelViewer.scene.removeEntities(asset.entities) }
    runCatching { holder.assetLoader.destroyAsset(asset) }
}

private fun createPropAsset(
    modelViewer: ModelViewer,
    holder: Form3DSceneHolder,
    buffer: ByteBuffer,
    castShadows: Boolean = true,
): FilamentAsset? {
    if (holder.isDisposed.get()) return null
    return runCatching {
        holder.assetLoader.createAsset(buffer)?.also { loaded ->
            holder.resourceLoader.loadResources(loaded)
            loaded.releaseSourceData()
            val rm = modelViewer.engine.renderableManager
            loaded.entities.forEach { entity ->
                val inst = rm.getInstance(entity)
                if (inst != 0) {
                    rm.setCastShadows(inst, castShadows)
                    rm.setReceiveShadows(inst, true)
                }
            }
            modelViewer.scene.addEntities(loaded.entities)
        }
    }.getOrNull()
}

internal fun srgbChannelToLinear(c: Float): Float {
    val clamped = c.coerceIn(0f, 1f)
    return if (clamped <= 0.04045f) {
        clamped / 12.92f
    } else {
        ((clamped + 0.055f) / 1.055f).pow(2.4f)
    }
}

internal fun inverseFilmicToneMapChannel(linearOut: Float): Float {
    if (linearOut <= 0f) return 0f
    val y = linearOut.coerceAtMost(0.9995f).toDouble()
    val disc = (0.0009 + 1.3702 * y - 1.0127 * y * y).coerceAtLeast(0.0)
    return ((0.03 - 0.59 * y - sqrt(disc)) / (-5.02 + 4.86 * y)).toFloat().coerceAtLeast(0f)
}

internal fun skyboxColorForSrgbBackground(color: Color): FloatArray = floatArrayOf(
    inverseFilmicToneMapChannel(srgbChannelToLinear(color.red)),
    inverseFilmicToneMapChannel(srgbChannelToLinear(color.green)),
    inverseFilmicToneMapChannel(srgbChannelToLinear(color.blue)),
    1.0f,
)

private fun applyLightingToScene(
    modelViewer: ModelViewer,
    holder: Form3DSceneHolder,
    isDark: Boolean,
    backgroundColor: Color,
) {
    if (holder.isDisposed.get()) return
    val engine = modelViewer.engine
    holder.currentSkybox?.let { prev ->
        modelViewer.scene.skybox = null
        runCatching { engine.destroySkybox(prev) }
        holder.currentSkybox = null
    }
    val skyRgba = skyboxColorForSrgbBackground(backgroundColor)
    holder.currentSkybox = Skybox.Builder()
        .color(skyRgba[0], skyRgba[1], skyRgba[2], 1.0f)
        .build(engine)
    modelViewer.scene.skybox = holder.currentSkybox
    modelViewer.renderer.clearOptions = modelViewer.renderer.clearOptions.apply {
        clear = true
        discard = true
        clearColor = floatArrayOf(backgroundColor.red, backgroundColor.green, backgroundColor.blue, 1.0f)
    }

    holder.currentIndirectLight?.let { prev ->
        runCatching { engine.destroyIndirectLight(prev) }
    }
    holder.currentIndirectLight = IndirectLight.Builder()
        .irradiance(1, floatArrayOf(1.0f, 0.99f, 0.97f))
        .intensity(if (isDark) 34_000.0f else 28_000.0f)
        .build(engine)
    modelViewer.scene.indirectLight = holder.currentIndirectLight

    val lm = engine.lightManager
    lm.getInstance(holder.keyLightEntity).takeIf { it != 0 }?.let { inst ->
        lm.setIntensity(inst, if (isDark) 108_000.0f else 94_000.0f)
    }
    lm.getInstance(holder.fillLightEntity).takeIf { it != 0 }?.let { inst ->
        lm.setIntensity(inst, if (isDark) 28_000.0f else 22_000.0f)
    }
    lm.getInstance(holder.rimLightEntity).takeIf { it != 0 }?.let { inst ->
        lm.setIntensity(inst, if (isDark) 48_000.0f else 26_000.0f)
    }
}

private fun applyCharacterMaterialForTheme(
    modelViewer: ModelViewer,
    holder: Form3DSceneHolder,
    isDark: Boolean,
) {
    if (holder.isDisposed.get()) return
    val charAsset = modelViewer.asset ?: return
    val r: Float
    val g: Float
    val b: Float
    val roughness: Float
    if (isDark) {
        // Warm neutral slate-stone midpoint (linear RGB for Filament ACES tone-mapping)
        r = 0.52f
        g = 0.505f
        b = 0.488f
        roughness = 0.66f
    } else {
        // Warm neutral charcoal-stone midpoint (linear RGB for Filament ACES tone-mapping)
        r = 0.24f
        g = 0.232f
        b = 0.222f
        roughness = 0.68f
    }
    charAsset.instance.materialInstances.forEach { mi ->
        runCatching {
            val mat = mi.material
            if (mat.hasParameter("baseColorFactor")) {
                mi.setParameter("baseColorFactor", r, g, b, 1.0f)
            }
            if (mat.hasParameter("roughnessFactor")) {
                mi.setParameter("roughnessFactor", roughness)
            }
            if (mat.hasParameter("metallicFactor")) {
                mi.setParameter("metallicFactor", 0.0f)
            }
        }
    }
}

private fun cleanupCustomResourcesBeforeEngineDestroy(modelViewer: ModelViewer, holder: Form3DSceneHolder) {
    if (!holder.isDisposed.compareAndSet(false, true)) return
    holder.stopChoreographer?.invoke()
    holder.stopChoreographer = null
    runCatching { modelViewer.engine.flushAndWait() }
    destroyPropAssetUnflushed(modelViewer, holder, holder.activePrimaryAsset)
    holder.activePrimaryAsset = null
    holder.activePrimaryPath = null
    destroyPropAssetUnflushed(modelViewer, holder, holder.activeSecondaryAsset)
    holder.activeSecondaryAsset = null
    holder.activeSecondaryPath = null
    destroyPropAssetUnflushed(modelViewer, holder, holder.activeTertiaryAsset)
    holder.activeTertiaryAsset = null
    holder.activeTertiaryPath = null
    destroyPropAssetUnflushed(modelViewer, holder, holder.activeBarAsset)
    holder.activeBarAsset = null
    holder.activeBarPath = null
    runCatching { holder.resourceLoader.asyncCancelLoad() }
    runCatching { holder.resourceLoader.evictResourceData() }
    runCatching { holder.assetLoader.destroy() }
    runCatching { holder.materialProvider.destroyMaterials() }
    runCatching { holder.materialProvider.destroy() }
    runCatching { holder.resourceLoader.destroy() }
    val lightEntities = intArrayOf(holder.keyLightEntity, holder.fillLightEntity, holder.rimLightEntity)
    lightEntities.forEach { entity ->
        if (entity != 0) {
            runCatching { modelViewer.scene.removeEntity(entity) }
            runCatching { modelViewer.engine.destroyEntity(entity) }
            runCatching { EntityManager.get().destroy(entity) }
        }
    }
    holder.keyLightEntity = 0
    holder.fillLightEntity = 0
    holder.rimLightEntity = 0
    holder.currentIndirectLight?.let { prev ->
        runCatching { modelViewer.scene.indirectLight = null }
        runCatching { modelViewer.engine.destroyIndirectLight(prev) }
        holder.currentIndirectLight = null
    }
    holder.currentSkybox?.let { prev ->
        runCatching { modelViewer.scene.skybox = null }
        runCatching { modelViewer.engine.destroySkybox(prev) }
        holder.currentSkybox = null
    }
    holder.currentColorGrading?.let { prev ->
        runCatching { modelViewer.view.colorGrading = null }
        runCatching { modelViewer.engine.destroyColorGrading(prev) }
        holder.currentColorGrading = null
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun ZyqonForm3DViewer(
    spec: Form3DExerciseSpec,
    isPlaying: Boolean,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
) {
    ZyqonFilamentInit.ensureInitialized()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val backgroundColor = MaterialTheme.colorScheme.background
    val isDark = backgroundColor.luminance() < 0.05f

    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }

    val dirtyFrame = remember { AtomicBoolean(true) }

    val textureView = remember(context) {
        TextureView(context).apply {
            isOpaque = true
        }
    }

    val cameraManipulator = remember {
        Manipulator.Builder()
            .viewport(1, 1)
            .targetPosition(0f, -0.14f, 0f)
            .orbitHomePosition(0f, 0.54f, 4.35f)
            .zoomSpeed(0.0f)
            .panning(false)
            .build(Manipulator.Mode.ORBIT)
    }

    val modelViewerAndHolder = remember(textureView, cameraManipulator) {
        var viewerRef: ModelViewer? = null
        var holderRef: Form3DSceneHolder? = null
        // Register before ModelViewer(...) so FIFO detach order cleans up custom resources before Engine.destroy().
        textureView.addOnAttachStateChangeListener(
            object : android.view.View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: android.view.View) = Unit

                override fun onViewDetachedFromWindow(v: android.view.View) {
                    val viewer = viewerRef
                    val holder = holderRef
                    if (viewer != null && holder != null) {
                        cleanupCustomResourcesBeforeEngineDestroy(viewer, holder)
                    }
                }
            },
        )
        val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK).apply {
            isOpaque = true
        }
        val viewer = ModelViewer(
            textureView = textureView,
            uiHelper = uiHelper,
            manipulator = cameraManipulator,
        ).apply {
            view.blendMode = View.BlendMode.OPAQUE
            view.antiAliasing = View.AntiAliasing.FXAA
            view.dithering = View.Dithering.NONE
            view.dynamicResolutionOptions = View.DynamicResolutionOptions().apply {
                enabled = false
            }
            renderer.clearOptions = renderer.clearOptions.apply {
                clear = true
                discard = true
                clearColor = floatArrayOf(backgroundColor.red, backgroundColor.green, backgroundColor.blue, 1.0f)
            }
        }
        val engine = viewer.engine
        val colorGrading = ColorGrading.Builder()
            .toneMapper(ToneMapper.Filmic())
            .quality(ColorGrading.QualityLevel.ULTRA)
            .build(engine)
        viewer.view.colorGrading = colorGrading
        val materialProvider = UbershaderProvider(engine)
        val assetLoader = AssetLoader(engine, materialProvider, EntityManager.get())
        val resourceLoader = ResourceLoader(engine)

        val holder = Form3DSceneHolder(materialProvider, assetLoader, resourceLoader).apply {
            currentColorGrading = colorGrading
            keyLightEntity = EntityManager.get().create()
            val shadowOptions = LightManager.ShadowOptions().apply {
                mapSize = 512
                shadowCascades = 1
                constantBias = 0.002f
                normalBias = 0.6f
            }
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(1.0f, 0.96f, 0.92f)
                .intensity(94_000.0f)
                .direction(-0.28f, -0.84f, -0.46f)
                .castShadows(true)
                .shadowOptions(shadowOptions)
                .build(engine, keyLightEntity)
            viewer.scene.addEntity(keyLightEntity)

            fillLightEntity = EntityManager.get().create()
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(0.98f, 0.97f, 0.96f)
                .intensity(22_000.0f)
                .direction(0.42f, -0.25f, -0.87f)
                .castShadows(false)
                .build(engine, fillLightEntity)
            viewer.scene.addEntity(fillLightEntity)

            rimLightEntity = EntityManager.get().create()
            LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(1.0f, 0.98f, 0.96f)
                .intensity(26_000.0f)
                .direction(0.25f, -0.30f, 0.92f)
                .castShadows(false)
                .build(engine, rimLightEntity)
            viewer.scene.addEntity(rimLightEntity)
        }
        viewerRef = viewer
        holderRef = holder
        viewer to holder
    }
    val modelViewer = modelViewerAndHolder.first
    val holder = modelViewerAndHolder.second
    val turntable = remember { Form3DTurntableState() }
    var characterLoaded by remember(modelViewer) { mutableStateOf(false) }

    val currentIsDark by rememberUpdatedState(isDark)

    LaunchedEffect(isDark, backgroundColor, characterLoaded, modelViewer) {
        applyLightingToScene(modelViewer, holder, isDark, backgroundColor)
        if (characterLoaded) {
            applyCharacterMaterialForTheme(modelViewer, holder, isDark)
        }
        dirtyFrame.set(true)
    }

    val currentIsPlaying by rememberUpdatedState(isPlaying)
    val currentAnimIndex by rememberUpdatedState(spec.animationIndex)
    var animationStartNanos by remember { mutableLongStateOf(System.nanoTime()) }
    var pausedElapsedNanos by remember { mutableLongStateOf(0L) }
    var wasPlaying by remember { mutableStateOf(isPlaying) }

    LaunchedEffect(isPlaying) {
        val now = System.nanoTime()
        if (isPlaying && !wasPlaying) {
            animationStartNanos = now - pausedElapsedNanos
        } else if (!isPlaying && wasPlaying) {
            pausedElapsedNanos = now - animationStartNanos
        }
        wasPlaying = isPlaying
        dirtyFrame.set(true)
    }

    // Load character model ONCE for the lifetime of this viewer
    LaunchedEffect(modelViewer) {
        if (holder.isDisposed.get() || characterLoaded) return@LaunchedEffect
        isLoading = true
        loadFailed = false
        val buffer = readGlbBuffer(context, ZyqonForm3DCatalog.IDLE_CHARACTER_ASSET_PATH)
        if (holder.isDisposed.get()) return@LaunchedEffect
        if (buffer != null) {
            val ok = runCatching {
                modelViewer.destroyModel()
                modelViewer.loadModelGlb(buffer)
                modelViewer.transformToUnitCube(Float3(0f, 0f, 0f))
                applyCharacterMaterialForTheme(modelViewer, holder, currentIsDark)
                modelViewer.asset?.let { charAsset ->
                    val rm = modelViewer.engine.renderableManager
                    charAsset.entities.forEach { entity ->
                        val inst = rm.getInstance(entity)
                        if (inst != 0) {
                            rm.setCastShadows(inst, true)
                            rm.setReceiveShadows(inst, true)
                        }
                    }
                    val tm = modelViewer.engine.transformManager
                    val charRootInst = tm.getInstance(charAsset.root)
                    if (charRootInst != 0) {
                        val baseMat = FloatArray(16)
                        tm.getTransform(charRootInst, baseMat)
                        turntable.baseCharMatrix = baseMat
                        turntable.baseRoomMatrix = computeBaseFloorMatrix(modelViewer, baseMat)
                    }
                }
                characterLoaded = true
            }.isSuccess
            loadFailed = !ok
            isLoading = false
            animationStartNanos = System.nanoTime()
            pausedElapsedNanos = 0L
            val initialFraming = framingFor(spec)
            turntable.isWallBarWorkout = spec.isWallBarWorkout
            turntable.propPlacement = spec.propPlacement
            turntable.baseYawRadians = spec.initialYawRadians
            turntable.yawRadians = spec.initialYawRadians
            turntable.framingScale = initialFraming.scale
            turntable.framingShiftY = initialFraming.shiftY
            applySceneTransforms(modelViewer, turntable, holder)
            dirtyFrame.set(true)
        } else {
            isLoading = false
            loadFailed = true
        }
    }

    // Swap props on demand and evict previous props immediately to keep GPU RAM minimal
    LaunchedEffect(spec.id, characterLoaded, modelViewer) {
        if (holder.isDisposed.get() || !characterLoaded) return@LaunchedEffect
        animationStartNanos = System.nanoTime()
        pausedElapsedNanos = 0L
        val activeFraming = framingFor(spec)
        turntable.isWallBarWorkout = spec.isWallBarWorkout
        turntable.propPlacement = spec.propPlacement
        turntable.baseYawRadians = spec.initialYawRadians
        turntable.yawRadians = spec.initialYawRadians
        turntable.framingScale = activeFraming.scale
        turntable.framingShiftY = activeFraming.shiftY

        val wantBarPath = if (spec.isWallBarWorkout) PULLUP_BAR_SINGLE_ASSET_PATH else null
        val wantPrimaryPath = primaryPropAssetPath(spec.propPlacement.propType)
        val wantSecondaryPath = secondaryPropAssetPath(spec.propPlacement.propType)
        val wantTertiaryPath = tertiaryPropAssetPath(spec.propPlacement.propType)

        if (holder.activeBarPath != wantBarPath) {
            destroyPropAsset(modelViewer, holder, holder.activeBarAsset)
            holder.activeBarAsset = null
            holder.activeBarPath = wantBarPath
            if (wantBarPath != null) {
                val buf = readGlbBuffer(context, wantBarPath)
                if (holder.isDisposed.get()) return@LaunchedEffect
                if (buf != null) holder.activeBarAsset = createPropAsset(modelViewer, holder, buf)
            }
        }
        if (holder.activePrimaryPath != wantPrimaryPath) {
            destroyPropAsset(modelViewer, holder, holder.activePrimaryAsset)
            holder.activePrimaryAsset = null
            holder.activePrimaryPath = wantPrimaryPath
            if (wantPrimaryPath != null) {
                val buf = readGlbBuffer(context, wantPrimaryPath)
                if (holder.isDisposed.get()) return@LaunchedEffect
                if (buf != null) holder.activePrimaryAsset = createPropAsset(modelViewer, holder, buf)
            }
        }
        if (holder.activeSecondaryPath != wantSecondaryPath) {
            destroyPropAsset(modelViewer, holder, holder.activeSecondaryAsset)
            holder.activeSecondaryAsset = null
            holder.activeSecondaryPath = wantSecondaryPath
            if (wantSecondaryPath != null) {
                val buf = readGlbBuffer(context, wantSecondaryPath)
                if (holder.isDisposed.get()) return@LaunchedEffect
                if (buf != null) holder.activeSecondaryAsset = createPropAsset(modelViewer, holder, buf)
            }
        }
        if (holder.activeTertiaryPath != wantTertiaryPath) {
            destroyPropAsset(modelViewer, holder, holder.activeTertiaryAsset)
            holder.activeTertiaryAsset = null
            holder.activeTertiaryPath = wantTertiaryPath
            if (wantTertiaryPath != null) {
                val buf = readGlbBuffer(context, wantTertiaryPath)
                if (holder.isDisposed.get()) return@LaunchedEffect
                if (buf != null) holder.activeTertiaryAsset = createPropAsset(modelViewer, holder, buf)
            }
        }

        turntable.framingShiftY = 0f
        applySceneTransforms(modelViewer, turntable, holder)
        turntable.framingShiftY = computeAutoCenterShiftY(modelViewer, holder, spec.animationIndex)
        applySceneTransforms(modelViewer, turntable, holder)
        dirtyFrame.set(true)
    }

    // 60 FPS capped Choreographer loop with zero idle rendering when paused
    DisposableEffect(lifecycleOwner, modelViewer) {
        val choreographer = Choreographer.getInstance()
        var lastFrameNanos = 0L

        val frameCallback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (holder.isDisposed.get()) return
                choreographer.postFrameCallback(this)

                val shouldRender = currentIsPlaying || dirtyFrame.get()
                if (!shouldRender) return

                if (currentIsPlaying && lastFrameNanos != 0L && (frameTimeNanos - lastFrameNanos) < FRAME_INTERVAL_60FPS_NANOS) {
                    return
                }
                lastFrameNanos = frameTimeNanos
                dirtyFrame.set(false)

                val elapsedNanos = if (currentIsPlaying) {
                    frameTimeNanos - animationStartNanos
                } else {
                    pausedElapsedNanos
                }
                val elapsedSeconds = (elapsedNanos.coerceAtLeast(0L)) / 1_000_000_000.0f

                runCatching {
                    modelViewer.animator?.let { animator ->
                        val count = animator.animationCount
                        if (count > 0) {
                            val safeIndex = currentAnimIndex.coerceIn(0, count - 1)
                            val duration = animator.getAnimationDuration(safeIndex)
                            val animTime = if (duration > 0f) elapsedSeconds % duration else elapsedSeconds
                            animator.applyAnimation(safeIndex, animTime)
                            animator.updateBoneMatrices()
                        }
                    }
                    holder.activePrimaryAsset?.instance?.animator?.let { propAnimator ->
                        if (propAnimator.animationCount > 0) {
                            val duration = propAnimator.getAnimationDuration(0)
                            val animTime = if (duration > 0f) elapsedSeconds % duration else elapsedSeconds
                            propAnimator.applyAnimation(0, animTime)
                            propAnimator.updateBoneMatrices()
                        }
                    }
                    modelViewer.render(frameTimeNanos)
                }
            }
        }

        holder.stopChoreographer = {
            choreographer.removeFrameCallback(frameCallback)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (!holder.isDisposed.get()) {
                        dirtyFrame.set(true)
                        choreographer.postFrameCallback(frameCallback)
                    }
                }
                Lifecycle.Event.ON_PAUSE -> choreographer.removeFrameCallback(frameCallback)
                Lifecycle.Event.ON_DESTROY -> {
                    choreographer.removeFrameCallback(frameCallback)
                    holder.stopChoreographer = null
                    cleanupCustomResourcesBeforeEngineDestroy(modelViewer, holder)
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            choreographer.postFrameCallback(frameCallback)
        }

        onDispose {
            choreographer.removeFrameCallback(frameCallback)
            lifecycleOwner.lifecycle.removeObserver(observer)
            holder.stopChoreographer = null
            cleanupCustomResourcesBeforeEngineDestroy(modelViewer, holder)
        }
    }

    Box(
        modifier = modifier
            .semantics {
                contentDescription = contentDescriptionText
            },
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = {
                textureView.apply {
                    setOnTouchListener { view, event ->
                        if (holder.isDisposed.get()) return@setOnTouchListener false
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                turntable.activePointerId = event.getPointerId(0)
                                turntable.downX = event.x
                                turntable.downY = event.y
                                turntable.lastTouchX = event.x
                                turntable.dragLockedHorizontal = null
                            }
                            MotionEvent.ACTION_MOVE -> {
                                val idx = event.findPointerIndex(turntable.activePointerId)
                                if (idx >= 0) {
                                    if (turntable.dragLockedHorizontal == false) {
                                        return@setOnTouchListener false
                                    }
                                    val x = event.getX(idx)
                                    val y = event.getY(idx)
                                    if (turntable.dragLockedHorizontal == null) {
                                        val touchSlop = ViewConfiguration.get(view.context).scaledTouchSlop.toFloat()
                                        val totalDx = abs(x - turntable.downX)
                                        val totalDy = abs(y - turntable.downY)
                                        if (totalDx < touchSlop && totalDy < touchSlop) {
                                            return@setOnTouchListener true
                                        }
                                        if (totalDx >= totalDy) {
                                            turntable.dragLockedHorizontal = true
                                            turntable.lastTouchX = x
                                            view.parent?.requestDisallowInterceptTouchEvent(true)
                                        } else {
                                            turntable.dragLockedHorizontal = false
                                            view.parent?.requestDisallowInterceptTouchEvent(false)
                                            return@setOnTouchListener false
                                        }
                                    }
                                    val dx = x - turntable.lastTouchX
                                    turntable.lastTouchX = x
                                    val minYaw = turntable.baseYawRadians - MAX_YAW_OFFSET_RAD
                                    val maxYaw = turntable.baseYawRadians + MAX_YAW_OFFSET_RAD
                                    val nextYaw = (turntable.yawRadians + dx * HORIZONTAL_ROTATE_RAD_PER_PX)
                                        .coerceIn(minYaw, maxYaw)
                                    if (nextYaw != turntable.yawRadians) {
                                        turntable.yawRadians = nextYaw
                                        applySceneTransforms(modelViewer, turntable, holder)
                                        dirtyFrame.set(true)
                                    }
                                }
                            }
                            MotionEvent.ACTION_UP,
                            MotionEvent.ACTION_CANCEL,
                            -> {
                                turntable.activePointerId = MotionEvent.INVALID_POINTER_ID
                                turntable.dragLockedHorizontal = null
                                view.parent?.requestDisallowInterceptTouchEvent(false)
                                if (event.actionMasked == MotionEvent.ACTION_UP) {
                                    view.performClick()
                                }
                            }
                        }
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
            )
        } else if (loadFailed) {
            Text(
                text = "3D preview unavailable",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
