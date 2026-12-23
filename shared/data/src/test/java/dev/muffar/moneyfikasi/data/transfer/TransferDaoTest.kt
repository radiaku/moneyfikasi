package dev.muffar.moneyfikasi.data.transfer

import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.threeten.bp.LocalDateTime
import java.util.UUID

/** The money logic of [TransferDao], run against an in-memory stand-in for its queries. */
class TransferDaoTest {

    private val bca = UUID.randomUUID()
    private val gopay = UUID.randomUUID()
    private val cash = UUID.randomUUID()
    private val dao = InMemoryTransferDao(bca to 1_000.0, gopay to 50.0, cash to 200.0)

    @Test
    fun `moves the money and takes the fee from the source`() {
        save(transfer(500.0), fee(10.0))
        assertBalances(bca = 490.0, gopay = 550.0, cash = 200.0)
    }

    @Test
    fun `deleting brings every balance back and removes the fee`() {
        val transfer = transfer(500.0)
        save(transfer, fee(10.0))
        delete(transfer.id)

        assertBalances(bca = 1_000.0, gopay = 50.0, cash = 200.0)
        assertTrue(dao.transfers.isEmpty())
        assertTrue(dao.transactions.isEmpty())
    }

    @Test
    fun `editing the amount, wallets and fee leaves only the new effect`() {
        val transfer = transfer(500.0)
        val fee = fee(10.0)
        save(transfer, fee)
        save(
            transfer.copy(fromWalletId = cash, toWalletId = bca, amount = 100.0),
            fee.copy(walletId = cash, amount = 5.0)
        )

        assertBalances(bca = 1_100.0, gopay = 50.0, cash = 95.0)
        assertEquals(1, dao.transactions.size)
    }

    @Test
    fun `swapping the two wallets reverses the money`() {
        val transfer = transfer(500.0)
        save(transfer, null)
        save(transfer.copy(fromWalletId = gopay, toWalletId = bca), null)
        assertBalances(bca = 1_500.0, gopay = -450.0, cash = 200.0)
    }

    @Test
    fun `saving again without changes changes nothing`() {
        val transfer = transfer(500.0)
        val fee = fee(10.0)
        repeat(3) { save(transfer, fee) }
        assertBalances(bca = 490.0, gopay = 550.0, cash = 200.0)
    }

    @Test
    fun `removing and adding a fee on edit`() {
        val transfer = transfer(500.0)
        save(transfer, fee(10.0))
        save(transfer, null)
        assertBalances(bca = 500.0, gopay = 550.0, cash = 200.0)
        assertTrue(dao.transactions.isEmpty())

        save(transfer, fee(20.0))
        assertBalances(bca = 480.0, gopay = 550.0, cash = 200.0)
    }

    @Test
    fun `a fee the user edited by itself is undone as it is now`() {
        val transfer = transfer(500.0)
        val fee = fee(10.0)
        save(transfer, fee)
        // The transaction form moves the fee to cash and makes it 30.
        dao.transactions[fee.id] = fee.copy(walletId = cash, amount = 30.0)
        dao.balances[bca] = dao.balances.getValue(bca) + 10.0
        dao.balances[cash] = dao.balances.getValue(cash) - 30.0

        delete(transfer.id)
        assertBalances(bca = 1_000.0, gopay = 50.0, cash = 200.0)
    }

    @Test
    fun `a fee the user deleted by itself isn't given back twice`() {
        val transfer = transfer(500.0)
        val fee = fee(10.0)
        save(transfer, fee)
        runBlocking { dao.deleteTransaction(fee.id) }
        dao.balances[bca] = dao.balances.getValue(bca) + 10.0

        delete(transfer.id)
        assertBalances(bca = 1_000.0, gopay = 50.0, cash = 200.0)
    }

    @Test
    fun `deleting a transfer that no longer exists changes nothing`() {
        delete(UUID.randomUUID())
        assertBalances(bca = 1_000.0, gopay = 50.0, cash = 200.0)
    }

    private fun transfer(amount: Double) =
        TransferEntity(UUID.randomUUID(), bca, gopay, amount, DATE)

    private fun fee(amount: Double) = TransactionEntity(
        id = UUID.randomUUID(),
        walletId = bca,
        categoryId = UUID.randomUUID(),
        type = TransactionType.EXPENSE,
        amount = amount,
        date = DATE,
    )

    private fun save(transfer: TransferEntity, fee: TransactionEntity?) =
        runBlocking { dao.saveAndMoveMoney(transfer, fee) }

    private fun delete(id: UUID) = runBlocking { dao.deleteAndUndoMoney(id) }

    private fun assertBalances(bca: Double, gopay: Double, cash: Double) {
        assertEquals(
            listOf(bca, gopay, cash),
            listOf(this.bca, this.gopay, this.cash).map { dao.balances.getValue(it) }
        )
    }

    private companion object {
        val DATE: LocalDateTime = LocalDateTime.of(2026, 12, 23, 9, 15)
    }
}

private class InMemoryTransferDao(vararg wallets: Pair<UUID, Double>) : TransferDao {
    val balances = mutableMapOf(*wallets)
    val transfers = mutableMapOf<UUID, TransferEntity>()
    val transactions = mutableMapOf<UUID, TransactionEntity>()

    override suspend fun getEntity(id: UUID) = transfers[id]

    override suspend fun upsert(transfer: TransferEntity) {
        transfers[transfer.id] = transfer
    }

    override suspend fun delete(id: UUID) {
        transfers.remove(id)
    }

    override suspend fun getTransaction(id: UUID) = transactions[id]

    override suspend fun upsertTransaction(transaction: TransactionEntity) {
        transactions[transaction.id] = transaction
    }

    /** Like the real table, which clears the link when the fee goes (ON DELETE SET NULL). */
    override suspend fun deleteTransaction(id: UUID) {
        transactions.remove(id)
        transfers.replaceAll { _, transfer ->
            if (transfer.feeTransactionId == id) transfer.copy(feeTransactionId = null) else transfer
        }
    }

    override suspend fun addToWalletBalance(walletId: UUID, balanceChange: Double) {
        balances[walletId] = balances.getValue(walletId) + balanceChange
    }

    override fun getAll(start: Long, end: Long): Flow<List<TransferWithWalletsAndFee>> =
        throw NotImplementedError()

    override suspend fun getById(id: UUID): TransferWithWalletsAndFee? = throw NotImplementedError()
}
