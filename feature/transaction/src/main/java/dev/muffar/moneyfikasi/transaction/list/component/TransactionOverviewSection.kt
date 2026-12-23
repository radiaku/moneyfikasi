package dev.muffar.moneyfikasi.transaction.list.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand

/** What came in and what went out in the period, side by side. */
@Composable
fun TransactionOverviewSection(
    modifier: Modifier = Modifier,
    income: Double,
    expense: Double,
    scheduledIncome: Double = 0.0,
    scheduledExpense: Double = 0.0,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            // Both tiles are as tall as the taller one.
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OverviewTile(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.income),
            icon = Icons.Rounded.SouthWest,
            color = MaterialTheme.moneyColors.income,
            amount = income.toLong().formatThousand().let { if (income > 0) "+$it" else it },
            scheduled = scheduledIncome
        )
        OverviewTile(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.expense),
            icon = Icons.Rounded.NorthEast,
            color = MaterialTheme.moneyColors.expense,
            amount = expense.toLong().formatThousand().let { if (expense > 0) "-$it" else it },
            scheduled = scheduledExpense
        )
    }
}

/** [scheduled] is how much of [amount] is still to come, so the actual part stays readable. */
@Composable
private fun OverviewTile(
    modifier: Modifier,
    label: String,
    icon: ImageVector,
    color: Color,
    amount: String,
    scheduled: Double,
) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
