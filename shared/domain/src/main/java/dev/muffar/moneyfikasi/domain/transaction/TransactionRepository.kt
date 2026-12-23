package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import org.threeten.bp.LocalDateTime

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

    /** Every expense in the range, whatever its category or wallet. */
    fun getExpenses(start: LocalDateTime, end: LocalDateTime): Flow<List<Transaction>>

    /** Null when there are no transactions. */
    fun getFirstTransactionDate(): Flow<LocalDateTime?>

    suspend fun getTransactions(query: String): Flow<List<Transaction>>
    suspend fun getTransactionById(id: UUID): Transaction?
}