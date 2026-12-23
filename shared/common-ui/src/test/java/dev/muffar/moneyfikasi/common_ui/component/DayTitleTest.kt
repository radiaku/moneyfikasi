package dev.muffar.moneyfikasi.common_ui.component

import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

class DayTitleTest {

    private val today = LocalDate.of(2026, 12, 23)

    @Test
    fun `today is named and keeps its weekday in the date`() {
        assertTitle(today, today, RelativeDay.TODAY, "Wed, 23 Dec")
    }

    @Test
    fun `the day before is yesterday`() {
        assertTitle(LocalDate.of(2026, 12, 22), today, RelativeDay.YESTERDAY, "Tue, 22 Dec")
    }

    @Test
    fun `any other day has no relative name`() {
        assertTitle(LocalDate.of(2026, 12, 21), today, null, "21 Dec")
        assertTitle(LocalDate.of(2026, 12, 24), today, null, "24 Dec")
    }

    @Test
    fun `the year shows only when it is not the current one`() {
        assertTitle(LocalDate.of(2025, 12, 23), today, null, "23 Dec 2025")
        assertTitle(LocalDate.of(2027, 1, 5), today, null, "5 Jan 2027")
    }

    @Test
    fun `on new year's day yesterday shows last year`() {
        val newYear = LocalDate.of(2027, 1, 1)
        assertTitle(LocalDate.of(2026, 12, 31), newYear, RelativeDay.YESTERDAY, "Thu, 31 Dec 2026")
    }

    @Test
    fun `a row shows the year only when it is not the current one`() {
        val phoneLocale = Locale.getDefault()
        Locale.setDefault(Locale.ENGLISH)
        try {
            assertEquals("5 Dec", rowDate(LocalDate.of(2026, 12, 5), today))
            assertEquals("5 Dec 2025", rowDate(LocalDate.of(2025, 12, 5), today))
        } finally {
            Locale.setDefault(phoneLocale)
        }
    }

    private fun assertTitle(
        date: LocalDate,
        today: LocalDate,
        relativeDay: RelativeDay?,
        text: String,
    ) {
        val title = dayTitle(date, today)
        assertEquals(relativeDay, title.relativeDay)
        assertEquals(
            text,
            date.format(DateTimeFormatter.ofPattern(title.datePattern, Locale.ENGLISH))
        )
    }
}
