package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AurisDarkColorScheme = darkColorScheme(
    primary = AurisCyanAccent,
    onPrimary = Color(0xFF041318),
    primaryContainer = AurisCyanDim,
    onPrimaryContainer = AurisTextPrimary,
    secondary = AurisGoldAccent,
    onSecondary = Color(0xFF1A1102),
    secondaryContainer = Color(0xFF3B2806),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = AurisVioletTrack,
    onTertiary = Color.White,
    background = AurisObsidian,
    onBackground = AurisTextPrimary,
    surface = AurisCharcoal,
    onSurface = AurisTextPrimary,
    surfaceVariant = AurisSlateSurface,
    onSurfaceVariant = AurisTextSecondary,
    surfaceContainerHighest = AurisElevatedSurface,
    outline = AurisBorderSubtle,
    error = AurisRoseDanger,
    onError = Color.White
)

private val AurisLightColorScheme = lightColorScheme(
    primary = AurisLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF075985),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF92400E),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    background = AurisLightBackground,
    onBackground = AurisLightTextPrimary,
    surface = AurisLightSurface,
    onSurface = AurisLightTextPrimary,
    surfaceVariant = AurisLightElevated,
    onSurfaceVariant = AurisLightTextSecondary,
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val AurisShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun AurisCutTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AurisDarkColorScheme else AurisLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AurisShapes,
        content = content
    )
}
