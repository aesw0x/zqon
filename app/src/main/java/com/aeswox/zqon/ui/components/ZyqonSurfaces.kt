package com.aeswox.zqon.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedMorphingOverflowMenu
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import dev.chrisbanes.haze.HazeState
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.zqon.ui.motion.ZyqonMotion

val ZyqonContentMaxWidth: Dp = 520.dp

/**
 * Plain page canvas contract: Frosted Jelly uses warm near-white / true-black backgrounds without glow.
 */
@Composable
fun ZyqonAmbientGlow(
    modifier: Modifier = Modifier,
    size: Dp = 320.dp,
    offsetY: Dp = (-64).dp,
) {
    // Kept as a no-op to preserve pure Frosted Jelly page background contrast.
}

/**
 * Editorial top screen header matching Frosted Jelly demo Settings/Motion/Icons headers.
 */
@Composable
fun ZyqonScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    largeTitle: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            Text(
                text = title,
                style = if (largeTitle) {
                    MaterialTheme.typography.headlineLarge
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (trailing != null) {
            Spacer(modifier = Modifier.width(FrostedSpacing.sm))
            trailing()
        }
    }
}

/**
 * Section heading row matching Frosted Jelly demo Activity Timeline / Home section headers.
 */
@Composable
fun ZyqonSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        when {
            trailingAction != null -> trailingAction()
            trailingText != null -> Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Uppercase compact section eyebrow matching Frosted Jelly's Settings/List section labels.
 */
@Composable
fun ZyqonSectionEyebrow(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/**
 * Interactive FrostedQuietCard with authentic Jelly press spring compression, focus cue, and 32dp clip.
 */
@Composable
fun ZyqonInteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(FrostedSpacing.pageGutter),
    haptic: FrostedHapticType = FrostedHapticType.Tap,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(FrostedRadius.large)
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.Button,
                haptic = haptic,
                onClick = onClick,
            ),
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * Neutral Frosted Jelly capsule badge (e.g. "Plan", "5/8 muscles").
 */
@Composable
fun ZyqonInfoBadge(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val backgroundColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
    }
    val textColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xxs + 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFeatureSettings = "tnum",
            ),
            color = textColor,
        )
    }
}

/**
 * Compact circular icon + tabular numeric readout pill (calories, sets, duration, etc.).
 */
@Composable
fun ZyqonMetricPill(
    icon: ImageVector,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Circular quick-action button with neutral quiet fill, visible focus highlight, and Jelly press.
 */
@Composable
fun ZyqonQuickCircleButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Column(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = FrostedHapticType.Tap,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(FrostedSpacing.section)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                .drawBehind {
                    if (focused) {
                        drawCircle(focusColor)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp),
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

/**
 * Reusable quiet list item card for workout rows, history entries, plans, and sheet lists.
 */
@Composable
fun ZyqonListRowCard(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    eyebrowHighlighted: Boolean = false,
    trailingText: String? = null,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = FrostedSpacing.lg,
        vertical = FrostedSpacing.md,
    ),
    onClick: (() -> Unit)? = null,
) {
    val haptics = rememberFrostedHaptics()
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FrostedRadius.large))
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        modifier.fillMaxWidth()
    }

    FrostedQuietCard(
        modifier = cardModifier,
        contentPadding = contentPadding,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (eyebrow != null) {
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (eyebrowHighlighted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailingText != null) {
                Spacer(modifier = Modifier.width(FrostedSpacing.sm))
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Reusable Frosted Jelly preference switch row matching the demo Settings Appearance card.
 */
@Composable
fun ZyqonSwitchRowCard(
    label: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    switchTestTag: String? = null,
) {
    val haptics = rememberFrostedHaptics()
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FrostedRadius.large))
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.Switch,
                haptic = FrostedHapticType.None,
                onClick = {
                    val next = !checked
                    haptics.performToggle(next)
                    onCheckedChange(next)
                },
            ),
        contentPadding = PaddingValues(
            horizontal = FrostedSpacing.pageGutter,
            vertical = FrostedSpacing.md,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = checked,
                onCheckedChange = { next ->
                    haptics.performToggle(next)
                    onCheckedChange(next)
                },
                modifier = Modifier
                    .semantics { contentDescription = label }
                    .let { base -> if (switchTestTag != null) base.testTag(switchTestTag) else base },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )
        }
    }
}

/**
 * Standard content wrapper for FrostedModalSheet with consistent padding, title/subtitle header,
 * and optional bottom primary action button.
 */
@Composable
fun ZyqonSheetContainer(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    primaryActionText: String? = null,
    primaryActionTestTag: String? = null,
    primaryActionHaptic: FrostedHapticType = FrostedHapticType.PrimaryAction,
    primaryActionEnabled: Boolean = true,
    onPrimaryAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(
                start = FrostedSpacing.pageGutter,
                end = FrostedSpacing.pageGutter,
                top = FrostedSpacing.xs,
                bottom = FrostedSpacing.pageGutter,
            ),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .physicsBounceOverscroll().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            content = content,
        )

        if (primaryActionText != null && onPrimaryAction != null) {
            ZyqonPrimaryActionButton(
                text = primaryActionText,
                onClick = onPrimaryAction,
                enabled = primaryActionEnabled,
                haptic = primaryActionHaptic,
                modifier = if (primaryActionTestTag != null) {
                    Modifier.testTag(primaryActionTestTag)
                } else {
                    Modifier
                },
            )
        }
    }
}

/**
 * Selectable Frosted Jelly category filter pill with 48dp touch target, focus cue, and Jelly press.
 */
@Composable
fun ZyqonFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    }
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "filterChipBackground",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "filterChipText",
    )

    Box(
        modifier = modifier
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .widthIn(min = FrostedSize.minimumTouchTarget)
            .onFocusChanged { focused = it.isFocused }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Tab,
                haptic = if (selected) FrostedHapticType.None else FrostedHapticType.Selection,
                onClick = onClick,
            )
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(backgroundColor, CircleShape)
                .drawBehind {
                    if (focused) {
                        drawRect(focusColor)
                    }
                }
                .padding(horizontal = 14.dp, vertical = FrostedSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact neutral capsule action pill with 48dp touch target, 8dp icon gap, and Jelly press.
 */
@Composable
fun ZyqonCompactActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    haptic: FrostedHapticType = FrostedHapticType.Tap,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Row(
        modifier = modifier
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f), CircleShape)
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCompact,
                role = Role.Button,
                haptic = haptic,
                onClick = onClick,
            )
            .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

/**
 * FrostedQuietCard featured action card (32dp corners, surfaceContainer @ 55%, borderless, shadowless)
 * with demo AnimateButton-style capsule CTA.
 */
@Composable
fun ZyqonFeaturedActionCard(
    title: String,
    subtitle: String,
    durationBadge: String,
    footerMeta: String,
    actionLabel: String,
    actionIcon: ImageVector,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surface
    var ctaFocused by remember { mutableStateOf(false) }
    val ctaFocusColor = surface.copy(alpha = 0.16f)

    FrostedQuietCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                ) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(FrostedSpacing.sm))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onSurface.copy(alpha = 0.09f))
                        .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xxs + 2.dp),
                ) {
                    Text(
                        text = durationBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = onSurface,
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = onSurface.copy(alpha = 0.10f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = footerMeta,
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.width(FrostedSpacing.sm))

                Row(
                    modifier = Modifier
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .onFocusChanged { ctaFocused = it.isFocused }
                        .background(onSurface, CircleShape)
                        .drawBehind {
                            if (ctaFocused) {
                                drawRect(ctaFocusColor)
                            }
                        }
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCompact,
                            role = Role.Button,
                            haptic = FrostedHapticType.PrimaryAction,
                            onClick = onActionClick,
                        )
                        .padding(horizontal = FrostedSpacing.lg, vertical = FrostedSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = null,
                        tint = surface,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = surface,
                    )
                }
            }
        }
    }
}

/**
 * Reusable Frosted Jelly interactive workout/plan row card with 48dp leading circular icon,
 * title/subtitle column, and either a play action circle or trailing chevron.
 */
@Composable
fun ZyqonSessionCard(
    title: String,
    subtitle: String,
    leadingIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: ImageVector = ZyqonIcons.Play,
    showTrailingCircle: Boolean = true,
    onTrailingClick: (() -> Unit)? = null,
    trailingContentDescription: String? = null,
) {
    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(FrostedSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(FrostedSpacing.sm))

            if (showTrailingCircle) {
                var trailingFocused by remember { mutableStateOf(false) }
                val trailingFocusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                Box(
                    modifier = Modifier
                        .size(if (onTrailingClick != null) FrostedSize.minimumTouchTarget else 40.dp)
                        .clip(CircleShape)
                        .then(
                            if (onTrailingClick != null) {
                                Modifier
                                    .onFocusChanged { trailingFocused = it.isFocused }
                                    .drawBehind {
                                        if (trailingFocused) {
                                            drawCircle(trailingFocusColor)
                                        }
                                    }
                                    .jellyClick(
                                        scaleDownTo = ZyqonMotion.PressScaleCircle,
                                        role = Role.Button,
                                        onClick = onTrailingClick,
                                    )
                                    .semantics {
                                        if (trailingContentDescription != null) {
                                            contentDescription = trailingContentDescription
                                        }
                                    }
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun BoxScope.ZyqonFloatingOverflowOverlay(
    items: List<FrostedMorphingMenuItem>,
    hazeState: HazeState,
    topPadding: Dp = FrostedSpacing.pageGutter,
    maxWidth: Dp = ZyqonContentMaxWidth,
    contentDescription: String = "More options",
    testTag: String? = null,
) {
    if (items.isEmpty()) return
    val widthModifier = if (maxWidth != Dp.Unspecified) {
        Modifier.widthIn(max = maxWidth)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .then(widthModifier)
            .statusBarsPadding()
            .padding(top = topPadding, end = FrostedSpacing.pageGutter),
        contentAlignment = Alignment.TopEnd,
    ) {
        FrostedMorphingOverflowMenu(
            items = items,
            hazeState = hazeState,
            contentDescription = contentDescription,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
        )
    }
}
