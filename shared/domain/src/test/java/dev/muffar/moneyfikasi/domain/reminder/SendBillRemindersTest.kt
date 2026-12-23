package dev.muffar.moneyfikasi.domain.reminder

import dev.muffar.moneyfikasi.domain.recurring.FakeRecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.recurring.testRecurring
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

class SendBillRemindersTest {

    private val dueDate = LocalDate.of(2024, 1, 5)
    private val bill = testRecurring(type = TransactionType.EXPENSE, dayOfMonth = 5, nextDate = dueDate)
    private val repository = FakeBillReminderRepository(BillReminderSettings(isEnabled = true))
    private val notifier = FakeBillNotifier()

    private fun runOn(date: LocalDate) = runBlocking {
        val getBillReminders = GetBillReminders(FakeRecurringTransactionRepository(listOf(bill)))
        SendBillReminders(getBillReminders, repository, notifier)(date)
    }

    @Test
    fun `sends one reminder, even when it runs twice`() {
        repeat(2) { runOn(dueDate.minusDays(1)) }
        assertEquals(1, notifier.shown.size)
    }

    @Test
    fun `a missed day still sends one reminder`() {
        repository.current.value = BillReminderSettings(isEnabled = true, daysBefore = 3)
        // Nothing ran on the third day before.
        runOn(dueDate.minusDays(2))
        runOn(dueDate.minusDays(1))
        assertEquals(listOf(2), notifier.shown.map { it.daysLeft })
    }

    @Test
    fun `sends nothing while turned off`() {
        repository.current.value = BillReminderSettings(isEnabled = false)
        runOn(dueDate.minusDays(1))
        assertEquals(0, notifier.shown.size)
    }

    @Test
    fun `a bill is not lost while notifications are blocked`() {
        repository.current.value = BillReminderSettings(isEnabled = true, daysBefore = 2)
        notifier.isAllowed = false
        runOn(dueDate.minusDays(2))
        notifier.isAllowed = true
        runOn(dueDate.minusDays(1))
        assertEquals(1, notifier.shown.size)
    }

    @Test
    fun `forgets bills from the past`() {
        repository.sent += BillReminderKey(bill.id, dueDate.minusMonths(1))
        runOn(dueDate.minusDays(1))
        assertEquals(setOf(BillReminderKey(bill.id, dueDate)), repository.sent)
    }

    @Test
    fun `saving the settings plans or stops the daily reminder`() {
        val scheduler = FakeBillReminderScheduler()
        val save = SaveBillReminderSettings(repository, scheduler)
        val evening = BillReminderSettings(isEnabled = true, time = LocalTime.of(19, 30))
        runBlocking {
            save(evening)
            save(evening.copy(isEnabled = false))
        }
        assertEquals(listOf("restart 19:30", "stop"), scheduler.calls)
    }

    @Test
    fun `resuming only plans it while it is turned on`() {
        val scheduler = FakeBillReminderScheduler()
        val resume = ResumeBillReminders(repository, scheduler)
        runBlocking {
            resume()
            repository.current.value = BillReminderSettings(isEnabled = false)
            resume()
        }
        assertEquals(listOf("ensureStarted 09:00"), scheduler.calls)
    }
}
