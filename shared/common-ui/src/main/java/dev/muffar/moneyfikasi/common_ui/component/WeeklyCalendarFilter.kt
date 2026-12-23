package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.capitalize
import dev.muffar.moneyfikasi.utils.shortName
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.temporal.TemporalAdjusters

@Composable
fun WeeklyCalendarFilter(
    modifier: Modifier = Modifier,
    currentDate : LocalDateTime,
    onCurrentDateChange : (LocalDateTime) -> Unit,
    onDateChange: (LocalDateTime) -> Unit,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
) {

    val startOfWeek = currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val endOfWeek = currentDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    val weekRangeText = remember(startOfWeek, endOfWeek) {
        formatWeekRange(startOfWeek, endOfWeek)
    }

    LaunchedEffect(currentDate) {
        onDateChange(currentDate)
    }

    PeriodSwitcher(
        modifier = modifier,
        text = weekRangeText,
        period = TransactionDateFilter.WEEKLY,
        onPeriodSelect = onPeriodSelect,
        previous = PeriodStep(stringResource(R.string.previous_week)) {
            val newDate = currentDate.minusWeeks(1)
            onCurrentDateChange(newDate)
            onDateChange(newDate)
        },
        next = PeriodStep(stringResource(R.string.next_week)) {
            val newDate = currentDate.plusWeeks(1)
            onCurrentDateChange(newDate)
            onDateChange(newDate)
        }
    )
}

private fun formatWeekRange(startOfWeek: LocalDateTime, endOfWeek: LocalDateTime): String {
    val startFormat = DateTimeFormatter.ofPattern("dd")
    val endFormat = DateTimeFormatter.ofPattern("dd MMM yyyy")
    val sameYear = startOfWeek.year == endOfWeek.year
    val sameMonth = startOfWeek.month == endOfWeek.month

    return when {
        sameYear && sameMonth -> "${startOfWeek.format(startFormat)} - ${endOfWeek.format(endFormat)}"
        sameYear && !sameMonth -> "${startOfWeek.format(startFormat)} ${startOfWeek.month.shortName()} - " +
                "${endOfWeek.format(startFormat)} ${endOfWeek.month.shortName()} ${startOfWeek.year}"

        else -> "${startOfWeek.format(endFormat).capitalize()} - ${
            endOfWeek.format(endFormat).capitalize()
        }"
    }
}
