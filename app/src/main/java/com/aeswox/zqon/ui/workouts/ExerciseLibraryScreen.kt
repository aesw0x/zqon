package com.aeswox.zqon.ui.workouts

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonSearchField
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    library: List<ExerciseDefinition>,
    initialMuscleFilter: String,
    useMetricUnits: Boolean = true,
    defaultRestSeconds: Int = 60,
    weightStepKg: Double = 2.5,
    priorityExerciseIds: Set<String> = emptySet(),
    gymAccessMode: GymAccessMode = GymAccessMode.FullGym,
    ownedEquipment: Set<String> = emptySet(),
    experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
    onAddCustomExercise: (ExerciseDefinition) -> Boolean = { false },
    onBack: () -> Unit,
    onExerciseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedMuscleFilter by rememberSaveable { mutableStateOf(initialMuscleFilter) }
    var myGearOnly by rememberSaveable(gymAccessMode) { mutableStateOf(gymAccessMode != GymAccessMode.FullGym) }
    var createSheetInitialName by rememberSaveable { mutableStateOf<String?>(null) }

    val filters = remember(library) { ZyqonMuscleCatalog.orderedFiltersFor(library) }
    val searchIndex = remember(library) { ZyqonMuscleCatalog.buildSearchIndex(library) }
    val searchResult = remember(searchIndex, searchQuery, selectedMuscleFilter, priorityExerciseIds) {
        ZyqonMuscleCatalog.searchExercisesSmart(
            index = searchIndex,
            query = searchQuery,
            muscleFilter = selectedMuscleFilter,
            priorityExerciseIds = priorityExerciseIds,
        )
    }
    val filtered = remember(searchResult.matches, myGearOnly, gymAccessMode, ownedEquipment, searchQuery, experienceLevel) {
        val gearFiltered = if (gymAccessMode != GymAccessMode.FullGym && myGearOnly) {
            searchResult.matches.filter { ex ->
                OnboardingLogic.isExerciseEquipmentCompatible(ex, gymAccessMode, ownedEquipment)
            }
        } else {
            searchResult.matches
        }
        if (searchQuery.isBlank() && experienceLevel == ExperienceLevel.Beginner) {
            gearFiltered.sortedBy { ex ->
                when (ex.difficulty.trim().lowercase()) {
                    "beginner" -> 0
                    "intermediate" -> 1
                    else -> 2
                }
            }
        } else {
            gearFiltered
        }
    }
    val listState = rememberLazyListState()
    var lastScrollKey by rememberSaveable { mutableStateOf("$searchQuery\u0000$selectedMuscleFilter") }
    LaunchedEffect(searchQuery, selectedMuscleFilter) {
        val nextKey = "$searchQuery\u0000$selectedMuscleFilter"
        if (lastScrollKey != nextKey) {
            lastScrollKey = nextKey
            listState.scrollToItem(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("exercise_library_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FrostedSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        eyebrow = "Catalog",
                        title = "Exercises",
                        onBack = onBack,
                        trailing = {
                            ZyqonCircleIconButton(
                                icon = ZyqonIcons.Add,
                                contentDescription = "Create custom exercise",
                                highlighted = true,
                                onClick = { createSheetInitialName = "" },
                                modifier = Modifier.testTag("exercise_library_add_button"),
                            )
                        },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search ${library.size} exercises, muscles, or gear",
                        modifier = Modifier.testTag("exercise_library_search"),
                    )
                }

                LazyRow(
                    modifier = Modifier
                        .physicsBounceOverscroll(isHorizontal = true)
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth),
                    contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    if (gymAccessMode != GymAccessMode.FullGym) {
                        item(key = "library_my_gear_toggle") {
                            val gearLabel = if (gymAccessMode == GymAccessMode.BodyweightOnly) "Bodyweight only" else "My gear"
                            ZyqonFilterChip(
                                label = gearLabel,
                                selected = myGearOnly,
                                onClick = { myGearOnly = !myGearOnly },
                                modifier = Modifier.testTag("exercise_my_gear_toggle"),
                            )
                        }
                    }
                    items(filters, key = { it }) { filter ->
                        ZyqonFilterChip(
                            label = filter,
                            selected = filter == selectedMuscleFilter,
                            onClick = { selectedMuscleFilter = filter },
                            modifier = Modifier
                                .testTag("library_filter_${filter.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .physicsBounceOverscroll()
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(
                        top = FrostedSpacing.md,
                        bottom = FrostedSpacing.xl + navBottom,
                    ),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    if (filtered.isNotEmpty() && (searchQuery.isNotBlank() || selectedMuscleFilter != "All")) {
                        item(key = "library_result_count") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                Text(
                                    text = if (filtered.size == 1) "1 exercise" else "${filtered.size} exercises",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

            if (filtered.isEmpty()) {
                item(key = "library_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Text(
                                    text = if (searchQuery.isBlank()) {
                                        "No exercises in $selectedMuscleFilter."
                                    } else {
                                        "No exercises match \"$searchQuery\" in $selectedMuscleFilter."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                val showCrossFilter = selectedMuscleFilter != "All" && searchResult.crossFilterMatchCount > 0
                                val showAllEquipment = gymAccessMode != GymAccessMode.FullGym && myGearOnly && searchResult.matches.isNotEmpty()
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                ) {
                                    if (showAllEquipment) {
                                        ZyqonCompactActionPill(
                                            label = "Show all equipment",
                                            icon = ZyqonIcons.Tune,
                                            onClick = { myGearOnly = false },
                                            modifier = Modifier.testTag("exercise_library_show_all_equipment"),
                                        )
                                    }
                                    if (showCrossFilter) {
                                        ZyqonCompactActionPill(
                                            label = "Show ${searchResult.crossFilterMatchCount} in All",
                                            icon = ZyqonIcons.Search,
                                            onClick = { selectedMuscleFilter = "All" },
                                            modifier = Modifier.testTag("exercise_library_show_all_matches"),
                                        )
                                    }
                                    ZyqonCompactActionPill(
                                        label = if (searchQuery.isNotBlank()) "Create \"${searchQuery.trim()}\"" else "Create Exercise",
                                        icon = ZyqonIcons.Add,
                                        onClick = { createSheetInitialName = searchQuery.trim() },
                                        modifier = Modifier.testTag("exercise_library_create_from_empty"),
                                    )
                                }
                            }
                        }
                    }
                }
                if (searchResult.closestMatches.isNotEmpty()) {
                    item(key = "library_closest_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            ZyqonSectionHeader(
                                title = "Closest matches",
                                trailingText = "${searchResult.closestMatches.size}",
                            )
                        }
                    }
                    items(searchResult.closestMatches, key = { "closest_${it.id}" }) { exercise ->
                        ExerciseLibraryCard(
                            exercise = exercise,
                            onExerciseClick = onExerciseClick,
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { exercise ->
                    ExerciseLibraryCard(
                        exercise = exercise,
                        onExerciseClick = onExerciseClick,
                    )
                }
            }
        }
        }
    }

    FrostedModalSheet(
        currentSheet = createSheetInitialName,
        onDismissRequest = { createSheetInitialName = null },
    ) { seedName ->
        ZyqonCreateExerciseSheetContent(
            library = library,
            initialName = seedName,
            useMetricUnits = useMetricUnits,
            defaultRestSeconds = defaultRestSeconds,
            weightStepKg = weightStepKg,
            onOpenExistingExercise = { existingId ->
                createSheetInitialName = null
                onExerciseClick(existingId)
            },
            onCreateExercise = { newDef ->
                if (onAddCustomExercise(newDef)) {
                    createSheetInitialName = null
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseLibraryCard(
    exercise: ExerciseDefinition,
    onExerciseClick: (String) -> Unit,
) {
    val primary = exercise.primaryMuscles.ifEmpty { exercise.muscles.take(1) }
    val secondary = exercise.secondaryMuscles.ifEmpty { exercise.muscles.drop(1) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = ZyqonContentMaxWidth)
            .padding(horizontal = FrostedSpacing.pageGutter),
    ) {
        ZyqonInteractiveCard(
            onClick = { onExerciseClick(exercise.id) },
            contentPadding = PaddingValues(
                horizontal = FrostedSpacing.lg,
                vertical = FrostedSpacing.md,
            ),
            modifier = Modifier.testTag("library_exercise_${exercise.id}"),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${exercise.equipment} · ${exercise.difficulty}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                    Icon(
                        imageVector = ZyqonIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    primary.forEach { muscle ->
                        ZyqonInfoBadge(text = muscle, highlighted = true)
                    }
                    secondary.take(3).forEach { muscle ->
                        ZyqonInfoBadge(text = muscle)
                    }
                }
            }
        }
    }
}
