package dev.muffar.moneyfikasi.domain.debt

import java.util.UUID

class DeleteDebt(
    private val repository: DebtRepository,
) {
    suspend operator fun invoke(id: UUID) = repository.deleteDebt(id)
}
