package dev.muffar.moneyfikasi.domain.debt

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate

class DebtTest {

    private val today = LocalDate.of(2026, 12, 24)

    @Test
    fun `what is left goes down with each payment`() {
        val debt = testDebt(payments = listOf(testPayment(250_000.0), testPayment(100_000.0)))
        assertEquals(350_000.0, debt.paid, 0.0)
        assertEquals(400_000.0, debt.left, 0.0)
        assertFalse(debt.isSettled)
    }

    @Test
    fun `a debt is settled once everything is paid back`() {
        val debt = testDebt(payments = listOf(testPayment(500_000.0), testPayment(250_000.0)))
        assertEquals(0.0, debt.left, 0.0)
        assertTrue(debt.isSettled)
    }

    @Test
    fun `a payment being edited doesn't count as paid`() {
        val edited = testPayment(250_000.0)
        val debt = testDebt(payments = listOf(edited, testPayment(100_000.0)))
        assertEquals(650_000.0, debt.leftWithout(edited.id), 0.0)
        assertEquals("a new one", 400_000.0, debt.leftWithout(null), 0.0)
    }

    @Test
    fun `overdue the day after the due date, until it is settled`() {
        assertFalse("no due date", testDebt().isOverdue(today))
        assertFalse("due today", testDebt(dueDate = today).isOverdue(today))

        val late = testDebt(dueDate = today.minusDays(1))
        assertTrue(late.isOverdue(today))
        assertFalse(late.copy(payments = listOf(testPayment(750_000.0))).isOverdue(today))
    }

    @Test
    fun `lending takes money out and getting it back returns it`() {
        val payment = testPayment(250_000.0)
        val debt = testDebt(DebtDirection.LENT)
        assertEquals(-750_000.0, debt.balanceChange(bca.id), 0.0)
        assertEquals(250_000.0, debt.balanceChange(payment, bca.id), 0.0)
        assertEquals("another wallet", 0.0, debt.balanceChange(cash.id), 0.0)
        assertEquals("another wallet", 0.0, debt.balanceChange(payment, cash.id), 0.0)
    }

    @Test
    fun `borrowing brings money in and paying back takes it out`() {
        val payment = testPayment(250_000.0)
        val debt = testDebt(DebtDirection.BORROWED)
        assertEquals(750_000.0, debt.balanceChange(bca.id), 0.0)
        assertEquals(-250_000.0, debt.balanceChange(payment, bca.id), 0.0)
    }

    @Test
    fun `totals keep the two directions apart`() {
        val debts = listOf(
            testDebt(DebtDirection.LENT, 750_000.0, payments = listOf(testPayment(250_000.0))),
            testDebt(DebtDirection.LENT, 100_000.0),
            testDebt(DebtDirection.BORROWED, 1_500_000.0),
        )
        assertEquals(600_000.0, debts.left(DebtDirection.LENT), 0.0)
        assertEquals(1_500_000.0, debts.left(DebtDirection.BORROWED), 0.0)
    }
}
