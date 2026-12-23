package dev.muffar.moneyfikasi.domain.reminder

import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import org.threeten.bp.LocalDate
import java.util.UUID

/**
 * A bill that is due in [daysLeft] days. [shortfall] is how much the wallet still needs to cover it
 * and everything that comes before it, or 0 when there is enough.
 */
data class BillReminder(
    val payment: ScheduledPayment,
    val daysLeft: Int,
    val shortfall: Double,
) {
    val key: BillReminderKey
        get() = BillReminderKey(payment.recurring.id, payment.date)
}

/** One payment of one recurring item, so the same bill is never reminded about twice. */
data class BillReminderKey(
    val recurringId: UUID,
    val dueDate: LocalDate,
)
