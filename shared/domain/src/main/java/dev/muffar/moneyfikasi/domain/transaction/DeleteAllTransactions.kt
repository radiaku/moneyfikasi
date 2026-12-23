package dev.muffar.moneyfikasi.domain.transaction

class DeleteAllTransactions(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke() {
        transactionRepository.deleteAllTransactions()
    }
}
