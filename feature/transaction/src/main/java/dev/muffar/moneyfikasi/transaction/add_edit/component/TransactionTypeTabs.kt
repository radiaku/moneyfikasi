package dev.muffar.moneyfikasi.transaction.add_edit.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.resource.R

/** What the add form creates. [TransactionType.TRANSFER] opens the transfer form instead. */
@Composable
fun TransactionTypeTabs(
    types: List<TransactionType>,
    selected: TransactionType,
    enabled: Boolean = true,
    onSelect: (TransactionType) -> Unit,
) {
    TabRow(selectedTabIndex = types.indexOf(selected), divider = {}) {
        types.forEach { type ->
            val isSelected = type == selected
            Tab(
                selected = isSelected,
                enabled = enabled,
                onClick = { onSelect(type) }
            ) {
                Text(
                    text = stringResource(type.label),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}

@get:StringRes
private val TransactionType.label: Int
    get() = when (this) {
        TransactionType.INCOME -> R.string.income
        TransactionType.EXPENSE -> R.string.expense
        TransactionType.TRANSFER -> R.string.transfer
    }
