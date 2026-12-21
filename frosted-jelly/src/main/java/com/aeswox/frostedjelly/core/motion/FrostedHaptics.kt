package com.aeswox.frostedjelly.core.motion

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

val LocalFrostedHapticsEnabled = compositionLocalOf { true }

enum class FrostedHapticType {
    None,
    Tap,
    Selection,
    StepperTick,
    ToggleOn,
    ToggleOff,
    PrimaryAction,
    Confirm,
    Reject,
    HeavyCue,
    Milestone,
}

@Immutable
class FrostedHapticController(
    private val view: View,
    private val context: Context,
    private val enabled: Boolean,
) {
    fun perform(
        type: FrostedHapticType,
        force: Boolean = false,
    ) {
        if (type == FrostedHapticType.None || (!enabled && !force)) return

        when (type) {
            FrostedHapticType.None -> Unit
            FrostedHapticType.Tap -> performViewHaptic(HapticFeedbackConstants.CONTEXT_CLICK)
            FrostedHapticType.Selection -> performViewHaptic(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.SEGMENT_TICK
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                },
            )
            FrostedHapticType.StepperTick -> performViewHaptic(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                },
            )
            FrostedHapticType.ToggleOn -> performViewHaptic(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.TOGGLE_ON
                } else {
                    HapticFeedbackConstants.CONTEXT_CLICK
                },
            )
            FrostedHapticType.ToggleOff -> performViewHaptic(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.TOGGLE_OFF
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                },
            )
            FrostedHapticType.PrimaryAction -> performViewHaptic(HapticFeedbackConstants.VIRTUAL_KEY)
            FrostedHapticType.Confirm -> performRichHaptic(
                type = type,
                fallbackConstant = HapticFeedbackConstants.CONFIRM,
            )
            FrostedHapticType.Reject -> performRichHaptic(
                type = type,
                fallbackConstant = HapticFeedbackConstants.REJECT,
            )
            FrostedHapticType.HeavyCue -> performRichHaptic(
                type = type,
                fallbackConstant = HapticFeedbackConstants.LONG_PRESS,
            )
            FrostedHapticType.Milestone -> performRichHaptic(
                type = type,
                fallbackConstant = HapticFeedbackConstants.CONFIRM,
            )
        }
    }

    fun performToggle(
        checked: Boolean,
        force: Boolean = false,
    ) {
        perform(
            type = if (checked) FrostedHapticType.ToggleOn else FrostedHapticType.ToggleOff,
            force = force,
        )
    }

    private fun performViewHaptic(constant: Int) {
        runCatching {
            view.performHapticFeedback(constant)
        }
    }

    private fun isSystemTouchFeedbackEnabled(): Boolean {
        return runCatching {
            @Suppress("DEPRECATION")
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1,
            ) != 0
        }.getOrDefault(true)
    }

    @SuppressLint("MissingPermission")
    private fun performRichHaptic(
        type: FrostedHapticType,
        fallbackConstant: Int,
    ) {
        if (!isSystemTouchFeedbackEnabled()) return

        val hasVibratePermission =
            context.checkSelfPermission(Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED
        if (!hasVibratePermission) {
            performViewHaptic(fallbackConstant)
            return
        }

        val vibrator = runCatching {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        }.getOrNull()

        if (vibrator == null || !vibrator.hasVibrator()) {
            performViewHaptic(fallbackConstant)
            return
        }

        val effect = buildRichEffect(vibrator, type)
        if (effect == null) {
            performViewHaptic(fallbackConstant)
            return
        }

        val vibrated = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attributes = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vibrator.vibrate(effect, attributes)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect)
            }
            true
        }.getOrDefault(false)

        if (!vibrated) {
            performViewHaptic(fallbackConstant)
        }
    }

    private fun buildRichEffect(
        vibrator: Vibrator,
        type: FrostedHapticType,
    ): VibrationEffect? {
        return when (type) {
            FrostedHapticType.Confirm -> {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f, 45)
                        .compose()
                } else {
                    waveformEffect(
                        vibrator = vibrator,
                        timings = longArrayOf(0, 14, 48, 22),
                        amplitudes = intArrayOf(0, 130, 0, 220),
                    )
                }
            }

            FrostedHapticType.Reject -> {
                if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.90f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f, 55)
                        .compose()
                } else {
                    waveformEffect(
                        vibrator = vibrator,
                        timings = longArrayOf(0, 26, 45, 32),
                        amplitudes = intArrayOf(0, 200, 0, 150),
                    )
                }
            }

            FrostedHapticType.HeavyCue -> {
                if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 70)
                        .compose()
                } else {
                    waveformEffect(
                        vibrator = vibrator,
                        timings = longArrayOf(0, 30, 65, 45),
                        amplitudes = intArrayOf(0, 190, 0, 255),
                    )
                }
            }

            FrostedHapticType.Milestone -> {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.75f, 55)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 65)
                        .compose()
                } else if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK,
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.50f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.75f, 55)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 65)
                        .compose()
                } else {
                    waveformEffect(
                        vibrator = vibrator,
                        timings = longArrayOf(0, 18, 55, 24, 65, 38),
                        amplitudes = intArrayOf(0, 110, 0, 175, 0, 255),
                    )
                }
            }

            else -> null
        }
    }

    private fun waveformEffect(
        vibrator: Vibrator,
        timings: LongArray,
        amplitudes: IntArray,
    ): VibrationEffect {
        return if (vibrator.hasAmplitudeControl()) {
            VibrationEffect.createWaveform(timings, amplitudes, -1)
        } else {
            VibrationEffect.createWaveform(timings, -1)
        }
    }
}

@Composable
fun rememberFrostedHaptics(): FrostedHapticController {
    val view = LocalView.current
    val context = LocalContext.current
    val enabled = LocalFrostedHapticsEnabled.current
    return remember(view, context, enabled) {
        FrostedHapticController(
            view = view,
            context = context,
            enabled = enabled,
        )
    }
}
