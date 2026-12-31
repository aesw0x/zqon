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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.BodyVisualStyle
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.WorkoutRoutine
import com.aeswox.zqon.data.computeSupersetLabels
import com.aeswox.zqon.data.estimateRoutineDurationMinutes
import com.aeswox.zqon.data.trimRoutineForExpressDuration
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBodyVisual
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFloatingOverflowOverlay
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.isLandscapeTwoPane
import com.aeswox.zqon.ui.motion.ZyqonMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    routine: WorkoutRoutine,
    useMetricUnits: Boolean,
    athleteGender: AthleteGender,
    bodyVisualStyle: BodyVisualStyle,
    exerciseLookup: (String) -> ExerciseDefinition?,
    onBack: () -> Unit,
    onEditWorkout: () -> Unit,
    onExerciseClick: (String) -> Unit,
    onStartWorkout: () -> Unit,
    onDeleteWorkout: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    priorityMuscles: Set<PriorityMuscleGroup> = emptySet(),
    onStartWorkoutWithExercises: ((List<PlannedExercise>) -> Unit)? = null,
) {
    val expressExercises = remember(routine.exercises, priorityMuscles, exerciseLookup) {
        if (routine.durationMinutes > 25 && routine.exercises.size >= 3) {
            trimRoutineForExpressDuration(routine.exercises, 20, priorityMuscles, exerciseLookup)
        } else {
            routine.exercises
        }
    }
    val expressDuration = remember(expressExercises) {
        estimateRoutineDurationMinutes(expressExercises)
    }
    val supportsExpress = routine.durationMinutes > 25 &&
        routine.exercises.size >= 3 &&
        expressDuration in 1 until routine.durationMinutes
    var expressMode by rememberSaveable(routine.id) { mutableStateOf(false) }
    val displayedExercises = if (supportsExpress && expressMode) expressExercises else routine.exercises
    val displayedDuration = if (supportsExpress && expressMode) expressDuration else routine.durationMinutes
    val effectiveRoutine = remember(routine, displayedExercises, displayedDuration) {
        routine.copy(exercises = displayedExercises, durationMinutes = displayedDuration)
    }
    val activations = remember(effectiveRoutine, exerciseLookup) {
        ZyqonMuscleCatalog.activationsForRoutine(effectiveRoutine, exerciseLookup)
    }
    val (primaryMuscles, secondaryMuscles) = remember(effectiveRoutine, exerciseLookup) {
        ZyqonMuscleCatalog.musclesForRoutine(effectiveRoutine, exerciseLookup)
    }
    var pose by rememberSaveable(routine.id) {
        mutableStateOf(ZyqonMuscleCatalog.preferredPoseForMuscles(primaryMuscles))
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val detailHazeState = remember { HazeState() }
    val hasOverflowMenu = routine.isCustom && onDeleteWorkout != null
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("workout_detail_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = detailHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            val isLandscape = isLandscapeTwoPane(maxWidth, maxHeight)

            val detailHeader: @Composable () -> Unit = {
                ZyqonSubscreenHeader(
                    eyebrow = routine.level,
                    title = routine.title,
                    onBack = onBack,
                    trailing = {
                        if (hasOverflowMenu) {
                            Spacer(modifier = Modifier.size(FrostedSize.minimumTouchTarget))
                        } else {
                            ZyqonCircleIconButton(
                                icon = ZyqonIcons.Edit,
                                contentDescription = "Edit workout",
                                onClick = onEditWorkout,
                                modifier = Modifier.testTag("workout_detail_edit_button"),
                            )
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
                        accessibleSummary = "${routine.title} muscle focus diagram: ${routine.muscles.joinToString(", ")}",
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
                                .testTag("workout_detail_pose_toggle"),
                        )
                    }
                }
            }

            val statStripCard: @Composable () -> Unit = {
                FrostedQuietCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = FrostedSpacing.lg,
                        vertical = FrostedSpacing.md,
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DetailStatColumn(
                            value = "$displayedDuration min",
                            label = "Duration",
                            emphasized = true,
                            modifier = Modifier.weight(1f),
                        )
                        DetailStatColumn(
                            value = "${displayedExercises.size}",
                            label = "Exercises",
                            modifier = Modifier.weight(1f),
                        )
                        DetailStatColumn(
                            value = routine.gear,
                            label = "Gear",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            val musclesSection: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(text = "Target Muscles")
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.lg),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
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

            val exercisesSection: @Composable () -> Unit = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    if (supportsExpress) {
                        ZyqonSegmentedToggle(
                            options = listOf("Full (${routine.durationMinutes}m)", "Express (${expressDuration}m)"),
                            selectedIndex = if (expressMode) 1 else 0,
                            onSelected = { idx -> expressMode = idx == 1 },
                            modifier = Modifier.testTag("workout_detail_express_toggle"),
                        )
                    }
                    ZyqonSectionEyebrow(text = "Exercises (${displayedExercises.size})")
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = FrostedSpacing.md,
                            vertical = FrostedSpacing.xs,
                        ),
                    ) {
                        val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        if (displayedExercises.isEmpty()) {
                            Text(
                                text = "No exercises added to this workout yet. Edit this workout to add movements.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    horizontal = FrostedSpacing.xs,
                                    vertical = FrostedSpacing.md,
                                ),
                            )
                        } else {
                            val supersetLabels = remember(displayedExercises) { computeSupersetLabels(displayedExercises) }
                            displayedExercises.forEachIndexed { index, exercise ->
                            val ssLabel = supersetLabels[exercise.id]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(FrostedRadius.medium))
                                    .jellyClick(
                                        scaleDownTo = ZyqonMotion.PressScaleCard,
                                        role = Role.Button,
                                        onClick = { onExerciseClick(exercise.exerciseId) },
                                    )
                                    .padding(vertical = FrostedSpacing.sm, horizontal = FrostedSpacing.xxs)
                                    .testTag("workout_detail_exercise_${exercise.exerciseId}"),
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
                                val primaryLabel = exerciseLookup(exercise.exerciseId)
                                    ?.primaryMuscles
                                    ?.firstOrNull()
                                val subtitleText = if (primaryLabel != null) {
                                    "${exercise.formattedDetail(useMetricUnits)} · $primaryLabel"
                                } else {
                                    exercise.formattedDetail(useMetricUnits)
                                }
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
                                            text = exercise.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = ZyqonIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            if (index < displayedExercises.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            }
                        }
                        }
                    }
                }
            }

            val startButton: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                    if (routine.exercises.isEmpty()) {
                        Text(
                            text = "Add at least one exercise to start.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                    ZyqonPrimaryActionButton(
                        text = if (supportsExpress && expressMode) "Start Express (${expressDuration}m)" else "Start Workout",
                        leadingIcon = ZyqonIcons.Play,
                        onClick = {
                            if (onStartWorkoutWithExercises != null) {
                                onStartWorkoutWithExercises(displayedExercises)
                            } else {
                                onStartWorkout()
                            }
                        },
                        enabled = displayedExercises.isNotEmpty(),
                        applyNavBarPadding = true,
                        modifier = Modifier.testTag("workout_detail_start_button"),
                    )
                }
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
                        detailHeader()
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
                                item(key = "detail_stat_strip") { statStripCard() }
                                item(key = "detail_muscles") { musclesSection() }
                                item(key = "detail_exercises") { exercisesSection() }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = FrostedSpacing.xs,
                                        bottom = FrostedSpacing.sm,
                                    ),
                            ) {
                                startButton()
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
                        item(key = "detail_header") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                detailHeader()
                            }
                        }

                        item(key = "detail_athlete_hero") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                bodyHero(220.dp, 368.dp)
                            }
                        }

                        item(key = "detail_stat_strip") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                statStripCard()
                            }
                        }

                        item(key = "detail_muscles") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                musclesSection()
                            }
                        }

                        item(key = "detail_exercises") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                exercisesSection()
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
                        startButton()
                    }
                }
            }
        }
        }

        if (hasOverflowMenu) {
            ZyqonFloatingOverflowOverlay(
                items = listOf(
                    FrostedMorphingMenuItem(
                        label = "Edit Workout",
                        icon = ZyqonIcons.Edit,
                        onClick = onEditWorkout,
                    ),
                    FrostedMorphingMenuItem(
                        label = "Delete Workout",
                        icon = ZyqonIcons.Delete,
                        destructive = true,
                        onClick = { showDeleteConfirm = true },
                    ),
                ),
                hazeState = detailHazeState,
                topPadding = FrostedSpacing.sm,
                maxWidth = Dp.Unspecified,
                contentDescription = "Workout options",
                testTag = "workout_detail_more_button",
            )
        }
    }

    FrostedModalSheet(
        currentSheet = if (showDeleteConfirm) Unit else null,
        onDismissRequest = { showDeleteConfirm = false },
    ) {
        ZyqonSheetContainer(
            title = "Delete workout?",
            subtitle = "Remove \"${routine.title}\" from your saved workouts. Completed workout history stays intact.",
        ) {
            ZyqonSecondaryPillButton(
                text = "Cancel",
                onClick = { showDeleteConfirm = false },
            )
            ZyqonPrimaryActionButton(
                text = "Delete workout",
                destructive = true,
                onClick = {
                    showDeleteConfirm = false
                    onDeleteWorkout?.invoke()
                },
                modifier = Modifier.testTag("workout_detail_confirm_delete_button"),
            )
        }
    }
}

@Composable
private fun DetailStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Text(
            text = value,
            style = (if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).copy(
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = if (emphasized) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
