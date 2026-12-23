package dev.muffar.moneyfikasi.recurring.list.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.common_ui.component.IconByName
import dev.muffar.moneyfikasi.common_ui.component.WalletName
import dev.muffar.moneyfikasi.common_ui.theme.OnUserColor
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RecurringTransactionItem(
    modifier: Modifier = Modifier,
    recurring: RecurringTransaction,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(recurring.category.color),
                        ),
                    ) {
                        IconByName(
                            name = recurring.category.icon,
                            tint = OnUserColor,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = recurring.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        WalletName(wallet = recurring.wallet)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    val isExpense = recurring.type == TransactionType.EXPENSE
                    val formattedAmount = recurring.amount.toLong().formatThousand().let {
                        if (isExpense) "-$it" else "+$it"
                    }
                    Text(
                        text = formattedAmount,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.moneyColors.of(recurring.type),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = statusText(recurring),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val totalPayments = recurring.totalPayments
            if (totalPayments != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.recurring_progress,
                        recurring.paidCount,
                        totalPayments,
                        (recurring.remainingAmount ?: 0.0).toLong().formatThousand()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (recurring.paidCount.toFloat() / totalPayments).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun statusText(recurring: RecurringTransaction): String {
    return when {
        recurring.isFinished -> stringResource(R.string.recurring_paid_off)
        !recurring.isActive -> stringResource(R.string.recurring_paused)
        else -> stringResource(
            R.string.recurring_next,
            recurring.nextDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
        )
    }
}
