package com.aeswox.frostedjelly.core.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import kotlinx.coroutines.launch

data class FrostedMorphingMenuItem(
    val label: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun FrostedMorphingOverflowMenu(
    items: List<FrostedMorphingMenuItem>,
    modifier: Modifier = Modifier,
    contentDescription: String = "More options",
    tint: Color = MaterialTheme.colorScheme.onSurface,
    immersive: Boolean = false,
    immersiveAccent: Color = Color.White,
    reducedMotion: Boolean = false,
) {
    val reduceMotion = reducedMotion || rememberFrostedReducedMotion()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var isVisible by remember { mutableStateOf(false) }
    var isOpen by remember { mutableStateOf(false) }

    val anchorSize = FrostedSize.minimumTouchTarget
    val menuWidth = 183.dp
    val menuHeight = (items.size * 52 + 16).dp
        .coerceAtMost(configuration.screenHeightDp.dp * 0.75f)
    val overflowPadding = 16.dp
    val outerWidth = menuWidth + overflowPadding * 2
    val outerHeight = menuHeight + overflowPadding * 2

    fun openMenu() {
        if (isVisible || items.isEmpty()) return
        isVisible = true
        isOpen = true
        scope.launch {
            if (reduceMotion) {
                progress.snapTo(1f)
            } else {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    fun dismissMenu(onFinished: (() -> Unit)? = null) {
        if (!isOpen) return
        isOpen = false
        scope.launch {
            if (reduceMotion) {
                progress.snapTo(0f)
            } else {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 1.0f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            isVisible = false
            onFinished?.invoke()
        }
    }

    val rawProgress = progress.value
    val clampedProgress = rawProgress.coerceIn(0f, 1f)
    val popupAlpha = if (clampedProgress >= 0.5f) {
        1f
    } else {
        val t = clampedProgress / 0.5f
        t * t * (3f - 2f * t)
    }
    val contentAlpha = ((clampedProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
    val contentOffsetPx = with(density) { 10.dp.toPx() } * (1f - contentAlpha)
    val triggerBackground = if (immersive) {
        Color.White.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
    }

    Box(
        modifier = modifier.size(anchorSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(anchorSize)
                .clip(CircleShape)
                .background(triggerBackground)
                .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap) {
                    openMenu()
                }
                .semantics {
                    stateDescription = if (isOpen) "Expanded" else "Collapsed"
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = HugeIcons.MoreVert,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }

        if (isVisible) {
            Popup(
                alignment = Alignment.TopEnd,
                onDismissRequest = { dismissMenu() },
                properties = PopupProperties(focusable = true),
            ) {
                Box(
                    modifier = Modifier
                        .size(outerWidth, outerHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            dismissMenu()
                        },
                    contentAlignment = Alignment.TopEnd,
                ) {
                    MorphingMenuSurface(
                        progress = rawProgress,
                        popupAlpha = popupAlpha,
                        contentAlpha = contentAlpha,
                        contentOffsetPx = contentOffsetPx,
                        items = items,
                        immersive = immersive,
                        immersiveAccent = immersiveAccent,
                        anchorSize = anchorSize,
                        menuWidth = menuWidth,
                        menuHeight = menuHeight,
                        onItemClick = { item -> dismissMenu { item.onClick() } },
                    )
                }
            }
        }
    }
}

@Composable
private fun MorphingMenuSurface(
    progress: Float,
    popupAlpha: Float,
    contentAlpha: Float,
    contentOffsetPx: Float,
    items: List<FrostedMorphingMenuItem>,
    immersive: Boolean,
    immersiveAccent: Color,
    anchorSize: Dp,
    menuWidth: Dp,
    menuHeight: Dp,
    onItemClick: (FrostedMorphingMenuItem) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scrollState = rememberScrollState()
    val clampedProgress = progress.coerceIn(0f, 1f)
    val currentWidth = lerp(anchorSize, menuWidth, progress)
    val currentHeight = lerp(anchorSize, menuHeight, progress)
    val currentCorner = lerp(anchorSize / 2, 20.dp, clampedProgress)
    val currentElevation = lerp(0.dp, 12.dp, clampedProgress) * popupAlpha
    val shape = RoundedCornerShape(currentCorner)
    val surfaceColor = if (immersive) {
        immersiveAccent
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderBaseColor = if (immersive) Color.White else MaterialTheme.colorScheme.outlineVariant
    val borderBaseAlpha = if (immersive) 0.25f else 0.35f
    val borderColor = borderBaseColor.copy(alpha = borderBaseAlpha * popupAlpha)

    Surface(
        modifier = Modifier
            .size(currentWidth, currentHeight)
            .graphicsLayer {
                alpha = popupAlpha
            }
            .shadow(
                elevation = currentElevation,
                shape = shape,
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {},
        shape = shape,
        color = surfaceColor,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(8.dp)
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffsetPx
                    },
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEach { item ->
                    MorphingMenuItemRow(
                        item = item,
                        immersive = immersive,
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MorphingMenuItemRow(
    item: FrostedMorphingMenuItem,
    immersive: Boolean,
    onClick: () -> Unit,
) {
    val textColor = when {
        item.destructive && immersive -> Color(0xFFFFB4AB)
        item.destructive -> MaterialTheme.colorScheme.error
        immersive -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val iconTint = when {
        item.destructive -> textColor
        immersive -> Color.White.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .clip(RoundedCornerShape(20.dp))
            .jellyClick(
                role = Role.Button,
                haptic = if (item.destructive) FrostedHapticType.Reject else FrostedHapticType.Tap,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
