package dev.muffar.moneyfikasi.transaction.transfer.component

import androidx.compose.runtime.Composable
import dev.muffar.moneyfikasi.common_ui.component.CategoryPicker
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.WalletPicker
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.transaction.add_edit.component.TimePickerSheet
import dev.muffar.moneyfikasi.transaction.transfer.TransferEvent
import dev.muffar.moneyfikasi.transaction.transfer.TransferSheet
import dev.muffar.moneyfikasi.transaction.transfer.TransferState

@Composable
fun TransferSheetContent(
    sheet: TransferSheet,
    state: TransferState,
    onEvent: (TransferEvent) -> Unit,
    onDismiss: () -> Unit,
    onAddWallet: () -> Unit,
    onAddCategory: () -> Unit,
) {
    when (sheet) {
        TransferSheet.FROM -> WalletPicker(
            wallets = state.wallets,
            onClick = { onEvent(TransferEvent.OnFromSelect(it)) },
            onAdd = onAddWallet,
            onClose = onDismiss
        )

        TransferSheet.TO -> WalletPicker(
            wallets = state.wallets,
            onClick = { onEvent(TransferEvent.OnToSelect(it)) },
            onAdd = onAddWallet,
            onClose = onDismiss
        )

        TransferSheet.FEE_CATEGORY -> CategoryPicker(
            categories = state.categories,
            onClick = { onEvent(TransferEvent.OnFeeCategorySelect(it)) },
            onAdd = onAddCategory,
            onClose = onDismiss
        )

        TransferSheet.DATE -> DatePickerSheet(
            currentDate = state.date.toPickerMillis(),
            onDateSelect = {
                onEvent(TransferEvent.OnDateSelect(it))
                onDismiss()
            }
        )

        TransferSheet.TIME -> TimePickerSheet(
            minute = state.time.minute,
            hour = state.time.hour,
            onTimeSelect = { hour, minute ->
                onEvent(TransferEvent.OnTimeSelect(hour, minute))
                onDismiss()
            }
        )
    }
}
