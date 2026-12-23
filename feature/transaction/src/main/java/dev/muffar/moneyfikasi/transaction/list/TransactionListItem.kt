package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.debt.DebtMovement
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import org.threeten.bp.LocalDateTime

/** A row of the transactions list: something that happened, or a payment still to come. */
sealed interface TransactionListItem {
    val date: LocalDateTime
    val key: String

    /** Without a sign, whether the money came in, went out or moved. */
    val amount: Double

    data class Recorded(val transaction: Transaction) : TransactionListItem {
        override val date: LocalDateTime get() = transaction.date
        override val key: String get() = transaction.id.toString()
        override val amount: Double get() = transaction.amount
    }

    /** Never counted in a total: the money stays with the user. */
    data class Transferred(val transfer: Transfer) : TransactionListItem {
        override val date: LocalDateTime get() = transfer.date
        override val key: String get() = "transfer-${transfer.id}"
        override val amount: Double get() = transfer.amount
    }

    /** Never counted in a total either: what was borrowed or lent has to come back. */
    data class DebtMoved(val movement: DebtMovement) : TransactionListItem {
        override val date: LocalDateTime get() = movement.date
        override val key: String get() = "debt-${movement.id}"
        override val amount: Double get() = movement.amount
    }

    data class Scheduled(val payment: ScheduledPayment) : TransactionListItem {
        override val date: LocalDateTime get() = payment.date.atStartOfDay()
        override val key: String get() = "scheduled-${payment.recurring.id}-${payment.number}"
        override val amount: Double get() = payment.recurring.amount
    }
}
