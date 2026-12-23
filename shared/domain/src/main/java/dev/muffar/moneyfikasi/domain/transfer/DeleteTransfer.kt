package dev.muffar.moneyfikasi.domain.transfer

import java.util.UUID

class DeleteTransfer(
    private val repository: TransferRepository,
) {
    suspend operator fun invoke(id: UUID) = repository.deleteTransfer(id)
}
