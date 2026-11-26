package com.example.relay.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RelayDarkColorScheme = darkColorScheme(
    primary = RelayPalette.primary,
    onPrimary = RelayPalette.background,
    secondary = RelayPalette.textSecondary,
    tertiary = RelayPalette.accent,
    background = RelayPalette.background,
    onBackground = RelayPalette.textPrimary,
    surface = RelayPalette.surface,
    onSurface = RelayPalette.textPrimary,
    surfaceVariant = RelayPalette.surfaceElevated,
    onSurfaceVariant = RelayPalette.textSecondary,
    outline = RelayPalette.outline)

@Composable
fun RelayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RelayDarkColorScheme,
        content = content
    )
}