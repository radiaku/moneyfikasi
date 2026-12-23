package dev.muffar.moneyfikasi.transaction.transfer

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import java.util.UUID

class TransferStateTest {

    private val bca = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 9_346_000.0)
    private val gopay = Wallet(UUID.randomUUID(), "Gopay", "icon", 0L, 52_000.0)
    private val category = Category(UUID.randomUUID(), "Other", "icon", 0L, CategoryType.EXPENSE)
    private val state = TransferState(
        from = bca,
        to = gopay,
        amount = "500,000",
        fee = "1,000",
        feeCategory = category,
        date = LocalDate.of(2026, 12, 23),
        time = LocalTime.of(9, 15),
    )

    @Test
    fun `previews both balances when adding`() {
        assertEquals(8_845_000.0, state.balanceAfter(bca), 0.0)
        assertEquals(552_000.0, state.balanceAfter(gopay), 0.0)
    }

    @Test
    fun `previews from the balances before the stored transfer when editing`() {
        val bcaNow = bca.copy(balance = 8_845_000.0)
        val gopayNow = gopay.copy(balance = 552_000.0)
        val editing = state.copy(stored = stored(bcaNow, gopayNow), from = bcaNow, to = gopayNow)

        assertEquals("no change", 8_845_000.0, editing.balanceAfter(bcaNow), 0.0)
        assertEquals("no change", 552_000.0, editing.balanceAfter(gopayNow), 0.0)

        val less = editing.copy(amount = "200,000", fee = "0")
        assertEquals(9_146_000.0, less.balanceAfter(bcaNow), 0.0)
        assertEquals(252_000.0, less.balanceAfter(gopayNow), 0.0)
    }

    @Test
    fun `reads amounts whatever the thousands separator`() {
        listOf("1,500,000", "1.500.000", "1 500 000", "1500000").forEach {
            assertEquals(it, 1_500_000.0, state.copy(amount = it).toDraft().amount, 0.0)
        }
        assertEquals(0.0, state.copy(amount = "").toDraft().amount, 0.0)
    }

    private fun stored(from: Wallet, to: Wallet) = Transfer(
        id = UUID.randomUUID(),
        from = from,
        to = to,
        amount = 500_000.0,
        date = state.toDraft().date,
        fee = Transaction(
            id = UUID.randomUUID(),
            category = category,
            wallet = from,
            type = TransactionType.EXPENSE,
            amount = 1_000.0,
            date = state.toDraft().date,
        ),
    )
}
