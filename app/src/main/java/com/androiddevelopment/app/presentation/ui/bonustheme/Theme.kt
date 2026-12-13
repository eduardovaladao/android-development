package com.androiddevelopment.app.presentation.ui.bonustheme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

internal val BonusDarkColorScheme = darkColorScheme(
    primary = lerp(BonusNeonPurple, Color.White, 0.24f),
    onPrimary = BonusNavy,
    primaryContainer = BonusMediumPurple,
    onPrimaryContainer = Color.White,

    secondary = BonusVibrantPurple,
    onSecondary = Color.White,
    secondaryContainer = BonusDarkPurple,
    onSecondaryContainer = Color.White,

    tertiary = BonusAqua,
    onTertiary = BonusNavy,
    tertiaryContainer = BonusDeepBlue,
    onTertiaryContainer = BonusAqua,

    background = BonusNavy,
    onBackground = BonusOnSurface,

    surface = BonusNavy,
    onSurface = BonusOnSurface,
    surfaceContainerLow = BonusDeepBlue,
    surfaceContainer = BonusSlate,
    surfaceContainerHigh = BonusSlate,

    surfaceVariant = BonusSlate,
    onSurfaceVariant = BonusOnSurfaceVariant,

    outline = lerp(BonusVibrantPurple, BonusOnSurfaceVariant, 0.55f),
    outlineVariant = BonusDarkPurple
)

internal val BonusLightColorScheme = lightColorScheme(
    primary = BonusMediumPurple,
    onPrimary = Color.White,
    primaryContainer = lerp(BonusNeonPurple, Color.White, 0.85f),
    onPrimaryContainer = BonusDeepPurple,
    secondary = BonusVibrantPurple,
    onSecondary = Color.White,
    secondaryContainer = lerp(BonusVibrantPurple, Color.White, 0.87f),
    onSecondaryContainer = BonusNavy,
    tertiary = Color(0xFF006754),
    onTertiary = Color.White,
    tertiaryContainer = lerp(BonusAqua, Color.White, 0.68f),
    onTertiaryContainer = BonusSlate,
    background = Color(0xFFF9F7FE),
    onBackground = BonusNavy,
    surface = Color(0xFFF9F7FE),
    onSurface = BonusNavy,
    surfaceVariant = Color(0xFFE8E3F1),
    onSurfaceVariant = BonusSlate,
    surfaceContainerLow = Color(0xFFF3EFFA),
    surfaceContainer = Color(0xFFEDE8F6),
    surfaceContainerHigh = Color(0xFFE8E3F1),
    outline = Color(0xFF746783),
    outlineVariant = Color(0xFFCEC3DE),
)

@Composable
fun BonusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BonusDarkColorScheme,
        shapes = BonusShapes,
        content = content
    )
}