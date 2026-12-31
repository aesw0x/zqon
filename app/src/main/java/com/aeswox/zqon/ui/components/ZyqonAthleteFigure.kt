package com.aeswox.zqon.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.BodyVisualStyle
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AthleteGender {
    Male,
    Female,
}

enum class AthletePose {
    Front,
    Back,
}

@DrawableRes
fun athleteModelDrawableRes(
    gender: AthleteGender,
    pose: AthletePose,
): Int = when (gender) {
    AthleteGender.Male -> when (pose) {
        AthletePose.Front -> R.drawable.model_male_front
        AthletePose.Back -> R.drawable.model_male_back
    }
    AthleteGender.Female -> when (pose) {
        AthletePose.Front -> R.drawable.model_female_front
        AthletePose.Back -> R.drawable.model_female_back
    }
}

@Immutable
data class ZyqonMuscleCallout(
    val muscle: String,
    val detail: String,
    val alignLeft: Boolean,
    val labelYFraction: Float,
    val anchorXOffsetDp: Dp,
    val anchorYFraction: Float,
    val isSecondary: Boolean = false,
    val onClick: (() -> Unit)? = null,
)

/**
 * Reusable frameless athlete model viewer supporting Male/Female & Front/Back views with
 * smooth bottom fade and optional muscle callout pins, or interactive anatomical muscle map.
 */
@Composable
fun ZyqonAthleteMuscleMap(
    gender: AthleteGender,
    pose: AthletePose,
    callouts: List<ZyqonMuscleCallout>,
    accessibleSummary: String,
    modifier: Modifier = Modifier,
    visualStyle: BodyVisualStyle = BodyVisualStyle.Model,
    activations: Map<Int, Float> = emptyMap(),
    figureHeight: Dp = 290.dp,
    muscleMapHeight: Dp = 368.dp,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val secondaryPinColor = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (isDark) 0.34f else 0.26f,
    )
    val animatedHeight by animateDpAsState(
        targetValue = if (visualStyle == BodyVisualStyle.MuscleMap) muscleMapHeight else figureHeight,
        animationSpec = if (reducedMotion) snap() else tween(260),
        label = "homeBodyVisualHeight",
    )
    val anchorScale = if (visualStyle == BodyVisualStyle.MuscleMap) {
        (muscleMapHeight / 368.dp).coerceIn(0.55f, 1.15f)
    } else {
        (figureHeight / 290.dp).coerceIn(0.55f, 1.15f)
    }

    AnimatedContent(
        targetState = visualStyle,
        transitionSpec = {
            val duration = if (reducedMotion) 1 else 260
            fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
        },
        label = "homeBodyVisualStyle",
        modifier = modifier
            .fillMaxWidth()
            .padding(top = FrostedSpacing.xxs)
            .height(animatedHeight),
    ) { style ->
        if (style == BodyVisualStyle.MuscleMap) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(muscleMapHeight),
            ) {
                ZyqonAnatomicalMuscleMap(
                    gender = gender,
                    pose = pose,
                    activations = activations,
                    accessibleSummary = accessibleSummary,
                    figureHeight = muscleMapHeight,
                    interactive = false,
                    showEmptyHint = false,
                )

                ZyqonMuscleCalloutsOverlay(
                    callouts = callouts,
                    primaryPinColor = MaterialTheme.colorScheme.primary,
                    secondaryPinColor = secondaryPinColor,
                    anchorScale = anchorScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(figureHeight)
                    .clearAndSetSemantics {
                        contentDescription = accessibleSummary
                    },
            ) {
                ZyqonAthleteModelImage(
                    gender = gender,
                    pose = pose,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(figureHeight),
                )

                ZyqonMuscleCalloutsOverlay(
                    callouts = callouts,
                    primaryPinColor = MaterialTheme.colorScheme.primary,
                    secondaryPinColor = secondaryPinColor,
                    anchorScale = anchorScale,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

/**
 * Unified body visual that switches smoothly between the 3D athlete model and the
 * vector anatomical muscle map while respecting gender, pose, and reduced motion.
 */
@Composable
fun ZyqonBodyVisual(
    gender: AthleteGender,
    visualStyle: BodyVisualStyle,
    pose: AthletePose,
    activations: Map<Int, Float>,
    accessibleSummary: String,
    modifier: Modifier = Modifier,
    figureHeight: Dp = 220.dp,
    muscleMapHeight: Dp = 368.dp,
    interactive: Boolean = false,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val animatedHeight by animateDpAsState(
        targetValue = if (visualStyle == BodyVisualStyle.MuscleMap) muscleMapHeight else figureHeight,
        animationSpec = if (reducedMotion) snap() else tween(260),
        label = "bodyVisualHeight",
    )

    AnimatedContent(
        targetState = visualStyle,
        transitionSpec = {
            val duration = if (reducedMotion) 1 else 260
            fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
        },
        label = "bodyVisualTransition",
        modifier = modifier
            .fillMaxWidth()
            .height(animatedHeight),
    ) { style ->
        if (style == BodyVisualStyle.MuscleMap) {
            ZyqonAnatomicalMuscleMap(
                gender = gender,
                pose = pose,
                activations = activations,
                accessibleSummary = accessibleSummary,
                figureHeight = muscleMapHeight,
                interactive = interactive,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(figureHeight)
                    .clearAndSetSemantics {
                        contentDescription = accessibleSummary
                    },
                contentAlignment = Alignment.Center,
            ) {
                ZyqonAthleteModelImage(
                    gender = gender,
                    pose = pose,
                    modifier = Modifier.size(figureHeight),
                )
            }
        }
    }
}

@Composable
fun ZyqonAthleteModelImage(
    gender: AthleteGender,
    pose: AthletePose,
    modifier: Modifier = Modifier,
    fadeStartFraction: Float = 0.74f,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val drawableRes = athleteModelDrawableRes(gender = gender, pose = pose)

    AnimatedContent(
        targetState = drawableRes,
        transitionSpec = {
            val duration = if (reducedMotion) 1 else 260
            fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
        },
        label = "athleteModelTransition",
        modifier = modifier,
    ) { resId ->
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black,
                                fadeStartFraction to Color.Black,
                                1.0f to Color.Transparent,
                            ),
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                },
        )
    }
}

@Composable
private fun ZyqonMuscleCalloutsOverlay(
    callouts: List<ZyqonMuscleCallout>,
    primaryPinColor: Color,
    secondaryPinColor: Color,
    anchorScale: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.24.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val detailStyle = labelStyle.copy(fontFeatureSettings = "tnum")
    val connectorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
    val haloColor = MaterialTheme.colorScheme.background
    val labelPositions = remember { mutableStateMapOf<String, Pair<Float, Float>>() }

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val defaultHalfHeightPx = with(density) { 16.dp.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val gapPx = 8.dp.toPx()
            val minLineLenPx = 4.dp.toPx()
            val strokeWidthPx = 1.dp.toPx()
            val haloRadiusPx = 4.5.dp.toPx()
            val dotRadiusPx = 3.dp.toPx()

            for (callout in callouts) {
                val key = "${callout.muscle}_${callout.alignLeft}"
                val dotX = size.width / 2f + callout.anchorXOffsetDp.toPx() * anchorScale
                val dotY = size.height * callout.anchorYFraction
                val labelY = size.height * callout.labelYFraction
                val measured = labelPositions[key]
                val dotColor = if (callout.isSecondary) secondaryPinColor else primaryPinColor

                if (measured != null) {
                    val edgeX = measured.first
                    val startX = if (callout.alignLeft) edgeX + gapPx else edgeX - gapPx
                    val hasRoom = if (callout.alignLeft) {
                        startX < dotX - minLineLenPx
                    } else {
                        startX > dotX + minLineLenPx
                    }
                    if (hasRoom) {
                        val dy = dotY - labelY
                        if (abs(dy) > 2f) {
                            val bendDist = (abs(dy) * 0.65f).coerceAtMost(abs(dotX - startX))
                            val elbowX = if (callout.alignLeft) dotX - bendDist else dotX + bendDist
                            val linePath = Path().apply {
                                moveTo(startX, labelY)
                                lineTo(elbowX, labelY)
                                lineTo(dotX, dotY)
                            }
                            drawPath(
                                path = linePath,
                                color = connectorColor,
                                style = Stroke(
                                    width = strokeWidthPx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        } else {
                            drawLine(
                                color = connectorColor,
                                start = Offset(startX, labelY),
                                end = Offset(dotX, dotY),
                                strokeWidth = strokeWidthPx,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }

                drawCircle(
                    color = haloColor,
                    radius = haloRadiusPx,
                    center = Offset(dotX, dotY),
                )
                drawCircle(
                    color = dotColor,
                    radius = dotRadiusPx,
                    center = Offset(dotX, dotY),
                )
            }
        }

        for (callout in callouts) {
            val key = "${callout.muscle}_${callout.alignLeft}"
            val halfH = labelPositions[key]?.second ?: defaultHalfHeightPx
            val alignment = if (callout.alignLeft) Alignment.TopStart else Alignment.TopEnd
            val horizontalAlign = if (callout.alignLeft) Alignment.Start else Alignment.End
            val textAlign = if (callout.alignLeft) TextAlign.Start else TextAlign.End

            Column(
                modifier = Modifier
                    .align(alignment)
                    .offset {
                        IntOffset(
                            x = 0,
                            y = (maxHeightPx * callout.labelYFraction - halfH)
                                .roundToInt()
                                .coerceAtLeast(0),
                        )
                    }
                    .widthIn(max = 88.dp)
                    .let { base ->
                        val click = callout.onClick
                        if (click != null) {
                            base
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .jellyClick(
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Tap,
                                    onClick = click,
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        } else {
                            base
                        }
                    }
                    .onGloballyPositioned { coords ->
                        val edgeX = if (callout.alignLeft) {
                            coords.positionInParent().x + coords.size.width.toFloat()
                        } else {
                            coords.positionInParent().x
                        }
                        val measuredHalfH = coords.size.height / 2f
                        val existing = labelPositions[key]
                        if (existing == null || existing.first != edgeX || existing.second != measuredHalfH) {
                            labelPositions[key] = edgeX to measuredHalfH
                        }
                    },
                horizontalAlignment = horizontalAlign,
            ) {
                Text(
                    text = callout.muscle,
                    style = labelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = textAlign,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = callout.detail,
                    style = detailStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
