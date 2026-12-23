package dev.muffar.moneyfikasi.data.transfer

import dev.muffar.moneyfikasi.data.transaction.toEntity
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.transfer.TransferRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class TransferRepositoryImpl @Inject constructor(
    private val transferDao: TransferDao,
) : TransferRepository {

    override fun getTransfers(start: Long, end: Long): Flow<List<Transfer>> {
        return transferDao.getAll(start, end).map { transfers -> transfers.map { it.toModel() } }
    }

    override suspend fun getTransferById(id: UUID): Transfer? {
        return transferDao.getById(id)?.toModel()
    }

    override suspend fun saveTransfer(transfer: Transfer) {
        transferDao.saveAndMoveMoney(transfer.toEntity(), transfer.fee?.toEntity())
    }

    override suspend fun deleteTransfer(id: UUID) {
        transferDao.deleteAndUndoMoney(id)
    }
}
