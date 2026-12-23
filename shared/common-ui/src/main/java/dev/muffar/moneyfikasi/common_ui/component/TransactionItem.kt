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
import dev.muffar.moneyfikasi.common_ui.theme.color.MainColor
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import java.util.UUID

@Composable
fun TransactionItem(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    onClick: (UUID) -> Unit,
) {
    TransactionRow(
        modifier = modifier,
        title = transaction.category.name,
        note = transaction.note,
        amount = signedAmount(transaction.type, transaction.amount),
        amountColor = if (transaction.type == TransactionType.EXPENSE) MainColor.Red.dark else MainColor.Green.dark,
        onClick = { onClick(transaction.id) },
        icon = { TransactionItemIcon(transaction.category) },
        details = {
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = transaction.wallet
            )
            TransactionTime(transaction.date)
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
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}
