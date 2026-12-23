package dev.muffar.moneyfikasi.transaction.transfer

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.wallet.Wallet

sealed class TransferEvent {
    data class OnAmountChange(val amount: String) : TransferEvent()
    data class OnFromSelect(val wallet: Wallet) : TransferEvent()
    data class OnToSelect(val wallet: Wallet) : TransferEvent()
    data class OnFeeChange(val fee: String) : TransferEvent()
    data class OnFeeCategorySelect(val category: Category) : TransferEvent()
    data class OnNoteChange(val note: String) : TransferEvent()
    data class OnDateSelect(val pickerMillis: Long) : TransferEvent()
    data class OnTimeSelect(val hour: Int, val minute: Int) : TransferEvent()
    data class OnShowSheet(val sheet: TransferSheet?) : TransferEvent()
    data class OnShowDeleteAlert(val show: Boolean) : TransferEvent()
    data object OnSave : TransferEvent()
    data object OnDelete : TransferEvent()
}
