package dev.muffar.moneyfikasi.recurring.list

import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction

data class RecurringTransactionsState(
    val recurringTransactions: List<RecurringTransaction> = emptyList(),
)
