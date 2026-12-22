package dev.muffar.moneyfikasi.domain.usecase.recurring

import dev.muffar.moneyfikasi.domain.model.InvalidRecurringTransactionException
import dev.muffar.moneyfikasi.domain.model.RecurringTransaction
import dev.muffar.moneyfikasi.domain.model.TransactionType
import dev.muffar.moneyfikasi.domain.model.testRecurring
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate
import java.util.UUID

class SaveRecurringTransactionTest {

    private val repository = FakeRecurringTransactionRepository()
    private val useCase = SaveRecurringTransaction(repository)

    private fun assertInvalid(recurring: RecurringTransaction) {
        try {
            runBlocking { useCase(recurring) }
            throw AssertionError("Expected InvalidRecurringTransactionException")
        } catch (e: InvalidRecurringTransactionException) {
            assertTrue(repository.items.isEmpty())
        }
    }

    @Test
    fun blankName_isInvalid() = assertInvalid(testRecurring(name = "  "))

    @Test
    fun transferType_isInvalid() = assertInvalid(testRecurring(type = TransactionType.TRANSFER))

    @Test
    fun zeroAmount_isInvalid() = assertInvalid(testRecurring(amount = 0.0))

    @Test
    fun dayOutOfRange_isInvalid() {
        assertInvalid(testRecurring(dayOfMonth = 0))
        assertInvalid(testRecurring(dayOfMonth = 32))
    }

    @Test
    fun zeroTotalPayments_isInvalid() = assertInvalid(testRecurring(totalPayments = 0))

    @Test
    fun totalPaymentsBelowPaidCount_isInvalid() =
        assertInvalid(testRecurring(totalPayments = 2, paidCount = 3))

    @Test
    fun emptyWalletOrCategory_isInvalid() {
        val empty = UUID.fromString("00000000-0000-0000-0000-000000000000")
        val base = testRecurring()
        assertInvalid(base.copy(wallet = base.wallet.copy(id = empty)))
        assertInvalid(base.copy(category = base.category.copy(id = empty)))
    }

    @Test
    fun validItem_isSavedWithTrimmedName() = runBlocking {
        val recurring = testRecurring(name = " Salary ")
        useCase(recurring)
        assertEquals("Salary", repository.items.getValue(recurring.id).name)
    }

    @Test
    fun stalePaidCount_keepsStoredCountAndNextDate() = runBlocking {
        val stored = testRecurring(paidCount = 4, nextDate = LocalDate.of(2024, 5, 5))
        repository.items[stored.id] = stored
        val stale = stored.copy(paidCount = 3, nextDate = LocalDate.of(2024, 4, 5), name = "Renamed")

        useCase(stale)

        val saved = repository.items.getValue(stored.id)
        assertEquals("Renamed", saved.name)
        assertEquals(4, saved.paidCount)
        assertEquals(LocalDate.of(2024, 5, 5), saved.nextDate)
    }
}
