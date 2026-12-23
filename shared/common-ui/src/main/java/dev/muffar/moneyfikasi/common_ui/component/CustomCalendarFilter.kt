package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.utils.toFormattedDateTime

@Composable
fun CustomCalendarFilter(
    startDateMillis: Long,
    endDateMillis: Long,
    modifier: Modifier = Modifier,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
) {
    val start = startDateMillis.toFormattedDateTime("MMM, dd yyyy")
    val end = endDateMillis.toFormattedDateTime("MMM, dd yyyy")

    PeriodSwitcher(
        modifier = modifier,
        text = "$start - $end",
        period = TransactionDateFilter.CUSTOM,
        onPeriodSelect = onPeriodSelect
    )
}
