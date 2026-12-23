package dev.muffar.moneyfikasi.statistic.main.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.statistic.main.CategoryTotal
import dev.muffar.moneyfikasi.utils.formatThousand

/** The period's figures, counted like the ones on Home: what happened plus what is scheduled. */
@Composable
fun StatisticOverviewSection(
    income: List<CategoryTotal>,
    expense: List<CategoryTotal>,
) {
    val incomeAmount = income.sumOf { it.amount }
    val expenseAmount = expense.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        OverviewRow(
            label = stringResource(R.string.income),
            amount = incomeAmount.toLong().formatThousand().let { if (incomeAmount > 0) "+$it" else it },
            color = MaterialTheme.moneyColors.income,
            scheduled = income.sumOf { it.scheduled }
        )
        OverviewRow(
            label = stringResource(R.string.expense),
            amount = expenseAmount.toLong().formatThousand().let { if (expenseAmount > 0) "-$it" else it },
            color = MaterialTheme.moneyColors.expense,
            scheduled = expense.sumOf { it.scheduled }
        )
        OverviewRow(
            label = stringResource(R.string.total),
            amount = (incomeAmount - expenseAmount).toLong().formatThousand(),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

/** [scheduled] is how much of [amount] is still to come, so the actual part stays readable. */
@Composable
private fun OverviewRow(
    label: String,
    amount: String,
    color: Color,
    scheduled: Double = 0.0,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amount,
                style = MaterialTheme.typography.labelLarge,
                color = color
            )
            if (scheduled > 0.0) {
                Text(
                    text = stringResource(
                        R.string.overview_includes_scheduled,
                        scheduled.toLong().formatThousand()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
