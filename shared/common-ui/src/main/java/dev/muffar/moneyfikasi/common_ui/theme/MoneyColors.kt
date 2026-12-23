package dev.muffar.moneyfikasi.common_ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.muffar.moneyfikasi.domain.transaction.TransactionType

/** The colours with a meaning for money, which Material has no names for. */
@Immutable
data class MoneyColors(
    val income: Color,
    val expense: Color,
    val transferTile: Color,
) {
    fun of(type: TransactionType): Color =
        if (type == TransactionType.EXPENSE) expense else income
}

internal fun AppColors.toMoneyColors() = MoneyColors(
    income = income,
    expense = expense,
    transferTile = transferTile,
)

internal val LocalMoneyColors = staticCompositionLocalOf { LightAppColors.toMoneyColors() }

@Suppress("UnusedReceiverParameter")
val MaterialTheme.moneyColors: MoneyColors
    @Composable @ReadOnlyComposable
    get() = LocalMoneyColors.current
