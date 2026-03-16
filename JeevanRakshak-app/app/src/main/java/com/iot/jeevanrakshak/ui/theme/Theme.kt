package com.iot.jeevanrakshak.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkColorScheme = darkColorScheme(
    primary = AccentIndigo,
    onPrimary = Color.White,
    primaryContainer = DarkCard,
    secondary = AccentTeal,
    onSecondary = Color.White,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = DangerColor,
    outline = DarkBorder,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary
)

val LightColorScheme = lightColorScheme(
    primary = AccentIndigoLight,
    onPrimary = Color.White,
    primaryContainer = LightCard,
    secondary = AccentTealLight,
    onSecondary = Color.White,
    background = LightBackground,
    surface = LightSurface,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    error = DangerLight,
    outline = LightBorder,
    surfaceVariant = LightCard,
    onSurfaceVariant = TextSecondaryLight
)

@Composable
fun JeevanRakshakTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
