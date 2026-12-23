package dev.muffar.moneyfikasi.debt.list

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

class DebtsStateTest {

    private val start = LocalDateTime.of(2026, 12, 1, 9, 0)

    private fun debt(
        person: String,
        direction: DebtDirection = DebtDirection.LENT,
        dueDay: Int? = null,
        startDay: Long = 0,
        paid: Double = 0.0,
    ) = Debt(
        id = UUID.randomUUID(),
        direction = direction,
        person = person,
        amount = 100.0,
        date = start.plusDays(startDay),
        dueDate = dueDay?.let { LocalDate.of(2027, 1, it) },
        payments = if (paid > 0) listOf(DebtPayment(UUID.randomUUID(), paid, start)) else emptyList(),
    )

    @Test
    fun `the earliest due date is on top and settled debts are at the end`() {
        val debts = listOf(
            debt("settled", dueDay = 1, paid = 100.0),
            debt("no due date, older"),
            debt("no due date, newer", startDay = 3),
            debt("due later", dueDay = 20),
            debt("due soon", dueDay = 5, paid = 40.0),
        )
        assertEquals(
            listOf("due soon", "due later", "no due date, newer", "no due date, older", "settled"),
            debts.sortedForList().map { it.person }
        )
    }

    @Test
    fun `the totals count only what is left`() {
        val state = DebtsState(
            listOf(
                debt("Budi", DebtDirection.LENT, paid = 40.0),
                debt("Sari", DebtDirection.LENT, paid = 100.0),
                debt("Koperasi", DebtDirection.BORROWED),
            )
        )
        assertEquals(60.0, state.owedToYou, 0.0)
        assertEquals(100.0, state.youOwe, 0.0)
        assertEquals("not loaded yet", 0.0, DebtsState().youOwe, 0.0)
    }
}
