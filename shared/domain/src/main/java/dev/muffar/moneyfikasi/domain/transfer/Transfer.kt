package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDateTime
import java.util.UUID

/**
 * Money moved from one of the user's wallets to another. It is neither income nor an expense, so
 * it never counts in the totals. Only the admin [fee] does: that is an ordinary expense, linked to
 * the transfer.
 */
data class Transfer(
    val id: UUID,
    val from: Wallet,
    val to: Wallet,
    val amount: Double,
    val date: LocalDateTime,
    val note: String? = null,
    val fee: Transaction? = null,
) {
    /** How much the transfer and its fee changed the balance of wallet [walletId]. */
    fun balanceChange(walletId: UUID): Double {
        val moved = movedMoney(walletId, from.id, to.id, amount)
        return if (fee?.wallet?.id == walletId) moved - fee.amount else moved
    }
}

/** What the user has filled in so far. [SaveTransfer] checks it and turns it into a [Transfer]. */
data class TransferDraft(
    val id: UUID? = null,
    val from: Wallet? = null,
    val to: Wallet? = null,
    val amount: Double = 0.0,
    val feeAmount: Double = 0.0,
    val feeCategory: Category? = null,
    val date: LocalDateTime,
    val note: String = "",
) {
    /** How much saving this would change the balance of wallet [walletId]. */
    fun balanceChange(walletId: UUID): Double {
        val moved = movedMoney(walletId, from?.id, to?.id, amount)
        return if (from?.id == walletId) moved - feeAmount else moved
    }
}

private fun movedMoney(walletId: UUID, fromId: UUID?, toId: UUID?, amount: Double): Double {
    val out = if (walletId == fromId) amount else 0.0
    val into = if (walletId == toId) amount else 0.0
    return into - out
}

class InvalidTransferException(override val message: String) : Exception(message)
