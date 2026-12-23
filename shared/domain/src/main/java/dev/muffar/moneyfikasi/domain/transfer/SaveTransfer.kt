package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID

class SaveTransfer(
    private val repository: TransferRepository,
) {

    @Throws(InvalidTransferException::class)
    suspend operator fun invoke(draft: TransferDraft) {
        if (draft.amount <= 0.0) invalid("Amount cannot be zero")
        val from = draft.from ?: invalid("Select the wallet to move money from")
        val to = draft.to ?: invalid("Select the wallet to move money to")
        if (from.id == to.id) invalid("Choose two different wallets")

        val storedFee = draft.id?.let { repository.getTransferById(it) }?.fee
        repository.saveTransfer(
            Transfer(
                id = draft.id ?: UUID.randomUUID(),
                from = from,
                to = to,
                amount = draft.amount,
                date = draft.date,
                note = draft.note.trim().ifBlank { null },
                fee = feeOf(draft, from, storedFee),
            )
        )
    }

    /** The fee is paid from the source wallet. One that already exists keeps its id and note. */
    private fun feeOf(draft: TransferDraft, from: Wallet, storedFee: Transaction?): Transaction? {
        if (draft.feeAmount <= 0.0) return null
        return Transaction(
            id = storedFee?.id ?: UUID.randomUUID(),
            category = draft.feeCategory ?: invalid("Select a category for the admin fee"),
            wallet = from,
            type = TransactionType.EXPENSE,
            amount = draft.feeAmount,
            date = draft.date,
            note = storedFee?.note ?: FEE_NOTE,
        )
    }

    private fun invalid(message: String): Nothing = throw InvalidTransferException(message)

    private companion object {
        const val FEE_NOTE = "Admin fee"
    }
}
