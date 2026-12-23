package dev.muffar.moneyfikasi.transaction.list.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand

@Composable
fun TransactionsTopBar(
    modifier: Modifier = Modifier,
    totalBalance: Double,
    isBalanceVisible: Boolean,
    isFilterApplied: Boolean,
    onVisibilityClick: () -> Unit,
    onFilterClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.total_balance),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isBalanceVisible) {
                        totalBalance.toLong().formatThousand()
                    } else {
                        stringResource(R.string.invisible_balance)
                    },
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                BalanceVisibilityButton(isBalanceVisible, onVisibilityClick)
            }
        }
        FilterButton(isFilterApplied, onFilterClick)
    }
}

@Composable
private fun BalanceVisibilityButton(isBalanceVisible: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(
                if (isBalanceVisible) R.drawable.ic_visibility_on else R.drawable.ic_visibility_off
            ),
            contentDescription = stringResource(
                if (isBalanceVisible) R.string.hide_balance else R.string.show_balance
            ),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** The dot shows that a filter is hiding some transactions. */
@Composable
private fun FilterButton(isFilterApplied: Boolean, onClick: () -> Unit) {
    Box {
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(R.drawable.ic_filter),
                contentDescription = stringResource(R.string.filter),
                modifier = Modifier.size(28.dp)
            )
        }
        if (isFilterApplied) {
            Icon(
                imageVector = Icons.Rounded.Circle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .size(10.dp)
                    .align(Alignment.TopStart)
                    .offset(x = 10.dp, y = 5.dp)
            )
        }
    }
}
