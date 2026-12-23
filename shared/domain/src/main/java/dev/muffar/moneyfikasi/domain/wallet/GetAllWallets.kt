package dev.muffar.moneyfikasi.domain.wallet

import kotlinx.coroutines.flow.Flow

class GetAllWallets(
    private val walletRepository: WalletRepository
) {

    suspend operator fun invoke(): Flow<List<Wallet>> {
        return walletRepository.getAllWallets()
    }
}