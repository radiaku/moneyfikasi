package dev.muffar.moneyfikasi.domain.recurring

import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate

class MonthlyScheduleTest {

    @Test
    fun following_day31FromJanuary_givesLastDayOfFebruary() {
        assertEquals(
            LocalDate.of(2023, 2, 28),
            MonthlySchedule.following(LocalDate.of(2023, 1, 31), 31)
        )
        assertEquals(
            LocalDate.of(2028, 2, 29),
            MonthlySchedule.following(LocalDate.of(2028, 1, 31), 31)
        )
    }

    @Test
    fun following_day31FromFebruary_comesBackTo31March() {
        assertEquals(
            LocalDate.of(2023, 3, 31),
            MonthlySchedule.following(LocalDate.of(2023, 2, 28), 31)
        )
    }

    @Test
    fun following_december_rollsIntoNextYear() {
        assertEquals(
            LocalDate.of(2025, 1, 15),
            MonthlySchedule.following(LocalDate.of(2024, 12, 15), 15)
        )
    }

    @Test
    fun firstOnOrAfter_dayStillAhead_staysInThisMonth() {
        assertEquals(
            LocalDate.of(2024, 5, 20),
            MonthlySchedule.firstOnOrAfter(LocalDate.of(2024, 5, 10), 20)
        )
    }

    @Test
    fun firstOnOrAfter_today_isToday() {
        assertEquals(
            LocalDate.of(2024, 5, 10),
            MonthlySchedule.firstOnOrAfter(LocalDate.of(2024, 5, 10), 10)
        )
    }

    @Test
    fun firstOnOrAfter_dayPassed_movesToNextMonth() {
        assertEquals(
            LocalDate.of(2024, 6, 5),
            MonthlySchedule.firstOnOrAfter(LocalDate.of(2024, 5, 10), 5)
        )
    }
}
