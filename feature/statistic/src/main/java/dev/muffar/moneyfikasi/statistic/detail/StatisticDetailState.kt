package dev.muffar.moneyfikasi.statistic.detail

import dev.muffar.moneyfikasi.domain.category.CategoryType

data class StatisticDetailState(
    val days: List<StatisticDay> = emptyList(),
    val type: CategoryType = CategoryType.INCOME,
) {
    val scheduled: Double get() = days.sumOf { day -> day.scheduled.sumOf { it.recurring.amount } }

    /** Includes [scheduled], like the figure that was tapped to get here. */
    val total: Double get() = days.sumOf { day -> day.transactions.sumOf { it.amount } } + scheduled
}
