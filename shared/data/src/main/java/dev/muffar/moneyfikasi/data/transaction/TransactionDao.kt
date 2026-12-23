package dev.muffar.moneyfikasi.data.transaction

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import org.threeten.bp.LocalDateTime

@Dao
interface TransactionDao {

    @Transaction
    suspend fun saveTransactionAndWallet(
        transaction: TransactionEntity,
        wallet: WalletEntity,
        newWallet : WalletEntity?
    ) {
        save(transaction)
        updateWallet(wallet)
        if (newWallet != null) {
            updateWallet(newWallet)
        }
    }

    @Transaction
    suspend fun deleteTransactionAndUpdateWallet(
        transactionId: UUID,
        wallet: WalletEntity
    ) {
        delete(transactionId)
        updateWallet(wallet)
    }

    @Upsert
    suspend fun save(transaction: TransactionEntity)

    @Upsert
    suspend fun saveAll(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun delete(id: UUID)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT * FROM transactions")
    fun getAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: UUID): TransactionEntity?

    @Transaction
    @Query("SELECT * FROM transactions " +
            "WHERE (date BETWEEN :start AND :end) " +
            "AND (category_id IN (:categories)) " +
            "AND (wallet_id IN (:wallets)) " +
            "ORDER BY date DESC")
    fun getAllWithWalletAndCategory(
        start: Long,
        end: Long,
        categories : Set<UUID>?,
        wallets : Set<UUID>?
    ): Flow<List<TransactionWithWalletAndCategory>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE type = :type AND date BETWEEN :start AND :end")
    fun getAllOfType(
        type: TransactionType,
        start: LocalDateTime,
        end: LocalDateTime
    ): Flow<List<TransactionWithWalletAndCategory>>

    // As a Long, because Room would read "no transactions" as 1970 for a LocalDateTime.
    @Query("SELECT MIN(date) FROM transactions")
    fun getFirstDate(): Flow<Long?>

    @Transaction
    @Query("SELECT * FROM transactions WHERE note LIKE '%' || :query || '%'")
    fun getTransactionsWithWalletAndCategory(query: String): Flow<List<TransactionWithWalletAndCategory>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getByIdWithWalletAndCategory(id: UUID): TransactionWithWalletAndCategory?

    @Upsert
    suspend fun updateWallet(wallet: WalletEntity)
}