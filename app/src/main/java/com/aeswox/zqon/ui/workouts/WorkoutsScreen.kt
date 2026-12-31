package com.aeswox.zqon.ui.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.WorkoutRoutine
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.ui.components.LocalZyqonUseNavRail
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFeaturedActionCard
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonFloatingOverflowOverlay
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonScreenHeader
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSessionCard
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun WorkoutsScreen(
    appState: ZyqonAppState,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenWeeklyPlanner: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenCreateWorkout: () -> Unit,
    onOpenWorkoutDetail: (String) -> Unit,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val useNavRail = LocalZyqonUseNavRail.current
    val bottomClearance = if (useNavRail) {
        FrostedSpacing.lg + navigationBottomInset
    } else {
        FrostedSpacing.bottomChromeClearance + navigationBottomInset
    }
    var selectedCategory by rememberSaveable { mutableStateOf(WorkoutCategory.All) }

    val featuredRoutine = remember(appState.routines, appState.muscleTargets, appState.preferences.priorityMuscles) {
        appState.recommendedRoutine()
    }
    val featuredRestedLabel = remember(featuredRoutine, appState.history, appState.currentDateIso) {
        featuredRoutine?.let { appState.restedLabelForRoutine(it) } ?: "Create your first routine"
    }
    val visibleRoutines = remember(appState.routines, selectedCategory) {
        if (selectedCategory == WorkoutCategory.All) {
            appState.routines
        } else {
            appState.routines.filter { it.category == selectedCategory }
        }
    }

    val todaySplit = appState.todaySplitDay
    val tomorrowSplit = appState.tomorrowSplitDay()
    val weeklySummary = "${todaySplit.shortLabel}: ${todaySplit.title} · ${appState.activeSplitDaysCount} days/wk"

    val workoutsHazeState = remember { HazeState() }
    val createWorkoutLabel = stringResource(R.string.menu_create_workout)
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("workouts_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = workoutsHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.pageGutter,
                bottom = bottomClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "workouts_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    WorkoutsHeader(
                        darkTheme = darkTheme,
                        onOpenWeeklyPlan = onOpenWeeklyPlanner,
                        onOpenExerciseLibrary = onOpenExerciseLibrary,
                        onOpenCreateWorkout = onOpenCreateWorkout,
                        onToggleDarkTheme = onToggleDarkTheme,
                    )
                }
            }

            item(key = "featured_recommendation") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    if (featuredRoutine != null) {
                        ZyqonFeaturedActionCard(
                            eyebrow = stringResource(R.string.workouts_recommended_eyebrow),
                            title = featuredRoutine.title,
                            subtitle = "${featuredRoutine.muscles.take(2).joinToString(" & ")} · ${featuredRoutine.exercises.size} exercises",
                            durationBadge = "${featuredRoutine.durationMinutes} min",
                            footerMeta = featuredRestedLabel,
                            actionLabel = stringResource(R.string.workouts_start_session),
                            actionIcon = ZyqonIcons.Play,
                            onActionClick = { onStartRoutine(featuredRoutine) },
                            modifier = Modifier.testTag("featured_workout_card"),
                        )
                    } else {
                        ZyqonFeaturedActionCard(
                            title = "Create your first routine",
                            subtitle = "Choose from ${appState.exerciseLibrary.size} exercises",
                            durationBadge = "New",
                            footerMeta = "",
                            actionLabel = "Create workout",
                            actionIcon = ZyqonIcons.Add,
                            onActionClick = onOpenCreateWorkout,
                            modifier = Modifier.testTag("featured_workout_card"),
                        )
                    }
                }
            }

            item(key = "weekly_plan_entry") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSessionCard(
                        title = stringResource(R.string.workouts_weekly_plan_title),
                        subtitle = weeklySummary,
                        leadingIcon = ZyqonIcons.CalendarMonth,
                        trailingIcon = ZyqonIcons.ChevronRight,
                        showTrailingCircle = false,
                        onClick = onOpenWeeklyPlanner,
                        modifier = Modifier.testTag("weekly_plan_entry_card"),
                    )
                }
            }

            item(key = "exercise_library_entry") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSessionCard(
                        title = "Exercise Library",
                        subtitle = "${appState.exerciseLibrary.size} exercises",
                        leadingIcon = ZyqonIcons.Search,
                        trailingIcon = ZyqonIcons.ChevronRight,
                        showTrailingCircle = false,
                        onClick = onOpenExerciseLibrary,
                        modifier = Modifier.testTag("exercise_library_entry_card"),
                    )
                }
            }

            item(key = "sessions_section_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(
                            start = FrostedSpacing.pageGutter,
                            end = FrostedSpacing.pageGutter,
                            top = FrostedSpacing.xxs,
                        ),
                ) {
                    ZyqonSectionHeader(
                        title = stringResource(R.string.workouts_sessions_title),
                        trailingAction = {
                            ZyqonCompactActionPill(
                                label = "New workout",
                                icon = ZyqonIcons.Add,
                                onClick = onOpenCreateWorkout,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("new_workout_button"),
                            )
                        },
                    )
                }
            }

            item(key = "category_filters") {
                LazyRow(
                    modifier = Modifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .testTag("workout_category_filters"),
                    contentPadding = PaddingValues(
                        horizontal = FrostedSpacing.pageGutter,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    items(WorkoutCategory.entries, key = { it.name }) { category ->
                        ZyqonFilterChip(
                            label = stringResource(category.labelRes),
                            selected = category == selectedCategory,
                            onClick = { selectedCategory = category },
                            modifier = Modifier.testTag("workout_filter_${category.name.lowercase()}"),
                        )
                    }
                }
            }

            if (visibleRoutines.isEmpty()) {
                item(key = "sessions_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Text(
                                    text = stringResource(R.string.workouts_empty_category),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (selectedCategory != WorkoutCategory.All) {
                                        ZyqonCompactActionPill(
                                            label = "Show all",
                                            icon = ZyqonIcons.ChevronRight,
                                            onClick = { selectedCategory = WorkoutCategory.All },
                                        )
                                    }
                                    ZyqonCompactActionPill(
                                        label = "Create workout",
                                        icon = ZyqonIcons.Add,
                                        onClick = onOpenCreateWorkout,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(visibleRoutines, key = { it.id }) { routine ->
                    Box(
                        modifier = Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSessionCard(
                            title = routine.title,
                            subtitle = routine.summarySubtitle,
                            leadingIcon = ZyqonIcons.iconForKey(routine.iconKey),
                            trailingIcon = ZyqonIcons.Play,
                            showTrailingCircle = true,
                            onTrailingClick = { onStartRoutine(routine) },
                            trailingContentDescription = "Start ${routine.title}",
                            onClick = { onOpenWorkoutDetail(routine.id) },
                            modifier = Modifier.testTag("workout_session_${routine.id}"),
                        )
                    }
                }
            }
        }
        }
        ZyqonFloatingOverflowOverlay(
            items = listOf(
                FrostedMorphingMenuItem(
                    label = createWorkoutLabel,
                    icon = ZyqonIcons.Add,
                    onClick = onOpenCreateWorkout,
                ),
                FrostedMorphingMenuItem(
                    label = themeToggleLabel,
                    icon = if (darkTheme) ZyqonIcons.LightMode else ZyqonIcons.DarkMode,
                    onClick = onToggleDarkTheme,
                ),
            ),
            hazeState = workoutsHazeState,
            topPadding = FrostedSpacing.pageGutter,
            contentDescription = stringResource(R.string.cd_more_options),
            testTag = "workouts_more_menu_button",
        )
    }
}

@Composable
private fun WorkoutsHeader(
    darkTheme: Boolean,
    onOpenWeeklyPlan: () -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onOpenCreateWorkout: () -> Unit,
    onToggleDarkTheme: () -> Unit,
) {
    val createWorkoutLabel = stringResource(R.string.menu_create_workout)
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    ZyqonScreenHeader(
        title = stringResource(R.string.workouts_title),
        trailing = {
            Spacer(modifier = Modifier.size(FrostedSize.minimumTouchTarget))
        },
    )
}
