package dev.muffar.moneyfikasi.domain.wallet

import java.util.UUID

class GetWalletById(
    private val walletRepository: WalletRepository
){

    suspend operator fun invoke(id: UUID): Wallet? {
        return walletRepository.getWalletById(id)
    }
}