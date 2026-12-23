package dev.muffar.moneyfikasi.domain.wallet

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.wallet.WalletRepository
import kotlinx.coroutines.flow.Flow

class GetAllWallets(
    private val walletRepository: WalletRepository
) {

    suspend operator fun invoke(): Flow<List<Wallet>> {
        return walletRepository.getAllWallets()
    }
}