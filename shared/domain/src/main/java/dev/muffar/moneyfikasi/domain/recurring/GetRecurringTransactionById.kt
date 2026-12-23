package dev.muffar.moneyfikasi.domain.recurring

import java.util.UUID

class GetRecurringTransactionById(
    private val repository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(id: UUID): RecurringTransaction? = repository.getById(id)
}
