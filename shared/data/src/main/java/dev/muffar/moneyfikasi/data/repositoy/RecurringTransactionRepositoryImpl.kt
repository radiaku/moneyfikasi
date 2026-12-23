package dev.muffar.moneyfikasi.data.repositoy

import dev.muffar.moneyfikasi.data.db.dao.RecurringTransactionDao
import dev.muffar.moneyfikasi.data.mapper.mapToModel
import dev.muffar.moneyfikasi.data.mapper.toEntity
import dev.muffar.moneyfikasi.data.mapper.toModel
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate
import java.util.UUID
import javax.inject.Inject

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
