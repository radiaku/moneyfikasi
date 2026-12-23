package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Every change here also changes the wallets' balances, in the same database transaction. */
interface DebtRepository {
    fun getDebts(): Flow<List<Debt>>

    /** Null when there is no such debt, also once it has been deleted. */
    fun getDebt(id: UUID): Flow<Debt?>

    /**
     * Adds [debt], or replaces the stored one with the same id after undoing what that did to its
     * wallet. Payments aren't touched: they are saved with [savePayment].
     */
    suspend fun saveDebt(debt: Debt)

    /** Deletes the debt and its payments, and undoes what they did to the wallets. */
    suspend fun deleteDebt(id: UUID)

    /** Adds [payment], or replaces the stored one with the same id, as [saveDebt] does. */
    suspend fun savePayment(debtId: UUID, payment: DebtPayment)

    suspend fun deletePayment(id: UUID)
}
