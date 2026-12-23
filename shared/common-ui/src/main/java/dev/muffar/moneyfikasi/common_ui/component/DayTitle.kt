package dev.muffar.moneyfikasi.common_ui.component

import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

internal enum class RelativeDay { TODAY, YESTERDAY }

/**
 * How a day is named in a list: [relativeDay] when it has one, else its weekday, followed by the
 * date written with [datePattern].
 */
internal data class DayTitle(
    val relativeDay: RelativeDay?,
    val datePattern: String,
)

/** The weekday moves into the date when "Today" or "Yesterday" takes its place. */
internal fun dayTitle(date: LocalDate, today: LocalDate): DayTitle {
    val relativeDay = when (date) {
        today -> RelativeDay.TODAY
        today.minusDays(1) -> RelativeDay.YESTERDAY
        else -> null
    }
    val weekday = if (relativeDay == null) "" else "EEE, "
    return DayTitle(relativeDay, weekday + datePattern(date, today))
}

/** The date on a row that isn't under a day header. The year shows only when it isn't this one. */
fun rowDate(date: LocalDate, today: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(datePattern(date, today)))

private fun datePattern(date: LocalDate, today: LocalDate): String =
    if (date.year == today.year) "d MMM" else "d MMM yyyy"
