package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class SaveDebtPaymentTest {

    private val debt = testDebt(DebtDirection.LENT, 750_000.0)
    private val repository = FakeDebtRepository(debt)
    private val savePayment = SaveDebtPayment(repository)
    private val stored get() = repository.items.getValue(debt.id)

    private val draft = DebtPaymentDraft(
        debtId = debt.id,
        amount = 250_000.0,
        date = debtDate.plusDays(7),
        wallet = cash,
    )

    @Test
    fun `a part payment lowers what is left`() {
        save(draft)
        assertEquals(500_000.0, stored.left, 0.0)
        assertEquals(cash, stored.payments.single().wallet)
        assertNull(stored.payments.single().note)
    }

    @Test
    fun `can't pay more than what is left`() {
        save(draft)
        assertRefused("This is more than what is left", draft.copy(amount = 500_001.0))
        save(draft.copy(amount = 500_000.0))
        assertTrue(stored.isSettled)
        assertRefused("This is more than what is left", draft.copy(amount = 1.0))
    }

    @Test
    fun `an edited payment can grow to everything that was left before it`() {
        save(draft)
        val id = stored.payments.single().id
        save(draft.copy(id = id, amount = 750_000.0))
        assertEquals(id, stored.payments.single().id)
        assertTrue(stored.isSettled)
    }

    @Test
    fun `a payment can leave every wallet alone`() {
        save(draft.copy(changesWallet = false))
        assertNull(stored.payments.single().wallet)
        assertEquals(500_000.0, stored.left, 0.0)
    }

    @Test
    fun `refuses an incomplete payment, or one on a deleted debt`() {
        assertRefused("Amount cannot be zero", draft.copy(amount = 0.0))
        assertRefused("Select wallet please", draft.copy(wallet = null))
        assertRefused("This debt was deleted", draft.copy(debtId = UUID.randomUUID()))
        assertTrue(stored.payments.isEmpty())
    }

    private fun save(draft: DebtPaymentDraft) = runBlocking { savePayment(draft) }

    private fun assertRefused(message: String, draft: DebtPaymentDraft) {
        val error = assertThrows(InvalidDebtException::class.java) { save(draft) }
        assertEquals(message, error.message)
    }
}
