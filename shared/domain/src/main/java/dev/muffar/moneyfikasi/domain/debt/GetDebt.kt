package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GetDebt(
    private val repository: DebtRepository,
) {
    operator fun invoke(id: UUID): Flow<Debt?> = repository.getDebt(id)
}
