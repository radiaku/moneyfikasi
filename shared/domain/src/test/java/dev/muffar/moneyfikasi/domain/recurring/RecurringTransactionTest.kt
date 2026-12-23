package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate

class RecurringTransactionTest {

    @Test
    fun dueDates_nextDateInFuture_givesNothing() {
        val recurring = testRecurring(nextDate = LocalDate.of(2024, 2, 5))
        assertTrue(recurring.dueDates(LocalDate.of(2024, 2, 4)).isEmpty())
    }

    @Test
    fun dueDates_threeMonthsMissed_givesThreeDatesInOrder() {
        val recurring = testRecurring(nextDate = LocalDate.of(2024, 1, 5))
        assertEquals(
            listOf(
                LocalDate.of(2024, 1, 5),
                LocalDate.of(2024, 2, 5),
                LocalDate.of(2024, 3, 5),
            ),
            recurring.dueDates(LocalDate.of(2024, 3, 10))
        )
    }

    @Test
    fun dueDates_stopsAtTotalPayments() {
        val recurring = testRecurring(
            nextDate = LocalDate.of(2024, 1, 5),
            totalPayments = 3,
            paidCount = 1,
        )
        assertEquals(
            listOf(LocalDate.of(2024, 1, 5), LocalDate.of(2024, 2, 5)),
            recurring.dueDates(LocalDate.of(2025, 1, 1))
        )
    }

    @Test
    fun dueDates_inactive_givesNothing() {
        val recurring = testRecurring(isActive = false)
        assertTrue(recurring.dueDates(LocalDate.of(2025, 1, 1)).isEmpty())
    }

    @Test
    fun dueDates_day31AcrossFebruary_comesBackTo31March() {
        val recurring = testRecurring(dayOfMonth = 31, nextDate = LocalDate.of(2023, 1, 31))
        assertEquals(
            listOf(
                LocalDate.of(2023, 1, 31),
                LocalDate.of(2023, 2, 28),
                LocalDate.of(2023, 3, 31),
            ),
            recurring.dueDates(LocalDate.of(2023, 3, 31))
        )
    }

    @Test
    fun paymentOn_loan_labelsWithPaymentNumber() {
        val recurring = testRecurring(
            name = "Motor",
            type = TransactionType.EXPENSE,
            totalPayments = 24,
        )
        val payment = recurring.paymentOn(LocalDate.of(2024, 1, 5), number = 3)
        assertEquals("Motor (3/24)", payment.note)
        assertEquals(LocalDate.of(2024, 1, 5).atStartOfDay(), payment.date)
        assertEquals(recurring.wallet, payment.wallet)
        assertEquals(recurring.category, payment.category)
    }

    @Test
    fun paymentOn_salary_isJustTheName() {
        val payment = testRecurring(name = "Salary").paymentOn(LocalDate.of(2024, 1, 5), number = 7)
        assertEquals("Salary", payment.note)
    }

    @Test
    fun paymentOn_withNote_appendsIt() {
        val payment = testRecurring(name = "Motor", totalPayments = 12, note = "Bank A")
            .paymentOn(LocalDate.of(2024, 1, 5), number = 1)
        assertEquals("Motor (1/12) - Bank A", payment.note)
    }
}
