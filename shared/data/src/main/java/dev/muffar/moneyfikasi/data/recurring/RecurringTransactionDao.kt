package dev.muffar.moneyfikasi.data.recurring

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionEntity
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionWithWalletAndCategory
import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import kotlinx.coroutines.flow.Flow
import org.threeten.bp.LocalDate
import java.util.UUID

@Dao
interface RecurringTransactionDao {

    /**
     * Adds one payment, but only while the stored paid count is still [expectedPaidCount].
     * Returns false, having changed nothing, when it is not.
     */
    @Transaction
    suspend fun recordPayment(
        id: UUID,
        expectedPaidCount: Int,
        nextDate: LocalDate,
        payment: TransactionEntity,
        balanceChange: Double,
    ): Boolean {
        if (advance(id, expectedPaidCount, nextDate) == 0) return false
        insertTransaction(payment)
        addToWalletBalance(payment.walletId, balanceChange)
        return true
    }

    @Query(
        "UPDATE recurring_transactions " +
                "SET paid_count = paid_count + 1, next_date = :nextDate " +
                "WHERE id = :id AND paid_count = :expectedPaidCount"
    )
    suspend fun advance(id: UUID, expectedPaidCount: Int, nextDate: LocalDate): Int

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("UPDATE wallets SET balance = balance + :balanceChange WHERE id = :walletId")
    suspend fun addToWalletBalance(walletId: UUID, balanceChange: Double)

    @Upsert
    suspend fun save(recurring: RecurringTransactionEntity)

    @Query("DELETE FROM recurring_transactions WHERE id = :id")
    suspend fun delete(id: UUID)

    @Transaction
    @Query("SELECT * FROM recurring_transactions ORDER BY next_date")
    fun getAll(): Flow<List<RecurringTransactionWithWalletAndCategory>>

    @Transaction
    @Query(
        "SELECT * FROM recurring_transactions " +
                "WHERE is_active = 1 AND (total_payments IS NULL OR paid_count < total_payments) " +
                "ORDER BY next_date"
    )
    suspend fun getActive(): List<RecurringTransactionWithWalletAndCategory>

    @Transaction
    @Query("SELECT * FROM recurring_transactions WHERE id = :id")
    suspend fun getById(id: UUID): RecurringTransactionWithWalletAndCategory?
}
