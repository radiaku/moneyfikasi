package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import org.threeten.bp.LocalDateTime

/** A row of the transactions list: either something that happened or a payment still to come. */
sealed interface TransactionListItem {
    val date: LocalDateTime
    val key: String

    data class Recorded(val transaction: Transaction) : TransactionListItem {
        override val date: LocalDateTime get() = transaction.date
        override val key: String get() = transaction.id.toString()
    }

    data class Scheduled(val payment: ScheduledPayment) : TransactionListItem {
        override val date: LocalDateTime get() = payment.date.atStartOfDay()
        override val key: String get() = "scheduled-${payment.recurring.id}-${payment.number}"
    }
}
