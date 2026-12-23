package dev.muffar.moneyfikasi.domain.reminder

class SaveBillReminderSettings(
    private val repository: BillReminderRepository,
    private val scheduler: BillReminderScheduler,
) {
    suspend operator fun invoke(settings: BillReminderSettings) {
        repository.saveSettings(settings)
        if (settings.isEnabled) scheduler.restart(settings.time) else scheduler.stop()
    }
}
