package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.threeten.bp.LocalDate
import java.util.UUID

class FakeRecurringTransactionRepository(
    initial: List<RecurringTransaction> = emptyList(),
) : RecurringTransactionRepository {

    val items = initial.associateBy { it.id }.toMutableMap()
    val payments = mutableListOf<Transaction>()
    val balanceChanges = mutableListOf<Double>()

    /** When set, [recordPayment] returns false once this many payments have been recorded. */
    var rejectAfter: Int? = null

    override fun getAll(): Flow<List<RecurringTransaction>> = flowOf(items.values.toList())

    override suspend fun getActive(): List<RecurringTransaction> =
        items.values.filter { it.isActive && !it.isFinished }

    override suspend fun getById(id: UUID): RecurringTransaction? = items[id]

    override suspend fun save(recurring: RecurringTransaction) {
        items[recurring.id] = recurring
    }

    override suspend fun delete(id: UUID) {
        items.remove(id)
    }

    override suspend fun recordPayment(
        recurringId: UUID,
        expectedPaidCount: Int,
        nextDate: LocalDate,
        payment: Transaction,
        balanceChange: Double,
    ): Boolean {
        val stored = items[recurringId] ?: return false
        if (stored.paidCount != expectedPaidCount) return false
        if (rejectAfter?.let { payments.size >= it } == true) return false
        items[recurringId] = stored.copy(paidCount = stored.paidCount + 1, nextDate = nextDate)
        payments += payment
        balanceChanges += balanceChange
        return true
    }
}
