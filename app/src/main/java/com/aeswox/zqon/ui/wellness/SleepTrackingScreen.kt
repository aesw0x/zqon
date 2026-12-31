package com.aeswox.zqon.ui.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.SleepOnsetLatency
import com.aeswox.zqon.data.SleepRestedFeeling
import com.aeswox.zqon.data.SleepState
import com.aeswox.zqon.data.SleepWakeUps
import com.aeswox.zqon.data.computeSleepScore
import com.aeswox.zqon.data.formatClock12h
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBarSegment
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedBar
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow
import java.time.DayOfWeek
import kotlin.math.roundToInt

private enum class SleepSheet {
    LogSleep,
    EditTarget,
}

private val SleepDaysMondayFirst = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val SleepDaysSundayFirst = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SleepTrackingScreen(
    sleep: SleepState,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    onBack: () -> Unit,
    onLogSleep: (durationMinutes: Int, score: Int, bedtime: String, wakeTime: String) -> Unit,
    onUpdateTarget: (targetMinutes: Int, windDownTime: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSheet by remember { mutableStateOf<SleepSheet?>(null) }

    val stageSegments = remember(sleep) {
        listOf(
            ZyqonBarSegment("Deep", sleep.deepPct.toFloat(), 0.92f),
            ZyqonBarSegment("REM", sleep.remPct.toFloat(), 0.62f),
            ZyqonBarSegment("Light", sleep.lightPct.toFloat(), 0.34f),
            ZyqonBarSegment("Awake", sleep.awakePct.toFloat(), 0.14f),
        )
    }

    val weeklyEntries = remember(sleep.weeklyMinutes, firstDayOfWeek) {
        val labels = if (firstDayOfWeek == DayOfWeek.SUNDAY) SleepDaysSundayFirst else SleepDaysMondayFirst
        labels.mapIndexed { idx, label ->
            val mins = sleep.weeklyMinutes.getOrElse(idx) { 0 }
            FrostedChartEntry(label = label, value = (mins / 60.0).roundToInt().toLong())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("sleep_tracking_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
                item(key = "sleep_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            title = "Sleep",
                            onBack = onBack,
                            trailing = {
                                if (sleep.durationMinutes > 0) {
                                    ZyqonInfoBadge(
                                        text = "${sleep.score}% Score",
                                        highlighted = true,
                                    )
                                }
                            },
                        )
                    }
                }

                item(key = "sleep_last_night_card") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                                        ZyqonSectionEyebrow(text = "Last Night")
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
                                    }
                                    if (sleep.durationMinutes > 0) {
                                        Text(
                                            text = "${sleep.bedtime} – ${sleep.wakeTime}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                val hasStages = (sleep.deepPct + sleep.remPct + sleep.lightPct + sleep.awakePct) > 0
                                if (hasStages) {
                                    ZyqonSegmentedBar(
                                        segments = stageSegments,
                                        accessibleSummary = "Sleep stages: Deep ${sleep.deepPct}%, REM ${sleep.remPct}%, Light ${sleep.lightPct}%, Awake ${sleep.awakePct}%",
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    ) {
                                        StageLegendItem("Deep", "${sleep.deepPct}%", 0.92f)
                                        StageLegendItem("REM", "${sleep.remPct}%", 0.62f)
                                        StageLegendItem("Light", "${sleep.lightPct}%", 0.34f)
                                        StageLegendItem("Awake", "${sleep.awakePct}%", 0.14f)
                                    }
                                } else if (sleep.durationMinutes > 0) {
                                    ZyqonVolumeBarRow(
                                        label = "Sleep Goal",
                                        valueLabel = "${sleep.formattedDuration} / ${sleep.formattedTarget}",
                                        progressFraction = sleep.targetProgressFraction,
                                        emphasized = true,
                                        animationKey = sleep.durationMinutes,
                                    )
                                } else {
                                    Text(
                                        text = "Tap Log Sleep below to record your nightly duration and recovery quality.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "sleep_weekly_trend") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedActivityTimelineChart(
                            entries = weeklyEntries,
                            rangeLabel = "7-Day Trend",
                            animationKey = sleep.weeklyMinutes,
                            title = "Sleep Hours",
                            unitLabel = "hours",
                            showValues = true,
                            chartHeight = 240.dp,
                            trailingBadge = { ZyqonInfoBadge(text = "Avg ${sleep.averageWeeklyFormatted}") },
                        )
                    }
                }

                item(key = "sleep_target_card") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonInteractiveCard(
                            onClick = { activeSheet = SleepSheet.EditTarget },
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                            modifier = Modifier.testTag("sleep_target_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                                ) {
                                    ZyqonSectionEyebrow(text = "Sleep Target")
                                    Text(
                                        text = "${sleep.formattedTarget} · Wind down ${sleep.windDownTime}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                ZyqonCompactActionPill(
                                    label = "Edit",
                                    icon = ZyqonIcons.Edit,
                                    onClick = { activeSheet = SleepSheet.EditTarget },
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(
                        start = FrostedSpacing.pageGutter,
                        end = FrostedSpacing.pageGutter,
                        top = FrostedSpacing.xs,
                        bottom = FrostedSpacing.md,
                    ),
            ) {
                ZyqonPrimaryActionButton(
                    text = "Log Sleep",
                    leadingIcon = ZyqonIcons.Bedtime,
                    onClick = { activeSheet = SleepSheet.LogSleep },
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("sleep_log_button"),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            SleepSheet.LogSleep -> {
                var bedtimeMin by remember(sleep.bedtime) {
                    mutableIntStateOf(parseClockLabelToMinutes(sleep.bedtime, 23 * 60))
                }
                var wakeTimeMin by remember(sleep.wakeTime) {
                    mutableIntStateOf(parseClockLabelToMinutes(sleep.wakeTime, 6 * 60 + 45))
                }
                var restedFeeling by remember { mutableStateOf(SleepRestedFeeling.Okay) }
                var wakeUps by remember { mutableStateOf(SleepWakeUps.None) }
                var onsetLatency by remember { mutableStateOf(SleepOnsetLatency.Normal) }

                val computedDurationMin = (wakeTimeMin - bedtimeMin + 1440) % 1440
                val isDurationValid = computedDurationMin in 60..960
                val windDownMin = remember(sleep.windDownTime) {
                    parseClockLabelToMinutes(sleep.windDownTime, 22 * 60 + 30)
                }
                val estimate = remember(
                    computedDurationMin,
                    sleep.targetMinutes,
                    bedtimeMin,
                    windDownMin,
                    restedFeeling,
                    wakeUps,
                    onsetLatency,
                ) {
                    computeSleepScore(
                        durationMinutes = computedDurationMin,
                        targetMinutes = sleep.targetMinutes,
                        bedtimeMinutesOfDay = bedtimeMin,
                        windDownMinutesOfDay = windDownMin,
                        feeling = restedFeeling,
                        wakeUps = wakeUps,
                        onset = onsetLatency,
                    )
                }
                val bedtimeLabel = formatClock12h(bedtimeMin / 60, bedtimeMin % 60)
                val wakeLabel = formatClock12h(wakeTimeMin / 60, wakeTimeMin % 60)
                val computedDurText = "${computedDurationMin / 60}h ${(computedDurationMin % 60).toString().padStart(2, '0')}m"
                val durationSubtitle = if (isDurationValid) {
                    "$computedDurText ($bedtimeLabel – $wakeLabel)"
                } else {
                    "Choose a sleep duration between 1h and 16h"
                }
                val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

                ZyqonSheetContainer(
                    title = "Log Sleep",
                    subtitle = durationSubtitle,
                    primaryActionText = if (isDurationValid) "Save Sleep · ${estimate.score}%" else "Save Sleep Log",
                    primaryActionTestTag = "sleep_save_log_button",
                    primaryActionEnabled = isDurationValid,
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        if (!isDurationValid) return@ZyqonSheetContainer
                        onLogSleep(computedDurationMin, estimate.score, bedtimeLabel, wakeLabel)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Bedtime",
                        subtitle = "Step ±15m",
                        valueText = bedtimeLabel,
                        onDecrement = { bedtimeMin = (bedtimeMin - 15 + 1440) % 1440 },
                        onIncrement = { bedtimeMin = (bedtimeMin + 15) % 1440 },
                    )
                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                    ZyqonStepperRow(
                        label = "Wake Time",
                        subtitle = "Step ±15m",
                        valueText = wakeLabel,
                        onDecrement = { wakeTimeMin = (wakeTimeMin - 15 + 1440) % 1440 },
                        onIncrement = { wakeTimeMin = (wakeTimeMin + 15) % 1440 },
                    )
                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                    SleepQuestionChipGroup(
                        question = "How rested do you feel?",
                        options = SleepRestedFeeling.entries,
                        selectedOption = restedFeeling,
                        labelOf = { it.label },
                        testTagPrefix = "sleep_feeling",
                        onSelect = { restedFeeling = it },
                    )
                    SleepQuestionChipGroup(
                        question = "Woke up during the night?",
                        options = SleepWakeUps.entries,
                        selectedOption = wakeUps,
                        labelOf = { it.label },
                        testTagPrefix = "sleep_wakeups",
                        onSelect = { wakeUps = it },
                    )
                    SleepQuestionChipGroup(
                        question = "Time to fall asleep?",
                        options = SleepOnsetLatency.entries,
                        selectedOption = onsetLatency,
                        labelOf = { it.label },
                        testTagPrefix = "sleep_onset",
                        onSelect = { onsetLatency = it },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                            .padding(FrostedSpacing.md)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Estimated sleep score ${estimate.score} percent, ${estimate.ratingLabel}. ${estimate.summary}"
                            }
                            .testTag("sleep_estimated_score_card"),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Estimated score · ${estimate.ratingLabel}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = estimate.summary,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FrostedNumberPopInText(
                            value = "${estimate.score}%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            SleepSheet.EditTarget -> {
                var targetMin by remember(sleep.targetMinutes) { mutableIntStateOf(sleep.targetMinutes) }
                var windDownMin by remember(sleep.windDownTime) {
                    mutableIntStateOf(parseClockLabelToMinutes(sleep.windDownTime, 22 * 60 + 30))
                }
                val windDownLabel = formatClock12h(windDownMin / 60, windDownMin % 60)

                ZyqonSheetContainer(
                    title = "Sleep Target",
                    subtitle = "Set your nightly recovery duration and wind-down reminder",
                    primaryActionText = "Save Target",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateTarget(targetMin, windDownLabel)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Nightly Goal",
                        subtitle = "Step ±15m",
                        valueText = "${targetMin / 60}h ${(targetMin % 60).toString().padStart(2, '0')}m",
                        canDecrement = targetMin > 300,
                        canIncrement = targetMin < 660,
                        onDecrement = { targetMin = (targetMin - 15).coerceAtLeast(300) },
                        onIncrement = { targetMin = (targetMin + 15).coerceAtMost(660) },
                    )
                    ZyqonStepperRow(
                        label = "Wind-Down Time",
                        subtitle = "Step ±15m",
                        valueText = windDownLabel,
                        onDecrement = { windDownMin = (windDownMin - 15 + 1440) % 1440 },
                        onIncrement = { windDownMin = (windDownMin + 15) % 1440 },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> SleepQuestionChipGroup(
    question: String,
    options: List<T>,
    selectedOption: T,
    labelOf: (T) -> String,
    testTagPrefix: String,
    onSelect: (T) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            options.forEach { option ->
                val label = labelOf(option)
                ZyqonFilterChip(
                    label = label,
                    selected = option == selectedOption,
                    onClick = { onSelect(option) },
                    modifier = Modifier
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .testTag("${testTagPrefix}_$option"),
                )
            }
        }
    }
}

@Composable
private fun StageLegendItem(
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

private fun parseClockLabelToMinutes(label: String, defaultMinutes: Int): Int {
    val parts = label.trim().split(" ")
    if (parts.size != 2) return defaultMinutes
    val hm = parts[0].split(":")
    if (hm.size != 2) return defaultMinutes
    val h12 = hm[0].toIntOrNull() ?: return defaultMinutes
    val min = hm[1].toIntOrNull() ?: return defaultMinutes
    val isPm = parts[1].equals("PM", ignoreCase = true)
    val h24 = when {
        h12 == 12 && !isPm -> 0
        h12 == 12 && isPm -> 12
        isPm -> (h12 % 12) + 12
        else -> h12 % 12
    }
    return ((h24 * 60) + min.coerceIn(0, 59)).coerceIn(0, 1439)
}
