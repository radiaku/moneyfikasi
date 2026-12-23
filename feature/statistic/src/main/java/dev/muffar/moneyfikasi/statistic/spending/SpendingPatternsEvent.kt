package dev.muffar.moneyfikasi.statistic.spending

import dev.muffar.moneyfikasi.domain.category.Category

sealed class SpendingPatternsEvent {
    /** Leaves the category out, or counts it again. */
    data class OnCategoryToggle(val category: Category) : SpendingPatternsEvent()
}
