package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.theme.moneyColors
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.utils.format
import dev.muffar.moneyfikasi.utils.formatThousand
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime

/**
 * The note says what the money was for, and the icon already shows the category. So [name] (the
 * category, or "Transfer") is only written when there is no note.
 */
internal fun rowTitle(name: String, note: String?): String =
    if (note.isNullOrBlank()) name else note

/**
 * The layout every row of a transactions list shares: the title (see [rowTitle]) on the left, amount
 * and [details] (the wallet and when) on the right.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TransactionRow(
    modifier: Modifier = Modifier,
    name: String,
    note: String?,
    amount: String,
    amountColor: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    icon: @Composable () -> Unit,
    details: @Composable RowScope.() -> Unit,
) {
    val title = rowTitle(name, note)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // A screen reader can't see which category the icon stands for.
        Box(
            modifier = Modifier.clearAndSetSemantics {
                if (title != name) contentDescription = name
            }
        ) {
            icon()
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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
fun WalletName(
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

/** The icon of a row that is neither income nor an expense, such as a transfer. */
@Composable
internal fun MovedMoneyIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(MaterialTheme.moneyColors.transferTile, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
internal fun TransactionTime(date: LocalDateTime, showDate: Boolean) {
    Text(
        text = if (showDate) {
            rowDate(date.toLocalDate(), LocalDate.now())
        } else {
            date.format("H:mm")
        },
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
    get() = MaterialTheme.typography.bodySmall

internal val transactionRowDetailColor: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurfaceVariant
