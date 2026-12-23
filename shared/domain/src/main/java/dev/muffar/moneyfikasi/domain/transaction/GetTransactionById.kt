package dev.muffar.moneyfikasi.domain.transaction

import java.util.UUID

class GetTransactionById(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(id: UUID): Transaction? {
        return transactionRepository.getTransactionById(id)
    }
}
