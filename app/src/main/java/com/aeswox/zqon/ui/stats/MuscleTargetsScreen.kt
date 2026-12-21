package com.aeswox.zqon.ui.stats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion
import com.aeswox.zqon.ui.motion.rememberChartGrowProgress

private const val MinTargetSets = 2
private const val MaxTargetSets = 30

@Composable
fun MuscleTargetsScreen(
    targets: List<MuscleTargetProgress>,
    onBack: () -> Unit,
    onAdjustTarget: (targetId: String, delta: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val totalDone = targets.sumOf { it.completedSets }
    val totalGoal = targets.sumOf { it.targetSets }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("muscle_targets_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.sm,
                bottom = FrostedSpacing.xl + navBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "muscle_targets_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        eyebrow = stringResource(R.string.muscle_targets_eyebrow),
                        title = stringResource(R.string.menu_muscle_targets),
                        onBack = onBack,
                    )
                }
            }

            item(key = "muscle_targets_volume_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    WeeklyVolumeTargetCard(
                        completedSets = totalDone,
                        goalSets = totalGoal,
                    )
                }
            }

            items(targets, key = { it.id }) { target ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    MuscleTargetStepperCard(
                        target = target,
                        onDecrement = { onAdjustTarget(target.id, -1) },
                        onIncrement = { onAdjustTarget(target.id, 1) },
                        modifier = Modifier.testTag("muscle_target_card_${target.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyVolumeTargetCard(
    completedSets: Int,
    goalSets: Int,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val grow by rememberChartGrowProgress()
    val rawFraction = if (goalSets > 0) (completedSets.toFloat() / goalSets).coerceIn(0f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction * grow,
        animationSpec = if (reducedMotion) tween(1) else tween(320, easing = FastOutSlowInEasing),
        label = "weeklyVolumeProgress",
    )

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "Weekly volume: $completedSets of $goalSets sets completed"
            }
            .testTag("muscle_targets_volume_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.muscle_targets_weekly_volume).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$completedSets / $goalSets sets",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            ) {
                if (animatedFraction > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun MuscleTargetStepperCard(
    target: MuscleTargetProgress,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canDecrement = target.targetSets > MinTargetSets
    val canIncrement = target.targetSets < MaxTargetSets
    val goalMet = target.completedSets >= target.targetSets

    FrostedQuietCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            if (goalMet) {
                ZyqonInfoBadge(
                    text = stringResource(R.string.muscle_targets_goal_met),
                    highlighted = true,
                )
            }
            ZyqonStepperRow(
                label = target.muscle,
                subtitle = "${target.completedSets} sets done",
                valueText = "${target.targetSets}",
                canDecrement = canDecrement,
                canIncrement = canIncrement,
                onDecrement = onDecrement,
                onIncrement = onIncrement,
                directInputText = target.targetSets.toString(),
                onDirectInput = { text ->
                    text.toIntOrNull()?.let { parsed ->
                        val delta = parsed.coerceIn(MinTargetSets, MaxTargetSets) - target.targetSets
                        if (delta != 0) {
                            repeat(kotlin.math.abs(delta)) {
                                if (delta > 0) onIncrement() else onDecrement()
                            }
                        }
                    }
                },
            )
        }
    }
}
