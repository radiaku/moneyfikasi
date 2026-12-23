package dev.muffar.moneyfikasi.data.transaction

import androidx.room.Embedded
import androidx.room.Relation
import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity

data class TransactionWithWalletAndCategory (
    @Embedded
    val transaction: TransactionEntity,

    @Relation(
        parentColumn = "wallet_id",
        entityColumn = "id"
    )
    val wallet: WalletEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: CategoryEntity
)