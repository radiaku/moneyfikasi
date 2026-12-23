package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.common_ui.theme.color.MainColor
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.format
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime

@Composable
fun GroupTransactionHeader(
    date: LocalDateTime,
    transactions: List<Transaction>,
    scheduledBalance: Double = 0.0,
) {
    val title = dayTitle(date.toLocalDate(), LocalDate.now())
    val name = when (title.relativeDay) {
        RelativeDay.TODAY -> stringResource(R.string.today)
        RelativeDay.YESTERDAY -> stringResource(R.string.yesterday)
        null -> date.format("EEEE")
    }

    val balance = transactions.sumOf {
        if (it.type == TransactionType.INCOME) it.amount
        else -it.amount
    } + scheduledBalance
    val formattedBalance = balance.toLong().formatThousand().let {
        if (balance > 0) "+$it" else it
    }

    val style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
    Row(
        // Opaque, because the header stays on top of the rows while the day scrolls.
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .heightIn(min = 40.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = name,
            style = style.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = date.format(title.datePattern),
            modifier = Modifier.weight(1f),
            style = style.copy(fontWeight = FontWeight.Medium),
            color = MainColor.DarkGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = formattedBalance,
            style = style,
            color = MainColor.DarkGray,
            maxLines = 1
        )
    }
}
