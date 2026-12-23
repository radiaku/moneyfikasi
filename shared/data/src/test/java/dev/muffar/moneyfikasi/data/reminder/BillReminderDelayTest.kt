package dev.muffar.moneyfikasi.data.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime

class BillReminderDelayTest {

    private val nine = LocalTime.of(9, 0)
    private fun at(hour: Int, minute: Int = 0) = LocalDateTime.of(2024, 1, 31, hour, minute)

    @Test
    fun `the first run waits for the time, or starts when it has passed`() {
        assertEquals(Duration.ofHours(2), delayBeforeFirstRun(at(7), nine))
        assertEquals(Duration.ZERO, delayBeforeFirstRun(at(9), nine))
        assertEquals(Duration.ZERO, delayBeforeFirstRun(at(15), nine))
    }

    @Test
    fun `the next run is tomorrow, at the same time`() {
        assertEquals(Duration.ofHours(24), delayBeforeNextRun(at(9), nine))
        assertEquals(Duration.ofHours(24).minusMinutes(10), delayBeforeNextRun(at(9, 10), nine))
    }

    @Test
    fun `after a run that was delayed past midnight, the next one is still that morning`() {
        assertEquals(Duration.ofHours(9).minusMinutes(30), delayBeforeNextRun(at(0, 30), nine))
    }
}
