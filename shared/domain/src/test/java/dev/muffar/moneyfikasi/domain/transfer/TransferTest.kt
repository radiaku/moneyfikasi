package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class TransferTest {

    @Test
    fun `without a fee the total of the two wallets doesn't change`() {
        val draft = testDraft()
        assertEquals(-500_000.0, draft.balanceChange(bca.id), 0.0)
        assertEquals(500_000.0, draft.balanceChange(gopay.id), 0.0)
        assertEquals(0.0, draft.balanceChange(cash.id), 0.0)
    }

    @Test
    fun `the source wallet also pays the fee`() {
        val draft = testDraft(feeAmount = 1_000.0)
        assertEquals(-501_000.0, draft.balanceChange(bca.id), 0.0)
        assertEquals(500_000.0, draft.balanceChange(gopay.id), 0.0)
    }

    @Test
    fun `a fee moved to another wallet counts there`() {
        val transfer = testTransfer().copy(fee = fee(cash))
        assertEquals(-500_000.0, transfer.balanceChange(bca.id), 0.0)
        assertEquals(-1_000.0, transfer.balanceChange(cash.id), 0.0)
    }

    @Test
    fun `a wallet filter keeps transfers on either side`() {
        val out = testTransfer(from = bca, to = gopay)
        val into = testTransfer(from = cash, to = bca)
        val other = testTransfer(from = cash, to = gopay)
        val getTransfers = GetTransfers(FakeTransferRepository(out, into, other))

        assertEquals(listOf(out, into), runBlocking { getTransfers(0, 1, setOf(bca)).first() })
        assertEquals(emptyList<Transfer>(), runBlocking { getTransfers(0, 1, emptySet()).first() })
    }

    private fun fee(wallet: Wallet) = Transaction(
        id = UUID.randomUUID(),
        category = feeCategory,
        wallet = wallet,
        type = TransactionType.EXPENSE,
        amount = 1_000.0,
        date = transferDate,
    )
}
