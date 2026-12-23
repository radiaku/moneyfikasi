package dev.muffar.moneyfikasi.domain.transaction

class SaveAllTransactions(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(transactions: List<Transaction>) {
        transactionRepository.saveAllTransactions(transactions)
    }
}
