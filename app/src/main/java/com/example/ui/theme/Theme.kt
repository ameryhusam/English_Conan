package com.example.ui.theme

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
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = Color(0xFFD6EBFF),
    secondary = Color(0xFFFF6B6B),
    onSecondary = Color(0xFF3E0007),
    secondaryContainer = Color(0xFF5A1A26),
    onSecondaryContainer = Color(0xFFFFDAD9),
    tertiary = MagnifierGold,
    onTertiary = Color(0xFF2B1900),
    tertiaryContainer = Color(0xFF3E2D12),
    onTertiaryContainer = Color(0xFFFFE2AE),
    background = CosmicIndigoBottom,
    onBackground = MidnightText,
    surface = CosmicSurface,
    onSurface = MidnightText,
    surfaceVariant = CosmicSurfaceHigh,
    onSurfaceVariant = MidnightTextMuted,
    outline = CosmicBorder,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF490003)
)

val ConanShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ConanEnglishTheme(
    darkTheme: Boolean = true,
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
