package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository

class SaveAllTransactions(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(transactions: List<Transaction>) {
        transactionRepository.saveAllTransactions(transactions)
    }
}
