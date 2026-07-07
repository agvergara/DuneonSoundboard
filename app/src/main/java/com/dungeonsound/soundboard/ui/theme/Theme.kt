package com.dungeonsound.soundboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DungeonColors = darkColorScheme(
    primary = Ember,
    onPrimary = DeepInk,
    primaryContainer = EmberDark,
    onPrimaryContainer = Parchment,
    secondary = Moss,
    onSecondary = DeepInk,
    background = DeepInk,
    onBackground = Parchment,
    surface = InkSurface,
    onSurface = Parchment,
    surfaceVariant = InkSurfaceHigh,
    onSurfaceVariant = Parchment,
    error = Blood,
    onError = Parchment,
)

@Composable
fun DungeonSoundboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DungeonColors,
        typography = AppTypography,
        content = content,
    )
}
