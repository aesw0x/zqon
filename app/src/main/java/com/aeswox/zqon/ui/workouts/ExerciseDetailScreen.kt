package com.aeswox.zqon.ui.workouts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedMorphingOverflowMenu
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.BodyVisualStyle
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WorkoutRoutine
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBodyVisual
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonListRowCard
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.isLandscapeTwoPane

private sealed interface ExerciseDetailSheet {
    data object DestinationPicker : ExerciseDetailSheet
    data object EditCustom : ExerciseDetailSheet
    data object ConfirmDelete : ExerciseDetailSheet
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: ExerciseDefinition,
    useMetricUnits: Boolean,
    athleteGender: AthleteGender,
    bodyVisualStyle: BodyVisualStyle,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAddToRoutine: () -> Unit,
    modifier: Modifier = Modifier,
    needsDestinationPicker: Boolean = false,
    weeklyDays: List<WeeklySplitDay> = emptyList(),
    routines: List<WorkoutRoutine> = emptyList(),
    onSelectWeeklyDayDestination: (String) -> Unit = {},
    onSelectRoutineDestination: (String) -> Unit = {},
    library: List<ExerciseDefinition> = emptyList(),
    defaultRestSeconds: Int = 60,
    weightStepKg: Double = 2.5,
    onUpdateCustomExercise: ((ExerciseDefinition) -> Boolean)? = null,
    onDeleteCustomExercise: (() -> Unit)? = null,
    onOpenExercise: ((String) -> Unit)? = null,
) {
    val activations = remember(exercise) {
        ZyqonMuscleCatalog.activationsForExercise(exercise)
    }
    val primaryMuscles = remember(exercise) {
        exercise.primaryMuscles.ifEmpty { exercise.muscles.take(1) }
    }
    val secondaryMuscles = remember(exercise) {
        exercise.secondaryMuscles.ifEmpty { exercise.muscles.drop(1) }
    }
    var pose by rememberSaveable(exercise.id) {
        mutableStateOf(ZyqonMuscleCatalog.preferredPoseForMuscles(primaryMuscles))
    }
    var activeSheet by remember { mutableStateOf<ExerciseDetailSheet?>(null) }
    val pbReadout = when {
        exercise.pbReps == 0 && exercise.pbWeightKg == 0.0 -> "No PR logged yet"
        exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased -> "${exercise.pbReps}s best hold"
        exercise.pbWeightKg > 0.0 -> "${formatWeight(exercise.pbWeightKg, useMetricUnits)} × ${exercise.pbReps}"
        else -> "${exercise.pbReps} reps"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("exercise_detail_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            val isLandscape = isLandscapeTwoPane(maxWidth, maxHeight)

            val exerciseHeader: @Composable () -> Unit = {
                ZyqonSubscreenHeader(
                    eyebrow = exercise.category,
                    title = exercise.name,
                    onBack = onBack,
                    trailing = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ZyqonCircleIconButton(
                                icon = if (exercise.bookmarked) ZyqonIcons.BookmarkFilled else ZyqonIcons.BookmarkOutlined,
                                contentDescription = if (exercise.bookmarked) "Remove bookmark" else "Bookmark exercise",
                                highlighted = exercise.bookmarked,
                                onClick = onToggleBookmark,
                                modifier = Modifier.testTag("exercise_bookmark_button"),
                            )
                            val customMenuItems = buildList {
                                if (exercise.isCustom && onUpdateCustomExercise != null) {
                                    add(
                                        FrostedMorphingMenuItem(
                                            label = "Edit Exercise",
                                            icon = ZyqonIcons.Edit,
                                            onClick = { activeSheet = ExerciseDetailSheet.EditCustom },
                                        ),
                                    )
                                }
                                if (exercise.isCustom && onDeleteCustomExercise != null) {
                                    add(
                                        FrostedMorphingMenuItem(
                                            label = "Delete Exercise",
                                            icon = ZyqonIcons.Delete,
                                            onClick = { activeSheet = ExerciseDetailSheet.ConfirmDelete },
                                        ),
                                    )
                                }
                            }
                            if (customMenuItems.isNotEmpty()) {
                                FrostedMorphingOverflowMenu(
                                    items = customMenuItems,
                                    contentDescription = "Custom exercise options",
                                    modifier = Modifier.testTag("exercise_custom_more_button"),
                                )
                            }
                        }
                    },
                )
            }

            val bodyHero: @Composable (Dp, Dp) -> Unit = { figHeight, mapHeight ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ZyqonBodyVisual(
                        gender = athleteGender,
                        visualStyle = bodyVisualStyle,
                        pose = pose,
                        activations = activations,
                        accessibleSummary = "${exercise.name} movement visual targeting ${exercise.muscles.joinToString(", ")}",
                        figureHeight = figHeight,
                        muscleMapHeight = mapHeight,
                        interactive = bodyVisualStyle == BodyVisualStyle.MuscleMap,
                    )

                    if (bodyVisualStyle == BodyVisualStyle.MuscleMap) {
                        ZyqonCompactActionPill(
                            label = if (pose == AthletePose.Front) "Front" else "Back",
                            icon = ZyqonIcons.SwapHoriz,
                            onClick = {
                                pose = if (pose == AthletePose.Front) AthletePose.Back else AthletePose.Front
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .minimumInteractiveComponentSize()
                                .semantics {
                                    contentDescription = "Switch to ${if (pose == AthletePose.Front) "back" else "front"} muscle view"
                                }
                                .testTag("exercise_detail_pose_toggle"),
                        )
                    }
                }
            }

            val tagsSection: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ZyqonInfoBadge(text = exercise.equipment, highlighted = true)
                        ZyqonInfoBadge(text = exercise.difficulty)
                    }

                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            ZyqonSectionEyebrow(text = "Target Muscles")

                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                                Text(
                                    text = "Primary",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                ) {
                                    primaryMuscles.forEach { muscle ->
                                        ZyqonInfoBadge(text = muscle, highlighted = true)
                                    }
                                }
                            }

                            if (secondaryMuscles.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                                    Text(
                                        text = "Secondary",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    ) {
                                        secondaryMuscles.forEach { muscle ->
                                            ZyqonInfoBadge(text = muscle)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val pbCard: @Composable () -> Unit = {
                FrostedQuietCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                            ZyqonSectionEyebrow(text = "Personal Best")
                            Text(
                                text = pbReadout,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (exercise.pbDate.isNotBlank() && exercise.pbDate != "—") {
                            ZyqonInfoBadge(text = exercise.pbDate)
                        }
                    }
                }
            }

            val cuesCard: @Composable () -> Unit = {
                if (exercise.formCues.isNotEmpty()) {
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
                            Text(
                                text = "Form Cues",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            exercise.formCues.forEachIndexed { index, cue ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                    Text(
                                        text = cue,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val addToRoutineButton: @Composable () -> Unit = {
                ZyqonPrimaryActionButton(
                    text = "Add to Routine",
                    leadingIcon = ZyqonIcons.Add,
                    onClick = {
                        if (needsDestinationPicker) {
                            activeSheet = ExerciseDetailSheet.DestinationPicker
                        } else {
                            onAddToRoutine()
                        }
                    },
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("exercise_add_to_routine_button"),
                )
            }

            if (isLandscape) {
                val mapHeight = (maxHeight - 88.dp).coerceIn(190.dp, 340.dp)
                val figHeight = (maxHeight - 108.dp).coerceIn(160.dp, 250.dp)
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = FrostedSpacing.pageGutter,
                                end = FrostedSpacing.pageGutter,
                                top = FrostedSpacing.xs,
                                bottom = FrostedSpacing.xs,
                            ),
                    ) {
                        exerciseHeader()
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = FrostedSpacing.pageGutter),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.lg),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight()
                                .navigationBarsPadding()
                                .padding(bottom = FrostedSpacing.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            bodyHero(figHeight, mapHeight)
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight(),
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .physicsBounceOverscroll()
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(
                                    top = FrostedSpacing.xs,
                                    bottom = FrostedSpacing.md,
                                ),
                                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                            ) {
                                item(key = "exercise_tags") { tagsSection() }
                                item(key = "exercise_pb_card") { pbCard() }
                                item(key = "exercise_cues_card") { cuesCard() }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = FrostedSpacing.xs,
                                        bottom = FrostedSpacing.sm,
                                    ),
                            ) {
                                addToRoutineButton()
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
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
                        item(key = "exercise_header") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                exerciseHeader()
                            }
                        }

                        item(key = "exercise_visual") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                bodyHero(200.dp, 368.dp)
                            }
                        }

                        item(key = "exercise_tags") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                tagsSection()
                            }
                        }

                        item(key = "exercise_pb_card") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                pbCard()
                            }
                        }

                        item(key = "exercise_cues_card") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                cuesCard()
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
                        addToRoutineButton()
                    }
                }
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            ExerciseDetailSheet.DestinationPicker -> ZyqonSheetContainer(
                title = "Add to workout",
                subtitle = "Choose a day or workout",
            ) {
                if (weeklyDays.isEmpty() && routines.isEmpty()) {
                    Text(
                        text = "No weekly split days or saved workouts available yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (weeklyDays.isNotEmpty()) {
                    ZyqonSectionEyebrow(text = "Weekly Split")
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                        weeklyDays.forEach { day ->
                            ZyqonListRowCard(
                                title = day.fullName,
                                eyebrow = day.title,
                                trailingText = if (day.isRecoveryOrRest) "Rest" else "${day.exercises.size} ex",
                                onClick = {
                                    activeSheet = null
                                    onSelectWeeklyDayDestination(day.key)
                                },
                            )
                        }
                    }
                }
                if (routines.isNotEmpty()) {
                    ZyqonSectionEyebrow(text = "Saved Workouts")
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                        routines.forEach { routine ->
                            ZyqonListRowCard(
                                title = routine.title,
                                eyebrow = routine.level,
                                trailingText = "${routine.exercises.size} ex",
                                onClick = {
                                    activeSheet = null
                                    onSelectRoutineDestination(routine.id)
                                },
                            )
                        }
                    }
                }
            }

            ExerciseDetailSheet.EditCustom -> ZyqonCreateExerciseSheetContent(
                library = library,
                editingExercise = exercise,
                useMetricUnits = useMetricUnits,
                defaultRestSeconds = defaultRestSeconds,
                weightStepKg = weightStepKg,
                onOpenExistingExercise = { existingId ->
                    activeSheet = null
                    onOpenExercise?.invoke(existingId)
                },
                onCreateExercise = { updated ->
                    val ok = onUpdateCustomExercise?.invoke(updated) ?: false
                    if (ok) activeSheet = null
                },
            )

            ExerciseDetailSheet.ConfirmDelete -> ZyqonSheetContainer(
                title = "Delete \"${exercise.name}\"?",
                subtitle = "This removes the custom exercise from your library. Past workout logs will stay intact.",
            ) {
                ZyqonSecondaryPillButton(
                    text = "Cancel",
                    onClick = { activeSheet = null },
                )
                ZyqonPrimaryActionButton(
                    text = "Delete Exercise",
                    destructive = true,
                    onClick = {
                        activeSheet = null
                        onDeleteCustomExercise?.invoke()
                    },
                    modifier = Modifier.testTag("confirm_delete_custom_exercise"),
                )
            }
        }
    }
}
