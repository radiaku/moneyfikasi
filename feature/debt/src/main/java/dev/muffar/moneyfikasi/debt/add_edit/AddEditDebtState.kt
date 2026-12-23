package dev.muffar.moneyfikasi.debt.add_edit

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.debt.DebtDraft
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.utils.toAmount
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

data class AddEditDebtState(
    /** The debt being edited, as it is stored; null when adding one. */
    val stored: Debt? = null,
    val direction: DebtDirection = DebtDirection.BORROWED,
    val person: String = "",
    val amount: String = "0",
    val changesWallet: Boolean = true,
    val wallet: Wallet? = null,
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val dueDate: LocalDate? = null,
    val note: String = "",
    val wallets: List<Wallet> = emptyList(),
    val sheet: AddEditDebtSheet? = null,
) {
    val isEdit: Boolean get() = stored != null

    /** Its payments would go the wrong way otherwise. */
    val canChangeDirection: Boolean get() = stored?.payments.isNullOrEmpty()

    /** The balance [wallet] would have after saving. When editing, the stored debt is undone first. */
    fun balanceAfter(wallet: Wallet): Double {
        val undone = wallet.balance - (stored?.balanceChange(wallet.id) ?: 0.0)
        return undone + toDraft().balanceChange(wallet.id)
    }

    fun toDraft() = DebtDraft(
        id = stored?.id,
        direction = direction,
        person = person,
        amount = amount.toAmount(),
        date = date.atTime(time.hour, time.minute),
        dueDate = dueDate,
        changesWallet = changesWallet,
        wallet = wallet,
        note = note,
    )
}

enum class AddEditDebtSheet { WALLET, DATE, TIME, DUE_DATE }
