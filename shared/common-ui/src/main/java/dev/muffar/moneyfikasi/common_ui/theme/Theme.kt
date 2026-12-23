package dev.muffar.moneyfikasi.common_ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = LightAppColors.toColorScheme(inverse = DarkAppColors)
private val DarkColorScheme = DarkAppColors.toColorScheme(inverse = LightAppColors)

/** Only colours, text and shapes. The system bars belong to the activity. */
@Composable
fun MoneyfikasiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAppColors else LightAppColors
    CompositionLocalProvider(LocalMoneyColors provides colors.toMoneyColors()) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

/** Sets every role, so nothing falls back to Material's own purple, in either theme. */
private fun AppColors.toColorScheme(inverse: AppColors): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primarySoft,
    onPrimaryContainer = onPrimarySoft,
    inversePrimary = inverse.primary,

    // Blue is the only accent.
    secondary = primary,
    onSecondary = onPrimary,
    secondaryContainer = primarySoft,
    onSecondaryContainer = onPrimarySoft,
    tertiary = primary,
    onTertiary = onPrimary,
    tertiaryContainer = primarySoft,
    onTertiaryContainer = onPrimarySoft,

    error = expense,
    onError = onExpense,
    errorContainer = expense,
    onErrorContainer = onExpense,

    background = background,
    onBackground = text,
    surface = surface,
    onSurface = text,
    surfaceVariant = field,
    onSurfaceVariant = softText,
    surfaceTint = primary,
    inverseSurface = inverse.surface,
    inverseOnSurface = inverse.text,

    outline = border,
    outlineVariant = line,
    scrim = Color.Black,
)
