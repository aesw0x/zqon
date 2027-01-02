package com.aeswox.zqon.ui.workouts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedTextPopInText
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.WeeklyPlanPreset
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.computeSupersetLabels
import com.aeswox.zqon.data.supersetGroupIndicesAt
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonPreferenceToggleRow
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion

private sealed interface PlannerSheet {
    data object EditDay : PlannerSheet
    data object ConfirmClearDay : PlannerSheet
    data class EditExercise(val planned: PlannedExercise) : PlannerSheet
    data object Presets : PlannerSheet
    data class SavePreset(
        val applyAfterSave: WeeklyPlanPreset? = null,
        val syncWeeklyGoalAfterSave: Boolean = false,
    ) : PlannerSheet
    data class ConfirmApplyPreset(val preset: WeeklyPlanPreset) : PlannerSheet
    data class ConfirmDeletePreset(val preset: WeeklyPlanPreset) : PlannerSheet
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeeklyPlannerScreen(
    days: List<WeeklySplitDay>,
    initialDayKey: String,
    useMetricUnits: Boolean,
    onBack: () -> Unit,
    onAddExerciseToDay: (String) -> Unit,
    onExerciseClick: (dayKey: String, exerciseId: String) -> Unit,
    onMoveExercise: (dayKey: String, fromIndex: Int, toIndex: Int) -> Unit,
    onRemoveExercise: (dayKey: String, plannedId: String) -> Unit,
    onStartDay: (WeeklySplitDay) -> Unit,
    onUpdateDayDetails: (dayKey: String, title: String, isRest: Boolean) -> Unit = { _, _, _ -> },
    onClearDayExercises: (dayKey: String) -> Unit = {},
    modifier: Modifier = Modifier,
    exerciseLookup: (String) -> ExerciseDefinition? = { null },
    defaultRestSeconds: Int = 60,
    weightStepKg: Double = 2.5,
    onUpdateExercise: (dayKey: String, updated: PlannedExercise) -> Unit = { _, _ -> },
    onToggleSupersetWithNext: ((dayKey: String, index: Int) -> Unit)? = null,
    onUnlinkSuperset: ((dayKey: String, index: Int) -> Unit)? = null,
    weeklyPresets: List<WeeklyPlanPreset> = emptyList(),
    activeWeeklyPresetId: String? = null,
    onSaveWeekAsPreset: (name: String, description: String) -> Unit = { _, _ -> },
    onUpdateWeeklyPreset: (presetId: String, name: String?, description: String?) -> Unit = { _, _, _ -> },
    onApplyWeeklyPreset: (presetId: String, syncWeeklyGoal: Boolean) -> Unit = { _, _ -> },
    onDeleteWeeklyPreset: (presetId: String) -> Unit = {},
    presetMatchesSplit: ((WeeklyPlanPreset) -> Boolean)? = null,
) {
    var selectedDayKey by rememberSaveable { mutableStateOf(initialDayKey) }
    val selectedDay = days.firstOrNull { it.key == selectedDayKey } ?: days.first()
    val activeDaysCount = days.count { !it.isRecoveryOrRest }
    val activePreset = remember(weeklyPresets, activeWeeklyPresetId) {
        weeklyPresets.firstOrNull { it.id == activeWeeklyPresetId }
    }
    val hasUnsavedChanges = remember(activePreset, days, presetMatchesSplit) {
        activePreset == null || !(presetMatchesSplit?.invoke(activePreset) ?: activePreset.matchesSplit(days))
    }
    val reducedMotion = rememberFrostedReducedMotion()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var sheetStack by remember { mutableStateOf<List<PlannerSheet>>(emptyList()) }
    val activeSheet = sheetStack.lastOrNull()
    fun openRootSheet(sheet: PlannerSheet) {
        sheetStack = listOf(sheet)
    }
    fun pushSheet(sheet: PlannerSheet) {
        sheetStack = sheetStack + sheet
    }
    fun popSheet() {
        sheetStack = sheetStack.dropLast(1)
    }
    fun closeSheets() {
        sheetStack = emptyList()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("weekly_planner_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                state = listState,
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
                item(key = "planner_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            eyebrow = "Split Schedule",
                            title = "Weekly Plan",
                            onBack = onBack,
                            backContentDescription = "Back",
                            trailing = {
                                ZyqonCompactActionPill(
                                    label = "Presets",
                                    icon = ZyqonIcons.CalendarMonth,
                                    onClick = { openRootSheet(PlannerSheet.Presets) },
                                    modifier = Modifier.testTag("planner_presets_button"),
                                )
                            },
                        )
                    }
                }

                item(key = "day_selector_pills") {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .physicsBounceOverscroll(isHorizontal = true)
                            .testTag("weekly_planner_day_strip"),
                        contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        items(days, key = { it.key }) { day ->
                            DayPill(
                                day = day,
                                selected = day.key == selectedDay.key,
                                onClick = { selectedDayKey = day.key },
                                modifier = Modifier
                                    .widthIn(min = FrostedSize.minimumTouchTarget)
                                    .testTag("planner_day_${day.key}"),
                            )
                        }
                    }
                }

                item(key = "selected_day_card") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        AnimatedContent(
                            targetState = selectedDay,
                            transitionSpec = {
                                val targetIdx = days.indexOfFirst { it.key == targetState.key }
                                val initialIdx = days.indexOfFirst { it.key == initialState.key }
                                val direction = if (targetIdx >= initialIdx) 1 else -1
                                ZyqonMotion.contentSwitchTransition(
                                    direction = direction,
                                    reducedMotion = reducedMotion,
                                )
                            },
                            label = "plannerDayTransition",
                        ) { day ->
                            SelectedDayRoutineCard(
                                day = day,
                                useMetricUnits = useMetricUnits,
                                onEditDay = { openRootSheet(PlannerSheet.EditDay) },
                                onExerciseClick = { exId -> onExerciseClick(day.key, exId) },
                                onEditExercise = { planned -> openRootSheet(PlannerSheet.EditExercise(planned)) },
                                onAddExercise = { onAddExerciseToDay(day.key) },
                            )
                        }
                    }
                }

                item(key = "week_at_a_glance") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonSectionEyebrow(
                            text = "Week at a glance",
                        )
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(
                                horizontal = FrostedSpacing.pageGutter,
                                vertical = FrostedSpacing.xs,
                            ),
                        ) {
                            val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            days.forEachIndexed { index, day ->
                                val isSelected = day.key == selectedDay.key
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(FrostedRadius.medium))
                                        .jellyClick(
                                            scaleDownTo = ZyqonMotion.PressScaleCard,
                                            role = Role.Button,
                                            onClick = {
                                                selectedDayKey = day.key
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(0)
                                                }
                                            },
                                        )
                                        .padding(vertical = FrostedSpacing.sm, horizontal = FrostedSpacing.xxs)
                                        .testTag("planner_glance_${day.key}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = day.shortLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else if (day.isRecoveryOrRest) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.width(40.dp),
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = day.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            ),
                                            color = if (day.isRecoveryOrRest && !isSelected) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = day.focusLabel.substringAfter("· ").trim(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                                    Text(
                                        text = if (day.exercises.isEmpty()) "Rest" else day.compactDuration,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (index < days.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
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
                    text = selectedDay.ctaLabel,
                    leadingIcon = ZyqonIcons.Play,
                    onClick = { onStartDay(selectedDay) },
                    enabled = selectedDay.exercises.isNotEmpty(),
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("planner_start_day_button"),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = ::closeSheets,
        onBackPress = if (sheetStack.size > 1) ::popSheet else null,
    ) { sheet ->
        when (sheet) {
            PlannerSheet.EditDay -> {
                var titleDraft by remember(selectedDay.key) { mutableStateOf(selectedDay.title) }
                var isRestDraft by remember(selectedDay.key) { mutableStateOf(selectedDay.isRecoveryOrRest) }

                ZyqonSheetContainer(
                    title = "Edit ${selectedDay.fullName}",
                    primaryActionText = "Save Day",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateDayDetails(selectedDay.key, titleDraft, isRestDraft)
                        closeSheets()
                    },
                ) {
                    Text(
                        text = "Day name",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Push Day") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZyqonPreferenceToggleRow(
                        title = "Rest or recovery day",
                        icon = ZyqonIcons.Spa,
                        checked = isRestDraft,
                        onCheckedChange = { isRestDraft = it },
                    )
                    if (selectedDay.exercises.isNotEmpty()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        )
                        ZyqonSecondaryPillButton(
                            text = if (selectedDay.exercises.size == 1) {
                                "Remove All Exercises (1)"
                            } else {
                                "Remove All Exercises (${selectedDay.exercises.size})"
                            },
                            leadingIcon = ZyqonIcons.Delete,
                            destructive = true,
                            onClick = { pushSheet(PlannerSheet.ConfirmClearDay) },
                            modifier = Modifier.testTag("planner_day_clear_all_button"),
                        )
                    }
                }
            }

            PlannerSheet.ConfirmClearDay -> {
                val exerciseCount = selectedDay.exercises.size
                ZyqonSheetContainer(
                    title = "Remove all exercises from ${selectedDay.fullName}?",
                    subtitle = if (exerciseCount == 1) {
                        "This removes 1 exercise and sets ${selectedDay.fullName} to rest."
                    } else {
                        "This removes all $exerciseCount exercises and sets ${selectedDay.fullName} to rest."
                    },
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Cancel",
                        onClick = ::popSheet,
                    )
                    ZyqonPrimaryActionButton(
                        text = "Remove All Exercises",
                        leadingIcon = ZyqonIcons.Delete,
                        destructive = true,
                        onClick = {
                            onClearDayExercises(selectedDay.key)
                            closeSheets()
                        },
                        modifier = Modifier.testTag("planner_day_clear_all_confirm"),
                    )
                }
            }

            is PlannerSheet.EditExercise -> {
                val planned = sheet.planned
                val def = remember(planned.id, exerciseLookup) {
                    exerciseLookup(planned.exerciseId) ?: ExerciseDefinition(
                        id = planned.exerciseId,
                        name = planned.name,
                        category = "Exercise",
                        muscles = emptyList(),
                        equipment = "Custom",
                        pbWeightKg = 0.0,
                        pbReps = 0,
                        pbDate = "",
                        formCues = emptyList(),
                        defaultTrackingMode = planned.trackingMode,
                        iconKey = planned.iconKey,
                    )
                }
                val currentIdx = selectedDay.exercises.indexOfFirst { it.id == planned.id }
                val livePlanned = selectedDay.exercises.getOrNull(currentIdx) ?: planned
                val canMoveUp = currentIdx > 0
                val canMoveDown = currentIdx in 0 until selectedDay.exercises.lastIndex
                val nextIsSetsReps = canMoveDown &&
                    livePlanned.trackingMode == ExerciseTrackingMode.SetsReps &&
                    selectedDay.exercises[currentIdx + 1].trackingMode == ExerciseTrackingMode.SetsReps
                val linkedWithNext = nextIsSetsReps &&
                    livePlanned.supersetGroupId != null &&
                    livePlanned.supersetGroupId == selectedDay.exercises[currentIdx + 1].supersetGroupId
                val canToggleSuperset = nextIsSetsReps && onToggleSupersetWithNext != null
                val canUnlinkSuperset = currentIdx >= 0 &&
                    supersetGroupIndicesAt(selectedDay.exercises, currentIdx).isNotEmpty() &&
                    !linkedWithNext &&
                    onUnlinkSuperset != null
                val hasReorderOrSupersetActions = canMoveUp || canMoveDown || canToggleSuperset || canUnlinkSuperset
                ZyqonExerciseConfigSheetContent(
                    exercise = def,
                    initialPlanned = livePlanned,
                    defaultRestSeconds = defaultRestSeconds,
                    weightStepKg = weightStepKg,
                    useMetricUnits = useMetricUnits,
                    confirmLabel = "Save Changes",
                    onConfirm = { updated ->
                        onUpdateExercise(
                            selectedDay.key,
                            updated.copy(
                                supersetGroupId = if (updated.trackingMode == ExerciseTrackingMode.SetsReps) {
                                    livePlanned.supersetGroupId
                                } else {
                                    null
                                },
                            ),
                        )
                        closeSheets()
                    },
                    onRemove = {
                        onRemoveExercise(selectedDay.key, planned.id)
                        closeSheets()
                    },
                    removeLabel = "Remove from ${selectedDay.fullName}",
                    removeTestTag = "planner_sheet_remove",
                    extraActions = if (hasReorderOrSupersetActions) {
                        {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                ZyqonSectionEyebrow(
                                    text = if (currentIdx >= 0) {
                                        "Order (#${currentIdx + 1} of ${selectedDay.exercises.size})"
                                    } else {
                                        "Exercise Actions"
                                    },
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                ) {
                                    if (canMoveUp) {
                                        ZyqonCompactActionPill(
                                            label = "Move Up",
                                            icon = ZyqonIcons.ArrowUp,
                                            onClick = {
                                                onMoveExercise(selectedDay.key, currentIdx, currentIdx - 1)
                                            },
                                            modifier = Modifier.testTag("planner_sheet_move_up"),
                                        )
                                    }
                                    if (canMoveDown) {
                                        ZyqonCompactActionPill(
                                            label = "Move Down",
                                            icon = ZyqonIcons.ArrowDown,
                                            onClick = {
                                                onMoveExercise(selectedDay.key, currentIdx, currentIdx + 1)
                                            },
                                            modifier = Modifier.testTag("planner_sheet_move_down"),
                                        )
                                    }
                                    if (canToggleSuperset) {
                                        ZyqonCompactActionPill(
                                            label = if (linkedWithNext) "Unlink superset" else "Superset with next",
                                            icon = ZyqonIcons.SwapHoriz,
                                            onClick = { onToggleSupersetWithNext(selectedDay.key, currentIdx) },
                                            modifier = Modifier.testTag("planner_sheet_toggle_superset"),
                                        )
                                    }
                                    if (canUnlinkSuperset) {
                                        ZyqonCompactActionPill(
                                            label = "Unlink superset",
                                            icon = ZyqonIcons.Close,
                                            onClick = { onUnlinkSuperset(selectedDay.key, currentIdx) },
                                            modifier = Modifier.testTag("planner_sheet_unlink_superset"),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        null
                    },
                )
            }

            PlannerSheet.Presets -> {
                val customPresets = remember(weeklyPresets) { weeklyPresets.filter { it.isCustom } }
                val starterPresets = remember(weeklyPresets) { weeklyPresets.filterNot { it.isCustom } }
                ZyqonSheetContainer(
                    title = "Weekly Presets",
                    subtitle = "$activeDaysCount of 7 training days in your current plan",
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonCompactActionPill(
                            label = "Save Current Week",
                            icon = ZyqonIcons.Add,
                            onClick = { pushSheet(PlannerSheet.SavePreset()) },
                            modifier = Modifier.testTag("planner_save_preset_button"),
                        )
                        if (activePreset != null && activePreset.isCustom && hasUnsavedChanges) {
                            ZyqonCompactActionPill(
                                label = "Update \"${activePreset.name}\"",
                                icon = ZyqonIcons.Check,
                                onClick = {
                                    onUpdateWeeklyPreset(activePreset.id, null, null)
                                    closeSheets()
                                },
                                modifier = Modifier.testTag("planner_update_preset_button"),
                            )
                        }
                    }

                    if (customPresets.isNotEmpty()) {
                        ZyqonSectionEyebrow(text = "Saved Presets")
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                            customPresets.forEach { preset ->
                                val isActive = preset.id == activeWeeklyPresetId
                                WeeklyPresetRowCard(
                                    preset = preset,
                                    isActive = isActive,
                                    hasUnsavedChanges = isActive && hasUnsavedChanges,
                                    onClick = {
                                        if (isActive && !hasUnsavedChanges) {
                                            closeSheets()
                                        } else {
                                            pushSheet(PlannerSheet.ConfirmApplyPreset(preset))
                                        }
                                    },
                                    onDelete = {
                                        pushSheet(PlannerSheet.ConfirmDeletePreset(preset))
                                    },
                                )
                            }
                        }
                    }

                    if (starterPresets.isNotEmpty()) {
                        ZyqonSectionEyebrow(text = "Starter Templates")
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                            starterPresets.forEach { preset ->
                                val isActive = preset.id == activeWeeklyPresetId
                                WeeklyPresetRowCard(
                                    preset = preset,
                                    isActive = isActive,
                                    hasUnsavedChanges = isActive && hasUnsavedChanges,
                                    onClick = {
                                        if (isActive && !hasUnsavedChanges) {
                                            closeSheets()
                                        } else {
                                            pushSheet(PlannerSheet.ConfirmApplyPreset(preset))
                                        }
                                    },
                                    onDelete = null,
                                )
                            }
                        }
                    }
                }
            }

            is PlannerSheet.SavePreset -> {
                var nameDraft by remember(sheet) { mutableStateOf("") }
                var noteDraft by remember(sheet) { mutableStateOf("") }
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                )
                ZyqonSheetContainer(
                    title = "Save Weekly Preset",
                    subtitle = "Saves your current $activeDaysCount-day split.",
                ) {
                    Text(
                        text = "Preset name",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Hypertrophy Block") },
                        shape = CircleShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_preset_name_input"),
                    )
                    Text(
                        text = "Note (optional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Gym dumbbells") },
                        shape = CircleShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZyqonPrimaryActionButton(
                        text = if (sheet.applyAfterSave != null) "Save & Apply" else "Save Preset",
                        enabled = nameDraft.trim().isNotEmpty(),
                        onClick = {
                            onSaveWeekAsPreset(nameDraft.trim(), noteDraft.trim())
                            val targetPreset = sheet.applyAfterSave
                            if (targetPreset != null) {
                                onApplyWeeklyPreset(targetPreset.id, sheet.syncWeeklyGoalAfterSave)
                                closeSheets()
                            } else {
                                popSheet()
                            }
                        },
                        modifier = Modifier.testTag("planner_preset_save_confirm"),
                    )
                }
            }

            is PlannerSheet.ConfirmApplyPreset -> {
                val preset = sheet.preset
                var syncGoal by remember(preset.id) { mutableStateOf(false) }
                val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                ZyqonSheetContainer(
                    title = "Apply \"${preset.name}\"?",
                    subtitle = "${preset.activeDaysCount} training days · ${preset.description}",
                ) {
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = FrostedSpacing.md,
                            vertical = FrostedSpacing.xs,
                        ),
                    ) {
                        Column {
                            preset.days.forEachIndexed { idx, day ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = FrostedSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = day.shortLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (day.isRecoveryOrRest) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.width(40.dp),
                                    )
                                    Text(
                                        text = day.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = if (day.exercises.isEmpty()) "Rest" else day.compactDuration,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (idx < preset.days.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                }
                            }
                        }
                    }

                    ZyqonPreferenceToggleRow(
                        title = "Update weekly goal to ${preset.activeDaysCount} days",
                        subtitle = "Sync your profile weekly target",
                        icon = ZyqonIcons.CheckCircle,
                        checked = syncGoal,
                        onCheckedChange = { syncGoal = it },
                    )

                    if (hasUnsavedChanges && preset.id != activeWeeklyPresetId) {
                        ZyqonSecondaryPillButton(
                            text = "Save Current Week First",
                            leadingIcon = ZyqonIcons.BookmarkOutlined,
                            onClick = {
                                pushSheet(
                                    PlannerSheet.SavePreset(
                                        applyAfterSave = preset,
                                        syncWeeklyGoalAfterSave = syncGoal,
                                    ),
                                )
                            },
                        )
                    }

                    ZyqonPrimaryActionButton(
                        text = "Apply Preset",
                        onClick = {
                            onApplyWeeklyPreset(preset.id, syncGoal)
                            closeSheets()
                        },
                        modifier = Modifier.testTag("planner_apply_preset_confirm"),
                    )
                }
            }

            is PlannerSheet.ConfirmDeletePreset -> {
                val preset = sheet.preset
                ZyqonSheetContainer(
                    title = "Delete \"${preset.name}\"?",
                    subtitle = "Your current weekly schedule and past workout logs won't be affected.",
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Cancel",
                        onClick = ::popSheet,
                    )
                    ZyqonPrimaryActionButton(
                        text = "Delete Preset",
                        destructive = true,
                        onClick = {
                            onDeleteWeeklyPreset(preset.id)
                            popSheet()
                        },
                        modifier = Modifier.testTag("planner_delete_preset_confirm"),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyPresetRowCard(
    preset: WeeklyPlanPreset,
    isActive: Boolean,
    hasUnsavedChanges: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    ZyqonInteractiveCard(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = FrostedSpacing.md,
            vertical = FrostedSpacing.sm,
        ),
        modifier = Modifier.testTag("planner_preset_row_${preset.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isActive) {
                        ZyqonInfoBadge(
                            text = if (hasUnsavedChanges) "Modified" else "Active",
                            highlighted = !hasUnsavedChanges,
                        )
                    }
                }
                Text(
                    text = "${preset.activeDaysCount}/7 days · ${preset.description}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onDelete != null) {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                            role = Role.Button,
                            haptic = FrostedHapticType.Reject,
                            onClick = onDelete,
                        )
                        .semantics { contentDescription = "Delete ${preset.name}" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = ZyqonIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DayPill(
    day: WeeklySplitDay,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "dayPillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else if (day.isRecoveryOrRest) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "dayPillFg",
    )
    val dotColor = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        day.isRecoveryOrRest -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier
            .widthIn(min = FrostedSize.minimumTouchTarget)
            .height(FrostedSize.primaryActionHeight)
            .clip(RoundedCornerShape(FrostedRadius.medium))
            .background(bg, RoundedCornerShape(FrostedRadius.medium))
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = FrostedSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = day.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.xxs))
        if (day.isRecoveryOrRest) {
            val ringColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            }
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .border(width = 1.dp, color = ringColor, shape = CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}

@Composable
private fun SelectedDayRoutineCard(
    day: WeeklySplitDay,
    useMetricUnits: Boolean,
    onEditDay: () -> Unit,
    onExerciseClick: (String) -> Unit,
    onEditExercise: (PlannedExercise) -> Unit,
    onAddExercise: () -> Unit,
) {
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    FrostedQuietCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_selected_day_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                ) {
                    FrostedTextPopInText(
                        value = day.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (day.exercises.isEmpty()) {
                            "Rest day"
                        } else {
                            "${day.durationBadge} · ${day.focusLabel.substringAfter("· ").trim()}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(FrostedSpacing.sm))
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.Edit,
                    contentDescription = "Edit ${day.fullName}",
                    onClick = onEditDay,
                    modifier = Modifier.testTag("planner_edit_day_button"),
                )
            }

            if (day.exercises.isEmpty()) {
                Text(
                    text = "Add an optional stretch or walk below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val supersetLabels = remember(day.exercises) { computeSupersetLabels(day.exercises) }
                Column {
                    day.exercises.forEachIndexed { index, exercise ->
                        PlannedExerciseRow(
                            exercise = exercise,
                            useMetricUnits = useMetricUnits,
                            supersetLabel = supersetLabels[exercise.id],
                            onClick = { onExerciseClick(exercise.exerciseId) },
                            onEdit = { onEditExercise(exercise) },
                        )
                        if (index < day.exercises.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        }
                    }
                }
            }

            ZyqonSecondaryPillButton(
                text = "Add Exercise to Day",
                leadingIcon = ZyqonIcons.Add,
                onClick = onAddExercise,
                modifier = Modifier.testTag("planner_add_exercise_button"),
            )
        }
    }
}

@Composable
private fun PlannedExerciseRow(
    exercise: PlannedExercise,
    useMetricUnits: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    supersetLabel: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FrostedRadius.medium))
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = FrostedSpacing.sm),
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
                imageVector = ZyqonIcons.iconForKey(exercise.iconKey),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                if (supersetLabel != null) {
                    Text(
                        text = supersetLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = exercise.formattedDetail(useMetricUnits),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            modifier = Modifier
                .size(FrostedSize.minimumTouchTarget)
                .clip(CircleShape)
                .jellyClick(
                    scaleDownTo = ZyqonMotion.PressScaleCircle,
                    role = Role.Button,
                    onClick = onEdit,
                )
                .semantics { contentDescription = "Edit ${exercise.name}" },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyqonIcons.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
