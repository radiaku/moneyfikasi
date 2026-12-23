package dev.muffar.moneyfikasi.statistic.spending

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.spending.SpendingPatterns
import java.util.UUID

data class SpendingPatternsState(
    /** Null until the transactions have been read. */
    val patterns: SpendingPatterns? = null,
    val categories: List<Category> = emptyList(),
    val leftOut: Set<UUID> = emptySet(),
)
