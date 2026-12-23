package dev.muffar.moneyfikasi.statistic.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.common_ui.component.GroupTransactionHeader
import dev.muffar.moneyfikasi.common_ui.component.ScheduledTransactionItem
import dev.muffar.moneyfikasi.common_ui.component.TransactionItem
import dev.muffar.moneyfikasi.common_ui.component.transactionDay
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import java.util.UUID

@Composable
fun StatisticDetailScreen(
    modifier: Modifier = Modifier,
    state: StatisticDetailState,
    onClick: (UUID) -> Unit,
    onScheduledClick: (UUID) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.statistic_detail),
                onBackClick = onBackClick
            )
        }
    ) {
        LazyColumn(
            modifier = modifier.padding(it)
        ) {
            item {
                val prefix = if (state.type == CategoryType.INCOME) "+" else "-"
                val color = if (state.type == CategoryType.INCOME) {
                    MaterialTheme.moneyColors.income
                } else {
                    MaterialTheme.moneyColors.expense
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.total),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$prefix${state.total.toLong().formatThousand()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            color = color
                        )
                        if (state.scheduled > 0.0) {
                            Text(
                                text = stringResource(
                                    R.string.overview_includes_scheduled,
                                    state.scheduled.toLong().formatThousand()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            state.days.forEach { day ->
                transactionDay(
                    items = day.rows,
                    key = { row -> row.key },
                    header = {
                        GroupTransactionHeader(
                            date = day.date.atStartOfDay(),
                            transactions = day.transactions,
                            scheduledBalance = day.scheduledBalance
                        )
                    }
                ) { row ->
                    when (row) {
                        is StatisticRow.Recorded -> TransactionItem(
                            transaction = row.transaction,
                            onClick = onClick
                        )

                        is StatisticRow.Scheduled -> ScheduledTransactionItem(
                            payment = row.payment,
                            onClick = onScheduledClick
                        )
                    }
                }
            }
        }
    }
}