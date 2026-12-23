package dev.muffar.moneyfikasi.domain.reminder

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

class FakeBillReminderRepository(settings: BillReminderSettings) : BillReminderRepository {
    val current = MutableStateFlow(settings)
    val sent = mutableSetOf<BillReminderKey>()

    override fun getSettings(): Flow<BillReminderSettings> = current

    override suspend fun saveSettings(settings: BillReminderSettings) {
        current.value = settings
    }

    override suspend fun getSent(): Set<BillReminderKey> = sent.toSet()

    override suspend fun markSent(key: BillReminderKey) {
        sent += key
    }

    override suspend fun forgetSentBefore(date: LocalDate) {
        sent.removeAll { it.dueDate.isBefore(date) }
    }
}

class FakeBillNotifier(var isAllowed: Boolean = true) : BillNotifier {
    val shown = mutableListOf<BillReminder>()

    override fun canNotify() = isAllowed

    override fun show(reminder: BillReminder) {
        shown += reminder
    }
}

class FakeBillReminderScheduler : BillReminderScheduler {
    val calls = mutableListOf<String>()

    override fun restart(time: LocalTime) {
        calls += "restart $time"
    }

    override fun ensureStarted(time: LocalTime) {
        calls += "ensureStarted $time"
    }

    override fun stop() {
        calls += "stop"
    }
}
