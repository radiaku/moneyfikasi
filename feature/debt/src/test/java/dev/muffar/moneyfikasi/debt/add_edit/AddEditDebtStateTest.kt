package dev.muffar.moneyfikasi.debt.add_edit

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import java.util.UUID

class AddEditDebtStateTest {

    private val bca = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 2_000_000.0)
    private val cash = Wallet(UUID.randomUUID(), "Cash", "icon", 0L, 100_000.0)
    private val state = AddEditDebtState(
        direction = DebtDirection.LENT,
        person = "Budi",
        amount = "750,000",
        wallet = bca,
        date = LocalDate.of(2026, 12, 24),
        time = LocalTime.of(9, 15),
    )
    private val stored = Debt(
        id = UUID.randomUUID(),
        direction = DebtDirection.LENT,
        person = "Budi",
        amount = 750_000.0,
        date = state.toDraft().date,
        wallet = bca,
    )

    @Test
    fun `previews the balance when lending and when borrowing`() {
        assertEquals(1_250_000.0, state.balanceAfter(bca), 0.0)
        val borrowing = state.copy(direction = DebtDirection.BORROWED)
        assertEquals(2_750_000.0, borrowing.balanceAfter(bca), 0.0)
    }

    @Test
    fun `previews no change when no wallet should change`() {
        assertEquals(2_000_000.0, state.copy(changesWallet = false).balanceAfter(bca), 0.0)
    }

    @Test
    fun `previews from the balance before the stored debt when editing`() {
        val bcaNow = bca.copy(balance = 1_250_000.0)
        val editing = state.copy(stored = stored, wallet = bcaNow)
        assertEquals("no change", 1_250_000.0, editing.balanceAfter(bcaNow), 0.0)
        assertEquals(1_900_000.0, editing.copy(amount = "100,000").balanceAfter(bcaNow), 0.0)

        val moved = editing.copy(amount = "75,000", wallet = cash)
        assertEquals("moved", 25_000.0, moved.balanceAfter(cash), 0.0)
    }

    @Test
    fun `the direction is locked once there is a payment`() {
        assertTrue("adding", state.canChangeDirection)
        assertTrue("no payments", state.copy(stored = stored).canChangeDirection)

        val payment = DebtPayment(UUID.randomUUID(), 250_000.0, stored.date)
        val paid = stored.copy(payments = listOf(payment))
        assertFalse(state.copy(stored = paid).canChangeDirection)
    }

    @Test
    fun `reads the amount whatever the thousands separator`() {
        listOf("1,500,000", "1.500.000", "1500000").forEach {
            assertEquals(it, 1_500_000.0, state.copy(amount = it).toDraft().amount, 0.0)
        }
    }
}
