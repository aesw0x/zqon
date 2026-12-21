package com.aeswox.zqon.ui.components

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedBottomNavigation
import com.aeswox.frostedjelly.core.components.FrostedNavItem
import com.aeswox.frostedjelly.core.components.FrostedNavigationIcons
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

enum class ZyqonTab(
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    Home(
        labelRes = R.string.nav_home,
        selectedIcon = FrostedNavigationIcons.HomeFilled,
        unselectedIcon = FrostedNavigationIcons.Home,
        tag = "nav_tab_home",
    ),
    Workouts(
        labelRes = R.string.nav_workouts,
        selectedIcon = ZyqonIcons.WorkoutsFilled,
        unselectedIcon = ZyqonIcons.WorkoutsOutlined,
        tag = "nav_tab_workouts",
    ),
    Nutrition(
        labelRes = R.string.nav_nutrition,
        selectedIcon = ZyqonIcons.NutritionFilled,
        unselectedIcon = ZyqonIcons.NutritionOutlined,
        tag = "nav_tab_nutrition",
    ),
    Mindfulness(
        labelRes = R.string.nav_mindfulness,
        selectedIcon = ZyqonIcons.MindfulnessFilled,
        unselectedIcon = ZyqonIcons.MindfulnessOutlined,
        tag = "nav_tab_mindfulness",
    ),
}

@Composable
fun ZyqonFloatingNavBar(
    currentTab: ZyqonTab,
    onTabSelected: (ZyqonTab) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
) {
    val navItems = ZyqonTab.entries.map { tab ->
        FrostedNavItem(
            icon = tab.unselectedIcon,
            selectedIcon = tab.selectedIcon,
            contentDescription = stringResource(tab.labelRes),
            testTag = tab.tag,
        )
    }

    FrostedBottomNavigation(
        items = navItems,
        currentTab = currentTab.ordinal,
        onTabSelected = { index -> onTabSelected(ZyqonTab.entries[index]) },
        hazeState = hazeState,
        modifier = modifier
            .widthIn(max = 460.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = FrostedSpacing.pageGutter,
                end = FrostedSpacing.pageGutter,
                bottom = FrostedSpacing.sm,
            )
            .testTag("zyqon_floating_nav_bar"),
    )
}

@Composable
fun ZyqonFloatingNavRail(
    currentTab: ZyqonTab,
    onTabSelected: (ZyqonTab) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    tintAlpha: Float = 0.4f,
    noiseFactor: Float = 0.06f,
) {
    val tabs = ZyqonTab.entries
    val reducedMotion = rememberFrostedReducedMotion()
    val railInteractionSource = remember { MutableInteractionSource() }
    val tabInteractionSources = remember(tabs.size) {
        List(tabs.size) { MutableInteractionSource() }
    }
    val anyTabPressed = tabInteractionSources.map { it.collectIsPressedAsState().value }.any { it }
    val railPressed by railInteractionSource.collectIsPressedAsState()
    val railScale by animateFloatAsState(
        targetValue = if ((railPressed || anyTabPressed) && !reducedMotion) 0.96f else 1f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        },
        label = "navRailScale",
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

    val totalHeight = RailVerticalPadding * 2 + RailItemHeight * tabs.size
    val targetOffsetY = RailVerticalPadding + RailItemHeight * (currentTab.ordinal + 0.5f) - RailPillSize / 2
    val animatedOffsetY by animateDpAsState(
        targetValue = targetOffsetY,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        },
        label = "navRailPillOffsetY",
    )

    val haptics = rememberFrostedHaptics()

    Box(
        modifier = modifier
            .width(RailWidth)
            .height(totalHeight)
            .clip(shape)
            .graphicsLayer {
                scaleX = railScale
                scaleY = railScale
            }
            .clickable(
                interactionSource = railInteractionSource,
                indication = null,
                onClick = {},
            )
            .testTag("zyqon_floating_nav_rail"),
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

        Box(
            modifier = Modifier
                .offset(y = animatedOffsetY)
                .align(Alignment.TopCenter)
                .size(RailPillSize)
                .background(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f),
                    shape = CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = RailVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = currentTab == tab
                val interactionSource = tabInteractionSources[index]
                val iconTint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    },
                    animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessLow),
                    label = "navRailIconTint_${tab.name}",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected && !reducedMotion) 1.05f else 1f,
                    animationSpec = if (reducedMotion) {
                        snap()
                    } else {
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        )
                    },
                    label = "navRailIconScale_${tab.name}",
                )
                val label = stringResource(tab.labelRes)

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RailItemHeight)
                        .jelly(interactionSource, scaleDownTo = 0.88f)
                        .selectable(
                            selected = selected,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                if (!selected) {
                                    haptics.perform(FrostedHapticType.Selection)
                                }
                                onTabSelected(tab)
                            },
                        )
                        .semantics {
                            this.contentDescription = label
                        }
                        .testTag(tab.tag),
                ) {
                    Crossfade(
                        targetState = selected,
                        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 200),
                        label = "navRailIconCrossfade_${tab.name}",
                    ) { isSelected ->
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier
                                .size(RailIconSize)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                    }
                }
            }
        }
    }
}

private val RailWidth = 64.dp
private val RailVerticalPadding = 16.dp
private val RailItemHeight = 56.dp
private val RailPillSize = 44.dp
private val RailIconSize = 24.dp
