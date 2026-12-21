package com.aeswox.frostedjelly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedCalendarCard
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.components.FrostedWavySeekbar
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

private val SampleWeeklyListening = listOf(
    FrostedChartEntry("Mon", 36L),
    FrostedChartEntry("Tue", 58L),
    FrostedChartEntry("Wed", 0L),
    FrostedChartEntry("Thu", 84L),
    FrostedChartEntry("Fri", 66L),
    FrostedChartEntry("Sat", 112L),
    FrostedChartEntry("Sun", 74L),
)

@Composable
fun HomeScreen(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    trackTitle: String,
    trackArtist: String,
    onTogglePlayback: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTrackOptions: () -> Unit,
    extraBottomClearance: Dp = 0.dp,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = FrostedSpacing.pageGutter),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingsIconButton(onClick = onOpenSettings)
            }

            Spacer(modifier = Modifier.height(FrostedSpacing.sm))

            FrostedQuietCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.lg),
                ) {
                    Text(
                        text = "FROSTED JELLY · INTER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Frosted Jelly",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Calm foundation.",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "A little atmosphere.",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tactile finish.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Quiet surfaces let meaningful content lead.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(FrostedSpacing.xl))

            FrostedActivityTimelineChart(
                entries = SampleWeeklyListening,
                rangeLabel = "Weekly",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            )

            Spacer(modifier = Modifier.height(FrostedSpacing.xl))

            FrostedQuietCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.lg),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = trackTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = trackArtist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HomePlaybackActionButton(
                                icon = HugeIcons.MoreHoriz,
                                contentDescription = "Track options",
                                onClick = onOpenTrackOptions,
                            )
                            HomePlaybackActionButton(
                                icon = if (isPlaying) HugeIcons.Pause else HugeIcons.Play,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                onClick = onTogglePlayback,
                            )
                        }
                    }
                    FrostedWavySeekbar(
                        positionMs = positionMs,
                        durationMs = durationMs,
                        isPlaying = isPlaying,
                        onSeek = onSeek,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(FrostedSpacing.xl))

            FrostedCalendarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
            )

            Spacer(
                modifier = Modifier.height(
                    FrostedSpacing.bottomChromeClearance + navigationBottomInset + extraBottomClearance,
                ),
            )
        }
    }
}

@Composable
private fun HomePlaybackActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Box(
        modifier = Modifier
            .size(FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f))
            .drawBehind {
                if (focused) {
                    drawCircle(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = 0.92f,
                interactionSource = interactionSource,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
        )
    }
}
