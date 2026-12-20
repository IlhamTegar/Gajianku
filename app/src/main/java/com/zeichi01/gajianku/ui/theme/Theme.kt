package com.zeichi01.gajianku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppSemanticColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val savingsTrack: Color
)

private val LightSemanticColors = AppSemanticColors(
    income = Color(0xFF5BA37C),
    expense = Color(0xFFD9826B),
    warning = Color(0xFFE5A93C),
    expenseContainer = Color(0xFFF1CFE3),
    onExpenseContainer = Color(0xFF3A202C),
    savingsTrack = Color(0xFFCDE7D8)
)
private val DarkSemanticColors = AppSemanticColors(
    income = Color(0xFF8FC9A3),
    expense = Color(0xFFE58C7B),
    warning = Color(0xFFE8A951),
    expenseContainer = Color(0xFF59332C),
    onExpenseContainer = Color(0xFFFFE0D9),
    savingsTrack = Color(0xFF777674)
)
private val P3RSemanticColors = AppSemanticColors(
    income = P3RIncome,
    expense = P3RExpense,
    warning = P3RWarning,
    expenseContainer = Color(0xFF582A30),
    onExpenseContainer = Color.White,
    savingsTrack = Color(0xFF6D9AC7)
)
private val PikachuSemanticColors = AppSemanticColors(
    income = Color(0xFF6FD08C),
    expense = Color(0xFFF62D14),
    warning = Color(0xFFE19720),
    expenseContainer = Color(0xFF811E09),
    onExpenseContainer = Color.White,
    savingsTrack = Color(0xFF1C1C1C)
)

val LocalAppSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF5BA37C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE7D8),
    onPrimaryContainer = Color(0xFF183D2A),
    secondary = Color(0xFFD9826B),
    onSecondary = Color(0xFF35150D),
    secondaryContainer = Color(0xFFEAD7D1),
    onSecondaryContainer = Color(0xFF392923),
    tertiary = Color(0xFF3E6E91),
    onTertiary = Color.White,
    background = Color(0xFFF7F3F0),
    onBackground = Color(0xFF2B2A33),
    surface = Color.White,
    onSurface = Color(0xFF2B2A33),
    surfaceVariant = Color(0xFFEAD7D1),
    onSurfaceVariant = Color(0xFF3A3541),
    outline = Color(0xFFC9BDBA),
    error = Color(0xFFB54D39),
    errorContainer = Color(0xFFF1CFE3),
    onErrorContainer = Color(0xFF3A202C)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFEFD395),
    onPrimary = Color(0xFF2B2414),
    primaryContainer = Color(0xFF4B412B),
    onPrimaryContainer = Color(0xFFFFEEC5),
    secondary = Color(0xFF8FC9A3),
    onSecondary = Color(0xFF10251A),
    secondaryContainer = Color(0xFF284735),
    onSecondaryContainer = Color(0xFFD7F2DE),
    tertiary = Color(0xFFE8A951),
    onTertiary = Color(0xFF2C1B05),
    background = Color(0xFF131313),
    onBackground = Color(0xFFF2EFE8),
    surface = Color(0xFF262625),
    onSurface = Color(0xFFF2EFE8),
    surfaceVariant = Color(0xFF333331),
    onSurfaceVariant = Color(0xFFA4A4A4),
    outline = Color(0xFF777674),
    error = Color(0xFFE58C7B),
    errorContainer = Color(0xFF59332C),
    onErrorContainer = Color(0xFFFFE0D9)
)

private val P3RColorScheme = darkColorScheme(
    primary = Color(0xFF51EEFC),
    onPrimary = Color(0xFF002A30),
    primaryContainer = P3RBlue,
    onPrimaryContainer = Color.White,
    secondary = P3RBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A3A3A),
    onSecondaryContainer = Color.White,
    tertiary = P3RIncome,
    onTertiary = Color(0xFF14220C),
    background = P3RCharcoal,
    onBackground = Color.White,
    surface = P3RCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF454545),
    onSurfaceVariant = P3RSecondaryText,
    outline = P3RSecondaryText,
    error = P3RExpense,
    errorContainer = Color(0xFF582A30),
    onErrorContainer = Color.White
)

private val PikachuColorScheme = darkColorScheme(
    primary = Color(0xFFFAD61D),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF5A4B08),
    onPrimaryContainer = Color(0xFFFFF1A3),
    secondary = Color(0xFFE19720),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4A310B),
    onSecondaryContainer = Color(0xFFFFE0A3),
    tertiary = Color(0xFF6FD08C),
    onTertiary = Color(0xFF092313),
    background = Color.Black,
    onBackground = Color(0xFFF5F0E1),
    surface = Color(0xFF1C1C1C),
    onSurface = Color(0xFFF5F0E1),
    surfaceVariant = Color(0xFF292929),
    onSurfaceVariant = Color(0xFFA8A8A8),
    outline = Color(0xFF777777),
    error = Color(0xFFF62D14),
    errorContainer = Color(0xFF811E09),
    onErrorContainer = Color.White
)

@Composable
fun GajiankuTheme(
    mode: AppThemeMode = AppThemeMode.DEVICE,
    content: @Composable () -> Unit
) {
    val colorScheme = when (mode) {
        AppThemeMode.DEVICE -> if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.P3R -> P3RColorScheme
        AppThemeMode.PIKACHU -> PikachuColorScheme
    }
    val semanticColors = when (mode) {
        AppThemeMode.DEVICE -> if (isSystemInDarkTheme()) DarkSemanticColors else LightSemanticColors
        AppThemeMode.LIGHT -> LightSemanticColors
        AppThemeMode.DARK -> DarkSemanticColors
        AppThemeMode.P3R -> P3RSemanticColors
        AppThemeMode.PIKACHU -> PikachuSemanticColors
    }

    CompositionLocalProvider(LocalAppSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = GajiankuShapes,
            content = content
        )
    }
}
