package com.aeswox.zqon.ui.workouts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.motion.ZyqonMotion
import java.util.UUID
import kotlin.math.roundToInt

private const val CustomMaxWorkSeconds = 7200

private val CanonicalMuscles = listOf(
    "Chest",
    "Lats",
    "Middle Back",
    "Lower Back",
    "Traps",
    "Shoulders",
    "Biceps",
    "Triceps",
    "Forearms",
    "Abdominals",
    "Quadriceps",
    "Hamstrings",
    "Glutes",
    "Calves",
    "Adductors",
    "Abductors",
    "Neck",
)

private val ExerciseCategoryOptions = listOf(
    "Strength",
    "Cardio",
    "Plyometrics",
    "Stretching",
    "Powerlifting",
    "Olympic Weightlifting",
    "Strongman",
    "Boxing",
    "Combat",
)

private val ExerciseEquipmentOptions = listOf(
    "Bodyweight",
    "Dumbbells",
    "Barbell",
    "Kettlebells",
    "Cable",
    "Machine",
    "Bands",
    "EZ-Bar",
    "Medicine Ball",
    "Exercise Ball",
    "Foam Roller",
    "Other",
)

private val ExerciseDifficultyOptions = listOf(
    "Beginner",
    "Intermediate",
    "Advanced",
    "Expert",
)

private val RestPresetSeconds = listOf(0, 15, 20, 30, 45, 60, 90, 120, 180)

private val ExerciseIconOptions = listOf(
    "fitness_center" to "Dumbbell",
    "barbell" to "Barbell",
    "kettlebell" to "Kettlebell",
    "cable" to "Cable",
    "machine" to "Machine",
    "pullup_bar" to "Pull-up bar",
    "core" to "Core",
    "resistance_band" to "Band",
    "medicine_ball" to "Medicine ball",
    "boxing_glove" to "Boxing",
    "punching_bag" to "Heavy bag",
    "jump_rope" to "Jump rope",
    "bike" to "Bike",
    "swim" to "Swim",
    "martial_arts" to "Martial arts",
    "grappling" to "Grappling",
    "martial_weapons" to "Weapons",
    "directions_run" to "Running",
    "flame" to "Conditioning",
    "self_improvement" to "Mobility",
    "accessibility_new" to "Bodyweight",
    "sprint" to "Sprint",
    "timer" to "Timed",
)

private fun suggestIconKey(
    equipment: String,
    category: String,
    primaryMuscle: String?,
): String = when {
    category == "Boxing" -> "boxing_glove"
    category == "Combat" -> "martial_arts"
    category == "Stretching" -> "self_improvement"
    category == "Cardio" -> "directions_run"
    category == "Plyometrics" -> "flame"
    equipment == "Barbell" || equipment == "EZ-Bar" -> "barbell"
    equipment == "Kettlebells" -> "kettlebell"
    equipment == "Cable" -> "cable"
    equipment == "Machine" -> "machine"
    equipment == "Bands" -> "resistance_band"
    equipment == "Medicine Ball" -> "medicine_ball"
    equipment == "Dumbbells" -> "fitness_center"
    primaryMuscle == "Abdominals" -> "core"
    equipment == "Bodyweight" -> "accessibility_new"
    else -> "fitness_center"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZyqonCreateExerciseSheetContent(
    library: List<ExerciseDefinition>,
    initialName: String = "",
    editingExercise: ExerciseDefinition? = null,
    useMetricUnits: Boolean,
    defaultRestSeconds: Int,
    weightStepKg: Double,
    onOpenExistingExercise: (String) -> Unit,
    onCreateExercise: (ExerciseDefinition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val isEditing = editingExercise != null
    val resetKey = editingExercise?.id ?: initialName

    var name by remember(resetKey) { mutableStateOf(editingExercise?.name ?: initialName) }
    var muscleTab by remember(resetKey) { mutableIntStateOf(0) }
    var primaryMuscles by remember(resetKey) {
        mutableStateOf(
            editingExercise?.primaryMuscles?.ifEmpty { editingExercise.muscles.take(1) } ?: emptyList(),
        )
    }
    var secondaryMuscles by remember(resetKey) {
        mutableStateOf(editingExercise?.secondaryMuscles ?: emptyList())
    }
    var selectedCategory by remember(resetKey) {
        mutableStateOf(
            editingExercise?.category
                ?.substringBefore(" · ")
                ?.takeIf { it in ExerciseCategoryOptions }
                ?: "Strength",
        )
    }
    var selectedEquipment by remember(resetKey) {
        mutableStateOf(
            editingExercise?.equipment?.takeIf { it in ExerciseEquipmentOptions } ?: "Bodyweight",
        )
    }
    var selectedDifficulty by remember(resetKey) {
        mutableStateOf(
            editingExercise?.difficulty?.takeIf { it in ExerciseDifficultyOptions } ?: "Intermediate",
        )
    }
    var manualIconKey by remember(resetKey) { mutableStateOf<String?>(editingExercise?.iconKey) }

    var trackingMode by remember(resetKey) {
        mutableStateOf(editingExercise?.defaultTrackingMode ?: ExerciseTrackingMode.SetsReps)
    }
    var defaultSets by remember(resetKey) {
        mutableIntStateOf(
            if (editingExercise?.defaultTrackingMode == ExerciseTrackingMode.SetsReps) {
                editingExercise.defaultSetsOrRounds.coerceIn(1, 12)
            } else {
                3
            },
        )
    }
    var defaultReps by remember(resetKey) {
        mutableIntStateOf(
            if (editingExercise?.defaultTrackingMode == ExerciseTrackingMode.SetsReps) {
                editingExercise.defaultRepsOrSeconds.coerceIn(1, 100)
            } else {
                12
            },
        )
    }
    var defaultWeightKg by remember(resetKey) {
        mutableDoubleStateOf(
            if (editingExercise?.defaultTrackingMode == ExerciseTrackingMode.SetsReps) {
                editingExercise.defaultWeightKg.coerceIn(0.0, 300.0)
            } else {
                0.0
            },
        )
    }
    var defaultRounds by remember(resetKey) {
        mutableIntStateOf(
            if (editingExercise?.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                editingExercise.defaultSetsOrRounds.coerceIn(1, 20)
            } else {
                3
            },
        )
    }
    var defaultWorkSeconds by remember(resetKey) {
        mutableIntStateOf(
            if (editingExercise?.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                editingExercise.defaultRepsOrSeconds.coerceIn(5, CustomMaxWorkSeconds)
            } else {
                45
            },
        )
    }
    var useMinutesUnit by remember(resetKey) {
        mutableStateOf(defaultWorkSeconds >= 60 && defaultWorkSeconds % 60 == 0)
    }
    var selectedRestSeconds by remember(resetKey) {
        mutableIntStateOf(editingExercise?.defaultRestSeconds ?: defaultRestSeconds)
    }
    var formCuesText by remember(resetKey) {
        mutableStateOf(editingExercise?.formCues?.joinToString("\n") ?: "")
    }
    var showMoreOptions by remember(resetKey) {
        mutableStateOf(editingExercise != null && (editingExercise.formCues.isNotEmpty() || editingExercise.difficulty != "Intermediate"))
    }

    val resolvedIconKey = manualIconKey ?: suggestIconKey(
        equipment = selectedEquipment,
        category = selectedCategory,
        primaryMuscle = primaryMuscles.firstOrNull(),
    )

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

    val libraryForDuplicateCheck = remember(library, editingExercise?.id) {
        if (editingExercise != null) library.filterNot { it.id == editingExercise.id } else library
    }
    val duplicateCheck = remember(name, libraryForDuplicateCheck) {
        ZyqonMuscleCatalog.findDuplicateExercises(libraryForDuplicateCheck, name)
    }
    val canSave = name.trim().isNotEmpty() &&
        primaryMuscles.isNotEmpty() &&
        duplicateCheck.exactMatch == null

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = Color.Transparent,
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
    )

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
        Text(
            text = if (isEditing) "Edit Exercise" else "New Exercise",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .physicsBounceOverscroll()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            // 1. Exercise Name + Live Duplicate Check
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Exercise Name")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text("e.g. Archer Push-Up") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = CircleShape,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_exercise_name_input"),
                )

                val exact = duplicateCheck.exactMatch
                if (exact != null) {
                    val primaryLabel = exact.primaryMuscles.firstOrNull() ?: "General"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(FrostedRadius.small))
                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(FrostedRadius.small),
                            )
                            .padding(FrostedSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = ZyqonIcons.Close,
                                contentDescription = "Duplicate exercise",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Already in your library: \"${exact.name}\" (${exact.equipment} · $primaryLabel)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        ZyqonCompactActionPill(
                            label = "Open ${exact.name}",
                            icon = ZyqonIcons.ChevronRight,
                            onClick = {
                                focusManager.clearFocus(force = true)
                                onOpenExistingExercise(exact.id)
                            },
                            modifier = Modifier.testTag("create_exercise_open_duplicate"),
                        )
                    }
                } else if (duplicateCheck.similarMatches.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(FrostedRadius.small))
                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                            .padding(FrostedSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Text(
                            text = "Already in library?",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            duplicateCheck.similarMatches.forEach { sim ->
                                ZyqonCompactActionPill(
                                    label = sim.name,
                                    icon = ZyqonIcons.ChevronRight,
                                    onClick = {
                                        focusManager.clearFocus(force = true)
                                        onOpenExistingExercise(sim.id)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = dividerColor)

            // 2. Target Muscles (Primary & Secondary)
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Target Muscles")
                ZyqonSegmentedToggle(
                    options = listOf(
                        "Primary (${primaryMuscles.size})",
                        "Secondary (${secondaryMuscles.size})",
                    ),
                    selectedIndex = muscleTab,
                    onSelected = { muscleTab = it },
                    modifier = Modifier.testTag("create_exercise_muscle_tab"),
                )

                if (primaryMuscles.isEmpty() && secondaryMuscles.isEmpty()) {
                    Text(
                        text = "Select at least one primary muscle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    CanonicalMuscles.forEach { muscle ->
                        val isPrimary = muscle in primaryMuscles
                        val isSecondary = muscle in secondaryMuscles
                        val chipSelected = if (muscleTab == 0) isPrimary else isSecondary
                        val isLockedPrimary = muscleTab == 1 && isPrimary
                        val chipLabel = if (isLockedPrimary) "$muscle (Primary)" else muscle

                        ZyqonFilterChip(
                            label = chipLabel,
                            selected = chipSelected,
                            onClick = {
                                if (isLockedPrimary) return@ZyqonFilterChip
                                if (muscleTab == 0) {
                                    if (isPrimary) {
                                        primaryMuscles = primaryMuscles - muscle
                                    } else {
                                        primaryMuscles = primaryMuscles + muscle
                                        secondaryMuscles = secondaryMuscles - muscle
                                    }
                                } else {
                                    secondaryMuscles = if (isSecondary) {
                                        secondaryMuscles - muscle
                                    } else {
                                        secondaryMuscles + muscle
                                    }
                                }
                            },
                            modifier = Modifier
                                .alpha(if (isLockedPrimary) 0.45f else 1f)
                                .semantics {
                                    if (isLockedPrimary) disabled()
                                }
                                .testTag("create_muscle_${muscle.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = dividerColor)

            // 3. Category
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Category")
                LazyRow(
                    modifier = Modifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    items(ExerciseCategoryOptions, key = { it }) { option ->
                        ZyqonFilterChip(
                            label = option,
                            selected = selectedCategory == option,
                            onClick = { selectedCategory = option },
                        )
                    }
                }
            }

            // 4. Equipment
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Equipment")
                LazyRow(
                    modifier = Modifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    items(ExerciseEquipmentOptions, key = { it }) { option ->
                        ZyqonFilterChip(
                            label = option,
                            selected = selectedEquipment == option,
                            onClick = { selectedEquipment = option },
                        )
                    }
                }
            }

            // 5. Optional fields toggle (Difficulty, Icon, Form Cues)
            ZyqonCompactActionPill(
                label = if (showMoreOptions) "Hide extra options" else "More options (difficulty, icon, cues)",
                icon = if (showMoreOptions) ZyqonIcons.ArrowUp else ZyqonIcons.ArrowDown,
                onClick = { showMoreOptions = !showMoreOptions },
                modifier = Modifier.testTag("create_exercise_more_options"),
            )

            if (showMoreOptions) {
            // 5. Difficulty
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Difficulty")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ExerciseDifficultyOptions.forEach { option ->
                        ZyqonFilterChip(
                            label = option,
                            selected = selectedDifficulty == option,
                            onClick = { selectedDifficulty = option },
                        )
                    }
                }
            }

            // 6. Icon
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                ZyqonSectionEyebrow(text = "Icon")
                LazyRow(
                    modifier = Modifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    contentPadding = PaddingValues(vertical = FrostedSpacing.xxs),
                ) {
                    items(ExerciseIconOptions, key = { it.first }) { (key, label) ->
                        val isSelected = resolvedIconKey == key
                        Box(
                            modifier = Modifier
                                .size(FrostedSize.minimumTouchTarget)
                                .clip(CircleShape)
                                .background(
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                                    },
                                    shape = CircleShape,
                                )
                                .jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCircle,
                                    role = Role.Button,
                                    haptic = if (isSelected) FrostedHapticType.None else FrostedHapticType.Selection,
                                    onClick = { manualIconKey = key },
                                )
                                .semantics {
                                    contentDescription = "$label icon"
                                    selected = isSelected
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = ZyqonIcons.iconForKey(key),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
            }

            HorizontalDivider(thickness = 1.dp, color = dividerColor)

            // 7. Default Tracking & Targets
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                ZyqonSectionEyebrow(text = "Default Targets")
                ZyqonSegmentedToggle(
                    options = listOf("Sets & Reps", "Time-Based"),
                    selectedIndex = if (trackingMode == ExerciseTrackingMode.SetsReps) 0 else 1,
                    onSelected = { idx ->
                        trackingMode = if (idx == 0) {
                            ExerciseTrackingMode.SetsReps
                        } else {
                            ExerciseTrackingMode.TimeBased
                        }
                    },
                )

                AnimatedContent(
                    targetState = trackingMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "createExerciseTrackingMode",
                ) { mode ->
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                        if (mode == ExerciseTrackingMode.SetsReps) {
                            ZyqonStepperRow(
                                label = "Sets",
                                valueText = "$defaultSets",
                                canDecrement = defaultSets > 1,
                                canIncrement = defaultSets < 12,
                                onDecrement = { if (defaultSets > 1) defaultSets-- },
                                onIncrement = { if (defaultSets < 12) defaultSets++ },
                                directInputText = defaultSets.toString(),
                                onDirectInput = { text ->
                                    text.toIntOrNull()?.let { defaultSets = it.coerceIn(1, 12) }
                                },
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonStepperRow(
                                label = "Reps",
                                valueText = "$defaultReps",
                                canDecrement = defaultReps > 1,
                                canIncrement = defaultReps < 100,
                                onDecrement = { if (defaultReps > 1) defaultReps-- },
                                onIncrement = { if (defaultReps < 100) defaultReps++ },
                                directInputText = defaultReps.toString(),
                                onDirectInput = { text ->
                                    text.toIntOrNull()?.let { defaultReps = it.coerceIn(1, 100) }
                                },
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonStepperRow(
                                label = "Weight",
                                subtitle = if (defaultWeightKg <= 0.0) "Bodyweight" else null,
                                valueText = if (defaultWeightKg <= 0.0) {
                                    "BW"
                                } else {
                                    formatWeight(defaultWeightKg, useMetricUnits)
                                },
                                canDecrement = defaultWeightKg > 0.0,
                                canIncrement = defaultWeightKg < 300.0,
                                onDecrement = {
                                    defaultWeightKg = (defaultWeightKg - resolvedWeightStepKg).coerceAtLeast(0.0)
                                },
                                onIncrement = {
                                    defaultWeightKg = (defaultWeightKg + resolvedWeightStepKg).coerceAtMost(300.0)
                                },
                                allowDecimal = true,
                                directInputText = if (defaultWeightKg <= 0.0) {
                                    "0"
                                } else if (useMetricUnits) {
                                    "%.1f".format(defaultWeightKg).trimEnd('0').trimEnd('.')
                                } else {
                                    (defaultWeightKg * 2.20462).roundToInt().toString()
                                },
                                onDirectInput = { text ->
                                    text.toDoubleOrNull()?.let { parsed ->
                                        val kg = if (useMetricUnits) parsed else parsed / 2.20462
                                        defaultWeightKg = kg.coerceIn(0.0, 300.0)
                                    }
                                },
                            )
                        } else {
                            ZyqonStepperRow(
                                label = "Rounds",
                                valueText = "$defaultRounds",
                                canDecrement = defaultRounds > 1,
                                canIncrement = defaultRounds < 20,
                                onDecrement = { if (defaultRounds > 1) defaultRounds-- },
                                onIncrement = { if (defaultRounds < 20) defaultRounds++ },
                                directInputText = defaultRounds.toString(),
                                onDirectInput = { text ->
                                    text.toIntOrNull()?.let { defaultRounds = it.coerceIn(1, 20) }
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
                                        defaultWorkSeconds = ((defaultWorkSeconds / 60).coerceIn(1, 120)) * 60
                                    }
                                    useMinutesUnit = nextUseMinutes
                                },
                            )
                            val currentMin = (defaultWorkSeconds / 60).coerceIn(1, 120)
                            ZyqonStepperRow(
                                label = "Work Duration",
                                subtitle = if (useMinutesUnit) "Minutes (up to 120m)" else "Seconds",
                                valueText = formatDurationCompact(defaultWorkSeconds),
                                canDecrement = if (useMinutesUnit) currentMin > 1 else defaultWorkSeconds > 5,
                                canIncrement = if (useMinutesUnit) currentMin < 120 else defaultWorkSeconds < CustomMaxWorkSeconds,
                                onDecrement = {
                                    defaultWorkSeconds = if (useMinutesUnit) {
                                        ((currentMin - 1).coerceAtLeast(1)) * 60
                                    } else {
                                        (defaultWorkSeconds - 5).coerceAtLeast(5)
                                    }
                                },
                                onIncrement = {
                                    defaultWorkSeconds = if (useMinutesUnit) {
                                        ((currentMin + 1).coerceAtMost(120)) * 60
                                    } else {
                                        (defaultWorkSeconds + 5).coerceAtMost(CustomMaxWorkSeconds)
                                    }
                                },
                                directInputText = if (useMinutesUnit) currentMin.toString() else defaultWorkSeconds.toString(),
                                onDirectInput = { text ->
                                    text.toIntOrNull()?.let { parsed ->
                                        defaultWorkSeconds = if (useMinutesUnit) {
                                            parsed.coerceIn(1, 120) * 60
                                        } else {
                                            parsed.coerceIn(5, CustomMaxWorkSeconds)
                                        }
                                    }
                                },
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                    ZyqonSectionEyebrow(text = "Default Rest")
                    LazyRow(
                        modifier = Modifier
                            .physicsBounceOverscroll(isHorizontal = true)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        items(RestPresetSeconds, key = { it }) { sec ->
                            ZyqonFilterChip(
                                label = if (sec == 0) "Off" else formatRestSeconds(sec),
                                selected = selectedRestSeconds == sec,
                                onClick = { selectedRestSeconds = sec },
                            )
                        }
                    }
                }
            }

            if (showMoreOptions) {
                HorizontalDivider(thickness = 1.dp, color = dividerColor)

                // 8. Optional Form Cues
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                    ZyqonSectionEyebrow(text = "Form Cues (Optional)")
                    OutlinedTextField(
                        value = formCuesText,
                        onValueChange = { formCuesText = it },
                        placeholder = { Text("One cue per line, e.g. Keep elbows tucked") },
                        minLines = 2,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(FrostedRadius.small),
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_exercise_cues_input"),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            if (!canSave) {
                val hint = when {
                    name.trim().isEmpty() -> "Enter an exercise name to save."
                    duplicateCheck.exactMatch != null -> "This exercise already exists in your library."
                    else -> "Select at least one primary muscle."
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            ZyqonPrimaryActionButton(
                text = if (isEditing) "Save Changes" else "Save Exercise",
                enabled = canSave,
                onClick = {
                    val trimmedName = name.trim()
                    val slug = trimmedName.lowercase()
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_')
                        .take(24)
                        .ifEmpty { "exercise" }
                    val cues = formCuesText
                        .lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .ifEmpty {
                            listOf("Maintain controlled posture, steady breathing, and full range of motion.")
                        }
                    val primaryList = primaryMuscles.distinct()
                    val secondaryList = secondaryMuscles.filterNot { it in primaryList }.distinct()
                    val definition = ExerciseDefinition(
                        id = editingExercise?.id ?: "custom_${slug}_${UUID.randomUUID().toString().take(8)}",
                        name = trimmedName,
                        category = "$selectedCategory · ${primaryList.first()}",
                        muscles = (primaryList + secondaryList).distinct(),
                        equipment = selectedEquipment,
                        pbWeightKg = editingExercise?.pbWeightKg ?: 0.0,
                        pbReps = editingExercise?.pbReps ?: 0,
                        pbDate = editingExercise?.pbDate ?: "—",
                        formCues = cues,
                        primaryMuscles = primaryList,
                        secondaryMuscles = secondaryList,
                        difficulty = selectedDifficulty,
                        defaultTrackingMode = trackingMode,
                        defaultSetsOrRounds = if (trackingMode == ExerciseTrackingMode.SetsReps) defaultSets else defaultRounds,
                        defaultRepsOrSeconds = if (trackingMode == ExerciseTrackingMode.SetsReps) defaultReps else defaultWorkSeconds,
                        defaultWeightKg = if (trackingMode == ExerciseTrackingMode.SetsReps) defaultWeightKg else 0.0,
                        defaultRestSeconds = selectedRestSeconds,
                        iconKey = resolvedIconKey,
                        bookmarked = editingExercise?.bookmarked ?: false,
                        isCustom = true,
                    )
                    onCreateExercise(definition)
                },
                modifier = Modifier.testTag("create_exercise_save_button"),
            )
        }
    }
}
