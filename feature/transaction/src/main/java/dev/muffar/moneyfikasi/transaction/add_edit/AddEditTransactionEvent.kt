package dev.muffar.moneyfikasi.transaction.add_edit

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionSheetType

sealed class AddEditTransactionEvent {
    data class OnTypeChange(val type: TransactionType) : AddEditTransactionEvent()
    data class OnRecurringChange(val isRecurring: Boolean) : AddEditTransactionEvent()
    data class OnNameChange(val name: String) : AddEditTransactionEvent()
    data class OnHasEndChange(val hasEnd: Boolean) : AddEditTransactionEvent()
    data class OnTotalPaymentsChange(val totalPayments: String) : AddEditTransactionEvent()
    data class OnFirstPaymentDateSelect(val millis: Long) : AddEditTransactionEvent()
    data class OnAmountChange(val amount: String) : AddEditTransactionEvent()
    data class OnCategorySelect(val category: Category) : AddEditTransactionEvent()
    data class OnWalletSelect(val wallet: Wallet) : AddEditTransactionEvent()
    data class OnDateSelect(val date: Long) : AddEditTransactionEvent()
    data class OnTimeSelect(val hour: Int, val minute: Int) : AddEditTransactionEvent()
    data class OnNoteChange(val note: String) : AddEditTransactionEvent()
    data object OnCreateClicked : AddEditTransactionEvent()
    data class OnBottomSheetChange(val type: AddEditTransactionSheetType?) : AddEditTransactionEvent()
}