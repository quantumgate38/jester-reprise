package com.wakgoxo7.sezhuh.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JesterColors = darkColorScheme(
    primary = BrassGold,
    onPrimary = InkOnGold,
    primaryContainer = DeepBrass,
    onPrimaryContainer = CandleGold,
    secondary = VelvetCrimson,
    onSecondary = TextPrimary,
    tertiary = CandleGold,
    onTertiary = InkOnGold,
    background = BackdropBlack,
    onBackground = TextPrimary,
    surface = StageSurface,
    onSurface = TextPrimary,
    surfaceVariant = StageSurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = BrassGold,
    outlineVariant = TextMuted,
    error = FumbleRed,
    onError = TextPrimary,
    scrim = BackdropBlack
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JesterColors,
        typography = AppTypography,
        content = content
    )
}
