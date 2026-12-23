package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository
import java.util.UUID

class GetTransactionById(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(id: UUID): Transaction? {
        return transactionRepository.getTransactionById(id)
    }
}
