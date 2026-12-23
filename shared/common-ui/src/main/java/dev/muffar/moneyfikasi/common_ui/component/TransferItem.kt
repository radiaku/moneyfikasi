package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import java.util.UUID

/**
 * Money moved between two wallets. The amount has no sign and a neutral colour, because a transfer
 * is neither income nor an expense.
 */
@Composable
fun TransferItem(
    modifier: Modifier = Modifier,
    transfer: Transfer,
    showDate: Boolean = false,
    onClick: (UUID) -> Unit,
) {
    TransactionRow(
        modifier = modifier,
        name = stringResource(R.string.transfer),
        note = transfer.note,
        amount = transfer.amount.toLong().formatThousand(),
        amountColor = MaterialTheme.colorScheme.onSurface,
        onClick = { onClick(transfer.id) },
        icon = { MovedMoneyIcon(Icons.Rounded.SwapHoriz) },
        details = {
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = transfer.from
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = transactionRowDetailColor,
                modifier = Modifier.size(12.dp)
            )
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = transfer.to
            )
            TransactionTime(transfer.date, showDate)
        }
    )
}
