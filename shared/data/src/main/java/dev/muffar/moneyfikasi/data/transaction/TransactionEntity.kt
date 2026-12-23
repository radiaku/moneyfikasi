package dev.muffar.moneyfikasi.data.transaction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import java.util.UUID
import org.threeten.bp.LocalDateTime

@Entity(tableName = "transactions", foreignKeys = [
    ForeignKey(
        entity = WalletEntity::class,
        parentColumns = ["id"],
        childColumns = ["wallet_id"],
        onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
        entity = CategoryEntity::class,
        parentColumns = ["id"],
        childColumns = ["category_id"],
        onDelete = ForeignKey.CASCADE
    )
])
data class TransactionEntity(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: UUID,

    @ColumnInfo(name = "wallet_id")
    val walletId: UUID,

    @ColumnInfo(name = "category_id")
    val categoryId: UUID,

    @ColumnInfo(name = "type")
    val type: TransactionType,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "date")
    val date: LocalDateTime,

    @ColumnInfo(name = "note")
    val note: String? = null,
)