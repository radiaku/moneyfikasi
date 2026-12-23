package dev.muffar.moneyfikasi.domain.wallet

import java.util.UUID

class DeleteWallet(
    private val walletRepository: WalletRepository
) {

    suspend operator fun invoke(id: UUID) {
        walletRepository.deleteWallet(id)
    }
}