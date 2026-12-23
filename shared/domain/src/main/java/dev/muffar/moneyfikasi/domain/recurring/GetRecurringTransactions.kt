package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import kotlinx.coroutines.flow.Flow

class GetRecurringTransactions(
    private val repository: RecurringTransactionRepository,
) {
    operator fun invoke(): Flow<List<RecurringTransaction>> = repository.getAll()
}
