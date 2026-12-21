package com.aeswox.frostedjelly.core.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun FrostedWavySeekbar(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    var isSeeking by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    var wavePhase by remember { mutableFloatStateOf(0f) }

    val sourceProgress = if (durationMs > 0) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress = if (isSeeking) dragProgress else sourceProgress

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var previousFrame = withFrameNanos { it }
        while (true) {
            val frame = withFrameNanos { it }
            val elapsedSeconds = ((frame - previousFrame) / 1_000_000_000f).coerceIn(0f, 0.1f)
            wavePhase = (wavePhase + elapsedSeconds * PhaseRadiansPerSecond) % PhaseCycle
            previousFrame = frame
        }
    }

    val waveAmplitude by animateFloatAsState(
        targetValue = if (isPlaying && !isSeeking) 1f else 0f,
        animationSpec = tween(
            durationMillis = WaveBloomDurationMillis,
            easing = FastOutSlowInEasing,
        ),
        label = "wavySeekbarAmplitude",
    )

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(WaveCanvasHeight)
                .pointerInput(ThumbRadius, durationMs) {
                    val thumbRadiusPx = ThumbRadius.toPx()
                    detectTapGestures { offset ->
                        if (durationMs <= 0) return@detectTapGestures
                        val trackWidth = (size.width - thumbRadiusPx * 2f).coerceAtLeast(0f)
                        if (trackWidth <= 0f) return@detectTapGestures
                        val tappedProgress = ((offset.x - thumbRadiusPx) / trackWidth).coerceIn(0f, 1f)
                        onSeek((tappedProgress * durationMs).roundToLong())
                    }
                }
                .pointerInput(ThumbRadius, durationMs) {
                    val thumbRadiusPx = ThumbRadius.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isSeeking = true
                            val trackWidth = (size.width - thumbRadiusPx * 2f).coerceAtLeast(0f)
                            dragProgress = if (trackWidth > 0f) {
                                ((offset.x - thumbRadiusPx) / trackWidth).coerceIn(0f, 1f)
                            } else {
                                progress
                            }
                        },
                        onDragEnd = {
                            if (durationMs > 0) {
                                onSeek((dragProgress * durationMs).roundToLong())
                            }
                            isSeeking = false
                        },
                        onDragCancel = { isSeeking = false },
                    ) { change, dragAmount ->
                        change.consume()
                        val trackWidth = (size.width - thumbRadiusPx * 2f).coerceAtLeast(0f)
                        if (trackWidth > 0f) {
                            dragProgress = (dragProgress + dragAmount / trackWidth).coerceIn(0f, 1f)
                        }
                    }
                }
                .semantics {
                    contentDescription = "Seek position"
                    progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f)
                    if (durationMs > 0) {
                        setProgress { target ->
                            val targetProgress = target.coerceIn(0f, 1f)
                            onSeek((targetProgress * durationMs).roundToLong())
                            true
                        }
                    }
                },
        ) {
            drawWaveSeekbar(
                progress = progress,
                wavePhase = wavePhase,
                waveAmplitude = waveAmplitude,
                color = color,
            )
        }

        Spacer(modifier = Modifier.height(FrostedSpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatSeekbarTime(
                    if (isSeeking) (dragProgress * durationMs).roundToLong() else positionMs,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = color.copy(alpha = 0.65f),
            )
            Text(
                text = formatSeekbarTime(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = color.copy(alpha = 0.65f),
            )
        }
    }
}

private fun DrawScope.drawWaveSeekbar(
    progress: Float,
    wavePhase: Float,
    waveAmplitude: Float,
    color: Color,
) {
    val thumbRadiusPx = ThumbRadius.toPx()
    val trackStart = thumbRadiusPx
    val trackEnd = size.width - thumbRadiusPx
    val trackWidth = trackEnd - trackStart
    if (trackWidth <= 0f) return

    val thumbX = trackStart + trackWidth * progress
    val playedWidth = thumbX - trackStart
    val baselineHeightPx = BaselineHeight.toPx()
    val maxWaveAmplitudePx = WaveMaxAmplitude.toPx()
    val totalMaxHeight = baselineHeightPx + maxWaveAmplitudePx
    val bottomY = (size.height + totalMaxHeight) / 2f
    val baselineTopY = bottomY - baselineHeightPx
    val baselineCenterY = bottomY - baselineHeightPx / 2f
    val amplitudeScale = ((progress - 0.05f) / 0.17f).coerceIn(0f, 1f)
    val waveAmplitudePx = maxWaveAmplitudePx * amplitudeScale
    val frequency = PhaseCycle / CycleLength.toPx()

    if (thumbX < trackEnd) {
        drawLine(
            color = color.copy(alpha = 0.25f),
            start = Offset(thumbX, baselineCenterY),
            end = Offset(trackEnd, baselineCenterY),
            strokeWidth = UnplayedStroke.toPx(),
            cap = StrokeCap.Round,
        )
    }

    if (playedWidth <= 0f) return

    fun waveTopY(x: Float, phaseOffset: Float): Float {
        val fraction = (x / playedWidth).coerceIn(0f, 1f)
        val taper = sin(PI.toFloat() * fraction).coerceAtLeast(0f)
        val amplitude = waveAmplitudePx * waveAmplitude * taper
        val wave = (1f - sin(frequency * x + wavePhase + phaseOffset)) / 2f
        return baselineTopY - amplitude * wave
    }

    val steps = (playedWidth / 2f).toInt().coerceAtLeast(2)
    drawWaveLayer(
        playedWidth = playedWidth,
        trackStart = trackStart,
        bottomY = bottomY,
        baselineCenterY = baselineCenterY,
        baselineHeightPx = baselineHeightPx,
        steps = steps,
        color = color.copy(alpha = ShadowOpacity),
        phaseOffset = ShadowPhaseOffset,
        waveTopY = ::waveTopY,
    )
    drawWaveLayer(
        playedWidth = playedWidth,
        trackStart = trackStart,
        bottomY = bottomY,
        baselineCenterY = baselineCenterY,
        baselineHeightPx = baselineHeightPx,
        steps = steps,
        color = color.copy(alpha = PrimaryOpacity),
        phaseOffset = 0f,
        waveTopY = ::waveTopY,
    )

    drawCircle(
        color = color,
        radius = thumbRadiusPx,
        center = Offset(thumbX, baselineCenterY),
    )
}

private fun DrawScope.drawWaveLayer(
    playedWidth: Float,
    trackStart: Float,
    bottomY: Float,
    baselineCenterY: Float,
    baselineHeightPx: Float,
    steps: Int,
    color: Color,
    phaseOffset: Float,
    waveTopY: (Float, Float) -> Float,
) {
    val path = Path()
    path.moveTo(trackStart, bottomY)
    for (step in 0..steps) {
        val x = trackStart + (step.toFloat() / steps) * playedWidth
        path.lineTo(x, waveTopY(x - trackStart, phaseOffset))
    }
    path.lineTo(trackStart + playedWidth, bottomY)
    path.close()
    drawPath(path = path, color = color)
    drawCircle(
        color = color,
        radius = baselineHeightPx / 2f,
        center = Offset(trackStart, baselineCenterY),
    )
    drawCircle(
        color = color,
        radius = baselineHeightPx / 2f,
        center = Offset(trackStart + playedWidth, baselineCenterY),
    )
}

private fun formatSeekbarTime(timeMs: Long): String {
    val totalSeconds = (timeMs.coerceAtLeast(0L) / 1_000L).toInt()
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

private val WaveCanvasHeight = 36.dp
private val BaselineHeight = 5.75.dp
private val WaveMaxAmplitude = 8.81.dp
private val CycleLength = 126.41.dp
private val ThumbRadius = 7.dp
private val UnplayedStroke = 5.75.dp
private const val ShadowPhaseOffset = 2.42f
private const val ShadowOpacity = 0.50f
private const val PrimaryOpacity = 0.92f
private const val WaveBloomDurationMillis = 600
private val PhaseCycle = 2f * PI.toFloat()
private val PhaseRadiansPerSecond = PhaseCycle / 1.8f
