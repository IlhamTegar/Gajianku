package com.zeichi01.gajianku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme

private val LightColorScheme = lightColorScheme(
    primary = PersonaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8FF),
    onPrimaryContainer = PersonaNavy,
    secondary = PersonaRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE2E5),
    onSecondaryContainer = Color(0xFF57131E),
    tertiary = PersonaCyan,
    onTertiary = PersonaNavy,
    background = PersonaPaper,
    onBackground = PersonaInk,
    surface = PersonaSurface,
    onSurface = PersonaInk,
    surfaceVariant = Color(0xFFE7EDF6),
    onSurfaceVariant = PersonaMuted,
    outline = PersonaLine,
    error = Color(0xFFB42336),
    errorContainer = Color(0xFFFFE1E4),
    onErrorContainer = Color(0xFF57131E)
)

private val DarkColorScheme = darkColorScheme(
    primary = PersonaBlueLight,
    onPrimary = PersonaNight,
    primaryContainer = Color(0xFF1D3862),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFFFF7483),
    onSecondary = PersonaNight,
    secondaryContainer = Color(0xFF512532),
    onSecondaryContainer = Color(0xFFFFE2E5),
    tertiary = Color(0xFF75D8E9),
    onTertiary = PersonaNight,
    background = PersonaNight,
    onBackground = Color(0xFFE8EEF7),
    surface = PersonaNightSurface,
    onSurface = Color(0xFFE8EEF7),
    surfaceVariant = PersonaNightElevated,
    onSurfaceVariant = Color(0xFFB4C1D4),
    outline = Color(0xFF43536B),
    error = Color(0xFFFF8390),
    errorContainer = Color(0xFF512532),
    onErrorContainer = Color(0xFFFFE2E5)
)

@Composable
fun GajiankuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GajiankuShapes,
        content = content
    )
}
