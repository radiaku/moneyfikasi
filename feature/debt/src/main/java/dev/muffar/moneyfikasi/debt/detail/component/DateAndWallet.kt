package dev.muffar.moneyfikasi.debt.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.WalletName
import dev.muffar.moneyfikasi.common_ui.component.rowDate
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime

/** When money moved and which wallet it changed. It says so when none did. */
@Composable
internal fun DateAndWallet(
    modifier: Modifier = Modifier,
    date: LocalDateTime,
    wallet: Wallet?,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SmallText(rowDate(date.toLocalDate(), LocalDate.now()))
        if (wallet != null) {
            WalletName(modifier = Modifier.weight(1f, fill = false), wallet = wallet)
        } else {
            SmallText(stringResource(R.string.debt_no_wallet))
        }
    }
}

@Composable
private fun SmallText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
