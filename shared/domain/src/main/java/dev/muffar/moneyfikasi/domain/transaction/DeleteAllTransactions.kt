package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository

class DeleteAllTransactions(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke() {
        transactionRepository.deleteAllTransactions()
    }
}
