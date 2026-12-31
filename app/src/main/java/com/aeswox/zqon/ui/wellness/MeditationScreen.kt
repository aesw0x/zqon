package com.aeswox.zqon.ui.wellness

import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aeswox.frostedjelly.core.components.FrostedMagneticSlider
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.FrostedTextPopInText
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.MeditationState
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.rememberZyqonCuePlayer
import kotlinx.coroutines.delay

private val MeditationDurations = listOf(5, 10, 15, 20)
private val MeditationDurationStops = listOf("5m", "10m", "15m", "20m")
private val BreathingPhases = listOf("Inhale 4s", "Hold 4s", "Exhale 4s", "Hold 4s")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeditationScreen(
    meditation: MeditationState,
    audioCuesEnabled: Boolean,
    keepScreenAwake: Boolean = true,
    hapticFeedback: Boolean = true,
    onBack: () -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectFocus: (MeditationFocus) -> Unit,
    onCompleteSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val cuePlayer = rememberZyqonCuePlayer()
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var remainingSeconds by rememberSaveable(meditation.selectedDurationMinutes) {
        mutableIntStateOf(meditation.selectedDurationMinutes * 60)
    }
    var endRealtimeMs by rememberSaveable { mutableLongStateOf(0L) }
    var sessionStartRealtimeMs by rememberSaveable { mutableLongStateOf(0L) }
    var breathCycleSeconds by rememberSaveable { mutableIntStateOf(0) }
    var completedBanner by rememberSaveable { mutableStateOf(false) }
    var lastPlayedBreathPhase by rememberSaveable { mutableIntStateOf(-1) }

    val view = LocalView.current
    DisposableEffect(view, keepScreenAwake, isRunning) {
        val prev = view.keepScreenOn
        view.keepScreenOn = keepScreenAwake && isRunning
        onDispose { view.keepScreenOn = prev }
    }

    fun syncTimerFromClock() {
        if (!isRunning || endRealtimeMs <= 0L) return
        val now = SystemClock.elapsedRealtime()
        val remainingMs = (endRealtimeMs - now).coerceAtLeast(0L)
        if (remainingMs <= 0L) {
            remainingSeconds = 0
            endRealtimeMs = 0L
            sessionStartRealtimeMs = 0L
            isRunning = false
            completedBanner = true
            breathCycleSeconds = 0
            lastPlayedBreathPhase = -1
            cuePlayer.playSessionComplete(audioCuesEnabled, hapticFeedback)
            onCompleteSession()
            return
        }
        val nextRemaining = ((remainingMs + 999L) / 1000L).toInt()
        remainingSeconds = nextRemaining
        val elapsedSec = if (sessionStartRealtimeMs > 0L) {
            ((now - sessionStartRealtimeMs).coerceAtLeast(0L) / 1000L).toInt()
        } else {
            ((meditation.selectedDurationMinutes * 60) - nextRemaining).coerceAtLeast(0)
        }
        breathCycleSeconds = elapsedSec % 16
        val phaseStep = elapsedSec / 4
        if (phaseStep != lastPlayedBreathPhase) {
            val hadPrevious = lastPlayedBreathPhase >= 0
            lastPlayedBreathPhase = phaseStep
            if (hadPrevious) {
                cuePlayer.playBreathPhaseTick(hapticFeedback)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, isRunning, endRealtimeMs) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                syncTimerFromClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isRunning, endRealtimeMs) {
        if (isRunning && endRealtimeMs <= 0L) {
            val now = SystemClock.elapsedRealtime()
            endRealtimeMs = now + remainingSeconds * 1000L
            sessionStartRealtimeMs = now - breathCycleSeconds * 1000L
            lastPlayedBreathPhase = breathCycleSeconds / 4
        }
        while (isRunning) {
            syncTimerFromClock()
            if (!isRunning) break
            delay(250L)
        }
    }

    LaunchedEffect(completedBanner) {
        if (completedBanner) {
            delay(3500L)
            completedBanner = false
        }
    }

    val phaseIndex = (breathCycleSeconds / 4) % 4
    val breathTargetScale = when {
        reducedMotion || !isRunning -> 1f
        phaseIndex == 0 || phaseIndex == 1 -> 1.14f
        else -> 0.90f
    }
    val haloScale by animateFloatAsState(
        targetValue = breathTargetScale,
        animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
        label = "breathingHaloScale",
    )

    val clockText = "${(remainingSeconds / 60).toString().padStart(2, '0')}:${(remainingSeconds % 60).toString().padStart(2, '0')}"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("meditation_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier
                    .physicsBounceOverscroll()
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(
                    top = FrostedSpacing.sm,
                    bottom = FrostedSpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                item(key = "meditation_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            title = "Meditation",
                            onBack = onBack,
                            trailing = {
                                ZyqonInfoBadge(
                                    text = "${meditation.streakDays}-day streak",
                                    highlighted = true,
                                )
                            },
                        )
                    }
                }

                item(key = "meditation_halo") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(vertical = FrostedSpacing.xl),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .graphicsLayer {
                                    scaleX = haloScale
                                    scaleY = haloScale
                                }
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(196.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(156.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                                    ) {
                                        FrostedNumberPopInText(
                                            value = clockText,
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        val phaseLabel = when {
                                            completedBanner -> "Session Complete"
                                            isRunning -> BreathingPhases[phaseIndex]
                                            else -> "Box Breathing"
                                        }
                                        FrostedTextPopInText(
                                            value = phaseLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.semantics {
                                                liveRegion = LiveRegionMode.Polite
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "meditation_duration") {
                    val durationIndex = MeditationDurations.indexOf(meditation.selectedDurationMinutes)
                        .let { if (it >= 0) it else 1 }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                            ) {
                                Text(
                                    text = "Duration",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${meditation.selectedDurationMinutes} min",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FrostedMagneticSlider(
                                value = durationIndex,
                                onValueChange = { idx ->
                                    val mins = MeditationDurations[idx]
                                    isRunning = false
                                    endRealtimeMs = 0L
                                    sessionStartRealtimeMs = 0L
                                    breathCycleSeconds = 0
                                    lastPlayedBreathPhase = -1
                                    completedBanner = false
                                    remainingSeconds = mins * 60
                                    onSelectDuration(mins)
                                },
                                stops = MeditationDurationStops,
                                contentDescription = "Meditation session duration",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = FrostedSpacing.md)
                                    .testTag("meditation_duration_slider"),
                            )
                        }
                    }
                }

                item(key = "meditation_focus") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonSectionEyebrow(text = "Focus")
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            MeditationFocus.entries.forEach { focus ->
                                ZyqonFilterChip(
                                    label = focus.label,
                                    selected = meditation.selectedFocus == focus,
                                    onClick = { onSelectFocus(focus) },
                                )
                            }
                        }
                    }
                }
            }

            val totalSeconds = meditation.selectedDurationMinutes * 60
            val isPausedMidSession = !isRunning && remainingSeconds in 1 until totalSeconds
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(
                        start = FrostedSpacing.pageGutter,
                        end = FrostedSpacing.pageGutter,
                        top = FrostedSpacing.xs,
                        bottom = FrostedSpacing.md,
                    ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                if (isPausedMidSession) {
                    ZyqonSecondaryPillButton(
                        text = "Reset",
                        onClick = {
                            completedBanner = false
                            endRealtimeMs = 0L
                            sessionStartRealtimeMs = 0L
                            breathCycleSeconds = 0
                            lastPlayedBreathPhase = -1
                            remainingSeconds = totalSeconds
                        },
                        modifier = Modifier.testTag("meditation_reset_button"),
                    )
                }
                ZyqonPrimaryActionButton(
                    text = when {
                        isRunning -> "Pause Session"
                        isPausedMidSession -> "Resume Session"
                        else -> "Start Session"
                    },
                    leadingIcon = if (isRunning) ZyqonIcons.Pause else ZyqonIcons.Spa,
                    onClick = {
                        if (isRunning) {
                            syncTimerFromClock()
                            endRealtimeMs = 0L
                            isRunning = false
                        } else {
                            if (remainingSeconds == 0) {
                                remainingSeconds = totalSeconds
                                breathCycleSeconds = 0
                                lastPlayedBreathPhase = -1
                            }
                            completedBanner = false
                            val now = SystemClock.elapsedRealtime()
                            endRealtimeMs = now + remainingSeconds * 1000L
                            sessionStartRealtimeMs = now - breathCycleSeconds * 1000L
                            lastPlayedBreathPhase = breathCycleSeconds / 4
                            isRunning = true
                        }
                    },
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("meditation_toggle_button"),
                )
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        val toastNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        FrostedToastContainer(
            isOpen = completedBanner,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = 84.dp + toastNavBottom,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = toastShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.16f),
                    )
                    .clip(toastShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, toastShape)
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Session completed",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${meditation.selectedDurationMinutes} min · ${meditation.selectedFocus.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
