package dev.muffar.moneyfikasi.recurring.add_edit

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringSheetType
import dev.muffar.moneyfikasi.utils.toEmptyUUID
import org.threeten.bp.LocalDate
import java.util.UUID

data class AddEditRecurringTransactionState(
    val id: UUID? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val name: String = "",
    val amount: String = "0",
    val category: Category = Category(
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
    val nextDate: LocalDate = LocalDate.now(),
    val dayOfMonth: Int = nextDate.dayOfMonth,
    val hasEnd: Boolean = false,
    val totalPayments: String = "",
    val paidCount: Int = 0,
    val isActive: Boolean = true,
    val note: String = "",
    val categories: List<Category> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val bottomSheetType: AddEditRecurringSheetType? = null,
    val showAlert: Boolean = false,
)
