package dev.muffar.moneyfikasi.debt.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.common_ui.component.rowDate
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.LocalDate

/** Whether a debt is settled, due or overdue. Nothing for an open one without a due date. */
@Composable
fun DebtDueText(
    modifier: Modifier = Modifier,
    debt: Debt,
    today: LocalDate = LocalDate.now(),
) {
    val isOverdue = debt.isOverdue(today)
    val dueDate = debt.dueDate?.let { rowDate(it, today) }
    val text = when {
        debt.isSettled -> stringResource(R.string.debt_settled)
        dueDate == null -> return
        isOverdue -> stringResource(R.string.debt_overdue, dueDate)
        else -> stringResource(R.string.debt_due, dueDate)
    }
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isOverdue) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}
