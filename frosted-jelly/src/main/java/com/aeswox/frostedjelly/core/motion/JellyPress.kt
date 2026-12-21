package com.aeswox.frostedjelly.core.motion

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role

@Composable
fun Modifier.jelly(
    interactionSource: MutableInteractionSource,
    scaleDownTo: Float = 0.95f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDownTo else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "jellyPressScale",
    )

    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun Modifier.jellyClick(
    scaleDownTo: Float = 0.95f,
    interactionSource: MutableInteractionSource? = null,
    role: Role? = null,
    haptic: FrostedHapticType = FrostedHapticType.Tap,
    onClick: () -> Unit,
): Modifier {
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val haptics = rememberFrostedHaptics()

    return jelly(actualInteractionSource, scaleDownTo)
        .clickable(
            interactionSource = actualInteractionSource,
            indication = null,
            role = role,
            onClick = {
                if (haptic != FrostedHapticType.None) {
                    haptics.perform(haptic)
                }
                onClick()
            },
        )
}
