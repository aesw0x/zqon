package com.aeswox.zqon.ui.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.WaterLogEntry
import com.aeswox.zqon.data.formatWaterGoal
import com.aeswox.zqon.data.formatWaterVolume
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonProgressRing
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val MetricWaterAmounts = listOf(250, 500, 750)
private val ImperialWaterAmountsMl = listOf(237, 473, 710) // 8 oz, 16 oz, 24 oz

private enum class WaterSheet {
    EditGoal,
    CustomAmount,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterIntakeScreen(
    hydration: HydrationState,
    useMetricUnits: Boolean,
    onBack: () -> Unit,
    onAddWater: (Int) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onUpdateHydrationGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
    sweatBonusMl: Int = 0,
    onRestoreEntry: ((WaterLogEntry) -> Unit)? = null,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haptics = rememberFrostedHaptics()
    val effectiveGoalMl = (hydration.goalMl + sweatBonusMl).coerceIn(1, 6500)
    val effectiveProgress = (hydration.totalMl.toFloat() / effectiveGoalMl).coerceIn(0f, 1f)
    val effectivePercent = ((hydration.totalMl.toFloat() / effectiveGoalMl) * 100f).roundToInt()
    val goalBadge = formatWaterGoal(effectiveGoalMl, useMetricUnits)
    val quickAmounts = if (useMetricUnits) MetricWaterAmounts else ImperialWaterAmountsMl
    val todayEntries = hydration.todayEntries

    var activeSheet by remember { mutableStateOf<WaterSheet?>(null) }
    var lastAddedMl by remember { mutableIntStateOf(0) }
    var deletedEntry by remember { mutableStateOf<WaterLogEntry?>(null) }
    var deletedAmountMl by remember { mutableIntStateOf(0) }
    var isUndoMode by remember { mutableStateOf(false) }
    var showWaterToast by remember { mutableStateOf(false) }
    var waterToastNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(showWaterToast, waterToastNonce) {
        if (showWaterToast) {
            delay(if (isUndoMode) 3500L else 1800L)
            showWaterToast = false
        }
    }

    val logWaterWithToast: (Int) -> Unit = { ml ->
        val crossedGoal = hydration.totalMl < effectiveGoalMl && (hydration.totalMl + ml) >= effectiveGoalMl
        haptics.perform(if (crossedGoal) FrostedHapticType.Milestone else FrostedHapticType.Confirm)
        isUndoMode = false
        lastAddedMl = ml
        showWaterToast = true
        waterToastNonce++
        onAddWater(ml)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("water_intake_screen"),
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
                item(key = "water_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            title = "Hydration",
                            onBack = onBack,
                            trailing = {
                                ZyqonCompactActionPill(
                                    label = "Goal $goalBadge",
                                    icon = ZyqonIcons.Edit,
                                    onClick = { activeSheet = WaterSheet.EditGoal },
                                    modifier = Modifier.testTag("water_edit_goal_button"),
                                )
                            },
                        )
                    }
                }

                item(key = "water_ring") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(vertical = FrostedSpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonProgressRing(
                            progress = effectiveProgress,
                            centerPrimaryText = formatWaterVolume(hydration.totalMl, useMetricUnits),
                            centerSecondaryText = "$effectivePercent% of goal",
                            accessibleSummary = "Hydration progress: ${formatWaterVolume(hydration.totalMl, useMetricUnits)} of ${formatWaterVolume(effectiveGoalMl, useMetricUnits)}, $effectivePercent percent of daily goal",
                        )
                        if (sweatBonusMl > 0) {
                            Text(
                                text = "+${formatWaterVolume(sweatBonusMl, useMetricUnits)} added for today's workout",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item(key = "water_quick_adds") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        quickAmounts.forEach { ml ->
                            ZyqonSecondaryPillButton(
                                text = "+${formatWaterVolume(ml, useMetricUnits)}",
                                onClick = { logWaterWithToast(ml) },
                                haptic = FrostedHapticType.None,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("water_quick_$ml"),
                            )
                        }
                    }
                }

                item(key = "water_log_card") {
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
                            val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Today's Log",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    ZyqonCompactActionPill(
                                        label = "Custom",
                                        icon = ZyqonIcons.Add,
                                        onClick = { activeSheet = WaterSheet.CustomAmount },
                                        modifier = Modifier.testTag("water_custom_amount_button"),
                                    )
                                }

                                if (todayEntries.isEmpty()) {
                                    Text(
                                        text = "No water logged yet today.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    todayEntries.forEachIndexed { idx, entry ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = ZyqonIcons.WaterDrop,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = formatWaterVolume(entry.amountMl, useMetricUnits),
                                                        style = MaterialTheme.typography.bodyLarge.copy(
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontFeatureSettings = "tnum",
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Text(
                                                        text = entry.timeLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(FrostedSize.minimumTouchTarget)
                                                    .clip(CircleShape)
                                                    .jellyClick(
                                                        scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                        role = Role.Button,
                                                        haptic = FrostedHapticType.None,
                                                        onClick = {
                                                            haptics.perform(FrostedHapticType.Reject)
                                                            deletedEntry = entry
                                                            deletedAmountMl = entry.amountMl
                                                            isUndoMode = true
                                                            showWaterToast = true
                                                            waterToastNonce++
                                                            onRemoveEntry(entry.id)
                                                        },
                                                    )
                                                    .semantics {
                                                        contentDescription = "Remove ${formatWaterVolume(entry.amountMl, useMetricUnits)} entry"
                                                    },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = ZyqonIcons.Delete,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        if (idx < todayEntries.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                        }
                                    }
                                }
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
                    text = "Custom Amount",
                    leadingIcon = ZyqonIcons.WaterDrop,
                    onClick = { activeSheet = WaterSheet.CustomAmount },
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("water_add_250_button"),
                )
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showWaterToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.xxl + FrostedSpacing.xl + FrostedSpacing.xs + navigationBottomInset,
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
                        text = if (isUndoMode) {
                            "Removed ${formatWaterVolume(deletedAmountMl, useMetricUnits)}"
                        } else {
                            "Logged +${formatWaterVolume(lastAddedMl, useMetricUnits)}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${formatWaterVolume(hydration.totalMl, useMetricUnits)} / ${formatWaterVolume(effectiveGoalMl, useMetricUnits)} today",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isUndoMode && deletedAmountMl > 0) {
                    ZyqonCompactActionPill(
                        label = "Undo",
                        icon = ZyqonIcons.ArrowBack,
                        onClick = {
                            val entryToRestore = deletedEntry
                            val restoreMl = deletedAmountMl
                            deletedEntry = null
                            deletedAmountMl = 0
                            isUndoMode = false
                            showWaterToast = false
                            if (entryToRestore != null && onRestoreEntry != null) {
                                onRestoreEntry(entryToRestore)
                            } else {
                                onAddWater(restoreMl)
                            }
                        },
                    )
                }
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            WaterSheet.EditGoal -> {
                var goalMl by remember(hydration.goalMl) { mutableIntStateOf(hydration.goalMl) }
                val stepMl = if (useMetricUnits) 250 else 237
                ZyqonSheetContainer(
                    title = "Hydration Goal",
                    primaryActionText = "Save Goal",
                    primaryActionTestTag = "water_save_goal_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateHydrationGoal(goalMl)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Daily Target",
                        subtitle = if (useMetricUnits) "Step ±250 ml" else "Step ±8 oz",
                        valueText = formatWaterVolume(goalMl, useMetricUnits),
                        canDecrement = goalMl > 750,
                        canIncrement = goalMl < 6000,
                        onDecrement = { goalMl = (goalMl - stepMl).coerceAtLeast(750) },
                        onIncrement = { goalMl = (goalMl + stepMl).coerceAtMost(6000) },
                        directInputText = if (useMetricUnits) {
                            goalMl.toString()
                        } else {
                            (goalMl / 29.5735).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                val ml = if (useMetricUnits) parsed else (parsed * 29.5735).roundToInt()
                                goalMl = ml.coerceIn(750, 6000)
                            }
                        },
                        modifier = Modifier.testTag("water_goal_stepper"),
                    )
                }
            }

            WaterSheet.CustomAmount -> {
                var customMl by remember(useMetricUnits) { mutableIntStateOf(if (useMetricUnits) 350 else 355) }
                val stepMl = if (useMetricUnits) 50 else 59 // 2 oz steps
                val minCustomMl = if (useMetricUnits) 50 else 59
                ZyqonSheetContainer(
                    title = "Custom Water Amount",
                    primaryActionText = "Add ${formatWaterVolume(customMl, useMetricUnits)}",
                    primaryActionHaptic = FrostedHapticType.None,
                    onPrimaryAction = {
                        logWaterWithToast(customMl)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Volume",
                        subtitle = if (useMetricUnits) "Step ±50 ml" else "Step ±2 oz",
                        valueText = formatWaterVolume(customMl, useMetricUnits),
                        canDecrement = customMl > minCustomMl,
                        canIncrement = customMl < 2000,
                        onDecrement = { customMl = (customMl - stepMl).coerceAtLeast(minCustomMl) },
                        onIncrement = { customMl = (customMl + stepMl).coerceAtMost(2000) },
                        directInputText = if (useMetricUnits) {
                            customMl.toString()
                        } else {
                            (customMl / 29.5735).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                val ml = if (useMetricUnits) parsed else (parsed * 29.5735).roundToInt()
                                customMl = ml.coerceIn(minCustomMl, 2000)
                            }
                        },
                    )
                }
            }
        }
    }
}
