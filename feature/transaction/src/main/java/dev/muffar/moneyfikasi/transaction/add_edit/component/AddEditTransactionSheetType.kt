package dev.muffar.moneyfikasi.transaction.add_edit.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.muffar.moneyfikasi.common_ui.component.CategoryPicker
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.FromDateSelectable
import dev.muffar.moneyfikasi.common_ui.component.TimePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.common_ui.component.WalletPicker
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionBottomSheet(
    type: AddEditTransactionSheetType,
    categories: List<Category>,
    wallets: List<Wallet>,
    date: Long,
    isRecurring: Boolean,
    firstPaymentDate: LocalDate,
    hour: Int,
    minute: Int,
    onCategorySelect: (Category) -> Unit,
    onWalletSelect: (Wallet) -> Unit,
    onDateSelect: (Long) -> Unit,
    onTimeSelect: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
    onAddWallet : () -> Unit,
    onAddCategory : () -> Unit
) {
    when (type) {
        AddEditTransactionSheetType.CATEGORY -> CategoryPicker(
            categories = categories,
            onClick = onCategorySelect,
            onAdd = onAddCategory,
            onClose = onDismiss
        )

        AddEditTransactionSheetType.WALLET -> WalletPicker(
            wallets = wallets,
            onClick = onWalletSelect,
            onAdd = onAddWallet,
            onClose = onDismiss
        )

        AddEditTransactionSheetType.DATE -> if (isRecurring) {
            // A past date would add every payment since then straight away, so past days are
            // blocked. Today is allowed.
            DatePickerSheet(
                currentDate = firstPaymentDate.toPickerMillis(),
                selectableDates = remember { FromDateSelectable(LocalDate.now()) },
                onDateSelect = {
                    onDateSelect(it)
                    onDismiss()
                }
            )
        } else {
            DatePickerSheet(
                currentDate = date,
                onDateSelect = {
                    onDateSelect(it)
                    onDismiss()
                }
            )
        }

        AddEditTransactionSheetType.TIME -> TimePickerSheet(
            minute = minute,
            hour = hour,
            onTimeSelect = { mHour, mMinute ->
                onTimeSelect(mHour, mMinute)
                onDismiss()
            }
        )
    }
}

enum class AddEditTransactionSheetType {
    DATE,
    TIME,
    CATEGORY,
    WALLET
}