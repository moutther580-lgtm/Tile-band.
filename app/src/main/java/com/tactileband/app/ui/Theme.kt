package com.tactileband.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B3A8E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DBFF),
    onPrimaryContainer = Color(0xFF241047),
    secondary = Color(0xFF0B5D4E),
    onSecondary = Color.White,
    background = Color(0xFFFFFBF5),
    onBackground = Color(0xFF1C1A17),
    surface = Color(0xFFFFFBF5),
    onSurface = Color(0xFF1C1A17),
    surfaceVariant = Color(0xFFF0E8DC),
    onSurfaceVariant = Color(0xFF3A352E),
    outline = Color(0xFF5A5348),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCDB8FF),
    onPrimary = Color(0xFF331A63),
    primaryContainer = Color(0xFF4A2E7D),
    onPrimaryContainer = Color(0xFFE7DBFF),
    secondary = Color(0xFF8FD8C4),
    onSecondary = Color(0xFF00382D),
    background = Color(0xFF161311),
    onBackground = Color(0xFFF2EDE6),
    surface = Color(0xFF161311),
    onSurface = Color(0xFFF2EDE6),
    surfaceVariant = Color(0xFF2C2721),
    onSurfaceVariant = Color(0xFFD8D0C2),
    outline = Color(0xFFA79C8B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

private val HighContrastLight = lightColorScheme(
    primary = Color(0xFF2E1065),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9C8FF),
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF00382D),
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE8E2D6),
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    error = Color(0xFF8C0000),
    onError = Color.White,
)

private val HighContrastDark = darkColorScheme(
    primary = Color(0xFFE7DBFF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF5B3A8E),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFB2F2DF),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color.White,
    outline = Color.White,
    error = Color(0xFFFFC7C2),
    onError = Color.Black,
)

private fun scaledTypography(factor: Float): Typography {
    fun style(size: Float, line: Float) = TextStyle(fontSize = (size * factor).sp, lineHeight = (line * factor).sp)
    return Typography(
        displayLarge = style(40f, 48f),
        headlineLarge = style(32f, 40f),
        headlineMedium = style(28f, 36f),
        titleLarge = style(22f, 28f),
        titleMedium = style(18f, 24f),
        bodyLarge = style(17f, 24f),
        bodyMedium = style(15f, 21f),
        labelLarge = style(15f, 20f),
    )
}

/**
 * App theme. [largeText] and [highContrast] mirror the Settings switches and
 * apply immediately, including to the Settings screen itself.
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
        content = content,
    )
}
