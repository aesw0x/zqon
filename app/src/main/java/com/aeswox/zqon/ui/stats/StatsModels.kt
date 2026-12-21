package com.aeswox.zqon.ui.stats

import androidx.compose.runtime.Immutable

@Immutable
data class MuscleSplitEntry(
    val id: String,
    val label: String,
    val valueLabel: String,
    val progressFraction: Float,
    val emphasized: Boolean = false,
    val empty: Boolean = false,
)
