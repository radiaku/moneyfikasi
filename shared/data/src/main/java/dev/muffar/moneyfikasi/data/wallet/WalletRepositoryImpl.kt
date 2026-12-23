package dev.muffar.moneyfikasi.data.wallet

import dev.muffar.moneyfikasi.data.wallet.WalletDao
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.wallet.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao,
) : WalletRepository {
    override suspend fun saveWallet(wallet: Wallet) {
        walletDao.save(wallet.toEntity())
    }

    override suspend fun saveAllWallets(wallets: List<Wallet>) {
        walletDao.saveAll(wallets.mapToEntity())
    }

    override suspend fun updateWallet(id: UUID, isActive: Boolean) {
        walletDao.updateWallet(id, isActive)
    }

    override suspend fun deleteWallet(id: UUID) {
        walletDao.delete(id)
    }

    override suspend fun deleteAllWallets() {
        walletDao.deleteAll()
    }

    override suspend fun getAllWallets(): Flow<List<Wallet>> {
        return walletDao.getAll().map {
            it.mapToModel()
        }
    }

    override suspend fun getWalletById(id: UUID): Wallet? {
        return walletDao.getById(id)?.toModel()
    }
}