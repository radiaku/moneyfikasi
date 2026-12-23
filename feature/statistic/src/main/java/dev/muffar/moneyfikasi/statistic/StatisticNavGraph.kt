package dev.muffar.moneyfikasi.statistic

import androidx.navigation.NavGraphBuilder
import dev.muffar.moneyfikasi.statistic.detail.navigation.statisticDetailNavigation
import dev.muffar.moneyfikasi.statistic.main.navigation.statisticNavigation
import dev.muffar.moneyfikasi.statistic.spending.navigation.spendingPatternsNavigation
import java.util.UUID

fun NavGraphBuilder.statisticNavGraph(
    dateRange: Pair<Long, Long>?,
    category: UUID?,
    onNavigateToStatisticDetail: (Pair<Long, Long>, UUID) -> Unit,
    onNavigateToTransactionDetail: (UUID) -> Unit,
    onNavigateToEditRecurring: (UUID) -> Unit,
    onNavigateToSpendingPatterns: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    statisticNavigation(
        onNavigateToStatisticDetail = onNavigateToStatisticDetail,
        onNavigateToSpendingPatterns = onNavigateToSpendingPatterns,
    )

    statisticDetailNavigation(
        dateRange = dateRange,
        categoryId = category,
        onNavigateToDetail = onNavigateToTransactionDetail,
        onNavigateToEditRecurring = onNavigateToEditRecurring,
        onNavigateBack = onNavigateBack
    )

    spendingPatternsNavigation(onNavigateBack = onNavigateBack)
}