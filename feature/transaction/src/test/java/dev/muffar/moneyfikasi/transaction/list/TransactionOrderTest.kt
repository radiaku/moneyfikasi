package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.debt.DebtMovement
import dev.muffar.moneyfikasi.domain.debt.DebtMovementKind
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

class TransactionOrderTest {

    private val wallet = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 1000.0)
    private val category = Category(UUID.randomUUID(), "Food", "icon", 0L, CategoryType.EXPENSE)

    private fun at(day: Int, hour: Int) = LocalDateTime.of(2024, 1, day, hour, 0)

    private fun recorded(
        name: String,
        date: LocalDateTime,
        amount: Double = 10.0,
        type: TransactionType = TransactionType.EXPENSE,
    ) = TransactionListItem.Recorded(
        Transaction(UUID.randomUUID(), category, wallet, type, amount, date, name)
    )

    private fun transferred(name: String, date: LocalDateTime, amount: Double = 10.0) =
        TransactionListItem.Transferred(
            Transfer(UUID.randomUUID(), wallet, wallet, amount, date, name)
        )

    private fun debtMoved(name: String, date: LocalDateTime, amount: Double) =
        TransactionListItem.DebtMoved(
            DebtMovement(
                id = UUID.randomUUID(),
                debtId = UUID.randomUUID(),
                kind = DebtMovementKind.LENT,
                person = "Budi",
                amount = amount,
                date = date,
                wallet = wallet,
                note = name,
            )
        )

    private fun scheduled(name: String, day: Int, amount: Double = 10.0): TransactionListItem {
        val date = LocalDate.of(2024, 1, day)
        val recurring = RecurringTransaction(
            id = UUID.randomUUID(),
            name = name,
            type = TransactionType.EXPENSE,
            amount = amount,
            wallet = wallet,
            category = category,
            dayOfMonth = day,
            nextDate = date,
        )
        return TransactionListItem.Scheduled(
            recurring.scheduledPayments(date, date, date.minusDays(1)).single()
        )
    }

    private val TransactionListItem.name: String?
        get() = when (this) {
            is TransactionListItem.Recorded -> transaction.note
            is TransactionListItem.Transferred -> transfer.note
            is TransactionListItem.DebtMoved -> movement.note
            is TransactionListItem.Scheduled -> payment.recurring.name
        }

    /** Every section as its day of the month and the names of its rows. */
    private fun List<TransactionListItem>.shown(order: TransactionOrder) =
        inOrder(order).map { section -> section.day?.dayOfMonth to section.items.map { it.name } }

    private val month = listOf(
        recorded("lunch", at(5, 12)),
        recorded("dinner", at(5, 19)),
        recorded("rent", at(2, 9)),
        scheduled("loan", 5),
        scheduled("internet", 20),
    )

    @Test
    fun `newest first, with scheduled payments last in their day`() {
        assertEquals(
            listOf(
                20 to listOf("internet"),
                5 to listOf("dinner", "lunch", "loan"),
                2 to listOf("rent"),
            ),
            month.shown(TransactionOrder.NEWEST)
        )
    }

    @Test
    fun `oldest first, also within a day`() {
        assertEquals(
            listOf(
                2 to listOf("rent"),
                5 to listOf("lunch", "dinner", "loan"),
                20 to listOf("internet"),
            ),
            month.shown(TransactionOrder.OLDEST)
        )
    }

    @Test
    fun `a transfer stays before its fee, which has the same time`() {
        val items = listOf(transferred("transfer", at(5, 9)), recorded("fee", at(5, 9)))
        val expected = listOf(5 to listOf("transfer", "fee"))
        assertEquals(expected, items.shown(TransactionOrder.NEWEST))
        assertEquals(expected, items.shown(TransactionOrder.OLDEST))
    }

    @Test
    fun `largest first is one list, whether money came in, went out or moved`() {
        val items = listOf(
            recorded("lunch", at(5, 12), 45.0),
            recorded("salary", at(1, 8), 5000.0, TransactionType.INCOME),
            transferred("top up", at(9, 7), 200.0),
            debtMoved("lent", at(12, 7), 750.0),
            scheduled("loan", 20, 850.0),
        )
        val section = items.inOrder(TransactionOrder.LARGEST).single()
        assertNull(section.day)
        assertEquals(
            listOf("salary", "loan", "lent", "top up", "lunch"),
            section.items.map { it.name }
        )
    }

    @Test
    fun `equal amounts go newest first`() {
        val items = listOf(recorded("older", at(3, 8)), recorded("newer", at(4, 8)))
        assertEquals(
            listOf(null to listOf("newer", "older")),
            items.shown(TransactionOrder.LARGEST)
        )
    }

    @Test
    fun `an empty list has no sections in any order`() {
        TransactionOrder.entries.forEach {
            assertEquals(
                it.name,
                emptyList<TransactionListSection>(),
                emptyList<TransactionListItem>().inOrder(it)
            )
        }
    }
}
