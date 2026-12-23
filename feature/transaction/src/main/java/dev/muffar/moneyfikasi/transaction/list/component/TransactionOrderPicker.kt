package dev.muffar.moneyfikasi.transaction.list.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.list.TransactionOrder

/** Every order as a button, so changing it takes one tap and the current one is always visible. */
@Composable
fun TransactionOrderPicker(
    modifier: Modifier = Modifier,
    selected: TransactionOrder,
    onSelect: (TransactionOrder) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // For large text, when the buttons don't fit next to each other.
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TransactionOrder.entries.forEach { order ->
            OrderButton(
                text = stringResource(order.label),
                isSelected = order == selected,
                onClick = { onSelect(order) }
            )
        }
    }
}

@Composable
private fun OrderButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val look = if (isSelected) {
        Modifier.background(colors.primary, shape)
    } else {
        Modifier.border(1.dp, colors.outline, shape)
    }

    // 48 dp to tap, around a button that looks smaller.
    Box(
        modifier = Modifier
            .clip(shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .then(look)
                .heightIn(min = 36.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) colors.onPrimary else colors.onSurface,
                maxLines = 1
            )
        }
    }
}

@get:StringRes
private val TransactionOrder.label: Int
    get() = when (this) {
        TransactionOrder.NEWEST -> R.string.order_newest
        TransactionOrder.OLDEST -> R.string.order_oldest
        TransactionOrder.LARGEST -> R.string.order_largest
    }
