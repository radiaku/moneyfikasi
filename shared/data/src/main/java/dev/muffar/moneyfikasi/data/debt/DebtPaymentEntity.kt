package dev.muffar.moneyfikasi.data.debt

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import org.threeten.bp.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "debt_payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debt_id"],
            onDelete = ForeignKey.CASCADE
        ),
        // Without its wallet a payment still counts towards the debt.
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["debt_id"]),
        Index(value = ["wallet_id"])
    ]
)
data class DebtPaymentEntity(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: UUID,

    @ColumnInfo(name = "debt_id")
    val debtId: UUID,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "date")
    val date: LocalDateTime,

    @ColumnInfo(name = "wallet_id")
    val walletId: UUID? = null,

    @ColumnInfo(name = "note")
    val note: String? = null,
)
