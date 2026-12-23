package dev.muffar.moneyfikasi.domain.reminder

import kotlinx.coroutines.flow.first
import org.threeten.bp.LocalDate

/** Reminds the user about each upcoming bill once. Safe to run more than once a day. */
class SendBillReminders(
    private val getBillReminders: GetBillReminders,
    private val repository: BillReminderRepository,
    private val notifier: BillNotifier,
) {
    suspend operator fun invoke(today: LocalDate) {
        val settings = repository.getSettings().first()
        // While notifications are blocked nothing counts as sent, so no bill is lost.
        if (!settings.isEnabled || !notifier.canNotify()) return

        repository.forgetSentBefore(today)
        getBillReminders(today, settings.daysBefore, repository.getSent()).forEach { reminder ->
            notifier.show(reminder)
            repository.markSent(reminder.key)
        }
    }
}
