package dev.muffar.moneyfikasi.domain.reminder

import org.threeten.bp.LocalTime

data class BillReminderSettings(
    val isEnabled: Boolean = false,
    val daysBefore: Int = 1,
    val time: LocalTime = LocalTime.of(9, 0),
) {
    companion object {
        val DAYS_BEFORE_OPTIONS = listOf(1, 2, 3, 7)
    }
}
