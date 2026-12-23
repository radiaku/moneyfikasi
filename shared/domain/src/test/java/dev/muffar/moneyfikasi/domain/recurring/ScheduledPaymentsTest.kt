package dev.muffar.moneyfikasi.domain.recurring

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate

class ScheduledPaymentsTest {

    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    private fun RecurringTransaction.dates(from: LocalDate, to: LocalDate, today: LocalDate) =
        scheduledPayments(from, to, today).map { it.date }

    @Test
    fun rangeEdges_fromAndToAreIncluded() {
        val recurring = testRecurring(nextDate = d(2024, 1, 5))
        val dates = recurring.dates(d(2024, 2, 5), d(2024, 4, 5), d(2024, 1, 1))
        assertEquals(listOf(d(2024, 2, 5), d(2024, 3, 5), d(2024, 4, 5)), dates)
    }

    @Test
    fun todayAndEarlierAreExcluded() {
        val recurring = testRecurring(nextDate = d(2024, 1, 5))
        val dates = recurring.dates(d(2024, 1, 1), d(2024, 3, 31), d(2024, 2, 5))
        assertEquals(listOf(d(2024, 3, 5)), dates)
    }

    @Test
    fun loan_stopsWhenTotalPaymentsReached() {
        val recurring = testRecurring(nextDate = d(2024, 1, 5), totalPayments = 3, paidCount = 1)
        val payments = recurring.scheduledPayments(d(2024, 1, 1), d(2024, 12, 31), d(2023, 12, 1))
        assertEquals(listOf(d(2024, 1, 5), d(2024, 2, 5)), payments.map { it.date })
        assertEquals(listOf(2, 3), payments.map { it.number })
    }

    @Test
    fun salary_isBoundedByTo() {
        val recurring = testRecurring(nextDate = d(2024, 1, 5), totalPayments = null)
        assertEquals(12, recurring.dates(d(2024, 1, 1), d(2024, 12, 31), d(2023, 12, 1)).size)
    }

    @Test
    fun paused_givesNothing() {
        val recurring = testRecurring(isActive = false)
        assertTrue(recurring.dates(d(2024, 1, 1), d(2024, 12, 31), d(2023, 12, 1)).isEmpty())
    }

    @Test
    fun day31_fallsOnLastDayOfFebruary() {
        val recurring = testRecurring(dayOfMonth = 31, nextDate = d(2024, 1, 31))
        val dates = recurring.dates(d(2024, 1, 1), d(2024, 3, 31), d(2023, 12, 1))
        assertEquals(listOf(d(2024, 1, 31), d(2024, 2, 29), d(2024, 3, 31)), dates)
    }

    @Test
    fun numbering_continuesFromPaidCountWhenNextDateIsInThePast() {
        val recurring = testRecurring(nextDate = d(2024, 1, 5), totalPayments = 12, paidCount = 4)
        val payments = recurring.scheduledPayments(d(2024, 1, 1), d(2024, 4, 30), d(2024, 2, 10))
        assertEquals(listOf(d(2024, 3, 5), d(2024, 4, 5)), payments.map { it.date })
        assertEquals(listOf(7, 8), payments.map { it.number })
        assertEquals("Salary (7/12)", payments.first().label)
    }

    @Test
    fun paymentLabel_includesNoteWhenNotBlank() {
        assertEquals("Salary - bonus", testRecurring(note = "bonus").paymentLabel(3))
        assertEquals("Salary", testRecurring(note = " ").paymentLabel(3))
    }

    private fun collect(
        repo: FakeRecurringTransactionRepository,
        categories: Set<dev.muffar.moneyfikasi.domain.category.Category> = emptySet(),
        wallets: Set<dev.muffar.moneyfikasi.domain.wallet.Wallet> = emptySet(),
    ) = runBlocking {
        GetScheduledPayments(repo)(
            d(2024, 1, 1), d(2024, 3, 31), d(2023, 12, 1), categories, wallets,
        ).first()
    }

    @Test
    fun useCase_emptyFiltersMeanAll() {
        val repo = FakeRecurringTransactionRepository(listOf(testRecurring(), testRecurring(name = "Rent")))
        assertEquals(6, collect(repo).size)
    }

    @Test
    fun useCase_filtersByCategory() {
        val a = testRecurring(name = "A")
        val b = testRecurring(name = "B")
        val repo = FakeRecurringTransactionRepository(listOf(a, b))
        val result = collect(repo, categories = setOf(a.category))
        assertEquals(setOf("A"), result.map { it.recurring.name }.toSet())
    }

    @Test
    fun useCase_filtersByWallet() {
        val a = testRecurring(name = "A")
        val b = testRecurring(name = "B")
        val repo = FakeRecurringTransactionRepository(listOf(a, b))
        val result = collect(repo, wallets = setOf(b.wallet))
        assertEquals(setOf("B"), result.map { it.recurring.name }.toSet())
    }

    @Test
    fun useCase_sortsAcrossItemsByDate() {
        val a = testRecurring(name = "A", dayOfMonth = 20, nextDate = d(2024, 1, 20))
        val b = testRecurring(name = "B", dayOfMonth = 5, nextDate = d(2024, 1, 5))
        val result = collect(FakeRecurringTransactionRepository(listOf(a, b)))
        assertEquals(result.map { it.date }.sorted(), result.map { it.date })
        assertEquals("B", result.first().recurring.name)
    }

    @Test
    fun useCase_withoutAnEnd_stopsAtTheEndOfThisMonth() {
        val salary = testRecurring(name = "Salary", dayOfMonth = 25, nextDate = d(2024, 1, 25))
        val loan = testRecurring(name = "Loan", dayOfMonth = 31, nextDate = d(2024, 1, 31), totalPayments = 4)
        val repo = FakeRecurringTransactionRepository(listOf(salary, loan))
        val result = runBlocking {
            GetScheduledPayments(repo)(
                d(-1000, 1, 1), null, d(2024, 1, 10), emptySet(), emptySet()
            ).first()
        }
        assertEquals(
            listOf("Salary" to d(2024, 1, 25), "Loan" to d(2024, 1, 31)),
            result.map { it.recurring.name to it.date }
        )
    }
}
