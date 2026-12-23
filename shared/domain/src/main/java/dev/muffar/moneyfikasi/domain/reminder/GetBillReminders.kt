package dev.muffar.moneyfikasi.domain.reminder

import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import org.threeten.bp.LocalDate
import org.threeten.bp.temporal.ChronoUnit
import java.util.UUID

/** The bills due from tomorrow up to a number of days ahead that haven't been reminded about yet. */
class GetBillReminders(
    private val repository: RecurringTransactionRepository,
) {
    suspend operator fun invoke(
        today: LocalDate,
        daysBefore: Int,
        sent: Set<BillReminderKey>,
    ): List<BillReminder> {
        val balances = mutableMapOf<UUID, Double>()
        return repository.getActive()
            .flatMap {
                it.scheduledPayments(
                    from = today.plusDays(1),
                    to = today.plusDays(daysBefore.toLong()),
                    today = today
                )
            }
            // Salaries take part too: one that comes in before a bill helps to pay it.
            .sortedWith(compareBy<ScheduledPayment> { it.date }
                .thenByDescending { it.recurring.balanceChange })
            .map { payment ->
                val wallet = payment.recurring.wallet
                val balance = balances.getOrDefault(wallet.id, wallet.balance) +
                        payment.recurring.balanceChange
                balances[wallet.id] = balance
                BillReminder(
                    payment = payment,
                    daysLeft = ChronoUnit.DAYS.between(today, payment.date).toInt(),
                    shortfall = maxOf(0.0, -balance)
                )
            }
            .filter { it.payment.recurring.type == TransactionType.EXPENSE }
            .filterNot { it.key in sent }
    }
}
