package dev.muffar.moneyfikasi.domain.transfer

import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TransferRepository {
    /** The transfers dated between [start] and [end] (epoch millis, both included), newest first. */
    fun getTransfers(start: Long, end: Long): Flow<List<Transfer>>
    suspend fun getTransferById(id: UUID): Transfer?

    /**
     * Adds [transfer], or replaces the stored one with the same id, together with its fee. The
     * wallets' balances change in the same database transaction; when replacing, what the stored
     * transfer and its fee did is undone first.
     */
    suspend fun saveTransfer(transfer: Transfer)

    /** Deletes the transfer and its fee, and gives the money back to the wallets it came from. */
    suspend fun deleteTransfer(id: UUID)
}
