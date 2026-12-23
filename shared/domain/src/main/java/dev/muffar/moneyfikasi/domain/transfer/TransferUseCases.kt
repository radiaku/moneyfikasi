package dev.muffar.moneyfikasi.domain.transfer

data class TransferUseCases(
    val getTransfers: GetTransfers,
    val getTransferById: GetTransferById,
    val saveTransfer: SaveTransfer,
    val deleteTransfer: DeleteTransfer,
)
