package dev.muffar.moneyfikasi.domain.wallet

import dev.muffar.moneyfikasi.domain.wallet.WalletRepository
import java.util.UUID

class UpdateWallet(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke(id: UUID, isActive: Boolean) {
        walletRepository.updateWallet(id, isActive)
    }
}