package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveDebtTest {

    private val repository = FakeDebtRepository()
    private val saveDebt = SaveDebt(repository)

    private val draft = DebtDraft(
        direction = DebtDirection.LENT,
        person = " Budi ",
        amount = 750_000.0,
        date = debtDate,
        wallet = bca,
        note = "  Motor  ",
    )

    @Test
    fun `saves a new debt with tidy texts`() {
        save(draft)
        val saved = repository.items.values.single()
        assertEquals("Budi", saved.person)
        assertEquals("Motor", saved.note)
        assertEquals(bca, saved.wallet)
        assertEquals(750_000.0, saved.left, 0.0)
    }

    @Test
    fun `a blank note is saved as none`() {
        save(draft.copy(note = "  "))
        assertNull(repository.items.values.single().note)
    }

    @Test
    fun `an old debt doesn't change a wallet, even when one was picked`() {
        save(draft.copy(changesWallet = false))
        assertNull(repository.items.values.single().wallet)
    }

    @Test
    fun `refuses an incomplete debt`() {
        assertRefused("Enter a name please", draft.copy(person = " "))
        assertRefused("Amount cannot be zero", draft.copy(amount = 0.0))
        assertRefused("Select wallet please", draft.copy(wallet = null))
        assertTrue(repository.items.isEmpty())
    }

    @Test
    fun `editing keeps the id and the payments`() {
        val stored = store(testDebt(payments = listOf(testPayment(250_000.0))))
        save(draft.copy(id = stored.id, amount = 900_000.0, wallet = cash))

        val edited = repository.items.values.single()
        assertEquals(stored.id, edited.id)
        assertEquals(stored.payments, edited.payments)
        assertEquals(650_000.0, edited.left, 0.0)
        assertEquals(cash, edited.wallet)
    }

    @Test
    fun `the amount can go down to what is paid back, but not below`() {
        val stored = store(testDebt(payments = listOf(testPayment(250_000.0))))
        assertRefused(
            "More than this is already paid back",
            draft.copy(id = stored.id, amount = 249_999.0)
        )
        save(draft.copy(id = stored.id, amount = 250_000.0))
        assertTrue(repository.items.getValue(stored.id).isSettled)
    }

    @Test
    fun `the direction can only change while there are no payments`() {
        val paid = store(testDebt(payments = listOf(testPayment())))
        assertRefused(
            "Delete its payments first",
            draft.copy(id = paid.id, direction = DebtDirection.BORROWED)
        )
        assertEquals(DebtDirection.LENT, repository.items.getValue(paid.id).direction)

        val unpaid = store(testDebt())
        save(draft.copy(id = unpaid.id, direction = DebtDirection.BORROWED))
        assertEquals(DebtDirection.BORROWED, repository.items.getValue(unpaid.id).direction)
    }

    private fun store(debt: Debt): Debt = debt.also { repository.items[it.id] = it }

    private fun save(draft: DebtDraft) = runBlocking { saveDebt(draft) }

    private fun assertRefused(message: String, draft: DebtDraft) {
        val error = assertThrows(InvalidDebtException::class.java) { save(draft) }
        assertEquals(message, error.message)
    }
}
