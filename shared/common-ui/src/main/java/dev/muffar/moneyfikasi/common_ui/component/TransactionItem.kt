package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.OnUserColor
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import java.util.UUID

@Composable
fun TransactionItem(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    showDate: Boolean = false,
    onClick: (UUID) -> Unit,
) {
    TransactionRow(
        modifier = modifier,
        name = transaction.category.name,
        note = transaction.note,
        amount = signedAmount(transaction.type, transaction.amount),
        amountColor = MaterialTheme.moneyColors.of(transaction.type),
        onClick = { onClick(transaction.id) },
        icon = { TransactionItemIcon(transaction.category) },
        details = {
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = transaction.wallet
            )
            TransactionTime(transaction.date, showDate)
        }
    )
}

@Composable
private fun TransactionItemIcon(category: Category) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(Color(category.color), MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        IconByName(
            name = category.icon,
            tint = OnUserColor,
            modifier = Modifier.size(26.dp)
        )
    }
}
