package dev.muffar.moneyfikasi.debt.payment.component

import androidx.compose.runtime.Composable
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.TimePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.WalletPicker
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentEvent
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentSheet
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentState

@Composable
fun DebtPaymentSheetContent(
    sheet: DebtPaymentSheet,
    state: DebtPaymentState,
    onEvent: (DebtPaymentEvent) -> Unit,
    onDismiss: () -> Unit,
    onAddWallet: () -> Unit,
) {
    when (sheet) {
        DebtPaymentSheet.WALLET -> WalletPicker(
            wallets = state.wallets,
            onClick = { onEvent(DebtPaymentEvent.OnWalletSelect(it)) },
            onAdd = onAddWallet,
            onClose = onDismiss
        )

        DebtPaymentSheet.DATE -> DatePickerSheet(
            currentDate = state.date.toPickerMillis(),
            onDateSelect = {
                onEvent(DebtPaymentEvent.OnDateSelect(it))
                onDismiss()
            }
        )

        DebtPaymentSheet.TIME -> TimePickerSheet(
            minute = state.time.minute,
            hour = state.time.hour,
            onTimeSelect = { hour, minute ->
                onEvent(DebtPaymentEvent.OnTimeSelect(hour, minute))
                onDismiss()
            }
        )
    }
}
