package com.aeswox.zqon.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * True when the app window is wide enough and landscape-oriented to comfortably
 * display a two-pane layout (e.g., pinned body map on the left, content on the right).
 */
fun isLandscapeTwoPane(maxWidth: Dp, maxHeight: Dp): Boolean =
    maxWidth >= 560.dp && maxWidth > maxHeight

/**
 * Horizontal clearance reserved at the start edge for the floating vertical navigation rail.
 */
val ZyqonNavRailClearance: Dp = 88.dp

/**
 * CompositionLocal indicating whether root navigation uses the landscape floating vertical rail.
 */
val LocalZyqonUseNavRail = staticCompositionLocalOf { false }
