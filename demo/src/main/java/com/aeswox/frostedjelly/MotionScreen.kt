package com.aeswox.frostedjelly

import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// MotionScreen – top-level screen
// ---------------------------------------------------------------------------

@Composable
fun MotionScreen(extraBottomClearance: Dp = 0.dp) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = Modifier
            .physicsBounceOverscroll()
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            top = FrostedSpacing.pageGutter,
            bottom = FrostedSpacing.bottomChromeClearance + navigationBottomInset + extraBottomClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        item {
            Text(
                text = stringResource(R.string.motion_section_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
            )
        }

        item { NumberPopInCard() }
        item { TextPopInCard() }
        item { SkeletonRevealCard() }
        item { PlusMenuMorphCard() }
        item { ToastRevealCard() }
        item { ListReorderCard() }
        item { NumberStepperCard() }
        item { ActivityRingsCard() }
        item { HeartRateEcgCard() }
    }
}

// ---------------------------------------------------------------------------
// Shared card shell using FrostedQuietCard
// ---------------------------------------------------------------------------

@Composable
private fun MotionCardShell(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FrostedSpacing.pageGutter),
    ) {
        content()
    }
}

@Composable
private fun CardLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun AnimateButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onSurface,
            contentColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            disabledContentColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = Modifier
            .height(FrostedSize.minimumTouchTarget)
            .jelly(interactionSource, scaleDownTo = 0.88f),
        interactionSource = interactionSource,
    ) {
        Text(
            text = stringResource(R.string.btn_animate),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

private fun reduceMotion(context: android.content.Context): Boolean =
    runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)

// ===========================================================================
// 1. NUMBER POP-IN
// ===========================================================================

private const val DIGIT_ENTER_DURATION_MS = 600f
private const val DIGIT_EXIT_DURATION_MS  = 155f
private const val DIGIT_ENTER_DELAY_MS    = 50f
private const val DIGIT_STAGGER_MS        = 40f
private const val DIGIT_START_SCALE       = 0.7f
private const val DIGIT_PEAK_SCALE        = 1.03f
private const val TOTAL_CYCLE_MS          = 730

@Immutable
private data class EnterKeyframe(
    val distFactor: Float, val liftFactor: Float, val scale: Float, val alpha: Float, val blurFactor: Float,
)
@Immutable
private data class ExitKeyframe(
    val exitDistFactor: Float, val scale: Float, val alpha: Float, val blurFactor: Float,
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
    val a = EnterKeyframes[idx]; val b = EnterKeyframes[idx + 1]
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
    val a = ExitKeyframes[idx]; val b = ExitKeyframes[idx + 1]
    return ExitKeyframe(
        exitDistFactor = lerp(a.exitDistFactor, b.exitDistFactor, frac),
        scale = lerp(a.scale, b.scale, frac),
        alpha = lerp(a.alpha, b.alpha, frac),
        blurFactor = lerp(a.blurFactor, b.blurFactor, frac),
    )
}

@Composable
private fun NumberPopInCard() {
    var numberValue by remember { mutableStateOf("65.78") }
    MotionCardShell {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FrostedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                CardLabel(stringResource(R.string.label_number_pop_in))
                Spacer(Modifier.height(4.dp))
                NumberPopInText(
                    value = numberValue,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            AnimateButton(onClick = {
                val whole = Random.nextInt(10, 100)
                val part = Random.nextInt(0, 100).toString().padStart(2, '0')
                val candidate = "$whole.$part"
                numberValue = if (candidate == numberValue) {
                    val altWhole = ((whole - 10 + 17) % 90) + 10; "$altWhole.$part"
                } else candidate
            })
        }
    }
}

@Composable
private fun NumberPopInText(value: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    var prevCommitted by remember { mutableStateOf(value) }
    var fromValue by remember { mutableStateOf(value) }
    var changeToken by remember { mutableIntStateOf(0) }
    if (prevCommitted != value) { fromValue = prevCommitted; prevCommitted = value; changeToken += 1 }
    val isAnimating = fromValue != value && !rm
    val cycleProgress = remember(changeToken) { Animatable(if (isAnimating) 0f else 1f) }
    LaunchedEffect(cycleProgress, isAnimating) { if (isAnimating) cycleProgress.animateTo(1f, tween(TOTAL_CYCLE_MS, easing = LinearEasing)) }
    SideEffect { if (rm) fromValue = value }
    val fontSizePx = with(density) { (if (style.fontSize.value > 0f) style.fontSize else 32.sp).toPx() }
    val distancePx = fontSizePx * 0.52f; val liftPx = fontSizePx * 0.125f
    val blurMaxPx = maxOf(fontSizePx * 0.067f, fontSizePx * 0.171f - 2.1f * density.density)
    var sameCount = 0
    while (sameCount < fromValue.length && sameCount < value.length && fromValue[sameCount] == value[sameCount]) sameCount++
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        value.forEachIndexed { i, ch ->
            if (i < sameCount || !ch.isDigit()) {
                Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1)
            } else {
                val fromEnd = value.length - 1 - i
                val staggerIndex = when (fromEnd) { 1 -> 1; 0 -> 2; else -> 0 }
                val oldIndex = fromValue.length - (value.length - i)
                val oldChar = fromValue.getOrNull(oldIndex)?.takeIf { it.isDigit() }
                val enterDelayMs = DIGIT_ENTER_DELAY_MS + staggerIndex * DIGIT_STAGGER_MS
                val exitDelayMs = staggerIndex * DIGIT_STAGGER_MS
                Box(contentAlignment = Alignment.Center) {
                    if (oldChar != null && isAnimating) {
                        Text(oldChar.toString(), style = style, color = color, softWrap = false, maxLines = 1,
                            modifier = Modifier.graphicsLayer {
                                val elapsedMs = cycleProgress.value * TOTAL_CYCLE_MS
                                val tOut = ((elapsedMs - exitDelayMs) / DIGIT_EXIT_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleExit(tOut)
                                transformOrigin = TransformOrigin.Center; translationY = (fontSizePx * 0.52f) * kf.exitDistFactor
                                scaleX = kf.scale; scaleY = kf.scale; alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                            })
                    }
                    Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1,
                        modifier = Modifier.graphicsLayer {
                            if (!isAnimating) { translationY = 0f; scaleX = 1f; scaleY = 1f; alpha = 1f; renderEffect = null }
                            else {
                                val elapsedMs = cycleProgress.value * TOTAL_CYCLE_MS
                                val tIn = ((elapsedMs - enterDelayMs) / DIGIT_ENTER_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleEnter(tIn)
                                transformOrigin = TransformOrigin.Center
                                translationY = distancePx * kf.distFactor + liftPx * kf.liftFactor
                                scaleX = kf.scale; scaleY = kf.scale; alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                            }
                        })
                }
            }
        }
    }
}

// ===========================================================================
// 2. TEXT POP-IN
// ===========================================================================

private const val TEXT_CHAR_STAGGER_MS    = 24f
private const val TEXT_MAX_STAGGER_STEPS  = 10
private val SamplePhrases = listOf(
    "Velvet Echo", "Velvet Static", "Solar Drift", "Solar Horizon",
    "Midnight Echo", "Midnight Signal", "Afterglow", "Quiet Orbit",
    "Silver Coast", "Glass Harbor",
)

@Composable
private fun TextPopInCard() {
    var phrase by remember { mutableStateOf(SamplePhrases.first()) }
    MotionCardShell {
        Row(
            modifier = Modifier.fillMaxWidth().padding(FrostedSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                CardLabel(stringResource(R.string.label_text_pop_in))
                Spacer(Modifier.height(4.dp))
                TextPopInText(
                    value = phrase,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            AnimateButton(onClick = {
                val candidates = SamplePhrases.filter { it != phrase }
                phrase = candidates[Random.nextInt(candidates.size)]
            })
        }
    }
}

@Composable
private fun TextPopInText(value: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    var prevCommitted by remember { mutableStateOf(value) }
    var fromValue by remember { mutableStateOf(value) }
    var changeToken by remember { mutableIntStateOf(0) }
    if (prevCommitted != value) { fromValue = prevCommitted; prevCommitted = value; changeToken += 1 }
    val isAnimating = fromValue != value && !rm
    var sameCount = 0
    while (sameCount < fromValue.length && sameCount < value.length && fromValue[sameCount] == value[sameCount]) sameCount++
    val changedNewCount = (value.length - sameCount).coerceAtLeast(0)
    val changedOldCount = (fromValue.length - sameCount).coerceAtLeast(0)
    val maxStagger = max(changedNewCount, changedOldCount).coerceAtMost(TEXT_MAX_STAGGER_STEPS)
    val totalDurationMs = (DIGIT_ENTER_DELAY_MS + maxStagger * TEXT_CHAR_STAGGER_MS + DIGIT_ENTER_DURATION_MS).toInt().coerceAtLeast(1)
    val cycleProgress = remember(changeToken) { Animatable(if (isAnimating) 0f else 1f) }
    LaunchedEffect(cycleProgress, isAnimating, totalDurationMs) { if (isAnimating) cycleProgress.animateTo(1f, tween(totalDurationMs, easing = LinearEasing)) }
    SideEffect { if (rm) fromValue = value }
    val fontSizePx = with(density) { (if (style.fontSize.value > 0f) style.fontSize else 24.sp).toPx() }
    val distancePx = fontSizePx * 0.52f; val liftPx = fontSizePx * 0.125f
    val blurMaxPx = maxOf(fontSizePx * 0.067f, fontSizePx * 0.171f - 2.1f * density.density)
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (isAnimating && fromValue.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                    layout(0, placeable.height) { placeable.placeRelative(0, 0) }
                }) {
                fromValue.forEachIndexed { i, ch ->
                    val isPrefixOrSpace = i < sameCount || ch == ' '
                    val staggerIdx = (i - sameCount).coerceIn(0, TEXT_MAX_STAGGER_STEPS)
                    val exitDelayMs = staggerIdx * TEXT_CHAR_STAGGER_MS
                    Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1,
                        modifier = Modifier.graphicsLayer {
                            if (isPrefixOrSpace) { alpha = 0f }
                            else {
                                val elapsedMs = cycleProgress.value * totalDurationMs
                                val tOut = ((elapsedMs - exitDelayMs) / DIGIT_EXIT_DURATION_MS).coerceIn(0f, 1f)
                                val kf = sampleExit(tOut)
                                transformOrigin = TransformOrigin.Center
                                translationY = (fontSizePx * 0.52f) * kf.exitDistFactor; scaleX = kf.scale; scaleY = kf.scale; alpha = kf.alpha
                                val blurPx = blurMaxPx * kf.blurFactor
                                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                            }
                        })
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            value.forEachIndexed { i, ch ->
                val isPrefixOrSpace = !isAnimating || i < sameCount || ch == ' '
                val staggerIdx = (i - sameCount).coerceIn(0, TEXT_MAX_STAGGER_STEPS)
                val enterDelayMs = DIGIT_ENTER_DELAY_MS + staggerIdx * TEXT_CHAR_STAGGER_MS
                Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        if (isPrefixOrSpace) { translationY = 0f; scaleX = 1f; scaleY = 1f; alpha = 1f; renderEffect = null }
                        else {
                            val elapsedMs = cycleProgress.value * totalDurationMs
                            val tIn = ((elapsedMs - enterDelayMs) / DIGIT_ENTER_DURATION_MS).coerceIn(0f, 1f)
                            val kf = sampleEnter(tIn)
                            transformOrigin = TransformOrigin.Center
                            translationY = distancePx * kf.distFactor + liftPx * kf.liftFactor; scaleX = kf.scale; scaleY = kf.scale; alpha = kf.alpha
                            val blurPx = blurMaxPx * kf.blurFactor
                            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.25f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                        }
                    })
            }
        }
    }
}

// ===========================================================================
// 3. SKELETON REVEAL
// ===========================================================================

private const val PULSE_DURATION_MS  = 1000
private const val PULSE_MIN_ALPHA    = 0.5f
private const val REVEAL_DURATION_MS = 400
private val CssEaseInOut = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f)

@Composable
private fun SkeletonRevealCard() {
    var replayToken by remember { mutableIntStateOf(1) }
    MotionCardShell {
        Column(modifier = Modifier.padding(FrostedSpacing.md)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CardLabel(stringResource(R.string.label_skeleton_reveal))
                AnimateButton(onClick = { replayToken += 1 })
            }
            Spacer(Modifier.height(14.dp))
            SkeletonRevealContainer(replayToken = replayToken, skeleton = { pulseAlphaProvider ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).graphicsLayer { alpha = pulseAlphaProvider() }.clip(CircleShape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth(0.58f).height(15.dp).graphicsLayer { alpha = pulseAlphaProvider() }.clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)))
                        Box(modifier = Modifier.fillMaxWidth(0.82f).height(12.dp).graphicsLayer { alpha = pulseAlphaProvider() }.clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)))
                    }
                }
            }, content = {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Text("🎵", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.label_skeleton_sample_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(3.dp))
                        Text(stringResource(R.string.label_skeleton_sample_subtitle), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            })
        }
    }
}

@Composable
private fun SkeletonRevealContainer(replayToken: Int, skeleton: @Composable (() -> Float) -> Unit, content: @Composable () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    val revealBlurPx = with(density) { 2.dp.toPx() }
    val pulseProgress  = remember(replayToken) { Animatable(0f) }
    val revealProgress = remember(replayToken) { Animatable(if (rm) 1f else 0f) }
    LaunchedEffect(replayToken, rm) {
        if (rm) { revealProgress.snapTo(1f); return@LaunchedEffect }
        pulseProgress.animateTo(1f, tween(PULSE_DURATION_MS, easing = LinearEasing))
        revealProgress.animateTo(1f, tween(REVEAL_DURATION_MS, easing = CssEaseInOut))
    }
    val pulseAlphaProvider: () -> Float = {
        val p = pulseProgress.value.coerceIn(0f, 1f)
        if (p <= 0.5f) lerp(1f, PULSE_MIN_ALPHA, CssEaseInOut.transform(p * 2f))
        else lerp(PULSE_MIN_ALPHA, 1f, CssEaseInOut.transform((p - 0.5f) * 2f))
    }
    Box(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().graphicsLayer {
            val r = revealProgress.value.coerceIn(0f, 1f); alpha = 1f - r
            val blurPx = revealBlurPx * r
            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
        }) { skeleton(pulseAlphaProvider) }
        Box(modifier = Modifier.fillMaxWidth().graphicsLayer {
            val r = revealProgress.value.coerceIn(0f, 1f); alpha = r
            val blurPx = revealBlurPx * (1f - r)
            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
        }) { content() }
    }
}

// ===========================================================================
// 4. PLUS-TO-MENU MORPH
// ===========================================================================

private const val MORPH_OPEN_DURATION_MS  = 350
private const val MORPH_CLOSE_DURATION_MS = 250
private const val MORPH_FADE_DURATION_MS  = 200
private val MorphOpenEase  = CubicBezierEasing(0.34f, 1.25f, 0.64f, 1.0f)
private val MorphCloseEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

@Composable
private fun PlusMenuMorphCard() {
    var isOpen by remember { mutableStateOf(false) }
    var selectedLabel by remember { mutableStateOf<String?>(null) }
    val newNoteLabel   = stringResource(R.string.menu_new_note)
    val shareLinkLabel = stringResource(R.string.menu_share_link)
    val duplicateLabel = stringResource(R.string.menu_duplicate)
    MotionCardShell {
        Column(modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isOpen, interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = { isOpen = false })
            .padding(FrostedSpacing.md)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CardLabel(stringResource(R.string.label_plus_menu_morph))
                selectedLabel?.let { label ->
                    Box(modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(stringResource(R.string.label_plus_menu_selected, label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(184.dp)) {
                Text(stringResource(R.string.label_plus_menu_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.align(Alignment.BottomStart).padding(end = 196.dp, bottom = 10.dp))
                MorphPlusMenu(isOpen = isOpen, onToggle = { isOpen = !isOpen }, onDismiss = { isOpen = false }, modifier = Modifier.align(Alignment.BottomEnd)) {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        MorphMenuItem(Icons.Filled.Edit, newNoteLabel, isOpen) { selectedLabel = newNoteLabel; isOpen = false }
                        MorphMenuItem(Icons.Filled.IosShare, shareLinkLabel, isOpen) { selectedLabel = shareLinkLabel; isOpen = false }
                        MorphMenuItem(Icons.Filled.ContentCopy, duplicateLabel, isOpen) { selectedLabel = duplicateLabel; isOpen = false }
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphPlusMenu(isOpen: Boolean, onToggle: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    BackHandler(enabled = isOpen) { onDismiss() }
    val boxProgress     = remember { Animatable(if (isOpen) 1f else 0f) }
    val contentProgress = remember { Animatable(if (isOpen) 1f else 0f) }
    val fadeProgress    = remember { Animatable(if (isOpen) 1f else 0f) }
    LaunchedEffect(isOpen, rm) {
        val target = if (isOpen) 1f else 0f
        if (rm) { boxProgress.snapTo(target); contentProgress.snapTo(target); fadeProgress.snapTo(target); return@LaunchedEffect }
        val boxDur = if (isOpen) MORPH_OPEN_DURATION_MS else MORPH_CLOSE_DURATION_MS
        val boxEase = if (isOpen) MorphOpenEase else MorphCloseEase
        launch { boxProgress.animateTo(target, tween(boxDur, easing = boxEase)) }
        launch { contentProgress.animateTo(target, tween(boxDur, easing = MorphCloseEase)) }
        launch { fadeProgress.animateTo(target, tween(MORPH_FADE_DURATION_MS, easing = MorphCloseEase)) }
    }
    val closedSizeDp = 40.dp; val openWidthDp = 183.dp; val openHeightDp = 172.dp
    val closedSizePx   = with(density) { closedSizeDp.toPx() }
    val openWidthPx    = with(density) { openWidthDp.toPx() }
    val openHeightPx   = with(density) { openHeightDp.toPx() }
    val closedRadiusPx = with(density) { 40.dp.toPx() }
    val openRadiusPx   = with(density) { 20.dp.toPx() }
    val slidePx        = with(density) { 40.dp.toPx() }
    val blurMaxPx      = with(density) { 2.dp.toPx() }
    val strokeWidthPx  = with(density) { 1.dp.toPx() }
    val clipPath = remember { Path() }
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val borderColor  = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    Box(modifier = modifier.size(openWidthDp, openHeightDp).drawWithContent {
        val b = boxProgress.value
        val curW = lerp(closedSizePx, openWidthPx, b).coerceAtLeast(closedSizePx)
        val curH = lerp(closedSizePx, openHeightPx, b).coerceAtLeast(closedSizePx)
        val curR = lerp(closedRadiusPx, openRadiusPx, b).coerceAtLeast(0f)
        val left = size.width - curW; val top = size.height - curH
        clipPath.rewind()
        clipPath.addRoundRect(RoundRect(left = left, top = top, right = size.width, bottom = size.height, cornerRadius = CornerRadius(curR, curR)))
        drawContext.canvas.save()
        drawContext.canvas.clipPath(clipPath)
        try {
            drawRect(color = surfaceColor, topLeft = Offset(left, top), size = Size(curW, curH))
            this@drawWithContent.drawContent()
        } finally {
            drawContext.canvas.restore()
        }
        drawPath(path = clipPath, color = borderColor, style = Stroke(width = strokeWidthPx))
    }, contentAlignment = Alignment.BottomEnd) {
        Box(modifier = Modifier.fillMaxSize().graphicsLayer {
            val c = contentProgress.value; val f = fadeProgress.value.coerceIn(0f, 1f)
            alpha = f; translationX = lerp(slidePx, 0f, c)
            val s = lerp(0.97f, 1f, c); scaleX = s; scaleY = s; transformOrigin = TransformOrigin.Center
            val blurPx = blurMaxPx * (1f - f)
            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
        }) { content() }
        Box(modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp).minimumInteractiveComponentSize().size(48.dp).graphicsLayer {
            val c = contentProgress.value; val f = fadeProgress.value.coerceIn(0f, 1f)
            alpha = 1f - f; translationX = -slidePx * c
            val blurPx = blurMaxPx * f
            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
        }.clip(CircleShape).clickable(role = Role.Button, onClick = onToggle).semantics { contentDescription = "Open menu"; if (isOpen) invisibleToUser() }, contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(20.dp).graphicsLayer {
                val c = contentProgress.value; val s = lerp(1f, 0.97f, c)
                scaleX = s; scaleY = s; rotationZ = 45f * c
            }) {
                val stroke = 1.75.dp.toPx(); val inset = 4.dp.toPx()
                val cx = size.width * 0.5f; val cy = size.height * 0.5f
                drawLine(color = Color.White, start = Offset(cx, inset), end = Offset(cx, size.height - inset), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(inset, cy), end = Offset(size.width - inset, cy), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun MorphMenuItem(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

// ===========================================================================
// 5. TOAST REVEAL
// ===========================================================================

private const val TOAST_OPEN_DURATION_MS  = 350
private const val TOAST_CLOSE_DURATION_MS = 250
private const val TOAST_CLOSED_SCALE      = 0.97f
private val ToastEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

@Composable
private fun ToastRevealCard() {
    var isOpen by remember { mutableStateOf(false) }
    MotionCardShell {
        Column(modifier = Modifier.padding(FrostedSpacing.md)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CardLabel(stringResource(R.string.label_toast_reveal))
                AnimateButton(onClick = { isOpen = !isOpen })
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp), contentAlignment = Alignment.Center) {
                ToastContainer(isOpen = isOpen, modifier = Modifier.fillMaxWidth()) {
                    val toastShape = RoundedCornerShape(16.dp)
                    Row(modifier = Modifier.fillMaxWidth().clip(toastShape).background(MaterialTheme.colorScheme.surfaceContainer).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), toastShape).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.toast_sample_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(stringResource(R.string.toast_sample_subtitle), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToastContainer(isOpen: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    val distancePx = with(density) { 16.dp.toPx() }
    val blurMaxPx  = with(density) { 2.dp.toPx() }
    val progress = remember { Animatable(if (isOpen) 1f else 0f) }
    LaunchedEffect(isOpen, rm) {
        val target = if (isOpen) 1f else 0f
        if (rm) { progress.snapTo(target); return@LaunchedEffect }
        progress.animateTo(target, tween(if (isOpen) TOAST_OPEN_DURATION_MS else TOAST_CLOSE_DURATION_MS, easing = ToastEase))
    }
    Box(modifier = modifier.semantics { if (isOpen) liveRegion = LiveRegionMode.Polite else invisibleToUser() }.graphicsLayer {
        val p = progress.value.coerceIn(0f, 1f); alpha = p
        translationY = lerp(distancePx, 0f, p); val s = lerp(TOAST_CLOSED_SCALE, 1f, p); scaleX = s; scaleY = s; transformOrigin = TransformOrigin.Center
        val blurPx = blurMaxPx * (1f - p)
        renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.15f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
    }) { content() }
}

// ===========================================================================
// 6. LIST REORDER
// ===========================================================================

@Immutable
private data class ReorderEntry(val id: String, val badgeNumber: String, val titleRes: Int, val subtitleRes: Int, val gradientStart: Color, val gradientEnd: Color)

private val DefaultReorderEntries = listOf(
    ReorderEntry("r1", "01", R.string.reorder_item_1_title, R.string.reorder_item_1_subtitle, Color(0xFFFDE68A), Color(0xFFD97706)),
    ReorderEntry("r2", "02", R.string.reorder_item_2_title, R.string.reorder_item_2_subtitle, Color(0xFF93C5FD), Color(0xFF1D4ED8)),
    ReorderEntry("r3", "03", R.string.reorder_item_3_title, R.string.reorder_item_3_subtitle, Color(0xFFFDA4AF), Color(0xFFBE123C)),
    ReorderEntry("r4", "04", R.string.reorder_item_4_title, R.string.reorder_item_4_subtitle, Color(0xFF6EE7B7), Color(0xFF047857)),
)
private val ReorderItemHeightDp = 60.dp
private val ReorderItemGapDp    = 8.dp
private val ReorderSpring = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)

@Composable
private fun ListReorderCard() {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val rm = remember(context) { reduceMotion(context) }
    var items by remember { mutableStateOf(DefaultReorderEntries) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val itemHeightPx = with(density) { ReorderItemHeightDp.toPx() }
    val gapPx = with(density) { ReorderItemGapDp.toPx() }
    val stridePx = itemHeightPx + gapPx
    val totalHeightDp = ReorderItemHeightDp * items.size + ReorderItemGapDp * (items.size - 1)
    val latestItems by rememberUpdatedState(items)
    MotionCardShell {
        Column(modifier = Modifier.padding(FrostedSpacing.md)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CardLabel(stringResource(R.string.label_list_reorder))
                AnimateButton(enabled = draggingId == null, onClick = { items = derangeList(items) })
            }
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(totalHeightDp)) {
                items.forEachIndexed { index, entry ->
                    key(entry.id) {
                        val isDragged = draggingId == entry.id
                        val targetY = index * stridePx
                        val animatedY = remember { Animatable(targetY) }
                        var wasDragged by remember { mutableStateOf(false) }
                        LaunchedEffect(index, isDragged, rm) {
                            if (isDragged) { wasDragged = true; return@LaunchedEffect }
                            if (wasDragged) { wasDragged = false; animatedY.snapTo(dragOffsetY) }
                            if (rm) animatedY.snapTo(targetY) else animatedY.animateTo(targetY, ReorderSpring)
                        }
                        val liftScale by animateFloatAsState(if (isDragged) 1.025f else 1f, spring(dampingRatio = 0.8f, stiffness = 460f), label = "reorderScale")
                        val rowShape = RoundedCornerShape(16.dp)
                        Row(modifier = Modifier.fillMaxWidth().height(ReorderItemHeightDp).zIndex(if (isDragged) 2f else 0f).graphicsLayer {
                            translationY = if (isDragged) dragOffsetY else animatedY.value; scaleX = liftScale; scaleY = liftScale; transformOrigin = TransformOrigin.Center
                        }.clip(rowShape).background(if (isDragged) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer).border(1.dp, if (isDragged) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), rowShape).clickable(role = Role.Button, onClick = {
                            val currentIdx = items.indexOfFirst { it.id == entry.id }
                            if (currentIdx > 0) items = moveListItem(items, currentIdx, 0)
                            else if (currentIdx == 0 && items.size > 1) items = moveListItem(items, 0, items.lastIndex)
                        }).padding(start = 12.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(entry.gradientStart, entry.gradientEnd))), contentAlignment = Alignment.Center) {
                                Text(entry.badgeNumber, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(entry.titleRes), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Text(stringResource(entry.subtitleRes), style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.DragHandle, contentDescription = null, tint = if (isDragged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                items.indices.forEach { slotIndex ->
                    key("handle_slot_$slotIndex") {
                        val slotEntry = items[slotIndex]
                        val slotTitle = stringResource(slotEntry.titleRes)
                        val handleDesc = stringResource(R.string.cd_drag_reorder_handle, slotTitle)
                        val slotTopDp = (ReorderItemHeightDp + ReorderItemGapDp) * slotIndex
                        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = slotTopDp, end = 6.dp).minimumInteractiveComponentSize().size(width = 48.dp, height = ReorderItemHeightDp).zIndex(3f).semantics { contentDescription = handleDesc }.pointerInput(slotIndex) {
                            var activeDragStartY = 0f; var activeDeltaY = 0f
                            detectVerticalDragGestures(
                                onDragStart = {
                                    val picked = latestItems.getOrNull(slotIndex) ?: return@detectVerticalDragGestures
                                    draggingId = picked.id; activeDragStartY = slotIndex * stridePx; activeDeltaY = 0f; dragOffsetY = activeDragStartY
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    val activeId = draggingId ?: return@detectVerticalDragGestures
                                    change.consume(); activeDeltaY += dragAmount
                                    val maxOffset = (latestItems.lastIndex * stridePx).coerceAtLeast(0f)
                                    dragOffsetY = (activeDragStartY + activeDeltaY).coerceIn(0f, maxOffset)
                                    val currentIdx = latestItems.indexOfFirst { it.id == activeId }
                                    val targetSlot = ((dragOffsetY + stridePx * 0.5f) / stridePx).toInt().coerceIn(0, latestItems.lastIndex)
                                    if (currentIdx != -1 && targetSlot != currentIdx) { items = moveListItem(latestItems, currentIdx, targetSlot); haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                },
                                onDragEnd = { draggingId = null },
                                onDragCancel = { draggingId = null },
                            )
                        })
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.label_list_reorder_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
    }
}

private fun <T> moveListItem(list: List<T>, fromIndex: Int, toIndex: Int): List<T> {
    if (fromIndex == toIndex || fromIndex !in list.indices || toIndex !in list.indices) return list
    val mutable = list.toMutableList(); val item = mutable.removeAt(fromIndex); mutable.add(toIndex, item); return mutable
}
private fun derangeList(list: List<ReorderEntry>): List<ReorderEntry> {
    if (list.size <= 1) return list
    repeat(16) {
        val candidate = list.shuffled()
        if (candidate.indices.all { idx -> candidate[idx].id != list[idx].id }) return candidate
    }
    return list.drop(1) + list.first()
}

// ===========================================================================
// 7. NUMBER STEPPER
// ===========================================================================

private const val STEPPER_MIN     = 1
private const val STEPPER_MAX     = 12
private const val STEPPER_INITIAL = 2

@Composable
private fun NumberStepperCard() {
    var value by remember { mutableIntStateOf(STEPPER_INITIAL) }
    MotionCardShell {
        Row(modifier = Modifier.fillMaxWidth().padding(FrostedSpacing.md), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                CardLabel(stringResource(R.string.label_number_stepper))
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.label_stepper_guests), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(stringResource(R.string.label_stepper_subtitle, STEPPER_MIN, STEPPER_MAX), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val valueStatusDesc = stringResource(R.string.cd_stepper_guests_value, value)
            Row(modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape).padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                StepperButton(icon = Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_stepper_decrease), enabled = value > STEPPER_MIN) { if (value > STEPPER_MIN) value -= 1 }
                Box(modifier = Modifier.defaultMinSize(minWidth = 44.dp).padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite; contentDescription = valueStatusDesc }, contentAlignment = Alignment.Center) {
                    NumberPopInText(value = value.toString(), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurface)
                }
                StepperButton(icon = Icons.Filled.Add, contentDescription = stringResource(R.string.cd_stepper_increase), enabled = value < STEPPER_MAX) { if (value < STEPPER_MAX) value += 1 }
            }
        }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, contentDescription: String, enabled: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(if (enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.15f else 0.06f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
        }
    }
}

// ===========================================================================
// 8. ACTIVITY RINGS
// ===========================================================================

private const val RING_SWEEP_DURATION_MS = 780
private const val RING_STAGGER_MS = 75L
private val RingSweepEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

private data class FitnessSnapshot(val moveKcal: Int, val exerciseMin: Int, val standHrs: Int) {
    val moveProgress:     Float get() = (moveKcal.toFloat()     / 600f).coerceIn(0.08f, 1.18f)
    val exerciseProgress: Float get() = (exerciseMin.toFloat()  / 45f).coerceIn(0.08f, 1.18f)
    val standProgress:    Float get() = (standHrs.toFloat()     / 12f).coerceIn(0.08f, 1.18f)
}

@Composable
private fun ActivityRingsCard() {
    var snapshot by remember { mutableStateOf(FitnessSnapshot(470, 38, 9)) }
    var replayToken by remember { mutableIntStateOf(1) }
    MotionCardShell {
        Column(modifier = Modifier.padding(FrostedSpacing.md)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CardLabel(stringResource(R.string.label_activity_rings))
                AnimateButton(onClick = {
                    snapshot = FitnessSnapshot(nextDistinctInt(snapshot.moveKcal, 220, 690, 10), nextDistinctInt(snapshot.exerciseMin, 14, 52, 1), nextDistinctInt(snapshot.standHrs, 4, 13, 1))
                    replayToken += 1
                })
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                ConcentricRings(snapshot.moveProgress, snapshot.exerciseProgress, snapshot.standProgress, replayToken, modifier = Modifier.size(132.dp).semantics { contentDescription = "Activity rings" })
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FitnessMetricRow(stringResource(R.string.ring_move),     snapshot.moveKcal.toString(),     stringResource(R.string.unit_kcal), Color(0xFFFDA4AF))
                    FitnessMetricRow(stringResource(R.string.ring_exercise), snapshot.exerciseMin.toString(),  stringResource(R.string.unit_min),  Color(0xFF6EE7B7))
                    FitnessMetricRow(stringResource(R.string.ring_stand),    snapshot.standHrs.toString(),     stringResource(R.string.unit_hrs),  Color(0xFF93C5FD))
                }
            }
        }
    }
}

@Composable
private fun ConcentricRings(moveProgress: Float, exerciseProgress: Float, standProgress: Float, replayToken: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val rm = remember(context) { reduceMotion(context) }
    val outerAnim  = remember(replayToken) { Animatable(if (rm) moveProgress     else 0f) }
    val middleAnim = remember(replayToken) { Animatable(if (rm) exerciseProgress else 0f) }
    val innerAnim  = remember(replayToken) { Animatable(if (rm) standProgress    else 0f) }
    LaunchedEffect(replayToken, rm) {
        if (rm) { outerAnim.snapTo(moveProgress); middleAnim.snapTo(exerciseProgress); innerAnim.snapTo(standProgress); return@LaunchedEffect }
        launch { outerAnim.animateTo(moveProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase)) }
        launch { delay(RING_STAGGER_MS); middleAnim.animateTo(exerciseProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase)) }
        launch { delay(RING_STAGGER_MS * 2); innerAnim.animateTo(standProgress, tween(RING_SWEEP_DURATION_MS, easing = RingSweepEase)) }
    }
    Canvas(modifier = modifier) {
        val minDim = size.minDimension; val strokeWidth = minDim * 0.115f; val ringGap = minDim * 0.032f; val ringStep = strokeWidth + ringGap
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val outerRadius  = (minDim * 0.5f) - strokeWidth * 0.5f - minDim * 0.04f
        val middleRadius = outerRadius - ringStep; val innerRadius = middleRadius - ringStep
        drawGlowingRing(center, outerRadius,  strokeWidth, outerAnim.value,  Color(0xFFFDA4AF), Color(0xFFBE123C))
        drawGlowingRing(center, middleRadius, strokeWidth, middleAnim.value, Color(0xFF6EE7B7), Color(0xFF047857))
        drawGlowingRing(center, innerRadius,  strokeWidth, innerAnim.value,  Color(0xFF93C5FD), Color(0xFF1D4ED8))
    }
}

private fun DrawScope.drawGlowingRing(center: Offset, radius: Float, strokeWidth: Float, progress: Float, startColor: Color, endColor: Color) {
    if (radius <= 0f) return
    val arcTopLeft = Offset(center.x - radius, center.y - radius); val arcSize = Size(radius * 2f, radius * 2f)
    drawCircle(color = endColor.copy(alpha = 0.14f), radius = radius, center = center, style = Stroke(width = strokeWidth))
    val cp = progress.coerceAtLeast(0f); if (cp <= 0.002f) return
    val sweepDegrees = cp * 360f
    val arcBrush = Brush.sweepGradient(0.0f to startColor, 0.65f to endColor, 0.95f to endColor, 1.0f to startColor, center = center)
    withTransform({ rotate(degrees = -90f, pivot = center) }) {
        if (sweepDegrees <= 360f) {
            drawArc(brush = arcBrush, startAngle = 0f, sweepAngle = sweepDegrees, useCenter = false, topLeft = arcTopLeft, size = arcSize, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        } else {
            drawArc(brush = arcBrush, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = arcTopLeft, size = arcSize, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
            val overlapSweep = (sweepDegrees - 360f).coerceIn(1f, 340f)
            drawArc(color = Color.Black.copy(alpha = 0.42f), startAngle = (overlapSweep - 10f), sweepAngle = 16f, useCenter = false, topLeft = arcTopLeft, size = arcSize, style = Stroke(width = strokeWidth * 1.15f, cap = StrokeCap.Round))
            drawArc(brush = arcBrush, startAngle = 0f, sweepAngle = overlapSweep, useCenter = false, topLeft = arcTopLeft, size = arcSize, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
        val tipAngleRad = (sweepDegrees.coerceAtMost(700f) * PI / 180.0)
        val tipCenter = Offset(center.x + radius * cos(tipAngleRad).toFloat(), center.y + radius * sin(tipAngleRad).toFloat())
        val glowAlpha = (cp / 0.12f).coerceIn(0f, 1f); val glowRadius = strokeWidth * 1.35f
        drawCircle(brush = Brush.radialGradient(0.0f to endColor.copy(alpha = 0.55f * glowAlpha), 0.45f to endColor.copy(alpha = 0.22f * glowAlpha), 1.0f to Color.Transparent, center = tipCenter, radius = glowRadius), radius = glowRadius, center = tipCenter)
        drawCircle(color = Color.White.copy(alpha = 0.72f * glowAlpha), radius = strokeWidth * 0.22f, center = tipCenter)
    }
}

@Composable
private fun FitnessMetricRow(label: String, valueText: String, unit: String, dotColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            NumberPopInText(valueText, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.width(4.dp))
            Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 2.dp))
        }
    }
}

private fun nextDistinctInt(current: Int, min: Int, maxInclusive: Int, step: Int): Int {
    val span = ((maxInclusive - min) / step) + 1; if (span <= 1) return min
    val candidate = min + Random.nextInt(span) * step; if (candidate != current) return candidate
    val shifted = candidate + step * 3
    return if (shifted <= maxInclusive) shifted else min + ((shifted - min) % (span * step))
}

// ===========================================================================
// 9. HEART RATE ECG
// ===========================================================================

private const val DROPDOWN_OPEN_MS    = 250
private const val DROPDOWN_CLOSE_MS   = 150
private const val DROPDOWN_PRE_SCALE  = 0.97f
private const val DROPDOWN_CLOSE_SCALE = 0.99f
private val SmoothOutEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
private const val BPM_DIGIT_DUR_MS    = 500f
private const val BPM_DIGIT_STAGGER   = 70f
private val BpmDigitEase = CubicBezierEasing(0.34f, 1.45f, 0.64f, 1.0f)
private const val PRESS_SCALE         = 0.95f
private const val PRESS_DURATION_MS   = 150
private const val ECG_RESTING_DUR_SEC = 2.4f
private const val ECG_ACTIVE_DUR_SEC  = 1.4f
private const val BPM_TICK_INTERVAL   = 3200L
private val PulseRed = Color(0xFFEC4A4A)

private enum class HrMode { RESTING, ACTIVE }

@Composable
private fun HeartRateEcgCard() {
    var mode by remember { mutableStateOf(HrMode.RESTING) }
    var bpm  by remember { mutableIntStateOf(72) }
    var isMenuOpen by remember { mutableStateOf(false) }
    val latestMode by rememberUpdatedState(mode)
    fun triggerTick(m: HrMode = latestMode) {
        val min = if (m == HrMode.RESTING) 64 else 105; val maxEx = if (m == HrMode.RESTING) 82 else 128
        var next = min + Random.nextInt(maxEx - min); if (next == bpm) next += 1; bpm = next
    }
    LaunchedEffect(Unit) { while (true) { delay(BPM_TICK_INTERVAL); triggerTick() } }
    BackHandler(enabled = isMenuOpen) { isMenuOpen = false }
    MotionCardShell {
        Box(modifier = Modifier.fillMaxWidth().then(if (isMenuOpen) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = { isMenuOpen = false }) else Modifier).padding(start = FrostedSpacing.md, end = FrostedSpacing.md, top = FrostedSpacing.md, bottom = FrostedSpacing.lg)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CardLabel(stringResource(R.string.label_ecg_card_kicker))
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().zIndex(2f), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    val backLabel = stringResource(R.string.cd_back)
                    HrIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, backLabel) { isMenuOpen = false; mode = HrMode.RESTING; triggerTick(HrMode.RESTING) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.label_heart_rate), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box(modifier = Modifier.clip(CircleShape).background(if (mode == HrMode.ACTIVE) PulseRed.copy(alpha = 0.16f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)).border(1.dp, if (mode == HrMode.ACTIVE) PulseRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Text(stringResource(if (mode == HrMode.RESTING) R.string.mode_resting else R.string.mode_active), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = if (mode == HrMode.ACTIVE) PulseRed else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val menuLabel = stringResource(R.string.cd_heart_rate_menu)
                    HrIconButton(Icons.Filled.MoreHoriz, menuLabel) { isMenuOpen = !isMenuOpen }
                }
                Spacer(Modifier.height(10.dp))
                val bpmDescription = "$bpm ${stringResource(R.string.unit_bpm)}"
                Row(modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite; contentDescription = bpmDescription }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                    HrBpmText(bpm.toString(), style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp, lineHeight = 64.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.alignByBaseline())
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.unit_bpm), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.alignByBaseline())
                }
                Spacer(Modifier.height(10.dp))
                EcgChart(mode = mode, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Text(stringResource(R.string.label_core_strength), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    val unit = stringResource(R.string.unit_sec_sqt)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HrStatCol(stringResource(R.string.stat_current), "1.6", unit, Modifier.weight(1f))
                        HrStatCol(stringResource(R.string.stat_average), "2.2", unit, Modifier.weight(1f))
                        HrStatCol(stringResource(R.string.stat_max),     "4.2", unit, Modifier.weight(1f))
                    }
                }
            }
            HrModeDropdown(isOpen = isMenuOpen, selectedMode = mode, onSelectMode = { chosen -> mode = chosen; isMenuOpen = false; triggerTick(chosen) }, modifier = Modifier.align(Alignment.TopEnd).padding(top = 64.dp).zIndex(4f))
        }
    }
}

@Composable
private fun HrIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    val context = LocalContext.current
    val rm = remember(context) { reduceMotion(context) }
    val scaleAnim = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    Box(modifier = Modifier.minimumInteractiveComponentSize().size(48.dp).graphicsLayer { val s = scaleAnim.value; scaleX = s; scaleY = s }.pointerInput(rm) {
        awaitPointerEventScope {
            while (true) {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (rm) continue
                val t0 = System.currentTimeMillis()
                val job = scope.launch { scaleAnim.animateTo(PRESS_SCALE, tween(PRESS_DURATION_MS, easing = SmoothOutEase)) }
                while (true) { val ev = awaitPointerEvent(PointerEventPass.Initial); if (ev.changes.all { !it.pressed }) break }
                val rem = (PRESS_DURATION_MS - (System.currentTimeMillis() - t0)).coerceAtLeast(0L)
                scope.launch { if (rem > 0L) delay(rem); job.cancel(); scaleAnim.animateTo(1f, tween(PRESS_DURATION_MS, easing = SmoothOutEase)) }
            }
        }
    }.clip(CircleShape).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HrModeDropdown(isOpen: Boolean, selectedMode: HrMode, onSelectMode: (HrMode) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val rm = remember(context) { reduceMotion(context) }
    val scaleAnim = remember { Animatable(if (isOpen) 1f else DROPDOWN_PRE_SCALE) }
    val alphaAnim = remember { Animatable(if (isOpen) 1f else 0f) }
    LaunchedEffect(isOpen, rm) {
        if (rm) { scaleAnim.snapTo(if (isOpen) 1f else DROPDOWN_PRE_SCALE); alphaAnim.snapTo(if (isOpen) 1f else 0f); return@LaunchedEffect }
        if (isOpen) {
            scaleAnim.snapTo(DROPDOWN_PRE_SCALE)
            launch { scaleAnim.animateTo(1f, tween(DROPDOWN_OPEN_MS, easing = SmoothOutEase)) }
            launch { alphaAnim.animateTo(1f, tween(DROPDOWN_OPEN_MS, easing = SmoothOutEase)) }
        } else {
            launch { scaleAnim.animateTo(DROPDOWN_CLOSE_SCALE, tween(DROPDOWN_CLOSE_MS, easing = SmoothOutEase)); scaleAnim.snapTo(DROPDOWN_PRE_SCALE) }
            launch { alphaAnim.animateTo(0f, tween(DROPDOWN_CLOSE_MS, easing = SmoothOutEase)) }
        }
    }
    val shape = RoundedCornerShape(12.dp)
    Column(modifier = modifier.width(132.dp).graphicsLayer { transformOrigin = TransformOrigin(1f, 0f); val s = scaleAnim.value; scaleX = s; scaleY = s; alpha = alphaAnim.value }.clip(shape).background(MaterialTheme.colorScheme.surfaceContainer).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), shape).padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        HrDropdownItem(stringResource(R.string.mode_resting), selectedMode == HrMode.RESTING, isOpen) { onSelectMode(HrMode.RESTING) }
        HrDropdownItem(stringResource(R.string.mode_active),  selectedMode == HrMode.ACTIVE,  isOpen) { onSelectMode(HrMode.ACTIVE) }
    }
}

@Composable
private fun HrDropdownItem(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(8.dp)).background(if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f) else Color.Transparent).then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier).then(if (!enabled) Modifier.semantics { invisibleToUser() } else Modifier).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal), color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
        if (selected) Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PulseRed))
    }
}

@Composable
private fun HrBpmText(value: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rm = remember(context) { reduceMotion(context) }
    var prevCommitted by remember { mutableStateOf(value) }
    var fromValue by remember { mutableStateOf(value) }
    var changeToken by remember { mutableIntStateOf(0) }
    if (prevCommitted != value) { fromValue = prevCommitted; prevCommitted = value; changeToken += 1 }
    val isAnimating = fromValue != value && !rm
    var sameCount = 0
    while (sameCount < fromValue.length && sameCount < value.length && fromValue[sameCount] == value[sameCount]) sameCount++
    val totalCycleMs = (BPM_DIGIT_DUR_MS + 2f * BPM_DIGIT_STAGGER).toInt()
    val cycleProgress = remember(changeToken) { Animatable(if (isAnimating) 0f else 1f) }
    LaunchedEffect(cycleProgress, isAnimating) { if (isAnimating) cycleProgress.animateTo(1f, tween(totalCycleMs, easing = LinearEasing)) }
    SideEffect { if (rm) fromValue = value }
    val distancePx = with(density) { 8.dp.toPx() }
    val blurMaxPx  = with(density) { 2.dp.toPx() }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        value.forEachIndexed { i, ch ->
            val staggerIndex = when (i) { value.length - 2 -> 1; value.length - 1 -> 2; else -> 0 }
            val delayMs = staggerIndex * BPM_DIGIT_STAGGER; val shouldAnimate = isAnimating && i >= sameCount
            Text(ch.toString(), style = style, color = color, softWrap = false, maxLines = 1, modifier = Modifier.graphicsLayer {
                if (!shouldAnimate) { translationY = 0f; alpha = 1f; renderEffect = null }
                else {
                    val elapsedMs = cycleProgress.value * totalCycleMs; val rawT = ((elapsedMs - delayMs) / BPM_DIGIT_DUR_MS).coerceIn(0f, 1f)
                    val eased = BpmDigitEase.transform(rawT); translationY = lerp(distancePx, 0f, eased); alpha = rawT
                    val blurPx = blurMaxPx * (1f - rawT)
                    renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.2f) BlurEffect(blurPx, blurPx, TileMode.Decal) else null
                }
            })
        }
    }
}

@Composable
private fun EcgChart(mode: HrMode, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val rm = remember(context) { reduceMotion(context) }
    val latestMode by rememberUpdatedState(mode)
    val sweepPhaseState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(rm) {
        if (rm) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val durSec = if (latestMode == HrMode.RESTING) ECG_RESTING_DUR_SEC else ECG_ACTIVE_DUR_SEC
                    sweepPhaseState.floatValue = (sweepPhaseState.floatValue + dtSec / durSec) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }
    val chartShape = RoundedCornerShape(12.dp)
    val fullPath    = remember { Path() }
    val trailSeg    = remember { Path() }
    val pathMeasure = remember { PathMeasure() }
    val bgColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.035f)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    Box(modifier = modifier.height(96.dp).clip(chartShape).background(bgColor)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)) {
            val w = size.width; val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val gridStroke = 1.dp.toPx()
            for (i in 1 until 10) { val x = w * (i * 26f / 260f); drawLine(gridColor, Offset(x, 0f), Offset(x, h), gridStroke) }
            for (j in 1 until 4) { val y = h * (j * 20f / 80f); drawLine(gridColor, Offset(0f, y), Offset(w, y), gridStroke) }
            fun sx(vx: Float) = (vx / 260f) * w
            fun sy(vy: Float) = (vy / 80f) * h
            fullPath.rewind()
            fullPath.moveTo(sx(0f), sy(40f)); fullPath.lineTo(sx(40f), sy(40f)); fullPath.lineTo(sx(46f), sy(40f))
            fullPath.lineTo(sx(52f), sy(12f)); fullPath.lineTo(sx(58f), sy(62f)); fullPath.lineTo(sx(64f), sy(40f))
            fullPath.lineTo(sx(70f), sy(44f)); fullPath.lineTo(sx(76f), sy(40f)); fullPath.lineTo(sx(120f), sy(40f))
            fullPath.lineTo(sx(126f), sy(40f)); fullPath.lineTo(sx(132f), sy(12f)); fullPath.lineTo(sx(138f), sy(62f))
            fullPath.lineTo(sx(144f), sy(40f)); fullPath.lineTo(sx(150f), sy(44f)); fullPath.lineTo(sx(156f), sy(40f))
            fullPath.lineTo(sx(200f), sy(40f)); fullPath.lineTo(sx(206f), sy(40f)); fullPath.lineTo(sx(212f), sy(12f))
            fullPath.lineTo(sx(218f), sy(62f)); fullPath.lineTo(sx(224f), sy(40f)); fullPath.lineTo(sx(230f), sy(44f))
            fullPath.lineTo(sx(236f), sy(40f)); fullPath.lineTo(sx(260f), sy(40f))
            val trailStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (rm) { drawPath(fullPath, PulseRed, style = trailStroke); return@Canvas }
            drawPath(fullPath, PulseRed.copy(alpha = 0.12f), style = trailStroke)
            pathMeasure.setPath(fullPath, forceClosed = false); val totalLen = pathMeasure.length; if (totalLen <= 0f) return@Canvas
            val phase = sweepPhaseState.floatValue; val rawEnd = (phase * 1.30f) * totalLen; val rawStart = rawEnd - (0.30f * totalLen)
            val cStart = rawStart.coerceIn(0f, totalLen); val cEnd = rawEnd.coerceIn(0f, totalLen)
            if (cEnd > cStart) {
                trailSeg.rewind(); pathMeasure.getSegment(cStart, cEnd, trailSeg, startWithMoveTo = true)
                drawPath(trailSeg, PulseRed, style = trailStroke)
                if (rawEnd < totalLen) {
                    val headPos = pathMeasure.getPosition(cEnd); val glowRadius = 8.dp.toPx()
                    drawCircle(Brush.radialGradient(0f to PulseRed.copy(0.65f), 1f to Color.Transparent, center = headPos, radius = glowRadius), glowRadius, headPos)
                    drawCircle(Color.White.copy(0.85f), 2.dp.toPx(), headPos)
                }
            }
        }
    }
}

@Composable
private fun HrStatCol(caption: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, fontSize = 14.sp)) { append(value); append(" ") }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal, fontSize = 12.sp)) { append(unit) }
        }, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
    }
}
