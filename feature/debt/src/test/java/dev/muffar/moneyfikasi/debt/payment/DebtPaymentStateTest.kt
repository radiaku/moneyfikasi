package dev.muffar.moneyfikasi.debt.payment

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import java.util.UUID

class DebtPaymentStateTest {

    private val bca = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 1_000_000.0)
    private val date = LocalDateTime.of(2026, 12, 24, 9, 15)
    private val stored = DebtPayment(UUID.randomUUID(), 250_000.0, date, bca)

    private fun state(direction: DebtDirection, vararg payments: DebtPayment) = DebtPaymentState(
        debt = Debt(
            id = UUID.randomUUID(),
            direction = direction,
            person = "Budi",
            amount = 750_000.0,
            date = date,
            payments = payments.toList(),
        ),
        amount = "100,000",
        wallet = bca,
        date = LocalDate.of(2026, 12, 24),
        time = LocalTime.of(9, 15),
    )

    @Test
    fun `getting money back raises the balance and paying back lowers it`() {
        assertEquals(1_100_000.0, state(DebtDirection.LENT).balanceAfter(bca), 0.0)
        assertEquals(900_000.0, state(DebtDirection.BORROWED).balanceAfter(bca), 0.0)
    }

    @Test
    fun `previews from the balance before the stored payment when editing`() {
        val editing = state(DebtDirection.LENT, stored).copy(stored = stored)
        assertEquals(850_000.0, editing.balanceAfter(bca), 0.0)
        assertEquals("no change", 1_000_000.0, editing.copy(amount = "250,000").balanceAfter(bca), 0.0)
        assertEquals("taken out", 750_000.0, editing.copy(changesWallet = false).balanceAfter(bca), 0.0)
    }

    @Test
    fun `what is left leaves out the payment being edited`() {
        val adding = state(DebtDirection.LENT, stored)
        assertEquals(500_000.0, adding.left, 0.0)
        assertEquals(750_000.0, adding.copy(stored = stored).left, 0.0)
    }
}
