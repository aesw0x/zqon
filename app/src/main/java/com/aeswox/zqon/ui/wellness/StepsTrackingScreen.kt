package com.aeswox.zqon.ui.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.StepsState
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatDistance
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonProgressRing
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStatTileCard
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import java.time.DayOfWeek
import kotlinx.coroutines.delay

private enum class StepsSheet {
    EditGoal,
    ManualEntry,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepsTrackingScreen(
    steps: StepsState,
    heightCm: Int,
    bodyWeightKg: Double,
    useMetricUnits: Boolean,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    hasHardwareSensor: Boolean,
    hasActivityPermission: Boolean,
    healthSyncEnabled: Boolean,
    onBack: () -> Unit,
    onRequestActivityPermission: () -> Unit,
    onEnableHealthSync: () -> Unit,
    onAddManualSteps: (Int) -> Unit,
    onSetManualSteps: (Int) -> Unit,
    onUpdateGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haptics = rememberFrostedHaptics()
    var activeSheet by remember { mutableStateOf<StepsSheet?>(null) }
    var lastQuickAddDelta by remember { mutableIntStateOf(0) }
    var showUndoToast by remember { mutableStateOf(false) }
    var undoToastNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(showUndoToast, undoToastNonce) {
        if (showUndoToast) {
            delay(3500L)
            showUndoToast = false
        }
    }

    val weeklyEntries = remember(steps.entries, steps.currentDateIso, firstDayOfWeek) {
        steps.weeklyDailySteps(firstDayOfWeek).map { (label, count) ->
            FrostedChartEntry(label = label, value = count.toLong())
        }
    }
    val distanceLabel = formatDistance(steps.estimatedDistanceKm(heightCm), useMetricUnits)
    val kcalBurned = steps.estimatedCalories(bodyWeightKg)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("steps_tracking_screen"),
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
                bottom = FrostedSpacing.xl + navBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "steps_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        eyebrow = "Daily Movement",
                        title = "Steps",
                        onBack = onBack,
                        trailing = {
                            ZyqonCompactActionPill(
                                label = "Goal ${formatCommaNumber(steps.dailyGoal)}",
                                icon = ZyqonIcons.Edit,
                                onClick = { activeSheet = StepsSheet.EditGoal },
                                modifier = Modifier.testTag("steps_edit_goal_button"),
                            )
                        },
                    )
                }
            }

            item(key = "steps_ring") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(vertical = FrostedSpacing.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    ZyqonProgressRing(
                        progress = steps.progressFraction,
                        centerPrimaryText = formatCommaNumber(steps.todaySteps),
                        centerSecondaryText = "${steps.percentComplete}% of goal",
                        accessibleSummary = "Steps walked today: ${steps.todaySteps} of ${steps.dailyGoal} steps, ${steps.percentComplete} percent of goal",
                    )
                }
            }

            item(key = "steps_metrics_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    ZyqonStatTileCard(
                        label = "Distance",
                        value = distanceLabel,
                        modifier = Modifier.weight(1.15f),
                    )
                    ZyqonStatTileCard(
                        label = "Active Burn",
                        value = "${formatCommaNumber(kcalBurned)} kcal",
                        modifier = Modifier.weight(0.85f),
                    )
                }
            }

            item(key = "steps_manual_controls") {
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
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    ZyqonSectionEyebrow(text = "Manual Steps")
                                    Text(
                                        text = "Add treadmill or uncarried steps",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Spacer(modifier = Modifier.width(FrostedSpacing.sm))
                                ZyqonCompactActionPill(
                                    label = "Custom",
                                    icon = ZyqonIcons.Edit,
                                    onClick = { activeSheet = StepsSheet.ManualEntry },
                                    modifier = Modifier.testTag("steps_custom_manual_button"),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            ) {
                                listOf(500, 1000, 2500).forEach { delta ->
                                    ZyqonSecondaryPillButton(
                                        text = "+${formatCommaNumber(delta)}",
                                        haptic = FrostedHapticType.None,
                                        onClick = {
                                            val crossedGoal = steps.todaySteps < steps.dailyGoal &&
                                                (steps.todaySteps + delta) >= steps.dailyGoal
                                            haptics.perform(
                                                if (crossedGoal) FrostedHapticType.Milestone else FrostedHapticType.Confirm,
                                            )
                                            lastQuickAddDelta = delta
                                            showUndoToast = true
                                            undoToastNonce++
                                            onAddManualSteps(delta)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("steps_add_$delta"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "steps_sensor_status") {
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
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = ZyqonIcons.Footsteps,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column {
                                        ZyqonSectionEyebrow(text = "Step Source")
                                        Text(
                                            text = when {
                                                !hasHardwareSensor -> "Manual step logging"
                                                !hasActivityPermission -> "Step sensor permission needed"
                                                !healthSyncEnabled -> "Auto step tracking paused"
                                                else -> "Hardware step counter active"
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }

                                if (hasHardwareSensor && !hasActivityPermission) {
                                    ZyqonCompactActionPill(
                                        label = "Allow",
                                        icon = ZyqonIcons.Check,
                                        onClick = onRequestActivityPermission,
                                        modifier = Modifier.testTag("steps_request_permission_button"),
                                    )
                                } else if (hasHardwareSensor && !healthSyncEnabled) {
                                    ZyqonCompactActionPill(
                                        label = "Enable",
                                        icon = ZyqonIcons.Check,
                                        onClick = onEnableHealthSync,
                                        modifier = Modifier.testTag("steps_enable_sync_button"),
                                    )
                                } else {
                                    ZyqonInfoBadge(
                                        text = if (hasHardwareSensor) "Live" else "Manual",
                                        highlighted = hasHardwareSensor,
                                    )
                                }
                            }

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            )

                            Text(
                                text = when {
                                    steps.todayHealthConnectSteps > 0 ->
                                        "Health Connect: ${formatCommaNumber(steps.todayHealthConnectSteps)} · Sensor: ${formatCommaNumber(steps.todaySensorSteps)} · Manual: ${formatCommaNumber(steps.todayManualSteps)}"
                                    hasHardwareSensor ->
                                        "Sensor: ${formatCommaNumber(steps.todaySensorSteps)} · Manual: ${formatCommaNumber(steps.todayManualSteps)}"
                                    else ->
                                        "No step sensor detected. Use quick add or enter steps below."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "steps_weekly_chart") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    FrostedActivityTimelineChart(
                        entries = weeklyEntries,
                        rangeLabel = "This Week",
                        animationKey = steps.todaySteps,
                        title = "Weekly Steps",
                        unitLabel = "steps",
                        showValues = true,
                        chartHeight = 240.dp,
                        trailingBadge = {
                            val weeklyTotal = weeklyEntries.sumOf { it.value.toInt() }
                            ZyqonInfoBadge(text = "${formatCommaNumber(weeklyTotal)} total")
                        },
                    )
                }
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showUndoToast && lastQuickAddDelta > 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.lg + navBottom,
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
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = toastShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Text(
                    text = "Added +${formatCommaNumber(lastQuickAddDelta)} steps",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ZyqonCompactActionPill(
                    label = "Undo",
                    icon = ZyqonIcons.ArrowBack,
                    onClick = {
                        val revertTo = (steps.todayManualSteps - lastQuickAddDelta).coerceAtLeast(0)
                        lastQuickAddDelta = 0
                        showUndoToast = false
                        onSetManualSteps(revertTo)
                    },
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            StepsSheet.EditGoal -> {
                var goalDraft by remember(steps.dailyGoal) { mutableIntStateOf(steps.dailyGoal) }
                ZyqonSheetContainer(
                    title = "Daily Step Goal",
                    primaryActionText = "Save Goal",
                    primaryActionTestTag = "steps_save_goal_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateGoal(goalDraft)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Daily Target",
                        subtitle = "2,000 – 30,000 steps",
                        valueText = formatCommaNumber(goalDraft),
                        canDecrement = goalDraft > 2000,
                        canIncrement = goalDraft < 30000,
                        onDecrement = { goalDraft = (goalDraft - 500).coerceAtLeast(2000) },
                        onIncrement = { goalDraft = (goalDraft + 500).coerceAtMost(30000) },
                        directInputText = goalDraft.toString(),
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                goalDraft = parsed.coerceIn(2000, 30000)
                            }
                        },
                    )
                }
            }

            StepsSheet.ManualEntry -> {
                var manualDraft by remember(steps.todayManualSteps) {
                    mutableIntStateOf(steps.todayManualSteps)
                }
                ZyqonSheetContainer(
                    title = "Manual Steps",
                    subtitle = "Kept separate from sensor steps",
                    primaryActionText = "Save Manual Steps",
                    primaryActionTestTag = "steps_save_manual_button",
                    primaryActionHaptic = FrostedHapticType.None,
                    onPrimaryAction = {
                        val delta = manualDraft - steps.todayManualSteps
                        val crossedGoal = delta > 0 &&
                            steps.todaySteps < steps.dailyGoal &&
                            (steps.todaySteps + delta) >= steps.dailyGoal
                        haptics.perform(
                            if (crossedGoal) FrostedHapticType.Milestone else FrostedHapticType.Confirm,
                        )
                        onSetManualSteps(manualDraft)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Manual Steps Today",
                        subtitle = "Step ±250",
                        valueText = formatCommaNumber(manualDraft),
                        canDecrement = manualDraft > 0,
                        canIncrement = manualDraft < 100000,
                        onDecrement = { manualDraft = (manualDraft - 250).coerceAtLeast(0) },
                        onIncrement = { manualDraft = (manualDraft + 250).coerceAtMost(100000) },
                        directInputText = manualDraft.toString(),
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                manualDraft = parsed.coerceIn(0, 100000)
                            }
                        },
                    )
                }
            }
        }
    }
}
