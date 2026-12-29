package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CodeVerseColorScheme = darkColorScheme(
    primary = CrescentCyan,
    onPrimary = DeepNightInk,
    primaryContainer = CrescentCyanContainer,
    onPrimaryContainer = TextPrimary,
    secondary = TempleGold,
    onSecondary = GoldOnDark,
    secondaryContainer = TempleGoldContainer,
    onSecondaryContainer = TempleGoldBright,
    tertiary = MysticViolet,
    onTertiary = VoidObsidian,
    tertiaryContainer = MysticVioletContainer,
    onTertiaryContainer = TextPrimary,
    background = MidnightCanvas,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = SlateContainerHigh,
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle,
    error = ErrorCrimson,
    onError = VoidObsidian,
    errorContainer = ErrorContainerDark,
    onErrorContainer = TextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CodeVerseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CodeVerseColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
