package dev.muffar.moneyfikasi.domain.wallet

import dev.muffar.moneyfikasi.domain.wallet.WalletRepository

class DeleteAllWallets(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke() {
        walletRepository.deleteAllWallets()
    }
}