package dev.muffar.moneyfikasi.domain.usecase.recurring

data class RecurringTransactionUseCases(
    val getRecurringTransactions: GetRecurringTransactions,
    val getRecurringTransactionById: GetRecurringTransactionById,
    val saveRecurringTransaction: SaveRecurringTransaction,
    val deleteRecurringTransaction: DeleteRecurringTransaction,
    val setRecurringTransactionActive: SetRecurringTransactionActive,
    val addDueRecurringTransactions: AddDueRecurringTransactions,
)
