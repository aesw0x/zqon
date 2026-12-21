package com.aeswox.zqon.ui.session

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.PostWorkoutMood
import com.aeswox.zqon.data.formatVolume
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutCompleteScreen(
    summary: CompletedWorkoutLog,
    onDoneHome: () -> Unit,
    modifier: Modifier = Modifier,
    useMetricUnits: Boolean = true,
    selectedMood: PostWorkoutMood? = summary.mood,
    onSelectMood: (PostWorkoutMood?) -> Unit = {},
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val haptics = rememberFrostedHaptics()
    var revealed by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(Unit) {
        revealed = true
        haptics.perform(FrostedHapticType.Milestone)
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.7f,
        animationSpec = if (reducedMotion) {
            androidx.compose.animation.core.snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "completeHeroScale",
    )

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
                horizontalArrangement = Arrangement.Start,
            ) {
                ZyqonCircleIconButton(
                    icon = ZyqonIcons.Close,
                    contentDescription = "Close summary",
                    onClick = onDoneHome,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .physicsBounceOverscroll()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = FrostedSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.lg, Alignment.CenterVertically),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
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
                            modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(FrostedSpacing.xs))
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
                                    text = "Total Volume",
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(bottom = FrostedSpacing.md),
            ) {
                ZyqonPrimaryActionButton(
                    text = "Back to Home",
                    onClick = onDoneHome,
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("workout_complete_done_button"),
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
            color = if (emphasized) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
