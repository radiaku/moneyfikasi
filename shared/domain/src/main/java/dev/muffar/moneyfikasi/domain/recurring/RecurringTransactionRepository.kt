package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import kotlinx.coroutines.flow.Flow
import org.threeten.bp.LocalDate
import java.util.UUID

interface RecurringTransactionRepository {
    fun getAll(): Flow<List<RecurringTransaction>>
    suspend fun getActive(): List<RecurringTransaction>
    suspend fun getById(id: UUID): RecurringTransaction?
    suspend fun save(recurring: RecurringTransaction)
    suspend fun delete(id: UUID)

    /**
     * Records one payment of recurring transaction [recurringId], in a single database
     * transaction: adds [payment], changes its wallet's balance by [balanceChange], adds one to
     * the paid count and moves the next date to [nextDate].
     *
     * It does this only while the stored paid count still equals [expectedPaidCount], so two runs
     * at the same time can't add the same payment twice. Returns false, having changed nothing,
     * when the count no longer matches or the recurring transaction no longer exists.
     */
    suspend fun recordPayment(
        recurringId: UUID,
        expectedPaidCount: Int,
        nextDate: LocalDate,
        payment: Transaction,
        balanceChange: Double,
    ): Boolean
}
