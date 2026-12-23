package dev.muffar.moneyfikasi.transaction.list.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.DebtMovementItem
import dev.muffar.moneyfikasi.common_ui.component.GroupTransactionHeader
import dev.muffar.moneyfikasi.common_ui.component.ScheduledTransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransferItem
import dev.muffar.moneyfikasi.common_ui.component.transactionDay
import dev.muffar.moneyfikasi.common_ui.component.transactionRows
import dev.muffar.moneyfikasi.transaction.list.TransactionListItem
import dev.muffar.moneyfikasi.transaction.list.TransactionListSection
import dev.muffar.moneyfikasi.transaction.list.TransactionOrder
import java.util.UUID

@Composable
fun TransactionsList(
    modifier: Modifier = Modifier,
    sections: List<TransactionListSection>,
    order: TransactionOrder,
    overviewIncome: Double,
    overviewExpense: Double,
    scheduledIncome: Double,
    scheduledExpense: Double,
    onOrderChange: (TransactionOrder) -> Unit,
    onItemClick: (UUID) -> Unit,
    onTransferItemClick: (UUID) -> Unit,
    onDebtItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TransactionOverviewSection(
                income = overviewIncome,
                expense = overviewExpense,
                scheduledIncome = scheduledIncome,
                scheduledExpense = scheduledExpense,
            )
        }
        item {
            TransactionOrderPicker(selected = order, onSelect = onOrderChange)
        }

        sections.forEach { section ->
            val row: @Composable (TransactionListItem) -> Unit = { item ->
                TransactionsListRow(
                    item = item,
                    // Without a day header, the row has to say which day it was.
                    showDate = section.day == null,
                    onItemClick = onItemClick,
                    onTransferItemClick = onTransferItemClick,
                    onDebtItemClick = onDebtItemClick,
                    onScheduledItemClick = onScheduledItemClick
                )
            }
            if (section.day == null) {
                transactionRows(items = section.items, key = { it.key }, row = row)
            } else {
                transactionDay(
                    items = section.items,
                    key = { it.key },
                    header = { DayHeader(section.items) },
                    row = row
                )
            }
        }
    }
}

/** The day total is a projection: scheduled payments count. */
@Composable
private fun DayHeader(items: List<TransactionListItem>) {
    GroupTransactionHeader(
        date = items.first().date,
        transactions = items.filterIsInstance<TransactionListItem.Recorded>()
            .map { it.transaction },
        scheduledBalance = items.filterIsInstance<TransactionListItem.Scheduled>()
            .sumOf { it.payment.recurring.balanceChange }
    )
}

@Composable
private fun TransactionsListRow(
    item: TransactionListItem,
    showDate: Boolean,
    onItemClick: (UUID) -> Unit,
    onTransferItemClick: (UUID) -> Unit,
    onDebtItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
) {
    when (item) {
        is TransactionListItem.Recorded -> TransactionItem(
            transaction = item.transaction,
            showDate = showDate,
            onClick = onItemClick
        )

        is TransactionListItem.Transferred -> TransferItem(
            transfer = item.transfer,
            showDate = showDate,
            onClick = onTransferItemClick
        )

        is TransactionListItem.DebtMoved -> DebtMovementItem(
            movement = item.movement,
            showDate = showDate,
            onClick = onDebtItemClick
        )

        is TransactionListItem.Scheduled -> ScheduledTransactionItem(
            payment = item.payment,
            showDate = showDate,
            onClick = onScheduledItemClick
        )
    }
}
