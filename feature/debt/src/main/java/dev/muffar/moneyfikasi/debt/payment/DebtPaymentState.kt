package dev.muffar.moneyfikasi.debt.payment

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import dev.muffar.moneyfikasi.domain.debt.DebtPaymentDraft
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.utils.toAmount
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

data class DebtPaymentState(
    /** Null until it is loaded. */
    val debt: Debt? = null,
    /** The payment being edited, as it is stored; null when adding one. */
    val stored: DebtPayment? = null,
    val amount: String = "0",
    val changesWallet: Boolean = true,
    val wallet: Wallet? = null,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val note: String = "",
    val wallets: List<Wallet> = emptyList(),
    val sheet: DebtPaymentSheet? = null,
    val showDeleteAlert: Boolean = false,
) {
    val isEdit: Boolean get() = stored != null

    /** The most this payment can be. */
    val left: Double get() = debt?.leftWithout(stored?.id) ?: 0.0

    /** The balance [wallet] would have after saving. When editing, the stored payment is undone first. */
    fun balanceAfter(wallet: Wallet): Double {
        val debt = debt ?: return wallet.balance
        val storedChange = stored?.let { debt.balanceChange(it, wallet.id) } ?: 0.0
        return wallet.balance - storedChange + toDraft(debt).balanceChange(debt.direction, wallet.id)
    }

    fun toDraft(debt: Debt) = DebtPaymentDraft(
        id = stored?.id,
        debtId = debt.id,
        amount = amount.toAmount(),
        date = date.atTime(time.hour, time.minute),
        changesWallet = changesWallet,
        wallet = wallet,
        note = note,
    )
}

enum class DebtPaymentSheet { WALLET, DATE, TIME }
