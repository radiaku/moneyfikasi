package dev.muffar.moneyfikasi.transaction.add_edit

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
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionBottomSheet
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionButton
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionForm
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionSheetType
import dev.muffar.moneyfikasi.utils.toFormattedDateTime
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    modifier: Modifier = Modifier,
    state: AddEditTransactionState,
    eventFlow: SharedFlow<AddEditTransactionViewModel.UiEvent>,
    onTypeChange: (TransactionType) -> Unit,
    onRecurringChange: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onHasEndChange: (Boolean) -> Unit,
    onTotalPaymentsChange: (String) -> Unit,
    onFirstPaymentDateSelect: (Long) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onWalletSelect: (Wallet) -> Unit,
    onDateSelect: (Long) -> Unit,
    onTimeSelect: (Int, Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onCreateClick: () -> Unit,
    onAddWallet: () -> Unit,
    onAddCategory: (CategoryType) -> Unit,
    onShowBottomSheet: (AddEditTransactionSheetType?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val firstPaymentFormatter = remember {
        DateTimeFormatter.ofPattern("MMM, dd yyyy", Locale.getDefault())
    }

    LaunchedEffect(eventFlow) {
        eventFlow.collectLatest {
            when (it) {
                is AddEditTransactionViewModel.UiEvent.SaveTransaction -> onBackClick()
                is AddEditTransactionViewModel.UiEvent.DeleteTransaction -> onBackClick()
                is AddEditTransactionViewModel.UiEvent.ShowMessage -> snackbarHostState.showSnackbar(
                    it.message,
                )
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            CommonTopAppBar(
                title = if (state.id != null) {
                    state.type.value
                } else {
                    stringResource(R.string.create_transaction)
                },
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
            AddEditTransactionForm(
                type = state.type,
                isEdit = state.id != null,
                isRecurring = state.isRecurring,
                name = state.name,
                hasEnd = state.hasEnd,
                totalPayments = state.totalPayments,
                dayOfMonth = state.firstPaymentDate.dayOfMonth,
                amount = state.amount,
                note = state.note,
                category = state.category,
                wallet = state.wallet,
                date = if (state.isRecurring) {
                    state.firstPaymentDate.format(firstPaymentFormatter)
                } else {
                    state.date.toFormattedDateTime("MMM, dd yyyy")
                },
                time = String.format(Locale.getDefault(), "%02d:%02d", state.hour, state.minute),
                onTypeChange = onTypeChange,
                onRecurringChange = onRecurringChange,
                onNameChange = onNameChange,
                onHasEndChange = onHasEndChange,
                onTotalPaymentsChange = onTotalPaymentsChange,
                onAmountChange = onAmountChange,
                onNoteChange = onNoteChange,
                onCategoryClick = { onShowBottomSheet(AddEditTransactionSheetType.CATEGORY) },
                onWalletClick = { onShowBottomSheet(AddEditTransactionSheetType.WALLET) },
                onDateClick = { onShowBottomSheet(AddEditTransactionSheetType.DATE) },
                onTimeClick = { onShowBottomSheet(AddEditTransactionSheetType.TIME) }
            )

            Spacer(Modifier.height(32.dp))

            AddEditTransactionButton(onCreateClick)

            if (state.bottomSheetType != null) {
                ModalBottomSheet(
                    onDismissRequest = { onShowBottomSheet(null) },
                    sheetState = sheetState
                ) {
                    AddEditTransactionBottomSheet(
                        type = state.bottomSheetType,
                        categories = state.categories,
                        wallets = state.wallets,
                        date = state.date,
                        isRecurring = state.isRecurring,
                        firstPaymentDate = state.firstPaymentDate,
                        hour = state.hour,
                        minute = state.minute,
                        onCategorySelect = onCategorySelect,
                        onWalletSelect = onWalletSelect,
                        onDateSelect = if (state.isRecurring) {
                            onFirstPaymentDateSelect
                        } else {
                            onDateSelect
                        },
                        onTimeSelect = onTimeSelect,
                        onDismiss = { onShowBottomSheet(null) },
                        onAddWallet = onAddWallet,
                        onAddCategory = {
                            val type = if (state.type == TransactionType.INCOME) {
                                CategoryType.INCOME
                            } else {
                                CategoryType.EXPENSE
                            }

                            onAddCategory(type)
                        }
                    )
                }
            }
        }
    }
}