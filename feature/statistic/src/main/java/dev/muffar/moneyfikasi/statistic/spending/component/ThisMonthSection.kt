package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.spending.SpendingComparison
import dev.muffar.moneyfikasi.domain.spending.SpendingPatterns
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import kotlin.math.abs

@Composable
fun ThisMonthSection(patterns: SpendingPatterns) {
    val comparison = patterns.thisMonth

    SpendingSection(title = stringResource(R.string.spending_this_month)) {
        Text(
            text = patterns.spentThisMonth.toLong().formatThousand(),
            style = MaterialTheme.typography.headlineSmall
        )
        SpendingNote(text = patterns.today.daysSoFar())
        if (comparison == null) {
            SpendingNote(text = stringResource(R.string.spending_needs_full_month))
        } else {
            Text(
                text = comparison.sentence(),
                style = MaterialTheme.typography.bodyMedium
            )
            SpendingNote(
                text = if (patterns.comparedMonths == 1) {
                    stringResource(R.string.spending_usual_one_month)
                } else {
                    stringResource(R.string.spending_usual_months, patterns.comparedMonths)
                }
            )
        }
    }
}

@Composable
private fun SpendingComparison.sentence(): String {
    val percent = percent ?: return stringResource(R.string.spending_usually_nothing)
    val usual = usual.toLong().formatThousand()
    return when {
        percent > 0 -> stringResource(R.string.spending_more, percent, usual)
        percent < 0 -> stringResource(R.string.spending_less, abs(percent), usual)
        else -> stringResource(R.string.spending_same, usual)
    }
}

/** "1–23 Dec", or "1 Dec" on the first day. */
private fun LocalDate.daysSoFar(): String {
    val today = format(DateTimeFormatter.ofPattern("d MMM"))
    return if (dayOfMonth == 1) today else "1–$today"
}
