package com.aeswox.frostedjelly.core.theme

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FrostedJellyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) FrostedJellyDarkColors else FrostedJellyLightColors

    CompositionLocalProvider(
        LocalOverscrollFactory provides null,
        LocalRippleConfiguration provides null,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = FrostedJellyTypography,
            content = content,
        )
    }
}
