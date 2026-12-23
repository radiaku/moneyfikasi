package dev.muffar.moneyfikasi.common_ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Every colour of one theme. Screens don't use this: they read `MaterialTheme.colorScheme` and
 * `MaterialTheme.moneyColors`, which are made from it. AppColorsTest checks that text is readable.
 */
@Immutable
internal data class AppColors(
    val background: Color,
    val surface: Color,
    /** Text fields and unselected controls. */
    val field: Color,
    val line: Color,
    val border: Color,
    val text: Color,
    val softText: Color,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val onPrimarySoft: Color,
    val transferTile: Color,
    val income: Color,
    /** Also the colour of errors and of deleting. */
    val expense: Color,
    val onExpense: Color,
)

internal val LightAppColors = AppColors(
    background = Color(0xFFF5F6FA),
    surface = Color(0xFFFFFFFF),
    field = Color(0xFFE8EBF2),
    line = Color(0xFFE3E6EE),
    border = Color(0xFF747884),
    text = Color(0xFF111318),
    softText = Color(0xFF4A4D57),
    primary = Color(0xFF1565C0),
    onPrimary = Color(0xFFFFFFFF),
    primarySoft = Color(0xFFD9E6FA),
    onPrimarySoft = Color(0xFF0B3A75),
    transferTile = Color(0xFFDDDDE6),
    income = Color(0xFF2E7D32),
    expense = Color(0xFFC62828),
    onExpense = Color(0xFFFFFFFF),
)

internal val DarkAppColors = AppColors(
    background = Color(0xFF101218),
    surface = Color(0xFF1A1D25),
    field = Color(0xFF282C37),
    line = Color(0xFF2B303B),
    border = Color(0xFF8A90A0),
    text = Color(0xFFE7E9F0),
    softText = Color(0xFFB3B8C6),
    primary = Color(0xFF9CC4FF),
    onPrimary = Color(0xFF0A2F5E),
    primarySoft = Color(0xFF1D3F6E),
    onPrimarySoft = Color(0xFFD9E6FA),
    transferTile = Color(0xFF3A3F4C),
    income = Color(0xFF7FD488),
    expense = Color(0xFFFF9C94),
    onExpense = Color(0xFF5C1512),
)

/** For icons and text on a colour the user picked for a category or wallet. The same in both themes. */
val OnUserColor = Color.White
