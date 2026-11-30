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

private val ConanLightColorScheme = lightColorScheme(
    primary = DetectiveNavy,
    onPrimary = Color.White,
    primaryContainer = DetectiveNavyContainer,
    onPrimaryContainer = OnDetectiveNavyContainer,
    secondary = BowtieCrimson,
    onSecondary = Color.White,
    secondaryContainer = BowtieCrimsonContainer,
    onSecondaryContainer = OnBowtieCrimsonContainer,
    tertiary = MagnifierGold,
    onTertiary = Color.White,
    tertiaryContainer = MagnifierGoldContainer,
    onTertiaryContainer = OnMagnifierGoldContainer,
    background = CasebookCream,
    onBackground = InkCharcoal,
    surface = CasebookPaper,
    onSurface = InkCharcoal,
    surfaceVariant = CasebookTonal,
    onSurfaceVariant = InkSlate,
    outline = CasebookBorder,
    error = ClueRed,
    onError = Color.White,
    errorContainer = ClueRedContainer,
    onErrorContainer = OnBowtieCrimsonContainer
)

private val ConanDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FB4FF),
    onPrimary = DetectiveNavyDark,
    primaryContainer = DetectiveNavy,
    onPrimaryContainer = DetectiveNavyContainer,
    secondary = Color(0xFFFF897D),
    onSecondary = Color(0xFF680005),
    secondaryContainer = Color(0xFF93000E),
    onSecondaryContainer = BowtieCrimsonContainer,
    tertiary = MagnifierGold,
    onTertiary = Color(0xFF2B1900),
    tertiaryContainer = Color(0xFF5A3D00),
    onTertiaryContainer = MagnifierGoldContainer,
    background = MidnightCanvas,
    onBackground = MidnightText,
    surface = MidnightSurface,
    onSurface = MidnightText,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = MidnightTextMuted,
    outline = Color(0xFF334766),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF490003)
)

val ConanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ConanEnglishTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ConanDarkColorScheme else ConanLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ConanTypography,
        shapes = ConanShapes,
        content = content
    )
}
