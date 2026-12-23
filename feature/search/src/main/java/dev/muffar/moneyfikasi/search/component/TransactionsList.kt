package dev.muffar.moneyfikasi.search.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.GroupTransactionHeader
import dev.muffar.moneyfikasi.common_ui.component.TransactionItem
import dev.muffar.moneyfikasi.common_ui.component.transactionDay
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import java.util.UUID

@Composable
fun TransactionsList(
    modifier: Modifier = Modifier,
    dates: List<String>,
    transactions: List<List<Transaction>>,
    onItemClick: (UUID) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 54.dp)
    ) {
        dates.forEachIndexed { index, _ ->
            transactionDay(
                items = transactions[index],
                key = { it.id },
                header = {
                    GroupTransactionHeader(
                        date = transactions[index].first().date,
                        transactions = transactions[index]
                    )
                }
            ) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    onClick = onItemClick
                )
            }
        }
    }
}