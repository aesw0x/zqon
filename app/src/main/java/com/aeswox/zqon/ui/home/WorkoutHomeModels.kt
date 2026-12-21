package com.aeswox.zqon.ui.home

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class QuickWorkoutItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
)
