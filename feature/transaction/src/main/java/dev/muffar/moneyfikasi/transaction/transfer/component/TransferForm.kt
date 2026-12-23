package dev.muffar.moneyfikasi.transaction.transfer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.AmountField
import dev.muffar.moneyfikasi.common_ui.component.CommonTextInput
import dev.muffar.moneyfikasi.common_ui.component.DateAndTimeFields
import dev.muffar.moneyfikasi.common_ui.component.WalletField
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.transfer.TransferEvent
import dev.muffar.moneyfikasi.transaction.transfer.TransferSheet
import dev.muffar.moneyfikasi.transaction.transfer.TransferState

@Composable
fun TransferForm(
    modifier: Modifier = Modifier,
    state: TransferState,
    onEvent: (TransferEvent) -> Unit,
) {
    val show = { sheet: TransferSheet -> onEvent(TransferEvent.OnShowSheet(sheet)) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AmountField(
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(R.string.amount),
            amount = state.amount,
            onAmountChange = { onEvent(TransferEvent.OnAmountChange(it)) }
        )
        WalletField(
            label = stringResource(R.string.transfer_from),
            wallet = state.from,
            balanceAfter = state.from?.let(state::balanceAfter),
            onClick = { show(TransferSheet.FROM) }
        )
        WalletField(
            label = stringResource(R.string.transfer_to),
            wallet = state.to,
            balanceAfter = state.to?.let(state::balanceAfter),
            onClick = { show(TransferSheet.TO) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AmountField(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.admin_fee),
                amount = state.fee,
                onAmountChange = { onEvent(TransferEvent.OnFeeChange(it)) }
            )
            // The fee is an expense, so it needs a category. Without a fee there is nothing to pick.
            if (state.hasFee) {
                CommonTextInput(
                    modifier = Modifier.weight(1f),
                    value = state.feeCategory?.name.orEmpty(),
                    onValueChange = {},
                    label = stringResource(R.string.fee_category),
                    placeholder = stringResource(R.string.select_category),
                    isClickable = true,
                    onClick = { show(TransferSheet.FEE_CATEGORY) }
                )
            }
        }
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = state.note,
            onValueChange = { onEvent(TransferEvent.OnNoteChange(it)) },
            label = stringResource(R.string.note),
            placeholder = stringResource(R.string.enter_note),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
        DateAndTimeFields(
            date = state.date,
            time = state.time,
            onDateClick = { show(TransferSheet.DATE) },
            onTimeClick = { show(TransferSheet.TIME) }
        )
    }
}
