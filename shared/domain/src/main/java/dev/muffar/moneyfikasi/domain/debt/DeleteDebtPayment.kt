package dev.muffar.moneyfikasi.domain.debt

import java.util.UUID

class DeleteDebtPayment(
    private val repository: DebtRepository,
) {
    suspend operator fun invoke(id: UUID) = repository.deletePayment(id)
}
