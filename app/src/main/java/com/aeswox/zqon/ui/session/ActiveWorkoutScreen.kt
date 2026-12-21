package com.aeswox.zqon.ui.session

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.data.inferWorkoutCategory
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBodyVisual
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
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
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private enum class TimerPhase {
    Work,
    Rest,
}

private sealed interface ActiveWorkoutSheet {
    data object EndSession : ActiveWorkoutSheet
    data class EditSet(val plannedId: String, val setNumber: Int) : ActiveWorkoutSheet
}

@OptIn(ExperimentalMaterial3Api::class)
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

    val currentExercise = sessionExercises.getOrElse(currentIndex) { sessionExercises.first() }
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
                if (completedExercises[ex.id] == true) {
                    ex.rounds.coerceAtLeast(1)
                } else {
                    ((currentRoundByExercise[ex.id] ?: 1) - 1).coerceAtLeast(0)
                }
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
                val roundsDone = if (completedExercises[ex.id] == true) {
                    ex.rounds
                } else {
                    ((currentRoundByExercise[ex.id] ?: 1) - 1).coerceAtLeast(0)
                }
                if (roundsDone <= 0) return@mapNotNull null
                LoggedExercisePerformance(
                    exerciseId = ex.exerciseId,
                    maxWeightKg = 0.0,
                    maxRepsOrSeconds = ex.workSeconds,
                    trackingMode = ExerciseTrackingMode.TimeBased,
                )
            } else {
                val doneSetNums = completedSetsByExercise[ex.id].orEmpty()
                if (doneSetNums.isEmpty()) return@mapNotNull null
                var bestWeight = 0.0
                var bestReps = 0
                doneSetNums.forEach { setNum ->
                    val w = setWeightsByKey[ex.id to setNum] ?: ex.weightKg
                    val r = setRepsByKey[ex.id to setNum] ?: ex.reps
                    if (w > bestWeight || (w == bestWeight && r > bestReps)) {
                        bestWeight = w
                        bestReps = r
                    }
                }
                LoggedExercisePerformance(
                    exerciseId = ex.exerciseId,
                    maxWeightKg = bestWeight,
                    maxRepsOrSeconds = bestReps,
                    trackingMode = ExerciseTrackingMode.SetsReps,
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
                if (completedExercises[ex.id] == true) ex.rounds.coerceAtLeast(1)
                else ((currentRoundByExercise[ex.id] ?: 1) - 1).coerceAtLeast(0)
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
    )

    fun advanceToNextExerciseOrFinish() {
        completedExercises[currentExercise.id] = true
        val next = sessionExercises.indices.firstOrNull { it > currentIndex && completedExercises[sessionExercises[it].id] != true }
            ?: sessionExercises.indices.firstOrNull { completedExercises[sessionExercises[it].id] != true }
        if (next != null) {
            if (hapticFeedback) {
                haptics.perform(FrostedHapticType.Confirm)
            }
            currentIndex = next
        } else {
            sessionEnded = true
            onComplete(buildSummary(), buildPerformances())
        }
    }

    fun advanceTimersBy(deltaSec: Int) {
        if (deltaSec <= 0 || sessionEnded) return
        elapsedSeconds += deltaSec

        val activeEx = sessionExercises.getOrElse(currentIndex) { return }
        if (activeEx.trackingMode == ExerciseTrackingMode.TimeBased) {
            var remainingDelta = deltaSec
            var playedTransition = false
            while (remainingDelta > 0 && !sessionEnded) {
                val rem = getPhaseRemaining(activeEx)
                if (rem > remainingDelta) {
                    phaseRemainingByExercise[activeEx.id] = rem - remainingDelta
                    remainingDelta = 0
                } else {
                    remainingDelta -= rem
                    val phase = getTimerPhase(activeEx)
                    val round = getCurrentRound(activeEx)
                    if (phase == TimerPhase.Work) {
                        if (round < activeEx.rounds) {
                            if (activeEx.restSeconds > 0) {
                                if (!playedTransition) {
                                    cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = true, hapticsEnabled = hapticFeedback)
                                    playedTransition = true
                                }
                                timerPhaseByExercise[activeEx.id] = TimerPhase.Rest
                                phaseTotalByExercise[activeEx.id] = activeEx.restSeconds
                                phaseRemainingByExercise[activeEx.id] = activeEx.restSeconds
                            } else {
                                if (!playedTransition) {
                                    cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                                    playedTransition = true
                                }
                                currentRoundByExercise[activeEx.id] = round + 1
                                val workSec = activeEx.workSeconds.coerceAtLeast(1)
                                phaseTotalByExercise[activeEx.id] = workSec
                                phaseRemainingByExercise[activeEx.id] = workSec
                            }
                        } else {
                            if (!playedTransition) {
                                cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                            }
                            advanceToNextExerciseOrFinish()
                            break
                        }
                    } else {
                        if (!playedTransition) {
                            cuePlayer.playIntervalTransition(intervalAudioCues, isRestPhase = false, hapticsEnabled = hapticFeedback)
                            playedTransition = true
                        }
                        currentRoundByExercise[activeEx.id] = round + 1
                        timerPhaseByExercise[activeEx.id] = TimerPhase.Work
                        val workSec = activeEx.workSeconds.coerceAtLeast(1)
                        phaseTotalByExercise[activeEx.id] = workSec
                        phaseRemainingByExercise[activeEx.id] = workSec
                    }
                }
            }
        } else if (setsRestActive) {
            if (setsRestRemainingSec > deltaSec) {
                setsRestRemainingSec -= deltaSec
            } else {
                cuePlayer.playRestComplete(restTimerSound, hapticsEnabled = hapticFeedback)
                setsRestActive = false
                setsRestRemainingSec = 0
            }
        }
    }

    // Wall-clock delta timer so rounds and elapsed time do not drift while locked or backgrounded
    LaunchedEffect(isPaused, currentIndex, setsRestActive, activeSheet, sessionEnded) {
        if (isPaused || activeSheet != null || sessionEnded) return@LaunchedEffect
        var lastTickMs = SystemClock.elapsedRealtime()
        while (!isPaused && activeSheet == null && !sessionEnded) {
            delay(250L)
            val nowMs = SystemClock.elapsedRealtime()
            val deltaSec = ((nowMs - lastTickMs) / 1000L).toInt()
            if (deltaSec > 0) {
                lastTickMs += deltaSec * 1000L
                advanceTimersBy(deltaSec)
            }
        }
    }

    // Persist draft periodically and on key state changes
    LaunchedEffect(
        currentIndex,
        isPaused,
        completedSetsByExercise.values.sumOf { it.size },
        setsRestActive,
        elapsedSeconds / 5,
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
            val allTimed = sessionExercises.isNotEmpty() &&
                sessionExercises.all { it.trackingMode == ExerciseTrackingMode.TimeBased }
            val unit = if (allTimed) "rnds" else "sets"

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
                            onClick = {
                                setsRestActive = false
                                setsRestRemainingSec = 0
                                currentIndex = index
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
                            currentExercise.id,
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
                            IntervalTimerDeckContent(
                                exercise = currentExercise,
                                isRest = isRest,
                                isPaused = isPaused,
                                remainingSeconds = remaining,
                                totalSeconds = total.coerceAtLeast(1),
                                currentRound = round,
                                compactVertical = compact,
                                onSelectRound = { selectedRound ->
                                    currentRoundByExercise[currentExercise.id] =
                                        selectedRound.coerceIn(1, currentExercise.rounds.coerceAtLeast(1))
                                    timerPhaseByExercise[currentExercise.id] = TimerPhase.Work
                                    val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                    phaseTotalByExercise[currentExercise.id] = workSec
                                    phaseRemainingByExercise[currentExercise.id] = workSec
                                },
                                onAdd15Sec = {
                                    val nextRem = remaining + 15
                                    phaseRemainingByExercise[currentExercise.id] = nextRem
                                    phaseTotalByExercise[currentExercise.id] = maxOf(total, nextRem)
                                },
                                onTogglePause = { isPaused = !isPaused },
                                onSkip = {
                                    if (isRest) {
                                        currentRoundByExercise[currentExercise.id] = round + 1
                                        timerPhaseByExercise[currentExercise.id] = TimerPhase.Work
                                        val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                        phaseTotalByExercise[currentExercise.id] = workSec
                                        phaseRemainingByExercise[currentExercise.id] = workSec
                                    } else if (round < currentExercise.rounds) {
                                        if (currentExercise.restSeconds > 0) {
                                            timerPhaseByExercise[currentExercise.id] = TimerPhase.Rest
                                            phaseTotalByExercise[currentExercise.id] = currentExercise.restSeconds
                                            phaseRemainingByExercise[currentExercise.id] = currentExercise.restSeconds
                                        } else {
                                            currentRoundByExercise[currentExercise.id] = round + 1
                                            val workSec = currentExercise.workSeconds.coerceAtLeast(1)
                                            phaseTotalByExercise[currentExercise.id] = workSec
                                            phaseRemainingByExercise[currentExercise.id] = workSec
                                        }
                                    } else {
                                        advanceToNextExerciseOrFinish()
                                    }
                                },
                            )
                        } else {
                            val doneSets = completedSetsByExercise[currentExercise.id] ?: emptySet()
                            SetsAndRepsDeckContent(
                                exercise = currentExercise,
                                completedSets = doneSets,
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
                                    setsRestActive = false
                                    setsRestRemainingSec = 0
                                },
                                onEditSet = { setNum ->
                                    activeSheet = ActiveWorkoutSheet.EditSet(currentExercise.id, setNum)
                                },
                                onToggleSet = { setNumber ->
                                    val checking = setNumber !in doneSets
                                    cuePlayer.playSetChecked(
                                        checked = checking,
                                        hapticsEnabled = hapticFeedback,
                                    )
                                    val updated = if (checking) {
                                        doneSets + setNumber
                                    } else {
                                        doneSets - setNumber
                                    }
                                    completedSetsByExercise[currentExercise.id] = updated
                                    if (updated.size >= currentExercise.sets) {
                                        setsRestActive = false
                                        setsRestRemainingSec = 0
                                        advanceToNextExerciseOrFinish()
                                    } else if (autoStartRestTimer && checking && currentExercise.restSeconds > 0) {
                                        setsRestActive = true
                                        setsRestRemainingSec = currentExercise.restSeconds
                                    } else if (updated.isEmpty()) {
                                        setsRestActive = false
                                        setsRestRemainingSec = 0
                                    }
                                },
                                onAddExtraSet = {
                                    if (currentExercise.sets < 12) {
                                        if (hapticFeedback) {
                                            haptics.perform(FrostedHapticType.StepperTick)
                                        }
                                        sessionExercises[currentIndex] = currentExercise.copy(sets = currentExercise.sets + 1)
                                        completedExercises[currentExercise.id] = false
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
                    // LEFT PANE: Pinned Body Map + Top Controls + Bottom Flank Metrics
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .physicsBounceOverscroll(),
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
                            interactive = bodyVisualStyle == BodyVisualStyle.MuscleMap,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ZyqonCircleIconButton(
                                icon = ZyqonIcons.Close,
                                contentDescription = "End workout",
                                onClick = { activeSheet = ActiveWorkoutSheet.EndSession },
                                modifier = Modifier.testTag("active_workout_close_button"),
                            )

                            ZyqonCircleIconButton(
                                icon = if (isPaused) ZyqonIcons.Play else ZyqonIcons.Pause,
                                contentDescription = if (isPaused) "Resume workout" else "Pause workout",
                                highlighted = isPaused,
                                onClick = { isPaused = !isPaused },
                                modifier = Modifier.testTag("active_workout_pause_button"),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = FrostedSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                        ) {
                            SideMetric(
                                icon = ZyqonIcons.Bolt,
                                value = formatClock(elapsedSeconds),
                                description = "Elapsed workout time ${formatClock(elapsedSeconds)}",
                            )
                            SideMetric(
                                icon = ZyqonIcons.Flame,
                                value = "$liveCalories kcal",
                                description = "$liveCalories estimated calories burned",
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = FrostedSpacing.sm),
                            horizontalAlignment = Alignment.End,
                        ) {
                            SideMetric(
                                icon = ZyqonIcons.CheckCircle,
                                value = "$completedSetsNow/$totalPlannedSets $unit",
                                description = "$completedSetsNow of $totalPlannedSets $unit completed",
                                alignEnd = true,
                            )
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
                    // TOP HALF: Fixed Controls overlaid cleanly on Body Visual
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = FrostedSpacing.pageGutter,
                                end = FrostedSpacing.pageGutter,
                                top = FrostedSpacing.sm,
                            ),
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
                            interactive = bodyVisualStyle == BodyVisualStyle.MuscleMap,
                            modifier = Modifier.padding(top = FrostedSpacing.pageGutter, bottom = FrostedSpacing.xs),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ZyqonCircleIconButton(
                                icon = ZyqonIcons.Close,
                                contentDescription = "End workout",
                                onClick = { activeSheet = ActiveWorkoutSheet.EndSession },
                                modifier = Modifier.testTag("active_workout_close_button"),
                            )

                            ZyqonCircleIconButton(
                                icon = if (isPaused) ZyqonIcons.Play else ZyqonIcons.Pause,
                                contentDescription = if (isPaused) "Resume workout" else "Pause workout",
                                highlighted = isPaused,
                                onClick = { isPaused = !isPaused },
                                modifier = Modifier.testTag("active_workout_pause_button"),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = FrostedSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                        ) {
                            SideMetric(
                                icon = ZyqonIcons.Bolt,
                                value = formatClock(elapsedSeconds),
                                description = "Elapsed workout time ${formatClock(elapsedSeconds)}",
                            )
                            SideMetric(
                                icon = ZyqonIcons.Flame,
                                value = "$liveCalories kcal",
                                description = "$liveCalories estimated calories burned",
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = FrostedSpacing.sm),
                            horizontalAlignment = Alignment.End,
                        ) {
                            SideMetric(
                                icon = ZyqonIcons.CheckCircle,
                                value = "$completedSetsNow/$totalPlannedSets $unit",
                                description = "$completedSetsNow of $totalPlannedSets $unit completed",
                                alignEnd = true,
                            )
                        }
                    }

                    // MIDDLE: Fixed Horizontally Scrollable Exercise Progression Circles
                    queueRow(Modifier.padding(vertical = FrostedSpacing.xs))

                    // BOTTOM QUIET SHEET CARD: Fills Remaining Height, Scrollable Deck + Pinned Footer
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = FrostedSpacing.pageGutter),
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
                    subtitle = "You've logged ${formatClock(elapsedSeconds)} and $completedSetsNow $loggedUnit so far.",
                ) {
                    ZyqonPrimaryActionButton(
                        text = "Finish & Save Session",
                        onClick = {
                            sessionEnded = true
                            activeSheet = null
                            onComplete(buildSummary(), buildPerformances())
                        },
                        modifier = Modifier.testTag("end_workout_save_button"),
                    )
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
    val statusLabel = when {
        isCurrent -> "${exercise.name} (Current)"
        isCompleted -> "${exercise.name} (Completed)"
        else -> exercise.name
    }

    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)

    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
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
        }
    }
}

@Composable
private fun SetsAndRepsDeckContent(
    exercise: PlannedExercise,
    completedSets: Set<Int>,
    weightForSet: (Int) -> Double,
    repsForSet: (Int) -> Int,
    useMetricUnits: Boolean,
    setsRestActive: Boolean,
    restRemainingSec: Int,
    onDismissRest: () -> Unit,
    onEditSet: (Int) -> Unit,
    onToggleSet: (Int) -> Unit,
    onAddExtraSet: () -> Unit,
    onNextExercise: () -> Unit,
) {
    val firstPendingSet = (1..exercise.sets).firstOrNull { it !in completedSets }
    val activeSetNum = firstPendingSet ?: exercise.sets
    val allSetsDone = completedSets.size >= exercise.sets

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("active_sets_reps_deck"),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = exercise.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (setsRestActive || allSetsDone) {
                Column(
                    modifier = Modifier.padding(start = FrostedSpacing.md),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    if (setsRestActive) {
                        ZyqonCompactActionPill(
                            label = "Rest ${formatClock(restRemainingSec)}",
                            icon = ZyqonIcons.SkipNext,
                            onClick = onDismissRest,
                            modifier = Modifier.testTag("active_sets_rest_skip_pill"),
                        )
                    } else {
                        ZyqonCompactActionPill(
                            label = "Next",
                            icon = ZyqonIcons.SkipNext,
                            onClick = onNextExercise,
                            modifier = Modifier.testTag("active_next_exercise_button"),
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .physicsBounceOverscroll()
                .verticalScroll(rememberScrollState())
                .padding(bottom = FrostedSpacing.pageGutter),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            for (setNum in 1..exercise.sets) {
                val done = setNum in completedSets
                val isCurrentPending = !done && setNum == firstPendingSet
                val setWeight = weightForSet(setNum)
                val setReps = repsForSet(setNum)
                val weightLabel = if (setWeight > 0.0) {
                    formatWeight(setWeight, useMetricUnits)
                } else {
                    "BW"
                }
                val repsLabel = "${setReps}x"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    Box(
                        modifier = Modifier.widthIn(min = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = setNum.toString(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isCurrentPending) FontWeight.Bold else FontWeight.Normal,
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
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    val checkBg by animateColorAsState(
                        targetValue = if (done) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                        },
                        animationSpec = ZyqonMotion.colorSpring(),
                        label = "setCheckBg_$setNum",
                    )
                    val checkTint by animateColorAsState(
                        targetValue = if (done) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ZyqonMotion.colorSpring(),
                        label = "setCheckTint_$setNum",
                    )

                    Box(
                        modifier = Modifier
                            .size(FrostedSize.minimumTouchTarget)
                            .jellyClick(
                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                role = Role.Checkbox,
                                haptic = FrostedHapticType.None,
                                onClick = { onToggleSet(setNum) },
                            )
                            .semantics {
                                contentDescription = if (done) "Undo set $setNum" else "Complete set $setNum"
                                selected = done
                            }
                            .testTag("active_set_check_$setNum"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(checkBg, CircleShape),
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
                    modifier = Modifier.testTag("active_add_set_button"),
                )
            }
        }
    }
}

@Composable
private fun IntervalTimerDeckContent(
    exercise: PlannedExercise,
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
        // Header: Exercise Name + Phase Pill + Round/Rest Counter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = subtitle,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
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
private fun SideMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    description: String,
    alignEnd: Boolean = false,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 88.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
