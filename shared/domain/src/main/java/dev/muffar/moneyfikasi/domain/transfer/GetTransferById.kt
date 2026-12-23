package dev.muffar.moneyfikasi.domain.transfer

import java.util.UUID

class GetTransferById(
    private val repository: TransferRepository,
) {
    suspend operator fun invoke(id: UUID): Transfer? = repository.getTransferById(id)
}
