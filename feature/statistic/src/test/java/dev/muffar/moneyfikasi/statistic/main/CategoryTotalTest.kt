package dev.muffar.moneyfikasi.statistic.main

import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.statistic.food
import dev.muffar.moneyfikasi.statistic.house
import dev.muffar.moneyfikasi.statistic.recorded
import dev.muffar.moneyfikasi.statistic.salary
import dev.muffar.moneyfikasi.statistic.scheduled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTotalTest {

    @Test
    fun `a month with only scheduled payments is not empty`() {
        val payments = listOf(scheduled(salary, 500.0, day = 25), scheduled(house, 80.0, day = 26))

        assertEquals(
            listOf(CategoryTotal(salary, scheduled = 500.0, scheduledCount = 1)),
            categoryTotals(TransactionType.INCOME, emptyList(), payments)
        )
        assertEquals(
            listOf(CategoryTotal(house, scheduled = 80.0, scheduledCount = 1)),
            categoryTotals(TransactionType.EXPENSE, emptyList(), payments)
        )
    }

    @Test
    fun `without scheduled payments only the transactions count`() {
        val transactions = listOf(recorded(food, 10.0, day = 1), recorded(food, 15.0, day = 2))

        assertEquals(
            listOf(CategoryTotal(food, recorded = 25.0, recordedCount = 2)),
            categoryTotals(TransactionType.EXPENSE, transactions, emptyList())
        )
    }

    @Test
    fun `one category adds both up and keeps them apart`() {
        val total = categoryTotals(
            TransactionType.EXPENSE,
            listOf(recorded(house, 30.0, day = 1)),
            listOf(scheduled(house, 70.0, day = 20), scheduled(house, 5.0, day = 21))
        ).single()

        assertEquals(CategoryTotal(house, 30.0, 1, 75.0, 2), total)
        assertEquals(105.0, total.amount, 0.0)
    }

    @Test
    fun `the largest comes first, counting what is scheduled`() {
        val totals = categoryTotals(
            TransactionType.EXPENSE,
            listOf(recorded(food, 50.0, day = 1), recorded(house, 10.0, day = 1)),
            listOf(scheduled(house, 60.0, day = 20))
        )

        assertEquals(listOf(house, food), totals.map { it.category })
    }

    @Test
    fun `a period with nothing in it has no totals`() {
        assertTrue(categoryTotals(TransactionType.INCOME, emptyList(), emptyList()).isEmpty())
    }
}
