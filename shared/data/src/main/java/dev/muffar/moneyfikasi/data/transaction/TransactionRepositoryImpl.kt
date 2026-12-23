package dev.muffar.moneyfikasi.data.transaction

import dev.muffar.moneyfikasi.data.transaction.TransactionDao
import dev.muffar.moneyfikasi.data.wallet.toEntity
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
) : TransactionRepository {

    override suspend fun saveTransaction(
        transaction: Transaction,
        wallet: Wallet,
        newWallet: Wallet?,
    ) {
        transactionDao.saveTransactionAndWallet(
            transaction.toEntity(),
            wallet.toEntity(),
            newWallet?.toEntity(),
        )
    }

    override suspend fun saveAllTransactions(transactions: List<Transaction>) {
        transactionDao.saveAll(transactions.map { it.toEntity() })
    }

    override suspend fun deleteTransaction(id: UUID, wallet: Wallet) {
        transactionDao.deleteTransactionAndUpdateWallet(id, wallet.toEntity())
    }

    override suspend fun deleteAllTransactions() {
        transactionDao.deleteAll()
    }

    override suspend fun getAllTransactions(
        startDateRange: Long,
        endDateRange: Long,
        categories: Set<UUID>?,
        wallets: Set<UUID>?,
    ): Flow<List<Transaction>> {
        return transactionDao
            .getAllWithWalletAndCategory(startDateRange, endDateRange, categories, wallets)
            .map { it.mapToModel() }
    }

    override suspend fun getTransactions(query: String): Flow<List<Transaction>> {
        return transactionDao
            .getTransactionsWithWalletAndCategory(query)
            .map { it.mapToModel() }
    }

    override suspend fun getTransactionById(id: UUID): Transaction? {
        return transactionDao.getByIdWithWalletAndCategory(id)?.toModel()
    }
}