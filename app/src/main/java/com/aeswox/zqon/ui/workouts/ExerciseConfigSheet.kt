package com.aeswox.zqon.ui.workouts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.TimedWorkoutPrescriptions
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import java.util.UUID
import kotlin.math.roundToInt

private const val MaxWorkSeconds = 7200
private val StrengthRestOptions = listOf(0, 30, 45, 60, 90, 120, 180)
private val IntervalRestOptions = listOf(0, 15, 20, 30, 45, 60, 90, 120)
private val WorkDurationPresetsSec = listOf(30, 45, 60, 120, 180, 300, 600, 900, 1200, 1800, 2700, 3600)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZyqonExerciseConfigSheetContent(
    exercise: ExerciseDefinition,
    initialPlanned: PlannedExercise? = null,
    defaultRestSeconds: Int,
    weightStepKg: Double,
    useMetricUnits: Boolean,
    confirmLabel: String,
    onConfirm: (PlannedExercise) -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    removeLabel: String = "Remove Exercise",
    removeTestTag: String? = null,
    extraActions: (@Composable () -> Unit)? = null,
) {
    val resetKey = exercise.id to (initialPlanned?.id ?: "")
    val defaultTracking = initialPlanned?.trackingMode ?: exercise.defaultTrackingMode
    val defaultWeight = remember(resetKey) {
        initialPlanned?.weightKg ?: if (exercise.equipment.equals("Bodyweight", ignoreCase = true)) {
            exercise.defaultWeightKg
        } else {
            exercise.pbWeightKg.takeIf { it > 0.0 } ?: exercise.defaultWeightKg
        }
    }
    var trackingMode by remember(resetKey) { mutableStateOf(defaultTracking) }
    var sets by remember(resetKey) {
        mutableIntStateOf((initialPlanned?.sets ?: exercise.defaultSetsOrRounds).coerceIn(1, 12))
    }
    var reps by remember(resetKey) {
        mutableIntStateOf(
            (initialPlanned?.reps ?: if (exercise.defaultTrackingMode == ExerciseTrackingMode.SetsReps) {
                exercise.defaultRepsOrSeconds
            } else {
                12
            }).coerceIn(1, 100),
        )
    }
    var weightKg by remember(resetKey) { mutableDoubleStateOf(defaultWeight.coerceIn(0.0, 300.0)) }
    val fallbackTimed = remember(exercise.id, exercise.category, exercise.name) {
        TimedWorkoutPrescriptions.catalogDefaultFor(
            exerciseId = exercise.id,
            category = exercise.category,
            name = exercise.name,
        )
    }
    var rounds by remember(resetKey) {
        mutableIntStateOf(
            (initialPlanned?.rounds ?: if (exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                exercise.defaultSetsOrRounds
            } else {
                fallbackTimed.rounds
            }).coerceIn(1, 20),
        )
    }
    var workSeconds by remember(resetKey) {
        mutableIntStateOf(
            (
                initialPlanned?.workSeconds ?: if (exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                    exercise.defaultRepsOrSeconds
                } else {
                    fallbackTimed.workSeconds
                }
                ).coerceIn(5, MaxWorkSeconds),
        )
    }
    var useMinutesUnit by remember(resetKey) {
        mutableStateOf(workSeconds >= 60 && workSeconds % 60 == 0)
    }
    val focusManager = LocalFocusManager.current
    var restSeconds by remember(resetKey) {
        mutableIntStateOf(
            initialPlanned?.restSeconds ?: if (defaultTracking == ExerciseTrackingMode.TimeBased) {
                exercise.defaultRestSeconds
            } else {
                defaultRestSeconds
            },
        )
    }

    val resolvedWeightStepKg = if (useMetricUnits) {
        weightStepKg.coerceAtLeast(0.5)
    } else {
        val lbStep = when {
            weightStepKg <= 1.5 -> 2.5
            weightStepKg <= 3.5 -> 5.0
            else -> 10.0
        }
        lbStep / 2.20462
    }

    val primaryMuscles = exercise.primaryMuscles.ifEmpty { exercise.muscles.take(1) }
    val secondaryMuscles = exercise.secondaryMuscles.ifEmpty { exercise.muscles.drop(1) }
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(
                start = FrostedSpacing.pageGutter,
                end = FrostedSpacing.pageGutter,
                top = FrostedSpacing.xs,
                bottom = FrostedSpacing.pageGutter,
            ),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .physicsBounceOverscroll()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = exercise.equipment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    primaryMuscles.forEach { muscle ->
                        ZyqonInfoBadge(text = muscle, highlighted = true)
                    }
                    secondaryMuscles.forEach { muscle ->
                        ZyqonInfoBadge(text = muscle)
                    }
                }
            }

            ZyqonSegmentedToggle(
                options = listOf("Sets & Reps", "Time-Based"),
                selectedIndex = if (trackingMode == ExerciseTrackingMode.SetsReps) 0 else 1,
                onSelected = { idx ->
                    val nextMode = if (idx == 0) ExerciseTrackingMode.SetsReps else ExerciseTrackingMode.TimeBased
                    if (initialPlanned == null && nextMode != trackingMode) {
                        if (nextMode == ExerciseTrackingMode.TimeBased && restSeconds == defaultRestSeconds && exercise.defaultRestSeconds < defaultRestSeconds) {
                            restSeconds = exercise.defaultRestSeconds
                        } else if (nextMode == ExerciseTrackingMode.SetsReps && restSeconds == exercise.defaultRestSeconds) {
                            restSeconds = defaultRestSeconds
                        }
                    }
                    trackingMode = nextMode
                },
                modifier = Modifier.testTag("add_exercise_mode_toggle"),
            )

            AnimatedContent(
                targetState = trackingMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "exerciseConfigModeContent",
            ) { mode ->
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                    if (mode == ExerciseTrackingMode.SetsReps) {
                        ZyqonStepperRow(
                            label = "Sets",
                            valueText = "$sets",
                            canDecrement = sets > 1,
                            canIncrement = sets < 12,
                            onDecrement = { if (sets > 1) sets-- },
                            onIncrement = { if (sets < 12) sets++ },
                            directInputText = sets.toString(),
                            onDirectInput = { text ->
                                text.toIntOrNull()?.let { sets = it.coerceIn(1, 12) }
                            },
                        )
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        ZyqonStepperRow(
                            label = "Reps",
                            subtitle = when {
                                reps in 1..5 -> "Strength (1–5 reps)"
                                reps in 6..14 -> "Hypertrophy (6–14 reps)"
                                else -> "Endurance (15+ reps)"
                            },
                            valueText = "$reps",
                            canDecrement = reps > 1,
                            canIncrement = reps < 100,
                            onDecrement = { if (reps > 1) reps-- },
                            onIncrement = { if (reps < 100) reps++ },
                            directInputText = reps.toString(),
                            onDirectInput = { text ->
                                text.toIntOrNull()?.let { reps = it.coerceIn(1, 100) }
                            },
                        )
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        ZyqonStepperRow(
                            label = "Weight",
                            subtitle = when {
                                exercise.pbWeightKg > 0.0 -> "Best: ${formatWeight(exercise.pbWeightKg, useMetricUnits)}"
                                weightKg <= 0.0 -> "Bodyweight"
                                else -> null
                            },
                            valueText = if (weightKg <= 0.0) "BW" else formatWeight(weightKg, useMetricUnits),
                            canDecrement = weightKg > 0.0,
                            canIncrement = weightKg < 300.0,
                            onDecrement = { weightKg = (weightKg - resolvedWeightStepKg).coerceAtLeast(0.0) },
                            onIncrement = { weightKg = (weightKg + resolvedWeightStepKg).coerceAtMost(300.0) },
                            allowDecimal = true,
                            directInputText = if (weightKg <= 0.0) {
                                "0"
                            } else if (useMetricUnits) {
                                "%.1f".format(weightKg).trimEnd('0').trimEnd('.')
                            } else {
                                (weightKg * 2.20462).roundToInt().toString()
                            },
                            onDirectInput = { text ->
                                text.toDoubleOrNull()?.let { parsed ->
                                    val kg = if (useMetricUnits) parsed else parsed / 2.20462
                                    weightKg = kg.coerceIn(0.0, 300.0)
                                }
                            },
                        )
                    } else {
                        ZyqonStepperRow(
                            label = "Rounds",
                            valueText = "$rounds",
                            canDecrement = rounds > 1,
                            canIncrement = rounds < 20,
                            onDecrement = { if (rounds > 1) rounds-- },
                            onIncrement = { if (rounds < 20) rounds++ },
                            directInputText = rounds.toString(),
                            onDirectInput = { text ->
                                text.toIntOrNull()?.let { rounds = it.coerceIn(1, 20) }
                            },
                        )
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        ZyqonSegmentedToggle(
                            options = listOf("Seconds", "Minutes"),
                            selectedIndex = if (useMinutesUnit) 1 else 0,
                            onSelected = { idx ->
                                focusManager.clearFocus(force = true)
                                val nextUseMinutes = idx == 1
                                if (nextUseMinutes && !useMinutesUnit) {
                                    workSeconds = ((workSeconds / 60).coerceIn(1, 120)) * 60
                                }
                                useMinutesUnit = nextUseMinutes
                            },
                            modifier = Modifier.testTag("work_duration_unit_toggle"),
                        )
                        val currentMin = (workSeconds / 60).coerceIn(1, 120)
                        ZyqonStepperRow(
                            label = "Work Duration",
                            subtitle = if (useMinutesUnit) "Minutes (up to 120m)" else "Seconds",
                            valueText = formatDurationCompact(workSeconds),
                            canDecrement = if (useMinutesUnit) currentMin > 1 else workSeconds > 5,
                            canIncrement = if (useMinutesUnit) currentMin < 120 else workSeconds < MaxWorkSeconds,
                            onDecrement = {
                                workSeconds = if (useMinutesUnit) {
                                    ((currentMin - 1).coerceAtLeast(1)) * 60
                                } else {
                                    (workSeconds - 5).coerceAtLeast(5)
                                }
                            },
                            onIncrement = {
                                workSeconds = if (useMinutesUnit) {
                                    ((currentMin + 1).coerceAtMost(120)) * 60
                                } else {
                                    (workSeconds + 5).coerceAtMost(MaxWorkSeconds)
                                }
                            },
                            directInputText = if (useMinutesUnit) currentMin.toString() else workSeconds.toString(),
                            onDirectInput = { text ->
                                text.toIntOrNull()?.let { parsed ->
                                    workSeconds = if (useMinutesUnit) {
                                        parsed.coerceIn(1, 120) * 60
                                    } else {
                                        parsed.coerceIn(5, MaxWorkSeconds)
                                    }
                                }
                            },
                        )
                        LazyRow(
                            modifier = Modifier
                                .physicsBounceOverscroll(isHorizontal = true)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            items(WorkDurationPresetsSec, key = { it }) { presetSec ->
                                ZyqonFilterChip(
                                    label = formatDurationCompact(presetSec),
                                    selected = workSeconds == presetSec,
                                    onClick = {
                                        focusManager.clearFocus(force = true)
                                        workSeconds = presetSec
                                        useMinutesUnit = presetSec >= 60 && presetSec % 60 == 0
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(
                    text = if (trackingMode == ExerciseTrackingMode.TimeBased) "Rest Between Rounds" else "Rest Between Sets",
                )
                val baseRestOptions = if (trackingMode == ExerciseTrackingMode.TimeBased) {
                    IntervalRestOptions
                } else {
                    StrengthRestOptions
                }
                val restOptions = remember(restSeconds, baseRestOptions) {
                    if (restSeconds in baseRestOptions) baseRestOptions else (baseRestOptions + restSeconds).sorted()
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    restOptions.forEach { sec ->
                        ZyqonFilterChip(
                            label = formatRestSeconds(sec),
                            selected = restSeconds == sec,
                            onClick = { restSeconds = sec },
                        )
                    }
                }
            }

            extraActions?.invoke()
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            ZyqonPrimaryActionButton(
                text = confirmLabel,
                haptic = FrostedHapticType.Confirm,
                onClick = {
                    val cleanWeightKg = ((weightKg * 10.0).roundToInt() / 10.0).coerceIn(0.0, 300.0)
                    onConfirm(
                        PlannedExercise(
                            id = initialPlanned?.id ?: "pe_${UUID.randomUUID()}",
                            exerciseId = exercise.id,
                            name = exercise.name,
                            trackingMode = trackingMode,
                            sets = sets,
                            reps = reps,
                            weightKg = cleanWeightKg,
                            rounds = rounds,
                            workSeconds = workSeconds,
                            restSeconds = restSeconds,
                            iconKey = exercise.iconKey,
                            supersetGroupId = if (trackingMode == ExerciseTrackingMode.SetsReps) {
                                initialPlanned?.supersetGroupId
                            } else {
                                null
                            },
                        ),
                    )
                },
                modifier = Modifier.testTag("add_exercise_confirm_button"),
            )
            if (onRemove != null) {
                ZyqonSecondaryPillButton(
                    text = removeLabel,
                    leadingIcon = ZyqonIcons.Delete,
                    destructive = true,
                    onClick = onRemove,
                    modifier = if (removeTestTag != null) Modifier.testTag(removeTestTag) else Modifier,
                )
            }
        }
    }
}
