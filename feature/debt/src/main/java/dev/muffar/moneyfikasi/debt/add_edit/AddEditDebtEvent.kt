package dev.muffar.moneyfikasi.debt.add_edit

import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.wallet.Wallet

sealed class AddEditDebtEvent {
    data class OnDirectionSelect(val direction: DebtDirection) : AddEditDebtEvent()
    data class OnPersonChange(val person: String) : AddEditDebtEvent()
    data class OnAmountChange(val amount: String) : AddEditDebtEvent()
    data class OnChangesWalletChange(val changesWallet: Boolean) : AddEditDebtEvent()
    data class OnWalletSelect(val wallet: Wallet) : AddEditDebtEvent()
    data class OnDateSelect(val pickerMillis: Long) : AddEditDebtEvent()
    data class OnTimeSelect(val hour: Int, val minute: Int) : AddEditDebtEvent()
    data class OnDueDateSelect(val pickerMillis: Long) : AddEditDebtEvent()
    data object OnDueDateRemove : AddEditDebtEvent()
    data class OnNoteChange(val note: String) : AddEditDebtEvent()
    data class OnShowSheet(val sheet: AddEditDebtSheet?) : AddEditDebtEvent()
    data object OnSave : AddEditDebtEvent()
}
