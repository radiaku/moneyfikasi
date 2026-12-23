package dev.muffar.moneyfikasi.domain.reminder

import dev.muffar.moneyfikasi.domain.recurring.FakeRecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.testRecurring
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import java.util.UUID

class GetBillRemindersTest {

    private val today = LocalDate.of(2024, 1, 10)
    private val wallet = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 1000.0)

    private fun bill(name: String, inDays: Long, amount: Double = 100.0) =
        item(name, TransactionType.EXPENSE, inDays, amount)

    private fun item(name: String, type: TransactionType, inDays: Long, amount: Double) =
        today.plusDays(inDays).let { date ->
            testRecurring(
                name = name,
                type = type,
                amount = amount,
                dayOfMonth = date.dayOfMonth,
                nextDate = date
            ).copy(wallet = wallet)
        }

    private fun reminders(
        vararg items: RecurringTransaction,
        daysBefore: Int = 1,
        sent: Set<BillReminderKey> = emptySet(),
    ) = runBlocking {
        GetBillReminders(FakeRecurringTransactionRepository(items.toList()))(today, daysBefore, sent)
    }

    private fun List<BillReminder>.names() = map { it.payment.recurring.name }

    @Test
    fun `reminds about bills from tomorrow to the last day, the soonest first`() {
        val items = arrayOf(bill("today", 0), bill("day 3", 3), bill("tomorrow", 1), bill("day 4", 4))
        assertEquals(listOf("tomorrow"), reminders(*items, daysBefore = 1).names())
        val upToThree = reminders(*items, daysBefore = 3)
        assertEquals(listOf("tomorrow", "day 3"), upToThree.names())
        assertEquals(listOf(1, 3), upToThree.map { it.daysLeft })
    }

    @Test
    fun `leaves out salaries, paused items and paid-off loans`() {
        val salary = item("salary", TransactionType.INCOME, 1, 100.0)
        val paused = bill("paused", 1).copy(isActive = false)
        val paidOff = bill("paid off", 1).copy(totalPayments = 3, paidCount = 3)
        assertEquals(emptyList<String>(), reminders(salary, paused, paidOff).names())
    }

    @Test
    fun `leaves out a bill that was already sent, but not its next month`() {
        val bill = bill("bill", 1)
        val lastMonth = BillReminderKey(bill.id, today.minusMonths(1).plusDays(1))
        assertEquals(1, reminders(bill, sent = setOf(lastMonth)).size)
        val thisMonth = BillReminderKey(bill.id, today.plusDays(1))
        assertEquals(0, reminders(bill, sent = setOf(thisMonth)).size)
    }

    @Test
    fun `a bill on the 31st is due on the last day of a shorter month`() {
        val feb27 = LocalDate.of(2023, 2, 27)
        val bill = testRecurring(
            type = TransactionType.EXPENSE,
            dayOfMonth = 31,
            nextDate = LocalDate.of(2023, 2, 28)
        )
        val reminder = runBlocking {
            GetBillReminders(FakeRecurringTransactionRepository(listOf(bill)))(feb27, 1, emptySet())
        }.single()
        assertEquals(LocalDate.of(2023, 2, 28), reminder.payment.date)
    }

    @Test
    fun `says how much the wallet is short`() {
        assertEquals(0.0, reminders(bill("bill", 1, 1000.0)).single().shortfall, 0.0)
        assertEquals(250.0, reminders(bill("bill", 1, 1250.0)).single().shortfall, 0.0)
    }

    @Test
    fun `counts bills from the same wallet together`() {
        val shortfalls = reminders(bill("first", 1, 700.0), bill("second", 2, 700.0), daysBefore = 2)
            .map { it.shortfall }
        assertEquals(listOf(0.0, 400.0), shortfalls)
    }

    @Test
    fun `a bill that was already sent still uses up the balance`() {
        val first = bill("first", 1, 700.0)
        val sent = setOf(BillReminderKey(first.id, today.plusDays(1)))
        val second = reminders(first, bill("second", 2, 700.0), daysBefore = 2, sent = sent).single()
        assertEquals(400.0, second.shortfall, 0.0)
    }

    @Test
    fun `a salary that comes in first helps to pay the bill`() {
        val salary = item("salary", TransactionType.INCOME, 1, 500.0)
        val bill = bill("bill", 2, 1200.0)
        assertEquals(0.0, reminders(bill, salary, daysBefore = 2).single().shortfall, 0.0)
    }
}
