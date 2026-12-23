package dev.muffar.moneyfikasi.settings.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.reminder.BillReminderSettings
import dev.muffar.moneyfikasi.domain.reminder.BillReminderUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillRemindersViewModel @Inject constructor(
    private val billReminderUseCases: BillReminderUseCases,
) : ViewModel() {

    /** Null until the saved settings have been read. */
    val settings: StateFlow<BillReminderSettings?> = billReminderUseCases.getBillReminderSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onEvent(event: BillRemindersEvent) {
        when (event) {
            is BillRemindersEvent.OnEnabledChange -> change { copy(isEnabled = event.isEnabled) }
            is BillRemindersEvent.OnDaysBeforeSelect -> change { copy(daysBefore = event.days) }
            is BillRemindersEvent.OnTimeSelect -> change { copy(time = event.time) }
        }
    }

    private fun change(update: BillReminderSettings.() -> BillReminderSettings) {
        viewModelScope.launch {
            val stored = billReminderUseCases.getBillReminderSettings().first()
            billReminderUseCases.saveBillReminderSettings(stored.update())
        }
    }
}
