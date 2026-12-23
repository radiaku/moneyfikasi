package dev.muffar.moneyfikasi.data.transfer

import dev.muffar.moneyfikasi.data.transaction.toModel
import dev.muffar.moneyfikasi.data.wallet.toModel
import dev.muffar.moneyfikasi.domain.transfer.Transfer

fun TransferWithWalletsAndFee.toModel(): Transfer {
    return Transfer(
        id = transfer.id,
        from = from.toModel(),
        to = to.toModel(),
        amount = transfer.amount,
        date = transfer.date,
        note = transfer.note,
        fee = fee?.toModel(),
    )
}

fun Transfer.toEntity(): TransferEntity {
    return TransferEntity(
        id = id,
        fromWalletId = from.id,
        toWalletId = to.id,
        amount = amount,
        date = date,
        note = note,
        feeTransactionId = fee?.id,
    )
}
