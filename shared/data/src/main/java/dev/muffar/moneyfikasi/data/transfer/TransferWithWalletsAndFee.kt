package dev.muffar.moneyfikasi.data.transfer

import androidx.room.Embedded
import androidx.room.Relation
import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import dev.muffar.moneyfikasi.data.transaction.TransactionWithWalletAndCategory
import dev.muffar.moneyfikasi.data.wallet.WalletEntity

data class TransferWithWalletsAndFee(
    @Embedded
    val transfer: TransferEntity,

    @Relation(
        parentColumn = "from_wallet_id",
        entityColumn = "id"
    )
    val from: WalletEntity,

    @Relation(
        parentColumn = "to_wallet_id",
        entityColumn = "id"
    )
    val to: WalletEntity,

    @Relation(
        entity = TransactionEntity::class,
        parentColumn = "fee_transaction_id",
        entityColumn = "id"
    )
    val fee: TransactionWithWalletAndCategory?
)
