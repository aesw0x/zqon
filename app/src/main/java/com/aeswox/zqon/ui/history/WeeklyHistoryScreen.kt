package com.aeswox.zqon.ui.history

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedCalendarCard
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.formatVolume
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import com.aeswox.zqon.ui.workouts.WorkoutsDefaults
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

private sealed interface HistorySheet {
    data object LogManual : HistorySheet
    data class ConfirmDelete(val log: CompletedWorkoutLog) : HistorySheet
}

private val ManualMuscleOptions = listOf("Chest", "Back", "Shoulders", "Arms", "Core", "Legs & Glutes")

private fun buildWeekRanges(
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
): List<Pair<String, String>> {
    val fmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    val thisWeekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
    return (0..2).map { offset ->
        val start = thisWeekStart.minusWeeks(offset.toLong())
        val end = start.plusDays(6)
        val range = "${start.format(fmt)} – ${end.format(fmt)}"
        val label = when (offset) {
            0 -> "This Week"
            1 -> "Last Week"
            else -> range
        }
        label to range
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WeeklyHistoryScreen(
    history: List<CompletedWorkoutLog>,
    bodyWeightKg: Double = 70.0,
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    useMetricUnits: Boolean = true,
    onBack: () -> Unit,
    onLogManualWorkout: (
        title: String,
        dateIso: String,
        durationMinutes: Int,
        setsCompleted: Int,
        calories: Int,
        muscles: List<String>,
        category: WorkoutCategory,
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteLog: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val weekRanges = remember(today, firstDayOfWeek) { buildWeekRanges(today, firstDayOfWeek) }
    var selectedWeekIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedDate by rememberSaveable { mutableStateOf(today) }
    var useCalendarWeekFilter by rememberSaveable { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<HistorySheet?>(null) }

    val markedDates = remember(history) {
        history.mapNotNull { it.parsedDate() }.toSet()
    }

    val visibleLogs = remember(history, selectedWeekIndex, selectedDate, useCalendarWeekFilter, today, firstDayOfWeek) {
        if (useCalendarWeekFilter) {
            val selectedWeekStart = selectedDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
            val selectedWeekEnd = selectedWeekStart.plusDays(6)
            val exactDateLogs = history.filter { it.parsedDate() == selectedDate }
            exactDateLogs.ifEmpty {
                history.filter { log ->
                    val d = log.parsedDate() ?: return@filter false
                    !d.isBefore(selectedWeekStart) && !d.isAfter(selectedWeekEnd)
                }
            }
        } else {
            history.filter { it.weekOffsetFrom(today, firstDayOfWeek) == selectedWeekIndex }
        }
    }

    val rangeLabel = remember(history, selectedWeekIndex, selectedDate, useCalendarWeekFilter, weekRanges, firstDayOfWeek) {
        if (useCalendarWeekFilter) {
            val fmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)
            val hasExactDateLogs = history.any { it.parsedDate() == selectedDate }
            if (hasExactDateLogs) {
                selectedDate.format(fmt)
            } else {
                val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
                val weekEnd = weekStart.plusDays(6)
                "Week of ${weekStart.format(fmt)} – ${weekEnd.format(fmt)}"
            }
        } else {
            weekRanges[selectedWeekIndex].second
        }
    }

    val totalMinutes = remember(visibleLogs) { visibleLogs.sumOf { it.durationMinutes } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("weekly_history_screen"),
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
                bottom = 96.dp + navBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "history_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        title = "Weekly History",
                        onBack = onBack,
                        trailing = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ZyqonInfoBadge(text = "${totalMinutes}m · $rangeLabel")
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.Add,
                                    contentDescription = "Log past workout",
                                    onClick = { activeSheet = HistorySheet.LogManual },
                                    modifier = Modifier.testTag("history_log_manual_button"),
                                )
                            }
                        },
                    )
                }
            }

            item(key = "history_calendar") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    FrostedCalendarCard(
                        initialSelectedDate = selectedDate,
                        markedDates = markedDates,
                        firstDayOfWeek = firstDayOfWeek,
                        onDateSelected = { date ->
                            selectedDate = date
                            val offset = CompletedWorkoutLog(
                                id = "",
                                dateIso = date.toString(),
                                dayBadge = "",
                                title = "",
                                durationMinutes = 0,
                                setsCompleted = 0,
                                calories = 0,
                                muscles = emptyList(),
                            ).weekOffsetFrom(today, firstDayOfWeek)
                            if (offset in 0..2 && date !in markedDates) {
                                selectedWeekIndex = offset
                                useCalendarWeekFilter = false
                            } else {
                                useCalendarWeekFilter = true
                                if (offset in 0..2) {
                                    selectedWeekIndex = offset
                                }
                            }
                        },
                    )
                }
            }

            item(key = "history_week_selector") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth),
                    contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    itemsIndexed(weekRanges) { index, (label, _) ->
                        ZyqonFilterChip(
                            label = label,
                            selected = !useCalendarWeekFilter && index == selectedWeekIndex,
                            onClick = {
                                useCalendarWeekFilter = false
                                selectedWeekIndex = index
                            },
                            modifier = Modifier
                                .heightIn(min = FrostedSize.minimumTouchTarget)
                                .testTag("history_week_$index"),
                        )
                    }
                }
            }

            if (visibleLogs.isEmpty()) {
                item(key = "history_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Text(
                                    text = "No completed sessions recorded for this period yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                ZyqonCompactActionPill(
                                    label = "Log Past Workout",
                                    icon = ZyqonIcons.Add,
                                    onClick = { activeSheet = HistorySheet.LogManual },
                                )
                            }
                        }
                    }
                }
            } else {
                items(visibleLogs, key = { it.id }) { log ->
                    Box(
                        modifier = Modifier
                            .animateItem()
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
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = log.dayBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val volumePart = if (log.totalVolumeKg > 0.0) {
                                            " · ${formatVolume(log.totalVolumeKg, useMetricUnits)}"
                                        } else {
                                            ""
                                        }
                                        Text(
                                            text = "${log.dateIso} · ${log.durationMinutes} min · ${log.setsCompleted} sets · ${log.calories} kcal$volumePart",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    var deleteFocused by remember { mutableStateOf(false) }
                                    val deleteFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                                    Box(
                                        modifier = Modifier
                                            .size(FrostedSize.minimumTouchTarget)
                                            .clip(CircleShape)
                                            .onFocusChanged { deleteFocused = it.isFocused }
                                            .drawBehind {
                                                if (deleteFocused) {
                                                    drawCircle(deleteFocusColor)
                                                }
                                            }
                                            .jellyClick(
                                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                role = Role.Button,
                                                onClick = { activeSheet = HistorySheet.ConfirmDelete(log) },
                                            )
                                            .semantics { contentDescription = "Delete ${log.title} log" },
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

                                if (log.muscles.isNotEmpty() || log.mood != null || log.category != WorkoutCategory.Strength) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    ) {
                                        log.mood?.let { mood ->
                                            ZyqonInfoBadge(text = "Mood: ${mood.label}", highlighted = true)
                                        }
                                        if (log.category != WorkoutCategory.Strength) {
                                            ZyqonInfoBadge(text = stringResource(log.category.labelRes))
                                        }
                                        log.muscles.forEach { muscle ->
                                            ZyqonInfoBadge(text = muscle)
                                        }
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
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.md,
                ),
        ) {
            ZyqonPrimaryActionButton(
                text = "Log Past Workout",
                leadingIcon = ZyqonIcons.Add,
                onClick = { activeSheet = HistorySheet.LogManual },
                applyNavBarPadding = true,
                modifier = Modifier.testTag("history_log_manual_bottom_button"),
            )
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            HistorySheet.LogManual -> {
                var titleDraft by remember { mutableStateOf("") }
                var daysBack by remember { mutableIntStateOf(0) }
                var durationMin by remember { mutableIntStateOf(40) }
                var setsCount by remember { mutableIntStateOf(12) }
                var manualKcalOverride by remember { mutableStateOf<Int?>(null) }
                var selectedCategory by remember { mutableStateOf(WorkoutCategory.Strength) }
                val chosenMuscles = remember { mutableStateListOf("Chest") }

                val targetDate = today.minusDays(daysBack.toLong())
                val targetDateLabel = when (daysBack) {
                    0 -> "Today"
                    1 -> "Yesterday"
                    else -> targetDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
                }
                val autoKcal = ((5.0 * bodyWeightKg * (durationMin / 60.0)) + (setsCount * 4.0)).roundToInt()
                val effectiveKcal = manualKcalOverride ?: autoKcal

                ZyqonSheetContainer(
                    title = "Log Past Workout",
                    subtitle = "Updates your weekly muscle map and streak",
                    primaryActionText = "Save Workout Log",
                    primaryActionTestTag = "history_save_manual_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onLogManualWorkout(
                            titleDraft.trim().ifEmpty { "Manual Workout" },
                            targetDate.toString(),
                            durationMin,
                            setsCount,
                            effectiveKcal,
                            chosenMuscles.toList(),
                            selectedCategory,
                        )
                        activeSheet = null
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                        Text(
                            text = "Workout Title",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = titleDraft,
                            onValueChange = { titleDraft = it },
                            singleLine = true,
                            placeholder = { Text("e.g. Upper Push") },
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ZyqonStepperRow(
                        label = "Date",
                        subtitle = "Up to 14 days back",
                        valueText = targetDateLabel,
                        canDecrement = daysBack < 14,
                        canIncrement = daysBack > 0,
                        onDecrement = { daysBack = (daysBack + 1).coerceAtMost(14) },
                        onIncrement = { daysBack = (daysBack - 1).coerceAtLeast(0) },
                    )
                    ZyqonStepperRow(
                        label = "Duration",
                        valueText = "$durationMin min",
                        canDecrement = durationMin > 5,
                        canIncrement = durationMin < 180,
                        onDecrement = { durationMin = (durationMin - 5).coerceAtLeast(5) },
                        onIncrement = { durationMin = (durationMin + 5).coerceAtMost(180) },
                        directInputText = durationMin.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { d -> durationMin = d.coerceIn(5, 300) } },
                    )
                    ZyqonStepperRow(
                        label = "Sets Completed",
                        valueText = "$setsCount",
                        canDecrement = setsCount > 1,
                        canIncrement = setsCount < 60,
                        onDecrement = { setsCount = (setsCount - 1).coerceAtLeast(1) },
                        onIncrement = { setsCount = (setsCount + 1).coerceAtMost(60) },
                        directInputText = setsCount.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { s -> setsCount = s.coerceIn(0, 120) } },
                    )
                    ZyqonStepperRow(
                        label = "Calories Burned",
                        subtitle = if (manualKcalOverride == null) "Auto estimate" else "Manual",
                        valueText = "$effectiveKcal kcal",
                        canDecrement = effectiveKcal > 0,
                        canIncrement = effectiveKcal < 2500,
                        onDecrement = { manualKcalOverride = (effectiveKcal - 25).coerceAtLeast(0) },
                        onIncrement = { manualKcalOverride = (effectiveKcal + 25).coerceAtMost(2500) },
                        directInputText = effectiveKcal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { c -> manualKcalOverride = c.coerceIn(0, 4000) } },
                    )
                    ZyqonSectionEyebrow(text = "Training Style")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        WorkoutsDefaults.creatableCategories.forEach { category ->
                            ZyqonFilterChip(
                                label = stringResource(category.labelRes),
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                modifier = Modifier.heightIn(min = FrostedSize.minimumTouchTarget),
                            )
                        }
                    }
                    ZyqonSectionEyebrow(text = "Muscles Worked")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ManualMuscleOptions.forEach { muscle ->
                            val selected = muscle in chosenMuscles
                            val isLastSelected = selected && chosenMuscles.size == 1
                            ZyqonFilterChip(
                                label = muscle,
                                selected = selected,
                                onClick = {
                                    if (isLastSelected) return@ZyqonFilterChip
                                    if (selected) {
                                        chosenMuscles.remove(muscle)
                                    } else {
                                        chosenMuscles.add(muscle)
                                    }
                                },
                                modifier = Modifier
                                    .alpha(if (isLastSelected) 0.55f else 1f)
                                    .semantics { if (isLastSelected) disabled() },
                            )
                        }
                    }
                }
            }

            is HistorySheet.ConfirmDelete -> {
                ZyqonSheetContainer(
                    title = "Remove Workout Log?",
                    subtitle = "Deletes \"${sheet.log.title}\" (${sheet.log.dateIso}) and recalculates your weekly muscle sets & streak.",
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Keep log",
                        onClick = { activeSheet = null },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZyqonPrimaryActionButton(
                        text = "Delete log",
                        destructive = true,
                        onClick = {
                            onDeleteLog(sheet.log.id)
                            activeSheet = null
                        },
                    )
                }
            }
        }
    }
}
