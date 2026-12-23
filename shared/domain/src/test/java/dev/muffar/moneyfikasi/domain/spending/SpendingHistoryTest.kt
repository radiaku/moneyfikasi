package dev.muffar.moneyfikasi.domain.spending

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import java.util.UUID

class SpendingHistoryTest {

    private val wallet = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 1000.0)
    private val food = category("Food")
    private val coffee = category("Coffee")
    private val loan = category("Loan")

    private fun category(name: String) =
        Category(UUID.randomUUID(), name, "icon", 0L, CategoryType.EXPENSE)

    private fun day(month: Int, day: Int) = LocalDate.of(2024, month, day)

    private fun expense(date: LocalDate, amount: Double, category: Category = food) = Transaction(
        id = UUID.randomUUID(),
        category = category,
        wallet = wallet,
        type = TransactionType.EXPENSE,
        amount = amount,
        date = date.atTime(20, 30)
    )

    private fun history(since: LocalDate?, vararg expenses: Transaction) =
        SpendingHistory(expenses.toList(), since)

    @Test
    fun `compares this month with the same days of the last three months`() {
        val patterns = history(
            day(1, 1),
            expense(day(1, 5), 100.0), expense(day(1, 20), 900.0),
            expense(day(2, 10), 200.0), expense(day(2, 11), 900.0),
            expense(day(3, 1), 300.0),
            expense(day(4, 3), 150.0),
        ).patterns(day(4, 10))

        assertEquals(3, patterns.comparedMonths)
        assertEquals(SpendingComparison(spent = 150.0, usual = 200.0), patterns.thisMonth)
        assertEquals(-25, patterns.thisMonth?.percent)
    }

    @Test
    fun `a shorter month is compared up to its last day`() {
        val patterns = history(day(2, 1), expense(day(2, 29), 100.0), expense(day(3, 30), 50.0))
            .patterns(day(3, 30))
        assertEquals(SpendingComparison(spent = 50.0, usual = 100.0), patterns.thisMonth)
    }

    @Test
    fun `a full month without spending counts as zero`() {
        val patterns = history(day(1, 1), expense(day(3, 5), 300.0)).patterns(day(4, 10))
        assertEquals(listOf(0.0, 0.0, 300.0, 0.0), patterns.months.map { it.amount })
        assertEquals(100.0, patterns.monthlyAverage!!, 0.001)
        assertEquals(100.0, patterns.thisMonth!!.usual, 0.001)
    }

    @Test
    fun `the month that tracking started in is shown but not compared with`() {
        val patterns = history(day(2, 10), expense(day(2, 15), 500.0), expense(day(3, 2), 80.0))
            .patterns(day(3, 20))
        assertEquals(listOf(500.0, 80.0), patterns.months.map { it.amount })
        assertEquals(80.0, patterns.spentThisMonth, 0.0)
        assertNull(patterns.monthlyAverage)
        assertNull(patterns.thisMonth)
        assertEquals(emptyList<CategoryChange>(), patterns.changes)
    }

    @Test
    fun `shows six months at most`() {
        val patterns = history(LocalDate.of(2020, 1, 1), expense(day(7, 1), 10.0)).patterns(day(7, 2))
        assertEquals((2..7).toList(), patterns.months.map { it.month.monthValue })
        assertEquals(day(2, 1), SpendingHistory.firstDay(day(7, 2)))
    }

    @Test
    fun `ranks changes by amount, whether up or down`() {
        val patterns = history(
            day(1, 1),
            expense(day(1, 5), 5.0, coffee), expense(day(2, 5), 15.0, coffee),
            expense(day(1, 5), 1000.0, food), expense(day(2, 5), 800.0, food),
            expense(day(2, 5), 500.0, loan),
        ).patterns(day(2, 10))

        assertEquals(listOf(loan, food, coffee), patterns.changes.map { it.category })
        assertEquals(listOf(500.0, -200.0, 10.0), patterns.changes.map { it.comparison.difference })
        assertEquals(listOf(null, -20, 200), patterns.changes.map { it.comparison.percent })
    }

    @Test
    fun `a category that didn't change isn't listed`() {
        val patterns = history(
            day(1, 1), expense(day(1, 5), 50.0, loan), expense(day(2, 5), 50.0, loan)
        ).patterns(day(2, 10))
        assertEquals(emptyList<CategoryChange>(), patterns.changes)
    }

    @Test
    fun `averages each weekday over whole weeks, without today`() {
        // 1 January 2024 is a Monday, and so is the 29th.
        val patterns = history(
            day(1, 1),
            expense(day(1, 1), 40.0), expense(day(1, 29), 1000.0),
            expense(day(1, 6), 100.0), expense(day(1, 13), 300.0),
        ).patterns(day(1, 29))

        assertEquals(4, patterns.weeks)
        assertEquals(DayOfWeek.values().toList(), patterns.weekdays.map { it.day })
        assertEquals(listOf(10.0, 0.0, 0.0, 0.0, 0.0, 100.0, 0.0), patterns.weekdays.map { it.average })
    }

    @Test
    fun `weekdays need four weeks and use twelve at most`() {
        val tooShort = history(day(1, 2), expense(day(1, 6), 100.0)).patterns(day(1, 29))
        assertEquals(emptyList<WeekdaySpending>(), tooShort.weekdays)

        val long = history(day(1, 1), expense(day(6, 1), 120.0)).patterns(day(6, 10))
        assertEquals(12, long.weeks)
        assertEquals(10.0, long.weekdays.single { it.day == DayOfWeek.SATURDAY }.average, 0.001)
    }

    @Test
    fun `a category that is left out counts nowhere, but can still be picked`() {
        val history = history(
            day(1, 1),
            expense(day(1, 6), 900.0, loan), expense(day(2, 5), 900.0, loan),
            expense(day(1, 6), 30.0, food), expense(day(2, 5), 60.0, food),
        )
        val patterns = history.patterns(day(2, 10), leftOut = setOf(loan.id))

        assertEquals(listOf(loan, food), history.categories)
        assertEquals(listOf(30.0, 60.0), patterns.months.map { it.amount })
        assertEquals(SpendingComparison(spent = 60.0, usual = 30.0), patterns.thisMonth)
        assertEquals(listOf(food), patterns.changes.map { it.category })
        assertEquals(90.0, patterns.weekdays.sumOf { it.average } * patterns.weeks, 0.001)
    }

    @Test
    fun `an expense dated after today isn't counted yet`() {
        val patterns = history(day(1, 1), expense(day(2, 25), 70.0)).patterns(day(2, 10))
        assertEquals(0.0, patterns.spentThisMonth, 0.0)
        assertFalse(patterns.hasSpending)
    }

    @Test
    fun `works without any transactions`() {
        val patterns = history(since = null).patterns(day(2, 10))
        assertFalse(patterns.hasSpending)
        assertNull(patterns.thisMonth)
        assertEquals(emptyList<WeekdaySpending>(), patterns.weekdays)
    }
}
