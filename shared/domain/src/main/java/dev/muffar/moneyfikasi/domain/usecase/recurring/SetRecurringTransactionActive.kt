package dev.muffar.moneyfikasi.domain.usecase.recurring

import dev.muffar.moneyfikasi.domain.model.MonthlySchedule
import dev.muffar.moneyfikasi.domain.repository.RecurringTransactionRepository
import org.threeten.bp.LocalDate
import java.util.UUID

/**
 * Pauses or resumes a recurring transaction. Payments that fell due while it was paused are
 * skipped: on resume the next date moves to the first payment date from [today] on.
 */
class SetRecurringTransactionActive(
    private val repository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(id: UUID, isActive: Boolean, today: LocalDate) {
        val recurring = repository.getById(id) ?: return
        val nextDate = if (isActive && recurring.nextDate.isBefore(today)) {
            MonthlySchedule.firstOnOrAfter(today, recurring.dayOfMonth)
        } else {
            recurring.nextDate
        }
        repository.save(recurring.copy(isActive = isActive, nextDate = nextDate))
    }
}
