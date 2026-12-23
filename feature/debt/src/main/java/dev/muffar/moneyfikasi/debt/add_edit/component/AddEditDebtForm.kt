package dev.muffar.moneyfikasi.debt.add_edit.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.AmountField
import dev.muffar.moneyfikasi.common_ui.component.CommonTextInput
import dev.muffar.moneyfikasi.common_ui.component.DateAndTimeFields
import dev.muffar.moneyfikasi.common_ui.component.DateField
import dev.muffar.moneyfikasi.common_ui.component.SegmentedPicker
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtEvent
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtSheet
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtState
import dev.muffar.moneyfikasi.debt.component.WalletChangeFields
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.LocalDate

@Composable
fun AddEditDebtForm(
    modifier: Modifier = Modifier,
    state: AddEditDebtState,
    onEvent: (AddEditDebtEvent) -> Unit,
) {
    val show = { sheet: AddEditDebtSheet -> onEvent(AddEditDebtEvent.OnShowSheet(sheet)) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.canChangeDirection) {
            SegmentedPicker(
                options = DebtDirection.entries,
                selected = state.direction,
                label = {
                    stringResource(
                        when (it) {
                            DebtDirection.BORROWED -> R.string.debt_i_borrowed
                            DebtDirection.LENT -> R.string.debt_i_lent
                        }
                    )
                },
                onSelect = { onEvent(AddEditDebtEvent.OnDirectionSelect(it)) }
            )
        }
        if (!state.isEdit) {
            Text(
                text = stringResource(R.string.debt_monthly_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = state.person,
            onValueChange = { onEvent(AddEditDebtEvent.OnPersonChange(it)) },
            label = stringResource(
                when (state.direction) {
                    DebtDirection.BORROWED -> R.string.debt_person_borrowed
                    DebtDirection.LENT -> R.string.debt_person_lent
                }
            ),
            placeholder = stringResource(R.string.debt_person_placeholder),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            )
        )
        AmountField(
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(R.string.amount),
            amount = state.amount,
            onAmountChange = { onEvent(AddEditDebtEvent.OnAmountChange(it)) }
        )
        WalletChangeFields(
            changesWallet = state.changesWallet,
            wallet = state.wallet,
            balanceAfter = state.wallet?.let(state::balanceAfter),
            onChangesWalletChange = { onEvent(AddEditDebtEvent.OnChangesWalletChange(it)) },
            onWalletClick = { show(AddEditDebtSheet.WALLET) }
        )
        DateAndTimeFields(
            date = state.date,
            time = state.time,
            onDateClick = { show(AddEditDebtSheet.DATE) },
            onTimeClick = { show(AddEditDebtSheet.TIME) }
        )
        DueDateField(
            dueDate = state.dueDate,
            onClick = { show(AddEditDebtSheet.DUE_DATE) },
            onRemove = { onEvent(AddEditDebtEvent.OnDueDateRemove) }
        )
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = state.note,
            onValueChange = { onEvent(AddEditDebtEvent.OnNoteChange(it)) },
            label = stringResource(R.string.note),
            placeholder = stringResource(R.string.enter_note),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
    }
}

@Composable
private fun DueDateField(
    dueDate: LocalDate?,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    // At the bottom, so the button is next to the field and not to its label.
    Row(verticalAlignment = Alignment.Bottom) {
        DateField(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.debt_due_date),
            date = dueDate,
            onClick = onClick
        )
        if (dueDate != null) {
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.debt_remove_due_date)
                )
            }
        }
    }
}
