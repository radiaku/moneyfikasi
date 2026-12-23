package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.flow.Flow

class GetDebts(
    private val repository: DebtRepository,
) {
    operator fun invoke(): Flow<List<Debt>> = repository.getDebts()
}
