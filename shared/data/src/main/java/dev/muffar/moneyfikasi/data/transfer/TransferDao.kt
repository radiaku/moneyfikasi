package dev.muffar.moneyfikasi.data.transfer

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Balances always change relative to what is stored, so no other change to a wallet is lost. */
@Dao
interface TransferDao {

    /**
     * Saves [transfer] and its [fee] and moves the money. When a transfer with this id is already
     * stored, what it and its fee did to the wallets is undone first.
     */
    @Transaction
    suspend fun saveAndMoveMoney(transfer: TransferEntity, fee: TransactionEntity?) {
        getEntity(transfer.id)?.let { stored ->
            undoMoney(stored)
            stored.feeTransactionId?.takeIf { it != fee?.id }?.let { deleteTransaction(it) }
        }
        if (fee != null) {
            upsertTransaction(fee)
            addToWalletBalance(fee.walletId, -fee.amount)
        }
        upsert(transfer.copy(feeTransactionId = fee?.id))
        addToWalletBalance(transfer.fromWalletId, -transfer.amount)
        addToWalletBalance(transfer.toWalletId, transfer.amount)
    }

    /** Deletes a transfer and its fee and undoes what they did to the wallets. */
    @Transaction
    suspend fun deleteAndUndoMoney(id: UUID) {
        val stored = getEntity(id) ?: return
        undoMoney(stored)
        stored.feeTransactionId?.let { deleteTransaction(it) }
        delete(id)
    }

    @Query("SELECT * FROM transfers WHERE id = :id")
    suspend fun getEntity(id: UUID): TransferEntity?

    @Upsert
    suspend fun upsert(transfer: TransferEntity)

    @Query("DELETE FROM transfers WHERE id = :id")
    suspend fun delete(id: UUID)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransaction(id: UUID): TransactionEntity?

    @Upsert
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: UUID)

    @Query("UPDATE wallets SET balance = balance + :balanceChange WHERE id = :walletId")
    suspend fun addToWalletBalance(walletId: UUID, balanceChange: Double)

    @Transaction
    @Query("SELECT * FROM transfers WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun getAll(start: Long, end: Long): Flow<List<TransferWithWalletsAndFee>>

    @Transaction
    @Query("SELECT * FROM transfers WHERE id = :id")
    suspend fun getById(id: UUID): TransferWithWalletsAndFee?
}

/** The fee is read back because the user can edit it by itself, its amount and wallet included. */
private suspend fun TransferDao.undoMoney(stored: TransferEntity) {
    addToWalletBalance(stored.fromWalletId, stored.amount)
    addToWalletBalance(stored.toWalletId, -stored.amount)
    stored.feeTransactionId?.let { getTransaction(it) }?.let { fee ->
        addToWalletBalance(fee.walletId, fee.amount)
    }
}
