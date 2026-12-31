package com.aeswox.zqon.ui.session

import android.graphics.Bitmap
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.PostWorkoutMood
import com.aeswox.zqon.data.SessionPersonalRecord
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatPersonalRecordDelta
import com.aeswox.zqon.data.formatVolume
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonAnatomicalMuscleMap
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WorkoutCompleteScreen(
    summary: CompletedWorkoutLog,
    onDoneHome: () -> Unit,
    modifier: Modifier = Modifier,
    useMetricUnits: Boolean = true,
    selectedMood: PostWorkoutMood? = summary.mood,
    onSelectMood: (PostWorkoutMood?) -> Unit = {},
    athleteGender: AthleteGender = AthleteGender.Male,
    exerciseLookup: (String) -> ExerciseDefinition? = { null },
    darkTheme: Boolean = false,
    personalRecords: List<SessionPersonalRecord> = emptyList(),
) {
    val context = LocalContext.current
    val reducedMotion = rememberFrostedReducedMotion()
    val haptics = rememberFrostedHaptics()
    var revealed by remember { mutableStateOf(reducedMotion) }
    var showShareSheet by remember { mutableStateOf(false) }
    var shareDarkTheme by remember(darkTheme) { mutableStateOf(darkTheme) }
    var shareError by remember { mutableStateOf<String?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewRenderedDark by remember { mutableStateOf<Boolean?>(null) }
    var isSharing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        revealed = true
        haptics.perform(FrostedHapticType.Milestone)
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.7f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "completeHeroScale",
    )

    val sessionActivations = remember(summary, exerciseLookup) {
        if (summary.exerciseSets.isNotEmpty()) {
            val acc = mutableMapOf<Int, Float>()
            summary.exerciseSets.forEach { (exerciseId, rawSets) ->
                val def = exerciseLookup(exerciseId) ?: return@forEach
                val scale = (rawSets.coerceAtLeast(1) / 4f).coerceIn(0.45f, 1f)
                ZyqonMuscleCatalog.activationsForExercise(def).forEach { (muscleId, weight) ->
                    val next = (weight * scale).coerceIn(0f, 1f)
                    acc[muscleId] = maxOf(acc[muscleId] ?: 0f, next)
                }
            }
            if (acc.isNotEmpty()) acc else ZyqonMuscleCatalog.activationsFromMuscleNames(summary.muscles)
        } else {
            ZyqonMuscleCatalog.activationsFromMuscleNames(summary.muscles)
        }
    }

    var mapPose by rememberSaveable(summary.id) {
        mutableStateOf(ZyqonMuscleCatalog.preferredPoseForMuscles(summary.muscles))
    }

    LaunchedEffect(showShareSheet, shareDarkTheme, summary.id, personalRecords, sessionActivations, athleteGender, useMetricUnits) {
        if (showShareSheet) {
            shareError = null
            if (previewRenderedDark != shareDarkTheme) {
                previewBitmap = null
            }
            val rendered = withContext(Dispatchers.Default) {
                renderWorkoutShareCardBitmap(
                    context = context,
                    summary = summary,
                    personalRecords = personalRecords,
                    activations = sessionActivations,
                    gender = athleteGender,
                    useMetricUnits = useMetricUnits,
                    darkTheme = shareDarkTheme,
                )
            }
            previewBitmap = rendered
            previewRenderedDark = shareDarkTheme
        } else {
            previewBitmap = null
            previewRenderedDark = null
            isSharing = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("workout_complete_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = FrostedSpacing.pageGutter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(top = FrostedSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.Close,
                    contentDescription = "Close summary",
                    onClick = onDoneHome,
                )
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.Share,
                    contentDescription = "Share workout card",
                    onClick = { showShareSheet = true },
                    modifier = Modifier.testTag("workout_complete_share_button"),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .physicsBounceOverscroll()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = FrostedSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .graphicsLayer {
                                scaleX = badgeScale
                                scaleY = badgeScale
                            }
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = ZyqonIcons.Check,
                            contentDescription = "Session complete",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(FrostedSpacing.xxs))
                    Text(
                        text = summary.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(summary.category.labelRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (personalRecords.isNotEmpty()) {
                        ZyqonInfoBadge(
                            text = if (personalRecords.size == 1) "1 new PR" else "${personalRecords.size} new PRs",
                            highlighted = true,
                        )
                    }
                }

                if (personalRecords.isNotEmpty()) {
                    FrostedQuietCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("workout_complete_pr_card"),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Text(
                                text = "Personal records",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            personalRecords.forEachIndexed { idx, pr ->
                                val bestText = if (pr.trackingMode == ExerciseTrackingMode.TimeBased) {
                                    formatDurationCompact(pr.repsOrSeconds)
                                } else {
                                    val wLabel = if (pr.weightKg > 0.0) {
                                        formatWeight(pr.weightKg, useMetricUnits)
                                    } else {
                                        "BW"
                                    }
                                    "$wLabel × ${pr.repsOrSeconds}"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pr.exerciseName,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = bestText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    ZyqonInfoBadge(
                                        text = formatPersonalRecordDelta(pr, useMetricUnits),
                                        highlighted = true,
                                    )
                                }
                                if (idx < personalRecords.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                }
                            }
                        }
                    }
                }

                FrostedQuietCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                        ) {
                            CompleteStatItem(
                                value = "${summary.durationMinutes}m",
                                label = "Duration",
                                emphasized = true,
                                modifier = Modifier.weight(1f),
                            )
                            CompleteStatItem(
                                value = "${summary.setsCompleted}",
                                label = "Sets",
                                modifier = Modifier.weight(1f),
                            )
                            CompleteStatItem(
                                value = "${summary.calories}",
                                label = "Est. kcal",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (summary.totalVolumeKg > 0.0) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("workout_complete_volume_row"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Total volume",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FrostedNumberPopInText(
                                    value = formatVolume(summary.totalVolumeKg, useMetricUnits),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        if (sessionActivations.isNotEmpty()) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ZyqonAnatomicalMuscleMap(
                                    gender = athleteGender,
                                    pose = mapPose,
                                    activations = sessionActivations,
                                    accessibleSummary = "Muscles worked: ${summary.muscles.joinToString(", ")}",
                                    interactive = false,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                ZyqonCompactActionPill(
                                    label = if (mapPose == AthletePose.Front) "Front" else "Back",
                                    icon = ZyqonIcons.SwapHoriz,
                                    onClick = {
                                        mapPose = if (mapPose == AthletePose.Front) AthletePose.Back else AthletePose.Front
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .semantics {
                                            contentDescription = "Switch to ${if (mapPose == AthletePose.Front) "back" else "front"} muscle view"
                                        }
                                        .testTag("workout_complete_pose_toggle"),
                                )
                            }
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                            Text(
                                text = "Muscles worked",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            ) {
                                summary.muscles.forEach { muscle ->
                                    ZyqonInfoBadge(text = muscle, highlighted = false)
                                }
                            }
                        }
                    }
                }

                FrostedQuietCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workout_complete_mood_card"),
                    contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                        Text(
                            text = "How do you feel?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        ) {
                            PostWorkoutMood.entries.forEach { mood ->
                                ZyqonFilterChip(
                                    label = mood.label,
                                    selected = selectedMood == mood,
                                    onClick = {
                                        onSelectMood(if (selectedMood == mood) null else mood)
                                    },
                                    modifier = Modifier.testTag("workout_mood_${mood.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(bottom = FrostedSpacing.md),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                ZyqonSecondaryPillButton(
                    text = "Share workout",
                    leadingIcon = ZyqonIcons.Share,
                    onClick = { showShareSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workout_complete_share_cta"),
                )
                ZyqonPrimaryActionButton(
                    text = "Back to Home",
                    onClick = onDoneHome,
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("workout_complete_done_button"),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = if (showShareSheet) Unit else null,
        onDismissRequest = { showShareSheet = false },
    ) {
        ZyqonSheetContainer(
            title = "Share workout card",
            primaryActionText = if (isSharing) "Preparing…" else "Share image",
            primaryActionTestTag = "workout_share_confirm_button",
            primaryActionHaptic = FrostedHapticType.Confirm,
            onPrimaryAction = {
                if (isSharing) return@ZyqonSheetContainer
                isSharing = true
                shareError = null
                val targetDark = shareDarkTheme
                val cached = previewBitmap?.takeIf { previewRenderedDark == targetDark }
                coroutineScope.launch {
                    val uriResult = runCatching {
                        withContext(Dispatchers.IO) {
                            val bmp = cached ?: renderWorkoutShareCardBitmap(
                                context = context,
                                summary = summary,
                                personalRecords = personalRecords,
                                activations = sessionActivations,
                                gender = athleteGender,
                                useMetricUnits = useMetricUnits,
                                darkTheme = targetDark,
                            )
                            writeWorkoutShareCardUri(context, bmp)
                        }
                    }
                    isSharing = false
                    uriResult.onSuccess { uri ->
                        runCatching { launchWorkoutShareChooser(context, uri) }
                            .onSuccess { showShareSheet = false }
                            .onFailure { shareError = "Unable to open share sheet. Try again." }
                    }.onFailure {
                        shareError = "Unable to prepare share image. Try again."
                    }
                }
            },
        ) {
            ZyqonSegmentedToggle(
                options = listOf("Light", "Dark"),
                selectedIndex = if (shareDarkTheme) 1 else 0,
                onSelected = { idx -> shareDarkTheme = idx == 1 },
                modifier = Modifier.testTag("workout_share_theme_toggle"),
            )

            val bmp = previewBitmap
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(FrostedRadius.medium))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Workout share card preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = "Rendering card…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (shareError != null) {
                Text(
                    text = shareError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun CompleteStatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        FrostedNumberPopInText(
            value = value,
            style = if (emphasized) {
                MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                )
            } else {
                MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                )
            },
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
