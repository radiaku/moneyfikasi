package dev.muffar.moneyfikasi.debt.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.WalletField
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R

/** Whether saving changes a wallet's balance, and which one. */
@Composable
fun WalletChangeFields(
    modifier: Modifier = Modifier,
    changesWallet: Boolean,
    wallet: Wallet?,
    balanceAfter: Double?,
    onChangesWalletChange: (Boolean) -> Unit,
    onWalletClick: () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = changesWallet,
                    role = Role.Switch,
                    onValueChange = onChangesWalletChange
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.debt_changes_wallet),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = stringResource(R.string.debt_changes_wallet_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // The whole row is the switch.
            Switch(checked = changesWallet, onCheckedChange = null)
        }
        if (changesWallet) {
            WalletField(
                label = stringResource(R.string.wallet),
                wallet = wallet,
                balanceAfter = balanceAfter,
                onClick = onWalletClick
            )
        }
    }
}
