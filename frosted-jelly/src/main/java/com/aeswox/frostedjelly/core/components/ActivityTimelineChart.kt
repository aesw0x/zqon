package com.aeswox.frostedjelly.core.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

data class FrostedChartEntry(
    val label: String,
    val value: Long,
)

@Composable
fun FrostedActivityTimelineChart(
    entries: List<FrostedChartEntry>,
    rangeLabel: String,
    modifier: Modifier = Modifier,
    animationKey: Any = rangeLabel,
    title: String = "Activity Timeline",
    unitLabel: String = "minutes",
    showHeader: Boolean = true,
    showValues: Boolean = false,
    chartHeight: Dp = 256.dp,
    trailingBadge: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val maxValue = entries.maxOfOrNull { it.value }?.takeIf { it > 0L } ?: 1L
    val accessibleSummary = if (entries.isEmpty()) {
        "$rangeLabel $title: no data"
    } else {
        "$rangeLabel $title: " + entries.joinToString { "${it.label}, ${it.value} $unitLabel" }
    }
    val animatedProgress = remember(animationKey, reducedMotion) {
        Animatable(if (reducedMotion) 1f else 0f)
    }

    LaunchedEffect(animationKey, reducedMotion) {
        if (reducedMotion) {
            animatedProgress.snapTo(1f)
        } else {
            animatedProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val cardModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FrostedRadius.large))
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = 0.95f,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier.fillMaxWidth()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showHeader) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (trailingBadge != null) {
                    trailingBadge()
                } else {
                    Text(
                        text = rangeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(FrostedSpacing.md))
        }

        val barsHeight = if (footer != null) {
            (chartHeight - FrostedSpacing.pageGutter * 2).coerceAtLeast(100.dp)
        } else {
            chartHeight
        }

        FrostedQuietCard(
            modifier = cardModifier
                .then(if (footer == null) Modifier.height(chartHeight) else Modifier)
                .clearAndSetSemantics {
                    contentDescription = accessibleSummary
                },
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            BoxWithConstraints(
                modifier = if (footer == null) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(barsHeight)
                },
            ) {
                val spacing = FrostedSpacing.xs
                val itemCount = entries.size
                if (itemCount == 0) return@BoxWithConstraints

                val itemWidth = if (itemCount <= 7) {
                    (maxWidth - spacing * (itemCount - 1)) / itemCount
                } else {
                    val minItemWidth = FrostedSpacing.xxl
                    val requiredWidth = (minItemWidth + spacing) * itemCount - spacing
                    if (requiredWidth > maxWidth) {
                        minItemWidth
                    } else {
                        (maxWidth - spacing * (itemCount - 1)) / itemCount
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    entries.forEach { entry ->
                        val heightFraction = (
                            (entry.value.toFloat() / maxValue).coerceIn(0.04f, 1f) *
                                animatedProgress.value
                            )
                        val opacity = if (entry.value <= 0L) {
                            0.15f
                        } else {
                            (heightFraction * 0.85f + 0.15f).coerceIn(0.15f, 1f)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .width(itemWidth)
                                .fillMaxHeight(),
                        ) {
                            if (showValues) {
                                Text(
                                    text = entry.value.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.height(FrostedSpacing.xxs))
                            }
                            Box(
                                contentAlignment = Alignment.BottomCenter,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.6f)
                                        .fillMaxHeight(heightFraction)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = opacity),
                                        ),
                                )
                            }
                            Spacer(modifier = Modifier.height(FrostedSpacing.xs))
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(modifier = Modifier.height(FrostedSpacing.md))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
                Spacer(modifier = Modifier.height(FrostedSpacing.md))
                footer()
            }
        }
    }
}
