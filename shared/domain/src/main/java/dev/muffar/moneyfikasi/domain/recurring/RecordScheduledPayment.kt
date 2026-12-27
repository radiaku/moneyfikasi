package dev.muffar.moneyfikasi.domain.recurring

import org.threeten.bp.LocalDate

/**
 * Records [payment] as a real transaction on [date], before its scheduled day, and moves the
 * schedule on to the following month. The recurring day itself never changes.
 *
 * Returns false, having written nothing, when [date] is in the future or not before the payment's
 * day, the item is paused or finished, or its schedule changed since [payment] was read.
 */
class RecordScheduledPayment(
    private val repository: RecurringTransactionRepository,
) {

    suspend operator fun invoke(
        payment: ScheduledPayment,
        date: LocalDate,
        today: LocalDate,
    ): Boolean {
        if (date.isAfter(today)) return false
        if (!date.isBefore(payment.date)) return false
        val recurring = repository.getById(payment.recurring.id) ?: return false
        if (!recurring.isActive || recurring.isFinished) return false
        if (!recurring.matches(payment.recurring)) return false
        if (recurring.nextDate != payment.date) return false
        if (payment.number != recurring.paidCount + 1) return false
        return repository.recordPayment(
            recurringId = recurring.id,
            expectedPaidCount = recurring.paidCount,
            nextDate = MonthlySchedule.following(payment.date, recurring.dayOfMonth),
            payment = recurring.paymentOn(date, number = payment.number),
            balanceChange = recurring.balanceChange,
        )
    }

    /** Only the fields that shape the payment and its schedule; a wallet's balance may change. */
    private fun RecurringTransaction.matches(shown: RecurringTransaction): Boolean =
        id == shown.id &&
                name == shown.name &&
                note == shown.note &&
                type == shown.type &&
                amount == shown.amount &&
                wallet.id == shown.wallet.id &&
                category.id == shown.category.id &&
                dayOfMonth == shown.dayOfMonth &&
                nextDate == shown.nextDate &&
                totalPayments == shown.totalPayments &&
                paidCount == shown.paidCount &&
                isActive == shown.isActive
}
