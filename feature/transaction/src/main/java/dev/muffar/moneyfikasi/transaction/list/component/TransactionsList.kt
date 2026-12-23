package dev.muffar.moneyfikasi.transaction.list.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.GroupTransactionHeader
import dev.muffar.moneyfikasi.common_ui.component.ScheduledTransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransactionItem
import dev.muffar.moneyfikasi.transaction.list.TransactionListItem
import java.util.UUID

@Composable
fun TransactionsList(
    modifier: Modifier = Modifier,
    dates: List<String>,
    overviewIncome: Double,
    overviewExpense: Double,
    scheduledIncome: Double,
    scheduledExpense: Double,
    items: List<List<TransactionListItem>>,
    onItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 54.dp)
    ) {
        item {
            TransactionOverviewSection(
                income = overviewIncome,
                expense = overviewExpense,
                scheduledIncome = scheduledIncome,
                scheduledExpense = scheduledExpense,
            )
        }

        dates.forEachIndexed { index, _ ->
            val dayItems = items[index]
            val recorded = dayItems.filterIsInstance<TransactionListItem.Recorded>()
                .map { it.transaction }
            // The day total is a projection too: scheduled payments count.
            val scheduledBalance = dayItems.filterIsInstance<TransactionListItem.Scheduled>()
                .sumOf { it.payment.recurring.balanceChange }
            item {
                GroupTransactionHeader(
                    date = dayItems.first().date,
                    transactions = recorded,
                    scheduledBalance = scheduledBalance
                )
            }

            item {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(0.08f)
                )
            }

            items(
                items = dayItems,
                key = { it.key }
            ) { item ->
                when (item) {
                    is TransactionListItem.Recorded -> TransactionItem(
                        transaction = item.transaction,
                        onClick = onItemClick
                    )

                    is TransactionListItem.Scheduled -> ScheduledTransactionItem(
                        payment = item.payment,
                        onClick = onScheduledItemClick
                    )
                }
            }
            item {
                HorizontalDivider(
                    thickness = 8.dp,
                    color = MaterialTheme.colorScheme.outline.copy(0.08f)
                )
            }
        }
    }
}
