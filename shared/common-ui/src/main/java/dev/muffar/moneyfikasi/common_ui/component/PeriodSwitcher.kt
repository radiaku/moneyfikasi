package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.capitalize

/** A move to the period before or after. [label] says it out loud, e.g. "Next month". */
internal class PeriodStep(val label: String, val onClick: () -> Unit)

/**
 * The period being shown. Tapping it offers the other kinds of [period], and the arrows move to the
 * one before or after when there is one.
 */
@Composable
internal fun PeriodSwitcher(
    modifier: Modifier = Modifier,
    text: String,
    period: TransactionDateFilter,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
    previous: PeriodStep? = null,
    next: PeriodStep? = null,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically
    ) {
        previous?.let { StepButton(Icons.Rounded.ChevronLeft, it) }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            PeriodMenu(text = text, period = period, onPeriodSelect = onPeriodSelect)
        }
        next?.let { StepButton(Icons.Rounded.ChevronRight, it) }
    }
}

@Composable
private fun PeriodMenu(
    text: String,
    period: TransactionDateFilter,
    onPeriodSelect: (TransactionDateFilter) -> Unit,
) {
    var isOpen by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClickLabel = stringResource(R.string.change_period)) { isOpen = true }
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = text,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            TransactionDateFilter.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.name.capitalize()) },
                    onClick = {
                        isOpen = false
                        onPeriodSelect(option)
                    },
                    trailingIcon = {
                        if (option == period) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.selected),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, step: PeriodStep) {
    IconButton(onClick = step.onClick) {
        Icon(imageVector = icon, contentDescription = step.label)
    }
}
