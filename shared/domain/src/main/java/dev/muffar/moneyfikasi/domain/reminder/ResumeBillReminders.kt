package dev.muffar.moneyfikasi.domain.reminder

import kotlinx.coroutines.flow.first

/**
 * Makes sure the daily reminder is planned while it is turned on. The phone can lose the plan but
 * keep the setting, for example when it is set up from another phone's backup.
 */
class ResumeBillReminders(
    private val repository: BillReminderRepository,
    private val scheduler: BillReminderScheduler,
) {
    suspend operator fun invoke() {
        val settings = repository.getSettings().first()
        if (settings.isEnabled) scheduler.ensureStarted(settings.time)
    }
}
