package dev.muffar.moneyfikasi.statistic.detail

import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.statistic.house
import dev.muffar.moneyfikasi.statistic.recorded
import dev.muffar.moneyfikasi.statistic.scheduled
import org.junit.Assert.assertEquals
import org.junit.Test

class StatisticDayTest {

    private val early = recorded(house, 10.0, day = 5, hour = 9)
    private val late = recorded(house, 20.0, day = 5, hour = 18)
    private val sameDay = scheduled(house, 30.0, day = 5)
    private val later = scheduled(house, 40.0, day = 20)

    private val days = statisticDays(listOf(late, early), listOf(sameDay, later))

    @Test
    fun `newest day first, with scheduled payments last in their day`() {
        assertEquals(listOf(20, 5), days.map { it.date.dayOfMonth })
        assertEquals(listOf(StatisticRow.Scheduled(later)), days[0].rows)
        assertEquals(
            listOf(
                StatisticRow.Recorded(late),
                StatisticRow.Recorded(early),
                StatisticRow.Scheduled(sameDay)
            ),
            days[1].rows
        )
    }

    @Test
    fun `a day's balance goes down by what is scheduled`() {
        assertEquals(-30.0, days[1].scheduledBalance, 0.0)
    }

    @Test
    fun `the total includes what is scheduled`() {
        val state = StatisticDetailState(days, CategoryType.EXPENSE)
        assertEquals(70.0, state.scheduled, 0.0)
        assertEquals(100.0, state.total, 0.0)
    }
}
