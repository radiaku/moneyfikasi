package dev.muffar.moneyfikasi.common_ui.component

import org.threeten.bp.LocalDate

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
    val year = if (date.year == today.year) "" else " yyyy"
    return DayTitle(relativeDay, "${weekday}d MMM$year")
}
