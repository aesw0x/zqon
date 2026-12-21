package com.aeswox.frostedjelly.core.components

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import kotlin.math.pow

data class FrostedHeroSession(
    val itemId: String,
    val sourceBounds: Rect,
    val sourceCornerRadiusPx: Float,
    val sessionId: Long,
    val isClosing: Boolean = false,
    val reopenTrigger: Int = 0,
)

typealias FrostedHeroArtworkSlot = @Composable (() -> Float) -> Unit

private data class MorphVisualState(
    val rect: Rect,
    val cornerPx: Float,
    val scrimAlpha: Float,
    val openFactor: Float,
    val detailAlpha: Float,
    val detailOffsetY: Float,
)

private val ArcLeadEasing = CubicBezierEasing(0.18f, 0.92f, 0.32f, 1f)
private val TextRevealEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun FrostedHeroMorphOverlay(
    session: FrostedHeroSession,
    artworkSlot: FrostedHeroArtworkSlot,
    heroContent: @Composable () -> Unit,
    detailContent: @Composable () -> Unit,
    header: @Composable (onClose: () -> Unit) -> Unit,
    onBeginDismiss: () -> Unit,
    onReopenFromClosing: () -> Unit,
    onFinishDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    scrimColor: Color = Color.Black,
    heroAspectRatio: Float = 1f,
) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    val animProgress = remember(session.sessionId) { Animatable(0f) }

    var hasInitialized by remember(session.sessionId) { mutableStateOf(false) }
    var targetIsOpen by remember(session.sessionId) { mutableStateOf(true) }
    var anchorRect by remember(session.sessionId) { mutableStateOf(session.sourceBounds) }
    var anchorCornerPx by remember(session.sessionId) { mutableFloatStateOf(session.sourceCornerRadiusPx) }
    var anchorOpenFactor by remember(session.sessionId) { mutableFloatStateOf(0f) }
    var anchorScrimAlpha by remember(session.sessionId) { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("frosted_hero_morph_overlay"),
    ) {
        val fullW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val fullH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val fullWidthDp = maxWidth
        val fullRect = remember(fullW, fullH) { Rect(0f, 0f, fullW, fullH) }
        val sourceBounds = remember(session.sourceBounds, fullW, fullH) {
            if (session.sourceBounds.width > 1f && session.sourceBounds.height > 1f) {
                session.sourceBounds
            } else {
                Rect(fullW * 0.35f, fullH * 0.30f, fullW * 0.65f, fullH * 0.50f)
            }
        }
        val sourceCornerPx = session.sourceCornerRadiusPx.coerceAtLeast(0f)
        val detailSlideBasePx = with(density) { 18.dp.toPx() }

        fun computeVisualState(): MorphVisualState {
            val p = animProgress.value.coerceIn(0f, 1.15f)
            val pClamped = p.coerceIn(0f, 1f)
            val startRect = if (anchorRect.width > 1f) anchorRect else sourceBounds
            val destRect = if (targetIsOpen) fullRect else sourceBounds
            val destCorner = if (targetIsOpen) 0f else sourceCornerPx
            val destOpenFactor = if (targetIsOpen) 1f else 0f

            val tX = if (targetIsOpen) {
                ArcLeadEasing.transform(pClamped)
            } else {
                p
            }
            val tY = if (targetIsOpen) p else pClamped.pow(0.76f)
            val tSize = p
            val tCorner = if (targetIsOpen) pClamped.pow(1.55f) else pClamped.pow(0.66f)

            val baseCx = lerp(startRect.center.x, destRect.center.x, tX)
            val baseCy = lerp(startRect.center.y, destRect.center.y, tY)
            val baseW = lerp(startRect.width, destRect.width, tSize).coerceAtLeast(1f)
            val baseH = lerp(startRect.height, destRect.height, tSize).coerceAtLeast(1f)
            val baseRect = Rect(
                left = baseCx - baseW * 0.5f,
                top = baseCy - baseH * 0.5f,
                right = baseCx + baseW * 0.5f,
                bottom = baseCy + baseH * 0.5f,
            )
            val baseCorner = lerp(anchorCornerPx, destCorner, tCorner).coerceAtLeast(0f)
            val openFactor = lerp(anchorOpenFactor, destOpenFactor, pClamped).coerceIn(0f, 1f)

            val baseScrim = if (targetIsOpen) {
                lerp(anchorScrimAlpha, 1f, pClamped)
            } else {
                lerp(anchorScrimAlpha, 0f, pClamped.pow(0.85f))
            }
            val rawDetailReveal = if (targetIsOpen) {
                ((openFactor - 0.24f) / 0.76f).coerceIn(0f, 1f)
            } else {
                ((openFactor - 0.45f) / 0.55f).coerceIn(0f, 1f)
            }
            val detailAlpha = TextRevealEasing.transform(rawDetailReveal)
            val detailOffsetY = if (targetIsOpen) detailSlideBasePx * (1f - detailAlpha) else 0f

            return MorphVisualState(
                rect = baseRect,
                cornerPx = baseCorner,
                scrimAlpha = baseScrim,
                openFactor = openFactor,
                detailAlpha = detailAlpha,
                detailOffsetY = detailOffsetY,
            )
        }

        LaunchedEffect(session.sessionId, session.isClosing, session.reopenTrigger) {
            if (!hasInitialized) {
                hasInitialized = true
                anchorRect = sourceBounds
                anchorCornerPx = sourceCornerPx
                anchorOpenFactor = 0f
                anchorScrimAlpha = 0f
                targetIsOpen = true
                animProgress.snapTo(0f)
                animProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 260f),
                )
            } else if (session.isClosing) {
                val snapshot = computeVisualState()
                anchorRect = snapshot.rect
                anchorCornerPx = snapshot.cornerPx
                anchorOpenFactor = snapshot.openFactor
                anchorScrimAlpha = snapshot.scrimAlpha
                targetIsOpen = false
                animProgress.snapTo(0f)
                animProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.90f,
                        stiffness = 310f,
                        visibilityThreshold = 0.01f,
                    ),
                )
                onFinishDismiss()
            } else {
                val snapshot = computeVisualState()
                anchorRect = snapshot.rect
                anchorCornerPx = snapshot.cornerPx
                anchorOpenFactor = snapshot.openFactor
                anchorScrimAlpha = snapshot.scrimAlpha
                targetIsOpen = true
                animProgress.snapTo(0f)
                animProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 280f),
                )
            }
        }

        PredictiveBackHandler(enabled = !session.isClosing) { events ->
            var started = false
            var committed = false
            try {
                events.collect { event ->
                    if (!started) {
                        val snapshot = computeVisualState()
                        anchorRect = snapshot.rect
                        anchorCornerPx = snapshot.cornerPx
                        anchorOpenFactor = snapshot.openFactor
                        anchorScrimAlpha = snapshot.scrimAlpha
                        targetIsOpen = false
                        animProgress.snapTo(0f)
                        started = true
                    }
                    animProgress.snapTo(event.progress.coerceIn(0f, 1f))
                }
                committed = true
                onBeginDismiss()
            } catch (cancelled: CancellationException) {
                if (!committed) {
                    withContext(NonCancellable) {
                        val snapshot = computeVisualState()
                        anchorRect = snapshot.rect
                        anchorCornerPx = snapshot.cornerPx
                        anchorOpenFactor = snapshot.openFactor
                        anchorScrimAlpha = snapshot.scrimAlpha
                        targetIsOpen = true
                        animProgress.snapTo(0f)
                        animProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 280f),
                        )
                    }
                }
                throw cancelled
            }
        }

        val clipPath = remember { Path() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val state = computeVisualState()
                    drawRect(scrimColor, alpha = state.scrimAlpha * 0.92f)
                },
        )

        val heroBoxHeightDp = fullWidthDp * heroAspectRatio.coerceAtLeast(0.01f)
        val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        val baseCardModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val state = computeVisualState()
                val scale = (state.rect.width / fullW).coerceAtLeast(0.01f)
                transformOrigin = TransformOrigin(0f, 0f)
                translationX = state.rect.left
                translationY = state.rect.top
                scaleX = scale
                scaleY = scale
            }
            .drawWithContent {
                val state = computeVisualState()
                val scale = (state.rect.width / fullW).coerceAtLeast(0.01f)
                val unscaledH = (state.rect.height / scale).coerceAtLeast(1f)
                val unscaledR = (state.cornerPx / scale).coerceAtLeast(0f)
                clipPath.rewind()
                clipPath.addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = unscaledH,
                        cornerRadius = CornerRadius(unscaledR, unscaledR),
                    ),
                )
                clipPath(clipPath) {
                    this@drawWithContent.drawContent()
                }
            }
            .background(backgroundColor)

        Box(modifier = baseCardModifier) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroBoxHeightDp)
                    .graphicsLayer {
                        translationY = if (session.isClosing) 0f else -scrollState.value * 0.60f
                    },
            ) {
                artworkSlot { computeVisualState().openFactor }
            }

            val scrollModifier = if (!session.isClosing) {
                Modifier
                    .fillMaxSize()
                    .physicsBounceOverscroll()
                    .verticalScroll(scrollState)
            } else {
                Modifier.fillMaxSize()
            }

            Column(modifier = scrollModifier) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroBoxHeightDp)
                        .then(
                            if (session.isClosing) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onReopenFromClosing,
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                val state = computeVisualState()
                                alpha = state.detailAlpha
                                translationY = state.detailOffsetY
                            },
                    ) {
                        heroContent()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val state = computeVisualState()
                            alpha = state.detailAlpha
                            translationY = state.detailOffsetY
                        }
                        .padding(bottom = navBottomPadding + FrostedSpacing.xl),
                ) {
                    detailContent()
                }
            }

            if (!session.isClosing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val state = computeVisualState()
                            alpha = state.detailAlpha
                            translationY = state.detailOffsetY
                        },
                ) {
                    header(onBeginDismiss)
                }
            }
        }
    }
}
