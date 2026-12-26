package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AISagarDarkColorScheme = darkColorScheme(
    primary = SagarCyan,
    onPrimary = TextOnAccent,
    primaryContainer = SagarCyanDim,
    onPrimaryContainer = TextPrimary,
    secondary = StudioCoral,
    onSecondary = TextOnAccent,
    secondaryContainer = StudioCoralDim,
    onSecondaryContainer = TextPrimary,
    tertiary = TrackTextViolet,
    onTertiary = TextOnAccent,
    tertiaryContainer = TrackTextDark,
    onTertiaryContainer = TextPrimary,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianBase,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianPanel,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ObsidianHover,
    outline = StudioBorder,
    outlineVariant = StudioBorderSubtle,
    error = ErrorCrimson,
    onError = TextPrimary,
)

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AISagarTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AISagarDarkColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content,
    )
}
