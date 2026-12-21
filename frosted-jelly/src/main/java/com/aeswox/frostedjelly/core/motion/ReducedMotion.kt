package com.aeswox.frostedjelly.core.motion

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

val LocalFrostedReducedMotionOverride = compositionLocalOf { false }

@Composable
fun rememberFrostedReducedMotion(): Boolean {
    if (LocalFrostedReducedMotionOverride.current) return true
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f) <= 0.05f
    }
}
