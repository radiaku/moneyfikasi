package dev.muffar.moneyfikasi.domain.transaction

import kotlinx.coroutines.flow.Flow

class GetTransactions(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(
        query: String,
    ): Flow<List<Transaction>> {
        return transactionRepository.getTransactions(query)
    }
}
