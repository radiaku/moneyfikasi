package dev.muffar.moneyfikasi.data.recurring

import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionDao
import dev.muffar.moneyfikasi.data.transaction.toEntity
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate

class RecurringTransactionRepositoryImpl @Inject constructor(
    private val recurringTransactionDao: RecurringTransactionDao,
) : RecurringTransactionRepository {

    override fun getAll(): Flow<List<RecurringTransaction>> {
        return recurringTransactionDao.getAll().map { it.mapToModel() }
    }

    override suspend fun getActive(): List<RecurringTransaction> {
        return recurringTransactionDao.getActive().mapToModel()
    }

    override suspend fun getById(id: UUID): RecurringTransaction? {
        return recurringTransactionDao.getById(id)?.toModel()
    }

    override suspend fun save(recurring: RecurringTransaction) {
        recurringTransactionDao.save(recurring.toEntity())
    }

    override suspend fun delete(id: UUID) {
        recurringTransactionDao.delete(id)
    }

    override suspend fun recordPayment(
        recurringId: UUID,
        expectedPaidCount: Int,
        nextDate: LocalDate,
        payment: Transaction,
        balanceChange: Double,
    ): Boolean {
        return recurringTransactionDao.recordPayment(
            id = recurringId,
            expectedPaidCount = expectedPaidCount,
            nextDate = nextDate,
            payment = payment.toEntity(),
            balanceChange = balanceChange,
        )
    }
}
