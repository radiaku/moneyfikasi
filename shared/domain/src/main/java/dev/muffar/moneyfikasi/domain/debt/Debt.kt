package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

/**
 * Money borrowed from or lent to a [person], paid back freely. It is neither income nor an expense,
 * so it never counts in the totals. A fixed amount every month is a recurring transaction instead.
 *
 * [wallet] is the one whose balance changed; null when none did, such as for a debt from before the
 * app was used.
 */
data class Debt(
    val id: UUID,
    val direction: DebtDirection,
    val person: String,
    val amount: Double,
    val date: LocalDateTime,
    val dueDate: LocalDate? = null,
    val wallet: Wallet? = null,
    val note: String? = null,
    val payments: List<DebtPayment> = emptyList(),
) {
    val paid: Double get() = payments.sumOf { it.amount }

    /** Calculated from the payments and never stored, so the two can't disagree. */
    val left: Double get() = amount - paid

    val isSettled: Boolean get() = left <= 0.0

    fun isOverdue(today: LocalDate): Boolean =
        !isSettled && dueDate != null && dueDate.isBefore(today)

    /** What would be left if payment [paymentId] didn't exist. */
    fun leftWithout(paymentId: UUID?): Double =
        amount - payments.filter { it.id != paymentId }.sumOf { it.amount }

    /** How much borrowing or lending it changed the balance of wallet [walletId], without payments. */
    fun balanceChange(walletId: UUID): Double =
        if (wallet?.id == walletId) direction.startChange(amount) else 0.0

    /** How much [payment] changed the balance of wallet [walletId]. */
    fun balanceChange(payment: DebtPayment, walletId: UUID): Double =
        if (payment.wallet?.id == walletId) direction.paymentChange(payment.amount) else 0.0
}

/** Part of a debt that was paid back, by the user or to the user. [wallet] is as in [Debt]. */
data class DebtPayment(
    val id: UUID,
    val amount: Double,
    val date: LocalDateTime,
    val wallet: Wallet? = null,
    val note: String? = null,
)

/** What is still to be paid back in one direction, over all debts. */
fun List<Debt>.left(direction: DebtDirection): Double =
    filter { it.direction == direction }.sumOf { it.left }

class InvalidDebtException(override val message: String) : Exception(message)
