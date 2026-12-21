package com.aeswox.frostedjelly

import android.content.SharedPreferences
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import com.aeswox.frostedjelly.core.components.FrostedBottomNavigation
import com.aeswox.frostedjelly.core.components.FrostedMiniPlayer
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedPlayerContainer
import com.aeswox.frostedjelly.core.theme.FrostedJellyTheme
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = getSharedPreferences("frosted_jelly_settings", MODE_PRIVATE)

        setContent {
            FrostedJellyApp(window, preferences)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrostedJellyApp(window: Window, preferences: SharedPreferences) {
    val systemDarkTheme = isSystemInDarkTheme()
    var darkTheme by rememberSaveable {
        mutableStateOf(preferences.getBoolean("dark_mode", systemDarkTheme))
    }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var libraryDetailsVisible by remember { mutableStateOf(false) }
    var immersiveMiniPlayerColor by remember { mutableStateOf<Color?>(null) }
    var currentTrackIndex by rememberSaveable { mutableIntStateOf(0) }
    var isPlaying by rememberSaveable { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(72_000L) }
    var miniPlayerVisible by rememberSaveable { mutableStateOf(true) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }
    var miniPlayerHeightPx by remember { mutableIntStateOf(0) }
    var trackOptionsPage by remember { mutableStateOf<TrackOptionsPage?>(null) }
    val hazeState = remember { HazeState() }
    val currentTrack = DemoTracks[currentTrackIndex]
    var isFavorite by rememberSaveable(currentTrackIndex) { mutableStateOf(false) }
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val navigationVisible = !showSettings && !libraryDetailsVisible
    val rawMiniPlayerBottomOffset = if (navigationVisible) {
        90.dp + navigationBottomInset
    } else {
        24.dp + navigationBottomInset
    }
    val miniPlayerBottomOffset by animateDpAsState(
        targetValue = rawMiniPlayerBottomOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "miniPlayerBottomOffset",
    )
    val miniPlayerMeasuredHeight = with(LocalDensity.current) { miniPlayerHeightPx.toDp() }
    val miniPlayerRequiredClearance =
        (miniPlayerMeasuredHeight + FrostedSpacing.xxs)
            .coerceAtLeast(FrostedSize.miniPlayerContentClearance)
    val miniPlayerContentClearance by animateDpAsState(
        targetValue = if (miniPlayerVisible) miniPlayerRequiredClearance else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "miniPlayerContentClearance",
    )

    LaunchedEffect(isPlaying, currentTrackIndex, currentTrack.durationMs) {
        while (isPlaying) {
            delay(1_000L)
            positionMs = if (positionMs >= currentTrack.durationMs) {
                0L
            } else {
                (positionMs + 1_000L).coerceAtMost(currentTrack.durationMs)
            }
        }
    }

    LaunchedEffect(currentTab) {
        if (currentTab != 1) {
            libraryDetailsVisible = false
            immersiveMiniPlayerColor = null
        }
    }

    val togglePlayback: () -> Unit = {
        isPlaying = !isPlaying
        if (isPlaying) {
            miniPlayerVisible = true
        }
    }

    val playLibraryDemo: () -> Unit = {
        isPlaying = true
        miniPlayerVisible = true
    }

    val shuffleLibraryDemo: () -> Unit = {
        currentTrackIndex = DemoTracks.indices.random()
        positionMs = 0L
        isPlaying = true
        miniPlayerVisible = true
    }

    LaunchedEffect(darkTheme) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    BackHandler(enabled = !libraryDetailsVisible && !playerExpanded && (showSettings || currentTab != 0)) {
        if (showSettings) {
            showSettings = false
        } else {
            currentTab = 0
        }
    }

    FrostedJellyTheme(darkTheme = darkTheme) {
        FrostedPlayerContainer(
            isExpanded = playerExpanded,
            isVisible = miniPlayerVisible,
            onExpand = { playerExpanded = true },
            onCollapse = { playerExpanded = false },
            onMiniPlayerDismiss = {
                miniPlayerVisible = false
                isPlaying = false
            },
            miniPlayerHeight = miniPlayerMeasuredHeight.coerceAtLeast(
                FrostedSize.miniPlayerContentClearance,
            ),
            bottomOffset = miniPlayerBottomOffset,
            miniPlayerContent = {
                FrostedMiniPlayer(
                    title = currentTrack.title,
                    artist = currentTrack.artist,
                    artwork = painterResource(currentTrack.artwork),
                    isPlaying = isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { miniPlayerHeightPx = it.height },
                    onPlayPauseClick = togglePlayback,
                    onSkipNextClick = {
                        currentTrackIndex = (currentTrackIndex + 1) % DemoTracks.size
                        positionMs = 0L
                    },
                    onDismiss = {
                        miniPlayerVisible = false
                        isPlaying = false
                    },
                    onExpand = { playerExpanded = true },
                    hazeState = hazeState,
                    immersive = libraryDetailsVisible && immersiveMiniPlayerColor != null,
                    immersiveBackground = immersiveMiniPlayerColor,
                    horizontalPadding = 0.dp,
                    enableSwipeToDismiss = false,
                )
            },
            nowPlayingContent = { expansionFraction ->
                BackHandler(enabled = playerExpanded) {
                    playerExpanded = false
                }
                NowPlayingScreen(
                    isActive = expansionFraction > 0.01f,
                    isExpanded = playerExpanded,
                    title = currentTrack.title,
                    artist = currentTrack.artist,
                    artwork = currentTrack.artwork,
                    isPlaying = isPlaying,
                    isFavorite = isFavorite,
                    positionMs = positionMs,
                    durationMs = currentTrack.durationMs,
                    queue = DemoTracks,
                    currentTrackIndex = currentTrackIndex,
                    onTogglePlayback = togglePlayback,
                    onToggleFavorite = { isFavorite = !isFavorite },
                    onSeek = { positionMs = it },
                    onPreviousClick = {
                        currentTrackIndex = if (currentTrackIndex == 0) {
                            DemoTracks.lastIndex
                        } else {
                            currentTrackIndex - 1
                        }
                        positionMs = 0L
                    },
                    onNextClick = {
                        currentTrackIndex = (currentTrackIndex + 1) % DemoTracks.size
                        positionMs = 0L
                    },
                    onSelectTrack = { index ->
                        currentTrackIndex = index
                        positionMs = 0L
                    },
                    onCollapse = { playerExpanded = false },
                    onOpenTrackOptions = {
                        trackOptionsPage = TrackOptionsPage.Options
                    },
                )
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (libraryDetailsVisible) 2f else 0f)
                    .hazeSource(state = hazeState),
            ) {
                if (showSettings) {
                    SettingsScreen(
                        darkTheme = darkTheme,
                        onDarkModeChange = { enabled ->
                            darkTheme = enabled
                            preferences.edit().putBoolean("dark_mode", enabled).apply()
                        },
                        extraBottomClearance = miniPlayerContentClearance,
                    )
                } else {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val direction = if (targetState > initialState) 1 else -1
                            val slideSpec = spring<IntOffset>(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            )
                            (
                                fadeIn(tween(200)) +
                                    slideInHorizontally(
                                        animationSpec = slideSpec,
                                    ) { width -> direction * width }
                                ) togetherWith (
                                fadeOut(tween(180)) +
                                    slideOutHorizontally(
                                        animationSpec = slideSpec,
                                    ) { width -> -direction * width }
                                )
                        },
                        label = "mainTabTransition",
                    ) { tab ->
                        when (tab) {
                            0 -> HomeScreen(
                                isPlaying = isPlaying,
                                positionMs = positionMs,
                                durationMs = currentTrack.durationMs,
                                trackTitle = currentTrack.title,
                                trackArtist = currentTrack.artist,
                                onTogglePlayback = togglePlayback,
                                onSeek = { positionMs = it },
                                onOpenSettings = { showSettings = true },
                                onOpenTrackOptions = {
                                    trackOptionsPage = TrackOptionsPage.Options
                                },
                                extraBottomClearance = miniPlayerContentClearance,
                            )
                            1 -> LibraryScreen(
                                onDetailsVisibilityChanged = { libraryDetailsVisible = it },
                                onImmersiveColorChanged = { immersiveMiniPlayerColor = it },
                                onPlay = playLibraryDemo,
                                onShuffle = shuffleLibraryDemo,
                                extraBottomClearance = miniPlayerContentClearance,
                            )
                            2 -> IconsScreen(extraBottomClearance = miniPlayerContentClearance)
                            else -> MotionScreen(extraBottomClearance = miniPlayerContentClearance)
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = !showSettings && !libraryDetailsVisible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(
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
                ),
                exit = slideOutVertically(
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
                ),
            ) {
                FrostedBottomNavigation(
                    currentTab = currentTab,
                    onTabSelected = { selectedTab ->
                        currentTab = selectedTab
                        if (selectedTab != 1) {
                            libraryDetailsVisible = false
                            immersiveMiniPlayerColor = null
                        }
                    },
                    hazeState = hazeState,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(
                            start = FrostedSpacing.pageGutter,
                            end = FrostedSpacing.pageGutter,
                            bottom = FrostedSpacing.sm,
                        ),
                )
            }
        }

        FrostedModalSheet(
            currentSheet = trackOptionsPage,
            onDismissRequest = { trackOptionsPage = null },
        ) { page ->
            TrackOptionsSheetContent(
                page = page,
                title = currentTrack.title,
                artist = currentTrack.artist,
                artwork = painterResource(currentTrack.artwork),
                onAddToPlaylist = { trackOptionsPage = TrackOptionsPage.Playlists },
                onBack = { trackOptionsPage = TrackOptionsPage.Options },
            )
        }
    }
}

internal data class DemoTrack(
    val title: String,
    val artist: String,
    @DrawableRes val artwork: Int,
    val durationMs: Long,
)

private val DemoTracks = listOf(
    DemoTrack(
        title = "After the Rain",
        artist = "Mira Vale",
        artwork = R.drawable.library_album_01,
        durationMs = 222_000L,
    ),
    DemoTrack(
        title = "Glass Tides",
        artist = "Noa Sol",
        artwork = R.drawable.library_album_03,
        durationMs = 198_000L,
    ),
    DemoTrack(
        title = "Open Window",
        artist = "Elio Grey",
        artwork = R.drawable.library_album_06,
        durationMs = 244_000L,
    ),
)
