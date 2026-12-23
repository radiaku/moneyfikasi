package dev.muffar.moneyfikasi.recurring.list

import dev.muffar.moneyfikasi.domain.model.RecurringTransaction

data class RecurringTransactionsState(
    val recurringTransactions: List<RecurringTransaction> = emptyList(),
)
