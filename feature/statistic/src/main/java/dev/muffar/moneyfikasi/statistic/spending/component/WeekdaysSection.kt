package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.spending.SpendingHistory
import dev.muffar.moneyfikasi.domain.spending.SpendingPatterns
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.DayOfWeek
import org.threeten.bp.format.TextStyle
import java.util.Locale

@Composable
fun WeekdaysSection(patterns: SpendingPatterns) {
    SpendingSection(title = stringResource(R.string.spending_by_weekday)) {
        if (patterns.weekdays.isEmpty()) {
            SpendingNote(
                text = stringResource(R.string.spending_needs_weeks, SpendingHistory.MIN_WEEKS)
            )
            return@SpendingSection
        }
        SpendingBarChart(
            bars = patterns.weekdays.map {
                SpendingBar(
                    label = it.day.named(TextStyle.SHORT),
                    fullLabel = it.day.named(TextStyle.FULL),
                    amount = it.average
                )
            }
        )
        SpendingNote(text = stringResource(R.string.spending_weekday_average, patterns.weeks))
    }
}

private fun DayOfWeek.named(style: TextStyle): String = getDisplayName(style, Locale.getDefault())
