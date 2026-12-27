package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate

class RecordScheduledPaymentTest {

    private val today = LocalDate.of(2024, 12, 23)
    private val dueDate = LocalDate.of(2024, 12, 25)

    private fun paymentOf(recurring: RecurringTransaction, date: LocalDate = dueDate) =
        ScheduledPayment(recurring, date, recurring.paidCount + 1)

    @Test
    fun income_salaryRecordedEarly_keepsItsSchedule() = runBlocking {
        val salary = testRecurring(
            name = "Salary",
            type = TransactionType.INCOME,
            amount = 500.0,
            dayOfMonth = 25,
            nextDate = dueDate,
        )
        val repository = FakeRecurringTransactionRepository(listOf(salary))

        val recorded = RecordScheduledPayment(repository)(paymentOf(salary), today, today)

        assertTrue(recorded)
        val transaction = repository.payments.single()
        assertEquals(LocalDate.of(2024, 12, 23).atStartOfDay(), transaction.date)
        assertEquals("Salary", transaction.note)
        assertEquals(500.0, transaction.amount, 0.0)
        assertEquals(listOf(500.0), repository.balanceChanges)
        val stored = repository.items.getValue(salary.id)
        assertEquals(1, stored.paidCount)
        assertEquals(LocalDate.of(2025, 1, 25), stored.nextDate)
        assertEquals(25, stored.dayOfMonth)
    }

    @Test
    fun expense_loanInstallmentRecordedEarly_numberedAndBalanceSubtracted() = runBlocking {
        val loan = testRecurring(
            name = "Motor",
            type = TransactionType.EXPENSE,
            amount = 50.0,
            dayOfMonth = 25,
            nextDate = dueDate,
            totalPayments = 12,
            paidCount = 4,
        )
        val repository = FakeRecurringTransactionRepository(listOf(loan))

        val recorded = RecordScheduledPayment(repository)(paymentOf(loan), today, today)

        assertTrue(recorded)
        val transaction = repository.payments.single()
        assertEquals("Motor (5/12)", transaction.note)
        assertEquals(LocalDate.of(2024, 12, 23).atStartOfDay(), transaction.date)
        assertEquals(listOf(-50.0), repository.balanceChanges)
        val stored = repository.items.getValue(loan.id)
        assertEquals(5, stored.paidCount)
        assertEquals(LocalDate.of(2025, 1, 25), stored.nextDate)
    }

    @Test
    fun loan_finalInstallmentRecordedEarly_marksItFinished() = runBlocking {
        val loan = testRecurring(
            name = "Motor",
            type = TransactionType.EXPENSE,
            nextDate = dueDate,
            totalPayments = 12,
            paidCount = 11,
        )
        val repository = FakeRecurringTransactionRepository(listOf(loan))

        val recorded = RecordScheduledPayment(repository)(paymentOf(loan), today, today)

        assertTrue(recorded)
        assertEquals("Motor (12/12)", repository.payments.single().note)
        assertTrue(repository.items.getValue(loan.id).isFinished)
    }

    @Test
    fun pastActualDate_isAllowed() = runBlocking {
        val salary = testRecurring(dayOfMonth = 25, nextDate = dueDate)
        val repository = FakeRecurringTransactionRepository(listOf(salary))
        val earlier = LocalDate.of(2024, 12, 21)

        val recorded = RecordScheduledPayment(repository)(
            paymentOf(salary),
            date = earlier,
            today = LocalDate.of(2024, 12, 23),
        )

        assertTrue(recorded)
        assertEquals(earlier.atStartOfDay(), repository.payments.single().date)
    }

    @Test
    fun day31_scheduleStaysOn31AfterEarlyPayment() = runBlocking {
        val due = LocalDate.of(2024, 1, 31)
        val salary = testRecurring(dayOfMonth = 31, nextDate = due)
        val repository = FakeRecurringTransactionRepository(listOf(salary))

        val recorded = RecordScheduledPayment(repository)(
            paymentOf(salary, due),
            date = LocalDate.of(2024, 1, 23),
            today = LocalDate.of(2024, 1, 23),
        )

        assertTrue(recorded)
        val stored = repository.items.getValue(salary.id)
        assertEquals(LocalDate.of(2024, 2, 29), stored.nextDate)
        assertEquals(31, stored.dayOfMonth)
    }

    @Test
    fun futureActualDate_isRejected() = runBlocking {
        val salary = testRecurring(dayOfMonth = 25, nextDate = dueDate)
        val repository = FakeRecurringTransactionRepository(listOf(salary))

        val recorded = RecordScheduledPayment(repository)(
            paymentOf(salary),
            date = LocalDate.of(2024, 12, 24),
            today = today,
        )

        assertFalse(recorded)
        assertTrue(repository.payments.isEmpty())
    }

    @Test
    fun scheduleChangedSinceShown_isRejected() = runBlocking {
        val loan = testRecurring(
            type = TransactionType.EXPENSE,
            dayOfMonth = 25,
            nextDate = dueDate,
            totalPayments = 12,
            paidCount = 4,
        )
        val repository = FakeRecurringTransactionRepository(listOf(loan))
        val shown = paymentOf(loan)
        // Another run recorded the next payment after the row was read.
        repository.save(loan.copy(paidCount = 5, nextDate = LocalDate.of(2025, 1, 25)))

        val recorded = RecordScheduledPayment(repository)(shown, today, today)

        assertFalse(recorded)
        assertTrue(repository.payments.isEmpty())
        assertEquals(5, repository.items.getValue(loan.id).paidCount)
    }

    @Test
    fun notTheNextUnpaidPayment_isRejected() = runBlocking {
        val loan = testRecurring(
            type = TransactionType.EXPENSE,
            dayOfMonth = 25,
            nextDate = dueDate,
            totalPayments = 12,
            paidCount = 4,
        )
        val repository = FakeRecurringTransactionRepository(listOf(loan))
        val later = ScheduledPayment(loan, dueDate, number = 6)

        val recorded = RecordScheduledPayment(repository)(later, today, today)

        assertFalse(recorded)
        assertTrue(repository.payments.isEmpty())
    }

    @Test
    fun pausedRecurring_isRejected() = runBlocking {
        val salary = testRecurring(dayOfMonth = 25, nextDate = dueDate, isActive = false)
        val repository = FakeRecurringTransactionRepository(listOf(salary))

        val recorded = RecordScheduledPayment(repository)(paymentOf(salary), today, today)

        assertFalse(recorded)
        assertTrue(repository.payments.isEmpty())
    }
}
