package com.aeswox.zqon.ui.home

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.LoggedExercisePerformance
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.effectiveHydrationGoalMl
import com.aeswox.zqon.data.estimateWorkoutCalories
import com.aeswox.zqon.data.formatWaterVolume
import com.aeswox.zqon.data.inferWorkoutCategory
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSearchField
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private const val KG_TO_LB = 2.2046226

private val QuickPickExerciseIds = listOf(
    "pushups",
    "pullups",
    "bodyweight_squat",
    "plank",
    "dumbbell_bicep_curl",
    "dumbbell_bench_press",
)

private val QuickWaterAmountsMl = listOf(250, 500, 750)
private val QuickDurationOptionsSec = listOf(30, 60, 180, 300, 600)

enum class HomeQuickAddSheet {
    LogExercise,
    LogWater,
    LogWeight,
}

private data class QueuedQuickExercise(
    val id: String = UUID.randomUUID().toString(),
    val exercise: ExerciseDefinition,
    val setsOrRounds: Int,
    val repsOrSeconds: Int,
    val weightKg: Double,
)

private data class QuickAddMenuItem(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
private fun rememberFloatingGlassStyle(): Triple<HazeBlurStyle, Color, Color> {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val tintAlpha = 0.4f
    val glassTint = (if (isDark) Color.Black else Color.White).copy(
        alpha = if (isDark) (tintAlpha + 0.3f).coerceAtMost(0.85f) else tintAlpha,
    )
    val fallbackSurface = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }
    val blurStyle = remember(glassTint) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(glassTint)))
            noiseFactor(0.06f)
            blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle)
        }
    }
    return Triple(blurStyle, fallbackSurface, borderColor)
}

@Composable
fun HomeQuickAddFab(
    hazeState: HazeState,
    visible: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onLogExercise: () -> Unit,
    onLogMeal: () -> Unit,
    onLogWater: () -> Unit,
    onLogWeight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val density = LocalDensity.current
    val (blurStyle, fallbackSurface, borderColor) = rememberFloatingGlassStyle()

    val visibilityTarget = if (visible || expanded) 1f else 0f
    val visibilityProgress by animateFloatAsState(
        targetValue = visibilityTarget,
        animationSpec = if (reducedMotion) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)
        },
        label = "homeQuickAddVisibility",
    )

    val morphProgress = remember { Animatable(0f) }
    LaunchedEffect(expanded, reducedMotion) {
        val target = if (expanded) 1f else 0f
        if (reducedMotion) {
            morphProgress.snapTo(target)
        } else {
            morphProgress.animateTo(
                targetValue = target,
                animationSpec = if (expanded) {
                    spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    spring(dampingRatio = 0.96f, stiffness = Spring.StiffnessMediumLow)
                },
            )
        }
    }

    val rawP = morphProgress.value
    val p = rawP.coerceIn(0f, 1f)
    val items = remember(onLogExercise, onLogMeal, onLogWater, onLogWeight, onExpandedChange) {
        listOf(
            QuickAddMenuItem(
                label = "Log exercise",
                icon = ZyqonIcons.FitnessCenter,
                testTag = "home_quick_add_exercise",
                onClick = {
                    onExpandedChange(false)
                    onLogExercise()
                },
            ),
            QuickAddMenuItem(
                label = "Log meal",
                icon = ZyqonIcons.Restaurant,
                testTag = "home_quick_add_meal",
                onClick = {
                    onExpandedChange(false)
                    onLogMeal()
                },
            ),
            QuickAddMenuItem(
                label = "Log water",
                icon = ZyqonIcons.WaterDrop,
                testTag = "home_quick_add_water",
                onClick = {
                    onExpandedChange(false)
                    onLogWater()
                },
            ),
            QuickAddMenuItem(
                label = "Log weight",
                icon = ZyqonIcons.Scale,
                testTag = "home_quick_add_weight",
                onClick = {
                    onExpandedChange(false)
                    onLogWeight()
                },
            ),
        )
    }

    val collapsedSize = 56.dp
    val rowHeight = (48f * density.fontScale.coerceIn(1f, 1.35f)).dp
    val expandedWidth = (224f * density.fontScale.coerceIn(1f, 1.25f)).dp
    val expandedHeight = rowHeight * items.size + collapsedSize + FrostedSpacing.md
    val containerWidth = lerp(collapsedSize, expandedWidth, rawP.coerceAtLeast(0f))
    val containerHeight = lerp(collapsedSize, expandedHeight, rawP.coerceAtLeast(0f))
    val cornerRadius = lerp(28.dp, 26.dp, p)
    val shape = RoundedCornerShape(cornerRadius)
    val contentAlpha = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val contentOffsetPx = with(density) { 8.dp.toPx() } * (1f - contentAlpha)
    val hideTranslationPx = with(density) { 20.dp.toPx() } * (1f - visibilityProgress)

    if (visibilityProgress <= 0.01f && !expanded) return

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = visibilityProgress.coerceIn(0f, 1f)
                val scale = 0.85f + 0.15f * visibilityProgress
                scaleX = scale
                scaleY = scale
                translationY = hideTranslationPx
                transformOrigin = TransformOrigin(1f, 1f)
            }
            .size(width = containerWidth, height = containerHeight)
            .clip(shape),
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle,
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(fallbackSurface, shape),
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 0.75.dp, color = borderColor, shape = shape),
        )

        if (p > 0.02f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .clipToBounds()
                    .padding(
                        start = FrostedSpacing.xs,
                        end = FrostedSpacing.xs,
                        top = FrostedSpacing.xs,
                        bottom = collapsedSize,
                    )
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffsetPx
                    },
            ) {
                items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = rowHeight)
                            .clip(RoundedCornerShape(16.dp))
                            .jellyClick(
                                role = Role.Button,
                                haptic = FrostedHapticType.Tap,
                                onClick = item.onClick,
                            )
                            .padding(horizontal = FrostedSpacing.sm)
                            .testTag(item.testTag),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(collapsedSize)
                .clip(CircleShape)
                .jellyClick(
                    role = Role.Button,
                    haptic = FrostedHapticType.Selection,
                    onClick = {
                        if (visibilityProgress > 0.5f || expanded) {
                            onExpandedChange(!expanded)
                        }
                    },
                )
                .semantics {
                    contentDescription = if (expanded) "Close quick add menu" else "Quick add"
                }
                .testTag("home_quick_add_fab"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyqonIcons.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        rotationZ = 45f * p
                    },
            )
        }
    }
}

@Composable
fun HomeQuickToast(
    message: String?,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val (blurStyle, fallbackSurface, borderColor) = rememberFloatingGlassStyle()
    val shape = CircleShape

    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = if (reducedMotion) {
            fadeIn()
        } else {
            fadeIn() + slideInVertically { it / 2 }
        },
        exit = if (reducedMotion) {
            fadeOut()
        } else {
            fadeOut() + slideOutVertically { it / 2 }
        },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .semantics { contentDescription = message.orEmpty() },
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(shape)
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = blurStyle,
                        ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(fallbackSurface, shape),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(width = 0.75.dp, color = borderColor, shape = shape),
            )
            Row(
                modifier = Modifier.padding(
                    horizontal = FrostedSpacing.md,
                    vertical = FrostedSpacing.xs,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Icon(
                    imageVector = ZyqonIcons.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogExerciseSheet(
    appState: ZyqonAppState,
    visible: Boolean,
    onDismiss: () -> Unit,
    onLogCompleted: (CompletedWorkoutLog, List<LoggedExercisePerformance>, String) -> Unit,
    initialMuscleFilter: String = "All",
    initialSearchQuery: String = "",
) {
    val useMetric = appState.preferences.useMetricUnits
    val gymAccessMode = appState.preferences.gymAccessMode
    val ownedEquipment = appState.preferences.ownedEquipment
    val weightUnit = if (useMetric) "kg" else "lb"
    val stepDisplay = if (useMetric) {
        appState.preferences.weightStepKg.coerceAtLeast(0.5)
    } else {
        5.0
    }
    val searchIndex = remember(appState.exerciseLibrary) {
        ZyqonMuscleCatalog.buildSearchIndex(appState.exerciseLibrary)
    }
    var myGearOnly by remember(visible, gymAccessMode) {
        mutableStateOf(gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym)
    }
    val quickPicks = remember(appState.exerciseLibrary, gymAccessMode, ownedEquipment, myGearOnly) {
        val base = QuickPickExerciseIds.mapNotNull { id -> appState.exerciseLibrary.firstOrNull { it.id == id } }
        if (gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym && myGearOnly) {
            base.filter {
                com.aeswox.zqon.data.OnboardingLogic.isExerciseEquipmentCompatible(it, gymAccessMode, ownedEquipment)
            }.ifEmpty {
                appState.exerciseLibrary.filter {
                    com.aeswox.zqon.data.OnboardingLogic.isExerciseEquipmentCompatible(it, gymAccessMode, ownedEquipment)
                }.take(6)
            }
        } else {
            base
        }
    }

    var searchQuery by remember { mutableStateOf(initialSearchQuery) }
    var activeMuscleFilter by remember { mutableStateOf(initialMuscleFilter) }
    var selectedExercise by remember { mutableStateOf<ExerciseDefinition?>(null) }
    var setsOrRounds by remember { mutableIntStateOf(3) }
    var setsInput by remember { mutableStateOf("3") }
    var repsOrSeconds by remember { mutableIntStateOf(12) }
    var repsInput by remember { mutableStateOf("12") }
    var weightKg by remember { mutableDoubleStateOf(0.0) }
    var weightInput by remember { mutableStateOf("") }
    val queued = remember { mutableStateListOf<QueuedQuickExercise>() }

    fun formatWeightInputFromKg(kg: Double): String {
        if (kg <= 0.01) return ""
        val display = if (useMetric) kg else kg * KG_TO_LB
        return formatWeightShort(display)
    }

    LaunchedEffect(visible, initialMuscleFilter, initialSearchQuery) {
        if (visible) {
            searchQuery = initialSearchQuery
            activeMuscleFilter = initialMuscleFilter
            myGearOnly = gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym
            selectedExercise = null
            setsOrRounds = 3
            setsInput = "3"
            repsOrSeconds = 12
            repsInput = "12"
            weightKg = 0.0
            weightInput = ""
            queued.clear()
        }
    }

    fun selectExercise(ex: ExerciseDefinition) {
        selectedExercise = ex
        val isTime = ex.defaultTrackingMode == ExerciseTrackingMode.TimeBased
        setsOrRounds = ex.defaultSetsOrRounds.coerceIn(1, 20).let { if (isTime && it > 10) 1 else it }
        setsInput = setsOrRounds.toString()
        repsOrSeconds = ex.defaultRepsOrSeconds.coerceIn(if (isTime) 15 else 1, if (isTime) 3600 else 200)
        repsInput = repsOrSeconds.toString()
        weightKg = ex.defaultWeightKg.coerceIn(0.0, 500.0)
        weightInput = formatWeightInputFromKg(weightKg)
    }

    fun commitAll(includeCurrent: Boolean) {
        val entries = queued.toMutableList()
        if (includeCurrent) {
            selectedExercise?.let { ex ->
                entries += QueuedQuickExercise(
                    exercise = ex,
                    setsOrRounds = setsOrRounds.coerceIn(1, 20),
                    repsOrSeconds = repsOrSeconds.coerceIn(1, 3600),
                    weightKg = weightKg.coerceIn(0.0, 500.0),
                )
            }
        }
        if (entries.isEmpty()) return

        val today = LocalDate.now()
        val dayBadge = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).uppercase()
        val totalSets = entries.sumOf { it.setsOrRounds }
        val exerciseSets = mutableMapOf<String, Int>()
        val muscles = linkedSetOf<String>()
        var totalVolumeKg = 0.0
        var estimatedSeconds = 0
        val performances = mutableListOf<LoggedExercisePerformance>()

        entries.forEach { item ->
            val ex = item.exercise
            exerciseSets[ex.id] = (exerciseSets[ex.id] ?: 0) + item.setsOrRounds
            muscles.addAll(ex.primaryMuscles.ifEmpty { ex.muscles.take(1) })
            if (ex.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                estimatedSeconds += item.setsOrRounds * (item.repsOrSeconds + 30)
            } else {
                estimatedSeconds += item.setsOrRounds * 90
                totalVolumeKg += item.setsOrRounds * item.repsOrSeconds * item.weightKg
            }
            performances += LoggedExercisePerformance(
                exerciseId = ex.id,
                maxWeightKg = item.weightKg,
                maxRepsOrSeconds = item.repsOrSeconds,
                trackingMode = ex.defaultTrackingMode,
                completedSets = item.setsOrRounds,
                targetSets = item.setsOrRounds,
                targetReps = item.repsOrSeconds,
            )
        }

        val durationMinutes = (estimatedSeconds / 60.0).roundToInt().coerceAtLeast(1)
        val title = if (entries.size == 1) {
            entries.first().exercise.name
        } else {
            "Quick Session · ${entries.size} exercises"
        }
        val plannedStubs = entries.map { item ->
            val isTime = item.exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased
            PlannedExercise(
                id = item.id,
                exerciseId = item.exercise.id,
                name = item.exercise.name,
                trackingMode = item.exercise.defaultTrackingMode,
                sets = if (isTime) 1 else item.setsOrRounds,
                reps = if (isTime) 1 else item.repsOrSeconds,
                weightKg = item.weightKg,
                rounds = if (isTime) item.setsOrRounds else 1,
                workSeconds = if (isTime) item.repsOrSeconds else 45,
            )
        }
        val category = inferWorkoutCategory(
            title = title,
            muscles = muscles.toList(),
            exercises = plannedStubs,
            exerciseLookup = appState::exerciseById,
        )
        val calories = estimateWorkoutCalories(
            category = category,
            bodyWeightKg = appState.bodyWeightKg,
            elapsedSeconds = durationMinutes * 60,
            setsDone = totalSets,
            routineTitle = title,
        )
        val summary = CompletedWorkoutLog(
            id = "quick_${UUID.randomUUID()}",
            dateIso = today.toString(),
            dayBadge = dayBadge,
            title = title,
            durationMinutes = durationMinutes,
            setsCompleted = totalSets,
            calories = calories,
            muscles = if (muscles.isNotEmpty()) muscles.toList() else listOf("Full Body"),
            exerciseSets = exerciseSets,
            category = category,
            totalVolumeKg = ((totalVolumeKg * 10.0).roundToInt() / 10.0).coerceAtLeast(0.0),
        )
        val toast = if (entries.size == 1) {
            val single = entries.first()
            if (single.exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                "Logged ${single.exercise.name} · ${single.setsOrRounds}×${formatShortDuration(single.repsOrSeconds)}"
            } else {
                "Logged ${single.exercise.name} · ${single.setsOrRounds}×${single.repsOrSeconds}"
            }
        } else {
            "Logged ${entries.size} exercises · $totalSets sets"
        }
        onLogCompleted(summary, performances, toast)
        onDismiss()
    }

    val rawSearchResults = remember(searchIndex, searchQuery, activeMuscleFilter) {
        ZyqonMuscleCatalog.searchExercisesSmart(searchIndex, searchQuery, activeMuscleFilter).matches
    }
    val searchResults = remember(rawSearchResults, myGearOnly, gymAccessMode, ownedEquipment) {
        val filtered = if (gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym && myGearOnly) {
            rawSearchResults.filter {
                com.aeswox.zqon.data.OnboardingLogic.isExerciseEquipmentCompatible(it, gymAccessMode, ownedEquipment)
            }
        } else {
            rawSearchResults
        }
        filtered.take(30)
    }

    FrostedModalSheet(
        currentSheet = if (visible) Unit else null,
        onDismissRequest = onDismiss,
    ) {
        val current = selectedExercise
        ZyqonSheetContainer(
            title = if (current == null) "Log exercise" else current.name,
            subtitle = if (current == null) {
                "Record exercises you did outside a routine"
            } else {
                current.primaryMuscles.ifEmpty { current.muscles.take(2) }.joinToString(" · ")
            },
        ) {
            if (queued.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(queued.toList(), key = { it.id }) { q ->
                        val summaryLabel = if (q.exercise.defaultTrackingMode == ExerciseTrackingMode.TimeBased) {
                            "${q.exercise.name} ${q.setsOrRounds}×${formatShortDuration(q.repsOrSeconds)}"
                        } else {
                            "${q.exercise.name} ${q.setsOrRounds}×${q.repsOrSeconds}"
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = FrostedSize.minimumTouchTarget)
                                .clip(CircleShape)
                                .jellyClick(
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Tap,
                                    onClick = { queued.remove(q) },
                                )
                                .semantics { contentDescription = "Remove ${q.exercise.name}" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(start = FrostedSpacing.sm, end = FrostedSpacing.xs, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                            ) {
                                Text(
                                    text = summaryLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Icon(
                                    imageVector = ZyqonIcons.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (current == null) {
                ZyqonSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search exercises",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_log_exercise_search"),
                )

                if (activeMuscleFilter != "All" || gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        if (gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym) {
                            item(key = "quick_log_my_gear") {
                                val gearLabel = if (gymAccessMode == com.aeswox.zqon.data.GymAccessMode.BodyweightOnly) {
                                    "Bodyweight"
                                } else {
                                    "My gear"
                                }
                                ZyqonFilterChip(
                                    label = gearLabel,
                                    selected = myGearOnly,
                                    onClick = { myGearOnly = !myGearOnly },
                                    modifier = Modifier.testTag("quick_log_my_gear_toggle"),
                                )
                            }
                        }
                        if (activeMuscleFilter != "All") {
                            item(key = "quick_log_muscle_filter") {
                                ZyqonFilterChip(
                                    label = "$activeMuscleFilter ×",
                                    selected = true,
                                    onClick = { activeMuscleFilter = "All" },
                                )
                            }
                        }
                    }
                }

                if (searchQuery.isBlank() && activeMuscleFilter == "All" && quickPicks.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(quickPicks, key = { it.id }) { ex ->
                            ZyqonFilterChip(
                                label = ex.name,
                                selected = false,
                                onClick = { selectExercise(ex) },
                            )
                        }
                    }
                }

                if (searchResults.isEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        modifier = Modifier.padding(vertical = FrostedSpacing.sm),
                    ) {
                        Text(
                            text = if (gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym && myGearOnly && rawSearchResults.isNotEmpty()) {
                                "No exercises match your equipment filter."
                            } else {
                                "No matching exercises found."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (gymAccessMode != com.aeswox.zqon.data.GymAccessMode.FullGym && myGearOnly && rawSearchResults.isNotEmpty()) {
                            ZyqonFilterChip(
                                label = "Show all equipment",
                                selected = false,
                                onClick = { myGearOnly = false },
                                modifier = Modifier.testTag("quick_log_show_all_equipment"),
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        items(searchResults, key = { it.id }) { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = FrostedSize.minimumTouchTarget)
                                    .clip(RoundedCornerShape(16.dp))
                                    .jellyClick(
                                        role = Role.Button,
                                        haptic = FrostedHapticType.Tap,
                                        onClick = { selectExercise(ex) },
                                    )
                                    .padding(horizontal = FrostedSpacing.xs, vertical = FrostedSpacing.xxs),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = ex.primaryMuscles.ifEmpty { ex.muscles.take(2) }.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = ZyqonIcons.Add,
                                    contentDescription = "Select ${ex.name}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                if (queued.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(FrostedSpacing.xxs))
                    ZyqonPrimaryActionButton(
                        text = if (queued.size == 1) "Log exercise" else "Log ${queued.size} exercises",
                        onClick = { commitAll(includeCurrent = false) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                val isTimeBased = current.defaultTrackingMode == ExerciseTrackingMode.TimeBased

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Change exercise",
                        onClick = { selectedExercise = null },
                    )
                }

                QuickNumericStepperRow(
                    label = if (isTimeBased) "Rounds" else "Sets",
                    inputText = setsInput,
                    placeholder = "1",
                    keyboardType = KeyboardType.Number,
                    onInputChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() }.take(2)
                        setsInput = cleaned
                        cleaned.toIntOrNull()?.takeIf { it > 0 }?.let { parsed ->
                            setsOrRounds = parsed.coerceIn(1, 20)
                        }
                    },
                    onDecrement = {
                        val next = (setsOrRounds - 1).coerceAtLeast(1)
                        setsOrRounds = next
                        setsInput = next.toString()
                    },
                    onIncrement = {
                        val next = (setsOrRounds + 1).coerceAtMost(20)
                        setsOrRounds = next
                        setsInput = next.toString()
                    },
                )

                if (isTimeBased) {
                    QuickStepperRow(
                        label = "Duration",
                        valueText = formatShortDuration(repsOrSeconds),
                        onDecrement = { repsOrSeconds = (repsOrSeconds - 15).coerceAtLeast(15) },
                        onIncrement = { repsOrSeconds = (repsOrSeconds + 15).coerceAtMost(3600) },
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(QuickDurationOptionsSec, key = { it }) { sec ->
                            ZyqonFilterChip(
                                label = formatShortDuration(sec),
                                selected = repsOrSeconds == sec,
                                onClick = { repsOrSeconds = sec },
                            )
                        }
                    }
                } else {
                    QuickNumericStepperRow(
                        label = "Reps",
                        inputText = repsInput,
                        placeholder = "1",
                        keyboardType = KeyboardType.Number,
                        onInputChange = { raw ->
                            val cleaned = raw.filter { it.isDigit() }.take(3)
                            repsInput = cleaned
                            cleaned.toIntOrNull()?.takeIf { it > 0 }?.let { parsed ->
                                repsOrSeconds = parsed.coerceIn(1, 200)
                            }
                        },
                        onDecrement = {
                            val next = (repsOrSeconds - 1).coerceAtLeast(1)
                            repsOrSeconds = next
                            repsInput = next.toString()
                        },
                        onIncrement = {
                            val next = (repsOrSeconds + 1).coerceAtMost(200)
                            repsOrSeconds = next
                            repsInput = next.toString()
                        },
                    )
                    val displayWeight = if (useMetric) weightKg else weightKg * KG_TO_LB
                    val maxDisplayWeight = if (useMetric) 500.0 else 1100.0
                    QuickNumericStepperRow(
                        label = "Weight ($weightUnit)",
                        inputText = weightInput,
                        placeholder = "BW",
                        keyboardType = KeyboardType.Decimal,
                        onInputChange = { raw ->
                            val cleaned = raw.filter { it.isDigit() || it == '.' }
                            if (cleaned.count { it == '.' } <= 1 && cleaned.length <= 6) {
                                weightInput = cleaned
                                val parsed = cleaned.toDoubleOrNull()
                                weightKg = if (parsed == null || parsed <= 0.0) {
                                    0.0
                                } else {
                                    val clamped = parsed.coerceIn(0.0, maxDisplayWeight)
                                    if (useMetric) clamped else clamped / KG_TO_LB
                                }
                            }
                        },
                        onDecrement = {
                            val nextDisplay = (displayWeight - stepDisplay).coerceAtLeast(0.0)
                            weightKg = if (useMetric) nextDisplay else nextDisplay / KG_TO_LB
                            weightInput = formatWeightInputFromKg(weightKg)
                        },
                        onIncrement = {
                            val nextDisplay = (displayWeight + stepDisplay).coerceAtMost(maxDisplayWeight)
                            weightKg = if (useMetric) nextDisplay else nextDisplay / KG_TO_LB
                            weightInput = formatWeightInputFromKg(weightKg)
                        },
                    )
                }

                val isSetsValid = (setsInput.toIntOrNull() ?: 0) in 1..20
                val isRepsValid = isTimeBased || ((repsInput.toIntOrNull() ?: 0) in 1..200)
                val isCurrentExerciseValid = isSetsValid && isRepsValid

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Add another",
                        enabled = isCurrentExerciseValid,
                        onClick = {
                            if (!isCurrentExerciseValid) return@ZyqonSecondaryPillButton
                            queued += QueuedQuickExercise(
                                exercise = current,
                                setsOrRounds = setsOrRounds.coerceIn(1, 20),
                                repsOrSeconds = repsOrSeconds.coerceIn(1, 3600),
                                weightKg = weightKg.coerceIn(0.0, 500.0),
                            )
                            selectedExercise = null
                            searchQuery = ""
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ZyqonPrimaryActionButton(
                        text = if (queued.isEmpty()) "Log exercise" else "Log ${queued.size + 1} exercises",
                        enabled = isCurrentExerciseValid,
                        onClick = {
                            if (!isCurrentExerciseValid) return@ZyqonPrimaryActionButton
                            commitAll(includeCurrent = true)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_log_exercise_submit"),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickNumericStepperRow(
    label: String,
    inputText: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onInputChange: (String) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FrostedSize.minimumTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap, onClick = onDecrement)
                    .semantics { contentDescription = "Decrease $label" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Remove,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .heightIn(min = FrostedSize.minimumTouchTarget)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = FrostedSpacing.xs),
                contentAlignment = Alignment.Center,
            ) {
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.Center) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "$label value" },
                )
            }
            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap, onClick = onIncrement)
                    .semantics { contentDescription = "Increase $label" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FrostedSize.minimumTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap, onClick = onDecrement)
                    .semantics { contentDescription = "Decrease $label" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Remove,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(96.dp),
                maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap, onClick = onIncrement)
                    .semantics { contentDescription = "Increase $label" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogWaterSheet(
    appState: ZyqonAppState,
    visible: Boolean,
    onDismiss: () -> Unit,
    onLogWater: (Int) -> Unit,
) {
    val useMetric = appState.preferences.useMetricUnits
    val effectiveGoalMl = remember(appState) { effectiveHydrationGoalMl(appState) }
    val quickAmountsMl = if (useMetric) QuickWaterAmountsMl else listOf(237, 473, 710)
    val unitLabel = if (useMetric) "ml" else "oz"
    val minCustomDisplay = if (useMetric) 25 else 1
    val maxCustomDisplay = if (useMetric) 3000 else 100
    var customInput by remember { mutableStateOf("") }

    LaunchedEffect(visible) {
        if (visible) customInput = ""
    }

    FrostedModalSheet(
        currentSheet = if (visible) Unit else null,
        onDismissRequest = onDismiss,
    ) {
        ZyqonSheetContainer(
            title = "Log water",
            subtitle = "${formatWaterVolume(appState.hydration.totalMl, useMetric)} / ${formatWaterVolume(effectiveGoalMl, useMetric)} today",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                quickAmountsMl.forEach { amountMl ->
                    ZyqonSecondaryPillButton(
                        text = "+${formatWaterVolume(amountMl, useMetric)}",
                        onClick = {
                            onLogWater(amountMl)
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_log_water_$amountMl"),
                    )
                }
            }

            val parsedCustomDisplay = customInput.toIntOrNull()
            val isValidCustom = parsedCustomDisplay != null && parsedCustomDisplay in minCustomDisplay..maxCustomDisplay
            val isCustomError = customInput.isNotEmpty() && !isValidCustom

            OutlinedTextField(
                value = customInput,
                onValueChange = { raw -> customInput = raw.filter { it.isDigit() }.take(4) },
                singleLine = true,
                label = { Text("Custom amount ($unitLabel)") },
                isError = isCustomError,
                supportingText = if (isCustomError) {
                    { Text("Enter $minCustomDisplay–$maxCustomDisplay $unitLabel") }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            ZyqonPrimaryActionButton(
                text = "Add water",
                enabled = isValidCustom,
                onClick = {
                    val value = parsedCustomDisplay?.takeIf { it in minCustomDisplay..maxCustomDisplay }
                        ?: return@ZyqonPrimaryActionButton
                    val ml = if (useMetric) value else (value * 29.5735).roundToInt().coerceIn(25, 3000)
                    onLogWater(ml)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogWeightSheet(
    appState: ZyqonAppState,
    visible: Boolean,
    onDismiss: () -> Unit,
    onLogWeight: (Double) -> Unit,
) {
    val useMetric = appState.preferences.useMetricUnits
    val unitLabel = if (useMetric) "kg" else "lb"
    val minVal = if (useMetric) 35.0 else 77.0
    val maxVal = if (useMetric) 200.0 else 440.0
    val initialDisplay = remember(appState.bodyWeightKg, useMetric, visible) {
        val valNum = if (useMetric) appState.bodyWeightKg else appState.bodyWeightKg * KG_TO_LB
        ((valNum * 10.0).roundToInt() / 10.0)
    }
    val goalDisplay = remember(appState.targetWeightKg, useMetric) {
        val valNum = if (useMetric) appState.targetWeightKg else appState.targetWeightKg * KG_TO_LB
        ((valNum * 10.0).roundToInt() / 10.0)
    }
    var weightInput by remember(initialDisplay) {
        mutableStateOf(formatWeightShort(initialDisplay))
    }
    LaunchedEffect(visible, initialDisplay) {
        if (visible) {
            weightInput = formatWeightShort(initialDisplay)
        }
    }

    val parsedDisplay = weightInput.toDoubleOrNull()
    val isValidWeight = parsedDisplay != null && parsedDisplay in minVal..maxVal
    val isWeightError = weightInput.isNotEmpty() && !isValidWeight

    fun stepBy(delta: Double) {
        val cur = weightInput.toDoubleOrNull() ?: initialDisplay
        val next = ((cur + delta) * 10.0).roundToInt() / 10.0
        val clamped = next.coerceIn(minVal, maxVal)
        weightInput = formatWeightShort(clamped)
    }

    FrostedModalSheet(
        currentSheet = if (visible) Unit else null,
        onDismissRequest = onDismiss,
    ) {
        ZyqonSheetContainer(
            title = "Log weight",
            subtitle = "Current ${formatWeightShort(initialDisplay)} $unitLabel · Goal ${formatWeightShort(goalDisplay)} $unitLabel",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap) { stepBy(-0.5) }
                        .semantics { contentDescription = "Decrease weight by 0.5 $unitLabel" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.Remove,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1 && cleaned.length <= 6) {
                            weightInput = cleaned
                        }
                    },
                    singleLine = true,
                    label = { Text("Weight ($unitLabel)") },
                    isError = isWeightError,
                    supportingText = if (isWeightError) {
                        { Text("Enter ${minVal.toInt()}–${maxVal.toInt()} $unitLabel") }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_log_weight_input"),
                )

                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap) { stepBy(0.5) }
                        .semantics { contentDescription = "Increase weight by 0.5 $unitLabel" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            ZyqonPrimaryActionButton(
                text = "Save weight",
                enabled = isValidWeight,
                onClick = {
                    val parsed = parsedDisplay?.takeIf { it in minVal..maxVal } ?: return@ZyqonPrimaryActionButton
                    val weightKg = (if (useMetric) parsed else parsed / KG_TO_LB).coerceIn(35.0, 200.0)
                    onLogWeight(((weightKg * 10.0).roundToInt() / 10.0))
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_log_weight_save"),
            )
        }
    }
}

private fun formatWeightShort(value: Double): String {
    val rounded = (value * 10.0).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}

private fun formatShortDuration(seconds: Int): String = when {
    seconds >= 60 && seconds % 60 == 0 -> "${seconds / 60}m"
    seconds >= 60 -> "${seconds / 60}m ${seconds % 60}s"
    else -> "${seconds}s"
}
