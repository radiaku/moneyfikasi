package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDateTime
import java.util.UUID

/**
 * One time a debt changed the balance of [wallet]: when it started, or a payment on it. Like a
 * transfer, it is neither income nor an expense.
 */
data class DebtMovement(
    /** The id of the debt itself, or of the payment. */
    val id: UUID,
    val debtId: UUID,
    val kind: DebtMovementKind,
    val person: String,
    val amount: Double,
    val date: LocalDateTime,
    val wallet: Wallet,
    val note: String? = null,
)

enum class DebtMovementKind { BORROWED, LENT, PAID_BACK, GOT_BACK }

/** Leaves out what didn't change a wallet. */
fun Debt.movements(): List<DebtMovement> {
    val start = wallet?.let {
        DebtMovement(id, id, startKind, person, amount, date, it, note)
    }
    val paidBack = payments.mapNotNull { payment ->
        payment.wallet?.let {
            DebtMovement(
                payment.id, id, paymentKind, person, payment.amount, payment.date, it, payment.note
            )
        }
    }
    return listOfNotNull(start) + paidBack
}

private val Debt.startKind: DebtMovementKind
    get() = when (direction) {
        DebtDirection.BORROWED -> DebtMovementKind.BORROWED
        DebtDirection.LENT -> DebtMovementKind.LENT
    }

private val Debt.paymentKind: DebtMovementKind
    get() = when (direction) {
        DebtDirection.BORROWED -> DebtMovementKind.PAID_BACK
        DebtDirection.LENT -> DebtMovementKind.GOT_BACK
    }
