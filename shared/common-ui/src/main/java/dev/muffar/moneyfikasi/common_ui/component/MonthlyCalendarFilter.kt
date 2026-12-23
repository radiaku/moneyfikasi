package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun MonthlyCalendarFilter(
    modifier: Modifier = Modifier,
    currentDate: LocalDateTime,
    onCurrentDateChange: (LocalDateTime) -> Unit,
    onDateChange: (LocalDateTime) -> Unit,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
) {
    val formatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }

    LaunchedEffect(currentDate) {
        onDateChange(currentDate)
    }

    PeriodSwitcher(
        modifier = modifier,
        text = currentDate.format(formatter),
        period = TransactionDateFilter.MONTHLY,
        onPeriodSelect = onPeriodSelect,
        previous = PeriodStep(stringResource(R.string.previous_month)) {
            val newDate = currentDate.minusMonths(1)
            onCurrentDateChange(newDate)
            onDateChange(newDate)
        },
        next = PeriodStep(stringResource(R.string.next_month)) {
            val newDate = currentDate.plusMonths(1)
            onCurrentDateChange(newDate)
            onDateChange(newDate)
        }
    )
}
