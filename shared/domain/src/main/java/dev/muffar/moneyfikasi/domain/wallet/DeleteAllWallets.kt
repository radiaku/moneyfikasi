package dev.muffar.moneyfikasi.domain.wallet

class DeleteAllWallets(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke() {
        walletRepository.deleteAllWallets()
    }
}