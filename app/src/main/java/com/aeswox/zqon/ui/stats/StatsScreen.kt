package com.aeswox.zqon.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedConcentricRings
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.CardioFitnessSnapshot
import com.aeswox.zqon.data.StrengthStandardsReport
import com.aeswox.zqon.data.WeekStartDay
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeStrengthStandards
import com.aeswox.zqon.data.effectiveHydrationGoalMl
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatDistance
import com.aeswox.zqon.data.formatVolume
import com.aeswox.zqon.data.formatWaterGoal
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBarSegment
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFloatingOverflowOverlay
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedBar
import com.aeswox.zqon.ui.components.ZyqonStatTileCard
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    appState: ZyqonAppState,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenWeeklyHistory: () -> Unit,
    onOpenMuscleTargets: () -> Unit,
    onOpenSteps: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val avgMinutes = if (appState.thisWeekWorkoutsCount > 0) {
        appState.thisWeekTotalMinutes / appState.thisWeekWorkoutsCount
    } else {
        0
    }
    val activeTimeDeltaCaption = remember(appState.thisWeekTotalMinutes, appState.lastWeekTotalMinutes) {
        val thisMins = appState.thisWeekTotalMinutes
        val lastMins = appState.lastWeekTotalMinutes
        when {
            lastMins <= 0 && thisMins <= 0 -> "No sessions yet"
            lastMins <= 0 -> "First active week"
            else -> {
                val pct = ((thisMins - lastMins) * 100) / lastMins
                when {
                    pct > 0 -> "+$pct% vs last wk"
                    pct < 0 -> "$pct% vs last wk"
                    else -> "Same as last wk"
                }
            }
        }
    }
    val weeklyDaily = remember(appState.thisWeekLogs, appState.preferences.weekStartDay) {
        appState.weeklyDailyMinutes()
    }
    val weeklyChartEntries = remember(weeklyDaily, appState.preferences.weekStartDay) {
        val dayLabels = if (appState.preferences.weekStartDay == WeekStartDay.Sunday) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        } else {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        }
        weeklyDaily.mapIndexed { idx, (label, mins) ->
            FrostedChartEntry(
                label = dayLabels.getOrElse(idx) { label },
                value = mins.toLong(),
            )
        }
    }
    val muscleSplits = remember(appState.muscleTargets) {
        appState.muscleTargets.map { target ->
            MuscleSplitEntry(
                id = target.id,
                label = target.muscle,
                valueLabel = "${target.completedSets} / ${target.targetSets} sets",
                progressFraction = (target.completedSets.toFloat() / target.targetSets.coerceAtLeast(1)).coerceIn(0f, 1f),
                emphasized = target.completedSets >= target.targetSets,
                empty = target.completedSets == 0,
            )
        }
    }
    val strengthReport = remember(
        appState.exercisePbs,
        appState.bodyWeightKg,
        appState.preferences.athleteGender,
        appState.ageYears,
        appState.muscleTargets,
        appState.thisWeekLogs,
    ) {
        computeStrengthStandards(appState)
    }

    val statsHazeState = remember { HazeState() }
    val weeklyHistoryLabel = stringResource(R.string.menu_weekly_history)
    val muscleTargetsLabel = stringResource(R.string.menu_muscle_targets)
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("stats_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = statsHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.sm,
                bottom = FrostedSpacing.xl + navigationBottomInset,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "stats_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    StatsHeader(
                        darkTheme = darkTheme,
                        onBack = onBack,
                        onOpenWeeklyHistory = onOpenWeeklyHistory,
                        onOpenMuscleTargets = onOpenMuscleTargets,
                        onToggleDarkTheme = onToggleDarkTheme,
                    )
                }
            }

            item(key = "stats_summary_grid") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    ZyqonStatTileCard(
                        label = stringResource(R.string.stats_active_time_label),
                        value = "${appState.thisWeekTotalMinutes}m",
                        caption = activeTimeDeltaCaption,
                        onClick = onOpenWeeklyHistory,
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("stats_active_time_card"),
                    )
                    ZyqonStatTileCard(
                        label = stringResource(R.string.stats_calories_label),
                        value = formatCommaNumber(appState.thisWeekTotalCalories),
                        caption = "${appState.thisWeekWorkoutsCount} sessions",
                        onClick = onOpenWeeklyHistory,
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("stats_calories_card"),
                    )
                }
            }

            item(key = "stats_activity_rings") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    DailyActivityRingsCard(
                        appState = appState,
                        onClick = onOpenSteps,
                    )
                }
            }

            item(key = "stats_who_modality_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    WeeklyWhoAndBalanceCard(appState = appState)
                }
            }

            if (appState.cardioFitness.hasAnyData) {
                item(key = "stats_cardio_fitness") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        CardioFitnessCard(cardioFitness = appState.cardioFitness)
                    }
                }
            }

            item(key = "stats_steps_summary") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    val steps = appState.steps
                    val weeklyTotalSteps = remember(steps.entries, steps.currentDateIso, appState.preferences.weekStartDay) {
                        steps.weeklyDailySteps(appState.preferences.weekStartDay.dayOfWeek).sumOf { it.second }
                    }
                    val distLabel = formatDistance(
                        steps.estimatedDistanceKm(appState.heightCm),
                        appState.preferences.useMetricUnits,
                    )
                    ZyqonInteractiveCard(
                        onClick = onOpenSteps,
                        modifier = Modifier.testTag("stats_steps_card"),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Weekly Steps",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatCommaNumber(weeklyTotalSteps),
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "$distLabel today",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            ZyqonVolumeBarRow(
                                label = "Weekly Goal",
                                valueLabel = "${formatCommaNumber(weeklyTotalSteps)} / ${formatCommaNumber(steps.dailyGoal * 7)}",
                                progressFraction = (weeklyTotalSteps.toFloat() / (steps.dailyGoal * 7).coerceAtLeast(1)).coerceIn(0f, 1f),
                                emphasized = weeklyTotalSteps >= steps.dailyGoal * 7,
                                animationKey = weeklyTotalSteps,
                            )
                        }
                    }
                }
            }

            item(key = "stats_daily_activity_chart") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    FrostedActivityTimelineChart(
                        entries = weeklyChartEntries,
                        rangeLabel = "This week",
                        animationKey = appState.thisWeekTotalMinutes,
                        title = stringResource(R.string.stats_activity_title),
                        unitLabel = "minutes",
                        showValues = true,
                        chartHeight = 256.dp,
                        trailingBadge = {
                            ZyqonInfoBadge(
                                text = "Avg ${avgMinutes}m",
                                highlighted = true,
                            )
                        },
                        onClick = onOpenWeeklyHistory,
                        modifier = Modifier.testTag("stats_activity_chart_card"),
                    )
                }
            }

            if (strengthReport != null) {
                item(key = "stats_strength_standards") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        StrengthStandardsCard(
                            report = strengthReport,
                            useMetricUnits = appState.preferences.useMetricUnits,
                        )
                    }
                }
            }

            item(key = "stats_muscle_split") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    MuscleSplitCard(
                        entries = muscleSplits,
                        totalSetsLabel = "${appState.muscleTargetsCompletedSets} total sets",
                        onClick = onOpenMuscleTargets,
                    )
                }
            }
        }
        }
        ZyqonFloatingOverflowOverlay(
            items = listOf(
                FrostedMorphingMenuItem(
                    label = weeklyHistoryLabel,
                    icon = ZyqonIcons.CalendarToday,
                    onClick = onOpenWeeklyHistory,
                ),
                FrostedMorphingMenuItem(
                    label = muscleTargetsLabel,
                    icon = ZyqonIcons.Tune,
                    onClick = onOpenMuscleTargets,
                ),
                FrostedMorphingMenuItem(
                    label = themeToggleLabel,
                    icon = if (darkTheme) ZyqonIcons.LightMode else ZyqonIcons.DarkMode,
                    onClick = onToggleDarkTheme,
                ),
            ),
            hazeState = statsHazeState,
            topPadding = FrostedSpacing.sm,
            contentDescription = stringResource(R.string.cd_more_options),
            testTag = "stats_more_menu_button",
        )
    }
}

@Composable
private fun StatsHeader(
    darkTheme: Boolean,
    onBack: () -> Unit,
    onOpenWeeklyHistory: () -> Unit,
    onOpenMuscleTargets: () -> Unit,
    onToggleDarkTheme: () -> Unit,
) {
    val weeklyHistoryLabel = stringResource(R.string.menu_weekly_history)
    val muscleTargetsLabel = stringResource(R.string.menu_muscle_targets)
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    ZyqonSubscreenHeader(
        eyebrow = null,
        title = stringResource(R.string.stats_screen_title),
        onBack = onBack,
        trailing = {
            Spacer(modifier = Modifier.size(FrostedSize.minimumTouchTarget))
        },
    )
}

@Composable
private fun DailyActivityRingsCard(
    appState: ZyqonAppState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val useMetric = appState.preferences.useMetricUnits
    val stepsProgress = appState.steps.rawProgressFraction.coerceIn(0f, 1.18f)
    val activeMinProgress = appState.todayActiveMinutesProgress.coerceIn(0f, 1.18f)
    val effectiveGoalMl = effectiveHydrationGoalMl(appState).coerceAtLeast(1)
    val hydrationProgress = (appState.hydration.totalMl.toFloat() / effectiveGoalMl).coerceIn(0f, 1.18f)

    val outerColor = MaterialTheme.colorScheme.onSurface
    val middleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    val innerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.50f)

    val waterDoneText = formatWaterGoal(appState.hydration.totalMl, useMetric)
    val waterGoalText = formatWaterGoal(effectiveGoalMl, useMetric)
    val summaryDesc = "Daily activity rings: " +
        "Steps ${appState.steps.todaySteps} of ${appState.steps.dailyGoal}, " +
        "Active minutes ${appState.todayActiveMinutes} of ${appState.dailyActiveMinutesGoal}, " +
        "Hydration $waterDoneText of $waterGoalText"

    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Text(
                text = "DAILY ACTIVITY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                FrostedConcentricRings(
                    outerProgress = stepsProgress,
                    middleProgress = activeMinProgress,
                    innerProgress = hydrationProgress,
                    outerColor = outerColor,
                    middleColor = middleColor,
                    innerColor = innerColor,
                    replayToken = Unit,
                    modifier = Modifier
                        .size(132.dp)
                        .semantics {
                            contentDescription = summaryDesc
                        },
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    RingMetricRow(
                        label = "Steps",
                        valueText = formatCommaNumber(appState.steps.todaySteps),
                        unit = "/ ${formatCommaNumber(appState.steps.dailyGoal)}",
                        dotColor = outerColor,
                    )
                    RingMetricRow(
                        label = "Active min",
                        valueText = "${appState.todayActiveMinutes}",
                        unit = "/ ${appState.dailyActiveMinutesGoal} min",
                        dotColor = middleColor,
                    )
                    RingMetricRow(
                        label = "Hydration",
                        valueText = waterDoneText,
                        unit = "/ $waterGoalText",
                        dotColor = innerColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun RingMetricRow(
    label: String,
    valueText: String,
    unit: String,
    dotColor: Color,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            FrostedNumberPopInText(
                value = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.xxs))
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }
    }
}

@Composable
private fun WeeklyWhoAndBalanceCard(
    appState: ZyqonAppState,
    modifier: Modifier = Modifier,
) {
    val useMetric = appState.preferences.useMetricUnits
    val aerobicMin = appState.thisWeekWhoAerobicMinutes
    val strengthDays = appState.thisWeekStrengthDays
    val strengthMin = appState.thisWeekStrengthMinutes
    val hiitMin = appState.thisWeekHiitMinutes
    val mobilityMin = appState.thisWeekMobilityMinutes
    val totalVolumeKg = appState.thisWeekTotalVolumeKg

    val segments = remember(strengthMin, hiitMin, mobilityMin) {
        listOf(
            ZyqonBarSegment("Strength", strengthMin.toFloat(), 0.90f),
            ZyqonBarSegment("HIIT", hiitMin.toFloat(), 0.56f),
            ZyqonBarSegment("Mobility", mobilityMin.toFloat(), 0.28f),
        ).filter { it.weight > 0f }
    }

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stats_who_modality_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZyqonSectionEyebrow(text = "WHO Weekly Benchmark")
                if (totalVolumeKg > 0.0) {
                    ZyqonInfoBadge(
                        text = "${formatVolume(totalVolumeKg, useMetric)} lifted",
                        highlighted = true,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonVolumeBarRow(
                    label = "Aerobic equivalent",
                    valueLabel = "$aerobicMin / 150 min",
                    progressFraction = (aerobicMin / 150f).coerceIn(0f, 1f),
                    emphasized = aerobicMin >= 150,
                    empty = aerobicMin == 0,
                    animationKey = aerobicMin,
                )
                Text(
                    text = "HIIT counts 2×; rest excluded",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonVolumeBarRow(
                    label = "Strength training",
                    valueLabel = "$strengthDays / 2+ days",
                    progressFraction = (strengthDays / 2f).coerceIn(0f, 1f),
                    emphasized = strengthDays >= 2,
                    empty = strengthDays == 0,
                    animationKey = strengthDays,
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ZyqonSectionEyebrow(text = "Training Mix")
                    Text(
                        text = "${strengthMin + hiitMin + mobilityMin} min total",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (segments.isNotEmpty()) {
                    ZyqonSegmentedBar(
                        segments = segments,
                        accessibleSummary = "Weekly training mix: Strength $strengthMin minutes, HIIT $hiitMin minutes, Mobility and cooldowns $mobilityMin minutes",
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            .semantics {
                                contentDescription = "No training minutes recorded this week"
                            },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    ModalityLegendMetric(label = "Strength", value = "${strengthMin}m", alpha = 0.90f, modifier = Modifier.weight(1f))
                    ModalityLegendMetric(label = "HIIT", value = "${hiitMin}m", alpha = 0.56f, modifier = Modifier.weight(1f))
                    ModalityLegendMetric(label = "Mobility", value = "${mobilityMin}m", alpha = 0.28f, modifier = Modifier.weight(1f))
                }

                if ((strengthMin + hiitMin) > 0 && mobilityMin == 0) {
                    Text(
                        text = "Add a Mobility workout or 10m Post-Workout Cooldown to balance training.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModalityLegendMetric(
    label: String,
    value: String,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)),
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CardioFitnessCard(
    cardioFitness: CardioFitnessSnapshot,
    modifier: Modifier = Modifier,
) {
    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stats_cardio_fitness_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZyqonSectionEyebrow(text = "Cardio Fitness")
                ZyqonInfoBadge(text = "Health Connect")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.lg),
            ) {
                cardioFitness.vo2Max?.let { vo2 ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        Text(
                            text = "VO2max",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "%.1f mL/kg/min".format(vo2),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        cardioFitness.vo2DateIso?.let { date ->
                            val formattedDate = remember(date) {
                                runCatching {
                                    LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
                                }.getOrDefault(date)
                            }
                            Text(
                                text = "Recorded $formattedDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                cardioFitness.restingHeartRateBpm?.let { bpm ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        Text(
                            text = "Resting HR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$bpm bpm",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        cardioFitness.restingHrDateIso?.let { date ->
                            val formattedDate = remember(date) {
                                runCatching {
                                    LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
                                }.getOrDefault(date)
                            }
                            Text(
                                text = "Recorded $formattedDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuscleSplitCard(
    entries: List<MuscleSplitEntry>,
    totalSetsLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier.testTag("stats_muscle_split_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.stats_muscle_split_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = totalSetsLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                entries.forEach { entry ->
                    ZyqonVolumeBarRow(
                        label = entry.label,
                        valueLabel = entry.valueLabel,
                        progressFraction = entry.progressFraction,
                        emphasized = entry.emphasized,
                        empty = entry.empty,
                        modifier = Modifier.testTag("muscle_split_${entry.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StrengthStandardsCard(
    report: StrengthStandardsReport,
    useMetricUnits: Boolean,
    modifier: Modifier = Modifier,
) {
    val balanceHighlighted = report.balanceHeadline == "Balanced"
    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stats_strength_standards_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Strength Standards",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ZyqonInfoBadge(
                    text = report.balanceHeadline,
                    highlighted = balanceHighlighted,
                )
            }
            Text(
                text = report.balanceDetail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (report.lifts.isNotEmpty()) {
                val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                    report.lifts.forEachIndexed { idx, lift ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lift.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${formatWeight(lift.bestWeightKg, useMetricUnits)} × ${lift.bestReps}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                            ) {
                                Text(
                                    text = "${"%.2f".format(lift.bodyWeightRatio)}× BW",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                ZyqonInfoBadge(
                                    text = lift.tierLabel,
                                    highlighted = lift.tierLabel == "Proficient" || lift.tierLabel == "Advanced",
                                )
                            }
                        }
                        if (idx < report.lifts.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        }
                    }
                }
            }
        }
    }
}
