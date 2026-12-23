package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

/** What the user has filled in so far. [SaveDebt] checks it and turns it into a [Debt]. */
data class DebtDraft(
    val id: UUID? = null,
    val direction: DebtDirection,
    val person: String,
    val amount: Double,
    val date: LocalDateTime,
    val dueDate: LocalDate? = null,
    /** False when the money moved before the app was used, so no balance may change. */
    val changesWallet: Boolean = true,
    val wallet: Wallet? = null,
    val note: String = "",
) {
    /** How much saving this would change the balance of wallet [walletId]. */
    fun balanceChange(walletId: UUID): Double =
        if (changesWallet && wallet?.id == walletId) direction.startChange(amount) else 0.0
}

/** Like [DebtDraft], for a payment on debt [debtId]. [SaveDebtPayment] checks it. */
data class DebtPaymentDraft(
    val id: UUID? = null,
    val debtId: UUID,
    val amount: Double,
    val date: LocalDateTime,
    val changesWallet: Boolean = true,
    val wallet: Wallet? = null,
    val note: String = "",
) {
    /** How much saving this would change the balance of wallet [walletId]. */
    fun balanceChange(direction: DebtDirection, walletId: UUID): Double =
        if (changesWallet && wallet?.id == walletId) direction.paymentChange(amount) else 0.0
}

/** The wallet whose balance changes, or null when none should. */
internal fun walletToChange(changesWallet: Boolean, wallet: Wallet?): Wallet? =
    if (changesWallet) wallet ?: throw InvalidDebtException("Select wallet please") else null
