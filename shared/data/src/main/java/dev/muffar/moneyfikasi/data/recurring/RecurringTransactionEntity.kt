package dev.muffar.moneyfikasi.data.recurring

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.data.wallet.WalletEntity
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import java.util.UUID
import org.threeten.bp.LocalDate

@Entity(
    tableName = "recurring_transactions",
    foreignKeys = [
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
    ],
    indices = [
        Index(value = ["wallet_id"]),
        Index(value = ["category_id"])
    ]
)
data class RecurringTransactionEntity(

    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: UUID,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: TransactionType,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "wallet_id")
    val walletId: UUID,

    @ColumnInfo(name = "category_id")
    val categoryId: UUID,

    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int,

    @ColumnInfo(name = "next_date")
    val nextDate: LocalDate,

    @ColumnInfo(name = "total_payments")
    val totalPayments: Int? = null,

    @ColumnInfo(name = "paid_count")
    val paidCount: Int = 0,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "note")
    val note: String? = null,
)
