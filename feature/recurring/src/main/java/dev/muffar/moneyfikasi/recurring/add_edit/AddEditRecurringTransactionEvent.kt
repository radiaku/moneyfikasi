package dev.muffar.moneyfikasi.recurring.add_edit

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringSheetType

sealed class AddEditRecurringTransactionEvent {
    data class OnTypeChange(val type: TransactionType) : AddEditRecurringTransactionEvent()
    data class OnNameChange(val name: String) : AddEditRecurringTransactionEvent()
    data class OnAmountChange(val amount: String) : AddEditRecurringTransactionEvent()
    data class OnCategorySelect(val category: Category) : AddEditRecurringTransactionEvent()
    data class OnWalletSelect(val wallet: Wallet) : AddEditRecurringTransactionEvent()
    /** [date] is the Material 3 date picker's UTC-midnight millis. */
    data class OnDateSelect(val date: Long) : AddEditRecurringTransactionEvent()
    data class OnHasEndChange(val hasEnd: Boolean) : AddEditRecurringTransactionEvent()
    data class OnTotalPaymentsChange(val totalPayments: String) : AddEditRecurringTransactionEvent()
    data class OnNoteChange(val note: String) : AddEditRecurringTransactionEvent()
    data class OnBottomSheetChange(val type: AddEditRecurringSheetType?) : AddEditRecurringTransactionEvent()
    data class OnShowAlert(val showAlert: Boolean) : AddEditRecurringTransactionEvent()
    data object OnSubmit : AddEditRecurringTransactionEvent()
    data object OnToggleActive : AddEditRecurringTransactionEvent()
    data object OnDelete : AddEditRecurringTransactionEvent()
}
