package com.aeswox.zqon.ui.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion

/**
 * Shared Frosted Jelly motion tokens, springs, and transitions for all zqon screens.
 */
object ZyqonMotion {
    const val PressScaleCard: Float = 0.95f
    const val PressScaleAction: Float = 0.95f
    const val PressScaleCircle: Float = 0.92f
    const val PressScaleCompact: Float = 0.88f
    const val ChartGrowDurationMs: Int = 1000

    private val SmoothEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    private const val EnterDurationMs = 600
    private const val FadeDurationMs = 400

    fun selectionScaleSpring() = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun colorSpring() = spring<Color>(
        stiffness = Spring.StiffnessMediumLow,
    )

    fun floatingChromeEnter(reducedMotion: Boolean = false): EnterTransition {
        if (reducedMotion) return fadeIn(tween(1))
        return slideInVertically(
            initialOffsetY = { height -> height / 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        ) + fadeIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    fun floatingChromeExit(reducedMotion: Boolean = false): ExitTransition {
        if (reducedMotion) return fadeOut(tween(1))
        return slideOutVertically(
            targetOffsetY = { height -> height },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        ) + fadeOut(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    fun floatingRailEnter(reducedMotion: Boolean = false): EnterTransition {
        if (reducedMotion) return fadeIn(tween(1))
        return slideInHorizontally(
            initialOffsetX = { width -> -width / 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        ) + fadeIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    fun floatingRailExit(reducedMotion: Boolean = false): ExitTransition {
        if (reducedMotion) return fadeOut(tween(1))
        return slideOutHorizontally(
            targetOffsetX = { width -> -width },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        ) + fadeOut(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    fun horizontalTabTransition(
        direction: Int,
        reducedMotion: Boolean = false,
        isPredictiveBack: Boolean = false,
    ): ContentTransform {
        if (reducedMotion) {
            return fadeIn(tween(1)) togetherWith fadeOut(tween(1))
        }
        if (isPredictiveBack) {
            val slideSpec = tween<IntOffset>(durationMillis = 360, easing = LinearEasing)
            val fadeSpec = tween<Float>(durationMillis = 360, easing = LinearEasing)
            return (
                fadeIn(animationSpec = fadeSpec, initialAlpha = 0.6f) +
                    slideInHorizontally(animationSpec = slideSpec) { width -> direction * width }
                ) togetherWith (
                fadeOut(animationSpec = fadeSpec, targetAlpha = 0.25f) +
                    slideOutHorizontally(animationSpec = slideSpec) { width -> -direction * width }
                )
        }
        val slideSpec = tween<IntOffset>(durationMillis = EnterDurationMs, easing = SmoothEase)
        val fadeSpec = tween<Float>(durationMillis = FadeDurationMs)
        return (
            fadeIn(fadeSpec) +
                slideInHorizontally(animationSpec = slideSpec) { width -> direction * width }
            ) togetherWith (
            fadeOut(fadeSpec) +
                slideOutHorizontally(animationSpec = slideSpec) { width -> -direction * width }
            )
    }

    fun subscreenTransition(
        isPop: Boolean,
        enteringHome: Boolean = false,
        exitingHome: Boolean = false,
        targetZIndex: Float = if (isPop) 0f else 1f,
        reducedMotion: Boolean = false,
        isPredictiveBack: Boolean = false,
    ): ContentTransform {
        if (reducedMotion) {
            return (fadeIn(tween(1)) togetherWith fadeOut(tween(1))).apply {
                targetContentZIndex = targetZIndex
            }
        }
        if (isPredictiveBack && isPop) {
            val linearSlide = tween<IntOffset>(durationMillis = 360, easing = LinearEasing)
            val linearScale = tween<Float>(durationMillis = 360, easing = LinearEasing)
            val linearFade = tween<Float>(durationMillis = 360, easing = LinearEasing)
            val enter = fadeIn(animationSpec = linearFade, initialAlpha = 0.65f) +
                scaleIn(animationSpec = linearScale, initialScale = 0.92f)
            val exit = fadeOut(animationSpec = linearFade, targetAlpha = 0.25f) +
                slideOutHorizontally(animationSpec = linearSlide) { it }
            return (enter togetherWith exit).apply {
                targetContentZIndex = targetZIndex
            }
        }
        val slideSpec = tween<IntOffset>(durationMillis = EnterDurationMs, easing = SmoothEase)
        val scaleSpec = tween<Float>(durationMillis = EnterDurationMs, easing = SmoothEase)
        val fadeSpec = tween<Float>(durationMillis = FadeDurationMs)
        return if (isPop) {
            val enter = if (enteringHome) {
                fadeIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                ) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            } else {
                fadeIn(fadeSpec) + scaleIn(animationSpec = scaleSpec, initialScale = 0.85f)
            }
            val exit = fadeOut(fadeSpec) + slideOutHorizontally(animationSpec = slideSpec) { it }
            (enter togetherWith exit).apply {
                targetContentZIndex = targetZIndex
            }
        } else {
            val enter = fadeIn(fadeSpec) + slideInHorizontally(animationSpec = slideSpec) { it }
            val exit = if (exitingHome) {
                fadeOut(fadeSpec) + scaleOut(animationSpec = scaleSpec, targetScale = 0.92f)
            } else {
                fadeOut(fadeSpec) + scaleOut(animationSpec = scaleSpec, targetScale = 0.85f)
            }
            (enter togetherWith exit).apply {
                targetContentZIndex = targetZIndex
            }
        }
    }

    fun contentSwitchTransition(
        direction: Int,
        reducedMotion: Boolean = false,
        isPredictiveBack: Boolean = false,
    ): ContentTransform {
        if (reducedMotion) {
            return fadeIn(tween(1)) togetherWith fadeOut(tween(1))
        }
        if (isPredictiveBack) {
            val linearSlide = tween<IntOffset>(durationMillis = 300, easing = LinearEasing)
            val linearFade = tween<Float>(durationMillis = 300, easing = LinearEasing)
            return (
                fadeIn(animationSpec = linearFade, initialAlpha = 0.4f) +
                    slideInHorizontally(animationSpec = linearSlide) { width -> direction * width / 3 }
                ) togetherWith (
                fadeOut(animationSpec = linearFade, targetAlpha = 0.2f) +
                    slideOutHorizontally(animationSpec = linearSlide) { width -> -direction * width / 3 }
                )
        }
        val slideSpec = tween<IntOffset>(durationMillis = 320, easing = FastOutSlowInEasing)
        return (
            fadeIn(tween(240)) +
                slideInHorizontally(animationSpec = slideSpec) { width -> direction * width / 12 }
            ) togetherWith (
            fadeOut(tween(180)) +
                slideOutHorizontally(animationSpec = slideSpec) { width -> -direction * width / 12 }
            )
    }
}

@Composable
fun rememberChartGrowProgress(animationKey: Any = Unit): State<Float> {
    val reducedMotion = rememberFrostedReducedMotion()
    val progress = remember(animationKey) {
        Animatable(if (reducedMotion) 1f else 0f)
    }

    LaunchedEffect(animationKey, reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ZyqonMotion.ChartGrowDurationMs,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    return progress.asState()
}
