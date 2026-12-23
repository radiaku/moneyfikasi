package dev.muffar.moneyfikasi.statistic.main

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType

/** What one category adds up to: what has happened, and what is [scheduled] in the same period. */
data class CategoryTotal(
    val category: Category,
    val recorded: Double = 0.0,
    val recordedCount: Int = 0,
    val scheduled: Double = 0.0,
    val scheduledCount: Int = 0,
) {
    val amount: Double get() = recorded + scheduled
}

/** The totals of every category with a transaction or a scheduled payment of [type], largest first. */
fun categoryTotals(
    type: TransactionType,
    transactions: List<Transaction>,
    scheduled: List<ScheduledPayment>,
): List<CategoryTotal> {
    val recordedById = transactions.filter { it.type == type }.groupBy { it.category.id }
    val scheduledById = scheduled.map { it.recurring }.filter { it.type == type }
        .groupBy { it.category.id }

    return (recordedById.keys + scheduledById.keys).map { id ->
        val happened = recordedById[id].orEmpty()
        val toCome = scheduledById[id].orEmpty()
        CategoryTotal(
            category = happened.firstOrNull()?.category ?: toCome.first().category,
            recorded = happened.sumOf { it.amount },
            recordedCount = happened.size,
            scheduled = toCome.sumOf { it.amount },
            scheduledCount = toCome.size
        )
    }.sortedByDescending { it.amount }
}
