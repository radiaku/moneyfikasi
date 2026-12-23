package dev.muffar.moneyfikasi.debt.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import dev.muffar.moneyfikasi.utils.formatThousand

@Composable
fun DebtPaymentItem(
    modifier: Modifier = Modifier,
    payment: DebtPayment,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = payment.amount.toLong().formatThousand(),
                style = MaterialTheme.typography.titleMedium
            )
            payment.note?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
            DateAndWallet(date = payment.date, wallet = payment.wallet)
        }
    }
}
