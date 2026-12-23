package dev.muffar.moneyfikasi.data.reminder

import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime

/** The wait before the first run: until [time] today, or none when that has already passed. */
internal fun delayBeforeFirstRun(now: LocalDateTime, time: LocalTime): Duration {
    val today = now.toLocalDate().atTime(time)
    return if (today.isAfter(now)) Duration.between(now, today) else Duration.ZERO
}

/** The wait after a run: until the next time the clock shows [time]. */
internal fun delayBeforeNextRun(now: LocalDateTime, time: LocalTime): Duration {
    val today = now.toLocalDate().atTime(time)
    return Duration.between(now, if (today.isAfter(now)) today else today.plusDays(1))
}
