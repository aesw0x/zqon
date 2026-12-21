package com.aeswox.zqon.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.updater.UpdateDownloadState
import com.aeswox.zqon.updater.UpdateResult
import com.aeswox.zqon.updater.ZyqonUpdateManager

@Composable
fun ZyqonUpdaterOverlay(
    isVisible: Boolean,
    updateResult: UpdateResult,
    downloadState: UpdateDownloadState,
    onDismiss: () -> Unit,
    onUpdateClick: (UpdateResult.UpdateAvailable) -> Unit,
    onInstallClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val canDismissByBackdrop = downloadState !is UpdateDownloadState.Downloading &&
        updateResult !is UpdateResult.Checking

    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = fadeIn(tween(if (reducedMotion) 120 else 260)),
        exit = fadeOut(tween(if (reducedMotion) 100 else 180)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    if (canDismissByBackdrop) onDismiss()
                }
                .padding(horizontal = FrostedSpacing.pageGutter),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = if (reducedMotion) {
                    fadeIn(tween(120))
                } else {
                    fadeIn(tween(260)) + slideInVertically(
                        initialOffsetY = { it / 5 },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                },
                exit = if (reducedMotion) {
                    fadeOut(tween(100))
                } else {
                    fadeOut(tween(180)) + slideOutVertically(
                        targetOffsetY = { it / 6 },
                        animationSpec = tween(180),
                    )
                },
            ) {
                Surface(
                    shape = RoundedCornerShape(FrostedRadius.large),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .heightIn(max = 520.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {}
                        .animateContentSize(
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                    ) {
                        when (updateResult) {
                            UpdateResult.Checking -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = FrostedSpacing.xl),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(40.dp),
                                        strokeWidth = 3.dp,
                                    )
                                    Text(
                                        text = "Checking for updates...",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }

                            UpdateResult.NoUpdate -> {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                    Text(
                                        text = "You're Up to Date",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "You are running the latest version of zqon.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ZyqonPrimaryActionButton(
                                    text = "Done",
                                    onClick = onDismiss,
                                )
                            }

                            is UpdateResult.Error -> {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                    Text(
                                        text = "Update Check Failed",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = updateResult.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ZyqonPrimaryActionButton(
                                    text = "Dismiss",
                                    onClick = onDismiss,
                                )
                            }

                            is UpdateResult.UpdateAvailable -> {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                                    Text(
                                        text = "Update Available",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Version ${updateResult.version} is ready to install",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                val cleanedNotes = remember(updateResult.changelog) {
                                    ZyqonUpdateManager.cleanReleaseChangelog(updateResult.changelog)
                                }
                                if (cleanedNotes.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState()),
                                    ) {
                                        Text(
                                            text = parseUpdateMarkdown(cleanedNotes),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 22.sp,
                                        )
                                    }
                                }

                                when (downloadState) {
                                    UpdateDownloadState.Idle -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            ZyqonSecondaryPillButton(
                                                text = "Later",
                                                onClick = onDismiss,
                                                modifier = Modifier.weight(1f),
                                            )
                                            ZyqonPrimaryActionButton(
                                                text = "Update",
                                                onClick = { onUpdateClick(updateResult) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    is UpdateDownloadState.Downloading -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                        ) {
                                            LinearProgressIndicator(
                                                progress = { downloadState.progress.coerceIn(0f, 1f) },
                                                color = MaterialTheme.colorScheme.onSurface,
                                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                            )
                                            Text(
                                                text = "Downloading... ${(downloadState.progress * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    UpdateDownloadState.ReadyToInstall -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            ZyqonSecondaryPillButton(
                                                text = "Later",
                                                onClick = onDismiss,
                                                modifier = Modifier.weight(1f),
                                            )
                                            ZyqonPrimaryActionButton(
                                                text = "Install Update",
                                                onClick = onInstallClick,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    is UpdateDownloadState.Failed -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                        ) {
                                            Text(
                                                text = downloadState.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                            ) {
                                                ZyqonSecondaryPillButton(
                                                    text = "Dismiss",
                                                    onClick = onDismiss,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                ZyqonPrimaryActionButton(
                                                    text = "Retry",
                                                    onClick = { onUpdateClick(updateResult) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseUpdateMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    val boldRegex = Regex("\\*\\*(.*?)\\*\\*")
    var cursor = 0
    for (match in boldRegex.findAll(text)) {
        val start = match.range.first
        val end = match.range.last + 1
        append(text.substring(cursor, start))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            append(match.groupValues[1])
        }
        cursor = end
    }
    append(text.substring(cursor))
}
