package dev.muffar.moneyfikasi.settings.reminder

import org.threeten.bp.LocalTime

sealed class BillRemindersEvent {
    data class OnEnabledChange(val isEnabled: Boolean) : BillRemindersEvent()
    data class OnDaysBeforeSelect(val days: Int) : BillRemindersEvent()
    data class OnTimeSelect(val time: LocalTime) : BillRemindersEvent()
}
