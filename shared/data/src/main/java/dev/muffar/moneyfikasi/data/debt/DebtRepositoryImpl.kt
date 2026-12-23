package dev.muffar.moneyfikasi.data.debt

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import dev.muffar.moneyfikasi.domain.debt.DebtRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class DebtRepositoryImpl @Inject constructor(
    private val debtDao: DebtDao,
) : DebtRepository {

    override fun getDebts(): Flow<List<Debt>> {
        return debtDao.getAll().map { debts -> debts.map { it.toModel() } }
    }

    override fun getDebt(id: UUID): Flow<Debt?> {
        return debtDao.getById(id).map { it?.toModel() }
    }

    override suspend fun saveDebt(debt: Debt) {
        debtDao.saveAndMoveMoney(debt.toEntity())
    }

    override suspend fun deleteDebt(id: UUID) {
        debtDao.deleteAndUndoMoney(id)
    }

    override suspend fun savePayment(debtId: UUID, payment: DebtPayment) {
        debtDao.savePaymentAndMoveMoney(payment.toEntity(debtId))
    }

    override suspend fun deletePayment(id: UUID) {
        debtDao.deletePaymentAndUndoMoney(id)
    }
}
