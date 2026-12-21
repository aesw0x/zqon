package com.aeswox.frostedjelly.core.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val LightBackground = Color(0xFFFCF8F9)
private val LightSurface = Color(0xFFFCF8F9)
private val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
private val LightSurfaceContainerLow = Color(0xFFF7F3F3)
private val LightSurfaceContainer = Color(0xFFF1EDED)
private val LightSurfaceContainerHigh = Color(0xFFEBE7E8)
private val LightSurfaceContainerHighest = Color(0xFFE5E1E2)
private val LightOnSurface = Color(0xFF1C1B1C)
private val LightOnSurfaceVariant = Color(0xFF47464B)
private val LightOutline = Color(0xFF78767C)
private val LightPrimary = Color(0xFF000000)
private val LightOnPrimary = Color(0xFFFFFFFF)
private val LightError = Color(0xFFBA1A1A)
private val LightOnError = Color(0xFFFFFFFF)

private val DarkBackground = Color(0xFF000000)
private val DarkSurface = Color(0xFF0D0D0D)
private val DarkSurfaceContainerLowest = Color(0xFF000000)
private val DarkSurfaceContainerLow = Color(0xFF0D0D0D)
private val DarkSurfaceContainer = Color(0xFF141414)
private val DarkSurfaceContainerHigh = Color(0xFF1E1E1E)
private val DarkSurfaceContainerHighest = Color(0xFF282828)
private val DarkOnSurface = Color(0xFFE8E8E8)
private val DarkOnBackground = Color(0xFFEEEEEE)
private val DarkOnSurfaceVariant = Color(0xFFAAAAAA)
private val DarkOutline = Color(0xFF444444)
private val DarkPrimary = Color(0xFFFFFFFF)
private val DarkOnPrimary = Color(0xFF000000)
private val DarkError = Color(0xFFFF6B6B)
private val DarkOnError = Color(0xFF000000)

val FrostedJellyLightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerHighest,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
)

val FrostedJellyDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHighest,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
)
