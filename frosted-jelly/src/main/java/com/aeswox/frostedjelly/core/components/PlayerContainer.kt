package com.aeswox.frostedjelly.core.components

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import kotlin.math.roundToInt

@Composable
fun FrostedPlayerContainer(
    isExpanded: Boolean,
    isVisible: Boolean,
    onExpand: () -> Unit,
    onCollapse: () -> Unit,
    onMiniPlayerDismiss: () -> Unit,
    miniPlayerHeight: Dp,
    bottomOffset: Dp,
    modifier: Modifier = Modifier,
    backgroundBlurRadius: Dp = 12.dp,
    miniPlayerContent: @Composable () -> Unit,
    nowPlayingContent: @Composable (Float) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val reducedMotion = rememberFrostedReducedMotion()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val screenHeightPx = constraints.maxHeight.toFloat()
        var dragOffset by remember { mutableFloatStateOf(0f) }

        val collapsedOffset = (
            screenHeightPx - with(density) { (bottomOffset + miniPlayerHeight).toPx() }
            ).coerceAtLeast(1f)
        val targetOffset = if (isExpanded) 0f else collapsedOffset
        val isDragging = dragOffset != 0f
        val animatedOffset by animateFloatAsState(
            targetValue = targetOffset + dragOffset,
            animationSpec = if (isDragging || reducedMotion) {
                snap()
            } else {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow,
                )
            },
            label = "playerOffset",
        )
        val expansionFraction = (
            (collapsedOffset - animatedOffset) / collapsedOffset
            ).coerceIn(0f, 1f)

        val cornerBlendProgress = ((expansionFraction - 0.82f) / 0.18f).coerceIn(0f, 1f)
        val smoothBlend = cornerBlendProgress * cornerBlendProgress * cornerBlendProgress
        val playerShape = RoundedCornerShape(
            topStart = 32.dp * (1f - smoothBlend),
            topEnd = 32.dp * (1f - smoothBlend),
            bottomStart = 28.dp * (1f - expansionFraction),
            bottomEnd = 28.dp * (1f - expansionFraction),
        )

        val shouldBeVisible = isVisible || isExpanded
        val visibilityProgress by animateFloatAsState(
            targetValue = if (shouldBeVisible) 1f else 0f,
            animationSpec = if (reducedMotion) {
                snap()
            } else if (shouldBeVisible) {
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            } else {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "miniPlayerVisibility",
        )
        val enterExitOffsetPx = with(density) { miniPlayerHeight.toPx() } * (1f - visibilityProgress)
        val maxBackgroundBlurRadiusPx = with(density) { backgroundBlurRadius.toPx() }

        val dragModifier = Modifier.draggable(
            orientation = Orientation.Vertical,
            state = rememberDraggableState { delta ->
                dragOffset = (dragOffset + delta).coerceIn(
                    minimumValue = if (isExpanded) 0f else -collapsedOffset,
                    maximumValue = screenHeightPx - targetOffset,
                )
            },
            onDragStopped = { velocity ->
                val currentOffset = targetOffset + dragOffset
                if (isExpanded) {
                    if (currentOffset > collapsedOffset * 0.3f || velocity > 1000f) {
                        onCollapse()
                    }
                } else if (currentOffset > collapsedOffset + with(density) { 40.dp.toPx() } ||
                    velocity > 1000f
                ) {
                    onMiniPlayerDismiss()
                } else if (currentOffset < collapsedOffset * 0.7f || velocity < -1000f) {
                    onExpand()
                }
                dragOffset = 0f
            },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val radiusPx = maxBackgroundBlurRadiusPx * expansionFraction
                    renderEffect = if (radiusPx > 0.1f) {
                        RenderEffect.createBlurEffect(
                            radiusPx,
                            radiusPx,
                            Shader.TileMode.CLAMP,
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                },
        ) {
            content()
        }

        if (isVisible || isExpanded || dragOffset != 0f || visibilityProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            x = 0,
                            y = (animatedOffset + enterExitOffsetPx).roundToInt(),
                        )
                    },
            ) {
                val horizontalPadding = 24.dp * (1f - expansionFraction)
                val bottomEdgePx = screenHeightPx - with(density) { bottomOffset.toPx() } *
                    (1f - expansionFraction)
                val playerHeightPx = (bottomEdgePx - animatedOffset).coerceAtLeast(0f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .height(with(density) { playerHeightPx.toDp() })
                        .clip(playerShape)
                        .then(dragModifier),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(miniPlayerHeight)
                            .offset {
                                val upwardDrift = (collapsedOffset - animatedOffset) * 0.5f
                                IntOffset(0, upwardDrift.roundToInt())
                            }
                            .zIndex(if (expansionFraction < 0.5f) 1f else 0f)
                            .graphicsLayer {
                                alpha = (1f - expansionFraction * 2.5f).coerceIn(0f, 1f)
                            }
                            .clip(playerShape)
                            .clickable(enabled = expansionFraction < 0.15f && dragOffset == 0f) {
                                onExpand()
                            },
                    ) {
                        miniPlayerContent()
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .requiredHeight(with(density) { screenHeightPx.toDp() })
                            .zIndex(if (expansionFraction >= 0.5f) 1f else 0f)
                            .graphicsLayer { alpha = expansionFraction }
                            .clip(playerShape),
                    ) {
                        nowPlayingContent(expansionFraction)
                    }
                }
            }
        }
    }
}
