package dev.muffar.moneyfikasi.domain.usecase.recurring

import dev.muffar.moneyfikasi.domain.model.MonthlySchedule
import dev.muffar.moneyfikasi.domain.repository.RecurringTransactionRepository
import org.threeten.bp.LocalDate

/**
 * Adds every recurring payment that is due on or before [today] and not added yet, including
 * months missed while the app was closed. Safe to run more than once, or twice at the same time:
 * a payment is only ever added once. Returns how many payments it added.
 */
class AddDueRecurringTransactions(
    private val repository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(today: LocalDate): Int {
        var added = 0
        for (recurring in repository.getActive()) {
            var paid = recurring.paidCount
            for (date in recurring.dueDates(today)) {
                val recorded = repository.recordPayment(
                    recurringId = recurring.id,
                    expectedPaidCount = paid,
                    nextDate = MonthlySchedule.following(date, recurring.dayOfMonth),
                    payment = recurring.paymentOn(date, number = paid + 1),
                    balanceChange = recurring.balanceChange,
                )
                if (!recorded) break
                paid++
                added++
            }
        }
        return added
    }
}
