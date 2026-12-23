package dev.muffar.moneyfikasi.data.debt

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Balances always change relative to what is stored, so no other change to a wallet is lost. */
@Dao
interface DebtDao {

    /**
     * Saves [debt] and moves its money. When a debt with this id is already stored, what it did to
     * its wallet is undone first. Its payments stay as they are.
     */
    @Transaction
    suspend fun saveAndMoveMoney(debt: DebtEntity) {
        getDebtEntity(debt.id)?.let { undoMoney(it) }
        upsertDebt(debt)
        debt.walletId?.let { addToWalletBalance(it, debt.direction.startChange(debt.amount)) }
    }

    /** Deletes a debt with its payments and undoes what they did to the wallets. */
    @Transaction
    suspend fun deleteAndUndoMoney(id: UUID) {
        val stored = getDebtEntity(id) ?: return
        getPaymentEntities(id).forEach { undoMoney(it, stored.direction) }
        undoMoney(stored)
        deleteDebt(id)
    }

    /** Like [saveAndMoveMoney], for a payment. */
    @Transaction
    suspend fun savePaymentAndMoveMoney(payment: DebtPaymentEntity) {
        val direction = getDebtEntity(payment.debtId)?.direction ?: return
        getPaymentEntity(payment.id)?.let { undoMoney(it, direction) }
        upsertPayment(payment)
        payment.walletId?.let { addToWalletBalance(it, direction.paymentChange(payment.amount)) }
    }

    @Transaction
    suspend fun deletePaymentAndUndoMoney(id: UUID) {
        val stored = getPaymentEntity(id) ?: return
        val direction = getDebtEntity(stored.debtId)?.direction ?: return
        undoMoney(stored, direction)
        deletePayment(id)
    }

    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getDebtEntity(id: UUID): DebtEntity?

    @Upsert
    suspend fun upsertDebt(debt: DebtEntity)

    /** The payments go with it (ON DELETE CASCADE). */
    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebt(id: UUID)

    @Query("SELECT * FROM debt_payments WHERE id = :id")
    suspend fun getPaymentEntity(id: UUID): DebtPaymentEntity?

    @Query("SELECT * FROM debt_payments WHERE debt_id = :debtId")
    suspend fun getPaymentEntities(debtId: UUID): List<DebtPaymentEntity>

    @Upsert
    suspend fun upsertPayment(payment: DebtPaymentEntity)

    @Query("DELETE FROM debt_payments WHERE id = :id")
    suspend fun deletePayment(id: UUID)

    @Query("UPDATE wallets SET balance = balance + :balanceChange WHERE id = :walletId")
    suspend fun addToWalletBalance(walletId: UUID, balanceChange: Double)

    @Transaction
    @Query("SELECT * FROM debts ORDER BY date DESC")
    fun getAll(): Flow<List<DebtWithPayments>>

    @Transaction
    @Query("SELECT * FROM debts WHERE id = :id")
    fun getById(id: UUID): Flow<DebtWithPayments?>
}

private suspend fun DebtDao.undoMoney(stored: DebtEntity) {
    stored.walletId?.let { addToWalletBalance(it, -stored.direction.startChange(stored.amount)) }
}

private suspend fun DebtDao.undoMoney(stored: DebtPaymentEntity, direction: DebtDirection) {
    stored.walletId?.let { addToWalletBalance(it, -direction.paymentChange(stored.amount)) }
}
