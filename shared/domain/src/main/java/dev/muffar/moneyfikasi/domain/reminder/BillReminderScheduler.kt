package dev.muffar.moneyfikasi.domain.reminder

import org.threeten.bp.LocalTime

/** Sends the reminders once a day, at about the chosen time, also while the app is closed. */
interface BillReminderScheduler {
    /** Starts over with a new [time]. If that has already passed today, it also sends right away. */
    fun restart(time: LocalTime)

    /** Starts only when nothing is planned yet. */
    fun ensureStarted(time: LocalTime)
    fun stop()
}
