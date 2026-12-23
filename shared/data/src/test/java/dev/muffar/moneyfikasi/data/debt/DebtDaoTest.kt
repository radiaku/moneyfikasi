package dev.muffar.moneyfikasi.data.debt

import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDateTime
import java.util.UUID

/** The money logic of [DebtDao], run against an in-memory stand-in for its queries. */
class DebtDaoTest {

    private val bca = UUID.randomUUID()
    private val cash = UUID.randomUUID()
    private val dao = InMemoryDebtDao(bca to 1_000.0, cash to 200.0)

    @Test
    fun `lending and getting part of it back`() {
        val debt = debt(DebtDirection.LENT, 750.0)
        save(debt)
        assertBalances(bca = 250.0, cash = 200.0)
        savePayment(payment(debt, 250.0))
        assertBalances(bca = 500.0, cash = 200.0)
    }

    @Test
    fun `borrowing and paying part of it back from another wallet`() {
        val debt = debt(DebtDirection.BORROWED, 500.0)
        save(debt)
        assertBalances(bca = 1_500.0, cash = 200.0)
        savePayment(payment(debt, 150.0, cash))
        assertBalances(bca = 1_500.0, cash = 50.0)
    }

    @Test
    fun `deleting a debt brings every balance back and removes its payments`() {
        DebtDirection.entries.forEach { direction ->
            val debt = debt(direction, 500.0)
            save(debt)
            savePayment(payment(debt, 100.0))
            savePayment(payment(debt, 50.0, cash))
            delete(debt.id)

            assertBalances(bca = 1_000.0, cash = 200.0)
            assertTrue(dao.debts.isEmpty())
            assertTrue(dao.payments.isEmpty())
        }
    }

    @Test
    fun `editing a debt leaves only the new effect and keeps its payments`() {
        val debt = debt(DebtDirection.LENT, 750.0)
        save(debt)
        savePayment(payment(debt, 250.0))
        save(debt.copy(amount = 100.0, walletId = cash))
        assertBalances(bca = 1_250.0, cash = 100.0)
        assertEquals(1, dao.payments.size)
    }

    @Test
    fun `changing the direction reverses the money`() {
        val debt = debt(DebtDirection.LENT, 100.0)
        save(debt)
        save(debt.copy(direction = DebtDirection.BORROWED))
        assertBalances(bca = 1_100.0, cash = 200.0)
    }

    @Test
    fun `saving again without changes changes nothing`() {
        val debt = debt(DebtDirection.LENT, 750.0)
        val payment = payment(debt, 250.0)
        repeat(3) {
            save(debt)
            savePayment(payment)
        }
        assertBalances(bca = 500.0, cash = 200.0)
    }

    @Test
    fun `editing and deleting a payment`() {
        val debt = debt(DebtDirection.BORROWED, 500.0)
        val payment = payment(debt, 100.0)
        save(debt)
        savePayment(payment)
        savePayment(payment.copy(amount = 150.0, walletId = cash))
        assertBalances(bca = 1_500.0, cash = 50.0)

        deletePayment(payment.id)
        assertBalances(bca = 1_500.0, cash = 200.0)
        assertTrue(dao.payments.isEmpty())
    }

    @Test
    fun `without a wallet no balance changes, not when deleting either`() {
        val debt = debt(DebtDirection.LENT, 750.0, wallet = null)
        save(debt)
        savePayment(payment(debt, 250.0, wallet = null))
        assertBalances(bca = 1_000.0, cash = 200.0)
        delete(debt.id)
        assertBalances(bca = 1_000.0, cash = 200.0)
    }

    @Test
    fun `an old debt can start and stop using a wallet`() {
        val debt = debt(DebtDirection.LENT, 750.0, wallet = null)
        save(debt)
        save(debt.copy(walletId = bca))
        assertBalances(bca = 250.0, cash = 200.0)
        save(debt)
        assertBalances(bca = 1_000.0, cash = 200.0)
    }

    @Test
    fun `what no longer exists changes nothing`() {
        delete(UUID.randomUUID())
        deletePayment(UUID.randomUUID())
        savePayment(payment(debt(DebtDirection.LENT, 10.0), 5.0))
        assertBalances(bca = 1_000.0, cash = 200.0)
        assertTrue(dao.payments.isEmpty())
    }

    private fun debt(direction: DebtDirection, amount: Double, wallet: UUID? = bca) =
        DebtEntity(UUID.randomUUID(), direction, "Budi", amount, DATE, walletId = wallet)

    private fun payment(debt: DebtEntity, amount: Double, wallet: UUID? = bca) =
        DebtPaymentEntity(UUID.randomUUID(), debt.id, amount, DATE, wallet)

    private fun save(debt: DebtEntity) = runBlocking { dao.saveAndMoveMoney(debt) }

    private fun delete(id: UUID) = runBlocking { dao.deleteAndUndoMoney(id) }

    private fun savePayment(payment: DebtPaymentEntity) =
        runBlocking { dao.savePaymentAndMoveMoney(payment) }

    private fun deletePayment(id: UUID) = runBlocking { dao.deletePaymentAndUndoMoney(id) }

    private fun assertBalances(bca: Double, cash: Double) {
        assertEquals(
            listOf(bca, cash),
            listOf(this.bca, this.cash).map { dao.balances.getValue(it) }
        )
    }

    private companion object {
        val DATE: LocalDateTime = LocalDateTime.of(2026, 12, 24, 9, 15)
    }
}

private class InMemoryDebtDao(vararg wallets: Pair<UUID, Double>) : DebtDao {
    val balances = mutableMapOf(*wallets)
    val debts = mutableMapOf<UUID, DebtEntity>()
    val payments = mutableMapOf<UUID, DebtPaymentEntity>()

    override suspend fun getDebtEntity(id: UUID) = debts[id]

    override suspend fun upsertDebt(debt: DebtEntity) {
        debts[debt.id] = debt
    }

    /** Like the real table, which deletes the payments too (ON DELETE CASCADE). */
    override suspend fun deleteDebt(id: UUID) {
        debts.remove(id)
        payments.values.removeAll { it.debtId == id }
    }

    override suspend fun getPaymentEntity(id: UUID) = payments[id]

    override suspend fun getPaymentEntities(debtId: UUID) =
        payments.values.filter { it.debtId == debtId }

    override suspend fun upsertPayment(payment: DebtPaymentEntity) {
        payments[payment.id] = payment
    }

    override suspend fun deletePayment(id: UUID) {
        payments.remove(id)
    }

    override suspend fun addToWalletBalance(walletId: UUID, balanceChange: Double) {
        balances[walletId] = balances.getValue(walletId) + balanceChange
    }

    override fun getAll(): Flow<List<DebtWithPayments>> = throw NotImplementedError()

    override fun getById(id: UUID): Flow<DebtWithPayments?> = throw NotImplementedError()
}
