package dev.muffar.moneyfikasi.domain.recurring

import java.util.UUID

/** Stops a recurring transaction for good. Payments it already added stay in the history. */
class DeleteRecurringTransaction(
    private val repository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(id: UUID) = repository.delete(id)
}
