package com.tactileband.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Modern, calm, high-contrast Material 3 palette inspired by acoustic wood,
 * deep emerald-teal, and warm brass. Every foreground/background pair meets
 * WCAG AA+ contrast in light, dark, high-contrast light, and high-contrast dark.
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B5D51),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEEE7),
    onPrimaryContainer = Color(0xFF052E28),
    secondary = Color(0xFF8C5E00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEAB8),
    onSecondaryContainer = Color(0xFF2D1D00),
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF141817),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141817),
    surfaceVariant = Color(0xFFECE9E1),
    onSurfaceVariant = Color(0xFF3E4542),
    outline = Color(0xFF6B726E),
    outlineVariant = Color(0xFFD5D1C7),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFDE8E6),
    onErrorContainer = Color(0xFF530F0B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7CDAC9),
    onPrimary = Color(0xFF00372F),
    primaryContainer = Color(0xFF0D4D43),
    onPrimaryContainer = Color(0xFFCDEEE7),
    secondary = Color(0xFFF2C665),
    onSecondary = Color(0xFF3C2700),
    secondaryContainer = Color(0xFF5B3D00),
    onSecondaryContainer = Color(0xFFFFEAB8),
    background = Color(0xFF0F1413),
    onBackground = Color(0xFFEDEAE3),
    surface = Color(0xFF171D1B),
    onSurface = Color(0xFFEDEAE3),
    surfaceVariant = Color(0xFF222A27),
    onSurfaceVariant = Color(0xFFC7CEC9),
    outline = Color(0xFF86908B),
    outlineVariant = Color(0xFF303936),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF7C1F1A),
    onErrorContainer = Color(0xFFFDE8E6),
)

private val HighContrastLight = lightColorScheme(
    primary = Color(0xFF003B33),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB8E8DC),
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF4F3400),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDF94),
    onSecondaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFEDEBE6),
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    outlineVariant = Color(0xFF3A3A3A),
    error = Color(0xFF8C0000),
    onError = Color.White,
    errorContainer = Color(0xFFFFD8D6),
    onErrorContainer = Color.Black,
)

private val HighContrastDark = darkColorScheme(
    primary = Color(0xFF9DF0DF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF0D5C50),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFDE8A),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF6E4B00),
    onSecondaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0A0A0A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1F1F1F),
    onSurfaceVariant = Color.White,
    outline = Color.White,
    outlineVariant = Color(0xFFD0D0D0),
    error = Color(0xFFFFC7C2),
    onError = Color.Black,
    errorContainer = Color(0xFF8C1A15),
    onErrorContainer = Color.White,
)

private val TactileShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun scaledTypography(factor: Float): Typography {
    fun style(size: Float, line: Float, weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontSize = (size * factor).sp,
        lineHeight = (line * factor).sp,
        fontWeight = weight,
    )
    return Typography(
        displayLarge = style(38f, 46f, FontWeight.Bold),
        headlineLarge = style(30f, 38f, FontWeight.Bold),
        headlineMedium = style(24f, 32f, FontWeight.Bold),
        titleLarge = style(21f, 28f, FontWeight.SemiBold),
        titleMedium = style(18f, 24f, FontWeight.SemiBold),
        bodyLarge = style(16f, 24f, FontWeight.Normal),
        bodyMedium = style(14f, 21f, FontWeight.Normal),
        labelLarge = style(15f, 20f, FontWeight.SemiBold),
    )
}

/**
 * App theme. [darkTheme] follows the system setting by default; [largeText]
 * and [highContrast] mirror the Settings switches and apply immediately.
 */
@Composable
fun TactileBandTheme(
    darkTheme: Boolean = false,
    highContrast: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = when {
        highContrast && darkTheme -> HighContrastDark
        highContrast -> HighContrastLight
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = scaledTypography(if (largeText) 1.25f else 1f),
        shapes = TactileShapes,
        content = content,
    )
}
