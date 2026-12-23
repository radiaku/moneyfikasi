package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.IconByName
import dev.muffar.moneyfikasi.common_ui.theme.OnUserColor
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.spending.CategoryChange
import dev.muffar.moneyfikasi.domain.spending.SpendingPatterns
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import kotlin.math.abs

@Composable
fun CategoryChangesSection(patterns: SpendingPatterns) {
    SpendingSection(title = stringResource(R.string.spending_changed_most)) {
        when {
            patterns.comparedMonths == 0 ->
                SpendingNote(text = stringResource(R.string.spending_needs_full_month))

            patterns.changes.isEmpty() ->
                SpendingNote(text = stringResource(R.string.spending_no_changes))

            else -> {
                SpendingNote(text = stringResource(R.string.spending_changed_most_note))
                patterns.changes.forEach { CategoryChangeRow(it) }
            }
        }
    }
}

@Composable
private fun CategoryChangeRow(change: CategoryChange) {
    val category = change.category
    val comparison = change.comparison
    val isMore = comparison.difference > 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(Color(category.color))
                .padding(6.dp)
        ) {
            IconByName(name = category.icon, tint = OnUserColor)
        }
        Text(
            modifier = Modifier.weight(1f),
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = if (isMore) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
            contentDescription = stringResource(
                if (isMore) R.string.spending_up else R.string.spending_down
            ),
            tint = if (isMore) {
                MaterialTheme.moneyColors.expense
            } else {
                MaterialTheme.moneyColors.income
            }
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = abs(comparison.difference).toLong().formatThousand(),
                style = MaterialTheme.typography.bodyLarge
            )
            SpendingNote(
                text = comparison.percent
                    ?.let { stringResource(R.string.spending_percent, abs(it)) }
                    ?: stringResource(R.string.spending_usually_none)
            )
        }
    }
}
