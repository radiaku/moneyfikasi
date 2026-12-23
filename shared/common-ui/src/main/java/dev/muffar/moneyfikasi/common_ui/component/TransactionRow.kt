package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.color.MainColor
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.utils.format
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.LocalDateTime

/**
 * The layout every row of a transactions list shares: title and note on the left, amount and
 * [details] (the wallet and when) on the right. A blank [note] takes no space.
 */
@Composable
internal fun TransactionRow(
    modifier: Modifier = Modifier,
    title: String,
    note: String?,
    amount: String,
    amountColor: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    details: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MainColor.DarkGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                // Keeps a long wallet name from squeezing the note.
                modifier = Modifier.widthIn(max = 170.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = details
            )
        }
    }
}

/** A wallet's name after a dot in its colour. A long name is cut off. */
@Composable
internal fun WalletName(
    modifier: Modifier = Modifier,
    wallet: Wallet,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color(wallet.color), CircleShape)
        )
        Text(
            text = wallet.name,
            modifier = Modifier.weight(1f, fill = false),
            style = transactionRowDetailStyle,
            color = transactionRowDetailColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun TransactionTime(date: LocalDateTime) {
    Text(
        text = date.format("H:mm"),
        style = transactionRowDetailStyle,
        color = transactionRowDetailColor,
        maxLines = 1
    )
}

internal fun signedAmount(type: TransactionType, amount: Double): String {
    val sign = if (type == TransactionType.EXPENSE) "-" else "+"
    return "$sign${amount.toLong().formatThousand()}"
}

internal val transactionRowDetailStyle: TextStyle
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)

/** Quieter than the note, but still dark enough to read at this size. */
internal val transactionRowDetailColor: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
