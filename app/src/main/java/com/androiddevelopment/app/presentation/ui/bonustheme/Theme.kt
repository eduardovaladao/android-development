package com.androiddevelopment.app.presentation.ui.bonustheme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BonusDarkColorScheme = darkColorScheme(
    primary = BonusNeonPurple,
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

    surface = BonusDeepBlue,
    onSurface = BonusOnSurface,

    surfaceVariant = BonusSlate,
    onSurfaceVariant = BonusOnSurfaceVariant,

    outline = BonusVibrantPurple,
    outlineVariant = BonusDarkPurple
)

@Composable
fun BonusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BonusDarkColorScheme,
        //typography = BonusTypography,
        shapes = BonusShapes,
        content = content
    )
}