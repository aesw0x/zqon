package com.aeswox.frostedjelly.core.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

data class FrostedNavItem(
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val contentDescription: String,
    val testTag: String? = null,
)

@Composable
fun FrostedBottomNavigation(
    currentTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    tintAlpha: Float = 0.4f,
    noiseFactor: Float = 0.06f,
) {
    val defaultItems = remember {
        listOf(
            FrostedNavItem(
                icon = FrostedNavigationIcons.Home,
                selectedIcon = FrostedNavigationIcons.HomeFilled,
                contentDescription = "Home",
            ),
            FrostedNavItem(
                icon = FrostedNavigationIcons.Library,
                selectedIcon = FrostedNavigationIcons.LibraryFilled,
                contentDescription = "Library",
            ),
            FrostedNavItem(
                icon = FrostedNavigationIcons.Icons,
                selectedIcon = FrostedNavigationIcons.IconsFilled,
                contentDescription = "Icons",
            ),
            FrostedNavItem(
                icon = FrostedNavigationIcons.Motion,
                selectedIcon = FrostedNavigationIcons.Motion,
                contentDescription = "Motion",
            ),
        )
    }
    FrostedBottomNavigation(
        items = defaultItems,
        currentTab = currentTab,
        onTabSelected = onTabSelected,
        modifier = modifier,
        hazeState = hazeState,
        tintAlpha = tintAlpha,
        noiseFactor = noiseFactor,
    )
}

@Composable
fun FrostedBottomNavigation(
    items: List<FrostedNavItem>,
    currentTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    tintAlpha: Float = 0.4f,
    noiseFactor: Float = 0.06f,
) {
    if (items.isEmpty()) return

    val rowInteractionSource = remember { MutableInteractionSource() }
    val tabInteractionSources = remember(items.size) {
        List(items.size) { MutableInteractionSource() }
    }
    val anyTabPressed = tabInteractionSources.map { it.collectIsPressedAsState().value }.any { it }
    val rowPressed by rowInteractionSource.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = if (rowPressed || anyTabPressed) {
            0.96f
        } else {
            1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "navigationBarScale",
    )
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val tint = (if (isDark) Color.Black else Color.White).copy(
        alpha = if (isDark) (tintAlpha + 0.3f).coerceAtMost(0.85f) else tintAlpha,
    )
    val shape = RoundedCornerShape(FrostedRadius.full)
    val blurStyle = remember(shape, tint, noiseFactor) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(tint)))
            noiseFactor(noiseFactor)
            blurredEdgeTreatment(BlurredEdgeTreatment(shape))
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(NavigationBarHeight)
            .clip(shape)
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .clickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = {},
            )
            .padding(horizontal = NavigationBarPadding),
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hazeState != null) {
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
                    .background(tint, shape),
            )
        }

        val tabWidth = maxWidth / items.size
        val targetOffset = tabWidth * (currentTab.coerceIn(0, items.lastIndex) + 0.5f) - NavigationPillWidth / 2
        val animatedOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "navigationPillOffset",
        )

        Box(
            modifier = Modifier
                .offset(x = animatedOffset)
                .align(Alignment.CenterStart)
                .size(width = NavigationPillWidth, height = NavigationPillHeight)
                .background(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f),
                    shape = CircleShape,
                ),
        )

        val haptics = rememberFrostedHaptics()
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                NavigationItem(
                    selected = currentTab == index,
                    icon = item.icon,
                    selectedIcon = item.selectedIcon,
                    contentDescription = item.contentDescription,
                    interactionSource = tabInteractionSources[index],
                    modifier = Modifier
                        .weight(1f)
                        .let { base ->
                            if (item.testTag != null) base.testTag(item.testTag) else base
                        },
                    onClick = {
                        if (index != currentTab) {
                            haptics.perform(FrostedHapticType.Selection)
                        }
                        onTabSelected(index)
                    },
                )
            }
        }
    }
}

@Composable
private fun NavigationItem(
    selected: Boolean,
    icon: ImageVector,
    selectedIcon: ImageVector,
    contentDescription: String,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val iconTint by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "navigationIconTint",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "navigationIconScale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .jelly(interactionSource, scaleDownTo = 0.88f)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
            },
    ) {
        Crossfade(
            targetState = selected,
            animationSpec = tween(durationMillis = 200),
            label = "navigationIconCrossfade",
        ) { isSelected ->
            Icon(
                imageVector = if (isSelected) selectedIcon else icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(NavigationIconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }
    }
}

private val NavigationBarHeight = 70.dp
private val NavigationBarPadding = 20.dp
private val NavigationPillWidth = 64.dp
private val NavigationPillHeight = 44.dp
private val NavigationIconSize = 24.dp
