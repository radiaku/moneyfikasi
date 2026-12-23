package dev.muffar.moneyfikasi.common_ui.component

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.domain.debt.DebtMovement
import dev.muffar.moneyfikasi.domain.debt.DebtMovementKind
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand
import java.util.UUID

/**
 * Money borrowed, lent or paid back. Like [TransferItem], the amount has no sign and a neutral
 * colour. The title always says who it was with, because the icon can't. [onClick] gets the debt's id.
 */
@Composable
fun DebtMovementItem(
    modifier: Modifier = Modifier,
    movement: DebtMovement,
    showDate: Boolean = false,
    onClick: (UUID) -> Unit,
) {
    val title = stringResource(movement.kind.label, movement.person)
    TransactionRow(
        modifier = modifier,
        name = listOfNotNull(title, movement.note).joinToString(" · "),
        note = null,
        amount = movement.amount.toLong().formatThousand(),
        amountColor = MaterialTheme.colorScheme.onSurface,
        onClick = { onClick(movement.debtId) },
        icon = { MovedMoneyIcon(Icons.Rounded.Handshake) },
        details = {
            WalletName(
                modifier = Modifier.weight(1f, fill = false),
                wallet = movement.wallet
            )
            TransactionTime(movement.date, showDate)
        }
    )
}

@get:StringRes
private val DebtMovementKind.label: Int
    get() = when (this) {
        DebtMovementKind.BORROWED -> R.string.debt_borrowed_from
        DebtMovementKind.LENT -> R.string.debt_lent_to
        DebtMovementKind.PAID_BACK -> R.string.debt_paid_back
        DebtMovementKind.GOT_BACK -> R.string.debt_got_back
    }
