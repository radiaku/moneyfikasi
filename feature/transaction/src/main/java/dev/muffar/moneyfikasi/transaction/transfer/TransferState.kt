package dev.muffar.moneyfikasi.transaction.transfer

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.transfer.TransferDraft
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

data class TransferState(
    /** The transfer being edited, as it is stored; null when adding one. */
    val stored: Transfer? = null,
    val from: Wallet? = null,
    val to: Wallet? = null,
    val amount: String = "0",
    val fee: String = "0",
    val feeCategory: Category? = null,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val note: String = "",
    val wallets: List<Wallet> = emptyList(),
    val categories: List<Category> = emptyList(),
    val sheet: TransferSheet? = null,
    val showDeleteAlert: Boolean = false,
) {
    val isEdit: Boolean get() = stored != null
    val hasFee: Boolean get() = fee.toAmount() > 0.0

    /** The balance [wallet] would have after saving. When editing, the stored transfer is undone first. */
    fun balanceAfter(wallet: Wallet): Double {
        val undone = wallet.balance - (stored?.balanceChange(wallet.id) ?: 0.0)
        return undone + toDraft().balanceChange(wallet.id)
    }

    fun toDraft() = TransferDraft(
        id = stored?.id,
        from = from,
        to = to,
        amount = amount.toAmount(),
        feeAmount = fee.toAmount(),
        feeCategory = feeCategory,
        date = date.atTime(time.hour, time.minute),
        note = note,
    )
}

enum class TransferSheet { FROM, TO, FEE_CATEGORY, DATE, TIME }

/** Reads only the digits, because the thousands separator depends on the phone's language. */
private fun String.toAmount(): Double = filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
