package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.resource.R
import java.util.UUID
import org.threeten.bp.LocalDate

/**
 * A recurring payment that has not happened yet: a dashed icon, a grey amount and "Scheduled" in
 * place of the time. Clicking opens the recurring item; long-pressing calls [onLongClick] when set.
 */
@Composable
fun ScheduledTransactionItem(
    modifier: Modifier = Modifier,
    payment: ScheduledPayment,
    showDate: Boolean = false,
    onClick: (UUID) -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val recurring = payment.recurring
    TransactionRow(
        modifier = modifier,
        name = recurring.category.name,
        note = payment.label,
        amount = signedAmount(recurring.type, recurring.amount),
        amountColor = transactionRowDetailColor,
        onClick = { onClick(recurring.id) },
        onLongClick = onLongClick,
        icon = { ScheduledTransactionItemIcon(recurring.category) },
        details = {
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = recurring.wallet
            )
            ScheduledLabel(date = if (showDate) payment.date else null)
        }
    )
}

@Composable
private fun ScheduledTransactionItemIcon(category: Category) {
    val color = Color(category.color)
    Box(
        modifier = Modifier
            .size(42.dp)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawRoundRect(
                    color = color,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        width = stroke,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 3.dp.toPx())
                        )
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        IconByName(
            name = category.icon,
            // The outline carries the category's colour: as an icon, a dark one is lost on dark.
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** Says "Scheduled", or the [date] when there is one. The icon then says it to a screen reader. */
@Composable
private fun ScheduledLabel(date: LocalDate?) {
    val scheduled = stringResource(R.string.scheduled)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.EventRepeat,
            contentDescription = scheduled.takeIf { date != null },
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = date?.let { rowDate(it, LocalDate.now()) } ?: scheduled,
            style = transactionRowDetailStyle,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
    }
}
