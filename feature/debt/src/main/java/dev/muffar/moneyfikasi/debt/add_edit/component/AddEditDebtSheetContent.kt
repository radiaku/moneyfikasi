package dev.muffar.moneyfikasi.debt.add_edit.component

import androidx.compose.runtime.Composable
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.TimePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.WalletPicker
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtEvent
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtSheet
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtState

@Composable
fun AddEditDebtSheetContent(
    sheet: AddEditDebtSheet,
    state: AddEditDebtState,
    onEvent: (AddEditDebtEvent) -> Unit,
    onDismiss: () -> Unit,
    onAddWallet: () -> Unit,
) {
    when (sheet) {
        AddEditDebtSheet.WALLET -> WalletPicker(
            wallets = state.wallets,
            onClick = { onEvent(AddEditDebtEvent.OnWalletSelect(it)) },
            onAdd = onAddWallet,
            onClose = onDismiss
        )

        AddEditDebtSheet.DATE -> DatePickerSheet(
            currentDate = state.date.toPickerMillis(),
            onDateSelect = {
                onEvent(AddEditDebtEvent.OnDateSelect(it))
                onDismiss()
            }
        )

        AddEditDebtSheet.TIME -> TimePickerSheet(
            minute = state.time.minute,
            hour = state.time.hour,
            onTimeSelect = { hour, minute ->
                onEvent(AddEditDebtEvent.OnTimeSelect(hour, minute))
                onDismiss()
            }
        )

        AddEditDebtSheet.DUE_DATE -> DatePickerSheet(
            currentDate = (state.dueDate ?: state.date).toPickerMillis(),
            onDateSelect = {
                onEvent(AddEditDebtEvent.OnDueDateSelect(it))
                onDismiss()
            }
        )
    }
}
