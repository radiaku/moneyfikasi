package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID

class DeleteTransaction(
    private val transactionRepository: TransactionRepository,
) {

    suspend operator fun invoke(id: UUID, wallet: Wallet) {
        transactionRepository.deleteTransaction(id, wallet)
    }
}
