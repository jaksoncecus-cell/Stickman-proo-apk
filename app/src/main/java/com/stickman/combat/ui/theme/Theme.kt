package com.stickman.combat.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF050508)
val DarkSurface = Color(0xFF0F172A)
val DarkSurfaceVariant = Color(0xFF1E293B)
val GoldPrimary = Color(0xFFFBBF24)
val CyanAccent = Color(0xFF38BDF8)
val RedAccent = Color(0xFFEF4444)
val GreenAccent = Color(0xFF22C55E)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF050508),
    primaryContainer = Color(0xFFB45309),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = CyanAccent,
    onSecondary = Color(0xFF050508),
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = RedAccent,
    onError = Color.White
)

@Composable
fun StickmanCombatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
