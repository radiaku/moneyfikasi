package dev.muffar.moneyfikasi.transaction.add_edit

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionSheetType
import dev.muffar.moneyfikasi.utils.toEmptyUUID
import dev.muffar.moneyfikasi.utils.toFormattedDateTime
import org.threeten.bp.LocalDate
import java.util.UUID

data class AddEditTransactionState(
    val id: UUID? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "0",
    val category :Category = Category(
        id = UUID.fromString("".toEmptyUUID()),
        name = "",
        icon = "",
        color = 0,
        type = CategoryType.INCOME,
    ),
    val wallet: Wallet = Wallet(
        id = UUID.fromString("".toEmptyUUID()),
        name = "",
        icon = "",
        color = 0,
        balance = 0.0,
    ),
    val date: Long = System.currentTimeMillis(),
    val time: Long = System.currentTimeMillis(),
    val hour: Int = time.toFormattedDateTime("H").toInt(),
    val minute: Int = time.toFormattedDateTime("mm").toInt(),
    val note: String = "",
    // Repeat every month (add mode only). The first payment date is a plain date, apart from
    // [date], which is the picker's zone-based millis for a one-off transaction.
    val isRecurring: Boolean = false,
    val name: String = "",
    val hasEnd: Boolean = false,
    val totalPayments: String = "",
    val firstPaymentDate: LocalDate = LocalDate.now(),
    val categories: List<Category> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val bottomSheetType: AddEditTransactionSheetType? = null,
)