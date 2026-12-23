package dev.muffar.moneyfikasi.debt.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonAlertDialog
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.debt.component.WideButton
import dev.muffar.moneyfikasi.debt.detail.component.DebtPaymentItem
import dev.muffar.moneyfikasi.debt.detail.component.DebtSummary
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.resource.R
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import java.util.UUID

/** One debt with its payments. [onPaymentClick] gets null to add one. */
@Composable
fun DebtDetailScreen(
    modifier: Modifier = Modifier,
    debt: Debt?,
    deleted: SharedFlow<Unit>,
    onEditClick: () -> Unit,
    onPaymentClick: (UUID?) -> Unit,
    onDelete: () -> Unit,
    onBackClick: () -> Unit,
) {
    var showDeleteAlert by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deleted) {
        deleted.collectLatest { onBackClick() }
    }

    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.debts),
                onBackClick = onBackClick,
                action = {
                    if (debt != null) {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.debt_edit)
                            )
                        }
                        IconButton(onClick = { showDeleteAlert = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.debt_delete)
                            )
                        }
                    }
                }
            )
        }
    ) {
        if (debt == null) return@Scaffold

        LazyColumn(
            modifier = modifier.padding(it),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { DebtSummary(debt = debt) }
            if (!debt.isSettled) {
                item {
                    WideButton(
                        modifier = Modifier.padding(top = 8.dp),
                        text = stringResource(R.string.debt_add_payment),
                        onClick = { onPaymentClick(null) }
                    )
                }
            }
            item {
                Text(
                    text = stringResource(R.string.debt_payments),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 16.dp)
                )
            }
            if (debt.payments.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.debt_no_payments),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            items(items = debt.payments, key = { payment -> payment.id }) { payment ->
                DebtPaymentItem(payment = payment, onClick = { onPaymentClick(payment.id) })
            }
        }
    }

    if (showDeleteAlert) {
        CommonAlertDialog(
            title = stringResource(R.string.debt_delete),
            message = stringResource(R.string.debt_delete_confirmation),
            positiveText = stringResource(R.string.delete),
            negativeText = stringResource(R.string.cancel),
            onDismiss = { showDeleteAlert = false },
            onConfirm = {
                showDeleteAlert = false
                onDelete()
            }
        )
    }
}
