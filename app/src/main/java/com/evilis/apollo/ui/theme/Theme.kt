package com.evilis.apollo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = BrandPale,
    onPrimaryContainer = Brand,
    background = AppBackground,
    onBackground = AppForeground,
    surface = Color.White,
    onSurface = AppForeground,
    surfaceVariant = Track,
    onSurfaceVariant = AppMuted,
    outline = AppBorder,
    outlineVariant = AppBorder,
    error = Ruim,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8EA6FF),
    onPrimary = DarkBackground,
    primaryContainer = Color(0xFF16204A),
    onPrimaryContainer = DarkForeground,
    background = DarkBackground,
    onBackground = DarkForeground,
    surface = DarkSurface,
    onSurface = DarkForeground,
    surfaceVariant = DarkBorder,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFFF6B6B),
)

@Composable
fun ApolloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
