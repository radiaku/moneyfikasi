package dev.muffar.moneyfikasi.data.debt

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "debts",
    foreignKeys = [
        // Deleting a wallet doesn't settle a debt.
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["wallet_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["wallet_id"])]
)
data class DebtEntity(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: UUID,

    @ColumnInfo(name = "direction")
    val direction: DebtDirection,

    @ColumnInfo(name = "person")
    val person: String,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "date")
    val date: LocalDateTime,

    @ColumnInfo(name = "due_date")
    val dueDate: LocalDate? = null,

    @ColumnInfo(name = "wallet_id")
    val walletId: UUID? = null,

    @ColumnInfo(name = "note")
    val note: String? = null,
)
