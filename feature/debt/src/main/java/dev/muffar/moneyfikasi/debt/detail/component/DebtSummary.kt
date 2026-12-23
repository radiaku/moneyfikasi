package dev.muffar.moneyfikasi.debt.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.debt.component.DebtDueText
import dev.muffar.moneyfikasi.debt.component.DebtProgress
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand

@Composable
fun DebtSummary(modifier: Modifier = Modifier, debt: Debt) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(
                    when (debt.direction) {
                        DebtDirection.BORROWED -> R.string.debt_borrowed_from
                        DebtDirection.LENT -> R.string.debt_lent_to
                    },
                    debt.person
                ),
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = debt.left.toLong().formatThousand(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = stringResource(
                        R.string.debt_left_of,
                        debt.amount.toLong().formatThousand()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline()
                )
            }
            DebtProgress(debt = debt)
            DebtDueText(debt = debt)
            debt.note?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
            DateAndWallet(date = debt.date, wallet = debt.wallet)
        }
    }
}
