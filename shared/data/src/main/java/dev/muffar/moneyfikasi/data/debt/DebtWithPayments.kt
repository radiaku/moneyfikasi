package dev.muffar.moneyfikasi.data.debt

import androidx.room.Embedded
import androidx.room.Relation
import dev.muffar.moneyfikasi.data.wallet.WalletEntity

data class DebtWithPayments(
    @Embedded
    val debt: DebtEntity,

    @Relation(
        parentColumn = "wallet_id",
        entityColumn = "id"
    )
    val wallet: WalletEntity?,

    @Relation(
        entity = DebtPaymentEntity::class,
        parentColumn = "id",
        entityColumn = "debt_id"
    )
    val payments: List<DebtPaymentWithWallet>
)

data class DebtPaymentWithWallet(
    @Embedded
    val payment: DebtPaymentEntity,

    @Relation(
        parentColumn = "wallet_id",
        entityColumn = "id"
    )
    val wallet: WalletEntity?
)
