package dev.muffar.moneyfikasi.domain.reminder

import kotlinx.coroutines.flow.Flow

class GetBillReminderSettings(
    private val repository: BillReminderRepository,
) {
    operator fun invoke(): Flow<BillReminderSettings> = repository.getSettings()
}
