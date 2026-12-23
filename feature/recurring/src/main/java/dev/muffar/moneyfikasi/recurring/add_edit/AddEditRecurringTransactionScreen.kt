package dev.muffar.moneyfikasi.recurring.add_edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CategoryPicker
import dev.muffar.moneyfikasi.common_ui.component.CommonAlertDialog
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.FromDateSelectable
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.common_ui.component.WalletPicker
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringButtons
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringSheetType
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringTransactionForm
import dev.muffar.moneyfikasi.resource.R
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRecurringTransactionScreen(
    modifier: Modifier = Modifier,
    state: AddEditRecurringTransactionState,
    eventFlow: SharedFlow<AddEditRecurringTransactionViewModel.UiEvent>,
    onTypeChange: (TransactionType) -> Unit,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onWalletSelect: (Wallet) -> Unit,
    onDateSelect: (Long) -> Unit,
    onHasEndChange: (Boolean) -> Unit,
    onTotalPaymentsChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onShowBottomSheet: (AddEditRecurringSheetType?) -> Unit,
    onShowAlert: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    onAddWallet: () -> Unit,
    onAddCategory: (CategoryType) -> Unit,
    onBackClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val isEdit = state.id != null
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
    }
    // A past date would add every payment since then straight away, so past dates are blocked.
    // One that has been paused for a while may keep its old date.
    val selectableDates = remember(state.nextDate) {
        FromDateSelectable(minOf(LocalDate.now(), state.nextDate))
    }

    LaunchedEffect(eventFlow) {
        eventFlow.collectLatest {
            when (it) {
                is AddEditRecurringTransactionViewModel.UiEvent.Saved -> onBackClick()
                is AddEditRecurringTransactionViewModel.UiEvent.Deleted -> onBackClick()
                is AddEditRecurringTransactionViewModel.UiEvent.ShowMessage ->
                    snackbarHostState.showSnackbar(it.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.recurring_transaction),
                onBackClick = onBackClick
            )
        },
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = it.calculateTopPadding())
                .verticalScroll(scrollState)
                .imePadding()
                .padding(16.dp)
        ) {
            AddEditRecurringTransactionForm(
                type = state.type,
                name = state.name,
                amount = state.amount,
                category = state.category,
                wallet = state.wallet,
                date = state.nextDate.format(dateFormatter),
                dayOfMonth = state.dayOfMonth,
                hasEnd = state.hasEnd,
                totalPayments = state.totalPayments,
                paidCount = state.paidCount,
                note = state.note,
                onTypeChange = onTypeChange,
                onNameChange = onNameChange,
                onAmountChange = onAmountChange,
                onCategoryClick = { onShowBottomSheet(AddEditRecurringSheetType.CATEGORY) },
                onWalletClick = { onShowBottomSheet(AddEditRecurringSheetType.WALLET) },
                onDateClick = { onShowBottomSheet(AddEditRecurringSheetType.DATE) },
                onHasEndChange = onHasEndChange,
                onTotalPaymentsChange = onTotalPaymentsChange,
                onNoteChange = onNoteChange,
            )

            Spacer(Modifier.height(32.dp))

            AddEditRecurringButtons(
                isEdit = isEdit,
                isActive = state.isActive,
                onSave = onSubmit,
                onToggleActive = onToggleActive,
                onDelete = { onShowAlert(true) },
            )
        }

        if (state.bottomSheetType != null) {
            ModalBottomSheet(
                onDismissRequest = { onShowBottomSheet(null) },
                sheetState = sheetState
            ) {
                val dismiss = { onShowBottomSheet(null) }
                when (state.bottomSheetType) {
                    AddEditRecurringSheetType.CATEGORY -> CategoryPicker(
                        categories = state.categories,
                        onClick = onCategorySelect,
                        onAdd = {
                            onAddCategory(
                                if (state.type == TransactionType.INCOME) {
                                    CategoryType.INCOME
                                } else {
                                    CategoryType.EXPENSE
                                }
                            )
                        },
                        onClose = dismiss
                    )

                    AddEditRecurringSheetType.WALLET -> WalletPicker(
                        wallets = state.wallets,
                        onClick = onWalletSelect,
                        onAdd = onAddWallet,
                        onClose = dismiss
                    )

                    AddEditRecurringSheetType.DATE -> DatePickerSheet(
                        currentDate = state.nextDate.toPickerMillis(),
                        selectableDates = selectableDates,
                        onDateSelect = { date ->
                            onDateSelect(date)
                            dismiss()
                        }
                    )
                }
            }
        }

        if (state.showAlert) {
            CommonAlertDialog(
                title = stringResource(R.string.recurring_delete_title),
                message = stringResource(R.string.recurring_delete_confirmation),
                positiveText = stringResource(R.string.delete),
                negativeText = stringResource(R.string.cancel),
                onDismiss = { onShowAlert(false) },
                onConfirm = {
                    onDelete()
                    onShowAlert(false)
                }
            )
        }
    }
}
