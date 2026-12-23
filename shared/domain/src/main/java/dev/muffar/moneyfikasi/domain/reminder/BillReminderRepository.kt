package dev.muffar.moneyfikasi.domain.reminder

import kotlinx.coroutines.flow.Flow
import org.threeten.bp.LocalDate

interface BillReminderRepository {
    fun getSettings(): Flow<BillReminderSettings>
    suspend fun saveSettings(settings: BillReminderSettings)

    /** The bills the user has already been reminded about. */
    suspend fun getSent(): Set<BillReminderKey>
    suspend fun markSent(key: BillReminderKey)

    /** Drops the bills that were due before [date], so the list doesn't keep growing. */
    suspend fun forgetSentBefore(date: LocalDate)
}
