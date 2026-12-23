package dev.muffar.moneyfikasi.data.reminder

import dev.muffar.moneyfikasi.data.InMemoryDataStore
import dev.muffar.moneyfikasi.domain.reminder.BillReminderKey
import dev.muffar.moneyfikasi.domain.reminder.BillReminderSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import java.util.UUID

class BillReminderRepositoryImplTest {

    private val repository = BillReminderRepositoryImpl(InMemoryDataStore())

    @Test
    fun `is off until the user turns it on`() = runBlocking {
        assertEquals(BillReminderSettings(), repository.getSettings().first())
        assertEquals(false, repository.getSettings().first().isEnabled)
    }

    @Test
    fun `remembers the settings`() = runBlocking {
        val settings = BillReminderSettings(true, 7, LocalTime.of(20, 15))
        repository.saveSettings(settings)
        assertEquals(settings, repository.getSettings().first())
    }

    @Test
    fun `remembers what was sent and forgets the past`() = runBlocking {
        val old = BillReminderKey(UUID.randomUUID(), LocalDate.of(2024, 1, 4))
        val new = BillReminderKey(UUID.randomUUID(), LocalDate.of(2024, 1, 5))
        repository.markSent(old)
        repository.markSent(new)
        assertEquals(setOf(old, new), repository.getSent())
        repository.forgetSentBefore(LocalDate.of(2024, 1, 5))
        assertEquals(setOf(new), repository.getSent())
    }
}
