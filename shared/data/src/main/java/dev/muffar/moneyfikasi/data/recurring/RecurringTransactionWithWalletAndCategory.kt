package dev.muffar.moneyfikasi.data.recurring

import androidx.room.Embedded
import androidx.room.Relation
import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity

data class RecurringTransactionWithWalletAndCategory(
    @Embedded
    val recurring: RecurringTransactionEntity,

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
