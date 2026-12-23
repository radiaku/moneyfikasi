package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand

/** A wallet to choose, with what its balance is now and what it will be after saving. */
@Composable
fun WalletField(
    modifier: Modifier = Modifier,
    label: String,
    wallet: Wallet?,
    balanceAfter: Double?,
    onClick: () -> Unit,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CommonTextInput(
                modifier = Modifier.weight(1f),
                value = wallet?.name.orEmpty(),
                onValueChange = {},
                label = label,
                placeholder = stringResource(R.string.select_wallet),
                isClickable = true,
                onClick = onClick
            )
            Spacer(modifier = Modifier.width(16.dp))
            IconFieldButton(
                icon = wallet?.icon.orEmpty(),
                color = wallet?.color ?: 0,
                showLabel = false,
                onIconClick = onClick
            )
        }
        if (wallet != null && balanceAfter != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.balance_change,
                    wallet.balance.toLong().formatThousand(),
                    balanceAfter.toLong().formatThousand()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
