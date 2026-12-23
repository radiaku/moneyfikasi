package dev.muffar.moneyfikasi.data.reminder

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dev.muffar.moneyfikasi.domain.reminder.BillReminderKey
import dev.muffar.moneyfikasi.domain.reminder.BillReminderRepository
import dev.muffar.moneyfikasi.domain.reminder.BillReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import java.util.UUID
import javax.inject.Inject

class BillReminderRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : BillReminderRepository {

    override fun getSettings(): Flow<BillReminderSettings> = dataStore.data.map { preferences ->
        val default = BillReminderSettings()
        BillReminderSettings(
            isEnabled = preferences[ENABLED] ?: default.isEnabled,
            daysBefore = preferences[DAYS_BEFORE] ?: default.daysBefore,
            time = preferences[SECOND_OF_DAY]?.let { LocalTime.ofSecondOfDay(it.toLong()) }
                ?: default.time,
        )
    }

    override suspend fun saveSettings(settings: BillReminderSettings) {
        dataStore.edit {
            it[ENABLED] = settings.isEnabled
            it[DAYS_BEFORE] = settings.daysBefore
            it[SECOND_OF_DAY] = settings.time.toSecondOfDay()
        }
    }

    override suspend fun getSent(): Set<BillReminderKey> =
        dataStore.data.first()[SENT].orEmpty().map { it.toKey() }.toSet()

    override suspend fun markSent(key: BillReminderKey) {
        dataStore.edit { it[SENT] = it[SENT].orEmpty() + key.toText() }
    }

    override suspend fun forgetSentBefore(date: LocalDate) {
        dataStore.edit { preferences ->
            preferences[SENT] = preferences[SENT].orEmpty()
                .filterNot { it.toKey().dueDate.isBefore(date) }
                .toSet()
        }
    }

    private fun BillReminderKey.toText() = "$recurringId$SEPARATOR$dueDate"

    private fun String.toKey() = BillReminderKey(
        recurringId = UUID.fromString(substringBefore(SEPARATOR)),
        dueDate = LocalDate.parse(substringAfter(SEPARATOR)),
    )

    private companion object {
        const val SEPARATOR = "|"
        val ENABLED = booleanPreferencesKey("bill_reminders_enabled")
        val DAYS_BEFORE = intPreferencesKey("bill_reminders_days_before")
        val SECOND_OF_DAY = intPreferencesKey("bill_reminders_second_of_day")
        val SENT = stringSetPreferencesKey("bill_reminders_sent")
    }
}
