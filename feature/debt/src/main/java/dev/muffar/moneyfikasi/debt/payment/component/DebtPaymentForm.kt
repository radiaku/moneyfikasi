package dev.muffar.moneyfikasi.debt.payment.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.AmountField
import dev.muffar.moneyfikasi.common_ui.component.CommonTextInput
import dev.muffar.moneyfikasi.common_ui.component.DateAndTimeFields
import dev.muffar.moneyfikasi.debt.component.WalletChangeFields
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentEvent
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentSheet
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentState
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.formatThousand

@Composable
fun DebtPaymentForm(
    modifier: Modifier = Modifier,
    debt: Debt,
    state: DebtPaymentState,
    onEvent: (DebtPaymentEvent) -> Unit,
) {
    val show = { sheet: DebtPaymentSheet -> onEvent(DebtPaymentEvent.OnShowSheet(sheet)) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(
                when (debt.direction) {
                    DebtDirection.BORROWED -> R.string.debt_payment_to
                    DebtDirection.LENT -> R.string.debt_payment_from
                },
                debt.person
            ),
            style = MaterialTheme.typography.titleMedium
        )
        Column {
            AmountField(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.amount),
                amount = state.amount,
                onAmountChange = { onEvent(DebtPaymentEvent.OnAmountChange(it)) }
            )
            TextButton(onClick = { onEvent(DebtPaymentEvent.OnPayAll) }) {
                Text(
                    text = stringResource(
                        R.string.debt_pay_all,
                        state.left.toLong().formatThousand()
                    )
                )
            }
        }
        WalletChangeFields(
            changesWallet = state.changesWallet,
            wallet = state.wallet,
            balanceAfter = state.wallet?.let(state::balanceAfter),
            onChangesWalletChange = { onEvent(DebtPaymentEvent.OnChangesWalletChange(it)) },
            onWalletClick = { show(DebtPaymentSheet.WALLET) }
        )
        DateAndTimeFields(
            date = state.date,
            time = state.time,
            onDateClick = { show(DebtPaymentSheet.DATE) },
            onTimeClick = { show(DebtPaymentSheet.TIME) }
        )
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = state.note,
            onValueChange = { onEvent(DebtPaymentEvent.OnNoteChange(it)) },
            label = stringResource(R.string.note),
            placeholder = stringResource(R.string.enter_note),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
    }
}
