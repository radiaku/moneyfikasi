package dev.muffar.moneyfikasi.domain.wallet

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.wallet.WalletRepository

class SaveAllWallets(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke(wallets: List<Wallet>) {
        walletRepository.saveAllWallets(wallets)
    }
}