package dev.muffar.moneyfikasi.debt.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.muffar.moneyfikasi.domain.debt.Debt

/** How much of a debt is paid back. */
@Composable
fun DebtProgress(modifier: Modifier = Modifier, debt: Debt) {
    LinearProgressIndicator(
        progress = { (debt.paid / debt.amount).toFloat().coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth()
    )
}
