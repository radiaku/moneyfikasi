package dev.muffar.moneyfikasi.domain.usecase.recurring

import dev.muffar.moneyfikasi.domain.model.testRecurring
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate

class SetRecurringTransactionActiveTest {

    @Test
    fun resume_skipsPaymentsMissedWhilePaused() = runBlocking {
        val paused = testRecurring(
            isActive = false,
            dayOfMonth = 5,
            nextDate = LocalDate.of(2024, 1, 5),
        )
        val repository = FakeRecurringTransactionRepository(listOf(paused))

        SetRecurringTransactionActive(repository)(paused.id, true, LocalDate.of(2024, 4, 10))

        val saved = repository.items.getValue(paused.id)
        assertTrue(saved.isActive)
        assertEquals(LocalDate.of(2024, 5, 5), saved.nextDate)
    }

    @Test
    fun resume_dateStillAhead_keepsIt() = runBlocking {
        val paused = testRecurring(isActive = false, nextDate = LocalDate.of(2024, 5, 5))
        val repository = FakeRecurringTransactionRepository(listOf(paused))

        SetRecurringTransactionActive(repository)(paused.id, true, LocalDate.of(2024, 4, 10))

        assertEquals(LocalDate.of(2024, 5, 5), repository.items.getValue(paused.id).nextDate)
    }

    @Test
    fun pause_keepsDate() = runBlocking {
        val running = testRecurring(nextDate = LocalDate.of(2024, 1, 5))
        val repository = FakeRecurringTransactionRepository(listOf(running))

        SetRecurringTransactionActive(repository)(running.id, false, LocalDate.of(2024, 4, 10))

        val saved = repository.items.getValue(running.id)
        assertFalse(saved.isActive)
        assertEquals(LocalDate.of(2024, 1, 5), saved.nextDate)
    }
}
