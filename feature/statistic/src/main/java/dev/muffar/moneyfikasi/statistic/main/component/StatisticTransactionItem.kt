package dev.muffar.moneyfikasi.statistic.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.common_ui.component.IconByName
import dev.muffar.moneyfikasi.common_ui.theme.OnUserColor
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.statistic.main.CategoryTotal
import dev.muffar.moneyfikasi.utils.format
import dev.muffar.moneyfikasi.utils.formatThousand

@Composable
fun StatisticTransactionItem(
    modifier: Modifier = Modifier,
    total: CategoryTotal,
    percentage: Double,
) {
    val category = total.category
    val formattedAmount = total.amount.toLong().formatThousand().let {
        if (category.type == CategoryType.INCOME) "+$it" else "-$it"
    }

    val color =
        if (category.type == CategoryType.INCOME) {
            MaterialTheme.moneyColors.income
        } else {
            MaterialTheme.moneyColors.expense
        }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(Color(category.color))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                IconByName(name = category.icon, tint = OnUserColor)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp)
                )
                Text(
                    text = "${(percentage * 100).format(2)}%",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = formattedAmount,
                color = color,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = total.quantityText(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** How many transactions there are and how many are still scheduled, leaving out a zero. */
@Composable
private fun CategoryTotal.quantityText(): String {
    val recorded = stringResource(R.string.qty_transactions, recordedCount)
    val scheduled = stringResource(R.string.qty_scheduled, scheduledCount)
    return listOfNotNull(
        recorded.takeIf { recordedCount > 0 },
        scheduled.takeIf { scheduledCount > 0 }
    ).joinToString(" · ")
}
