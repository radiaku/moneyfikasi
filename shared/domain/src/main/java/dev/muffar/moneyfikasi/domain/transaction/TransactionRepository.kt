package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TransactionRepository {
    suspend fun saveTransaction(transaction: Transaction, wallet: Wallet, newWallet: Wallet?)
    suspend fun saveAllTransactions(transactions: List<Transaction>)
    suspend fun deleteTransaction(id: UUID, wallet: Wallet)
    suspend fun deleteAllTransactions()
    suspend fun getAllTransactions(
        startDateRange: Long,
        endDateRange: Long,
        categories: Set<UUID>?,
        wallets: Set<UUID>?,
    ): Flow<List<Transaction>>

    suspend fun getTransactions(query: String): Flow<List<Transaction>>
    suspend fun getTransactionById(id: UUID): Transaction?
}