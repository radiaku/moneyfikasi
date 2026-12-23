package dev.muffar.moneyfikasi.data.transfer

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.muffar.moneyfikasi.data.transaction.TransactionEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import org.threeten.bp.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "transfers",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["from_wallet_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["to_wallet_id"],
            onDelete = ForeignKey.CASCADE
        ),
        // The fee is an ordinary transaction. Deleting it on its own keeps the transfer.
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["fee_transaction_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["from_wallet_id"]),
        Index(value = ["to_wallet_id"]),
        Index(value = ["fee_transaction_id"])
    ]
)
data class TransferEntity(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: UUID,

    @ColumnInfo(name = "from_wallet_id")
    val fromWalletId: UUID,

    @ColumnInfo(name = "to_wallet_id")
    val toWalletId: UUID,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "date")
    val date: LocalDateTime,

    @ColumnInfo(name = "note")
    val note: String? = null,

    @ColumnInfo(name = "fee_transaction_id")
    val feeTransactionId: UUID? = null,
)
