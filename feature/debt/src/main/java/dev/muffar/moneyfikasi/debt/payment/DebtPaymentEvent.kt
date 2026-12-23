package dev.muffar.moneyfikasi.debt.payment

import dev.muffar.moneyfikasi.domain.wallet.Wallet

sealed class DebtPaymentEvent {
    data class OnAmountChange(val amount: String) : DebtPaymentEvent()
    data object OnPayAll : DebtPaymentEvent()
    data class OnChangesWalletChange(val changesWallet: Boolean) : DebtPaymentEvent()
    data class OnWalletSelect(val wallet: Wallet) : DebtPaymentEvent()
    data class OnDateSelect(val pickerMillis: Long) : DebtPaymentEvent()
    data class OnTimeSelect(val hour: Int, val minute: Int) : DebtPaymentEvent()
    data class OnNoteChange(val note: String) : DebtPaymentEvent()
    data class OnShowSheet(val sheet: DebtPaymentSheet?) : DebtPaymentEvent()
    data class OnShowDeleteAlert(val show: Boolean) : DebtPaymentEvent()
    data object OnSave : DebtPaymentEvent()
    data object OnDelete : DebtPaymentEvent()
}
