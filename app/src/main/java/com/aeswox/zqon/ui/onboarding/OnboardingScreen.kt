package com.aeswox.zqon.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.GoalPace
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.MartialArtStyle
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.OnboardingResult
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.WeeklyPlanPreset
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeAgeFromBirthday
import com.aeswox.zqon.data.estimateSmartNutritionGoals
import com.aeswox.zqon.data.formatBirthdayDisplay
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatHeight
import com.aeswox.zqon.data.formatWaterGoal
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonAthleteModelImage
import com.aeswox.zqon.ui.components.ZyqonBirthdayPickerSheetContent
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSwitchRowCard
import com.aeswox.zqon.ui.motion.ZyqonMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TotalSteps = 5
private val WeeklyDaysOptions = listOf(2, 3, 4, 5, 6, 7)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    appState: ZyqonAppState,
    onSkip: (OnboardingResult?) -> Unit,
    onComplete: (OnboardingResult) -> Unit,
    onRestoreBackup: () -> Unit,
    modifier: Modifier = Modifier,
    isReplay: Boolean = false,
    restoreErrorMessage: String? = null,
    onClearRestoreError: () -> Unit = {},
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val focusManager = LocalFocusManager.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var lastDirection by rememberSaveable { mutableIntStateOf(1) }

    // Draft user profile fields (all rememberSaveable-safe primitives/strings)
    var displayName by rememberSaveable {
        mutableStateOf(if (isReplay) appState.userName else "")
    }
    var genderName by rememberSaveable { mutableStateOf(appState.preferences.athleteGender.name) }
    var useMetricUnits by rememberSaveable { mutableStateOf(appState.preferences.useMetricUnits) }
    var birthdayIso by rememberSaveable { mutableStateOf(appState.birthdayIso) }
    var showBirthdaySheet by remember { mutableStateOf(false) }
    val ageYears = remember(birthdayIso, appState.ageYears) {
        computeAgeFromBirthday(birthdayIso, appState.ageYears)
    }
    var heightCm by rememberSaveable { mutableIntStateOf(appState.heightCm.coerceIn(120, 230)) }
    var bodyWeightKg by rememberSaveable { mutableDoubleStateOf(appState.bodyWeightKg.coerceIn(35.0, 200.0)) }
    var targetWeightKg by rememberSaveable { mutableDoubleStateOf(appState.targetWeightKg.coerceIn(35.0, 200.0)) }
    var goalsCsv by rememberSaveable {
        mutableStateOf(
            appState.preferences.onboardingGoals
                .ifEmpty { setOf(OnboardingGoal.BuildMuscle) }
                .joinToString(",") { it.name },
        )
    }
    var paceName by rememberSaveable { mutableStateOf(appState.preferences.goalPace.name) }
    var weeklyDays by rememberSaveable { mutableIntStateOf(appState.preferences.weeklyGoal.coerceIn(2, 7)) }
    var experienceName by rememberSaveable { mutableStateOf(appState.experienceLevel.name) }
    var gymAccessName by rememberSaveable { mutableStateOf(appState.preferences.gymAccessMode.name) }
    var ownedEquipmentCsv by rememberSaveable {
        mutableStateOf(appState.preferences.ownedEquipment.joinToString(","))
    }
    var selectedMartialArtsCsv by rememberSaveable {
        mutableStateOf(appState.preferences.selectedMartialArts.joinToString(",") { it.name })
    }
    var showAllMartialArts by rememberSaveable { mutableStateOf(false) }
    var priorityMusclesCsv by rememberSaveable {
        mutableStateOf(appState.preferences.priorityMuscles.joinToString(",") { it.name })
    }
    var equipmentQuery by rememberSaveable { mutableStateOf("") }
    var selectedPresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedPresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var applySmartNutrition by rememberSaveable { mutableStateOf(true) }

    val selectedGender = AthleteGender.entries.firstOrNull { it.name == genderName } ?: AthleteGender.Male
    val selectedGoals = remember(goalsCsv) {
        goalsCsv.split(',')
            .mapNotNull { raw -> OnboardingGoal.entries.firstOrNull { it.name == raw } }
            .toSet()
    }
    val selectedPace = GoalPace.entries.firstOrNull { it.name == paceName } ?: GoalPace.Steady
    val selectedExperience = ExperienceLevel.entries.firstOrNull { it.name == experienceName } ?: ExperienceLevel.Intermediate
    val selectedGymAccess = GymAccessMode.entries.firstOrNull { it.name == gymAccessName } ?: GymAccessMode.FullGym
    val ownedEquipment = remember(ownedEquipmentCsv) {
        ownedEquipmentCsv.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    val selectedMartialArts = remember(selectedMartialArtsCsv) {
        selectedMartialArtsCsv.split(',')
            .mapNotNull { raw -> MartialArtStyle.entries.firstOrNull { it.name == raw } }
            .toSet()
    }
    val selectedPriorityMuscles = remember(priorityMusclesCsv) {
        priorityMusclesCsv.split(',')
            .mapNotNull { raw -> PriorityMuscleGroup.entries.firstOrNull { it.name == raw } }
            .take(OnboardingLogic.MaxPriorityMuscles)
            .toSet()
    }
    val effectivePriorityMuscles = remember(selectedGoals, selectedPriorityMuscles) {
        if (OnboardingGoal.BuildMuscle in selectedGoals) selectedPriorityMuscles else emptySet()
    }

    val derivedPhase = remember(bodyWeightKg, targetWeightKg, selectedGoals) {
        OnboardingLogic.deriveTrainingPhase(bodyWeightKg, targetWeightKg, selectedGoals)
    }
    val isRecomp = remember(bodyWeightKg, targetWeightKg, selectedGoals) {
        OnboardingLogic.isRecompSelection(bodyWeightKg, targetWeightKg, selectedGoals)
    }
    val derivedFocus = remember(selectedGoals) {
        OnboardingLogic.derivePrimaryFocus(selectedGoals)
    }
    val effectiveCalDelta = remember(bodyWeightKg, targetWeightKg, derivedPhase, selectedPace, selectedGoals) {
        OnboardingLogic.effectiveCalorieDelta(bodyWeightKg, targetWeightKg, derivedPhase, selectedPace, selectedGoals)
    }
    val estimatedWeeks = remember(bodyWeightKg, targetWeightKg, selectedPace) {
        OnboardingLogic.estimateGoalWeeks(bodyWeightKg, targetWeightKg, selectedPace)
    }
    val smartNutrition = remember(
        selectedGender,
        ageYears,
        heightCm,
        bodyWeightKg,
        targetWeightKg,
        weeklyDays,
        derivedFocus,
        derivedPhase,
        effectiveCalDelta,
        isRecomp,
    ) {
        estimateSmartNutritionGoals(
            gender = selectedGender,
            ageYears = ageYears,
            heightCm = heightCm,
            bodyWeightKg = bodyWeightKg,
            targetWeightKg = targetWeightKg,
            weeklyWorkouts = weeklyDays,
            trainingFocus = derivedFocus,
            trainingPhase = derivedPhase,
            overrideCalorieDelta = effectiveCalDelta,
            isRecomp = isRecomp,
        )
    }
    val recommendedHydrationMl = remember(bodyWeightKg, heightCm, weeklyDays) {
        OnboardingLogic.recommendedHydrationMl(bodyWeightKg, heightCm, weeklyDays)
    }
    val recommendedSetsPerMuscle = remember(selectedExperience) {
        OnboardingLogic.recommendedWeeklySetsForExperience(selectedExperience)
    }
    val rankedPresets = remember(
        appState.weeklyPresets,
        appState.exerciseLibrary,
        selectedExperience,
        selectedGymAccess,
        ownedEquipment,
        weeklyDays,
        selectedGoals,
        selectedMartialArts,
        effectivePriorityMuscles,
    ) {
        OnboardingLogic.rankWeeklyPresetsForOnboarding(
            presets = appState.weeklyPresets,
            experience = selectedExperience,
            gymAccess = selectedGymAccess,
            ownedEquipment = ownedEquipment,
            weeklyDays = weeklyDays,
            goals = selectedGoals,
        ).map { preset ->
            val withMartialArts = OnboardingLogic.integrateMartialArtsIntoPreset(
                preset = preset,
                selectedArts = if (OnboardingGoal.MartialArts in selectedGoals) selectedMartialArts else emptySet(),
                gymAccess = selectedGymAccess,
                ownedEquipment = ownedEquipment,
                goals = selectedGoals,
                exerciseLibrary = appState.exerciseLibrary,
                experience = selectedExperience,
            )
            OnboardingLogic.applyPriorityMusclesToPreset(
                preset = withMartialArts,
                priorityMuscles = effectivePriorityMuscles,
                gymAccess = selectedGymAccess,
                ownedEquipment = ownedEquipment,
                exerciseLibrary = appState.exerciseLibrary,
                experience = selectedExperience,
            )
        }
    }
    val resolvedPresetId = remember(selectedPresetId, rankedPresets) {
        selectedPresetId?.takeIf { id -> rankedPresets.any { it.id == id } }
            ?: rankedPresets.firstOrNull()?.id
    }

    LaunchedEffect(restoreErrorMessage) {
        if (restoreErrorMessage != null) {
            delay(3500L)
            onClearRestoreError()
        }
    }

    fun buildResult(): OnboardingResult = OnboardingResult(
        userName = displayName,
        athleteGender = selectedGender,
        useMetricUnits = useMetricUnits,
        ageYears = ageYears,
        birthdayIso = birthdayIso,
        heightCm = heightCm,
        bodyWeightKg = bodyWeightKg,
        targetWeightKg = targetWeightKg,
        goals = selectedGoals.ifEmpty { setOf(OnboardingGoal.GeneralFitness) },
        goalPace = selectedPace,
        weeklyDays = weeklyDays,
        experienceLevel = selectedExperience,
        gymAccessMode = selectedGymAccess,
        ownedEquipment = if (selectedGymAccess == GymAccessMode.HomeGear) ownedEquipment else emptySet(),
        selectedMartialArts = if (OnboardingGoal.MartialArts in selectedGoals) selectedMartialArts else emptySet(),
        priorityMuscles = effectivePriorityMuscles,
        selectedPresetId = resolvedPresetId,
        applySmartNutrition = applySmartNutrition,
        scaleMuscleTargets = true,
    )

    fun goNext() {
        focusManager.clearFocus(force = true)
        if (stepIndex < TotalSteps - 1) {
            lastDirection = 1
            stepIndex++
        } else {
            onComplete(buildResult())
        }
    }

    fun goBack() {
        focusManager.clearFocus(force = true)
        if (stepIndex > 0) {
            lastDirection = -1
            stepIndex--
        } else if (isReplay) {
            onSkip(null)
        }
    }

    val stepTransitionState = remember { SeekableTransitionState(stepIndex) }
    var isPredictiveStepBack by remember { mutableStateOf(false) }

    LaunchedEffect(stepIndex, reducedMotion) {
        if (stepTransitionState.currentState != stepIndex ||
            stepTransitionState.targetState != stepIndex
        ) {
            if (reducedMotion) {
                stepTransitionState.snapTo(stepIndex)
            } else {
                stepTransitionState.animateTo(stepIndex)
            }
        }
    }

    LaunchedEffect(stepTransitionState.currentState, stepTransitionState.targetState, stepIndex) {
        if (stepTransitionState.currentState == stepIndex &&
            stepTransitionState.targetState == stepIndex
        ) {
            isPredictiveStepBack = false
        }
    }

    PredictiveBackHandler(enabled = stepIndex > 0) { events ->
        val targetStep = stepIndex - 1
        var committed = false
        var didSeek = false
        try {
            events.collect { event ->
                if (!reducedMotion) {
                    isPredictiveStepBack = true
                    lastDirection = -1
                    didSeek = true
                    stepTransitionState.seekTo(event.progress.coerceIn(0f, 1f), targetStep)
                }
            }
            committed = true
            goBack()
        } catch (cancelled: CancellationException) {
            if (!committed && didSeek) {
                withContext(NonCancellable) {
                    stepTransitionState.animateTo(stepIndex)
                    isPredictiveStepBack = false
                }
            }
            throw cancelled
        }
    }

    BackHandler(enabled = stepIndex == 0 && isReplay) {
        goBack()
    }

    val progressFraction by animateFloatAsState(
        targetValue = if (stepIndex == 0) 0f else stepIndex.toFloat() / (TotalSteps - 1).toFloat(),
        animationSpec = if (reducedMotion) tween(1) else tween(280),
        label = "onboardingProgress",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnboardingHeaderBar(
                stepIndex = stepIndex,
                progressFraction = progressFraction,
                isReplay = isReplay,
                onBack = { goBack() },
                onSkip = {
                    focusManager.clearFocus(force = true)
                    onSkip(if (stepIndex == 0) null else buildResult())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.xs),
            )

            val stepTransition = rememberTransition(
                transitionState = stepTransitionState,
                label = "onboardingStepTransition",
            )
            stepTransition.AnimatedContent(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    val dir = if (targetState >= initialState) 1 else -1
                    ZyqonMotion.contentSwitchTransition(
                        direction = dir,
                        reducedMotion = reducedMotion,
                        isPredictiveBack = isPredictiveStepBack,
                    )
                },
            ) { step ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .physicsBounceOverscroll(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(
                        top = FrostedSpacing.sm,
                        bottom = FrostedSpacing.lg,
                    ),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    when (step) {
                        0 -> item(key = "step_welcome") {
                            WelcomeStepContent(
                                selectedGender = selectedGender,
                                onRestoreBackup = onRestoreBackup,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            )
                        }

                        1 -> item(key = "step_about_you") {
                            AboutYouStepContent(
                                displayName = displayName,
                                onNameChange = { displayName = it },
                                gender = selectedGender,
                                onGenderSelect = { genderName = it.name },
                                useMetricUnits = useMetricUnits,
                                onUnitsSelect = { useMetricUnits = it },
                                ageYears = ageYears,
                                birthdayIso = birthdayIso,
                                onOpenBirthdayPicker = { showBirthdaySheet = true },
                                heightCm = heightCm,
                                onHeightChange = { heightCm = it.coerceIn(120, 230) },
                                bodyWeightKg = bodyWeightKg,
                                onWeightChange = { next ->
                                    val clamped = next.coerceIn(35.0, 200.0)
                                    val wasSynced = abs(targetWeightKg - bodyWeightKg) < 0.25
                                    bodyWeightKg = clamped
                                    if (wasSynced) {
                                        targetWeightKg = clamped
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            )
                        }

                        2 -> item(key = "step_goals_plan") {
                            GoalsAndPlanStepContent(
                                useMetricUnits = useMetricUnits,
                                bodyWeightKg = bodyWeightKg,
                                targetWeightKg = targetWeightKg,
                                onTargetWeightChange = { targetWeightKg = it.coerceIn(35.0, 200.0) },
                                selectedGoals = selectedGoals,
                                onToggleGoal = { goal ->
                                    val next = if (goal in selectedGoals) {
                                        selectedGoals - goal
                                    } else {
                                        selectedGoals + goal
                                    }
                                    goalsCsv = next.joinToString(",") { it.name }
                                },
                                selectedMartialArts = selectedMartialArts,
                                onToggleMartialArt = { style ->
                                    val next = if (style in selectedMartialArts) {
                                        selectedMartialArts - style
                                    } else {
                                        selectedMartialArts + style
                                    }
                                    selectedMartialArtsCsv = next.joinToString(",") { it.name }
                                },
                                selectedPriorityMuscles = selectedPriorityMuscles,
                                onTogglePriorityMuscle = { group ->
                                    val next = when {
                                        group in selectedPriorityMuscles -> selectedPriorityMuscles - group
                                        selectedPriorityMuscles.size < OnboardingLogic.MaxPriorityMuscles -> {
                                            selectedPriorityMuscles + group
                                        }
                                        else -> selectedPriorityMuscles
                                    }
                                    priorityMusclesCsv = next.joinToString(",") { it.name }
                                },
                                showAllMartialArts = showAllMartialArts,
                                onToggleShowAllMartialArts = { showAllMartialArts = !showAllMartialArts },
                                selectedPace = selectedPace,
                                onSelectPace = { paceName = it.name },
                                estimatedWeeks = estimatedWeeks,
                                derivedPhaseLabel = if (
                                    OnboardingGoal.FatLoss in selectedGoals &&
                                    OnboardingGoal.BuildMuscle in selectedGoals &&
                                    derivedPhase == TrainingPhase.Maintain
                                ) {
                                    "Recomp (High Protein)"
                                } else {
                                    derivedPhase.label
                                },
                                showFatLossVsBuildNote = OnboardingGoal.FatLoss in selectedGoals &&
                                    derivedPhase == TrainingPhase.Build,
                                smartCaloriePreview = smartNutrition.calorieGoal,
                                smartProteinPreview = smartNutrition.proteinGoalG,
                                safeFloorClamped = smartNutrition.goalSummary.contains("Safe floor"),
                                weeklyDays = weeklyDays,
                                onSelectWeeklyDays = { weeklyDays = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            )
                        }

                        3 -> item(key = "step_experience_gear") {
                            ExperienceAndGearStepContent(
                                selectedExperience = selectedExperience,
                                onSelectExperience = { experienceName = it.name },
                                selectedGymAccess = selectedGymAccess,
                                onSelectGymAccess = { gymAccessName = it.name },
                                ownedEquipment = ownedEquipment,
                                equipmentQuery = equipmentQuery,
                                onEquipmentQueryChange = { equipmentQuery = it },
                                onToggleEquipment = { item ->
                                    val next = if (item in ownedEquipment) {
                                        ownedEquipment - item
                                    } else {
                                        ownedEquipment + item
                                    }
                                    ownedEquipmentCsv = next.joinToString(",")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            )
                        }

                        else -> item(key = "step_weekly_split") {
                            WeeklySplitStepContent(
                                smartCalories = smartNutrition.calorieGoal,
                                smartProteinG = smartNutrition.proteinGoalG,
                                hydrationMl = recommendedHydrationMl,
                                setsPerMuscle = recommendedSetsPerMuscle,
                                priorityMuscles = effectivePriorityMuscles,
                                priorityBoostSets = OnboardingLogic.prioritySetBoostForExperience(selectedExperience),
                                useMetricUnits = useMetricUnits,
                                applySmartNutrition = applySmartNutrition,
                                onToggleApplySmartNutrition = { applySmartNutrition = it },
                                presets = rankedPresets,
                                selectedPresetId = resolvedPresetId,
                                expandedPresetId = expandedPresetId,
                                onSelectPreset = { selectedPresetId = it },
                                onToggleExpandPreset = { id ->
                                    expandedPresetId = if (expandedPresetId == id) null else id
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            )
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
                        top = FrostedSpacing.sm,
                        bottom = FrostedSpacing.lg + navBottom,
                    ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                ZyqonPrimaryActionButton(
                    text = when (stepIndex) {
                        0 -> stringResource(R.string.onboarding_get_started)
                        TotalSteps - 1 -> if (isReplay) "Save Setup" else "Continue"
                        else -> "Continue"
                    },
                    onClick = { goNext() },
                    modifier = Modifier.testTag(
                        if (stepIndex == TotalSteps - 1) "onboarding_finish_button" else "onboarding_get_started_button",
                    ),
                )
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = restoreErrorMessage != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = 96.dp + navBottom,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = toastShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.18f),
                    )
                    .clip(toastShape)
                    .background(MaterialTheme.colorScheme.errorContainer, toastShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                        shape = toastShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Text(
                    text = restoreErrorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = if (showBirthdaySheet) Unit else null,
        onDismissRequest = { showBirthdaySheet = false },
    ) {
        ZyqonBirthdayPickerSheetContent(
            initialBirthdayIso = birthdayIso,
            fallbackAgeYears = ageYears,
            onConfirm = { pickedIso ->
                birthdayIso = pickedIso
                showBirthdaySheet = false
            },
        )
    }
}

@Composable
private fun OnboardingHeaderBar(
    stepIndex: Int,
    progressFraction: Float,
    isReplay: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.heightIn(min = FrostedSize.minimumTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
    ) {
        if (stepIndex > 0 || isReplay) {
            ZyqonCircleIconButton(
                icon = if (stepIndex == 0 && isReplay) ZyqonIcons.Close else ZyqonIcons.ArrowBack,
                contentDescription = if (stepIndex == 0 && isReplay) "Close setup" else "Previous step",
                onClick = onBack,
                modifier = Modifier.testTag("onboarding_back_button"),
            )
        } else {
            Text(
                text = "zqon",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (stepIndex > 0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
            ) {
                if (progressFraction > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        Box(
            modifier = Modifier
                .heightIn(min = FrostedSize.minimumTouchTarget)
                .clip(CircleShape)
                .jellyClick(
                    scaleDownTo = ZyqonMotion.PressScaleCircle,
                    role = Role.Button,
                    onClick = onSkip,
                )
                .padding(horizontal = FrostedSpacing.sm)
                .testTag("onboarding_skip_button"),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = if (isReplay) "Cancel" else stringResource(R.string.onboarding_skip),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WelcomeStepContent(
    selectedGender: AthleteGender,
    onRestoreBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val modelDescription = stringResource(R.string.onboarding_model_cd)
    Column(
        modifier = modifier.padding(top = FrostedSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.lg),
    ) {
        Box(
            modifier = Modifier.clearAndSetSemantics { contentDescription = modelDescription },
            contentAlignment = Alignment.Center,
        ) {
            ZyqonAthleteModelImage(
                gender = selectedGender,
                pose = AthletePose.Front,
                modifier = Modifier.size(240.dp),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            Text(
                text = stringResource(R.string.onboarding_headline),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.onboarding_subheadline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        ZyqonSecondaryPillButton(
            text = "Restore from backup",
            leadingIcon = ZyqonIcons.CalendarToday,
            onClick = onRestoreBackup,
            modifier = Modifier
                .widthIn(max = 260.dp)
                .testTag("onboarding_restore_backup_button"),
        )
    }
}

@Composable
private fun AboutYouStepContent(
    displayName: String,
    onNameChange: (String) -> Unit,
    gender: AthleteGender,
    onGenderSelect: (AthleteGender) -> Unit,
    useMetricUnits: Boolean,
    onUnitsSelect: (Boolean) -> Unit,
    ageYears: Int,
    birthdayIso: String?,
    onOpenBirthdayPicker: () -> Unit,
    heightCm: Int,
    onHeightChange: (Int) -> Unit,
    bodyWeightKg: Double,
    onWeightChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val weightStepKg = if (useMetricUnits) 0.5 else (1.0 / 2.20462)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = "About you",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Used to personalize your body visual and nutrition estimates.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            Text(
                text = "Name (optional)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = displayName,
                onValueChange = onNameChange,
                singleLine = true,
                placeholder = { Text("Enter your name") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_field"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(FrostedRadius.large))
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                ZyqonAthleteModelImage(
                    gender = gender,
                    pose = AthletePose.Front,
                    modifier = Modifier.size(80.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                ZyqonSegmentedToggle(
                    options = listOf("Male", "Female"),
                    selectedIndex = if (gender == AthleteGender.Male) 0 else 1,
                    onSelected = { idx ->
                        onGenderSelect(if (idx == 0) AthleteGender.Male else AthleteGender.Female)
                    },
                    modifier = Modifier.testTag("onboarding_gender_toggle"),
                )
                ZyqonSegmentedToggle(
                    options = listOf("Metric (kg/cm)", "Imperial (lb/in)"),
                    selectedIndex = if (useMetricUnits) 0 else 1,
                    onSelected = { idx -> onUnitsSelect(idx == 0) },
                    compact = true,
                    modifier = Modifier.testTag("onboarding_units_toggle"),
                )
            }
        }

        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .clip(RoundedCornerShape(FrostedRadius.medium))
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCard,
                            role = Role.Button,
                            onClick = onOpenBirthdayPicker,
                        )
                        .padding(vertical = FrostedSpacing.xs)
                        .testTag("onboarding_birthday_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        Text(
                            text = "Birthday",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = formatBirthdayDisplay(birthdayIso) ?: "Tap to set (auto-updates age)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(FrostedSpacing.sm))
                    ZyqonInfoBadge(text = if (birthdayIso != null) "$ageYears yrs" else "Set")
                }
                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                ZyqonStepperRow(
                    label = "Height",
                    subtitle = if (useMetricUnits) "cm" else "total inches",
                    valueText = formatHeight(heightCm, useMetricUnits),
                    canDecrement = heightCm > 120,
                    canIncrement = heightCm < 230,
                    onDecrement = {
                        val nextCm = if (useMetricUnits) {
                            heightCm - 1
                        } else {
                            (((heightCm / 2.54).roundToInt() - 1) * 2.54).roundToInt()
                        }
                        onHeightChange(nextCm)
                    },
                    onIncrement = {
                        val nextCm = if (useMetricUnits) {
                            heightCm + 1
                        } else {
                            (((heightCm / 2.54).roundToInt() + 1) * 2.54).roundToInt()
                        }
                        onHeightChange(nextCm)
                    },
                    directInputText = if (useMetricUnits) {
                        heightCm.toString()
                    } else {
                        (heightCm / 2.54).roundToInt().toString()
                    },
                    onDirectInput = { text ->
                        text.toIntOrNull()?.let { parsed ->
                            val cm = if (useMetricUnits) parsed else (parsed * 2.54).roundToInt()
                            onHeightChange(cm)
                        }
                    },
                    modifier = Modifier.testTag("onboarding_height_stepper"),
                )
                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                ZyqonStepperRow(
                    label = "Weight",
                    subtitle = if (useMetricUnits) "kg" else "lb",
                    valueText = formatWeight(bodyWeightKg, useMetricUnits),
                    canDecrement = bodyWeightKg > 35.0,
                    canIncrement = bodyWeightKg < 200.0,
                    onDecrement = { onWeightChange(bodyWeightKg - weightStepKg) },
                    onIncrement = { onWeightChange(bodyWeightKg + weightStepKg) },
                    allowDecimal = true,
                    commitOnType = false,
                    directInputText = if (useMetricUnits) {
                        "%.1f".format(Locale.US, bodyWeightKg).trimEnd('0').trimEnd('.')
                    } else {
                        (bodyWeightKg * 2.20462).roundToInt().toString()
                    },
                    onDirectInput = { text ->
                        text.toDoubleOrNull()?.let { parsed ->
                            val kg = if (useMetricUnits) parsed else parsed / 2.20462
                            onWeightChange(kg)
                        }
                    },
                    modifier = Modifier.testTag("onboarding_weight_stepper"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalsAndPlanStepContent(
    useMetricUnits: Boolean,
    bodyWeightKg: Double,
    targetWeightKg: Double,
    onTargetWeightChange: (Double) -> Unit,
    selectedGoals: Set<OnboardingGoal>,
    onToggleGoal: (OnboardingGoal) -> Unit,
    selectedMartialArts: Set<MartialArtStyle>,
    onToggleMartialArt: (MartialArtStyle) -> Unit,
    selectedPriorityMuscles: Set<PriorityMuscleGroup>,
    onTogglePriorityMuscle: (PriorityMuscleGroup) -> Unit,
    showAllMartialArts: Boolean,
    onToggleShowAllMartialArts: () -> Unit,
    selectedPace: GoalPace,
    onSelectPace: (GoalPace) -> Unit,
    estimatedWeeks: Int?,
    derivedPhaseLabel: String,
    showFatLossVsBuildNote: Boolean,
    smartCaloriePreview: Int,
    smartProteinPreview: Int,
    safeFloorClamped: Boolean,
    weeklyDays: Int,
    onSelectWeeklyDays: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val weightStepKg = if (useMetricUnits) 0.5 else (1.0 / 2.20462)
    val hasWeightDelta = abs(targetWeightKg - bodyWeightKg) >= 1.0

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = "Your goals",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Pick as many as apply. We'll tailor your plan around them.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            OnboardingGoal.entries.forEach { goal ->
                ZyqonFilterChip(
                    label = goal.label,
                    selected = goal in selectedGoals,
                    onClick = { onToggleGoal(goal) },
                    modifier = Modifier.testTag("onboarding_goal_${goal.name.lowercase()}"),
                )
            }
        }

        AnimatedVisibility(
            visible = OnboardingGoal.BuildMuscle in selectedGoals,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            FrostedQuietCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(FrostedSpacing.pageGutter),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Focus muscles (optional)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (selectedPriorityMuscles.isNotEmpty()) {
                                Text(
                                    text = "${selectedPriorityMuscles.size}/${OnboardingLogic.MaxPriorityMuscles}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            text = "Pick up to 3 muscles to prioritize. Leave blank to train all muscles equally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        PriorityMuscleGroup.entries.forEach { group ->
                            ZyqonFilterChip(
                                label = group.label,
                                selected = group in selectedPriorityMuscles,
                                onClick = { onTogglePriorityMuscle(group) },
                                modifier = Modifier.testTag("onboarding_priority_${group.name.lowercase()}"),
                            )
                        }
                    }
                    if (selectedPriorityMuscles.size >= OnboardingLogic.MaxPriorityMuscles) {
                        Text(
                            text = "Up to 3 focus muscles — deselect one to swap.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = OnboardingGoal.MartialArts in selectedGoals,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            FrostedQuietCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(FrostedSpacing.pageGutter),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                        Text(
                            text = "Martial Arts Styles",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Bundled with matching muscle-group days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val visibleStyles = if (showAllMartialArts) {
                        MartialArtStyle.entries
                    } else {
                        MartialArtStyle.entries.filter { it.popular || it in selectedMartialArts }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        visibleStyles.forEach { style ->
                            ZyqonFilterChip(
                                label = style.label,
                                selected = style in selectedMartialArts,
                                onClick = { onToggleMartialArt(style) },
                                modifier = Modifier.testTag("onboarding_ma_${style.name.lowercase()}"),
                            )
                        }
                    }
                    ZyqonSecondaryPillButton(
                        text = if (showAllMartialArts) "Show fewer styles" else "Show all styles",
                        onClick = onToggleShowAllMartialArts,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (OnboardingGoal.FatLoss in selectedGoals && selectedMartialArts.any { it.isHighIntensityFatBurn }) {
                        Text(
                            text = "High-intensity rounds will double as your fat-loss conditioning.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                ZyqonStepperRow(
                    label = "Target Weight",
                    subtitle = "Phase: $derivedPhaseLabel",
                    valueText = formatWeight(targetWeightKg, useMetricUnits),
                    canDecrement = targetWeightKg > 35.0,
                    canIncrement = targetWeightKg < 200.0,
                    onDecrement = { onTargetWeightChange(targetWeightKg - weightStepKg) },
                    onIncrement = { onTargetWeightChange(targetWeightKg + weightStepKg) },
                    allowDecimal = true,
                    commitOnType = false,
                    directInputText = if (useMetricUnits) {
                        "%.1f".format(Locale.US, targetWeightKg).trimEnd('0').trimEnd('.')
                    } else {
                        (targetWeightKg * 2.20462).roundToInt().toString()
                    },
                    onDirectInput = { text ->
                        text.toDoubleOrNull()?.let { parsed ->
                            val kg = if (useMetricUnits) parsed else parsed / 2.20462
                            onTargetWeightChange(kg)
                        }
                    },
                    modifier = Modifier.testTag("onboarding_target_weight_stepper"),
                )

                AnimatedVisibility(
                    visible = hasWeightDelta,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                        ZyqonSectionEyebrow(text = "Pace & Timeline")
                        ZyqonSegmentedToggle(
                            options = GoalPace.entries.map { it.label },
                            selectedIndex = GoalPace.entries.indexOf(selectedPace).coerceAtLeast(0),
                            onSelected = { idx -> onSelectPace(GoalPace.entries[idx]) },
                            compact = true,
                            modifier = Modifier.testTag("onboarding_pace_toggle"),
                        )
                        val timelineText = if (estimatedWeeks != null) {
                            "~$estimatedWeeks wks · ~${formatCommaNumber(smartCaloriePreview)} kcal/day · ${smartProteinPreview}g protein"
                        } else {
                            "~${formatCommaNumber(smartCaloriePreview)} kcal/day · ${smartProteinPreview}g protein"
                        }
                        Text(
                            text = timelineText,
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (safeFloorClamped) {
                            Text(
                                text = "Calorie floor applied for safe, sustainable progress.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (showFatLossVsBuildNote) {
                            Text(
                                text = "Target weight is above current weight, so this uses a lean surplus. Lower target weight to prioritize fat loss.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (!hasWeightDelta) {
                    Text(
                        text = "~${formatCommaNumber(smartCaloriePreview)} kcal/day · ${smartProteinPreview}g protein",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (safeFloorClamped) {
                        Text(
                            text = "Calorie floor applied for safe, sustainable progress.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            ZyqonSectionEyebrow(text = "Training Days Per Week")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                items(WeeklyDaysOptions, key = { it }) { days ->
                    ZyqonFilterChip(
                        label = "$days / wk",
                        selected = days == weeklyDays,
                        onClick = { onSelectWeeklyDays(days) },
                        modifier = Modifier.testTag("onboarding_days_$days"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExperienceAndGearStepContent(
    selectedExperience: ExperienceLevel,
    onSelectExperience: (ExperienceLevel) -> Unit,
    selectedGymAccess: GymAccessMode,
    onSelectGymAccess: (GymAccessMode) -> Unit,
    ownedEquipment: Set<String>,
    equipmentQuery: String,
    onEquipmentQueryChange: (String) -> Unit,
    onToggleEquipment: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val matches = remember(equipmentQuery, ownedEquipment) {
        OnboardingLogic.matchEquipmentQuery(equipmentQuery).filterNot { it in ownedEquipment }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = "Experience & gear",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "We'll scale weekly set targets and recommend matching routines.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            ZyqonSectionEyebrow(text = "Experience Level")
            ExperienceLevel.entries.forEach { level ->
                val subtitle = when (level) {
                    ExperienceLevel.Beginner -> "Building foundations · ~8 sets / muscle / wk"
                    ExperienceLevel.Intermediate -> "Consistent training · ~12 sets / muscle / wk"
                    ExperienceLevel.Advanced -> "High volume & progression · ~16 sets / muscle / wk"
                }
                SelectableOptionCard(
                    title = level.label,
                    subtitle = subtitle,
                    selected = selectedExperience == level,
                    onClick = { onSelectExperience(level) },
                    modifier = Modifier.testTag("onboarding_experience_${level.name.lowercase()}"),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            ZyqonSectionEyebrow(text = "Where Do You Train?")
            GymAccessMode.entries.forEach { mode ->
                SelectableOptionCard(
                    title = mode.label,
                    subtitle = mode.subtitle,
                    selected = selectedGymAccess == mode,
                    onClick = { onSelectGymAccess(mode) },
                    modifier = Modifier.testTag("onboarding_gym_${mode.name.lowercase()}"),
                )
            }
        }

        AnimatedVisibility(
            visible = selectedGymAccess == GymAccessMode.HomeGear,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            FrostedQuietCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(FrostedSpacing.pageGutter),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                    Text(
                        text = "What equipment do you have?",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = equipmentQuery,
                        onValueChange = onEquipmentQueryChange,
                        singleLine = true,
                        placeholder = { Text("Type gear, e.g. db, bands, pullup bar") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val top = matches.firstOrNull()
                                if (top != null) {
                                    onToggleEquipment(top)
                                    onEquipmentQueryChange("")
                                } else {
                                    focusManager.clearFocus()
                                }
                            },
                        ),
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_equipment_input"),
                    )

                    if (matches.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            matches.forEach { eq ->
                                ZyqonCompactActionPill(
                                    label = "Add $eq",
                                    icon = ZyqonIcons.Add,
                                    onClick = {
                                        onToggleEquipment(eq)
                                        onEquipmentQueryChange("")
                                    },
                                )
                            }
                        }
                    } else if (equipmentQuery.trim().isNotEmpty()) {
                        Text(
                            text = "No catalog match yet — pick from common gear below.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (ownedEquipment.isNotEmpty()) {
                        ZyqonSectionEyebrow(text = "Selected (${ownedEquipment.size})")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            ownedEquipment.sorted().forEach { eq ->
                                ZyqonFilterChip(
                                    label = eq,
                                    selected = true,
                                    onClick = { onToggleEquipment(eq) },
                                )
                            }
                        }
                    }

                    val quickSuggestions = OnboardingLogic.PopularHomeEquipment.filterNot { it in ownedEquipment }
                    if (quickSuggestions.isNotEmpty()) {
                        ZyqonSectionEyebrow(text = "Quick Add")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            quickSuggestions.forEach { eq ->
                                ZyqonFilterChip(
                                    label = eq,
                                    selected = false,
                                    onClick = { onToggleEquipment(eq) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklySplitStepContent(
    smartCalories: Int,
    smartProteinG: Int,
    hydrationMl: Int,
    setsPerMuscle: Int,
    priorityMuscles: Set<PriorityMuscleGroup>,
    priorityBoostSets: Int,
    useMetricUnits: Boolean,
    applySmartNutrition: Boolean,
    onToggleApplySmartNutrition: (Boolean) -> Unit,
    presets: List<WeeklyPlanPreset>,
    selectedPresetId: String?,
    expandedPresetId: String?,
    onSelectPreset: (String) -> Unit,
    onToggleExpandPreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = "Pick your weekly split",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Sorted for your experience, gear, and goals. You can edit any day later.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                ZyqonSectionEyebrow(text = "Your Starting Targets")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    TargetPreviewCell(
                        label = "Calories",
                        value = "${formatCommaNumber(smartCalories)} kcal",
                        modifier = Modifier.weight(1f),
                    )
                    TargetPreviewCell(
                        label = "Protein",
                        value = "${smartProteinG}g",
                        modifier = Modifier.weight(1f),
                    )
                    TargetPreviewCell(
                        label = "Water",
                        value = formatWaterGoal(hydrationMl, useMetricUnits),
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = "Muscle map target: $setsPerMuscle sets / muscle / week",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (priorityMuscles.isNotEmpty()) {
                    Text(
                        text = "Prioritizing ${priorityMuscles.joinToString(", ") { it.label }} (+$priorityBoostSets sets/wk)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        ZyqonSwitchRowCard(
            label = "Apply smart nutrition & water goals",
            icon = ZyqonIcons.Restaurant,
            checked = applySmartNutrition,
            onCheckedChange = onToggleApplySmartNutrition,
            switchTestTag = "onboarding_apply_nutrition_switch",
        )

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            ZyqonSectionEyebrow(text = "Weekly Splits")
            presets.forEachIndexed { idx, preset ->
                val isSelected = preset.id == selectedPresetId
                val isExpanded = preset.id == expandedPresetId
                val shape = RoundedCornerShape(FrostedRadius.large)
                var focused by remember { mutableStateOf(false) }
                val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                val bg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                    },
                    animationSpec = ZyqonMotion.colorSpring(),
                    label = "presetCardBg_${preset.id}",
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .onFocusChanged { focused = it.isFocused }
                        .background(bg, shape)
                        .drawBehind {
                            if (focused) {
                                drawRect(focusColor)
                            }
                        }
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCard,
                            role = Role.RadioButton,
                            haptic = FrostedHapticType.Selection,
                            onClick = { onSelectPreset(preset.id) },
                        )
                        .semantics { selected = isSelected }
                        .padding(FrostedSpacing.pageGutter)
                        .testTag("onboarding_preset_${preset.id}"),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            ) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (idx == 0) {
                                    ZyqonInfoBadge(text = "Recommended", highlighted = true)
                                }
                            }
                            Text(
                                text = "${preset.activeDaysCount} days/wk · ${preset.description}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Icon(
                            imageVector = if (isSelected) ZyqonIcons.CheckCircle else ZyqonIcons.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    ZyqonCompactActionPill(
                        label = if (isExpanded) "Hide days" else "Preview days",
                        icon = if (isExpanded) ZyqonIcons.ArrowUp else ZyqonIcons.ArrowDown,
                        onClick = { onToggleExpandPreset(preset.id) },
                    )

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(
                            modifier = Modifier.padding(top = FrostedSpacing.xxs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                        ) {
                            preset.days.forEach { day ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = day.shortLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(36.dp),
                                    )
                                    Text(
                                        text = day.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetPreviewCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(FrostedRadius.large)
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "optionCardBg_$title",
    )
    val trailingColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = ZyqonMotion.colorSpring(),
        label = "optionCardCheck_$title",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .background(containerColor, shape)
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(FrostedSpacing.sm))
        Icon(
            imageVector = if (selected) ZyqonIcons.CheckCircle else ZyqonIcons.RadioButtonUnchecked,
            contentDescription = null,
            tint = trailingColor,
            modifier = Modifier.size(22.dp),
        )
    }
}
