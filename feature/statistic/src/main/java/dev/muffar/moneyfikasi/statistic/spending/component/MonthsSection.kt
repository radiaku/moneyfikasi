package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.spending.SpendingPatterns
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.YearMonth
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun MonthsSection(patterns: SpendingPatterns) {
    SpendingSection(title = stringResource(R.string.spending_by_month)) {
        if (patterns.months.size < 2) {
            SpendingNote(text = stringResource(R.string.spending_needs_earlier_month))
            return@SpendingSection
        }
        SpendingBarChart(
            bars = patterns.months.map {
                SpendingBar(
                    label = it.month.named("MMM"),
                    fullLabel = it.month.named("MMMM yyyy"),
                    amount = it.amount,
                    isUnfinished = it.month == YearMonth.from(patterns.today)
                )
            },
            average = patterns.monthlyAverage
        )
        patterns.monthlyAverage?.let {
            SpendingNote(
                text = stringResource(R.string.spending_month_average, it.toLong().formatThousand())
            )
        }
        SpendingNote(text = stringResource(R.string.spending_month_so_far))
    }
}

private fun YearMonth.named(pattern: String): String = format(DateTimeFormatter.ofPattern(pattern))
