package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveTransferTest {

    private val repository = FakeTransferRepository()
    private val saveTransfer = SaveTransfer(repository)

    @Test
    fun `saves a transfer without a fee`() {
        save(testDraft().copy(note = "  Top up  "))

        val saved = repository.items.values.single()
        assertEquals(bca, saved.from)
        assertEquals(gopay, saved.to)
        assertEquals(500_000.0, saved.amount, 0.0)
        assertEquals("Top up", saved.note)
        assertNull(saved.fee)
    }

    @Test
    fun `a blank note is saved as none`() {
        save(testDraft().copy(note = "  "))
        assertNull(repository.items.values.single().note)
    }

    @Test
    fun `the fee is an expense paid from the source wallet`() {
        save(testDraft(feeAmount = 1_000.0))

        val fee = repository.items.values.single().fee!!
        assertEquals(TransactionType.EXPENSE, fee.type)
        assertEquals(1_000.0, fee.amount, 0.0)
        assertEquals(bca, fee.wallet)
        assertEquals(feeCategory, fee.category)
        assertEquals(transferDate, fee.date)
        assertEquals("Admin fee", fee.note)
    }

    @Test
    fun `editing keeps the same transfer and fee, and the fee's own note`() {
        save(testDraft(feeAmount = 1_000.0))
        val first = repository.items.values.single()
        repository.items[first.id] = first.copy(fee = first.fee!!.copy(note = "BI-Fast"))

        save(testDraft(from = cash, feeAmount = 2_500.0).copy(id = first.id))

        val edited = repository.items.values.single()
        assertEquals(first.id, edited.id)
        assertEquals(first.fee!!.id, edited.fee!!.id)
        assertEquals("BI-Fast", edited.fee!!.note)
        assertEquals(2_500.0, edited.fee!!.amount, 0.0)
        assertEquals(cash, edited.fee!!.wallet)
    }

    @Test
    fun `editing the fee to zero removes it`() {
        save(testDraft(feeAmount = 1_000.0))
        val id = repository.items.keys.single()
        save(testDraft(feeAmount = 0.0).copy(id = id))
        assertNull(repository.items.getValue(id).fee)
    }

    @Test
    fun `refuses an incomplete transfer`() {
        assertRefused("Amount cannot be zero", testDraft(amount = 0.0))
        assertRefused("Select the wallet to move money from", testDraft(from = null))
        assertRefused("Select the wallet to move money to", testDraft(to = null))
        assertRefused("Choose two different wallets", testDraft(to = bca))
        assertRefused(
            "Select a category for the admin fee",
            testDraft(feeAmount = 1_000.0).copy(feeCategory = null)
        )
        assertTrue(repository.items.isEmpty())
    }

    @Test
    fun `a missing fee category doesn't matter without a fee`() {
        save(testDraft().copy(feeCategory = null))
        assertEquals(1, repository.items.size)
    }

    private fun save(draft: TransferDraft) = runBlocking { saveTransfer(draft) }

    private fun assertRefused(message: String, draft: TransferDraft) {
        val error = assertThrows(InvalidTransferException::class.java) { save(draft) }
        assertEquals(message, error.message)
    }
}
