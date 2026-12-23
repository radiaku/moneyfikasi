package dev.muffar.moneyfikasi.transaction.list

import org.threeten.bp.LocalDate

/** Which transactions come first in the list. */
enum class TransactionOrder {
    NEWEST,
    OLDEST,
    LARGEST
}

/** Rows that belong together: one [day], or the whole list when it doesn't go by date. */
data class TransactionListSection(
    val day: LocalDate?,
    val items: List<TransactionListItem>,
)

fun List<TransactionListItem>.inOrder(order: TransactionOrder): List<TransactionListSection> =
    when (order) {
        TransactionOrder.NEWEST -> byDay(compareByDescending { it }, compareByDescending { it.date })
        TransactionOrder.OLDEST -> byDay(compareBy { it }, compareBy { it.date })
        TransactionOrder.LARGEST -> byAmount()
    }

/**
 * Within a day, the scheduled payments come after what already happened. Rows with the same time keep
 * their place, so a transfer stays before its fee.
 */
private fun List<TransactionListItem>.byDay(
    days: Comparator<LocalDate>,
    rows: Comparator<TransactionListItem>,
): List<TransactionListSection> =
    groupBy { it.date.toLocalDate() }
        .toSortedMap(days)
        .map { (day, items) ->
            TransactionListSection(
                day = day,
                items = items.sortedWith(
                    compareBy<TransactionListItem> { it is TransactionListItem.Scheduled }.then(rows)
                )
            )
        }

/** One section, because the largest amounts come from different days. */
private fun List<TransactionListItem>.byAmount(): List<TransactionListSection> {
    if (isEmpty()) return emptyList()
    val largestFirst = compareByDescending<TransactionListItem> { it.amount }
        .thenByDescending { it.date }
    return listOf(TransactionListSection(day = null, items = sortedWith(largestFirst)))
}
