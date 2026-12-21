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
    expenseContainer = P3RNavyCard,
    onExpenseContainer = Color.White,
    savingsTrack = P3RMutedBlue
)
private val PikachuSemanticColors = AppSemanticColors(
    income = PikachuIncomeText,
    expense = PikachuExpenseText,
    warning = PikachuOrange,
    expenseContainer = PikachuExpenseBlock,
    onExpenseContainer = PikachuBlack,
    savingsTrack = PikachuYellow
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
    primary = P3RCyan,
    onPrimary = P3RNavyCard,
    primaryContainer = P3RNavyCard,
    onPrimaryContainer = Color.White,
    secondary = P3RSelectedRed,
    onSecondary = Color.White,
    secondaryContainer = P3RSelectedRed,
    onSecondaryContainer = Color.White,
    tertiary = P3RIncome,
    onTertiary = Color(0xFF003322),
    background = P3RBlueBackground,
    onBackground = Color.White,
    surface = P3RNavyCard,
    onSurface = Color.White,
    surfaceVariant = P3RDeepBlue,
    onSurfaceVariant = Color.White,
    surfaceDim = P3RBlueBackground,
    surfaceBright = P3RDeepBlue,
    surfaceContainerLowest = P3RBlueBackground,
    surfaceContainerLow = P3RDeepBlue,
    surfaceContainer = P3RNavyCard,
    surfaceContainerHigh = P3RNavyCard,
    surfaceContainerHighest = P3RNavyCard,
    outline = P3RMutedBlue,
    error = P3RExpense,
    errorContainer = P3RNavyCard,
    onErrorContainer = Color.White
)

private val PikachuColorScheme = lightColorScheme(
    primary = PikachuBlack,
    onPrimary = PikachuYellow,
    primaryContainer = PikachuSurface,
    onPrimaryContainer = PikachuBlack,
    secondary = PikachuOrange,
    onSecondary = PikachuBlack,
    secondaryContainer = PikachuSurface,
    onSecondaryContainer = PikachuBlack,
    tertiary = PikachuIncomeText,
    onTertiary = Color.White,
    background = PikachuYellow,
    onBackground = PikachuBlack,
    surface = PikachuSurface,
    onSurface = PikachuBlack,
    surfaceVariant = PikachuSurface,
    onSurfaceVariant = PikachuSecondaryText,
    surfaceDim = PikachuYellow,
    surfaceBright = PikachuSurface,
    surfaceContainerLowest = PikachuYellow,
    surfaceContainerLow = PikachuSurface,
    surfaceContainer = PikachuSurface,
    surfaceContainerHigh = PikachuSurface,
    surfaceContainerHighest = PikachuSurface,
    outline = PikachuSecondaryText,
    error = PikachuExpenseText,
    errorContainer = PikachuExpenseBlock,
    onErrorContainer = PikachuBlack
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
