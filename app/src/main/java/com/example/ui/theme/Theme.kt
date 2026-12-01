package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = LabBluePrimary,
    onPrimary = Color.White,
    primaryContainer = LabBlueContainer,
    onPrimaryContainer = LabBlueDark,
    secondary = LabGreenSecondary,
    onSecondary = Color.White,
    secondaryContainer = LabGreenContainer,
    onSecondaryContainer = LabGreenDark,
    tertiary = LabTealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LabTealContainer,
    onTertiaryContainer = LabBlueDark,
    background = LabBackgroundLight,
    onBackground = LabTextPrimaryLight,
    surface = LabSurfaceLight,
    onSurface = LabTextPrimaryLight,
    surfaceVariant = LabSurfaceVariantLight,
    onSurfaceVariant = LabTextSecondaryLight,
    outline = LabOutlineLight,
    error = StatusHighRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = LabBluePrimaryDark,
    onPrimary = LabBlueDark,
    primaryContainer = LabBlueContainerDark,
    onPrimaryContainer = LabBlueLight,
    secondary = LabGreenSecondaryDark,
    onSecondary = LabGreenDark,
    secondaryContainer = LabGreenContainerDark,
    onSecondaryContainer = LabGreenLight,
    tertiary = LabTealTertiary,
    onTertiary = Color.White,
    background = LabBackgroundDark,
    onBackground = Color(0xFFE6EEF8),
    surface = LabSurfaceDark,
    onSurface = Color(0xFFE6EEF8),
    surfaceVariant = LabSurfaceVariantDark,
    onSurfaceVariant = Color(0xFFA8BACF),
    outline = LabOutlineDark,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D)
)

val LabShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun AsthaLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LabShapes,
        content = content
    )
}
