package dev.muffar.moneyfikasi.domain.recurring

data class RecurringTransactionUseCases(
    val getRecurringTransactions: GetRecurringTransactions,
    val getRecurringTransactionById: GetRecurringTransactionById,
    val saveRecurringTransaction: SaveRecurringTransaction,
    val deleteRecurringTransaction: DeleteRecurringTransaction,
    val setRecurringTransactionActive: SetRecurringTransactionActive,
    val getScheduledPayments: GetScheduledPayments,
    val addDueRecurringTransactions: AddDueRecurringTransactions,
    val recordScheduledPayment: RecordScheduledPayment,
)
