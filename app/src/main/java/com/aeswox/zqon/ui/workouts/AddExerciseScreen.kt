package com.aeswox.zqon.ui.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.GymAccessMode
import com.aeswox.zqon.data.OnboardingLogic
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonListRowCard
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonSearchField
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExerciseScreen(
    library: List<ExerciseDefinition>,
    preselectedExerciseId: String?,
    defaultRestSeconds: Int,
    useMetricUnits: Boolean,
    ctaLabel: String,
    onClose: () -> Unit,
    onConfirm: (PlannedExercise) -> Unit,
    modifier: Modifier = Modifier,
    existingExerciseIds: Set<String> = emptySet(),
    priorityExerciseIds: Set<String> = emptySet(),
    weightStepKg: Double = 2.5,
    gymAccessMode: GymAccessMode = GymAccessMode.FullGym,
    ownedEquipment: Set<String> = emptySet(),
    experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
    onCreateCustomExercise: ((ExerciseDefinition) -> Boolean)? = null,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedMuscleFilter by rememberSaveable { mutableStateOf("All") }
    var myGearOnly by rememberSaveable(gymAccessMode) { mutableStateOf(gymAccessMode != GymAccessMode.FullGym) }
    var configuringExerciseId by rememberSaveable(preselectedExerciseId) { mutableStateOf(preselectedExerciseId) }
    var createSheetInitialName by rememberSaveable { mutableStateOf<String?>(null) }

    val configuringExercise = remember(configuringExerciseId, library) {
        configuringExerciseId?.let { id -> library.firstOrNull { it.id == id } }
    }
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
    val filteredLibrary = remember(searchResult.matches, myGearOnly, gymAccessMode, ownedEquipment, searchQuery, experienceLevel) {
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
            .testTag("add_exercise_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Pinned top controls: header, search field, and muscle filter chips stay reachable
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
                        eyebrow = "Exercise Picker",
                        title = "Add Exercise",
                        useCloseIcon = true,
                        backContentDescription = "Close exercise picker",
                        onBack = onClose,
                        trailing = if (onCreateCustomExercise != null) {
                            {
                                ZyqonCompactActionPill(
                                    label = "Custom",
                                    icon = ZyqonIcons.Add,
                                    onClick = { createSheetInitialName = searchQuery.trim() },
                                    modifier = Modifier.testTag("add_exercise_create_custom_button"),
                                )
                            }
                        } else {
                            null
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
                        modifier = Modifier.testTag("add_exercise_search"),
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
                        item(key = "add_exercise_my_gear_toggle") {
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
                        )
                    }
                }
            }

            // Scrollable catalogue immediately visible above the fold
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
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                item(key = "add_ex_results_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSectionHeader(
                            title = "Exercise Catalog",
                            trailingText = "${filteredLibrary.size} exercises",
                        )
                    }
                }

                if (filteredLibrary.isEmpty()) {
                    item(key = "add_ex_empty") {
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
                                    if (gymAccessMode != GymAccessMode.FullGym && myGearOnly && searchResult.matches.isNotEmpty()) {
                                        ZyqonCompactActionPill(
                                            label = "Show all equipment",
                                            icon = ZyqonIcons.Tune,
                                            onClick = { myGearOnly = false },
                                            modifier = Modifier.testTag("add_exercise_show_all_equipment"),
                                        )
                                    }
                                    if (selectedMuscleFilter != "All" && searchResult.crossFilterMatchCount > 0) {
                                        ZyqonCompactActionPill(
                                            label = "Show ${searchResult.crossFilterMatchCount} in All",
                                            icon = ZyqonIcons.Search,
                                            onClick = { selectedMuscleFilter = "All" },
                                            modifier = Modifier.testTag("add_exercise_show_all_matches"),
                                        )
                                    }
                                    if (onCreateCustomExercise != null) {
                                        ZyqonCompactActionPill(
                                            label = if (searchQuery.isNotBlank()) "Create \"${searchQuery.trim()}\"" else "Create custom exercise",
                                            icon = ZyqonIcons.Add,
                                            onClick = { createSheetInitialName = searchQuery.trim() },
                                            modifier = Modifier.testTag("add_exercise_create_from_empty"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (searchResult.closestMatches.isNotEmpty()) {
                        item(key = "add_ex_closest_header") {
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
                        items(searchResult.closestMatches, key = { "closest_${it.id}" }) { ex ->
                            val alreadyAdded = ex.id in existingExerciseIds
                            val primaryLabel = ex.primaryMuscles.ifEmpty { ex.muscles.take(1) }.joinToString(", ")
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(horizontal = FrostedSpacing.pageGutter),
                            ) {
                                ZyqonListRowCard(
                                    title = ex.name,
                                    eyebrow = if (alreadyAdded) {
                                        "Already added · ${ex.equipment} · $primaryLabel"
                                    } else {
                                        "${ex.equipment} · $primaryLabel"
                                    },
                                    eyebrowHighlighted = alreadyAdded,
                                    trailingText = ex.secondaryMuscles.firstOrNull(),
                                    onClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        configuringExerciseId = ex.id
                                    },
                                    modifier = Modifier.testTag("pick_exercise_closest_${ex.id}"),
                                )
                            }
                        }
                    }
                } else {
                    items(filteredLibrary, key = { it.id }) { ex ->
                        val alreadyAdded = ex.id in existingExerciseIds
                        val primaryLabel = ex.primaryMuscles.ifEmpty { ex.muscles.take(1) }.joinToString(", ")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            ZyqonListRowCard(
                                title = ex.name,
                                eyebrow = if (alreadyAdded) {
                                    "Already added · ${ex.equipment} · $primaryLabel"
                                } else {
                                    "${ex.equipment} · $primaryLabel"
                                },
                                eyebrowHighlighted = alreadyAdded,
                                trailingText = ex.secondaryMuscles.firstOrNull(),
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    configuringExerciseId = ex.id
                                },
                                modifier = Modifier.testTag("pick_exercise_${ex.id}"),
                            )
                        }
                    }
                }
            }
        }
    }

    FrostedModalSheet(
        currentSheet = configuringExercise,
        onDismissRequest = { configuringExerciseId = null },
    ) { exercise ->
        ZyqonExerciseConfigSheetContent(
            exercise = exercise,
            defaultRestSeconds = defaultRestSeconds,
            weightStepKg = weightStepKg,
            useMetricUnits = useMetricUnits,
            confirmLabel = ctaLabel,
            onConfirm = { planned ->
                configuringExerciseId = null
                onConfirm(planned)
            },
        )
    }

    if (onCreateCustomExercise != null) {
        FrostedModalSheet(
            currentSheet = createSheetInitialName,
            onDismissRequest = { createSheetInitialName = null },
        ) { initialName ->
            ZyqonCreateExerciseSheetContent(
                library = library,
                initialName = initialName,
                useMetricUnits = useMetricUnits,
                defaultRestSeconds = defaultRestSeconds,
                weightStepKg = weightStepKg,
                onOpenExistingExercise = { existingId ->
                    createSheetInitialName = null
                    configuringExerciseId = existingId
                },
                onCreateExercise = { created ->
                    if (onCreateCustomExercise(created)) {
                        createSheetInitialName = null
                        configuringExerciseId = created.id
                    }
                },
            )
        }
    }
}
