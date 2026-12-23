package dev.muffar.moneyfikasi.domain.wallet

class SaveAllWallets(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke(wallets: List<Wallet>) {
        walletRepository.saveAllWallets(wallets)
    }
}