package com.aeswox.zqon.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.ActiveWorkoutDraft
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.GoalCoachingNudge
import com.aeswox.zqon.data.GoalNudgeAction
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.OnboardingGoal
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.WeekStartDay
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeDailyFuelingTargets
import com.aeswox.zqon.data.computeGoalCoachingNudge
import com.aeswox.zqon.data.computeMuscleRecovery
import com.aeswox.zqon.data.computeWeeklyCheckIn
import com.aeswox.zqon.data.computeWorkoutConsistency
import com.aeswox.zqon.data.effectiveHydrationGoalMl
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatWaterVolume
import com.aeswox.zqon.ui.components.MuscleVolumeGroup
import com.aeswox.zqon.data.formatDistance
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.LocalZyqonUseNavRail
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonFloatingOverflowOverlay
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonMetricPill
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonQuickCircleButton
import com.aeswox.zqon.ui.components.ZyqonScreenHeader
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow
import com.aeswox.zqon.ui.components.isLandscapeTwoPane
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.roundToInt

private val WeeklyGoalOptions = listOf(2, 3, 4, 5, 6, 7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutHomeScreen(
    appState: ZyqonAppState,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onToggleUnits: () -> Unit,
    onSelectWeeklyGoal: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenWeeklyPlanner: (String) -> Unit,
    onOpenWorkoutDetail: (String) -> Unit,
    onOpenWeeklyHistory: () -> Unit,
    onOpenMuscleTargets: () -> Unit,
    onOpenNutritionTab: () -> Unit,
    onOpenMindfulnessTab: () -> Unit,
    onOpenSteps: () -> Unit = {},
    activeWorkoutDraft: ActiveWorkoutDraft? = null,
    onResumeWorkout: (ActiveWorkoutDraft) -> Unit = {},
    onDiscardWorkoutDraft: () -> Unit = {},
    onQuickLogExercise: (CompletedWorkoutLog, List<LoggedExercisePerformance>) -> Unit = { _, _ -> },
    onQuickLogMeal: () -> Unit = {},
    onQuickLogWater: (Int) -> Unit = {},
    onQuickLogWeight: (Double) -> Unit = {},
    onApplyWeeklyCalorieGoal: (Int, Int) -> Unit = { _, _ -> },
    onTransitionToMaintenance: () -> Unit = {},
    onDismissGoalNudge: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val useNavRail = LocalZyqonUseNavRail.current
    val bottomClearance = if (useNavRail) {
        FrostedSpacing.lg + navigationBottomInset
    } else {
        FrostedSpacing.bottomChromeClearance + navigationBottomInset
    }
    val quickWorkouts = remember(
        appState.routines,
        appState.preferences.gymAccessMode,
        appState.preferences.ownedEquipment,
        appState.exerciseLibrary,
    ) {
        val gymAccess = appState.preferences.gymAccessMode
        val owned = appState.preferences.ownedEquipment
        val prioritizedRoutines = if (gymAccess == GymAccessMode.FullGym) {
            appState.routines
        } else {
            appState.routines.sortedBy { routine ->
                val allCompatible = routine.exercises.isEmpty() || routine.exercises.all { planned ->
                    val def = appState.exerciseById(planned.exerciseId) ?: return@all true
                    OnboardingLogic.isExerciseEquipmentCompatible(def, gymAccess, owned)
                }
                if (allCompatible) 0 else 1
            }
        }
        prioritizedRoutines.take(6).map { routine ->
            QuickWorkoutItem(
                id = routine.id,
                label = routine.title,
                icon = ZyqonIcons.iconForKey(routine.iconKey),
            )
        }
    }
    val listState = rememberLazyListState()
    var heroPose by rememberSaveable { mutableStateOf(AthletePose.Front) }
    var heroMapMode by rememberSaveable { mutableStateOf(HeroMapMode.Volume) }
    var selectedMuscleGroup by remember { mutableStateOf<MuscleVolumeGroup?>(null) }
    var quickExerciseMuscleFilter by remember { mutableStateOf("All") }
    var quickExerciseSearchQuery by remember { mutableStateOf("") }
    var isTodayPlanExpanded by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var todayPlanBounds by remember { mutableStateOf(Rect.Zero) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val latestPlanExpanded by rememberUpdatedState(isTodayPlanExpanded)
    var showWeeklyGoalSheet by remember { mutableStateOf(false) }
    val homeHazeState = remember { HazeState() }
    var isQuickAddOpen by remember { mutableStateOf(false) }
    var isFabVisible by remember { mutableStateOf(true) }
    var activeQuickSheet by remember { mutableStateOf<HomeQuickAddSheet?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = isTodayPlanExpanded) {
        isTodayPlanExpanded = false
    }

    BackHandler(enabled = isQuickAddOpen) {
        isQuickAddOpen = false
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && isTodayPlanExpanded) {
            isTodayPlanExpanded = false
        }
        if (listState.isScrollInProgress && isQuickAddOpen) {
            isQuickAddOpen = false
        }
    }

    LaunchedEffect(listState) {
        var prevIndex = listState.firstVisibleItemIndex
        var prevOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { (index, offset) ->
                if (index == 0 && offset < 24) {
                    isFabVisible = true
                } else {
                    val delta = (index - prevIndex) * 1000 + (offset - prevOffset)
                    if (delta > 12) {
                        isFabVisible = false
                    } else if (delta < -6) {
                        isFabVisible = true
                    }
                }
                prevIndex = index
                prevOffset = offset
            }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    val todaySplit = appState.todaySplitDay
    val weeklyDaily = remember(appState.thisWeekLogs, appState.preferences.weekStartDay) {
        appState.weeklyDailyMinutes()
    }
    val weeklyChartEntries = remember(weeklyDaily, appState.preferences.weekStartDay) {
        val dayLabels = if (appState.preferences.weekStartDay == WeekStartDay.Sunday) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        } else {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        }
        weeklyDaily.mapIndexed { idx, (fallback, mins) ->
            FrostedChartEntry(
                label = dayLabels.getOrElse(idx) { fallback },
                value = mins.toLong(),
            )
        }
    }
    val musclesBadge = "${appState.activeMuscleGroupsCount}/${appState.muscleTargets.size} muscles"
    val weeklyCheckIn = remember(
        appState.weightHistory,
        appState.food,
        appState.thisWeekLogs,
        appState.bodyWeightKg,
        appState.targetWeightKg,
        appState.preferences,
    ) {
        computeWeeklyCheckIn(appState)
    }
    val sleepScoreForRecovery = appState.sleep.score.takeIf { appState.sleep.durationMinutes > 0 }
    val proteinAdherenceForRecovery = remember(appState.food.entries, appState.food.proteinGoalG, appState.currentDateIso) {
        val today = appState.currentDate
        val recentDates = (0L..2L).map { today.minusDays(it).toString() }.toSet()
        val byDay = appState.food.entries
            .filter { it.dateIso in recentDates }
            .groupBy { it.dateIso }
        if (byDay.isEmpty() || appState.food.proteinGoalG <= 0) {
            null
        } else {
            val avgProtein = byDay.values.map { day -> day.sumOf { it.proteinG } }.average()
            (avgProtein / appState.food.proteinGoalG).toFloat().coerceIn(0f, 1.5f)
        }
    }
    val muscleRecovery = remember(appState.history, appState.ageYears, sleepScoreForRecovery, proteinAdherenceForRecovery) {
        computeMuscleRecovery(
            history = appState.history,
            exerciseLookup = appState::exerciseById,
            ageYears = appState.ageYears,
            sleepScore = sleepScoreForRecovery,
            proteinAdherenceRatio = proteinAdherenceForRecovery,
        )
    }
    val workoutConsistency = remember(
        appState.history,
        appState.preferences.weeklyGoal,
        appState.preferences.weekStartDay,
        appState.currentDateIso,
    ) {
        computeWorkoutConsistency(
            history = appState.history,
            weeklyGoal = appState.preferences.weeklyGoal,
            weekStartDay = appState.preferences.weekStartDay.dayOfWeek,
            today = appState.currentDate,
        )
    }
    val goalNudge = remember(
        appState.currentDateIso,
        appState.preferences.onboardingGoals,
        appState.preferences.priorityMuscles,
        appState.preferences.dismissedGoalNudges,
        appState.preferences.lastNudgeDismissedDateIso,
        appState.meditation.lastSessionDateIso,
        appState.meditation.recentLogs,
        appState.sleep,
        appState.thisWeekLogs,
        appState.muscleTargets,
        appState.steps,
        appState.food,
    ) {
        computeGoalCoachingNudge(appState)
    }
    val handleGoalNudgeAction: (GoalNudgeAction) -> Unit = { action ->
        when (action) {
            GoalNudgeAction.OpenMindfulness -> onOpenMindfulnessTab()
            GoalNudgeAction.OpenNutrition -> onOpenNutritionTab()
            GoalNudgeAction.LogMeal -> onQuickLogMeal()
            GoalNudgeAction.OpenSteps -> onOpenSteps()
            GoalNudgeAction.OpenMuscleTargets -> onOpenMuscleTargets()
            GoalNudgeAction.OpenWeeklyPlanner -> onOpenWeeklyPlanner(todaySplit.key)
            GoalNudgeAction.QuickLogMobility -> {
                quickExerciseMuscleFilter = "All"
                quickExerciseSearchQuery = "stretch"
                activeQuickSheet = HomeQuickAddSheet.LogExercise
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(
                        requireUnconsumed = false,
                        pass = PointerEventPass.Initial,
                    )
                    if (latestPlanExpanded) {
                        val tapInRoot = rootOrigin + down.position
                        if (!todayPlanBounds.contains(tapInRoot)) {
                            isTodayPlanExpanded = false
                        }
                    }
                }
            }
            .testTag("workout_home_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = homeHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
            val isLandscape = isLandscapeTwoPane(maxWidth, maxHeight)

            val greetingHeader: @Composable () -> Unit = {
                EditorialGreetingHeader(
                    userName = appState.userName,
                    workoutsCount = appState.thisWeekWorkoutsCount,
                    darkTheme = darkTheme,
                    useMetricUnits = appState.preferences.useMetricUnits,
                    onOpenProfile = onOpenProfile,
                    onOpenWeeklyGoal = { showWeeklyGoalSheet = true },
                    onToggleUnits = onToggleUnits,
                    onOpenWeeklyHistory = onOpenWeeklyHistory,
                    onOpenMuscleTargets = onOpenMuscleTargets,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onOpenSettings = onOpenSettings,
                )
            }

            val resumeWorkoutCard: @Composable (ActiveWorkoutDraft) -> Unit = { draft ->
                val loggedSets = draft.completedSetsByExercise.values.sumOf { it.size }
                val completedRounds = draft.exercises.sumOf { ex ->
                    if (ex.trackingMode == ExerciseTrackingMode.TimeBased) {
                        if (ex.id in draft.completedExerciseIds) ex.rounds.coerceAtLeast(1)
                        else ((draft.currentRoundByExercise[ex.id] ?: 1) - 1).coerceAtLeast(0)
                    } else {
                        0
                    }
                }
                val totalPlanned = draft.exercises.sumOf { ex ->
                    if (ex.trackingMode == ExerciseTrackingMode.TimeBased) ex.rounds.coerceAtLeast(1)
                    else ex.sets.coerceAtLeast(1)
                }.coerceAtLeast(1)
                val loggedTotal = loggedSets + completedRounds
                FrostedQuietCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_workout_card"),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                            Text(
                                text = draft.routineTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${formatDurationCompact(draft.elapsedSeconds.coerceAtLeast(0))} · $loggedTotal/$totalPlanned logged",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ZyqonSecondaryPillButton(
                                text = "Discard",
                                leadingIcon = ZyqonIcons.Close,
                                onClick = { showDiscardConfirm = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("discard_workout_draft_button"),
                            )
                            ZyqonPrimaryActionButton(
                                text = "Resume",
                                leadingIcon = ZyqonIcons.Play,
                                buttonHeight = FrostedSize.minimumTouchTarget,
                                onClick = { onResumeWorkout(draft) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("resume_workout_button"),
                            )
                        }
                    }
                }
            }

            val weeklyStatsCard: @Composable (Dp) -> Unit = { chartHeight ->
                FrostedActivityTimelineChart(
                    entries = weeklyChartEntries,
                    rangeLabel = "This Week",
                    animationKey = appState.thisWeekTotalMinutes,
                    title = stringResource(R.string.stats_title),
                    unitLabel = "minutes",
                    chartHeight = chartHeight,
                    trailingBadge = { ZyqonInfoBadge(text = musclesBadge) },
                    onClick = onOpenStats,
                    footer = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ZyqonMetricPill(
                                icon = ZyqonIcons.Flame,
                                value = "${formatCommaNumber(appState.thisWeekTotalCalories)} kcal",
                            )
                            ZyqonMetricPill(
                                icon = ZyqonIcons.Bolt,
                                value = "${appState.thisWeekTotalSets} sets",
                            )
                            ZyqonMetricPill(
                                icon = ZyqonIcons.Schedule,
                                value = "${appState.thisWeekTotalMinutes}m",
                            )
                        }
                    },
                    modifier = Modifier.testTag("weekly_stats_card"),
                )
            }

            if (isLandscape) {
                val heroMuscleHeight = (maxHeight - FrostedSpacing.lg - navigationBottomInset).coerceIn(220.dp, 368.dp)
                val heroFigureHeight = (maxHeight - FrostedSpacing.xl - navigationBottomInset).coerceIn(190.dp, 290.dp)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = FrostedSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight()
                            .padding(
                                top = FrostedSpacing.sm,
                                bottom = FrostedSpacing.sm + navigationBottomInset,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        HeroMuscleMapSection(
                            muscleTargets = appState.muscleTargets,
                            thisWeekLogs = appState.thisWeekLogs,
                            weeklySplit = appState.weeklySplit,
                            exerciseLookup = appState::exerciseById,
                            gender = appState.preferences.athleteGender,
                            visualStyle = appState.preferences.bodyVisualStyle,
                            pose = heroPose,
                            onTogglePose = {
                                heroPose = if (heroPose == AthletePose.Front) AthletePose.Back else AthletePose.Front
                            },
                            history = appState.history,
                            mapMode = heroMapMode,
                            onToggleMapMode = {
                                heroMapMode = if (heroMapMode == HeroMapMode.Volume) HeroMapMode.Recovery else HeroMapMode.Volume
                            },
                            onSelectMuscleGroup = { selectedMuscleGroup = it },
                            todayEyebrow = "Today · ${todaySplit.fullName}",
                            todayTitle = "${todaySplit.title} · ${todaySplit.compactDuration}",
                            isPlanExpanded = isTodayPlanExpanded,
                            onExpandPlan = { isTodayPlanExpanded = true },
                            onOpenWeeklyPlanner = {
                                isTodayPlanExpanded = false
                                onOpenWeeklyPlanner(todaySplit.key)
                            },
                            onPlanBoundsChanged = { todayPlanBounds = it },
                            figureHeight = heroFigureHeight,
                            muscleMapHeight = heroMuscleHeight,
                            ageYears = appState.ageYears,
                            sleepScore = sleepScoreForRecovery,
                            proteinAdherenceRatio = proteinAdherenceForRecovery,
                        )
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .physicsBounceOverscroll(),
                        contentPadding = PaddingValues(
                            top = FrostedSpacing.md,
                            bottom = bottomClearance,
                        ),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                    ) {
                        item(key = "header_landscape") {
                            greetingHeader()
                        }

                        if (activeWorkoutDraft != null) {
                            item(key = "resume_active_workout") {
                                resumeWorkoutCard(activeWorkoutDraft)
                            }
                        }

                        item(key = "quick_workouts") {
                            QuickWorkoutsSection(
                                workouts = quickWorkouts,
                                onWorkoutClick = { workout -> onOpenWorkoutDetail(workout.id) },
                                horizontalPadding = 0.dp,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (goalNudge != null) {
                            item(key = "goal_coaching_nudge") {
                                GoalCoachingNudgeCard(
                                    nudge = goalNudge,
                                    onAction = { handleGoalNudgeAction(goalNudge.action) },
                                    onDismiss = { onDismissGoalNudge(goalNudge.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        item(key = "daily_readiness") {
                            DailyReadinessSection(
                                appState = appState,
                                onOpenNutritionTab = onOpenNutritionTab,
                                onOpenMindfulnessTab = onOpenMindfulnessTab,
                                onOpenSteps = onOpenSteps,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item(key = "weekly_stats") {
                            weeklyStatsCard(180.dp)
                        }

                        item(key = "weekly_checkin") {
                            WeeklyCheckInCard(
                                summary = weeklyCheckIn,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                onApplyCalorieGoal = { cal, carbs ->
                                    onApplyWeeklyCalorieGoal(cal, carbs)
                                    toastMessage = "Calorie goal updated · ${formatCommaNumber(cal)} kcal"
                                },
                                onLogWeight = { activeQuickSheet = HomeQuickAddSheet.LogWeight },
                                onTransitionToMaintenance = {
                                    onTransitionToMaintenance()
                                    toastMessage = "Switched to Maintenance · targets updated"
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item(key = "consistency_calendar") {
                            HomeConsistencyCalendarCard(
                                consistency = workoutConsistency,
                                weeklySplit = appState.weeklySplit,
                                firstDayOfWeek = appState.preferences.weekStartDay.dayOfWeek,
                                onOpenWeeklyHistory = onOpenWeeklyHistory,
                                today = appState.currentDate,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .physicsBounceOverscroll()
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(
                        top = FrostedSpacing.pageGutter,
                        bottom = bottomClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    item(key = "header_and_muscle_map") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            greetingHeader()
                            HeroMuscleMapSection(
                                muscleTargets = appState.muscleTargets,
                                thisWeekLogs = appState.thisWeekLogs,
                                weeklySplit = appState.weeklySplit,
                                exerciseLookup = appState::exerciseById,
                                gender = appState.preferences.athleteGender,
                                visualStyle = appState.preferences.bodyVisualStyle,
                                pose = heroPose,
                                onTogglePose = {
                                    heroPose = if (heroPose == AthletePose.Front) AthletePose.Back else AthletePose.Front
                                },
                                history = appState.history,
                                mapMode = heroMapMode,
                                onToggleMapMode = {
                                    heroMapMode = if (heroMapMode == HeroMapMode.Volume) HeroMapMode.Recovery else HeroMapMode.Volume
                                },
                                onSelectMuscleGroup = { selectedMuscleGroup = it },
                                todayEyebrow = "Today · ${todaySplit.fullName}",
                                todayTitle = "${todaySplit.title} · ${todaySplit.compactDuration}",
                                isPlanExpanded = isTodayPlanExpanded,
                                onExpandPlan = { isTodayPlanExpanded = true },
                                onOpenWeeklyPlanner = {
                                    isTodayPlanExpanded = false
                                    onOpenWeeklyPlanner(todaySplit.key)
                                },
                                onPlanBoundsChanged = { todayPlanBounds = it },
                                ageYears = appState.ageYears,
                                sleepScore = sleepScoreForRecovery,
                                proteinAdherenceRatio = proteinAdherenceForRecovery,
                            )
                        }
                    }

                    if (activeWorkoutDraft != null) {
                        item(key = "resume_active_workout") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(
                                        horizontal = FrostedSpacing.pageGutter,
                                    ),
                            ) {
                                resumeWorkoutCard(activeWorkoutDraft)
                            }
                        }
                    }

                    item(key = "quick_workouts") {
                        QuickWorkoutsSection(
                            workouts = quickWorkouts,
                            onWorkoutClick = { workout -> onOpenWorkoutDetail(workout.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth),
                        )
                    }

                    if (goalNudge != null) {
                        item(key = "goal_coaching_nudge") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                GoalCoachingNudgeCard(
                                    nudge = goalNudge,
                                    onAction = { handleGoalNudgeAction(goalNudge.action) },
                                    onDismiss = { onDismissGoalNudge(goalNudge.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    item(key = "daily_readiness") {
                        DailyReadinessSection(
                            appState = appState,
                            onOpenNutritionTab = onOpenNutritionTab,
                            onOpenMindfulnessTab = onOpenMindfulnessTab,
                            onOpenSteps = onOpenSteps,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        )
                    }

                    item(key = "weekly_stats") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    horizontal = FrostedSpacing.pageGutter,
                                ),
                        ) {
                            weeklyStatsCard(220.dp)
                        }
                    }

                    item(key = "weekly_checkin") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            WeeklyCheckInCard(
                                summary = weeklyCheckIn,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                onApplyCalorieGoal = { cal, carbs ->
                                    onApplyWeeklyCalorieGoal(cal, carbs)
                                    toastMessage = "Calorie goal updated · ${formatCommaNumber(cal)} kcal"
                                },
                                onLogWeight = { activeQuickSheet = HomeQuickAddSheet.LogWeight },
                                onTransitionToMaintenance = {
                                    onTransitionToMaintenance()
                                    toastMessage = "Switched to Maintenance · targets updated"
                                },
                            )
                        }
                    }

                    item(key = "consistency_calendar") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            HomeConsistencyCalendarCard(
                                consistency = workoutConsistency,
                                weeklySplit = appState.weeklySplit,
                                firstDayOfWeek = appState.preferences.weekStartDay.dayOfWeek,
                                onOpenWeeklyHistory = onOpenWeeklyHistory,
                                today = appState.currentDate,
                            )
                        }
                    }
                }
            }
        }
        }

        if (isQuickAddOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isQuickAddOpen = false },
                    ),
            )
        }

        val fabBottomPadding = if (useNavRail) {
            FrostedSpacing.md + navigationBottomInset
        } else {
            FrostedSpacing.bottomChromeClearance - FrostedSpacing.md + navigationBottomInset
        }

        HomeQuickToast(
            message = toastMessage,
            hazeState = homeHazeState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = fabBottomPadding + 68.dp,
                ),
        )

        val profileLabel = stringResource(R.string.nav_profile)
        val weeklyGoalLabel = stringResource(R.string.menu_weekly_goal)
        val weeklyHistoryLabel = stringResource(R.string.menu_weekly_history)
        val muscleTargetsLabel = stringResource(R.string.menu_muscle_targets)
        val themeToggleLabel = stringResource(
            if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
        )
        val homeOverflowItems = listOf(
            FrostedMorphingMenuItem(
                label = profileLabel,
                icon = ZyqonIcons.ProfileOutlined,
                onClick = onOpenProfile,
            ),
            FrostedMorphingMenuItem(
                label = weeklyGoalLabel,
                icon = ZyqonIcons.CalendarMonth,
                onClick = { showWeeklyGoalSheet = true },
            ),
            FrostedMorphingMenuItem(
                label = weeklyHistoryLabel,
                icon = ZyqonIcons.CalendarToday,
                onClick = onOpenWeeklyHistory,
            ),
            FrostedMorphingMenuItem(
                label = muscleTargetsLabel,
                icon = ZyqonIcons.Tune,
                onClick = onOpenMuscleTargets,
            ),
            FrostedMorphingMenuItem(
                label = themeToggleLabel,
                icon = if (darkTheme) ZyqonIcons.LightMode else ZyqonIcons.DarkMode,
                onClick = onToggleDarkTheme,
            ),
            FrostedMorphingMenuItem(
                label = "Settings",
                icon = ZyqonIcons.Settings,
                onClick = onOpenSettings,
            ),
        )
        ZyqonFloatingOverflowOverlay(
            items = homeOverflowItems,
            hazeState = homeHazeState,
            topPadding = FrostedSpacing.pageGutter,
            maxWidth = if (useNavRail) Dp.Unspecified else ZyqonContentMaxWidth,
            contentDescription = stringResource(R.string.cd_more_options),
            testTag = "home_more_menu_button",
        )

        HomeQuickAddFab(
            hazeState = homeHazeState,
            visible = isFabVisible,
            expanded = isQuickAddOpen,
            onExpandedChange = { isQuickAddOpen = it },
            onLogExercise = {
                quickExerciseMuscleFilter = "All"
                quickExerciseSearchQuery = ""
                activeQuickSheet = HomeQuickAddSheet.LogExercise
            },
            onLogMeal = onQuickLogMeal,
            onLogWater = { activeQuickSheet = HomeQuickAddSheet.LogWater },
            onLogWeight = { activeQuickSheet = HomeQuickAddSheet.LogWeight },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = FrostedSpacing.pageGutter, bottom = fabBottomPadding),
        )
    }

    QuickLogExerciseSheet(
        appState = appState,
        visible = activeQuickSheet == HomeQuickAddSheet.LogExercise,
        initialMuscleFilter = quickExerciseMuscleFilter,
        initialSearchQuery = quickExerciseSearchQuery,
        onDismiss = {
            activeQuickSheet = null
            quickExerciseMuscleFilter = "All"
            quickExerciseSearchQuery = ""
        },
        onLogCompleted = { summary, performances, toast ->
            onQuickLogExercise(summary, performances)
            toastMessage = toast
        },
    )

    val activeMuscleGroup = selectedMuscleGroup
    FrostedModalSheet(
        currentSheet = activeMuscleGroup,
        onDismissRequest = { selectedMuscleGroup = null },
    ) {
        if (activeMuscleGroup != null) {
            val rec = muscleRecovery.groupRecovery[activeMuscleGroup]
            val pct = rec?.recoveryPercent ?: 100
            val status = rec?.statusLabel ?: "Fresh"
            val sets72 = rec?.setsLast72h ?: 0
            val freshest = muscleRecovery.freshestGroup
            val freshestRec = freshest?.let { muscleRecovery.groupRecovery[it] }
            val matchingRoutine = remember(
                activeMuscleGroup,
                appState.routines,
                appState.preferences.gymAccessMode,
                appState.preferences.ownedEquipment,
            ) {
                val targetTerms = when (activeMuscleGroup) {
                    MuscleVolumeGroup.Chest -> listOf("chest", "pec")
                    MuscleVolumeGroup.Back -> listOf("back", "lat", "trap")
                    MuscleVolumeGroup.ShouldersAndArms -> listOf("arm", "shoulder", "delt", "bicep", "tricep")
                    MuscleVolumeGroup.Legs -> listOf("leg", "quad", "hamstring", "glute", "calf")
                    MuscleVolumeGroup.Core -> listOf("core", "ab", "oblique")
                }
                val candidates = appState.routines.filter { routine ->
                    val haystack = (listOf(routine.title) + routine.muscles).joinToString(" ").lowercase()
                    targetTerms.any { it in haystack }
                }
                val gymAccess = appState.preferences.gymAccessMode
                val owned = appState.preferences.ownedEquipment
                if (gymAccess == GymAccessMode.FullGym) {
                    candidates.firstOrNull()
                } else {
                    candidates.firstOrNull { routine ->
                        routine.exercises.isEmpty() || routine.exercises.all { planned ->
                            val def = appState.exerciseById(planned.exerciseId) ?: return@all true
                            OnboardingLogic.isExerciseEquipmentCompatible(def, gymAccess, owned)
                        }
                    } ?: candidates.firstOrNull()
                }
            }
            val openQuickLogForGroup: () -> Unit = {
                selectedMuscleGroup = null
                quickExerciseMuscleFilter = when (activeMuscleGroup) {
                    MuscleVolumeGroup.Chest -> "Chest"
                    MuscleVolumeGroup.Back -> "Back"
                    MuscleVolumeGroup.ShouldersAndArms -> "Shoulders & Arms"
                    MuscleVolumeGroup.Legs -> "Legs & Glutes"
                    MuscleVolumeGroup.Core -> "Core"
                }
                activeQuickSheet = HomeQuickAddSheet.LogExercise
            }

            ZyqonSheetContainer(
                title = activeMuscleGroup.label,
                subtitle = "$pct% recovered · $status · $sets72 sets in 72h",
            ) {
                if (pct < 65 && freshest != null && freshest != activeMuscleGroup && freshestRec != null) {
                    Text(
                        text = "${activeMuscleGroup.label} is still recovering. ${freshest.label} is ${freshestRec.recoveryPercent}% fresh today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (matchingRoutine != null) {
                    ZyqonPrimaryActionButton(
                        text = "Open ${matchingRoutine.title}",
                        onClick = {
                            selectedMuscleGroup = null
                            onOpenWorkoutDetail(matchingRoutine.id)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("muscle_action_open_routine"),
                    )
                    ZyqonSecondaryPillButton(
                        text = "Log ${activeMuscleGroup.shortLabel} exercise",
                        onClick = openQuickLogForGroup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("muscle_action_quick_log"),
                    )
                } else {
                    ZyqonPrimaryActionButton(
                        text = "Log ${activeMuscleGroup.shortLabel} exercise",
                        onClick = openQuickLogForGroup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("muscle_action_quick_log"),
                    )
                }
            }
        }
    }

    QuickLogWaterSheet(
        appState = appState,
        visible = activeQuickSheet == HomeQuickAddSheet.LogWater,
        onDismiss = { activeQuickSheet = null },
        onLogWater = { ml ->
            onQuickLogWater(ml)
            toastMessage = "Logged +${formatWaterVolume(ml, appState.preferences.useMetricUnits)} water"
        },
    )

    QuickLogWeightSheet(
        appState = appState,
        visible = activeQuickSheet == HomeQuickAddSheet.LogWeight,
        onDismiss = { activeQuickSheet = null },
        onLogWeight = { kg ->
            onQuickLogWeight(kg)
            val label = if (appState.preferences.useMetricUnits) {
                val r = (kg * 10.0).roundToInt() / 10.0
                if (r % 1.0 == 0.0) "${r.toInt()} kg" else "$r kg"
            } else {
                val r = (kg * 2.2046226 * 10.0).roundToInt() / 10.0
                if (r % 1.0 == 0.0) "${r.toInt()} lb" else "$r lb"
            }
            toastMessage = "Weight updated · $label"
        },
    )

    FrostedModalSheet(
        currentSheet = if (showWeeklyGoalSheet) Unit else null,
        onDismissRequest = { showWeeklyGoalSheet = false },
    ) {
        ZyqonSheetContainer(
            title = stringResource(R.string.profile_goal_sheet_title),
            subtitle = stringResource(R.string.profile_goal_sheet_subtitle),
            primaryActionText = stringResource(R.string.sheet_close),
            primaryActionTestTag = "home_goal_done_button",
            onPrimaryAction = { showWeeklyGoalSheet = false },
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                items(WeeklyGoalOptions, key = { it }) { days ->
                    ZyqonFilterChip(
                        label = "$days / wk",
                        selected = days == appState.preferences.weeklyGoal,
                        onClick = { onSelectWeeklyGoal(days) },
                        modifier = Modifier.testTag("home_weekly_goal_option_$days"),
                    )
                }
            }
        }
    }

    FrostedModalSheet(
        currentSheet = if (showDiscardConfirm) Unit else null,
        onDismissRequest = { showDiscardConfirm = false },
    ) {
        ZyqonSheetContainer(
            title = "Discard active workout?",
            subtitle = "Progress from your paused session will be lost.",
        ) {
            ZyqonSecondaryPillButton(
                text = "Keep session",
                onClick = { showDiscardConfirm = false },
            )
            ZyqonPrimaryActionButton(
                text = "Discard session",
                destructive = true,
                onClick = {
                    showDiscardConfirm = false
                    onDiscardWorkoutDraft()
                },
            )
        }
    }
}

@Composable
private fun EditorialGreetingHeader(
    userName: String,
    workoutsCount: Int,
    darkTheme: Boolean,
    useMetricUnits: Boolean,
    onOpenProfile: () -> Unit,
    onOpenWeeklyGoal: () -> Unit,
    onToggleUnits: () -> Unit,
    onOpenWeeklyHistory: () -> Unit,
    onOpenMuscleTargets: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val profileLabel = stringResource(R.string.nav_profile)
    val weeklyGoalLabel = stringResource(R.string.menu_weekly_goal)
    val weeklyHistoryLabel = stringResource(R.string.menu_weekly_history)
    val muscleTargetsLabel = stringResource(R.string.menu_muscle_targets)
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    ZyqonScreenHeader(
        title = "Hello, $userName.",
        subtitle = if (workoutsCount == 1) "1 workout this week" else "$workoutsCount workouts this week",
        trailing = {
            Spacer(modifier = Modifier.size(FrostedSize.minimumTouchTarget))
        },
    )
}

@Composable
private fun QuickWorkoutsSection(
    workouts: List<QuickWorkoutItem>,
    onWorkoutClick: (QuickWorkoutItem) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = FrostedSpacing.pageGutter,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
    ) {
        ZyqonSectionHeader(
            title = stringResource(R.string.quick_workouts_title),
            modifier = Modifier.padding(horizontal = horizontalPadding),
        )

        LazyRow(
            modifier = Modifier
                .physicsBounceOverscroll(isHorizontal = true)
                .fillMaxWidth()
                .testTag("quick_workouts_row"),
            contentPadding = PaddingValues(
                horizontal = horizontalPadding,
                vertical = FrostedSpacing.xxs,
            ),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            items(workouts, key = { it.id }) { workout ->
                ZyqonQuickCircleButton(
                    label = workout.label,
                    icon = workout.icon,
                    onClick = { onWorkoutClick(workout) },
                    modifier = Modifier.testTag("quick_workout_${workout.id}"),
                )
            }
        }
    }
}

@Composable
private fun DailyReadinessSection(
    appState: ZyqonAppState,
    onOpenNutritionTab: () -> Unit,
    onOpenMindfulnessTab: () -> Unit,
    onOpenSteps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = appState.steps
    val distLabel = formatDistance(steps.estimatedDistanceKm(appState.heightCm), appState.preferences.useMetricUnits)
    val kcalLabel = "${formatCommaNumber(steps.estimatedCalories(appState.bodyWeightKg))} kcal"

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
    ) {
        ZyqonSectionHeader(
            title = "Daily Readiness",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            val emphasizeMindfulness = OnboardingGoal.MentalHealth in appState.preferences.onboardingGoals &&
                OnboardingGoal.Nutrition !in appState.preferences.onboardingGoals &&
                OnboardingGoal.FatLoss !in appState.preferences.onboardingGoals
            val dailyFueling = remember(appState) { computeDailyFuelingTargets(appState) }
            val effectiveWaterGoalMl = remember(appState) { effectiveHydrationGoalMl(appState) }
            val effectiveWaterPct = if (effectiveWaterGoalMl > 0) {
                ((appState.hydration.totalMl.toFloat() / effectiveWaterGoalMl) * 100f).roundToInt()
            } else {
                0
            }
            val effectiveCaloriesRemaining = (dailyFueling.calorieGoal - appState.food.totalCalories).coerceAtLeast(0)
            ReadinessSummaryCard(
                title = "Nutrition",
                value = "${formatCommaNumber(appState.food.totalCalories)} kcal",
                caption = "${formatCommaNumber(effectiveCaloriesRemaining)} left · $effectiveWaterPct% water",
                icon = ZyqonIcons.Restaurant,
                emphasized = !emphasizeMindfulness,
                onClick = onOpenNutritionTab,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_readiness_nutrition"),
            )
            val sleepPrimary = if (appState.sleep.durationMinutes > 0) {
                appState.sleep.formattedDuration
            } else {
                "No sleep yet"
            }
            val sleepCaption = if (appState.sleep.durationMinutes > 0) {
                "${appState.sleep.score}% sleep · ${appState.meditation.streakDays}d streak"
            } else {
                "${appState.meditation.streakDays}d calm streak"
            }
            ReadinessSummaryCard(
                title = "Mindfulness",
                value = sleepPrimary,
                caption = sleepCaption,
                icon = ZyqonIcons.Spa,
                emphasized = emphasizeMindfulness,
                onClick = onOpenMindfulnessTab,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_readiness_mindfulness"),
            )
        }

        ZyqonInteractiveCard(
            onClick = onOpenSteps,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_readiness_steps"),
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = ZyqonIcons.Footsteps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Steps Walked",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${formatCommaNumber(steps.todaySteps)} steps",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = distLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = kcalLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ZyqonVolumeBarRow(
                    label = "Goal ${formatCommaNumber(steps.dailyGoal)}",
                    valueLabel = "${steps.percentComplete}%",
                    progressFraction = steps.progressFraction,
                    emphasized = steps.todaySteps >= steps.dailyGoal,
                    animationKey = steps.todaySteps,
                )
            }
        }
    }
}

@Composable
private fun ReadinessSummaryCard(
    title: String,
    value: String,
    caption: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Icon(
                    imageVector = ZyqonIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = (if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).copy(
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GoalCoachingNudgeCard(
    nudge: GoalCoachingNudge,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FrostedQuietCard(
        modifier = modifier.testTag("home_goal_coaching_nudge"),
        contentPadding = PaddingValues(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.iconForKey(nudge.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                ) {
                    Text(
                        text = nudge.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = nudge.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.Close,
                    contentDescription = "Dismiss suggestion",
                    onClick = onDismiss,
                    modifier = Modifier.testTag("home_goal_nudge_dismiss"),
                )
            }
            ZyqonCompactActionPill(
                label = nudge.actionLabel,
                icon = ZyqonIcons.ArrowForward,
                onClick = onAction,
                modifier = Modifier.testTag("home_goal_nudge_action"),
            )
        }
    }
}
