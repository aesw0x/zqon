package com.aeswox.frostedjelly.core.motion

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DIGIT_ENTER_DURATION_MS = 600f
private const val DIGIT_EXIT_DURATION_MS = 155f
private const val DIGIT_ENTER_DELAY_MS = 50f
private const val DIGIT_STAGGER_MS = 40f
private const val DIGIT_START_SCALE = 0.7f
private const val DIGIT_PEAK_SCALE = 1.03f
private const val TOTAL_CYCLE_MS = 730

private const val TEXT_CHAR_STAGGER_MS = 24f
private const val TEXT_MAX_STAGGER_STEPS = 10

private const val TOAST_OPEN_DURATION_MS = 350
private const val TOAST_CLOSE_DURATION_MS = 250
private const val TOAST_CLOSED_SCALE = 0.97f
private val ToastEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

private const val RING_SWEEP_DURATION_MS = 780
private const val RING_STAGGER_MS = 75L
private val RingSweepEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

val FrostedReorderSpring = spring<Float>(
    dampingRatio = 0.78f,
    stiffness = Spring.StiffnessMediumLow,
)

@Immutable
private data class EnterKeyframe(
    val distFactor: Float,
    val liftFactor: Float,
    val scale: Float,
    val alpha: Float,
    val blurFactor: Float,
)

@Immutable
private data class ExitKeyframe(
    val exitDistFactor: Float,
    val scale: Float,
    val alpha: Float,
    val blurFactor: Float,
)

private val EnterKeyframes = listOf(
    EnterKeyframe(1.000f, 0.000f, DIGIT_START_SCALE, 0.000f, 1.00f),
    EnterKeyframe(0.941f, 0.216f, DIGIT_START_SCALE, 0.059f, 1.00f),
    EnterKeyframe(0.755f, 0.648f, DIGIT_START_SCALE, 0.245f, 1.00f),
    EnterKeyframe(0.475f, 0.972f, DIGIT_START_SCALE, 0.525f, 1.00f),
    EnterKeyframe(0.206f, 0.792f, 1f + (DIGIT_START_SCALE - 1f) * 0.792f, 0.794f, 0.90f),
    EnterKeyframe(0.041f, 0.392f, 1f + (DIGIT_START_SCALE - 1f) * 0.392f, 0.959f, 0.75f),
    EnterKeyframe(0.000f, 0.033f, 1f + (DIGIT_START_SCALE - 1f) * 0.033f, 1.000f, 0.60f),
    EnterKeyframe(0.000f, -0.194f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.711f, 1.000f, 0.45f),
    EnterKeyframe(0.000f, -0.272f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.997f, 1.000f, 0.30f),
    EnterKeyframe(0.000f, -0.238f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.870f, 1.000f, 0.15f),
    EnterKeyframe(0.000f, -0.146f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.535f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, -0.050f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.183f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.019f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.069f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.050f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.185f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.051f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.187f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.035f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.128f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.016f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.057f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.002f, 1f + (DIGIT_PEAK_SCALE - 1f) * -0.007f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, -0.004f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.013f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, -0.003f, 1f + (DIGIT_PEAK_SCALE - 1f) * 0.011f, 1.000f, 0.00f),
    EnterKeyframe(0.000f, 0.000f, 1.000f, 1.000f, 0.00f),
)

private val ExitKeyframes = listOf(
    ExitKeyframe(0.000f, 1.000f, 1.000f, 0.000f),
    ExitKeyframe(-0.009f, 1f + (DIGIT_START_SCALE - 1f) * 0.009f, 1.000f, 0.009f),
    ExitKeyframe(-0.042f, 1f + (DIGIT_START_SCALE - 1f) * 0.042f, 1.000f, 0.042f),
    ExitKeyframe(-0.112f, 1f + (DIGIT_START_SCALE - 1f) * 0.112f, 1.000f, 0.112f),
    ExitKeyframe(-0.252f, 1f + (DIGIT_START_SCALE - 1f) * 0.252f, 1.000f, 0.252f),
    ExitKeyframe(-0.500f, 1f + (DIGIT_START_SCALE - 1f) * 0.500f, 0.833f, 0.500f),
    ExitKeyframe(-0.748f, 1f + (DIGIT_START_SCALE - 1f) * 0.748f, 0.420f, 0.748f),
    ExitKeyframe(-0.888f, 1f + (DIGIT_START_SCALE - 1f) * 0.888f, 0.187f, 0.888f),
    ExitKeyframe(-0.958f, 1f + (DIGIT_START_SCALE - 1f) * 0.958f, 0.069f, 0.958f),
    ExitKeyframe(-0.991f, 1f + (DIGIT_START_SCALE - 1f) * 0.991f, 0.015f, 0.991f),
    ExitKeyframe(-1.000f, 1f + (DIGIT_START_SCALE - 1f) * 1.000f, 0.000f, 1.000f),
)

private fun sampleEnter(t: Float): EnterKeyframe {
    val clamped = t.coerceIn(0f, 1f)
    val scaled = clamped * (EnterKeyframes.size - 1)
    val idx = scaled.toInt().coerceIn(0, EnterKeyframes.size - 2)
    val frac = scaled - idx
    val a = EnterKeyframes[idx]
    val b = EnterKeyframes[idx + 1]
    return EnterKeyframe(
        distFactor = lerp(a.distFactor, b.distFactor, frac),
        liftFactor = lerp(a.liftFactor, b.liftFactor, frac),
        scale = lerp(a.scale, b.scale, frac),
        alpha = lerp(a.alpha, b.alpha, frac),
        blurFactor = lerp(a.blurFactor, b.blurFactor, frac),
    )
}

private fun sampleExit(t: Float): ExitKeyframe {
    val clamped = t.coerceIn(0f, 1f)
    val scaled = clamped * (ExitKeyframes.size - 1)
    val idx = scaled.toInt().coerceIn(0, ExitKeyframes.size - 2)
    val frac = scaled - idx
    val a = ExitKeyframes[idx]
    val b = ExitKeyframes[idx + 1]
    return ExitKeyframe(
        exitDistFactor = lerp(a.exitDistFactor, b.exitDistFactor, frac),
        scale = lerp(a.scale, b.scale, frac),
        alpha = lerp(a.alpha, b.alpha, frac),
        blurFactor = lerp(a.blurFactor, b.blurFactor, frac),
    )
}

@Composable
fun FrostedNumberPopInText(
    value: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val rm = rememberFrostedReducedMotion()
    var prevCommitted by remember { mutableStateOf(value) }
    var fromValue by remember { mutableStateOf(value) }
    var changeToken by remember { mutableIntStateOf(0) }
    if (prevCommitted != value) {
        fromValue = prevCommitted
        prevCommitted = value
        changeToken += 1
    }
    val isAnimating = fromValue != value && !rm
    val cycleProgress = remember(changeToken) { Animatable(if (isAnimating) 0f else 1f) }
    LaunchedEffect(cycleProgress, isAnimating) {
        if (isAnimating) {
            cycleProgress.animateTo(1f, tween(TOTAL_CYCLE_MS, easing = LinearEasing))
        }
    }
    SideEffect { if (rm) fromValue = value }
    val fontSizePx = with(density) { (if (style.fontSize.value > 0f) style.fontSize else 32.sp).toPx() }
    val distancePx = fontSizePx * 0.52f
    val liftPx = fontSizePx * 0.125f
    val blurMaxPx = maxOf(fontSizePx * 0.067f, fontSizePx * 0.171f - 2.1f * density.density)
    var sameCount = 0
    while (sameCount < fromValue.length && sameCount < value.length && fromValue[sameCount] == value[sameCount]) {
        sameCount++
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        value.forEachIndexed { i, ch ->
            if (i < sameCount || !ch.isDigit()) {
                Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1)
            } else {
                val fromEnd = value.length - 1 - i
                val staggerIndex = when (fromEnd) {
                    1 -> 1
                    0 -> 2
                    else -> 0
                }
                val oldIndex = fromValue.length - (value.length - i)
                val oldChar = fromValue.getOrNull(oldIndex)?.takeIf { it.isDigit() }
                val enterDelayMs = DIGIT_ENTER_DELAY_MS + staggerIndex * DIGIT_STAGGER_MS
                val exitDelayMs = staggerIndex * DIGIT_STAGGER_MS
                Box(contentAlignment = Alignment.Center) {
                    if (oldChar != null && isAnimating) {
                        Text(
                            text = oldChar.toString(),
                            style = style,
                            color = color,
                            softWrap = false,
                            maxLines = 1,
                            modifier = Modifier.graphicsLayer {
                                val elapsedMs = cycleProgress.value * TOTAL_CYCLE_MS
                                val tOut = ((elapsedMs - exitDelayMs) / DIGIT_EXIT_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleExit(tOut)
                                transformOrigin = TransformOrigin.Center
                                translationY = (fontSizePx * 0.52f) * kf.exitDistFactor
                                scaleX = kf.scale
                                scaleY = kf.scale
                                alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) {
                                    BlurEffect(blurPx, blurPx, TileMode.Decal)
                                } else {
                                    null
                                }
                            },
                        )
                    }
                    Text(
                        text = ch.toString(),
                        style = style,
                        color = color,
                        softWrap = false,
                        maxLines = 1,
                        modifier = Modifier.graphicsLayer {
                            if (!isAnimating) {
                                translationY = 0f
                                scaleX = 1f
                                scaleY = 1f
                                alpha = 1f
                                renderEffect = null
                            } else {
                                val elapsedMs = cycleProgress.value * TOTAL_CYCLE_MS
                                val tIn = ((elapsedMs - enterDelayMs) / DIGIT_ENTER_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleEnter(tIn)
                                transformOrigin = TransformOrigin.Center
                                translationY = distancePx * kf.distFactor + liftPx * kf.liftFactor
                                scaleX = kf.scale
                                scaleY = kf.scale
                                alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) {
                                    BlurEffect(blurPx, blurPx, TileMode.Decal)
                                } else {
                                    null
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun FrostedTextPopInText(
    value: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val rm = rememberFrostedReducedMotion()
    var prevCommitted by remember { mutableStateOf(value) }
    var fromValue by remember { mutableStateOf(value) }
    var changeToken by remember { mutableIntStateOf(0) }
    if (prevCommitted != value) {
        fromValue = prevCommitted
        prevCommitted = value
        changeToken += 1
    }
    val isAnimating = fromValue != value && !rm
    var sameCount = 0
    while (sameCount < fromValue.length && sameCount < value.length && fromValue[sameCount] == value[sameCount]) {
        sameCount++
    }
    val changedNewCount = (value.length - sameCount).coerceAtLeast(0)
    val changedOldCount = (fromValue.length - sameCount).coerceAtLeast(0)
    val maxStagger = max(changedNewCount, changedOldCount).coerceAtMost(TEXT_MAX_STAGGER_STEPS)
    val totalDurationMs = (DIGIT_ENTER_DELAY_MS + maxStagger * TEXT_CHAR_STAGGER_MS + DIGIT_ENTER_DURATION_MS)
        .toInt()
        .coerceAtLeast(1)
    val cycleProgress = remember(changeToken) { Animatable(if (isAnimating) 0f else 1f) }
    LaunchedEffect(cycleProgress, isAnimating, totalDurationMs) {
        if (isAnimating) {
            cycleProgress.animateTo(1f, tween(totalDurationMs, easing = LinearEasing))
        }
    }
    SideEffect { if (rm) fromValue = value }
    val fontSizePx = with(density) { (if (style.fontSize.value > 0f) style.fontSize else 24.sp).toPx() }
    val distancePx = fontSizePx * 0.52f
    val liftPx = fontSizePx * 0.125f
    val blurMaxPx = maxOf(fontSizePx * 0.067f, fontSizePx * 0.171f - 2.1f * density.density)

    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (isAnimating && fromValue.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                    layout(0, placeable.height) { placeable.placeRelative(0, 0) }
                },
            ) {
                fromValue.forEachIndexed { i, ch ->
                    val isPrefixOrSpace = i < sameCount || ch == ' '
                    val staggerIdx = (i - sameCount).coerceIn(0, TEXT_MAX_STAGGER_STEPS)
                    val exitDelayMs = staggerIdx * TEXT_CHAR_STAGGER_MS
                    Text(
                        text = ch.toString(),
                        style = style,
                        color = color,
                        softWrap = false,
                        maxLines = 1,
                        modifier = Modifier.graphicsLayer {
                            if (isPrefixOrSpace) {
                                alpha = 0f
                            } else {
                                val elapsedMs = cycleProgress.value * totalDurationMs
                                val tOut = ((elapsedMs - exitDelayMs) / DIGIT_EXIT_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleExit(tOut)
                                transformOrigin = TransformOrigin.Center
                                translationY = (fontSizePx * 0.52f) * kf.exitDistFactor
                                scaleX = kf.scale
                                scaleY = kf.scale
                                alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) {
                                    BlurEffect(blurPx, blurPx, TileMode.Decal)
                                } else {
                                    null
                                }
                            }
                        },
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            value.forEachIndexed { i, ch ->
                val isPrefixOrSpace = !isAnimating || i < sameCount || ch == ' '
                val staggerIdx = (i - sameCount).coerceIn(0, TEXT_MAX_STAGGER_STEPS)
                val enterDelayMs = DIGIT_ENTER_DELAY_MS + staggerIdx * TEXT_CHAR_STAGGER_MS
                Text(
                    text = ch.toString(),
                    style = style,
                    color = color,
                    softWrap = false,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        if (isPrefixOrSpace) {
                            translationY = 0f
                            scaleX = 1f
                            scaleY = 1f
                            alpha = 1f
                            renderEffect = null
                        } else {
                            val elapsedMs = cycleProgress.value * totalDurationMs
                            val tIn = ((elapsedMs - enterDelayMs) / DIGIT_ENTER_DURATION_MS).coerceIn(0f, 1f)
                            val kf = sampleEnter(tIn)
                            transformOrigin = TransformOrigin.Center
                            translationY = distancePx * kf.distFactor + liftPx * kf.liftFactor
                            scaleX = kf.scale
                            scaleY = kf.scale
                            alpha = kf.alpha
                            val blurPx = blurMaxPx * kf.blurFactor
                            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) {
                                BlurEffect(blurPx, blurPx, TileMode.Decal)
                            } else {
                                null
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun FrostedToastContainer(
    isOpen: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val rm = rememberFrostedReducedMotion()
    val distancePx = with(density) { 16.dp.toPx() }
    val blurMaxPx = with(density) { 2.dp.toPx() }
    val progress = remember { Animatable(if (isOpen) 1f else 0f) }

    LaunchedEffect(isOpen, rm) {
        val target = if (isOpen) 1f else 0f
        if (rm) {
            progress.snapTo(target)
            return@LaunchedEffect
        }
        progress.animateTo(
            target,
            tween(
                durationMillis = if (isOpen) TOAST_OPEN_DURATION_MS else TOAST_CLOSE_DURATION_MS,
                easing = ToastEase,
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (isOpen) {
                    liveRegion = LiveRegionMode.Polite
                } else {
                    hideFromAccessibility()
                }
            }
            .graphicsLayer {
                val p = progress.value.coerceIn(0f, 1f)
                alpha = p
                translationY = lerp(distancePx, 0f, p)
                val s = lerp(TOAST_CLOSED_SCALE, 1f, p)
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin.Center
                val blurPx = blurMaxPx * (1f - p)
                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) {
                    BlurEffect(blurPx, blurPx, TileMode.Decal)
                } else {
                    null
                }
            },
    ) {
        content()
    }
}

@Composable
fun FrostedConcentricRings(
    outerProgress: Float,
    middleProgress: Float,
    innerProgress: Float,
    outerColor: Color,
    middleColor: Color,
    innerColor: Color,
    modifier: Modifier = Modifier,
    replayToken: Any = Unit,
) {
    val rm = rememberFrostedReducedMotion()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val overlapSeparatorColor = if (isDark) {
        Color.Black.copy(alpha = 0.38f)
    } else {
        MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
    }
    val outerAnim = remember(replayToken) { Animatable(if (rm) outerProgress else 0f) }
    val middleAnim = remember(replayToken) { Animatable(if (rm) middleProgress else 0f) }
    val innerAnim = remember(replayToken) { Animatable(if (rm) innerProgress else 0f) }

    LaunchedEffect(replayToken, outerProgress, middleProgress, innerProgress, rm) {
        if (rm) {
            outerAnim.snapTo(outerProgress)
            middleAnim.snapTo(middleProgress)
            innerAnim.snapTo(innerProgress)
            return@LaunchedEffect
        }
        val shouldStagger = outerAnim.value == 0f && middleAnim.value == 0f && innerAnim.value == 0f
        launch {
            outerAnim.animateTo(outerProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase))
        }
        launch {
            if (shouldStagger) delay(RING_STAGGER_MS)
            middleAnim.animateTo(middleProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase))
        }
        launch {
            if (shouldStagger) delay(RING_STAGGER_MS * 2)
            innerAnim.animateTo(innerProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase))
        }
    }

    Canvas(modifier = modifier) {
        val minDim = size.minDimension
        val strokeWidth = minDim * 0.112f
        val ringGap = minDim * 0.034f
        val ringStep = strokeWidth + ringGap
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val outerRadius = (minDim * 0.5f) - strokeWidth * 0.5f - minDim * 0.025f
        val middleRadius = outerRadius - ringStep
        val innerRadius = middleRadius - ringStep

        drawGlowingRing(
            center = center,
            radius = outerRadius,
            strokeWidth = strokeWidth,
            progress = outerAnim.value,
            startColor = outerColor.copy(alpha = (outerColor.alpha * 0.86f).coerceIn(0.25f, 1f)),
            endColor = outerColor,
            overlapSeparatorColor = overlapSeparatorColor,
        )
        drawGlowingRing(
            center = center,
            radius = middleRadius,
            strokeWidth = strokeWidth,
            progress = middleAnim.value,
            startColor = middleColor.copy(alpha = (middleColor.alpha * 0.86f).coerceIn(0.25f, 1f)),
            endColor = middleColor,
            overlapSeparatorColor = overlapSeparatorColor,
        )
        drawGlowingRing(
            center = center,
            radius = innerRadius,
            strokeWidth = strokeWidth,
            progress = innerAnim.value,
            startColor = innerColor.copy(alpha = (innerColor.alpha * 0.86f).coerceIn(0.25f, 1f)),
            endColor = innerColor,
            overlapSeparatorColor = overlapSeparatorColor,
        )
    }
}

private fun DrawScope.drawGlowingRing(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    progress: Float,
    startColor: Color,
    endColor: Color,
    overlapSeparatorColor: Color,
) {
    if (radius <= 0f) return
    val arcTopLeft = Offset(center.x - radius, center.y - radius)
    val arcSize = Size(radius * 2f, radius * 2f)
    drawCircle(
        color = endColor.copy(alpha = 0.12f),
        radius = radius,
        center = center,
        style = Stroke(width = strokeWidth),
    )
    val cp = progress.coerceAtLeast(0f)
    if (cp <= 0.002f) return
    val sweepDegrees = cp * 360f
    val peakStop = (cp * 0.90f).coerceIn(0.12f, 0.92f)
    val arcBrush = Brush.sweepGradient(
        0.0f to startColor,
        peakStop to endColor,
        0.94f to endColor,
        0.97f to startColor,
        1.0f to startColor,
        center = center,
    )
    withTransform({ rotate(degrees = -90f, pivot = center) }) {
        if (sweepDegrees <= 360f) {
            drawArc(
                brush = arcBrush,
                startAngle = 0f,
                sweepAngle = sweepDegrees,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        } else {
            drawArc(
                color = endColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            val overlapSweep = (sweepDegrees - 360f).coerceIn(1f, 340f)
            val shadowLen = overlapSweep.coerceAtMost(12f)
            drawArc(
                color = overlapSeparatorColor,
                startAngle = (overlapSweep - shadowLen).coerceAtLeast(0f),
                sweepAngle = shadowLen + 3f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = endColor,
                startAngle = 0f,
                sweepAngle = overlapSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        val tipAngleRad = sweepDegrees.coerceAtMost(700f) * PI / 180.0
        val tipCenter = Offset(
            x = center.x + radius * cos(tipAngleRad).toFloat(),
            y = center.y + radius * sin(tipAngleRad).toFloat(),
        )
        val glowAlpha = (cp / 0.12f).coerceIn(0f, 1f)
        val glowRadius = strokeWidth * 0.72f
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to endColor.copy(alpha = endColor.alpha * 0.28f * glowAlpha),
                0.45f to endColor.copy(alpha = endColor.alpha * 0.10f * glowAlpha),
                1.0f to Color.Transparent,
                center = tipCenter,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = tipCenter,
        )
    }
}
