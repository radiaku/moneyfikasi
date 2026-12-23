package dev.muffar.moneyfikasi.transaction.transfer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonTextInput
import dev.muffar.moneyfikasi.common_ui.component.IconFieldButton
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.transfer.TransferEvent
import dev.muffar.moneyfikasi.transaction.transfer.TransferSheet
import dev.muffar.moneyfikasi.transaction.transfer.TransferState
import dev.muffar.moneyfikasi.utils.filterAmount
import dev.muffar.moneyfikasi.utils.format
import dev.muffar.moneyfikasi.utils.formatThousand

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
        TransferWalletField(
            label = stringResource(R.string.transfer_from),
            wallet = state.from,
            balanceAfter = state.from?.let(state::balanceAfter),
            onClick = { show(TransferSheet.FROM) }
        )
        TransferWalletField(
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
            state = state,
            onDateClick = { show(TransferSheet.DATE) },
            onTimeClick = { show(TransferSheet.TIME) }
        )
    }
}

@Composable
private fun AmountField(
    modifier: Modifier,
    label: String,
    amount: String,
    onAmountChange: (String) -> Unit,
) {
    CommonTextInput(
        modifier = modifier,
        value = TextFieldValue(amount, TextRange(amount.length)),
        onValueChange = { it.text.filterAmount()?.let(onAmountChange) },
        label = label,
        placeholder = stringResource(R.string.enter_amount),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Number
        )
    )
}

/** A wallet, with what its balance is now and what it will be after saving. */
@Composable
private fun TransferWalletField(
    label: String,
    wallet: Wallet?,
    balanceAfter: Double?,
    onClick: () -> Unit,
) {
    Column {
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
                    R.string.transfer_balance_change,
                    wallet.balance.toLong().formatThousand(),
                    balanceAfter.toLong().formatThousand()
                ),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun DateAndTimeFields(
    state: TransferState,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    val date = state.date.atTime(state.time.hour, state.time.minute)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        CommonTextInput(
            modifier = Modifier.weight(0.6f),
            value = date.format("MMM, dd yyyy"),
            onValueChange = {},
            label = stringResource(R.string.date),
            placeholder = stringResource(R.string.select_date),
            isClickable = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = stringResource(R.string.select_date),
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = onDateClick
        )
        CommonTextInput(
            modifier = Modifier.weight(0.4f),
            value = date.format("HH:mm"),
            onValueChange = {},
            label = stringResource(R.string.time),
            placeholder = stringResource(R.string.select_time),
            isClickable = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = stringResource(R.string.select_time),
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = onTimeClick
        )
    }
}
