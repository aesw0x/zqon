package com.aeswox.zqon.ui.session

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ActiveWorkoutDraft
import com.aeswox.zqon.data.BodyVisualStyle
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseLastSession
import com.aeswox.zqon.data.ExercisePersonalBest
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.FatigueAssessment
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.ProgressiveOverloadSuggestion
import com.aeswox.zqon.data.SupersetSetOutcome
import com.aeswox.zqon.data.TrainingFocus
import com.aeswox.zqon.data.WarmUpSetPrescription
import com.aeswox.zqon.data.barWeightOptionsDisplay
import com.aeswox.zqon.data.computeBarbellPlatesPerSide
import com.aeswox.zqon.data.computeProgressiveOverload
import com.aeswox.zqon.data.computeSupersetLabels
import com.aeswox.zqon.data.computeWarmUpSets
import com.aeswox.zqon.data.defaultBarWeightDisplay
import com.aeswox.zqon.data.estimateColdStartWeightKg
import com.aeswox.zqon.data.formatPlateWeight
import com.aeswox.zqon.data.isBarbellLikeEquipment
import com.aeswox.zqon.data.resolveSupersetSetCompletion
import com.aeswox.zqon.data.suggestExerciseSwaps
import com.aeswox.zqon.data.supersetGroupIndicesAt
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.data.inferWorkoutCategory
import com.aeswox.zqon.notifications.ActiveWorkoutNotificationAction
import com.aeswox.zqon.notifications.ActiveWorkoutNotificationBus
import com.aeswox.zqon.notifications.ActiveWorkoutNotificationController
import com.aeswox.zqon.notifications.LiveWorkoutNotificationState
import com.aeswox.zqon.notifications.computeRemainingDisplaySeconds
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.BodyMapFocusZoom
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBodyGeometryLoader
import com.aeswox.zqon.ui.components.ZyqonBodyVisual
import com.aeswox.zqon.ui.components.computeBodyMapFocusZoom
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonExerciseNoteSheetContent
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonMetricPill
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.isLandscapeTwoPane
import com.aeswox.zqon.ui.components.rememberZyqonCuePlayer
import com.aeswox.zqon.ui.motion.ZyqonMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private enum class TimerPhase {
    Work,
    Rest,
}

private class WorkoutClockAnchors(
    var accumulatedElapsedMs: Long,
    var runningSinceRealtimeMs: Long,
    var restEndRealtimeMs: Long,
    var pausedRestRemainingMs: Long,
    var phaseEndRealtimeMs: Long,
    var pausedPhaseRemainingMs: Long,
    var phaseExerciseId: String? = null,
    var lastSavedElapsedBucket: Int = -1,
    var isDarkTheme: Boolean = false,
)

private sealed interface ActiveWorkoutSheet {
    data object EndSession : ActiveWorkoutSheet
    data class EditSet(val plannedId: String, val setNumber: Int) : ActiveWorkoutSheet
    data class SwapExercise(val index: Int) : ActiveWorkoutSheet
    data class EditNote(val exerciseId: String, val exerciseName: String) : ActiveWorkoutSheet
    data class FormCues(val exerciseName: String, val cues: List<String>) : ActiveWorkoutSheet
}

/**
 * Enforces sequential set completion:
 * - Unchecked sets may only be checked once all earlier sets (1..setNumber-1) are complete.
 * - Completed sets may only be undone from the end (highest completed set number).
 */
internal fun canToggleWorkoutSet(
    setNumber: Int,
    totalSets: Int,
    completedSets: Set<Int>,
): Boolean {
    if (setNumber !in 1..totalSets) return false
    return if (setNumber in completedSets) {
        setNumber == completedSets.maxOrNull()
    } else {
        (1 until setNumber).all { it in completedSets }
    }
}

/**
 * Computes a clamped vertical scroll offset that centers the given row within the viewport.
 */
internal fun computeCenteredSetScrollOffset(
    rowTopPx: Int,
    rowHeightPx: Int,
    viewportHeightPx: Int,
    maxScrollPx: Int,
): Int = (rowTopPx + rowHeightPx / 2 - viewportHeightPx / 2).coerceIn(0, maxScrollPx.coerceAtLeast(0))

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActiveWorkoutScreen(
    routineTitle: String,
    muscles: List<String>,
    exercises: List<PlannedExercise>,
    bodyWeightKg: Double,
    useMetricUnits: Boolean,
    athleteGender: AthleteGender,
    bodyVisualStyle: BodyVisualStyle,
    exerciseLookup: (String) -> ExerciseDefinition?,
    restTimerSound: Boolean,
    intervalAudioCues: Boolean,
    keepScreenAwake: Boolean = true,
    hapticFeedback: Boolean = true,
    autoStartRestTimer: Boolean = true,
    weightStepKg: Double = 2.5,
    onDiscard: () -> Unit,
    onComplete: (CompletedWorkoutLog, List<LoggedExercisePerformance>) -> Unit,
    modifier: Modifier = Modifier,
    workoutCategory: WorkoutCategory? = null,
    initialDraft: ActiveWorkoutDraft? = null,
    exercisePbs: Map<String, ExercisePersonalBest> = emptyMap(),
    lastExerciseSessions: Map<String, ExerciseLastSession> = emptyMap(),
    exerciseNotes: Map<String, String> = emptyMap(),
    onUpdateExerciseNote: (String, String) -> Unit = { _, _ -> },
    trainingFocus: TrainingFocus = TrainingFocus.BuildStrength,
    onboardingGoals: Set<OnboardingGoal> = emptySet(),
    experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
    exerciseLibrary: List<ExerciseDefinition> = emptyList(),
    gymAccessMode: GymAccessMode = GymAccessMode.FullGym,
    ownedEquipment: Set<String> = emptySet(),
    fatigueAssessment: FatigueAssessment? = null,
    onSaveDraft: (ActiveWorkoutDraft) -> Unit = {},
) {
    val seedExercises = remember(initialDraft?.savedAtEpochMs, exercises) {
        initialDraft?.exercises?.ifEmpty { exercises } ?: exercises
    }
    if (seedExercises.isEmpty()) {
        LaunchedEffect(Unit) { onDiscard() }
        return
    }

    val view = LocalView.current
    val appContext = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(view, keepScreenAwake) {
        val prev = view.keepScreenOn
        view.keepScreenOn = keepScreenAwake
        onDispose { view.keepScreenOn = prev }
    }

    val draftKey = initialDraft?.savedAtEpochMs ?: 0L
    val reducedMotion = rememberFrostedReducedMotion()
    val haptics = rememberFrostedHaptics()
    val cuePlayer = rememberZyqonCuePlayer()
    val sessionExercises = remember(draftKey) { mutableStateListOf(*seedExercises.toTypedArray()) }
    var currentIndex by rememberSaveable(draftKey) {
        mutableIntStateOf((initialDraft?.currentIndex ?: 0).coerceIn(0, (seedExercises.size - 1).coerceAtLeast(0)))
    }
    var isPaused by rememberSaveable(draftKey) { mutableStateOf(initialDraft?.isPaused ?: false) }
    var elapsedSeconds by rememberSaveable(draftKey) { mutableIntStateOf(initialDraft?.elapsedSeconds ?: 0) }
    var activeSheet by remember { mutableStateOf<ActiveWorkoutSheet?>(null) }
    var sessionEnded by remember(draftKey) { mutableStateOf(false) }
    var isDeckFocused by remember(draftKey) { mutableStateOf(false) }
    var deckTouchNonce by remember(draftKey) { mutableIntStateOf(0) }
    var isDeckPointerDown by remember(draftKey) { mutableStateOf(false) }
    var deloadDismissed by rememberSaveable(draftKey) { mutableStateOf(initialDraft?.deloadDismissed ?: false) }

    LaunchedEffect(isDeckFocused, deckTouchNonce, isDeckPointerDown, activeSheet, sessionEnded) {
        if (!isDeckFocused || isDeckPointerDown || activeSheet != null || sessionEnded) return@LaunchedEffect
        delay(5_000L)
        isDeckFocused = false
    }
    var deloadApplied by rememberSaveable(draftKey) { mutableStateOf(initialDraft?.deloadApplied ?: false) }

    val completedExercises = remember(draftKey) {
        mutableStateMapOf<String, Boolean>().apply {
            initialDraft?.completedExerciseIds?.forEach { put(it, true) }
        }
    }
    val completedSetsByExercise = remember(draftKey) {
        mutableStateMapOf<String, Set<Int>>().apply {
            initialDraft?.completedSetsByExercise?.forEach { (id, sets) -> put(id, sets) }
        }
    }
    val completedTimedRoundsByExercise = remember(draftKey) {
        mutableStateMapOf<String, Int>().apply {
            initialDraft?.completedTimedRoundsByExercise?.forEach { (id, count) -> put(id, count) }
        }
    }
    val bestTimedWorkSecByExercise = remember(draftKey) {
        mutableStateMapOf<String, Int>().apply {
            initialDraft?.bestTimedWorkSecByExercise?.forEach { (id, sec) -> put(id, sec) }
        }
    }
    val warmUpExpandedByExercise = remember(draftKey) { mutableStateMapOf<String, Boolean>() }
    val completedWarmUpsByExercise = remember(draftKey) {
        mutableStateMapOf<String, Set<Int>>().apply {
            initialDraft?.completedWarmUpsByExercise?.forEach { (id, sets) -> put(id, sets) }
        }
    }
    val setWeightsByKey = remember(draftKey) {
        mutableStateMapOf<Pair<String, Int>, Double>().apply {
            initialDraft?.setWeightsByKey?.forEach { (rawKey, w) ->
                val exId = rawKey.substringBeforeLast("::", missingDelimiterValue = "")
                val setNum = rawKey.substringAfterLast("::", missingDelimiterValue = "").toIntOrNull()
                if (exId.isNotEmpty() && setNum != null) put(exId to setNum, w)
            }
        }
    }
    val setRepsByKey = remember(draftKey) {
        mutableStateMapOf<Pair<String, Int>, Int>().apply {
            initialDraft?.setRepsByKey?.forEach { (rawKey, r) ->
                val exId = rawKey.substringBeforeLast("::", missingDelimiterValue = "")
                val setNum = rawKey.substringAfterLast("::", missingDelimiterValue = "").toIntOrNull()
                if (exId.isNotEmpty() && setNum != null) put(exId to setNum, r)
            }
        }
    }

    // Persistent per-exercise timer state keyed by stable plannedExercise.id
    val timerPhaseByExercise = remember(draftKey) {
        mutableStateMapOf<String, TimerPhase>().apply {
            initialDraft?.timerPhaseByExercise?.forEach { (id, raw) ->
                TimerPhase.entries.firstOrNull { it.name == raw }?.let { put(id, it) }
            }
        }
    }
    val currentRoundByExercise = remember(draftKey) {
        mutableStateMapOf<String, Int>().apply {
            initialDraft?.currentRoundByExercise?.forEach { (id, r) -> put(id, r) }
        }
    }
    val phaseRemainingByExercise = remember(draftKey) {
        mutableStateMapOf<String, Int>().apply {
            initialDraft?.phaseRemainingByExercise?.forEach { (id, sec) -> put(id, sec) }
        }
    }
    val phaseTotalByExercise = remember(draftKey) {
        mutableStateMapOf<String, Int>().apply {
            initialDraft?.phaseTotalByExercise?.forEach { (id, sec) -> put(id, sec) }
        }
    }
    var setsRestActive by remember(draftKey) { mutableStateOf(initialDraft?.setsRestActive ?: false) }
    var setsRestRemainingSec by remember(draftKey) { mutableIntStateOf(initialDraft?.setsRestRemainingSec ?: 0) }
    val clockAnchors = remember(draftKey) {
        val now = SystemClock.elapsedRealtime()
        val initPaused = initialDraft?.isPaused ?: false
        val initElapsedMs = (initialDraft?.elapsedSeconds ?: 0).coerceAtLeast(0) * 1000L
        val initRestMs = if (initialDraft?.setsRestActive == true) {
            initialDraft.setsRestRemainingSec.coerceAtLeast(0) * 1000L
        } else {
            0L
        }
        WorkoutClockAnchors(
            accumulatedElapsedMs = initElapsedMs,
            runningSinceRealtimeMs = if (initPaused) 0L else now,
            restEndRealtimeMs = if (!initPaused && initRestMs > 0L) now + initRestMs else 0L,
            pausedRestRemainingMs = initRestMs,
            phaseEndRealtimeMs = 0L,
            pausedPhaseRemainingMs = 0L,
        )
    }

    val currentExercise = sessionExercises.getOrElse(currentIndex) { sessionExercises.first() }
    val activeForm3D = remember(currentExercise.exerciseId) {
        ZyqonForm3DCatalog.findById(currentExercise.exerciseId)
    }
    var show3DForm by rememberSaveable { mutableStateOf(true) }
    val is3DVisible = show3DForm && activeForm3D != null
    val queueListState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        if (currentIndex in sessionExercises.indices) {
            queueListState.animateScrollToItem(currentIndex)
        }
    }

    fun getTimerPhase(ex: PlannedExercise): TimerPhase = timerPhaseByExercise[ex.id] ?: TimerPhase.Work
    fun getCurrentRound(ex: PlannedExercise): Int = currentRoundByExercise[ex.id] ?: 1
    fun getPhaseRemaining(ex: PlannedExercise): Int {
        return phaseRemainingByExercise[ex.id] ?: if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
            ex.workSeconds.coerceAtLeast(1)
        } else {
            0
        }
    }
    fun getPhaseTotal(ex: PlannedExercise): Int {
        return phaseTotalByExercise[ex.id] ?: if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
            ex.workSeconds.coerceAtLeast(1)
        } else {
            ex.restSeconds.coerceAtLeast(1)
        }
    }

    fun currentCompletedSetsCount(): Int {
        val loggedSets = completedSetsByExercise.values.sumOf { it.size }
        val completedTimedRounds = sessionExercises.sumOf { ex ->
            if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
                (completedTimedRoundsByExercise[ex.id] ?: 0).coerceIn(0, ex.rounds.coerceAtLeast(1))
            } else {
                0
            }
        }
        return loggedSets + completedTimedRounds
    }

    val totalPlannedSets = sessionExercises.sumOf { ex ->
        if (ex.trackingMode == ExerciseTrackingMode.TimeBased) ex.rounds.coerceAtLeast(1)
        else ex.sets.coerceAtLeast(1)
    }.coerceAtLeast(1)

    fun estimateCalories(setsDone: Int, secondsElapsed: Int): Int =
        com.aeswox.zqon.data.estimateWorkoutCalories(
            category = workoutCategory ?: com.aeswox.zqon.ui.workouts.WorkoutCategory.Strength,
            bodyWeightKg = bodyWeightKg,
            elapsedSeconds = secondsElapsed,
            setsDone = setsDone,
            routineTitle = routineTitle,
        )

    fun buildPerformances(): List<LoggedExercisePerformance> {
        return sessionExercises.mapNotNull { ex ->
            if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
                val roundsDone = (completedTimedRoundsByExercise[ex.id] ?: 0).coerceIn(0, ex.rounds.coerceAtLeast(1))
                if (roundsDone <= 0) return@mapNotNull null
                val bestWorkSec = (bestTimedWorkSecByExercise[ex.id] ?: ex.workSeconds).coerceAtLeast(1)
                LoggedExercisePerformance(
                    exerciseId = ex.exerciseId,
                    maxWeightKg = 0.0,
                    maxRepsOrSeconds = bestWorkSec,
                    trackingMode = ExerciseTrackingMode.TimeBased,
                )
            } else {
                val doneSetNums = completedSetsByExercise[ex.id].orEmpty()
                if (doneSetNums.isEmpty()) return@mapNotNull null
                var bestWeight = 0.0
                var bestReps = 0
                val targetSets = ex.sets.coerceAtLeast(1)
                val targetReps = ex.reps.coerceAtLeast(1)
                doneSetNums.forEach { setNum ->
                    val w = setWeightsByKey[ex.id to setNum] ?: ex.weightKg
                    val r = setRepsByKey[ex.id to setNum] ?: ex.reps
                    if (w > bestWeight || (w == bestWeight && r > bestReps)) {
                        bestWeight = w
                        bestReps = r
                    }
                }
                val allMetTarget = doneSetNums.size >= targetSets &&
                    doneSetNums.all { setNum -> (setRepsByKey[ex.id to setNum] ?: ex.reps) >= targetReps }
                LoggedExercisePerformance(
                    exerciseId = ex.exerciseId,
                    maxWeightKg = bestWeight,
                    maxRepsOrSeconds = bestReps,
                    trackingMode = ExerciseTrackingMode.SetsReps,
                    completedSets = doneSetNums.size,
                    targetSets = targetSets,
                    targetReps = targetReps,
                    allSetsMetTarget = allMetTarget,
                )
            }
        }
    }

    fun buildSummary(): CompletedWorkoutLog {
        val setsDone = currentCompletedSetsCount()
        val minutes = (elapsedSeconds / 60).coerceAtLeast(1)
        val calories = estimateCalories(setsDone, elapsedSeconds)
        val today = LocalDate.now()
        val dayBadge = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).uppercase()
        val exerciseSets = linkedMapOf<String, Int>()
        val workedMuscles = linkedSetOf<String>()
        var totalVolumeKg = 0.0
        sessionExercises.forEach { ex ->
            val count = if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
                (completedTimedRoundsByExercise[ex.id] ?: 0).coerceIn(0, ex.rounds.coerceAtLeast(1))
            } else {
                val doneSets = completedSetsByExercise[ex.id].orEmpty()
                doneSets.forEach { setNum ->
                    val w = setWeightsByKey[ex.id to setNum] ?: ex.weightKg
                    val r = setRepsByKey[ex.id to setNum] ?: ex.reps
                    if (w > 0.0 && r > 0) {
                        totalVolumeKg += w * r
                    }
                }
                doneSets.size
            }
            if (count > 0) {
                exerciseSets[ex.exerciseId] = (exerciseSets[ex.exerciseId] ?: 0) + count
                exerciseLookup(ex.exerciseId)?.let { def ->
                    val primary = def.primaryMuscles.ifEmpty { def.muscles.take(1) }
                    workedMuscles.addAll(primary)
                }
            }
        }
        val resolvedCategory = workoutCategory?.takeIf { it != WorkoutCategory.All }
            ?: inferWorkoutCategory(routineTitle, muscles, sessionExercises, exerciseLookup)
        return CompletedWorkoutLog(
            id = "session_${UUID.randomUUID()}",
            dateIso = today.toString(),
            dayBadge = dayBadge,
            title = routineTitle,
            durationMinutes = minutes,
            setsCompleted = setsDone,
            calories = calories,
            muscles = if (workedMuscles.isNotEmpty()) workedMuscles.toList() else muscles.ifEmpty { listOf("Full Body") },
            exerciseSets = exerciseSets,
            category = resolvedCategory,
            totalVolumeKg = ((totalVolumeKg * 10.0).roundToInt() / 10.0).coerceAtLeast(0.0),
        )
    }

    fun buildDraft(): ActiveWorkoutDraft = ActiveWorkoutDraft(
        routineTitle = routineTitle,
        muscles = muscles,
        exercises = sessionExercises.toList(),
        category = workoutCategory,
        currentIndex = currentIndex.coerceIn(0, (sessionExercises.size - 1).coerceAtLeast(0)),
        isPaused = isPaused,
        elapsedSeconds = elapsedSeconds,
        completedExerciseIds = completedExercises.filterValues { it }.keys.toSet(),
        completedSetsByExercise = completedSetsByExercise.filterValues { it.isNotEmpty() }.toMap(),
        setWeightsByKey = setWeightsByKey.mapKeys { (k, _) -> "${k.first}::${k.second}" },
        setRepsByKey = setRepsByKey.mapKeys { (k, _) -> "${k.first}::${k.second}" },
        timerPhaseByExercise = timerPhaseByExercise.mapValues { it.value.name },
        currentRoundByExercise = currentRoundByExercise.toMap(),
        phaseRemainingByExercise = phaseRemainingByExercise.toMap(),
        phaseTotalByExercise = phaseTotalByExercise.toMap(),
        setsRestActive = setsRestActive,
        setsRestRemainingSec = setsRestRemainingSec,
        savedAtEpochMs = System.currentTimeMillis(),
        completedWarmUpsByExercise = completedWarmUpsByExercise.filterValues { it.isNotEmpty() }.toMap(),
        deloadApplied = deloadApplied,
        deloadDismissed = deloadDismissed,
        completedTimedRoundsByExercise = completedTimedRoundsByExercise.filterValues { it > 0 }.toMap(),
        bestTimedWorkSecByExercise = bestTimedWorkSecByExercise.filterValues { it > 0 }.toMap(),
    )

    fun currentElapsedMs(nowRealtimeMs: Long = SystemClock.elapsedRealtime()): Long {
        return if (isPaused || clockAnchors.runningSinceRealtimeMs <= 0L) {
            clockAnchors.accumulatedElapsedMs
        } else {
            clockAnchors.accumulatedElapsedMs + (nowRealtimeMs - clockAnchors.runningSinceRealtimeMs).coerceAtLeast(0L)
        }
    }

    fun currentRestRemainingMs(nowRealtimeMs: Long = SystemClock.elapsedRealtime()): Long {
        if (!setsRestActive) return 0L
        return if (isPaused || clockAnchors.restEndRealtimeMs <= 0L) {
            clockAnchors.pausedRestRemainingMs.coerceAtLeast(0L)
        } else {
            (clockAnchors.restEndRealtimeMs - nowRealtimeMs).coerceAtLeast(0L)
        }
    }

    fun ensurePhaseAnchor(ex: PlannedExercise, nowRealtimeMs: Long = SystemClock.elapsedRealtime()) {
        if (ex.trackingMode != ExerciseTrackingMode.TimeBased) return
        if (completedExercises[ex.id] == true) return
        if (clockAnchors.phaseExerciseId != ex.id) {
            val rawSec = getPhaseRemaining(ex).coerceAtLeast(0)
            val fallbackSec = if (getTimerPhase(ex) == TimerPhase.Rest) {
                ex.restSeconds.coerceAtLeast(1)
            } else {
                ex.workSeconds.coerceAtLeast(1)
            }
            val initMs = (if (rawSec > 0) rawSec else fallbackSec) * 1000L
            clockAnchors.phaseExerciseId = ex.id
            clockAnchors.pausedPhaseRemainingMs = initMs
            clockAnchors.phaseEndRealtimeMs = if (!isPaused) nowRealtimeMs + initMs else 0L
        }
    }

    fun currentPhaseRemainingMs(ex: PlannedExercise, nowRealtimeMs: Long = SystemClock.elapsedRealtime()): Long {
        if (ex.trackingMode != ExerciseTrackingMode.TimeBased) return 0L
        ensurePhaseAnchor(ex, nowRealtimeMs)
        return if (isPaused || clockAnchors.phaseEndRealtimeMs <= 0L) {
            clockAnchors.pausedPhaseRemainingMs.coerceAtLeast(0L)
        } else {
            (clockAnchors.phaseEndRealtimeMs - nowRealtimeMs).coerceAtLeast(0L)
        }
    }

    fun syncLiveNotificationNow(allowStartForegroundService: Boolean = false) {
        if (sessionEnded) {
            ActiveWorkoutNotificationController.cancel(appContext)
            return
        }
        val ex = sessionExercises.getOrNull(currentIndex) ?: return
        val now = SystemClock.elapsedRealtime()
        val elapsedMsNow = currentElapsedMs(now)
        val completedNow = currentCompletedSetsCount()
        val isTimeBased = ex.trackingMode == ExerciseTrackingMode.TimeBased
        val phase = getTimerPhase(ex)
        val isRestingNow = setsRestActive || (isTimeBased && phase == TimerPhase.Rest)
        val isWorkCountdown = isTimeBased && phase == TimerPhase.Work && !setsRestActive
        val countdownMs = when {
            setsRestActive -> currentRestRemainingMs(now)
            isTimeBased -> currentPhaseRemainingMs(ex, now)
            else -> 0L
        }
        val exerciseSetCounts = sessionExercises.map { item ->
            if (item.trackingMode == ExerciseTrackingMode.TimeBased) item.rounds.coerceAtLeast(1)
            else item.sets.coerceAtLeast(1)
        }
        val currentSetLabel = if (isTimeBased) {
            val round = getCurrentRound(ex).coerceIn(1, ex.rounds.coerceAtLeast(1))
            "Round $round/${ex.rounds.coerceAtLeast(1)} · $completedNow/$totalPlannedSets done"
        } else {
            val doneSets = completedSetsByExercise[ex.id] ?: emptySet()
            val nextSet = (1..ex.sets).firstOrNull { it !in doneSets } ?: ex.sets
            val w = setWeightsByKey[ex.id to nextSet] ?: ex.weightKg
            val r = setRepsByKey[ex.id to nextSet] ?: ex.reps
            val wStr = if (w > 0.0) formatWeight(w, useMetricUnits) else "BW"
            "Set $nextSet/${ex.sets.coerceAtLeast(1)} · $wStr × $r"
        }
        val hasPendingSet = if (isTimeBased) {
            false
        } else {
            val doneSets = completedSetsByExercise[ex.id] ?: emptySet()
            (1..ex.sets).any { it !in doneSets }
        }
        ActiveWorkoutNotificationController.showOrUpdate(
            context = appContext,
            state = LiveWorkoutNotificationState(
                routineTitle = routineTitle,
                exerciseName = ex.name,
                currentSetLabel = currentSetLabel,
                completedSets = completedNow,
                totalPlannedSets = totalPlannedSets,
                exerciseSetCounts = exerciseSetCounts,
                currentExerciseIndex = currentIndex,
                isPaused = isPaused,
                isResting = isRestingNow,
                isWorkCountdown = isWorkCountdown,
                countdownRemainingMs = countdownMs,
                elapsedMs = elapsedMsNow,
                canCompleteSet = !isTimeBased && !isRestingNow && !isPaused && hasPendingSet,
                isDarkSurface = clockAnchors.isDarkTheme,
            ),
            allowStartForegroundService = allowStartForegroundService,
        )
    }

    fun startSetsRest(restSeconds: Int, notify: Boolean = true) {
        val now = SystemClock.elapsedRealtime()
        if (restSeconds > 0) {
            setsRestActive = true
            setsRestRemainingSec = restSeconds
            clockAnchors.pausedRestRemainingMs = restSeconds * 1000L
            clockAnchors.restEndRealtimeMs = if (!isPaused) now + restSeconds * 1000L else 0L
        } else {
            setsRestActive = false
            setsRestRemainingSec = 0
            clockAnchors.pausedRestRemainingMs = 0L
            clockAnchors.restEndRealtimeMs = 0L
        }
        if (notify) syncLiveNotificationNow()
    }

    fun clearSetsRest(notify: Boolean = true) {
        setsRestActive = false
        setsRestRemainingSec = 0
        clockAnchors.pausedRestRemainingMs = 0L
        clockAnchors.restEndRealtimeMs = 0L
        if (notify) syncLiveNotificationNow()
    }

    fun addSetsRestSeconds(extraSec: Int) {
        val now = SystemClock.elapsedRealtime()
        val nextRemMs = currentRestRemainingMs(now) + extraSec * 1000L
        clockAnchors.pausedRestRemainingMs = nextRemMs
        clockAnchors.restEndRealtimeMs = if (!isPaused && nextRemMs > 0L) now + nextRemMs else 0L
        setsRestRemainingSec = computeRemainingDisplaySeconds(nextRemMs)
        syncLiveNotificationNow()
    }

    fun resetTimeBasedAnchor(
        ex: PlannedExercise,
        seconds: Int,
        totalSeconds: Int = seconds,
        notify: Boolean = true,
    ) {
        val safeSec = seconds.coerceAtLeast(0)
        phaseRemainingByExercise[ex.id] = safeSec
        phaseTotalByExercise[ex.id] = totalSeconds.coerceAtLeast(1)
        val now = SystemClock.elapsedRealtime()
        clockAnchors.phaseExerciseId = ex.id
        clockAnchors.pausedPhaseRemainingMs = safeSec * 1000L
        clockAnchors.phaseEndRealtimeMs = if (!isPaused && safeSec > 0) now + safeSec * 1000L else 0L
        if (notify) syncLiveNotificationNow()
    }

    fun addTimeBasedSeconds(ex: PlannedExercise, extraSec: Int) {
        val now = SystemClock.elapsedRealtime()
        val nextRemMs = currentPhaseRemainingMs(ex, now) + extraSec * 1000L
        val nextSec = computeRemainingDisplaySeconds(nextRemMs)
        clockAnchors.pausedPhaseRemainingMs = nextRemMs
        clockAnchors.phaseEndRealtimeMs = if (!isPaused && nextRemMs > 0L) now + nextRemMs else 0L
        phaseRemainingByExercise[ex.id] = nextSec
        phaseTotalByExercise[ex.id] = maxOf(getPhaseTotal(ex), nextSec)
        syncLiveNotificationNow()
    }

    fun setPausedState(paused: Boolean) {
        if (paused == isPaused) return
        val now = SystemClock.elapsedRealtime()
        if (paused) {
            clockAnchors.accumulatedElapsedMs = currentElapsedMs(now)
            clockAnchors.runningSinceRealtimeMs = 0L
            elapsedSeconds = (clockAnchors.accumulatedElapsedMs / 1000L).toInt()
            if (setsRestActive) {
                clockAnchors.pausedRestRemainingMs = currentRestRemainingMs(now)
                clockAnchors.restEndRealtimeMs = 0L
                setsRestRemainingSec = computeRemainingDisplaySeconds(clockAnchors.pausedRestRemainingMs)
            }
            val activeEx = sessionExercises.getOrNull(currentIndex)
            if (activeEx?.trackingMode == ExerciseTrackingMode.TimeBased) {
                clockAnchors.pausedPhaseRemainingMs = currentPhaseRemainingMs(activeEx, now)
                clockAnchors.phaseEndRealtimeMs = 0L
                phaseRemainingByExercise[activeEx.id] = computeRemainingDisplaySeconds(clockAnchors.pausedPhaseRemainingMs)
            }
        } else {
            clockAnchors.runningSinceRealtimeMs = now
            if (setsRestActive) {
                val remMs = clockAnchors.pausedRestRemainingMs.coerceAtLeast(0L)
                if (remMs > 0L) {
                    clockAnchors.restEndRealtimeMs = now + remMs
                } else {
                    setsRestActive = false
                    setsRestRemainingSec = 0
                }
            }
            val activeEx = sessionExercises.getOrNull(currentIndex)
            if (activeEx?.trackingMode == ExerciseTrackingMode.TimeBased && completedExercises[activeEx.id] != true) {
                ensurePhaseAnchor(activeEx, now)
                val remMs = clockAnchors.pausedPhaseRemainingMs.coerceAtLeast(0L)
                if (remMs > 0L) {
                    clockAnchors.phaseEndRealtimeMs = now + remMs
                } else {
                    val phaseSec = if (getTimerPhase(activeEx) == TimerPhase.Rest) {
                        activeEx.restSeconds.coerceAtLeast(1)
                    } else {
                        activeEx.workSeconds.coerceAtLeast(1)
                    }
                    phaseTotalByExercise[activeEx.id] = phaseSec
                    phaseRemainingByExercise[activeEx.id] = phaseSec
                    clockAnchors.pausedPhaseRemainingMs = phaseSec * 1000L
                    clockAnchors.phaseEndRealtimeMs = now + phaseSec * 1000L
                }
            }
        }
        isPaused = paused
        syncLiveNotificationNow()
    }

    fun advanceToNextExerciseOrFinish(transitionRestSec: Int = 0) {
        sessionExercises.getOrNull(currentIndex)?.let { completedExercises[it.id] = true }
        val next = sessionExercises.indices.firstOrNull { it > currentIndex && completedExercises[sessionExercises[it].id] != true }
            ?: sessionExercises.indices.firstOrNull { completedExercises[sessionExercises[it].id] != true }
        if (next != null) {
            if (hapticFeedback) {
                haptics.perform(FrostedHapticType.Confirm)
            }
            currentIndex = next
            clockAnchors.phaseExerciseId = null
            if (transitionRestSec > 0) {
                startSetsRest(transitionRestSec, notify = true)
            } else {
                syncLiveNotificationNow()
            }
        } else {
            sessionEnded = true
            ActiveWorkoutNotificationController.cancel(appContext)
            onComplete(buildSummary(), buildPerformances())
        }
    }

    fun handleSetsRepsToggle(
        exerciseIndex: Int,
        setNumber: Int,
        forceCompleteOnly: Boolean = false,
    ) {
        val ex = sessionExercises.getOrNull(exerciseIndex) ?: return
        val doneSets = completedSetsByExercise[ex.id].orEmpty()
        if (!canToggleWorkoutSet(setNumber, ex.sets, doneSets)) {
            if (hapticFeedback) haptics.perform(FrostedHapticType.Reject)
            return
        }
        val checking = if (forceCompleteOnly) true else setNumber !in doneSets
        if (forceCompleteOnly && setNumber in doneSets) return
        cuePlayer.playSetChecked(
            checked = checking,
            hapticsEnabled = hapticFeedback,
        )
        val updated = if (checking) {
            doneSets + setNumber
        } else {
            doneSets - setNumber
        }
        completedSetsByExercise[ex.id] = updated
        completedExercises[ex.id] = updated.size >= ex.sets

        if (checking) {
            val outcome = resolveSupersetSetCompletion(
                exercises = sessionExercises,
                currentIndex = exerciseIndex,
                completedSetsByExercise = completedSetsByExercise,
                autoStartRestTimer = autoStartRestTimer,
            )
            when (outcome) {
                is SupersetSetOutcome.SwitchPartnerNoRest -> {
                    clearSetsRest(notify = false)
                    currentIndex = outcome.targetIndex
                    clockAnchors.phaseExerciseId = null
                    syncLiveNotificationNow()
                }
                is SupersetSetOutcome.StartRestAndJumpToStart -> {
                    currentIndex = outcome.targetIndex
                    clockAnchors.phaseExerciseId = null
                    startSetsRest(outcome.restSeconds, notify = true)
                }
                is SupersetSetOutcome.StartRestStayHere -> {
                    if (outcome.restSeconds > 0) {
                        startSetsRest(outcome.restSeconds, notify = true)
                    } else {
                        syncLiveNotificationNow()
                    }
                }
                is SupersetSetOutcome.CompleteGroupAndAdvance -> {
                    outcome.completedIndices.forEach { idx ->
                        sessionExercises.getOrNull(idx)?.let { completedExercises[it.id] = true }
                    }
                    advanceToNextExerciseOrFinish(transitionRestSec = outcome.restSeconds)
                }
            }
        } else if (setsRestActive) {
            clearSetsRest(notify = true)
        } else {
            syncLiveNotificationNow()
        }
    }

    val latestHandleSetsRepsToggle by rememberUpdatedState(::handleSetsRepsToggle)
    val latestSyncNotification by rememberUpdatedState(::syncLiveNotificationNow)
    val latestSetPausedState by rememberUpdatedState(::setPausedState)
    val latestAddSetsRestSeconds by rememberUpdatedState(::addSetsRestSeconds)
    val latestClearSetsRest by rememberUpdatedState(::clearSetsRest)
    val latestAddTimeBasedSeconds by rememberUpdatedState(::addTimeBasedSeconds)
    val latestResetTimeBasedAnchor by rememberUpdatedState(::resetTimeBasedAnchor)

    fun advanceTimeBasedIfExpired(activeEx: PlannedExercise, nowRealtimeMs: Long) {
        if (sessionEnded || activeEx.trackingMode != ExerciseTrackingMode.TimeBased) return
        if (completedExercises[activeEx.id] == true) return
        ensurePhaseAnchor(activeEx, nowRealtimeMs)
        var overflowMs = nowRealtimeMs - clockAnchors.phaseEndRealtimeMs
        if (clockAnchors.phaseEndRealtimeMs <= 0L || overflowMs < 0L) {
            val remMs = currentPhaseRemainingMs(activeEx, nowRealtimeMs)
            phaseRemainingByExercise[activeEx.id] = computeRemainingDisplaySeconds(remMs)
            return
        }
        var playedTransition = false
        var transitioned = false
        while (overflowMs >= 0L && !sessionEnded) {
            transitioned = true
            val phase = getTimerPhase(activeEx)
            val round = getCurrentRound(activeEx)
            if (phase == TimerPhase.Work) {
                // Record actual completed Work round & duration (including any +15s extensions).
                val completedWorkSec = getPhaseTotal(activeEx).coerceAtLeast(activeEx.workSeconds.coerceAtLeast(1))
                completedTimedRoundsByExercise[activeEx.id] =
                    ((completedTimedRoundsByExercise[activeEx.id] ?: 0) + 1).coerceAtMost(activeEx.rounds.coerceAtLeast(1))
                bestTimedWorkSecByExercise[activeEx.id] =
                    maxOf(bestTimedWorkSecByExercise[activeEx.id] ?: 0, completedWorkSec)

                if (round < activeEx.rounds) {
                    if (activeEx.restSeconds > 0) {
                        if (!playedTransition) {
                            cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = true, hapticsEnabled = hapticFeedback)
                            playedTransition = true
                        }
                        val restSec = activeEx.restSeconds.coerceAtLeast(1)
                        val restMs = restSec * 1000L
                        timerPhaseByExercise[activeEx.id] = TimerPhase.Rest
                        phaseTotalByExercise[activeEx.id] = restSec
                        if (overflowMs < restMs) {
                            val remMs = restMs - overflowMs
                            clockAnchors.pausedPhaseRemainingMs = remMs
                            clockAnchors.phaseEndRealtimeMs = nowRealtimeMs + remMs
                            phaseRemainingByExercise[activeEx.id] = computeRemainingDisplaySeconds(remMs)
                            break
                        }
                        overflowMs -= restMs
                    } else {
                        if (!playedTransition) {
                            cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                            playedTransition = true
                        }
                        val workSec = activeEx.workSeconds.coerceAtLeast(1)
                        val workMs = workSec * 1000L
                        currentRoundByExercise[activeEx.id] = round + 1
                        phaseTotalByExercise[activeEx.id] = workSec
                        if (overflowMs < workMs) {
                            val remMs = workMs - overflowMs
                            clockAnchors.pausedPhaseRemainingMs = remMs
                            clockAnchors.phaseEndRealtimeMs = nowRealtimeMs + remMs
                            phaseRemainingByExercise[activeEx.id] = computeRemainingDisplaySeconds(remMs)
                            break
                        }
                        overflowMs -= workMs
                    }
                } else {
                    if (!playedTransition) {
                        cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                    }
                    val transitionRest = if (autoStartRestTimer && activeEx.restSeconds > 0) activeEx.restSeconds else 0
                    advanceToNextExerciseOrFinish(transitionRestSec = transitionRest)
                    return
                }
            } else {
                if (!playedTransition) {
                    cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                    playedTransition = true
                }
                val workSec = activeEx.workSeconds.coerceAtLeast(1)
                val workMs = workSec * 1000L
                currentRoundByExercise[activeEx.id] = round + 1
                timerPhaseByExercise[activeEx.id] = TimerPhase.Work
                phaseTotalByExercise[activeEx.id] = workSec
                if (overflowMs < workMs) {
                    val remMs = workMs - overflowMs
                    clockAnchors.pausedPhaseRemainingMs = remMs
                    clockAnchors.phaseEndRealtimeMs = nowRealtimeMs + remMs
                    phaseRemainingByExercise[activeEx.id] = computeRemainingDisplaySeconds(remMs)
                    break
                }
                overflowMs -= workMs
            }
        }
        if (transitioned && !sessionEnded) {
            syncLiveNotificationNow()
        }
    }

    val latestAdvanceTimeBased by rememberUpdatedState(::advanceTimeBasedIfExpired)
    val latestBuildDraft by rememberUpdatedState(::buildDraft)
    val latestSaveDraft by rememberUpdatedState(onSaveDraft)
    val latestCuePlayer by rememberUpdatedState(cuePlayer)

    // Non-Compose scope keeps the timer and notification actions instant even when backgrounded or locked.
    DisposableEffect(draftKey, appContext) {
        val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        latestSyncNotification(true)

        sessionScope.launch {
            while (!sessionEnded) {
                if (!isPaused) {
                    val now = SystemClock.elapsedRealtime()
                    val elapsedNowSec = (currentElapsedMs(now) / 1000L).toInt()
                    if (elapsedNowSec != elapsedSeconds) {
                        elapsedSeconds = elapsedNowSec
                    }
                    if (setsRestActive) {
                        val remMs = currentRestRemainingMs(now)
                        if (remMs <= 0L) {
                            latestCuePlayer.playRestComplete(restTimerSound, hapticsEnabled = hapticFeedback)
                            latestClearSetsRest(true)
                        } else {
                            val remSec = computeRemainingDisplaySeconds(remMs)
                            if (remSec != setsRestRemainingSec) {
                                setsRestRemainingSec = remSec
                            }
                        }
                    } else {
                        val activeEx = sessionExercises.getOrNull(currentIndex)
                        if (activeEx?.trackingMode == ExerciseTrackingMode.TimeBased) {
                            latestAdvanceTimeBased(activeEx, now)
                        }
                    }
                    val bucket = elapsedNowSec / 5
                    if (bucket != clockAnchors.lastSavedElapsedBucket) {
                        clockAnchors.lastSavedElapsedBucket = bucket
                        latestSaveDraft(latestBuildDraft())
                    }
                }
                delay(100L)
            }
        }

        sessionScope.launch {
            ActiveWorkoutNotificationBus.actions.collect { action ->
                if (sessionEnded) return@collect
                val ex = sessionExercises.getOrElse(currentIndex) { return@collect }
                when (action) {
                    ActiveWorkoutNotificationAction.TogglePause -> latestSetPausedState(!isPaused)
                    ActiveWorkoutNotificationAction.CompleteSet -> {
                        if (ex.trackingMode != ExerciseTrackingMode.SetsReps || isPaused || setsRestActive) return@collect
                        val doneSets = completedSetsByExercise[ex.id] ?: emptySet()
                        val nextSetNum = (1..ex.sets).firstOrNull { it !in doneSets } ?: return@collect
                        latestHandleSetsRepsToggle(currentIndex, nextSetNum, true)
                    }
                    ActiveWorkoutNotificationAction.Add15Sec -> {
                        if (setsRestActive) {
                            latestAddSetsRestSeconds(15)
                        } else if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
                            latestAddTimeBasedSeconds(ex, 15)
                        }
                    }
                    ActiveWorkoutNotificationAction.SkipRest -> {
                        if (setsRestActive) {
                            latestClearSetsRest(true)
                        } else if (ex.trackingMode == ExerciseTrackingMode.TimeBased && getTimerPhase(ex) == TimerPhase.Rest) {
                            val round = getCurrentRound(ex)
                            currentRoundByExercise[ex.id] = round + 1
                            timerPhaseByExercise[ex.id] = TimerPhase.Work
                            val workSec = ex.workSeconds.coerceAtLeast(1)
                            latestResetTimeBasedAnchor(ex, workSec, workSec, true)
                        }
                    }
                }
            }
        }

        onDispose {
            sessionScope.cancel()
            ActiveWorkoutNotificationController.cancel(appContext)
        }
    }

    // Persist draft on discrete state changes in the foreground.
    LaunchedEffect(
        currentIndex,
        isPaused,
        completedSetsByExercise.values.sumOf { it.size },
        setsRestActive,
        sessionEnded,
    ) {
        if (!sessionEnded) {
            onSaveDraft(buildDraft())
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && !sessionEnded) {
                onSaveDraft(buildDraft())
            } else if (event == Lifecycle.Event.ON_RESUME && !sessionEnded) {
                latestSyncNotification(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler { activeSheet = ActiveWorkoutSheet.EndSession }

    val completedSetsNow = currentCompletedSetsCount()
    val liveCalories = estimateCalories(completedSetsNow, elapsedSeconds)
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.05f
    clockAnchors.isDarkTheme = isDarkTheme
    LaunchedEffect(isDarkTheme) {
        if (!sessionEnded) {
            syncLiveNotificationNow()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("active_workout_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isLandscape = isLandscapeTwoPane(maxWidth, maxHeight)
            val bodyFigureHeight = if (maxHeight < 680.dp) 156.dp else 196.dp
            val muscleMapHeight = (maxHeight - 482.dp).coerceIn(
                if (maxHeight < 680.dp) 188.dp else 236.dp,
                368.dp,
            )

            val activeDef = remember(currentExercise.exerciseId, exerciseLookup) {
                exerciseLookup(currentExercise.exerciseId)
            }
            val activeActivations = remember(activeDef, muscles) {
                if (activeDef != null) {
                    ZyqonMuscleCatalog.activationsForExercise(activeDef)
                } else {
                    ZyqonMuscleCatalog.activationsFromMuscleNames(muscles)
                }
            }
            val activePose = remember(activeDef, muscles) {
                val targetList = activeDef?.primaryMuscles?.ifEmpty { activeDef.muscles } ?: muscles
                ZyqonMuscleCatalog.preferredPoseForMuscles(targetList)
            }
            val androidContext = LocalContext.current
            val bodyGeometry = remember(androidContext, athleteGender) {
                runCatching { ZyqonBodyGeometryLoader.load(androidContext, athleteGender) }.getOrNull()
            }
            val mapFocusZoom = remember(bodyGeometry, activePose, activeActivations, bodyVisualStyle) {
                if (bodyVisualStyle == BodyVisualStyle.MuscleMap) {
                    computeBodyMapFocusZoom(bodyGeometry, activePose, activeActivations)
                } else {
                    BodyMapFocusZoom()
                }
            }
            var isMapZoomedIn by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(currentExercise.id, is3DVisible) {
                if (!is3DVisible) {
                    isMapZoomedIn = true
                }
            }
            val zoomAnimSpec = if (reducedMotion) {
                tween<Float>(1)
            } else {
                spring(dampingRatio = 0.94f, stiffness = 115f)
            }
            val animatedMapScale by animateFloatAsState(
                targetValue = if (!is3DVisible && isMapZoomedIn) mapFocusZoom.scale else 1f,
                animationSpec = zoomAnimSpec,
                label = "activeMapZoomScale",
            )
            val animatedMapCenterY by animateFloatAsState(
                targetValue = if (!is3DVisible && isMapZoomedIn && mapFocusZoom.isZoomable) {
                    mapFocusZoom.centerNormY
                } else {
                    0.5f
                },
                animationSpec = zoomAnimSpec,
                label = "activeMapZoomCenterY",
            )
            val allTimed = sessionExercises.isNotEmpty() &&
                sessionExercises.all { it.trackingMode == ExerciseTrackingMode.TimeBased }
            val unit = if (allTimed) "rnds" else "sets"
            val supersetLabels = remember(sessionExercises.toList()) { computeSupersetLabels(sessionExercises) }

            val queueRow: @Composable (Modifier) -> Unit = { rowModifier ->
                LazyRow(
                    state = queueListState,
                    modifier = rowModifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = if (isLandscape) FrostedSpacing.sm else FrostedSpacing.pageGutter,
                        vertical = FrostedSpacing.xxs,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md, Alignment.CenterHorizontally),
                ) {
                    itemsIndexed(sessionExercises, key = { _, ex -> ex.id }) { index, ex ->
                        val isCurrent = index == currentIndex
                        val isDone = completedExercises[ex.id] == true
                        val resolvedIconKey = exerciseLookup(ex.exerciseId)?.iconKey ?: ex.iconKey
                        ExerciseQueueCircle(
                            index = index,
                            exercise = ex.copy(iconKey = resolvedIconKey),
                            isCurrent = isCurrent,
                            isCompleted = isDone,
                            supersetLabel = supersetLabels[ex.id],
                            onClick = {
                                if (index != currentIndex) {
                                    isDeckFocused = false
                                    clearSetsRest(notify = false)
                                    currentIndex = index
                                    clockAnchors.phaseExerciseId = null
                                    syncLiveNotificationNow()
                                }
                            },
                        )
                    }
                }
            }

            val deckCard: @Composable (Modifier, PaddingValues, Boolean) -> Unit = { cardModifier, cardPadding, compact ->
                FrostedQuietCard(
                    modifier = cardModifier.fillMaxSize(),
                    contentPadding = cardPadding,
                ) {
                    val currentPhase = getTimerPhase(currentExercise)
                    AnimatedContent(
                        targetState = Triple(
                            "${currentExercise.id}:${currentExercise.exerciseId}",
                            currentExercise.trackingMode,
                            if (currentExercise.trackingMode == ExerciseTrackingMode.TimeBased) currentPhase else TimerPhase.Work,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        transitionSpec = {
                            val duration = if (reducedMotion) 1 else 180
                            fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
                        },
                        label = "activeDeckContent",
                    ) { (_, mode, phase) ->
                        if (mode == ExerciseTrackingMode.TimeBased) {
                            val isRest = phase == TimerPhase.Rest
                            val round = getCurrentRound(currentExercise)
                            val remaining = getPhaseRemaining(currentExercise)
                            val total = getPhaseTotal(currentExercise)
                            val currentFormCues = remember(currentExercise.exerciseId) {
                                exerciseLookup(currentExercise.exerciseId)?.formCues
                                    ?.map { it.trim() }
                                    ?.filter { it.isNotBlank() }
                                    .orEmpty()
                            }
                            IntervalTimerDeckContent(
                                exercise = currentExercise,
                                formCue = currentFormCues.firstOrNull(),
                                exerciseNote = exerciseNotes[currentExercise.exerciseId].orEmpty(),
                                onEditNote = {
                                    activeSheet = ActiveWorkoutSheet.EditNote(
                                        exerciseId = currentExercise.exerciseId,
                                        exerciseName = currentExercise.name,
                                    )
                                },
                                isRest = isRest,
                                isPaused = isPaused,
                                remainingSeconds = remaining,
                                totalSeconds = total.coerceAtLeast(1),
                                currentRound = round,
                                compactVertical = compact,
                                onSwapExercise = if (exerciseLibrary.isNotEmpty()) {
                                    { activeSheet = ActiveWorkoutSheet.SwapExercise(currentIndex) }
                                } else {
                                    null
                                },
                                onSelectRound = { selectedRound ->
                                    completedExercises[currentExercise.id] = false
                                    currentRoundByExercise[currentExercise.id] =
                                        selectedRound.coerceIn(1, currentExercise.rounds.coerceAtLeast(1))
                                    timerPhaseByExercise[currentExercise.id] = TimerPhase.Work
                                    val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                    resetTimeBasedAnchor(currentExercise, workSec, workSec, notify = true)
                                },
                                onAdd15Sec = {
                                    addTimeBasedSeconds(currentExercise, 15)
                                },
                                onTogglePause = { setPausedState(!isPaused) },
                                onSkip = {
                                    if (isRest) {
                                        currentRoundByExercise[currentExercise.id] = round + 1
                                        timerPhaseByExercise[currentExercise.id] = TimerPhase.Work
                                        val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                        resetTimeBasedAnchor(currentExercise, workSec, workSec, notify = true)
                                    } else if (round < currentExercise.rounds) {
                                        if (currentExercise.restSeconds > 0) {
                                            timerPhaseByExercise[currentExercise.id] = TimerPhase.Rest
                                            resetTimeBasedAnchor(currentExercise, currentExercise.restSeconds, currentExercise.restSeconds, notify = true)
                                        } else {
                                            currentRoundByExercise[currentExercise.id] = round + 1
                                            val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                            resetTimeBasedAnchor(currentExercise, workSec, workSec, notify = true)
                                        }
                                    } else {
                                        advanceToNextExerciseOrFinish()
                                    }
                                },
                            )
                        } else {
                            val doneSets = completedSetsByExercise[currentExercise.id] ?: emptySet()
                            val overloadSuggestion = remember(
                                currentExercise.id,
                                currentExercise.exerciseId,
                                currentExercise.sets,
                                currentExercise.reps,
                                lastExerciseSessions,
                                exercisePbs,
                                weightStepKg,
                                useMetricUnits,
                                trainingFocus,
                                onboardingGoals,
                                experienceLevel,
                            ) {
                                computeProgressiveOverload(
                                    last = lastExerciseSessions[currentExercise.exerciseId],
                                    pb = exercisePbs[currentExercise.exerciseId],
                                    planned = currentExercise,
                                    weightStepKg = weightStepKg,
                                    useMetricUnits = useMetricUnits,
                                    trainingFocus = trainingFocus,
                                    onboardingGoals = onboardingGoals,
                                    experienceLevel = experienceLevel,
                                )
                            }
                            val pendingSetNums = (1..currentExercise.sets).filter { it !in doneSets }
                            val isOverloadApplied = overloadSuggestion != null &&
                                pendingSetNums.isNotEmpty() &&
                                pendingSetNums.all { setNum ->
                                    val curW = setWeightsByKey[currentExercise.id to setNum] ?: currentExercise.weightKg
                                    val curR = setRepsByKey[currentExercise.id to setNum] ?: currentExercise.reps
                                    kotlin.math.abs(curW - overloadSuggestion.suggestedWeightKg) < 0.05 &&
                                        curR == overloadSuggestion.suggestedReps
                                }
                            val currentFormCues = remember(currentExercise.exerciseId) {
                                exerciseLookup(currentExercise.exerciseId)?.formCues
                                    ?.map { it.trim() }
                                    ?.filter { it.isNotBlank() }
                                    .orEmpty()
                            }
                            val coldStartWeightKg = remember(
                                currentExercise.exerciseId,
                                lastExerciseSessions,
                                exercisePbs,
                                bodyWeightKg,
                                athleteGender,
                                experienceLevel,
                                weightStepKg,
                                useMetricUnits,
                            ) {
                                if (overloadSuggestion != null ||
                                    lastExerciseSessions[currentExercise.exerciseId] != null ||
                                    exercisePbs[currentExercise.exerciseId] != null
                                ) {
                                    null
                                } else {
                                    exerciseLookup(currentExercise.exerciseId)?.let { def ->
                                        estimateColdStartWeightKg(
                                            def = def,
                                            bodyWeightKg = bodyWeightKg,
                                            gender = athleteGender,
                                            experienceLevel = experienceLevel,
                                            exercisePbs = exercisePbs,
                                            exerciseLookup = exerciseLookup,
                                            weightStepKg = weightStepKg,
                                            useMetricUnits = useMetricUnits,
                                        )
                                    }
                                }
                            }
                            val isLastIncompleteExercise = sessionExercises.indices.none {
                                it != currentIndex && completedExercises[sessionExercises[it].id] != true
                            }
                            val isColdStartApplied = coldStartWeightKg != null &&
                                pendingSetNums.isNotEmpty() &&
                                pendingSetNums.all { setNum ->
                                    val curW = setWeightsByKey[currentExercise.id to setNum] ?: currentExercise.weightKg
                                    kotlin.math.abs(curW - coldStartWeightKg) < 0.05
                                }
                            val hasWeightedPendingSets = sessionExercises.any { ex ->
                                ex.trackingMode == ExerciseTrackingMode.SetsReps &&
                                    (1..ex.sets).any { setNum ->
                                        setNum !in completedSetsByExercise[ex.id].orEmpty() &&
                                            (setWeightsByKey[ex.id to setNum] ?: ex.weightKg) > 0.0
                                    }
                            }
                            val activeDeloadBanner = fatigueAssessment?.takeIf {
                                it.needsDeload && !deloadDismissed && !deloadApplied
                            }
                            val currentEquipment = remember(currentExercise.exerciseId) {
                                exerciseLookup(currentExercise.exerciseId)?.equipment
                            }
                            val firstSetWeight = setWeightsByKey[currentExercise.id to 1] ?: currentExercise.weightKg
                            val firstSetReps = setRepsByKey[currentExercise.id to 1] ?: currentExercise.reps
                            val warmUpSets = remember(
                                currentExercise.exerciseId,
                                firstSetWeight,
                                firstSetReps,
                                weightStepKg,
                                useMetricUnits,
                                currentEquipment,
                            ) {
                                computeWarmUpSets(
                                    workingWeightKg = firstSetWeight,
                                    workingReps = firstSetReps,
                                    weightStepKg = weightStepKg,
                                    useMetricUnits = useMetricUnits,
                                    equipment = currentEquipment,
                                )
                            }
                            val completedWarmUps = completedWarmUpsByExercise[currentExercise.id].orEmpty()
                            val warmUpExpanded = warmUpExpandedByExercise[currentExercise.id] ?: false
                            val supersetStatusLabel = remember(
                                sessionExercises.toList(),
                                currentIndex,
                                completedSetsByExercise.toMap(),
                                supersetLabels,
                                autoStartRestTimer,
                            ) {
                                val ssTag = supersetLabels[currentExercise.id] ?: return@remember null
                                val group = supersetGroupIndicesAt(sessionExercises, currentIndex)
                                val nextPartner = group.firstOrNull { idx ->
                                    idx > currentIndex && (completedSetsByExercise[sessionExercises[idx].id]?.size ?: 0) < sessionExercises[idx].sets
                                }
                                val remainingAfterThisSet = group.sumOf { idx ->
                                    val ex = sessionExercises[idx]
                                    val done = completedSetsByExercise[ex.id]?.size ?: 0
                                    val pending = (ex.sets - done).coerceAtLeast(0)
                                    if (idx == currentIndex) (pending - 1).coerceAtLeast(0) else pending
                                }
                                when {
                                    nextPartner != null -> "Superset $ssTag · Next: ${sessionExercises[nextPartner].name} (no rest)"
                                    remainingAfterThisSet == 0 -> "Superset $ssTag · Final set"
                                    autoStartRestTimer && currentExercise.restSeconds > 0 -> "Superset $ssTag · Rest after set"
                                    else -> "Superset $ssTag"
                                }
                            }
                            SetsAndRepsDeckContent(
                                exercise = currentExercise,
                                formCues = currentFormCues,
                                onOpenFormCues = if (currentFormCues.isNotEmpty()) {
                                    { activeSheet = ActiveWorkoutSheet.FormCues(currentExercise.name, currentFormCues) }
                                } else {
                                    null
                                },
                                isDeckFocused = isDeckFocused && !isLandscape,
                                reducedMotion = reducedMotion,
                                supersetStatusLabel = supersetStatusLabel,
                                exerciseNote = exerciseNotes[currentExercise.exerciseId].orEmpty(),
                                onEditNote = {
                                    activeSheet = ActiveWorkoutSheet.EditNote(
                                        exerciseId = currentExercise.exerciseId,
                                        exerciseName = currentExercise.name,
                                    )
                                },
                                warmUpSets = warmUpSets,
                                warmUpExpanded = warmUpExpanded,
                                completedWarmUps = completedWarmUps,
                                onToggleWarmUpExpanded = {
                                    warmUpExpandedByExercise[currentExercise.id] = !warmUpExpanded
                                },
                                onToggleWarmUpSet = { warmUpIndex ->
                                    val checking = warmUpIndex !in completedWarmUps
                                    cuePlayer.playSetChecked(
                                        checked = checking,
                                        hapticsEnabled = hapticFeedback,
                                    )
                                    completedWarmUpsByExercise[currentExercise.id] = if (checking) {
                                        completedWarmUps + warmUpIndex
                                    } else {
                                        completedWarmUps - warmUpIndex
                                    }
                                },
                                isLastExercise = isLastIncompleteExercise,
                                completedSets = doneSets,
                                overloadSuggestion = if (activeDeloadBanner != null) null else overloadSuggestion,
                                isOverloadApplied = isOverloadApplied,
                                onApplyOverload = { suggestion ->
                                    (1..currentExercise.sets).forEach { setNum ->
                                        if (setNum !in doneSets) {
                                            setWeightsByKey[currentExercise.id to setNum] = suggestion.suggestedWeightKg
                                            setRepsByKey[currentExercise.id to setNum] = suggestion.suggestedReps
                                        }
                                    }
                                    syncLiveNotificationNow()
                                },
                                deloadAssessment = activeDeloadBanner,
                                deloadActionLabel = if (hasWeightedPendingSets) "Lighten −10%" else "Ease reps −15%",
                                onApplyDeload = { assessment ->
                                    val step = if (useMetricUnits) weightStepKg.coerceIn(0.5, 10.0) else (5.0 / 2.2046226)
                                    sessionExercises.forEach { ex ->
                                        if (ex.trackingMode == ExerciseTrackingMode.SetsReps) {
                                            val exDone = completedSetsByExercise[ex.id].orEmpty()
                                            (1..ex.sets).forEach { setNum ->
                                                if (setNum !in exDone) {
                                                    val w = setWeightsByKey[ex.id to setNum] ?: ex.weightKg
                                                    if (w > 0.0) {
                                                        val floored = kotlin.math.floor(w * assessment.recommendedLoadScale / step) * step
                                                        val scaled = floored.coerceAtLeast(minOf(step, w))
                                                        setWeightsByKey[ex.id to setNum] = (scaled * 10.0).roundToInt() / 10.0
                                                    } else {
                                                        val r = setRepsByKey[ex.id to setNum] ?: ex.reps
                                                        setRepsByKey[ex.id to setNum] = (r * 0.85).roundToInt().coerceAtLeast(3)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    deloadApplied = true
                                    syncLiveNotificationNow()
                                },
                                onDismissDeload = { deloadDismissed = true },
                                coldStartWeightKg = if (activeDeloadBanner != null || isColdStartApplied) null else coldStartWeightKg,
                                onApplyColdStartWeight = { suggestedKg ->
                                    (1..currentExercise.sets).forEach { setNum ->
                                        if (setNum !in doneSets) {
                                            setWeightsByKey[currentExercise.id to setNum] = suggestedKg
                                        }
                                    }
                                    syncLiveNotificationNow()
                                },
                                onSwapExercise = if (exerciseLibrary.isNotEmpty()) {
                                    { activeSheet = ActiveWorkoutSheet.SwapExercise(currentIndex) }
                                } else {
                                    null
                                },
                                weightForSet = { setNum ->
                                    setWeightsByKey[currentExercise.id to setNum] ?: currentExercise.weightKg
                                },
                                repsForSet = { setNum ->
                                    setRepsByKey[currentExercise.id to setNum] ?: currentExercise.reps
                                },
                                useMetricUnits = useMetricUnits,
                                setsRestActive = setsRestActive,
                                restRemainingSec = setsRestRemainingSec,
                                onDismissRest = {
                                    clearSetsRest(notify = true)
                                },
                                onAddRest15Sec = {
                                    addSetsRestSeconds(15)
                                },
                                onEditSet = { setNum ->
                                    activeSheet = ActiveWorkoutSheet.EditSet(currentExercise.id, setNum)
                                },
                                onToggleSet = { setNumber ->
                                    handleSetsRepsToggle(
                                        exerciseIndex = currentIndex,
                                        setNumber = setNumber,
                                    )
                                },
                                onLockedSetTap = {
                                    if (hapticFeedback) haptics.perform(FrostedHapticType.Reject)
                                },
                                onAddExtraSet = {
                                    if (currentExercise.sets < 12) {
                                        if (hapticFeedback) {
                                            haptics.perform(FrostedHapticType.StepperTick)
                                        }
                                        val prevSet = currentExercise.sets.coerceAtLeast(1)
                                        val newSetNum = currentExercise.sets + 1
                                        val prevWeight = setWeightsByKey[currentExercise.id to prevSet] ?: currentExercise.weightKg
                                        val prevReps = setRepsByKey[currentExercise.id to prevSet] ?: currentExercise.reps
                                        setWeightsByKey[currentExercise.id to newSetNum] = prevWeight
                                        setRepsByKey[currentExercise.id to newSetNum] = prevReps
                                        sessionExercises[currentIndex] = currentExercise.copy(sets = newSetNum)
                                        completedExercises[currentExercise.id] = false
                                        syncLiveNotificationNow()
                                    } else if (hapticFeedback) {
                                        haptics.perform(FrostedHapticType.Reject)
                                    }
                                },
                                onNextExercise = { advanceToNextExerciseOrFinish() },
                            )
                        }
                    }
                }
            }

    val isRestingNow = setsRestActive ||
        (currentExercise.trackingMode == ExerciseTrackingMode.TimeBased && getTimerPhase(currentExercise) == TimerPhase.Rest)
    val is3DPlaying = is3DVisible && !isPaused && !isRestingNow && activeSheet == null && !reducedMotion && (!isDeckFocused || isLandscape)
    val topStatusLabel = when {
        isPaused -> "Paused · ${formatClock(elapsedSeconds)}"
        setsRestActive -> "Rest · ${formatClock(setsRestRemainingSec)}"
        currentExercise.trackingMode == ExerciseTrackingMode.TimeBased -> {
            val phaseLabel = if (getTimerPhase(currentExercise) == TimerPhase.Rest) "Rest" else "Round ${getCurrentRound(currentExercise)} of ${currentExercise.rounds.coerceAtLeast(1)}"
            "$phaseLabel · ${formatClock(elapsedSeconds)}"
        }
        else -> {
            val doneForCurrent = completedSetsByExercise[currentExercise.id].orEmpty()
            val currentSetDisplay = (1..currentExercise.sets).firstOrNull { it !in doneForCurrent }
                ?: currentExercise.sets.coerceAtLeast(1)
            "Set $currentSetDisplay of ${currentExercise.sets.coerceAtLeast(1)} · ${formatClock(elapsedSeconds)}"
        }
    }

            if (isLandscape) {
                val landMuscleMapHeight = (maxHeight - FrostedSpacing.xl).coerceIn(210.dp, 368.dp)
                val landFigureHeight = (maxHeight - FrostedSpacing.xxl).coerceIn(170.dp, 260.dp)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = FrostedSpacing.md,
                            vertical = FrostedSpacing.xs,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    // LEFT PANE: Pinned Body Map / 3D Form + Top Controls + Bottom Telemetry Pills
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .let { base -> if (is3DVisible) base else base.physicsBounceOverscroll() },
                        contentAlignment = Alignment.Center,
                    ) {
                        val currentForm3D = activeForm3D
                        if (show3DForm && currentForm3D != null) {
                            ZyqonForm3DViewer(
                                spec = currentForm3D,
                                isPlaying = is3DPlaying,
                                contentDescriptionText = "${currentExercise.name} 3D form guide",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 56.dp, bottom = 52.dp)
                                    .testTag("active_workout_3d_viewer"),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 48.dp, bottom = 44.dp)
                                    .clipToBounds()
                                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                    .drawWithContent {
                                        drawContent()
                                        val fadeFraction = ((animatedMapScale - 1f) / 0.14f).coerceIn(0f, 1f)
                                        if (fadeFraction > 0.01f) {
                                            val edgeAlpha = 1f - fadeFraction
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    0.0f to Color.Black.copy(alpha = edgeAlpha),
                                                    0.14f to Color.Black,
                                                    0.86f to Color.Black,
                                                    1.0f to Color.Black.copy(alpha = edgeAlpha),
                                                ),
                                                blendMode = BlendMode.DstIn,
                                            )
                                        }
                                    }
                                    .let { base ->
                                        if (mapFocusZoom.isZoomable) {
                                            base.clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClickLabel = if (isMapZoomedIn) {
                                                    "Zoom out to full body"
                                                } else {
                                                    "Zoom in to highlighted muscles"
                                                },
                                            ) {
                                                isMapZoomedIn = !isMapZoomedIn
                                            }
                                        } else {
                                            base
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                ZyqonBodyVisual(
                                    gender = athleteGender,
                                    visualStyle = bodyVisualStyle,
                                    pose = activePose,
                                    activations = activeActivations,
                                    accessibleSummary = "${currentExercise.name} form guide",
                                    figureHeight = landFigureHeight,
                                    muscleMapHeight = landMuscleMapHeight,
                                    interactive = false,
                                    modifier = Modifier.graphicsLayer {
                                        val s = animatedMapScale
                                        scaleX = s
                                        scaleY = s
                                        val maxShift = ((s - 1f) * 0.5f * size.height).coerceAtLeast(0f)
                                        val desiredShift = (0.5f - animatedMapCenterY) * size.height * s
                                        translationY = desiredShift.coerceIn(-maxShift, maxShift)
                                    },
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.Close,
                                    contentDescription = "End workout",
                                    onClick = { activeSheet = ActiveWorkoutSheet.EndSession },
                                    modifier = Modifier.testTag("active_workout_close_button"),
                                )

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ActiveSessionTopPill(
                                        label = topStatusLabel,
                                        isPaused = isPaused,
                                        isResting = isRestingNow,
                                    )
                                }

                                ZyqonCircleIconButton(
                                    icon = if (isPaused) ZyqonIcons.Play else ZyqonIcons.Pause,
                                    contentDescription = if (isPaused) "Resume workout" else "Pause workout",
                                    highlighted = isPaused,
                                    onClick = { setPausedState(!isPaused) },
                                    modifier = Modifier.testTag("active_workout_pause_button"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = FrostedSpacing.xs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HeroTelemetryPill(
                                calories = liveCalories,
                                completedCount = completedSetsNow,
                                totalCount = totalPlannedSets,
                                unit = unit,
                            )

                            if (activeForm3D != null) {
                                SideModeToggle(
                                    is3D = is3DVisible,
                                    onToggle = { show3DForm = !show3DForm },
                                    modifier = Modifier.testTag("active_workout_3d_toggle"),
                                )
                            }
                        }
                    }

                    // RIGHT PANE: Exercise Queue Circles + Active Deck Card
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        queueRow(Modifier)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            deckCard(
                                Modifier,
                                PaddingValues(
                                    start = FrostedSpacing.lg,
                                    top = FrostedSpacing.md,
                                    end = FrostedSpacing.lg,
                                    bottom = 0.dp,
                                ),
                                true,
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .physicsBounceOverscroll()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(bottom = FrostedSpacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val isCompactFloor3D = is3DVisible &&
                        activeForm3D.propPlacement.propType == ScenePropType.NONE &&
                        isFloorBodyweightExercise(activeForm3D.id)
                    val expandedHeroStageHeight = if (isCompactFloor3D) {
                        (muscleMapHeight + 4.dp).coerceAtLeast(228.dp)
                    } else {
                        muscleMapHeight + 88.dp
                    }
                    val targetHeroStageHeight = if (isDeckFocused) 116.dp else expandedHeroStageHeight
                    val deckHeightAnimSpec = if (reducedMotion) {
                        tween<androidx.compose.ui.unit.Dp>(1)
                    } else {
                        spring(dampingRatio = 0.78f, stiffness = 280f)
                    }
                    val deckFloatAnimSpec = if (reducedMotion) {
                        tween<Float>(1)
                    } else {
                        spring(dampingRatio = 0.78f, stiffness = 280f)
                    }
                    val heroStageHeight by animateDpAsState(
                        targetValue = targetHeroStageHeight,
                        animationSpec = deckHeightAnimSpec,
                        label = "activeHeroStageHeight",
                    )
                    val heroVisualAlpha by animateFloatAsState(
                        targetValue = if (isDeckFocused) 0f else 1f,
                        animationSpec = deckFloatAnimSpec,
                        label = "activeHeroVisualAlpha",
                    )
                    val heroVisualScale by animateFloatAsState(
                        targetValue = if (isDeckFocused) 0.88f else 1f,
                        animationSpec = deckFloatAnimSpec,
                        label = "activeHeroVisualScale",
                    )

                    // TOP HALF: Fixed Controls overlaid cleanly on Body Visual
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = FrostedSpacing.pageGutter,
                                end = FrostedSpacing.pageGutter,
                                top = FrostedSpacing.sm,
                            )
                            .height(heroStageHeight)
                            .let { base ->
                                if (isDeckFocused) {
                                    base.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClickLabel = "Show body visual",
                                    ) {
                                        isDeckFocused = false
                                    }
                                } else {
                                    base
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val currentForm3D = activeForm3D
                        if (show3DForm && currentForm3D != null) {
                            ZyqonForm3DViewer(
                                spec = currentForm3D,
                                isPlaying = is3DPlaying,
                                contentDescriptionText = "${currentExercise.name} 3D form guide",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 44.dp, bottom = 44.dp)
                                    .graphicsLayer {
                                        alpha = heroVisualAlpha
                                        scaleX = heroVisualScale
                                        scaleY = heroVisualScale
                                    }
                                    .testTag("active_workout_3d_viewer"),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 44.dp, bottom = 44.dp)
                                    .clipToBounds()
                                    .graphicsLayer {
                                        alpha = heroVisualAlpha
                                        scaleX = heroVisualScale
                                        scaleY = heroVisualScale
                                        compositingStrategy = CompositingStrategy.Offscreen
                                    }
                                    .drawWithContent {
                                        drawContent()
                                        val fadeFraction = ((animatedMapScale - 1f) / 0.14f).coerceIn(0f, 1f)
                                        if (fadeFraction > 0.01f) {
                                            val edgeAlpha = 1f - fadeFraction
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    0.0f to Color.Black.copy(alpha = edgeAlpha),
                                                    0.14f to Color.Black,
                                                    0.86f to Color.Black,
                                                    1.0f to Color.Black.copy(alpha = edgeAlpha),
                                                ),
                                                blendMode = BlendMode.DstIn,
                                            )
                                        }
                                    }
                                    .let { base ->
                                        if (mapFocusZoom.isZoomable) {
                                            base.clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClickLabel = if (isMapZoomedIn) {
                                                    "Zoom out to full body"
                                                } else {
                                                    "Zoom in to highlighted muscles"
                                                },
                                            ) {
                                                isMapZoomedIn = !isMapZoomedIn
                                            }
                                        } else {
                                            base
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                ZyqonBodyVisual(
                                    gender = athleteGender,
                                    visualStyle = bodyVisualStyle,
                                    pose = activePose,
                                    activations = activeActivations,
                                    accessibleSummary = "${currentExercise.name} form guide",
                                    figureHeight = bodyFigureHeight,
                                    muscleMapHeight = muscleMapHeight,
                                    interactive = false,
                                    modifier = Modifier.graphicsLayer {
                                        val s = animatedMapScale
                                        scaleX = s
                                        scaleY = s
                                        val maxShift = ((s - 1f) * 0.5f * size.height).coerceAtLeast(0f)
                                        val desiredShift = (0.5f - animatedMapCenterY) * size.height * s
                                        translationY = desiredShift.coerceIn(-maxShift, maxShift)
                                    },
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.Close,
                                    contentDescription = "End workout",
                                    onClick = { activeSheet = ActiveWorkoutSheet.EndSession },
                                    modifier = Modifier.testTag("active_workout_close_button"),
                                )

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ActiveSessionTopPill(
                                        label = topStatusLabel,
                                        isPaused = isPaused,
                                        isResting = isRestingNow,
                                    )
                                }

                                ZyqonCircleIconButton(
                                    icon = if (isPaused) ZyqonIcons.Play else ZyqonIcons.Pause,
                                    contentDescription = if (isPaused) "Resume workout" else "Pause workout",
                                    highlighted = isPaused,
                                    onClick = { setPausedState(!isPaused) },
                                    modifier = Modifier.testTag("active_workout_pause_button"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = FrostedSpacing.xs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HeroTelemetryPill(
                                calories = liveCalories,
                                completedCount = completedSetsNow,
                                totalCount = totalPlannedSets,
                                unit = unit,
                            )

                            if (activeForm3D != null) {
                                SideModeToggle(
                                    is3D = is3DVisible,
                                    onToggle = { show3DForm = !show3DForm },
                                    modifier = Modifier.testTag("active_workout_3d_toggle"),
                                )
                            }
                        }
                    }

                    // MIDDLE: Fixed Horizontally Scrollable Exercise Progression Circles
                    queueRow(Modifier.padding(vertical = FrostedSpacing.xs))

                    // BOTTOM QUIET SHEET CARD: Fills Remaining Height, Scrollable Deck + Pinned Footer
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = FrostedSpacing.pageGutter)
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val anyPressed = event.changes.any { it.pressed }
                                        if (anyPressed) {
                                            if (!isDeckPointerDown) isDeckPointerDown = true
                                            isDeckFocused = true
                                            deckTouchNonce++
                                        } else if (isDeckPointerDown) {
                                            isDeckPointerDown = false
                                            deckTouchNonce++
                                        }
                                    }
                                }
                            },
                    ) {
                        deckCard(
                            Modifier,
                            PaddingValues(
                                start = FrostedSpacing.pageGutter,
                                top = FrostedSpacing.pageGutter,
                                end = FrostedSpacing.pageGutter,
                                bottom = 0.dp,
                            ),
                            false,
                        )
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
            ActiveWorkoutSheet.EndSession -> {
                val allTimed = sessionExercises.isNotEmpty() &&
                    sessionExercises.all { it.trackingMode == ExerciseTrackingMode.TimeBased }
                val anyTimed = sessionExercises.any { it.trackingMode == ExerciseTrackingMode.TimeBased }
                val loggedUnit = when {
                    allTimed -> if (completedSetsNow == 1) "round" else "rounds"
                    anyTimed -> "sets & rounds"
                    else -> if (completedSetsNow == 1) "set" else "sets"
                }
                ZyqonSheetContainer(
                    title = "End Workout?",
                    subtitle = if (completedSetsNow == 0) {
                        "You haven't completed any $loggedUnit yet."
                    } else {
                        "You've logged ${formatClock(elapsedSeconds)} and $completedSetsNow $loggedUnit so far."
                    },
                ) {
                    if (completedSetsNow > 0) {
                        ZyqonPrimaryActionButton(
                            text = "Finish & Save Session",
                            onClick = {
                                sessionEnded = true
                                activeSheet = null
                                onComplete(buildSummary(), buildPerformances())
                            },
                            modifier = Modifier.testTag("end_workout_save_button"),
                        )
                    }
                    ZyqonSecondaryPillButton(
                        text = "Resume Workout",
                        onClick = { activeSheet = null },
                    )
                    Spacer(modifier = Modifier.height(FrostedSpacing.sm))
                    ZyqonPrimaryActionButton(
                        text = "Discard Session",
                        destructive = true,
                        onClick = {
                            sessionEnded = true
                            activeSheet = null
                            onDiscard()
                        },
                        modifier = Modifier.testTag("end_workout_discard_button"),
                    )
                }
            }

            is ActiveWorkoutSheet.EditSet -> {
                val targetEx = sessionExercises.firstOrNull { it.id == sheet.plannedId } ?: currentExercise
                val key = sheet.plannedId to sheet.setNumber
                val resolvedWeightStep = if (useMetricUnits) {
                    weightStepKg
                } else {
                    val lbStep = when {
                        weightStepKg <= 1.5 -> 2.5
                        weightStepKg <= 3.5 -> 5.0
                        else -> 10.0
                    }
                    lbStep / 2.20462
                }
                var draftWeight by remember(key) {
                    mutableDoubleStateOf(setWeightsByKey[key] ?: targetEx.weightKg)
                }
                var draftReps by remember(key) {
                    mutableIntStateOf(setRepsByKey[key] ?: targetEx.reps)
                }
                ZyqonSheetContainer(
                    title = "Edit Set ${sheet.setNumber}",
                    subtitle = targetEx.name,
                    primaryActionText = "Save set",
                    onPrimaryAction = {
                        setWeightsByKey[key] = ((draftWeight * 10.0).roundToInt() / 10.0).coerceAtLeast(0.0)
                        setRepsByKey[key] = draftReps.coerceIn(1, 100)
                        activeSheet = null
                        syncLiveNotificationNow()
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Weight",
                        subtitle = if (draftWeight <= 0.0) "Bodyweight" else null,
                        valueText = if (draftWeight <= 0.0) "BW" else formatWeight(draftWeight, useMetricUnits),
                        canDecrement = draftWeight > 0.0,
                        canIncrement = draftWeight < 300.0,
                        onDecrement = { draftWeight = (draftWeight - resolvedWeightStep).coerceAtLeast(0.0) },
                        onIncrement = { draftWeight = (draftWeight + resolvedWeightStep).coerceAtMost(300.0) },
                        allowDecimal = true,
                        directInputText = if (draftWeight <= 0.0) "0" else if (useMetricUnits) {
                            "%.1f".format(draftWeight).trimEnd('0').trimEnd('.')
                        } else {
                            (draftWeight * 2.20462).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toDoubleOrNull()?.let { parsed ->
                                val kg = if (useMetricUnits) parsed else parsed / 2.20462
                                draftWeight = kg.coerceIn(0.0, 300.0)
                            }
                        },
                    )
                    ZyqonStepperRow(
                        label = "Reps",
                        valueText = "$draftReps",
                        canDecrement = draftReps > 1,
                        canIncrement = draftReps < 100,
                        onDecrement = { if (draftReps > 1) draftReps-- },
                        onIncrement = { if (draftReps < 100) draftReps++ },
                        directInputText = draftReps.toString(),
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { r -> draftReps = r.coerceIn(1, 100) }
                        },
                    )
                    val targetEquipment = remember(targetEx.exerciseId) {
                        exerciseLookup(targetEx.exerciseId)?.equipment
                    }
                    if (isBarbellLikeEquipment(targetEquipment) && draftWeight > 0.0) {
                        var selectedBarDisplay by remember(key, useMetricUnits, targetEquipment) {
                            mutableDoubleStateOf(defaultBarWeightDisplay(targetEquipment, useMetricUnits))
                        }
                        val barOptions = remember(useMetricUnits) { barWeightOptionsDisplay(useMetricUnits) }
                        val breakdown = remember(draftWeight, selectedBarDisplay, useMetricUnits) {
                            computeBarbellPlatesPerSide(draftWeight, selectedBarDisplay, useMetricUnits)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                .padding(FrostedSpacing.md)
                                .testTag("edit_set_plate_calculator"),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            ) {
                                Text(
                                    text = "Plates per side",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                                ) {
                                    barOptions.forEach { barOption ->
                                        val isSelected = kotlin.math.abs(selectedBarDisplay - barOption) < 0.01
                                        var barFocused by remember { mutableStateOf(false) }
                                        val barFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                                        Box(
                                            modifier = Modifier
                                                .widthIn(min = FrostedSize.minimumTouchTarget)
                                                .heightIn(min = FrostedSize.minimumTouchTarget)
                                                .clip(CircleShape)
                                                .onFocusChanged { barFocused = it.isFocused }
                                                .drawBehind {
                                                    if (barFocused) drawRect(barFocusColor)
                                                }
                                                .jellyClick(
                                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                                    role = Role.RadioButton,
                                                    haptic = FrostedHapticType.Tap,
                                                    onClick = { selectedBarDisplay = barOption },
                                                )
                                                .semantics {
                                                    selected = isSelected
                                                    contentDescription = "${formatPlateWeight(barOption)} ${breakdown.unitLabel} bar"
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
                                                        },
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "${formatPlateWeight(barOption)} ${breakdown.unitLabel}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontFeatureSettings = "tnum",
                                                    ),
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            when {
                                breakdown.isBelowBar -> {
                                    Text(
                                        text = "Weight is below the ${formatPlateWeight(breakdown.barWeightDisplay)} ${breakdown.unitLabel} bar.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                breakdown.platesPerSide.isEmpty() && breakdown.remainderDisplay >= 0.25 -> {
                                    Text(
                                        text = "Empty ${formatPlateWeight(breakdown.barWeightDisplay)} ${breakdown.unitLabel} bar · Loads to ${formatPlateWeight(breakdown.exactAchievedDisplay)} ${breakdown.unitLabel} total",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                breakdown.isBarOnly -> {
                                    Text(
                                        text = "Empty ${formatPlateWeight(breakdown.barWeightDisplay)} ${breakdown.unitLabel} bar (no plates).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                else -> {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    ) {
                                        breakdown.platesPerSide.forEach { plate ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "${formatPlateWeight(plate)} ${breakdown.unitLabel}",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontFeatureSettings = "tnum",
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                    if (breakdown.remainderDisplay >= 0.25) {
                                        Text(
                                            text = "Loads to ${formatPlateWeight(breakdown.exactAchievedDisplay)} ${breakdown.unitLabel} total",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is ActiveWorkoutSheet.SwapExercise -> {
                val target = sessionExercises.getOrNull(sheet.index)
                if (target == null) {
                    activeSheet = null
                    return@FrostedModalSheet
                }
                val existingIds = sessionExercises.map { it.exerciseId }.toSet()
                val alternatives = remember(
                    target.exerciseId,
                    existingIds,
                    exerciseLibrary,
                    gymAccessMode,
                    ownedEquipment,
                    experienceLevel,
                ) {
                    suggestExerciseSwaps(
                        current = target,
                        existingExerciseIds = existingIds,
                        library = exerciseLibrary,
                        gymAccess = gymAccessMode,
                        ownedEquipment = ownedEquipment,
                        experienceLevel = experienceLevel,
                        limit = 5,
                    )
                }
                ZyqonSheetContainer(
                    title = "Swap ${target.name}",
                    subtitle = "Equipment-compatible alternatives for the same muscles",
                ) {
                    if (alternatives.isEmpty()) {
                        Text(
                            text = "No matching replacements found for your equipment profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                            alternatives.forEach { cand ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = FrostedSize.minimumTouchTarget)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                        .jellyClick(
                                            role = Role.Button,
                                            haptic = FrostedHapticType.Confirm,
                                            onClick = {
                                                val suggestedStart = lastExerciseSessions[cand.id]?.weightKg
                                                    ?: estimateColdStartWeightKg(
                                                        def = cand,
                                                        bodyWeightKg = bodyWeightKg,
                                                        gender = athleteGender,
                                                        experienceLevel = experienceLevel,
                                                        exercisePbs = exercisePbs,
                                                        exerciseLookup = exerciseLookup,
                                                        weightStepKg = weightStepKg,
                                                        useMetricUnits = useMetricUnits,
                                                    )
                                                    ?: cand.defaultWeightKg
                                                val replaced = target.copy(
                                                    exerciseId = cand.id,
                                                    name = cand.name,
                                                    weightKg = suggestedStart,
                                                    iconKey = cand.iconKey,
                                                    supersetGroupId = if (target.trackingMode == ExerciseTrackingMode.SetsReps) {
                                                        target.supersetGroupId
                                                    } else {
                                                        null
                                                    },
                                                )
                                                sessionExercises[sheet.index] = replaced
                                                val staleKeys = setWeightsByKey.keys.filter { it.first == target.id }
                                                staleKeys.forEach { setWeightsByKey.remove(it) }
                                                val staleRepKeys = setRepsByKey.keys.filter { it.first == target.id }
                                                staleRepKeys.forEach { setRepsByKey.remove(it) }
                                                completedSetsByExercise.remove(target.id)
                                                warmUpExpandedByExercise.remove(target.id)
                                                completedWarmUpsByExercise.remove(target.id)
                                                completedExercises.remove(target.id)
                                                timerPhaseByExercise.remove(target.id)
                                                currentRoundByExercise.remove(target.id)
                                                phaseRemainingByExercise.remove(target.id)
                                                phaseTotalByExercise.remove(target.id)
                                                clearSetsRest(notify = false)
                                                clockAnchors.phaseExerciseId = null
                                                activeSheet = null
                                                syncLiveNotificationNow()
                                            },
                                        )
                                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                                        .testTag("active_swap_option_${cand.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cand.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = listOf(
                                                cand.equipment.ifBlank { "Bodyweight" },
                                                cand.primaryMuscles.ifEmpty { cand.muscles.take(2) }.joinToString(", "),
                                            ).filter { it.isNotBlank() }.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = ZyqonIcons.SwapHoriz,
                                        contentDescription = "Swap to ${cand.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is ActiveWorkoutSheet.EditNote -> ZyqonExerciseNoteSheetContent(
                exerciseName = sheet.exerciseName,
                initialNote = exerciseNotes[sheet.exerciseId].orEmpty(),
                onSave = { updated ->
                    onUpdateExerciseNote(sheet.exerciseId, updated)
                    activeSheet = null
                },
                onClear = {
                    onUpdateExerciseNote(sheet.exerciseId, "")
                    activeSheet = null
                },
            )

            is ActiveWorkoutSheet.FormCues -> ZyqonSheetContainer(
                title = sheet.exerciseName,
                subtitle = "Form cues",
                primaryActionText = "Got it",
                onPrimaryAction = { activeSheet = null },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    sheet.cues.forEachIndexed { idx, cue ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
}

@Composable
private fun ExerciseQueueCircle(
    index: Int,
    exercise: PlannedExercise,
    isCurrent: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    supersetLabel: String? = null,
) {
    val fill by animateColorAsState(
        targetValue = when {
            isCurrent -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "queueFill",
    )
    val ringColor by animateColorAsState(
        targetValue = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = ZyqonMotion.colorSpring(),
        label = "queueRing",
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            isCurrent -> MaterialTheme.colorScheme.onPrimary
            isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "queueTint",
    )
    val statusLabel = buildString {
        append(
            when {
                isCurrent -> "${exercise.name} (Current)"
                isCompleted -> "${exercise.name} (Completed)"
                else -> exercise.name
            },
        )
        if (supersetLabel != null) {
            append(", Superset $supersetLabel")
        }
    }

    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)

    Box(
        modifier = Modifier
            .size(56.dp)
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawCircle(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = if (isCurrent) FrostedHapticType.None else FrostedHapticType.Selection,
                onClick = onClick,
            )
            .semantics {
                contentDescription = statusLabel
                selected = isCurrent
            }
            .testTag("active_exercise_queue_$index"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .border(width = 2.dp, color = ringColor, shape = CircleShape)
                .padding(FrostedSpacing.xxs)
                .clip(CircleShape)
                .background(fill, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyqonIcons.iconForKey(exercise.iconKey),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }

        if (isCompleted && !isCurrent) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(10.dp),
                )
            }
        } else if (supersetLabel != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isCurrent) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
                    )
                    .border(
                        width = 1.dp,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = supersetLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun SetsAndRepsDeckContent(
    exercise: PlannedExercise,
    formCues: List<String> = emptyList(),
    onOpenFormCues: (() -> Unit)? = null,
    isDeckFocused: Boolean = false,
    reducedMotion: Boolean = false,
    isLastExercise: Boolean,
    completedSets: Set<Int>,
    overloadSuggestion: ProgressiveOverloadSuggestion?,
    isOverloadApplied: Boolean,
    onApplyOverload: (ProgressiveOverloadSuggestion) -> Unit,
    weightForSet: (Int) -> Double,
    repsForSet: (Int) -> Int,
    useMetricUnits: Boolean,
    setsRestActive: Boolean,
    restRemainingSec: Int,
    onDismissRest: () -> Unit,
    onAddRest15Sec: () -> Unit,
    onEditSet: (Int) -> Unit,
    onToggleSet: (Int) -> Unit,
    onLockedSetTap: () -> Unit = {},
    onAddExtraSet: () -> Unit,
    onNextExercise: () -> Unit,
    exerciseNote: String = "",
    onEditNote: () -> Unit = {},
    supersetStatusLabel: String? = null,
    warmUpSets: List<WarmUpSetPrescription> = emptyList(),
    warmUpExpanded: Boolean = false,
    completedWarmUps: Set<Int> = emptySet(),
    onToggleWarmUpExpanded: () -> Unit = {},
    onToggleWarmUpSet: (Int) -> Unit = {},
    deloadAssessment: FatigueAssessment? = null,
    deloadActionLabel: String = "Lighten −10%",
    onApplyDeload: (FatigueAssessment) -> Unit = {},
    onDismissDeload: () -> Unit = {},
    coldStartWeightKg: Double? = null,
    onApplyColdStartWeight: (Double) -> Unit = {},
    onSwapExercise: (() -> Unit)? = null,
) {
    val firstPendingSet = (1..exercise.sets).firstOrNull { it !in completedSets }
    val allSetsDone = completedSets.size >= exercise.sets
    val setListScrollState = rememberScrollState()
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    val setRowBounds = remember(exercise.id) { mutableStateMapOf<Int, Pair<Int, Int>>() }

    LaunchedEffect(exercise.id, firstPendingSet, isDeckFocused) {
        if (exercise.sets <= 1) return@LaunchedEffect
        val targetSet = firstPendingSet
        if (targetSet == null || targetSet <= 1) {
            if (targetSet == 1 && !setListScrollState.isScrollInProgress && setListScrollState.value > 0) {
                setListScrollState.animateScrollTo(
                    0,
                    if (reducedMotion) snap() else spring(dampingRatio = 0.86f, stiffness = 360f),
                )
            }
            return@LaunchedEffect
        }
        if (isDeckFocused) delay(180L)
        if (viewportHeightPx <= 0 || targetSet !in setRowBounds) {
            withFrameNanos { }
        }
        val bounds = setRowBounds[targetSet] ?: return@LaunchedEffect
        if (viewportHeightPx <= 0 || setListScrollState.isScrollInProgress) return@LaunchedEffect
        val targetOffset = computeCenteredSetScrollOffset(
            rowTopPx = bounds.first,
            rowHeightPx = bounds.second,
            viewportHeightPx = viewportHeightPx,
            maxScrollPx = setListScrollState.maxValue,
        )
        setListScrollState.animateScrollTo(
            targetOffset,
            if (reducedMotion) snap() else spring(dampingRatio = 0.86f, stiffness = 360f),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("active_sets_reps_deck"),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .let { base ->
                        if (onOpenFormCues != null && formCues.isNotEmpty()) {
                            base
                                .clip(RoundedCornerShape(12.dp))
                                .jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Tap,
                                    onClick = onOpenFormCues,
                                )
                                .semantics {
                                    contentDescription = "${exercise.name}. View form cues"
                                }
                                .testTag("active_open_form_cues_button")
                        } else {
                            base
                        }
                    },
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
            ) {
                if (!supersetStatusLabel.isNullOrBlank()) {
                    Text(
                        text = supersetStatusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                            .padding(horizontal = FrostedSpacing.xs, vertical = 3.dp)
                            .testTag("active_superset_badge"),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (onOpenFormCues != null && formCues.isNotEmpty()) {
                        Icon(
                            imageVector = ZyqonIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            ZyqonCircleIconButton(
                icon = ZyqonIcons.Edit,
                contentDescription = if (exerciseNote.isBlank()) "Add exercise note" else "Edit exercise note",
                highlighted = exerciseNote.isNotBlank(),
                onClick = onEditNote,
                modifier = Modifier.testTag("active_edit_note_button"),
            )
            if (onSwapExercise != null) {
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.SwapHoriz,
                    contentDescription = "Swap exercise",
                    onClick = onSwapExercise,
                    modifier = Modifier.testTag("active_swap_exercise_button"),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { viewportHeightPx = it.height }
                .let { base -> if (reducedMotion) base else base.physicsBounceOverscroll() }
                .verticalScroll(setListScrollState),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            if (exerciseNote.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCompact,
                            role = Role.Button,
                            haptic = FrostedHapticType.Tap,
                            onClick = onEditNote,
                        )
                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                        .clearAndSetSemantics { contentDescription = "Edit exercise note: $exerciseNote" }
                        .testTag("active_exercise_note_banner"),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = exerciseNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (deloadAssessment != null && !allSetsDone) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                        .testTag("active_deload_banner"),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = deloadAssessment.headline,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = deloadAssessment.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        ZyqonCircleIconButton(
                            icon = ZyqonIcons.Close,
                            contentDescription = "Dismiss deload suggestion",
                            onClick = onDismissDeload,
                        )
                    }
                    ZyqonCompactActionPill(
                        label = deloadActionLabel,
                        icon = ZyqonIcons.Tune,
                        onClick = { onApplyDeload(deloadAssessment) },
                        modifier = Modifier.testTag("active_deload_apply_button"),
                    )
                }
            } else if (coldStartWeightKg != null && !allSetsDone) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                        .testTag("active_cold_start_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New lift",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Suggested start: ${formatWeight(coldStartWeightKg, useMetricUnits)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    ZyqonCompactActionPill(
                        label = "Use",
                        icon = ZyqonIcons.Check,
                        onClick = { onApplyColdStartWeight(coldStartWeightKg) },
                        modifier = Modifier.testTag("active_cold_start_apply_button"),
                    )
                }
            }

            if (overloadSuggestion != null && !allSetsDone) {
                if (isOverloadApplied) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                            .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp)
                            .testTag("active_overload_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = ZyqonIcons.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${overloadSuggestion.targetSummary} · Applied",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                            .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                            .testTag("active_overload_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = overloadSuggestion.lastSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = overloadSuggestion.targetSummary,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = FrostedSize.minimumTouchTarget)
                                .clip(CircleShape)
                                .jellyClick(
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Confirm,
                                    onClick = { onApplyOverload(overloadSuggestion) },
                                )
                                .testTag("active_overload_apply_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Use target",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
            if (warmUpSets.isNotEmpty()) {
                val validWarmUpDone = warmUpSets.count { it.index in completedWarmUps }
                val warmUpLabel = when {
                    warmUpExpanded -> "Hide warm-up ($validWarmUpDone/${warmUpSets.size})"
                    validWarmUpDone > 0 -> "Warm-up sets ($validWarmUpDone/${warmUpSets.size})"
                    else -> "Add warm-up sets (${warmUpSets.size})"
                }
                var toggleFocused by remember { mutableStateOf(false) }
                val toggleFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = FrostedSize.minimumTouchTarget)
                            .clip(CircleShape)
                            .onFocusChanged { toggleFocused = it.isFocused }
                            .drawBehind {
                                if (toggleFocused) drawRect(toggleFocusColor)
                            }
                            .jellyClick(
                                scaleDownTo = ZyqonMotion.PressScaleCompact,
                                role = Role.Button,
                                haptic = FrostedHapticType.Tap,
                                onClick = onToggleWarmUpExpanded,
                            )
                            .testTag("active_warmup_toggle_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = warmUpLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp),
                        )
                    }
                }
                if (warmUpExpanded) {
                    warmUpSets.forEach { wSet ->
                        val wDone = wSet.index in completedWarmUps
                        val wWeightLabel = if (wSet.weightKg > 0.0) {
                            formatWeight(wSet.weightKg, useMetricUnits)
                        } else {
                            "BW"
                        }
                        val wRepsLabel = "${wSet.reps}x"
                        val wPillAlpha = if (wDone) 0.55f else 0.85f
                        val wCheckBg by animateColorAsState(
                            targetValue = if (wDone) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            },
                            animationSpec = ZyqonMotion.colorSpring(),
                            label = "warmUpCheckBg_${wSet.index}",
                        )
                        val wCheckTint by animateColorAsState(
                            targetValue = if (wDone) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = ZyqonMotion.colorSpring(),
                            label = "warmUpCheckTint_${wSet.index}",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = FrostedSpacing.xs, vertical = FrostedSpacing.xxs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                        ) {
                            Box(
                                modifier = Modifier.widthIn(min = 24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "W${wSet.index}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .alpha(wPillAlpha)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = wWeightLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .alpha(wPillAlpha)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = wRepsLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            var warmUpCheckFocused by remember { mutableStateOf(false) }
                            val warmUpCheckFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                            Box(
                                modifier = Modifier
                                    .size(FrostedSize.minimumTouchTarget)
                                    .clip(CircleShape)
                                    .onFocusChanged { warmUpCheckFocused = it.isFocused }
                                    .drawBehind {
                                        if (warmUpCheckFocused) drawCircle(warmUpCheckFocusColor)
                                    }
                                    .jellyClick(
                                        scaleDownTo = ZyqonMotion.PressScaleCircle,
                                        role = Role.Checkbox,
                                        haptic = FrostedHapticType.None,
                                        onClick = { onToggleWarmUpSet(wSet.index) },
                                    )
                                    .semantics {
                                        contentDescription = if (wDone) {
                                            "Undo warm-up set ${wSet.index}"
                                        } else {
                                            "Complete warm-up set ${wSet.index}"
                                        }
                                        selected = wDone
                                    }
                                    .testTag("active_warmup_check_${wSet.index}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(wCheckBg, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = ZyqonIcons.Check,
                                        contentDescription = null,
                                        tint = wCheckTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            for (setNum in 1..exercise.sets) {
                val done = setNum in completedSets
                val isCurrentPending = !done && setNum == firstPendingSet
                val canToggleThisSet = canToggleWorkoutSet(setNum, exercise.sets, completedSets)
                val isLockedFutureSet = !done && !canToggleThisSet
                val setWeight = weightForSet(setNum)
                val setReps = repsForSet(setNum)
                val weightLabel = if (setWeight > 0.0) {
                    formatWeight(setWeight, useMetricUnits)
                } else {
                    "BW"
                }
                val repsLabel = "${setReps}x"
                val rowShape = RoundedCornerShape(22.dp)
                val pillAlpha = if (done) 0.62f else 1f
                val rowBg by animateColorAsState(
                    targetValue = if (isCurrentPending) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.045f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = ZyqonMotion.colorSpring(),
                    label = "setRowBg_$setNum",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            setRowBounds[setNum] = coords.positionInParent().y.roundToInt() to coords.size.height
                        }
                        .clip(rowShape)
                        .background(rowBg, rowShape)
                        .padding(horizontal = FrostedSpacing.xs, vertical = FrostedSpacing.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier.widthIn(min = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = setNum.toString(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isCurrentPending) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isCurrentPending) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(FrostedSize.minimumTouchTarget)
                            .alpha(pillAlpha)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
                            .jellyClick(
                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                role = Role.Button,
                                onClick = { onEditSet(setNum) },
                            )
                            .semantics { contentDescription = "Edit set $setNum weight $weightLabel" }
                            .padding(horizontal = FrostedSpacing.sm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = weightLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isCurrentPending) FontWeight.SemiBold else FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(FrostedSize.minimumTouchTarget)
                            .alpha(pillAlpha)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
                            .jellyClick(
                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                role = Role.Button,
                                onClick = { onEditSet(setNum) },
                            )
                            .semantics { contentDescription = "Edit set $setNum reps $repsLabel" }
                            .padding(horizontal = FrostedSpacing.sm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = repsLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isCurrentPending) FontWeight.SemiBold else FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    val checkBg by animateColorAsState(
                        targetValue = when {
                            done -> MaterialTheme.colorScheme.primary
                            isCurrentPending -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                        },
                        animationSpec = ZyqonMotion.colorSpring(),
                        label = "setCheckBg_$setNum",
                    )
                    val checkTint by animateColorAsState(
                        targetValue = when {
                            done -> MaterialTheme.colorScheme.onPrimary
                            isCurrentPending -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ZyqonMotion.colorSpring(),
                        label = "setCheckTint_$setNum",
                    )

                    Box(
                        modifier = Modifier
                            .size(FrostedSize.minimumTouchTarget)
                            .alpha(if (isLockedFutureSet) 0.30f else if (done && !canToggleThisSet) 0.70f else 1f)
                            .let { base ->
                                if (canToggleThisSet) {
                                    base.jellyClick(
                                        scaleDownTo = ZyqonMotion.PressScaleCircle,
                                        role = Role.Checkbox,
                                        haptic = FrostedHapticType.None,
                                        onClick = { onToggleSet(setNum) },
                                    )
                                } else {
                                    base.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Checkbox,
                                        onClick = onLockedSetTap,
                                    )
                                }
                            }
                            .semantics {
                                stateDescription = when {
                                    done -> "Completed"
                                    isLockedFutureSet -> "Complete set ${firstPendingSet ?: 1} first"
                                    else -> "Ready to complete"
                                }
                                contentDescription = when {
                                    done && canToggleThisSet -> "Undo set $setNum"
                                    done -> "Set $setNum completed"
                                    isLockedFutureSet -> "Set $setNum locked until previous sets are done"
                                    else -> "Complete set $setNum"
                                }
                                selected = done
                            }
                            .testTag("active_set_check_$setNum"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(checkBg, CircleShape)
                                .let { base ->
                                    if (isCurrentPending) {
                                        base.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        base
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = ZyqonIcons.Check,
                                contentDescription = null,
                                tint = checkTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (exercise.sets < 12) {
                ZyqonSecondaryPillButton(
                    text = "Add Set",
                    leadingIcon = ZyqonIcons.Add,
                    haptic = FrostedHapticType.None,
                    onClick = onAddExtraSet,
                    modifier = Modifier
                        .padding(top = FrostedSpacing.xs)
                        .testTag("active_add_set_button"),
                )
            }
        }

        // Pinned Primary Bottom Action Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = FrostedSpacing.xs, bottom = FrostedSpacing.md),
        ) {
            when {
                setsRestActive -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ZyqonPrimaryActionButton(
                            text = "Skip rest · ${formatClock(restRemainingSec)}",
                            leadingIcon = ZyqonIcons.SkipNext,
                            onClick = onDismissRest,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("active_sets_rest_skip_pill"),
                        )
                        Box(
                            modifier = Modifier
                                .height(FrostedSize.primaryActionHeight)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                .jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Tap,
                                    onClick = onAddRest15Sec,
                                )
                                .padding(horizontal = FrostedSpacing.lg)
                                .testTag("active_sets_rest_plus15_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "+15s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
                firstPendingSet != null -> {
                    ZyqonPrimaryActionButton(
                        text = "Complete Set $firstPendingSet",
                        leadingIcon = ZyqonIcons.Check,
                        onClick = { onToggleSet(firstPendingSet) },
                        modifier = Modifier.testTag("active_complete_current_set_button"),
                    )
                }
                else -> {
                    ZyqonPrimaryActionButton(
                        text = if (isLastExercise) "Finish Workout" else "Next Exercise",
                        leadingIcon = ZyqonIcons.SkipNext,
                        onClick = onNextExercise,
                        modifier = Modifier.testTag("active_next_exercise_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun IntervalTimerDeckContent(
    exercise: PlannedExercise,
    formCue: String?,
    isRest: Boolean,
    isPaused: Boolean,
    remainingSeconds: Int,
    totalSeconds: Int,
    currentRound: Int,
    onSelectRound: (Int) -> Unit,
    onAdd15Sec: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    compactVertical: Boolean = false,
    exerciseNote: String = "",
    onEditNote: () -> Unit = {},
    onSwapExercise: (() -> Unit)? = null,
) {
    val totalRounds = exercise.rounds.coerceAtLeast(1)
    val workSec = exercise.workSeconds.coerceAtLeast(1)
    val restSec = exercise.restSeconds.coerceAtLeast(0)
    val nextRound = (currentRound + 1).coerceAtMost(totalRounds)
    val highlightedRound = if (isRest) nextRound else currentRound

    val progress by animateFloatAsState(
        targetValue = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f),
        label = "intervalProgress",
    )

    val phasePillBg by animateColorAsState(
        targetValue = if (isRest) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "phasePillBg",
    )
    val phasePillColor by animateColorAsState(
        targetValue = if (isRest) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "phasePillColor",
    )

    val subtitle = if (isRest) "${exercise.name} · Recovery" else exercise.name
    val intervalSummary = if (restSec > 0) {
        "${formatDurationCompact(workSec)} work · ${formatRestSeconds(restSec)} rest"
    } else {
        "${formatDurationCompact(workSec)} work"
    }
    val upNextLabel = when {
        isRest -> "Next: Round $nextRound (${formatDurationCompact(workSec)})"
        currentRound < totalRounds && restSec > 0 -> "Next: ${formatRestSeconds(restSec)} rest"
        currentRound < totalRounds -> "Next: Round $nextRound"
        else -> "Final round"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .physicsBounceOverscroll()
            .verticalScroll(rememberScrollState())
            .padding(bottom = if (compactVertical) FrostedSpacing.sm else FrostedSpacing.pageGutter)
            .testTag(if (isRest) "active_rest_deck" else "active_interval_deck"),
        verticalArrangement = Arrangement.spacedBy(if (compactVertical) FrostedSpacing.sm else FrostedSpacing.lg),
    ) {
        // Header: Exercise Name + Form Cue + Phase Pill + Swap
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!formCue.isNullOrBlank() && !isRest) {
                    Text(
                        text = formCue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(phasePillBg, CircleShape)
                    .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xxs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isRest) "REST" else "WORK",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = phasePillColor,
                )
            }
            ZyqonCircleIconButton(
                icon = ZyqonIcons.Edit,
                contentDescription = if (exerciseNote.isBlank()) "Add exercise note" else "Edit exercise note",
                highlighted = exerciseNote.isNotBlank(),
                onClick = onEditNote,
                modifier = Modifier.testTag("active_edit_note_button"),
            )
            if (onSwapExercise != null) {
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.SwapHoriz,
                    contentDescription = "Swap exercise",
                    onClick = onSwapExercise,
                    modifier = Modifier.testTag("active_swap_exercise_button"),
                )
            }
        }

        if (exerciseNote.isNotBlank() && !isRest) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = FrostedSize.minimumTouchTarget)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                    .jellyClick(
                        scaleDownTo = ZyqonMotion.PressScaleCompact,
                        role = Role.Button,
                        haptic = FrostedHapticType.Tap,
                        onClick = onEditNote,
                    )
                    .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs)
                    .clearAndSetSemantics { contentDescription = "Edit exercise note: $exerciseNote" }
                    .testTag("active_exercise_note_banner"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = exerciseNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Center Countdown + Progress Track + Metadata Row
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compactVertical) FrostedSpacing.xs else FrostedSpacing.md),
        ) {
            FrostedNumberPopInText(
                value = formatClock(remainingSeconds),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                ) {
                    if (progress > 0.001f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    if (isRest) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.primary,
                                ),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = intervalSummary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = upNextLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Clickable Round Progress Pills
        val roundsScrollState = rememberScrollState()
        val scrollRounds = totalRounds > 4
        val roundPillStepPx = with(LocalDensity.current) { (72.dp + FrostedSpacing.sm).toPx() }
        LaunchedEffect(highlightedRound, scrollRounds) {
            if (scrollRounds) {
                roundsScrollState.animateScrollTo(
                    ((highlightedRound - 2).coerceAtLeast(0) * roundPillStepPx).toInt(),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (scrollRounds) Modifier.physicsBounceOverscroll(isHorizontal = true).horizontalScroll(roundsScrollState) else Modifier),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            for (r in 1..totalRounds) {
                val isDone = r < highlightedRound
                val isActive = r == highlightedRound
                val pillFill by animateColorAsState(
                    targetValue = when {
                        isDone -> MaterialTheme.colorScheme.primary
                        isActive -> MaterialTheme.colorScheme.surface
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    },
                    animationSpec = ZyqonMotion.colorSpring(),
                    label = "roundPillFill_$r",
                )
                val pillContentColor = when {
                    isDone -> MaterialTheme.colorScheme.onPrimary
                    isActive -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val roundDesc = when {
                    isDone -> "Round $r completed"
                    isActive && isRest -> "Round $r up next"
                    isActive -> "Round $r active"
                    else -> "Jump to round $r"
                }

                var roundFocused by remember { mutableStateOf(false) }
                val roundFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                Box(
                    modifier = Modifier
                        .then(if (scrollRounds) Modifier.width(72.dp) else Modifier.weight(1f))
                        .height(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .onFocusChanged { roundFocused = it.isFocused }
                        .drawBehind {
                            if (roundFocused) {
                                drawRect(roundFocusColor)
                            }
                        }
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                            role = Role.Button,
                            onClick = { onSelectRound(r) },
                        )
                        .semantics {
                            contentDescription = roundDesc
                            selected = isActive
                        }
                        .testTag("active_round_pill_$r"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(pillFill, CircleShape)
                            .then(
                                if (isActive) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                } else {
                                    Modifier
                                },
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = ZyqonIcons.Check,
                                contentDescription = null,
                                tint = pillContentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.widthIn(min = FrostedSpacing.xxs))
                        }
                        Text(
                            text = "R$r",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = pillContentColor,
                        )
                    }
                }
            }
        }

        // Timer Controls Row (+15s | Pause/Resume | Skip/Skip Rest)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ZyqonSecondaryPillButton(
                text = "+15s",
                onClick = onAdd15Sec,
                modifier = Modifier
                    .weight(1f)
                    .testTag("active_timer_plus15"),
            )
            ZyqonPrimaryActionButton(
                text = if (isPaused) "Resume" else "Pause",
                leadingIcon = if (isPaused) ZyqonIcons.Play else ZyqonIcons.Pause,
                buttonHeight = FrostedSize.minimumTouchTarget,
                onClick = onTogglePause,
                modifier = Modifier
                    .weight(1.55f)
                    .testTag("active_timer_toggle"),
            )
            ZyqonSecondaryPillButton(
                text = if (isRest) "Skip Rest" else "Skip",
                trailingIcon = ZyqonIcons.SkipNext,
                onClick = onSkip,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("active_timer_skip"),
            )
        }
    }
}

private fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val min = (safe % 3600) / 60
    val sec = safe % 60
    return if (hours > 0) {
        "$hours:${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}"
    } else {
        "${min.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}"
    }
}

@Composable
private fun ActiveSessionTopPill(
    label: String,
    isPaused: Boolean,
    isResting: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = when {
            isPaused -> MaterialTheme.colorScheme.primary
            isResting -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "activeTopPillBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isPaused) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "activeTopPillText",
    )
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isPaused) 0f else 0.08f),
                shape = CircleShape,
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HeroTelemetryPill(
    calories: Int,
    completedCount: Int,
    totalCount: Int,
    unit: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.68f))
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                shape = CircleShape,
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$calories estimated calories burned, $completedCount of $totalCount $unit completed"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Icon(
            imageVector = ZyqonIcons.Flame,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "$calories kcal",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            text = "·",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            imageVector = ZyqonIcons.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "$completedCount/$totalCount $unit",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun SideModeToggle(
    is3D: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCompact,
                role = Role.Button,
                onClick = onToggle,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = if (is3D) "Switch to body map" else "Switch to 3D form"
            },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.68f))
                .border(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                    shape = CircleShape,
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            Icon(
                imageVector = if (is3D) ZyqonIcons.BodyMap else ZyqonIcons.Cube3D,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (is3D) "Map" else "3D",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
