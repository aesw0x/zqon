package com.aeswox.frostedjelly

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.components.FrostedWavySeekbar
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class NowPlayingMode { Normal, Lyrics, Queue }

private data class NowPlayingArtworkPalette(
    val stripLuminance: Float,
    val accent: Color,
    val scrimAlpha: Float,
)

private object NowPlayingPaletteCache {
    val values = LruCache<Int, NowPlayingArtworkPalette>(32)
}

@Composable
internal fun NowPlayingScreen(
    isActive: Boolean,
    isExpanded: Boolean,
    title: String,
    artist: String,
    @DrawableRes artwork: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    queue: List<DemoTrack>,
    currentTrackIndex: Int,
    onTogglePlayback: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeek: (Long) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSelectTrack: (Int) -> Unit,
    onCollapse: () -> Unit,
    onOpenTrackOptions: () -> Unit,
) {
    if (!isActive) return

    val reducedMotion = rememberFrostedReducedMotion()
    var mode by remember { mutableStateOf(NowPlayingMode.Normal) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }
    var autoplay by remember { mutableStateOf(true) }
    val artworkPalette = rememberNowPlayingArtworkPalette(artwork)
    val darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val darkArtwork = artworkPalette.accent.luminance() < 0.4f
    val whiteArtwork = artworkPalette.stripLuminance > 0.65f
    val backgroundTarget = if (darkTheme) {
        lerp(artworkPalette.accent, Color.Black, 0.85f)
    } else if (darkArtwork) {
        artworkPalette.accent
    } else {
        lerp(artworkPalette.accent, Color.White, 0.7f)
    }
    val textTarget = if (darkTheme || whiteArtwork || darkArtwork) Color.White else Color.Black
    val colorAnimation = if (reducedMotion) {
        snap<Color>()
    } else {
        tween(1_400, easing = FastOutSlowInEasing)
    }
    val backgroundColor by animateColorAsState(
        targetValue = backgroundTarget,
        animationSpec = colorAnimation,
        label = "nowPlayingBackground",
    )
    val textColor by animateColorAsState(
        targetValue = textTarget,
        animationSpec = colorAnimation,
        label = "nowPlayingText",
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = artworkPalette.scrimAlpha,
        animationSpec = if (reducedMotion) snap() else tween(1_400, easing = FastOutSlowInEasing),
        label = "nowPlayingScrim",
    )
    val dimAlpha by animateFloatAsState(
        targetValue = if (mode == NowPlayingMode.Normal) 0f else 0.38f,
        animationSpec = if (reducedMotion) snap() else tween(600),
        label = "nowPlayingModeDim",
    )
    val topWashAlpha by animateFloatAsState(
        targetValue = if (mode == NowPlayingMode.Normal) 0.4f else 0.88f,
        animationSpec = if (reducedMotion) snap() else tween(600),
        label = "nowPlayingTopWash",
    )
    var controlsVisible by remember { mutableStateOf(true) }
    var controlsHeightPx by remember { mutableIntStateOf(0) }
    LaunchedEffect(mode) {
        controlsVisible = true
    }
    LaunchedEffect(mode, controlsVisible) {
        if (mode != NowPlayingMode.Normal && controlsVisible) {
            delay(5_000L)
            controlsVisible = false
        }
    }
    val controlsExpanded = mode == NowPlayingMode.Normal || controlsVisible
    val controlsProgress by animateFloatAsState(
        targetValue = if (controlsExpanded) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(552, easing = CubicBezierEasing(0.25f, 1f, 0.5f, 1f))
        },
        label = "nowPlayingControlsProgress",
    )
    val controlsLate = ((controlsProgress - 0.6f) / 0.4f).coerceIn(0f, 1f)
    val controlsSwell = sin(PI * controlsProgress.toDouble().pow(1.5)).toFloat()
    val controlsScale = if (reducedMotion) 1f else 1f - 0.035f * controlsSwell
    val controlsBottom = 16.dp + 16.dp * controlsProgress
    val controlsCorner = 100.dp - 68.dp * controlsProgress
    val controlsTopPadding = 12.dp + 20.dp * controlsProgress
    val controlsBottomPadding = 12.dp + 14.dp * controlsProgress
    val activePlatter = if (darkTheme) Color.White else Color(0xFF181818)

    LaunchedEffect(isExpanded) {
        if (!isExpanded) mode = NowPlayingMode.Normal
    }
    BackHandler(enabled = isExpanded && mode != NowPlayingMode.Normal) {
        mode = NowPlayingMode.Normal
    }

    val openLyrics = { mode = NowPlayingMode.Lyrics }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .semantics {
                customActions = listOf(
                    androidx.compose.ui.semantics.CustomAccessibilityAction(
                        label = "Collapse player",
                        action = {
                            onCollapse()
                            true
                        },
                    ),
                )
            }
            .background(backgroundColor),
    ) {
        val compactLayout = maxHeight < 600.dp || maxWidth > maxHeight
        val brightArtwork = artworkPalette.stripLuminance > 0.65f

        Crossfade(
            targetState = artwork,
            animationSpec = if (reducedMotion) tween(1) else tween(800, easing = FastOutSlowInEasing),
            label = "nowPlayingBackdrop",
        ) { currentArtwork ->
            Image(
                painter = painterResource(currentArtwork),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(80.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor.copy(alpha = scrimAlpha)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(maxHeight * 0.25f)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to backgroundColor.copy(alpha = topWashAlpha),
                            1f to Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(maxHeight * 0.70f)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.4f to backgroundColor.copy(alpha = if (brightArtwork) 0.85f else 0.4f),
                            0.8f to backgroundColor.copy(alpha = if (brightArtwork) 1f else 0.8f),
                            1f to backgroundColor,
                        ),
                    ),
                ),
        )
        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha)),
            )
        }

        if (!compactLayout) {
            NowPlayingArtwork(
                title = title,
                artwork = artwork,
                textColor = textColor,
                reducedMotion = reducedMotion,
                onClick = openLyrics,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .aspectRatio(0.9f),
            )
        }

        if (mode != NowPlayingMode.Normal && !compactLayout) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(mode, controlsVisible) {
                        detectTapGestures {
                            if (!controlsVisible) controlsVisible = true
                        }
                    },
            )
        }

        val contentTransition: AnimatedContentTransitionScope<NowPlayingMode>.() -> ContentTransform = {
            if (reducedMotion) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else if (targetState == NowPlayingMode.Normal) {
                (
                    fadeIn(tween(180)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 380f,
                            ),
                        ) { height -> -height * 35 / 100 }
                    ) togetherWith (
                    fadeOut(tween(220)) +
                        slideOutVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 380f,
                            ),
                        ) { height -> height * 45 / 100 }
                    )
            } else {
                (
                    fadeIn(tween(280)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = 0.88f,
                                stiffness = 280f,
                            ),
                        ) { height -> height * 45 / 100 }
                    ) togetherWith (
                    fadeOut(tween(180)) +
                        slideOutVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 380f,
                            ),
                        ) { height -> height * 35 / 100 }
                    )
            }
        }

        AnimatedContent(
            targetState = mode,
            transitionSpec = contentTransition,
            contentKey = { it },
            modifier = Modifier.fillMaxSize(),
            label = "nowPlayingMode",
        ) { targetMode ->
            when (targetMode) {
                NowPlayingMode.Normal -> {
                    if (compactLayout) {
                        CompactNowPlayingContent(
                            title = title,
                            artist = artist,
                            artwork = artwork,
                            textColor = textColor,
                            isPlaying = isPlaying,
                            isFavorite = isFavorite,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            controlsCorner = controlsCorner,
                            reducedMotion = reducedMotion,
                            activePlatter = activePlatter,
                            onTogglePlayback = onTogglePlayback,
                            onToggleFavorite = onToggleFavorite,
                            onSeek = onSeek,
                            onPreviousClick = onPreviousClick,
                            onNextClick = onNextClick,
                            onOpenLyrics = openLyrics,
                            onOpenQueue = { mode = NowPlayingMode.Queue },
                            onOpenTrackOptions = onOpenTrackOptions,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = 330.dp,
                                ),
                        ) {
                            NowPlayingTrackInfo(title = title, artist = artist, textColor = textColor)
                        }
                    }
                }

                NowPlayingMode.Lyrics -> DemoLyricsPanel(
                    title = title,
                    artist = artist,
                    artwork = artwork,
                    positionMs = positionMs,
                    isPlaying = isPlaying,
                    textColor = textColor,
                    controlsHeightPx = controlsHeightPx,
                    controlsVisible = controlsVisible,
                    reducedMotion = reducedMotion,
                    onSeek = onSeek,
                    onRevealControls = { controlsVisible = true },
                    onHideControls = { controlsVisible = false },
                )

                NowPlayingMode.Queue -> QueuePlaceholder(
                    title = title,
                    artist = artist,
                    artwork = artwork,
                    queue = queue,
                    currentTrackIndex = currentTrackIndex,
                    textColor = textColor,
                    backgroundColor = backgroundColor,
                    shuffle = shuffle,
                    repeat = repeat,
                    autoplay = autoplay,
                    reducedMotion = reducedMotion,
                    onShuffleChange = { shuffle = it },
                    onRepeatChange = { repeat = it },
                    onAutoplayChange = { autoplay = it },
                    onSelectTrack = { index ->
                        onSelectTrack(index)
                        mode = NowPlayingMode.Normal
                    },
                )
            }
        }

        if (!compactLayout) {
            NowPlayingControlsCard(
                textColor = textColor,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                positionMs = positionMs,
                durationMs = durationMs,
                progress = controlsProgress,
                upperAlpha = controlsLate,
                cornerRadius = controlsCorner,
                topPadding = controlsTopPadding,
                bottomPadding = controlsBottomPadding,
                controlsExpanded = controlsExpanded,
                mode = mode,
                activePlatter = activePlatter,
                onTogglePlayback = onTogglePlayback,
                onToggleFavorite = onToggleFavorite,
                onSeek = onSeek,
                onPreviousClick = onPreviousClick,
                onNextClick = onNextClick,
                onOpenLyrics = openLyrics,
                onOpenQueue = { mode = NowPlayingMode.Queue },
                onOpenTrackOptions = onOpenTrackOptions,
                onRevealControls = { controlsVisible = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = FrostedSpacing.pageGutter,
                        end = FrostedSpacing.pageGutter,
                        bottom = controlsBottom,
                    )
                    .onSizeChanged { controlsHeightPx = it.height }
                    .graphicsLayer {
                        scaleX = controlsScale
                        scaleY = controlsScale
                    },
            )
        }
    }
}

@Composable
private fun rememberNowPlayingArtworkPalette(@DrawableRes artwork: Int): NowPlayingArtworkPalette {
    val context = LocalContext.current
    var palette by remember {
        mutableStateOf(
            NowPlayingPaletteCache.values.get(artwork)
                ?: NowPlayingArtworkPalette(0.5f, Color(0xFFB28D84), 0.5f),
        )
    }
    LaunchedEffect(artwork) {
        NowPlayingPaletteCache.values.get(artwork)?.let {
            palette = it
            return@LaunchedEffect
        }
        val loaded = withContext(Dispatchers.IO) {
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bitmap = BitmapFactory.decodeResource(context.resources, artwork, options)
                ?: return@withContext null
            try {
                val startY = (bitmap.height * 0.8f).toInt()
                val stride = 4
                var red = 0L
                var green = 0L
                var blue = 0L
                var count = 0L
                for (y in startY until bitmap.height step stride) {
                    for (x in 0 until bitmap.width step stride) {
                        val pixel = bitmap.getPixel(x, y)
                        if ((pixel ushr 24) and 0xFF < 128) continue
                        red += (pixel ushr 16) and 0xFF
                        green += (pixel ushr 8) and 0xFF
                        blue += pixel and 0xFF
                        count++
                    }
                }
                if (count == 0L) {
                    NowPlayingArtworkPalette(0.5f, Color(0xFFB28D84), 0.5f)
                } else {
                    val average = Color(
                        red = red.toFloat() / count / 255f,
                        green = green.toFloat() / count / 255f,
                        blue = blue.toFloat() / count / 255f,
                    )
                    val stripLuminance = average.luminance()
                    val accent = if (stripLuminance > 0.65f) Color(0xFF666666) else average
                    NowPlayingArtworkPalette(
                        stripLuminance = stripLuminance,
                        accent = accent,
                        scrimAlpha = if (stripLuminance > 0.65f) 0.92f else 0.5f,
                    )
                }
            } finally {
                bitmap.recycle()
            }
        }
        if (loaded != null) {
            NowPlayingPaletteCache.values.put(artwork, loaded)
            palette = loaded
        }
    }
    return palette
}

@Composable
private fun NowPlayingArtwork(
    title: String,
    @DrawableRes artwork: Int,
    textColor: Color,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = artwork,
        animationSpec = if (reducedMotion) tween(1) else tween(800, easing = FastOutSlowInEasing),
        label = "nowPlayingArtwork",
    ) { currentArtwork ->
        Image(
            painter = painterResource(currentArtwork),
            contentDescription = "$title cover art",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(FrostedRadius.large))
                .artworkFadeMask()
                .jellyClick(
                    scaleDownTo = 0.99f,
                    role = Role.Button,
                    onClick = onClick,
                ),
        )
    }
}

@Composable
private fun CompactNowPlayingContent(
    title: String,
    artist: String,
    @DrawableRes artwork: Int,
    textColor: Color,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    controlsCorner: Dp,
    reducedMotion: Boolean,
    activePlatter: Color,
    onTogglePlayback: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeek: (Long) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenTrackOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val artworkHeight = min(maxHeight.value * 0.62f, maxWidth.value * 0.42f).dp
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(FrostedSpacing.pageGutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                NowPlayingArtwork(
                    title = title,
                    artwork = artwork,
                    textColor = textColor,
                    reducedMotion = reducedMotion,
                    onClick = onOpenLyrics,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(artworkHeight * 0.9f)
                        .height(artworkHeight),
                )
                Spacer(modifier = Modifier.height(FrostedSpacing.md))
                NowPlayingTrackInfo(title = title, artist = artist, textColor = textColor)
            }
            Spacer(modifier = Modifier.width(FrostedSpacing.xl))
            NowPlayingControlsCard(
                textColor = textColor,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                positionMs = positionMs,
                durationMs = durationMs,
                cornerRadius = controlsCorner,
                topPadding = 12.dp,
                bottomPadding = 12.dp,
                mode = NowPlayingMode.Normal,
                activePlatter = activePlatter,
                onTogglePlayback = onTogglePlayback,
                onToggleFavorite = onToggleFavorite,
                onSeek = onSeek,
                onPreviousClick = onPreviousClick,
                onNextClick = onNextClick,
                onOpenLyrics = onOpenLyrics,
                onOpenQueue = onOpenQueue,
                onOpenTrackOptions = onOpenTrackOptions,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NowPlayingTrackInfo(
    title: String,
    artist: String,
    textColor: Color,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 32.sp,
            ),
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.xxs))
        Text(
            text = artist,
            style = MaterialTheme.typography.titleMedium,
            color = textColor.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NowPlayingControlsCard(
    textColor: Color,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    modifier: Modifier = Modifier,
    progress: Float = 1f,
    upperAlpha: Float = 1f,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    controlsExpanded: Boolean = true,
    mode: NowPlayingMode,
    activePlatter: Color,
    onTogglePlayback: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeek: (Long) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenTrackOptions: () -> Unit,
    onRevealControls: () -> Unit = {},
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (!controlsExpanded) onRevealControls()
                },
            )
            .background(textColor.copy(alpha = 0.08f))
            .border(1.dp, textColor.copy(alpha = 0.12f), shape)
            .padding(
                start = FrostedSpacing.lg,
                end = FrostedSpacing.lg,
                top = topPadding,
                bottom = bottomPadding,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = upperAlpha }
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val height = (placeable.height * progress).roundToInt()
                    layout(placeable.width, height) {
                        placeable.placeRelative(0, height - placeable.height)
                    }
                }
                .clipToBounds(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NowPlayingAction(
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        onClick = onToggleFavorite,
                        isSelected = isFavorite,
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else textColor.copy(alpha = 0.75f),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) HugeIcons.HeartFilled else HugeIcons.Heart,
                            contentDescription = null,
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else textColor.copy(alpha = 0.75f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    NowPlayingAction(
                        contentDescription = "Track options",
                        onClick = onOpenTrackOptions,
                        tint = textColor.copy(alpha = 0.75f),
                    ) {
                        Icon(
                            imageVector = HugeIcons.MoreHoriz,
                            contentDescription = null,
                            tint = textColor.copy(alpha = 0.75f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FrostedWavySeekbar(
                    positionMs = positionMs,
                    durationMs = durationMs,
                    isPlaying = isPlaying,
                    onSeek = onSeek,
                    color = textColor,
                )

                Spacer(modifier = Modifier.height(FrostedSpacing.md))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NowPlayingAction(
                contentDescription = "Lyrics",
                onClick = onOpenLyrics,
                isSelected = mode == NowPlayingMode.Lyrics,
                selectedBackground = activePlatter.copy(alpha = 0.6f),
                selectedShape = RoundedCornerShape(12.dp),
                tint = textColor,
            ) {
                Icon(
                    imageVector = HugeIcons.LyricsQuote,
                    contentDescription = null,
                    tint = if (mode == NowPlayingMode.Lyrics) Color.Black else textColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            NowPlayingAction(
                contentDescription = "Previous track",
                onClick = onPreviousClick,
                tint = textColor,
                modifier = Modifier.size(52.dp),
            ) {
                Icon(
                    imageVector = HugeIcons.Previous,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(28.dp),
                )
            }
            NowPlayingAction(
                contentDescription = if (isPlaying) "Pause" else "Play",
                onClick = onTogglePlayback,
                tint = textColor,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying) HugeIcons.Pause else HugeIcons.Play,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(32.dp),
                )
            }
            NowPlayingAction(
                contentDescription = "Next track",
                onClick = onNextClick,
                tint = textColor,
                modifier = Modifier.size(52.dp),
            ) {
                Icon(
                    imageVector = HugeIcons.Next,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(28.dp),
                )
            }
            NowPlayingAction(
                contentDescription = "Queue",
                onClick = onOpenQueue,
                isSelected = mode == NowPlayingMode.Queue,
                selectedBackground = activePlatter.copy(alpha = 0.6f),
                selectedShape = RoundedCornerShape(12.dp),
                tint = textColor,
            ) {
                Icon(
                    imageVector = HugeIcons.Queue,
                    contentDescription = null,
                    tint = if (mode == NowPlayingMode.Queue) Color.Black else textColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun NowPlayingAction(
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    selectedBackground: Color = Color.Transparent,
    selectedShape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val shape = if (isSelected) selectedShape else CircleShape
    Box(
        modifier = modifier
            .size(FrostedSize.minimumTouchTarget)
            .clip(shape)
            .background(if (isSelected) selectedBackground else Color.Transparent)
            .jelly(interactionSource, scaleDownTo = 0.92f)
            .drawBehind {
                if (focused) drawCircle(tint.copy(alpha = 0.14f))
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
                selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun DemoLyricsPanel(
    title: String,
    artist: String,
    @DrawableRes artwork: Int,
    positionMs: Long,
    isPlaying: Boolean,
    textColor: Color,
    controlsHeightPx: Int,
    controlsVisible: Boolean,
    reducedMotion: Boolean,
    onSeek: (Long) -> Unit,
    onRevealControls: () -> Unit,
    onHideControls: () -> Unit,
) {
    val density = LocalDensity.current
    val fadeHeightPx = with(density) { 140.dp.toPx() }
    val controlsFadeTop = controlsHeightPx.toFloat() + fadeHeightPx
    val controlsFadeBottom = controlsHeightPx.toFloat()
    val topFadeStartPx = with(density) { 136.dp.toPx() }
    val topFadeEndPx = with(density) { 176.dp.toPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        ArcLyricsPanel(
            lines = DemoLyrics,
            positionMs = positionMs,
            isPlaying = isPlaying,
            textColor = textColor,
            onSeekToLine = onSeek,
            controlsOpen = controlsVisible,
            onRevealControls = onRevealControls,
            onHideControls = onHideControls,
            reducedMotion = reducedMotion,
            topPadding = 180.dp,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black),
                            startY = topFadeStartPx,
                            endY = topFadeEndPx,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                    if (controlsFadeTop > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Black, Color.Transparent),
                                startY = size.height - controlsFadeTop,
                                endY = size.height - controlsFadeBottom,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = FrostedSpacing.md, start = FrostedSpacing.pageGutter, end = FrostedSpacing.pageGutter),
        ) {
            Text(
                text = "Playing Now",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                ),
                color = textColor.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = FrostedSpacing.xs, bottom = FrostedSpacing.sm),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(FrostedRadius.small))
                    .background(textColor.copy(alpha = 0.08f))
                    .padding(FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(artwork),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$artist · Demo lyrics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun QueuePlaceholder(
    title: String,
    artist: String,
    @DrawableRes artwork: Int,
    queue: List<DemoTrack>,
    currentTrackIndex: Int,
    textColor: Color,
    backgroundColor: Color,
    shuffle: Boolean,
    repeat: Boolean,
    autoplay: Boolean,
    reducedMotion: Boolean,
    onShuffleChange: (Boolean) -> Unit,
    onRepeatChange: (Boolean) -> Unit,
    onAutoplayChange: (Boolean) -> Unit,
    onSelectTrack: (Int) -> Unit,
) {
    val orderedQueue = remember(queue, currentTrackIndex) {
        queue.indices.map { offset -> (currentTrackIndex + offset) % queue.size }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(
                start = FrostedSpacing.pageGutter,
                end = FrostedSpacing.pageGutter,
                top = 80.dp,
                bottom = FrostedSpacing.pageGutter,
            ),
    ) {
        Text(
            text = "Queue",
            style = MaterialTheme.typography.headlineLarge,
            color = textColor,
        )
        Text(
            text = "Demo playback queue",
            style = MaterialTheme.typography.titleMedium,
            color = textColor.copy(alpha = 0.65f),
            modifier = Modifier.padding(top = FrostedSpacing.xxs),
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            NowPlayingTogglePill(
                label = "Shuffle",
                icon = HugeIcons.Shuffle,
                isSelected = shuffle,
                textColor = textColor,
                onClick = { onShuffleChange(!shuffle) },
            )
            NowPlayingTogglePill(
                label = "Repeat",
                icon = if (repeat) HugeIcons.RepeatOne else HugeIcons.Repeat,
                isSelected = repeat,
                textColor = textColor,
                onClick = { onRepeatChange(!repeat) },
            )
            NowPlayingTogglePill(
                label = "Autoplay",
                icon = HugeIcons.Autoplay,
                isSelected = autoplay,
                textColor = textColor,
                onClick = { onAutoplayChange(!autoplay) },
            )
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.lg))
        NowPlayingQueueRow(
            title = title,
            artist = artist,
            artwork = artwork,
            durationLabel = "Playing now",
            textColor = textColor,
            isCurrent = true,
            onClick = null,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.lg))
        Text(
            text = "Up next",
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.xs))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .physicsBounceOverscroll(),
            contentPadding = PaddingValues(bottom = FrostedSpacing.pageGutter),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            val upcoming = orderedQueue.drop(1)
            if (upcoming.isEmpty()) {
                item {
                    Text(
                        text = "No more tracks in this demo queue.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor.copy(alpha = 0.65f),
                    )
                }
            } else {
                items(upcoming, key = { it }) { index ->
                    val track = queue[index]
                    NowPlayingQueueRow(
                        title = track.title,
                        artist = track.artist,
                        artwork = track.artwork,
                        durationLabel = formatNowPlayingDuration(track.durationMs),
                        textColor = textColor,
                        isCurrent = false,
                        onClick = { onSelectTrack(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    textColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .background(textColor.copy(alpha = if (isSelected) 0.16f else 0.07f))
            .jellyClick(scaleDownTo = 0.96f, role = Role.Button, onClick = onClick)
            .semantics { selected = isSelected }
            .padding(horizontal = FrostedSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(FrostedSpacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
        )
    }
}

@Composable
private fun NowPlayingQueueRow(
    title: String,
    artist: String,
    @DrawableRes artwork: Int,
    durationLabel: String,
    textColor: Color,
    isCurrent: Boolean,
    onClick: (() -> Unit)?,
) {
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val baseModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 64.dp)
        .clip(RoundedCornerShape(FrostedRadius.small))
        .background(if (isCurrent) textColor.copy(alpha = 0.10f) else Color.Transparent)
        .drawBehind {
            if (focused) drawRect(textColor.copy(alpha = 0.10f))
        }
        .onFocusChanged { focused = it.isFocused }
        .then(
            if (onClick != null) {
                Modifier
                    .jelly(interactionSource, scaleDownTo = 0.98f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
            } else {
                Modifier
            },
        )
        .semantics { selected = isCurrent }
        .padding(FrostedSpacing.sm)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Spacer(modifier = Modifier.width(FrostedSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artist,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(FrostedSpacing.sm))
        Text(
            text = durationLabel,
            style = MaterialTheme.typography.labelMedium,
            color = textColor.copy(alpha = 0.6f),
        )
    }
}

private fun Modifier.artworkFadeMask(): Modifier = fadeMask(
    topStop = 0.15f,
    bottomStart = 0.4f,
)

private fun Modifier.fadeMask(
    topStop: Float,
    bottomStart: Float,
): Modifier = this.then(
    Modifier
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to Color.Transparent,
                        topStop to Color.Black,
                        bottomStart to Color.Black,
                        1f to Color.Transparent,
                    ),
                ),
                blendMode = BlendMode.DstIn,
            )
        },
)

private fun formatNowPlayingDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0L) / 1_000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
