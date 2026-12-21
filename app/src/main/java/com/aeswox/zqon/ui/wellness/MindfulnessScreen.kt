package com.aeswox.zqon.ui.wellness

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedMorphingOverflowMenu
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.MeditationFocus
import com.aeswox.zqon.data.PostWorkoutMood
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.ui.components.LocalZyqonUseNavRail
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBarSegment
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFeaturedActionCard
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonScreenHeader
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSegmentedBar
import com.aeswox.zqon.ui.components.ZyqonSessionCard
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow

@Immutable
private data class MindfulRitualPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMinutes: Int,
    val focus: MeditationFocus,
    val icon: ImageVector,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MindfulnessScreen(
    appState: ZyqonAppState,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenMeditation: () -> Unit,
    onSelectMeditationFocus: (MeditationFocus) -> Unit,
    onStartPresetMeditation: (durationMinutes: Int, focus: MeditationFocus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val useNavRail = LocalZyqonUseNavRail.current
    val bottomClearance = if (useNavRail) {
        FrostedSpacing.lg + navigationBottomInset
    } else {
        FrostedSpacing.bottomChromeClearance + navigationBottomInset
    }
    val sleep = appState.sleep
    val meditation = appState.meditation
    val moodLogs = remember(appState.history) {
        appState.history.filter { it.mood != null }.take(10)
    }

    val rituals = remember(sleep.windDownTime) {
        listOf(
            MindfulRitualPreset(
                id = "morning_clarity",
                title = "Morning Clarity",
                subtitle = "5 min · Energizing box breath",
                durationMinutes = 5,
                focus = MeditationFocus.Breathwork,
                icon = ZyqonIcons.Spa,
            ),
            MindfulRitualPreset(
                id = "post_workout_cooldown",
                title = "Post-Workout Cooldown",
                subtitle = "10 min · Heart rate down-regulation",
                durationMinutes = 10,
                focus = MeditationFocus.PostWorkout,
                icon = ZyqonIcons.SelfImprovement,
            ),
            MindfulRitualPreset(
                id = "evening_wind_down",
                title = "Evening Wind-Down",
                subtitle = "15 min · Slow exhale before ${sleep.windDownTime}",
                durationMinutes = 15,
                focus = MeditationFocus.WindDown,
                icon = ZyqonIcons.Bedtime,
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("mindfulness_tab_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.pageGutter,
                bottom = bottomClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "mindfulness_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    MindfulnessHeader(
                        meditationStreakDays = meditation.streakDays,
                        darkTheme = darkTheme,
                        onOpenMeditation = onOpenMeditation,
                        onOpenSleep = onOpenSleep,
                        onToggleDarkTheme = onToggleDarkTheme,
                    )
                }
            }

            item(key = "mindfulness_featured_meditation") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    val focusSubtitle = when (meditation.selectedFocus) {
                        MeditationFocus.Breathwork -> "Box breathing · 4s inhale, hold, exhale"
                        MeditationFocus.PostWorkout -> "Down-regulate nervous system after training"
                        MeditationFocus.WindDown -> "Slow exhale cadence to prepare for sleep"
                    }
                    ZyqonFeaturedActionCard(
                        eyebrow = "Guided Meditation",
                        title = meditation.selectedFocus.label,
                        subtitle = focusSubtitle,
                        durationBadge = "${meditation.selectedDurationMinutes} min",
                        footerMeta = "${meditation.totalSessionsLogged} sessions logged",
                        actionLabel = "Start Session",
                        actionIcon = ZyqonIcons.Play,
                        onActionClick = onOpenMeditation,
                        modifier = Modifier.testTag("mindfulness_meditation_card"),
                    )
                }
            }

            item(key = "mindfulness_focus_chips") {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    MeditationFocus.entries.forEach { focus ->
                        ZyqonFilterChip(
                            label = focus.label,
                            selected = meditation.selectedFocus == focus,
                            onClick = { onSelectMeditationFocus(focus) },
                            modifier = Modifier.testTag("mindfulness_focus_${focus.name.lowercase()}"),
                        )
                    }
                }
            }

            item(key = "mindfulness_sleep_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    SleepOverviewCard(
                        sleep = sleep,
                        onClick = onOpenSleep,
                    )
                }
            }

            if (moodLogs.isNotEmpty()) {
                item(key = "mindfulness_post_workout_mood") {
                    val latestLog = moodLogs.first()
                    val positiveCount = moodLogs.count {
                        it.mood == PostWorkoutMood.Energized || it.mood == PostWorkoutMood.Great
                    }
                    val moodCounts = PostWorkoutMood.entries.mapNotNull { mood ->
                        val c = moodLogs.count { it.mood == mood }
                        if (c > 0) mood to c else null
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mindfulness_mood_card"),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ZyqonSectionEyebrow(text = "Post-Workout Mood")
                                    latestLog.mood?.let { latestMood ->
                                        ZyqonInfoBadge(
                                            text = "Latest: ${latestMood.label}",
                                            highlighted = latestMood == PostWorkoutMood.Energized ||
                                                latestMood == PostWorkoutMood.Great,
                                        )
                                    }
                                }
                                Text(
                                    text = "$positiveCount of ${moodLogs.size} recent workouts felt Energized or Great",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                ) {
                                    moodCounts.forEach { (mood, count) ->
                                        ZyqonInfoBadge(text = "${mood.label} ×$count")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "mindfulness_rituals_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSectionHeader(
                        title = "Mindful Rituals",
                    )
                }
            }

            items(rituals, key = { it.id }) { ritual ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSessionCard(
                        title = ritual.title,
                        subtitle = ritual.subtitle,
                        leadingIcon = ritual.icon,
                        onClick = { onStartPresetMeditation(ritual.durationMinutes, ritual.focus) },
                        modifier = Modifier.testTag("mindfulness_ritual_${ritual.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun MindfulnessHeader(
    meditationStreakDays: Int,
    darkTheme: Boolean,
    onOpenMeditation: () -> Unit,
    onOpenSleep: () -> Unit,
    onToggleDarkTheme: () -> Unit,
) {
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    ZyqonScreenHeader(
        eyebrow = "Recovery & Calm",
        title = "Mindfulness",
        subtitle = "$meditationStreakDays-day calm streak",
        trailing = {
            FrostedMorphingOverflowMenu(
                items = listOf(
                    FrostedMorphingMenuItem(
                        label = "Meditation",
                        icon = ZyqonIcons.Spa,
                        onClick = onOpenMeditation,
                    ),
                    FrostedMorphingMenuItem(
                        label = "Sleep Log",
                        icon = ZyqonIcons.Bedtime,
                        onClick = onOpenSleep,
                    ),
                    FrostedMorphingMenuItem(
                        label = themeToggleLabel,
                        icon = if (darkTheme) ZyqonIcons.LightMode else ZyqonIcons.DarkMode,
                        onClick = onToggleDarkTheme,
                    ),
                ),
                contentDescription = stringResource(R.string.cd_more_options),
                modifier = Modifier.testTag("mindfulness_more_menu_button"),
            )
        },
    )
}

@Composable
private fun SleepOverviewCard(
    sleep: SleepState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageSegments = remember(sleep) {
        listOf(
            ZyqonBarSegment("Deep", sleep.deepPct.toFloat(), 0.92f),
            ZyqonBarSegment("REM", sleep.remPct.toFloat(), 0.62f),
            ZyqonBarSegment("Light", sleep.lightPct.toFloat(), 0.34f),
            ZyqonBarSegment("Awake", sleep.awakePct.toFloat(), 0.14f),
        )
    }

    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier.testTag("mindfulness_sleep_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                    ZyqonSectionEyebrow(text = "Last night's sleep")
                    FrostedNumberPopInText(
                        value = if (sleep.durationMinutes > 0) sleep.formattedDuration else "No sleep logged",
                        style = if (sleep.durationMinutes > 0) {
                            MaterialTheme.typography.headlineLarge.copy(
                                fontFeatureSettings = "tnum",
                            )
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (sleep.durationMinutes > 0) {
                            "${sleep.bedtime} – ${sleep.wakeTime}"
                        } else {
                            "Tap to record your sleep"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (sleep.durationMinutes > 0) {
                    ZyqonInfoBadge(
                        text = "${sleep.score}% Score",
                        highlighted = true,
                    )
                }
            }

            if ((sleep.deepPct + sleep.remPct + sleep.lightPct + sleep.awakePct) > 0) {
                ZyqonSegmentedBar(
                    segments = stageSegments,
                    accessibleSummary = "Sleep stages: Deep ${sleep.deepPct}%, REM ${sleep.remPct}%, Light ${sleep.lightPct}%, Awake ${sleep.awakePct}%",
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    SleepStageChip("Deep", "${sleep.deepPct}%", 0.92f)
                    SleepStageChip("REM", "${sleep.remPct}%", 0.62f)
                    SleepStageChip("Light", "${sleep.lightPct}%", 0.34f)
                    SleepStageChip("Awake", "${sleep.awakePct}%", 0.14f)
                }
            } else if (sleep.durationMinutes > 0) {
                ZyqonVolumeBarRow(
                    label = "Sleep Goal",
                    valueLabel = "${sleep.formattedDuration} / ${sleep.formattedTarget}",
                    progressFraction = sleep.targetProgressFraction,
                    emphasized = true,
                    animationKey = sleep.durationMinutes,
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Target ${sleep.formattedTarget} · Wind down ${sleep.windDownTime}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ZyqonInfoBadge(text = "Sleep Log")
            }
        }
    }
}

@Composable
private fun SleepStageChip(
    label: String,
    percent: String,
    opacity: Float,
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = opacity)),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = percent,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
