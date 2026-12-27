package dev.muffar.moneyfikasi.transaction.list.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.DebtMovementItem
import dev.muffar.moneyfikasi.common_ui.component.GroupTransactionHeader
import dev.muffar.moneyfikasi.common_ui.component.ScheduledTransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransferItem
import dev.muffar.moneyfikasi.common_ui.component.transactionDay
import dev.muffar.moneyfikasi.common_ui.component.transactionRows
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.resource.R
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
    scheduledMenuPayment: ScheduledPayment?,
    onOrderChange: (TransactionOrder) -> Unit,
    onItemClick: (UUID) -> Unit,
    onTransferItemClick: (UUID) -> Unit,
    onDebtItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
    onScheduledItemLongClick: (ScheduledPayment) -> Unit,
    onScheduledMenuDismiss: () -> Unit,
    onRecordScheduledClick: (ScheduledPayment) -> Unit,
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
                    onScheduledItemClick = onScheduledItemClick,
                    scheduledMenuPayment = scheduledMenuPayment,
                    onScheduledItemLongClick = onScheduledItemLongClick,
                    onScheduledMenuDismiss = onScheduledMenuDismiss,
                    onRecordScheduledClick = onRecordScheduledClick,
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
    scheduledMenuPayment: ScheduledPayment?,
    onScheduledItemLongClick: (ScheduledPayment) -> Unit,
    onScheduledMenuDismiss: () -> Unit,
    onRecordScheduledClick: (ScheduledPayment) -> Unit,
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

        is TransactionListItem.Scheduled -> Box(modifier = Modifier.fillMaxWidth()) {
            ScheduledTransactionItem(
                payment = item.payment,
                showDate = showDate,
                onClick = onScheduledItemClick,
                onLongClick = { onScheduledItemLongClick(item.payment) }
            )
            DropdownMenu(
                expanded = scheduledMenuPayment == item.payment,
                onDismissRequest = onScheduledMenuDismiss
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.record_now)) },
                    onClick = { onRecordScheduledClick(item.payment) }
                )
            }
        }
    }
}
