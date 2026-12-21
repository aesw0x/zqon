package com.aeswox.zqon.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import com.aeswox.frostedjelly.core.motion.FrostedHapticController
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics

@Immutable
class ZyqonCuePlayer(
    private val haptics: FrostedHapticController,
    private val toneGenerator: ToneGenerator?,
) {
    fun playRestComplete(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean = true,
    ) {
        if (hapticsEnabled) {
            haptics.perform(FrostedHapticType.HeavyCue)
        }
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180) }
        }
    }

    fun playIntervalTransition(
        soundEnabled: Boolean,
        isRestPhase: Boolean,
        hapticsEnabled: Boolean = true,
    ) {
        if (hapticsEnabled) {
            haptics.perform(FrostedHapticType.HeavyCue)
        }
        if (soundEnabled) {
            val tone = if (isRestPhase) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_BEEP2
            runCatching { toneGenerator?.startTone(tone, 150) }
        }
    }

    fun playSetChecked(
        checked: Boolean = true,
        hapticsEnabled: Boolean = true,
    ) {
        if (hapticsEnabled) {
            haptics.performToggle(checked)
        }
    }

    fun playBreathPhaseTick(hapticsEnabled: Boolean = true) {
        if (hapticsEnabled) {
            haptics.perform(FrostedHapticType.Selection)
        }
    }

    fun playSessionComplete(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean = true,
    ) {
        if (hapticsEnabled) {
            haptics.perform(FrostedHapticType.Milestone)
        }
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 240) }
        }
    }
}

@Composable
fun rememberZyqonCuePlayer(): ZyqonCuePlayer {
    val haptics = rememberFrostedHaptics()
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75) }.getOrNull()
    }
    DisposableEffect(toneGenerator) {
        onDispose {
            runCatching { toneGenerator?.release() }
        }
    }
    return remember(haptics, toneGenerator) {
        ZyqonCuePlayer(haptics = haptics, toneGenerator = toneGenerator)
    }
}
