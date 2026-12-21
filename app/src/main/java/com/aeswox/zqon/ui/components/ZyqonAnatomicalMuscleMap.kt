package com.aeswox.zqon.ui.components

import android.graphics.RectF
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

@Immutable
private data class ZyqonMuscleTooltip(
    val muscleId: Int,
    val name: String,
    val activationPercent: Int,
    val anchorXFraction: Float,
    val anchorYFraction: Float,
)

private data class ZyqonViewportTransform(
    val scale: Float,
    val offsetX: Float,
    val offsetY: Float,
)

private fun computeViewportTransform(
    geometry: ZyqonBodyGeometry,
    pose: AthletePose,
    canvasWidth: Float,
    canvasHeight: Float,
): ZyqonViewportTransform {
    val targetBounds: RectF = when (pose) {
        AthletePose.Front -> geometry.frontBounds
        AthletePose.Back -> geometry.backBounds
    }
    val contentWidth = targetBounds.width().coerceAtLeast(1f)
    val contentHeight = targetBounds.height().coerceAtLeast(1f)
    val scale = min(canvasWidth / contentWidth, canvasHeight / contentHeight)
    val drawnWidth = contentWidth * scale
    val drawnHeight = contentHeight * scale
    val offsetX = (canvasWidth - drawnWidth) / 2f - targetBounds.left * scale
    val offsetY = (canvasHeight - drawnHeight) / 2f - targetBounds.top * scale
    return ZyqonViewportTransform(scale = scale, offsetX = offsetX, offsetY = offsetY)
}

private fun hitTestMuscle(
    tap: Offset,
    geometry: ZyqonBodyGeometry,
    pose: AthletePose,
    canvasWidth: Float,
    canvasHeight: Float,
): ZyqonAnatomicalPath? {
    if (canvasWidth <= 0f || canvasHeight <= 0f) return null
    val vp = computeViewportTransform(geometry, pose, canvasWidth, canvasHeight)
    val svgX = (tap.x - vp.offsetX) / vp.scale
    val svgY = (tap.y - vp.offsetY) / vp.scale

    val candidates = geometry.paths.filter { path ->
        when (pose) {
            AthletePose.Front -> !path.isBackHalf
            AthletePose.Back -> path.isBackHalf
        }
    }

    candidates.lastOrNull { path ->
        path.hitRegion.contains(svgX.roundToInt(), svgY.roundToInt())
    }?.let { return it }

    val slop = 14f
    return candidates
        .filter { path ->
            svgX >= path.bounds.left - slop &&
                svgX <= path.bounds.right + slop &&
                svgY >= path.bounds.top - slop &&
                svgY <= path.bounds.bottom + slop
        }
        .minByOrNull { path ->
            val dx = svgX - path.centerX
            val dy = svgY - path.centerY
            dx * dx + dy * dy
        }
}

/**
 * Interactive monochrome Frosted Jelly anatomical muscle map supporting Male and Female paths,
 * Front/Back orientation, and optional tap-to-inspect muscle tooltips.
 */
@Composable
fun ZyqonAnatomicalMuscleMap(
    gender: AthleteGender,
    pose: AthletePose,
    activations: Map<Int, Float>,
    accessibleSummary: String,
    modifier: Modifier = Modifier,
    figureHeight: Dp = 368.dp,
    interactive: Boolean = true,
    showEmptyHint: Boolean = false,
) {
    val context = LocalContext.current
    val reducedMotion = rememberFrostedReducedMotion()
    val haptics = rememberFrostedHaptics()
    val latestHaptics by rememberUpdatedState(haptics)
    val geometry by produceState<ZyqonBodyGeometry?>(
        initialValue = ZyqonBodyGeometryLoader.cached(gender),
        key1 = gender,
    ) {
        value = withContext(Dispatchers.Default) {
            ZyqonBodyGeometryLoader.load(context, gender)
        }
    }

    var selectedTooltip by remember { mutableStateOf<ZyqonMuscleTooltip?>(null) }
    LaunchedEffect(gender, pose) {
        selectedTooltip = null
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val neutralFill = if (isDark) {
        lerp(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurface, 0.20f)
    } else {
        lerp(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurface, 0.08f)
    }
    val headFill = if (isDark) {
        lerp(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurface, 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val activeAccent = MaterialTheme.colorScheme.primary
    val inactiveStroke = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.48f else 0.34f)
    val activeStroke = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.92f else 0.85f)
    val highlightedStroke = MaterialTheme.colorScheme.onSurface
    val tooltipBg = MaterialTheme.colorScheme.primary
    val tooltipFg = MaterialTheme.colorScheme.onPrimary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(figureHeight)
            .clearAndSetSemantics {
                contentDescription = accessibleSummary
            }
            .testTag("anatomical_muscle_map"),
        contentAlignment = Alignment.Center,
    ) {
        val density = LocalDensity.current
        val boxWidthPx = with(density) { maxWidth.toPx() }
        val boxHeightPx = with(density) { maxHeight.toPx() }

        val loadedGeometry = geometry
        if (loadedGeometry == null) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            return@BoxWithConstraints
        }

        val visiblePaths = remember(loadedGeometry, pose) {
            when (pose) {
                AthletePose.Front -> loadedGeometry.paths.filter { !it.isBackHalf }
                AthletePose.Back -> loadedGeometry.paths.filter { it.isBackHalf }
            }
        }

        val tapModifier = if (interactive) {
            Modifier.pointerInput(loadedGeometry, pose, boxWidthPx, boxHeightPx, activations) {
                detectTapGestures { offset ->
                    val hit = hitTestMuscle(offset, loadedGeometry, pose, boxWidthPx, boxHeightPx)
                    if (hit != null && hit.muscleId != 0) {
                        latestHaptics.perform(FrostedHapticType.Selection)
                        val existingId = selectedTooltip?.muscleId
                        if (existingId == hit.muscleId) {
                            selectedTooltip = null
                        } else {
                            val act = ZyqonMuscleCatalog.effectiveActivation(
                                muscleId = hit.muscleId,
                                gender = gender,
                                activations = activations,
                            )
                            val name = ZyqonMuscleCatalog.nameById[hit.muscleId]
                                ?: hit.muscleSlug.replace('-', ' ').replaceFirstChar { it.uppercase() }
                            selectedTooltip = ZyqonMuscleTooltip(
                                muscleId = hit.muscleId,
                                name = name,
                                activationPercent = (act * 100f).roundToInt().coerceIn(0, 100),
                                anchorXFraction = (offset.x / boxWidthPx).coerceIn(0f, 1f),
                                anchorYFraction = (offset.y / boxHeightPx).coerceIn(0f, 1f),
                            )
                        }
                    } else {
                        selectedTooltip = null
                    }
                }
            }
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(tapModifier),
        ) {
            val vp = computeViewportTransform(loadedGeometry, pose, size.width, size.height)
            val contourStroke = Stroke(
                width = (1.5f / vp.scale).coerceIn(1.0f, 2.5f),
                join = StrokeJoin.Round,
            )
            val highlightStroke = Stroke(
                width = (2.4f / vp.scale).coerceIn(1.6f, 3.6f),
                join = StrokeJoin.Round,
            )

            val selectedId = selectedTooltip?.muscleId

            withTransform({
                translate(left = vp.offsetX, top = vp.offsetY)
                scale(scaleX = vp.scale, scaleY = vp.scale, pivot = Offset.Zero)
            }) {
                for (path in visiblePaths) {
                    val activation = ZyqonMuscleCatalog.effectiveActivation(
                        muscleId = path.muscleId,
                        gender = gender,
                        activations = activations,
                    ).coerceIn(0f, 1f)

                    val isHighlighted = selectedId != null && selectedId == path.muscleId
                    val isDimmed = selectedId != null && !isHighlighted

                    val visualWeight = if (path.muscleId != 0 && activation > 0f) {
                        (0.10f + 0.90f * activation).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val baseFill: Color = when {
                        path.muscleId == 0 -> headFill
                        activation <= 0f -> neutralFill
                        else -> lerp(neutralFill, activeAccent, visualWeight)
                    }

                    val finalFill: Color = when {
                        isDimmed && activation > 0f -> neutralFill
                        isHighlighted && activation <= 0f -> lerp(neutralFill, activeAccent, 0.45f)
                        else -> baseFill
                    }
                    val finalAlpha = if (isDimmed) 0.45f else 1f
                    val strokeColor = when {
                        isHighlighted -> highlightedStroke
                        activation > 0f && !isDimmed -> lerp(inactiveStroke, activeStroke, visualWeight)
                        else -> inactiveStroke
                    }
                    val strokeStyle = if (isHighlighted) highlightStroke else contourStroke

                    drawPath(
                        path = path.composePath,
                        color = finalFill,
                        alpha = finalAlpha,
                    )
                    drawPath(
                        path = path.composePath,
                        color = strokeColor,
                        alpha = finalAlpha,
                        style = strokeStyle,
                    )
                }
            }
        }

        val tooltip = selectedTooltip
        AnimatedVisibility(
            visible = tooltip != null,
            enter = if (reducedMotion) fadeIn(tween(1)) else fadeIn(tween(160)) + scaleIn(initialScale = 0.94f),
            exit = if (reducedMotion) fadeOut(tween(1)) else fadeOut(tween(140)) + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset {
                    if (tooltip == null) {
                        IntOffset.Zero
                    } else {
                        val x = (tooltip.anchorXFraction * boxWidthPx).roundToInt()
                        val y = (tooltip.anchorYFraction * boxHeightPx - with(density) { 46.dp.toPx() }).roundToInt()
                        IntOffset(
                            x = (x - with(density) { 64.dp.toPx() }.roundToInt())
                                .coerceIn(8, (boxWidthPx - with(density) { 148.dp.toPx() }).roundToInt().coerceAtLeast(8)),
                            y = y.coerceAtLeast(4),
                        )
                    }
                },
        ) {
            if (tooltip != null) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tooltipBg, CircleShape)
                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xxs + 2.dp)
                        .testTag("muscle_map_tooltip"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tooltip.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tooltipFg,
                    )
                    if (tooltip.activationPercent > 0) {
                        Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                        Text(
                            text = "${tooltip.activationPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = tooltipFg.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        if (showEmptyHint && interactive && tooltip == null) {
            Text(
                text = "Tap a muscle to inspect",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = FrostedSpacing.xxs),
            )
        }
    }
}
