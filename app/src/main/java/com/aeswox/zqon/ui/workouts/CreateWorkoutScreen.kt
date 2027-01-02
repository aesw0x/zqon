package com.aeswox.zqon.ui.workouts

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.computeSupersetLabels
import com.aeswox.zqon.data.normalizeSupersetGroups
import com.aeswox.zqon.data.supersetGroupIndicesAt
import com.aeswox.zqon.data.toggleSupersetLinkBetween
import com.aeswox.zqon.data.unlinkFromSuperset
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion

private val TargetMuscleOptions = listOf(
    "Chest",
    "Back",
    "Shoulders",
    "Quads",
    "Glutes",
    "Hamstrings",
    "Core",
    "Triceps",
    "Biceps",
)

data class CreateWorkoutDraft(
    val editingRoutineId: String? = null,
    val name: String = "",
    val category: WorkoutCategory = WorkoutCategory.Strength,
    val selectedMuscles: List<String> = listOf("Chest", "Core"),
    val exercises: List<PlannedExercise> = emptyList(),
    val musclesManuallyEdited: Boolean = false,
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkoutScreen(
    draft: CreateWorkoutDraft,
    useMetricUnits: Boolean,
    onClose: () -> Unit,
    onUpdateDraft: (CreateWorkoutDraft) -> Unit,
    onAddExercise: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    exerciseLookup: (String) -> ExerciseDefinition? = { null },
    library: List<ExerciseDefinition> = emptyList(),
    defaultRestSeconds: Int = 60,
    weightStepKg: Double = 2.5,
) {
    val isEditing = draft.editingRoutineId != null
    val canSave = draft.name.trim().isNotEmpty() && draft.exercises.isNotEmpty()
    var editingPlanned by remember { mutableStateOf<PlannedExercise?>(null) }
    var actionExerciseId by remember { mutableStateOf<String?>(null) }
    val actionIndex = draft.exercises.indexOfFirst { it.id == actionExerciseId }
    val actionExercise = draft.exercises.getOrNull(actionIndex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("create_workout_screen"),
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
                item(key = "create_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            eyebrow = "Routine Builder",
                            title = if (isEditing) "Edit Workout" else "Create Workout",
                            useCloseIcon = true,
                            backContentDescription = "Close builder",
                            onBack = onClose,
                        )
                    }
                }

                item(key = "create_name") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonSectionEyebrow(text = "Routine Name")
                        OutlinedTextField(
                            value = draft.name,
                            onValueChange = { onUpdateDraft(draft.copy(name = it)) },
                            singleLine = true,
                            placeholder = { Text("e.g. Upper Push Express") },
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_workout_name_field"),
                        )
                    }
                }

                item(key = "create_category") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonSectionEyebrow(
                            text = "Category",
                            modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            items(WorkoutsDefaults.creatableCategories, key = { it.name }) { cat ->
                                ZyqonFilterChip(
                                    label = stringResource(cat.labelRes),
                                    selected = cat == draft.category,
                                    onClick = { onUpdateDraft(draft.copy(category = cat)) },
                                )
                            }
                        }
                    }
                }

                item(key = "create_muscles") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonSectionEyebrow(text = "Target Muscles")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            TargetMuscleOptions.forEach { muscle ->
                                val selected = muscle in draft.selectedMuscles
                                val isLastSelected = selected && draft.selectedMuscles.size == 1
                                ZyqonFilterChip(
                                    label = muscle,
                                    selected = selected,
                                    onClick = {
                                        if (isLastSelected) return@ZyqonFilterChip
                                        val next = if (selected) {
                                            draft.selectedMuscles.filterNot { it == muscle }.ifEmpty { listOf(muscle) }
                                        } else {
                                            draft.selectedMuscles + muscle
                                        }
                                        onUpdateDraft(
                                            draft.copy(
                                                selectedMuscles = next,
                                                musclesManuallyEdited = true,
                                            ),
                                        )
                                    },
                                    modifier = Modifier
                                        .alpha(if (isLastSelected) 0.55f else 1f)
                                        .semantics {
                                            if (isLastSelected) disabled()
                                        },
                                )
                            }
                        }
                    }
                }

                item(key = "create_exercises") {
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
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Exercises",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${draft.exercises.size} added",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (draft.exercises.isEmpty()) {
                                    Text(
                                        text = "Add at least one exercise to save your routine.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    val supersetLabels = remember(draft.exercises) { computeSupersetLabels(draft.exercises) }
                                    Column {
                                        draft.exercises.forEachIndexed { index, ex ->
                                            val ssLabel = supersetLabels[ex.id]
                                            val linkedToNext = index < draft.exercises.lastIndex &&
                                                ex.supersetGroupId != null &&
                                                ex.supersetGroupId == draft.exercises[index + 1].supersetGroupId
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(FrostedRadius.medium))
                                                    .jellyClick(
                                                        scaleDownTo = ZyqonMotion.PressScaleCard,
                                                        role = Role.Button,
                                                        onClick = { editingPlanned = ex },
                                                    )
                                                    .padding(vertical = FrostedSpacing.xs),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                                    ) {
                                                        if (ssLabel != null) {
                                                            Text(
                                                                text = ssLabel,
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
                                                            text = ex.name,
                                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                    Text(
                                                        text = ex.formattedDetail(useMetricUnits),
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
                                                            onClick = { actionExerciseId = ex.id },
                                                        )
                                                        .semantics { contentDescription = "Options for ${ex.name}" },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = ZyqonIcons.Edit,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                            }
                                            if (index < draft.exercises.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = 1.dp,
                                                    color = if (linkedToNext) {
                                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                                                    } else {
                                                        dividerColor
                                                    },
                                                    modifier = if (linkedToNext) Modifier.padding(start = 32.dp) else Modifier,
                                                )
                                            }
                                        }
                                    }
                                }

                                ZyqonSecondaryPillButton(
                                    text = "Add Exercise",
                                    leadingIcon = ZyqonIcons.Add,
                                    onClick = onAddExercise,
                                    modifier = Modifier.testTag("create_workout_add_exercise_button"),
                                )
                            }
                        }
                    }
                }
            }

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
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
            ) {
                if (!canSave) {
                    val hint = when {
                        draft.name.trim().isEmpty() -> "Enter a routine name to save."
                        else -> "Add at least one exercise to save."
                    }
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
                ZyqonPrimaryActionButton(
                    text = if (isEditing) "Save Changes" else "Save Workout",
                    onClick = onSave,
                    haptic = FrostedHapticType.Confirm,
                    enabled = canSave,
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("create_workout_save_cta"),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = editingPlanned,
        onDismissRequest = { editingPlanned = null },
    ) { planned ->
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
        ZyqonExerciseConfigSheetContent(
            exercise = def,
            initialPlanned = planned,
            defaultRestSeconds = defaultRestSeconds,
            weightStepKg = weightStepKg,
            useMetricUnits = useMetricUnits,
            confirmLabel = "Save Changes",
            onConfirm = { updated ->
                onUpdateDraft(
                    draft.copy(
                        exercises = normalizeSupersetGroups(
                            draft.exercises.map { item ->
                                if (item.id == updated.id) updated else item
                            },
                        ),
                    ),
                )
                editingPlanned = null
            },
            onRemove = {
                val nextExercises = normalizeSupersetGroups(draft.exercises.filterNot { it.id == planned.id })
                val nextMuscles = if (!draft.musclesManuallyEdited && library.isNotEmpty()) {
                    ZyqonMuscleCatalog.mapToRoutineTargetMuscles(nextExercises, library)
                } else {
                    draft.selectedMuscles
                }
                onUpdateDraft(
                    draft.copy(
                        exercises = nextExercises,
                        selectedMuscles = nextMuscles,
                    ),
                )
                editingPlanned = null
            },
            removeLabel = "Remove from Workout",
        )
    }

    FrostedModalSheet(
        currentSheet = actionExercise,
        onDismissRequest = { actionExerciseId = null },
    ) { ex ->
        val idx = draft.exercises.indexOfFirst { it.id == ex.id }
        ZyqonSheetContainer(
            title = ex.name,
            subtitle = ex.formattedDetail(useMetricUnits),
        ) {
            ZyqonSecondaryPillButton(
                text = "Configure sets & weight",
                leadingIcon = ZyqonIcons.Edit,
                onClick = {
                    actionExerciseId = null
                    editingPlanned = ex
                },
            )
            val nextIsSetsReps = idx in 0 until draft.exercises.lastIndex &&
                ex.trackingMode == ExerciseTrackingMode.SetsReps &&
                draft.exercises[idx + 1].trackingMode == ExerciseTrackingMode.SetsReps
            val isLinkedWithNext = nextIsSetsReps &&
                ex.supersetGroupId != null &&
                ex.supersetGroupId == draft.exercises[idx + 1].supersetGroupId
            if (nextIsSetsReps) {
                val nextEx = draft.exercises[idx + 1]
                ZyqonSecondaryPillButton(
                    text = if (isLinkedWithNext) "Unlink superset" else "Superset with ${nextEx.name}",
                    leadingIcon = ZyqonIcons.SwapHoriz,
                    onClick = {
                        onUpdateDraft(draft.copy(exercises = toggleSupersetLinkBetween(draft.exercises, idx)))
                        actionExerciseId = null
                    },
                    modifier = Modifier.testTag("create_workout_toggle_superset"),
                )
            }
            if (idx >= 0 && supersetGroupIndicesAt(draft.exercises, idx).isNotEmpty() && !isLinkedWithNext) {
                ZyqonSecondaryPillButton(
                    text = "Unlink from superset",
                    leadingIcon = ZyqonIcons.Close,
                    onClick = {
                        onUpdateDraft(draft.copy(exercises = unlinkFromSuperset(draft.exercises, idx)))
                        actionExerciseId = null
                    },
                )
            }
            if (idx > 0) {
                ZyqonSecondaryPillButton(
                    text = "Move up",
                    leadingIcon = ZyqonIcons.ArrowUp,
                    onClick = {
                        val mutable = draft.exercises.toMutableList()
                        val item = mutable.removeAt(idx)
                        mutable.add(idx - 1, item)
                        onUpdateDraft(draft.copy(exercises = normalizeSupersetGroups(mutable)))
                        actionExerciseId = null
                    },
                )
            }
            if (idx in 0 until draft.exercises.lastIndex) {
                ZyqonSecondaryPillButton(
                    text = "Move down",
                    leadingIcon = ZyqonIcons.ArrowDown,
                    onClick = {
                        val mutable = draft.exercises.toMutableList()
                        val item = mutable.removeAt(idx)
                        mutable.add(idx + 1, item)
                        onUpdateDraft(draft.copy(exercises = normalizeSupersetGroups(mutable)))
                        actionExerciseId = null
                    },
                )
            }
            ZyqonPrimaryActionButton(
                text = "Remove exercise",
                leadingIcon = ZyqonIcons.Delete,
                destructive = true,
                onClick = {
                    val nextExercises = normalizeSupersetGroups(draft.exercises.filterNot { it.id == ex.id })
                    val nextMuscles = if (!draft.musclesManuallyEdited && library.isNotEmpty()) {
                        ZyqonMuscleCatalog.mapToRoutineTargetMuscles(nextExercises, library)
                    } else {
                        draft.selectedMuscles
                    }
                    onUpdateDraft(
                        draft.copy(
                            exercises = nextExercises,
                            selectedMuscles = nextMuscles,
                        ),
                    )
                    actionExerciseId = null
                },
            )
        }
    }
}
