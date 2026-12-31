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
    primary = GuardBlue,
    onPrimary = Color.White,
    primaryContainer = GuardBlueSoft,
    onPrimaryContainer = GuardBlueDark,
    secondary = GuardCyan,
    onSecondary = Color.White,
    secondaryContainer = GuardGreenSoft,
    onSecondaryContainer = GuardGreen,
    tertiary = GuardAmber,
    onTertiary = Color.White,
    tertiaryContainer = GuardAmberSoft,
    onTertiaryContainer = GuardAmberText,
    error = GuardRed,
    onError = Color.White,
    errorContainer = GuardRedSoft,
    onErrorContainer = GuardRedDark,
    background = GuardBgLight,
    onBackground = GuardInkLight,
    surface = GuardSurfaceLight,
    onSurface = GuardInkLight,
    surfaceVariant = GuardSurfaceAlt,
    onSurfaceVariant = GuardMutedLight,
    outline = GuardBorderLight,
    outlineVariant = GuardBorderLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = GuardBlueBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172C57),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = GuardCyan,
    onSecondary = GuardBlueDark,
    secondaryContainer = Color(0xFF0E3A24),
    onSecondaryContainer = Color(0xFF86EFAC),
    tertiary = GuardAmber,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF45270A),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = Color(0xFFEF4444),
    onError = Color.White,
    errorContainer = Color(0xFF451214),
    onErrorContainer = Color(0xFFFECACA),
    background = GuardBgDark,
    onBackground = GuardInkDark,
    surface = GuardSurfaceDark,
    onSurface = GuardInkDark,
    surfaceVariant = GuardSurfaceAltDark,
    onSurfaceVariant = GuardMutedDark,
    outline = GuardBorderDark,
    outlineVariant = GuardBorderDark,
)

val ClarityShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ClarityGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ClarityTypography,
        shapes = ClarityShapes,
        content = content,
    )
}
