package dev.muffar.moneyfikasi.statistic.detail

import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import org.threeten.bp.LocalDate

/** One day of a category: what happened, and what is scheduled for it. */
data class StatisticDay(
    val date: LocalDate,
    val transactions: List<Transaction> = emptyList(),
    val scheduled: List<ScheduledPayment> = emptyList(),
) {
    /** The rows in the order they are shown, with the scheduled payments last, like on Home. */
    val rows: List<StatisticRow>
        get() = transactions.map { StatisticRow.Recorded(it) } +
            scheduled.map { StatisticRow.Scheduled(it) }

    val scheduledBalance: Double get() = scheduled.sumOf { it.recurring.balanceChange }
}

sealed interface StatisticRow {
    val key: String

    data class Recorded(val transaction: Transaction) : StatisticRow {
        override val key: String get() = transaction.id.toString()
    }

    data class Scheduled(val payment: ScheduledPayment) : StatisticRow {
        override val key: String get() = "scheduled-${payment.recurring.id}-${payment.number}"
    }
}

/** Every day with a transaction or a scheduled payment, newest first. */
fun statisticDays(
    transactions: List<Transaction>,
    scheduled: List<ScheduledPayment>,
): List<StatisticDay> {
    val recordedByDay = transactions.groupBy { it.date.toLocalDate() }
    val scheduledByDay = scheduled.groupBy { it.date }

    return (recordedByDay.keys + scheduledByDay.keys).sortedDescending().map { day ->
        StatisticDay(
            date = day,
            transactions = recordedByDay[day].orEmpty(),
            scheduled = scheduledByDay[day].orEmpty()
        )
    }
}
