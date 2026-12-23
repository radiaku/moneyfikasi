package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.color.MainColor
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.utils.format
import java.util.UUID

@Composable
fun TransactionItem(
    modifier: Modifier = Modifier,
    transaction: Transaction,
    onClick: (UUID) -> Unit,
) {
    TransactionRow(
        modifier = modifier,
        category = transaction.category,
        wallet = transaction.wallet,
        note = transaction.note,
        type = transaction.type,
        amount = transaction.amount,
        amountColor = if (transaction.type == TransactionType.EXPENSE) MainColor.Red.dark else MainColor.Green.dark,
        onClick = { onClick(transaction.id) },
        icon = { TransactionItemIcon(transaction.category) },
        timing = {
            Text(
                text = transaction.date.format("H:mm"),
                style = transactionRowDetailStyle,
                color = transactionRowDetailColor,
                maxLines = 1
            )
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
