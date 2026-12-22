package dev.muffar.moneyfikasi.domain.usecase.recurring

import dev.muffar.moneyfikasi.domain.model.TransactionType
import dev.muffar.moneyfikasi.domain.model.testRecurring
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate

class AddDueRecurringTransactionsTest {

    private val today = LocalDate.of(2024, 3, 10)

    @Test
    fun addsEachMissedPayment_numberedAndWithRightBalanceChange() = runBlocking {
        val loan = testRecurring(
            name = "Motor",
            type = TransactionType.EXPENSE,
            amount = 50.0,
            nextDate = LocalDate.of(2024, 1, 5),
            totalPayments = 24,
            paidCount = 2,
        )
        val repository = FakeRecurringTransactionRepository(listOf(loan))

        val added = AddDueRecurringTransactions(repository)(today)

        assertEquals(3, added)
        assertEquals(
            listOf("Motor (3/24)", "Motor (4/24)", "Motor (5/24)"),
            repository.payments.map { it.note }
        )
        assertEquals(listOf(-50.0, -50.0, -50.0), repository.balanceChanges)
        val stored = repository.items.getValue(loan.id)
        assertEquals(5, stored.paidCount)
        assertEquals(LocalDate.of(2024, 4, 5), stored.nextDate)
    }

    @Test
    fun incomeRaisesBalance() = runBlocking {
        val repository = FakeRecurringTransactionRepository(
            listOf(testRecurring(amount = 200.0, nextDate = LocalDate.of(2024, 3, 5)))
        )
        AddDueRecurringTransactions(repository)(today)
        assertEquals(listOf(200.0), repository.balanceChanges)
    }

    @Test
    fun secondRunSameDay_addsNothing() = runBlocking {
        val repository = FakeRecurringTransactionRepository(
            listOf(testRecurring(nextDate = LocalDate.of(2024, 1, 5)))
        )
        val useCase = AddDueRecurringTransactions(repository)

        assertEquals(3, useCase(today))
        assertEquals(0, useCase(today))
        assertEquals(3, repository.payments.size)
    }

    @Test
    fun stopsForThatItemWhenRecordPaymentReturnsFalse() = runBlocking {
        val repository = FakeRecurringTransactionRepository(
            listOf(testRecurring(nextDate = LocalDate.of(2024, 1, 5)))
        )
        repository.rejectAfter = 1

        val added = AddDueRecurringTransactions(repository)(today)

        assertEquals(1, added)
        assertEquals(1, repository.payments.size)
    }
}
