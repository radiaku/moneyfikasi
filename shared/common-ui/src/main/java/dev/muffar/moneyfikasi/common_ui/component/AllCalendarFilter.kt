package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R

@Composable
fun AllCalendarFilter(
    modifier: Modifier = Modifier,
    onDateChange: () -> Unit,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
) {

    LaunchedEffect(Unit) {
        onDateChange()
    }

    PeriodSwitcher(
        modifier = modifier,
        text = stringResource(R.string.all),
        period = TransactionDateFilter.ALL,
        onPeriodSelect = onPeriodSelect
    )
}
