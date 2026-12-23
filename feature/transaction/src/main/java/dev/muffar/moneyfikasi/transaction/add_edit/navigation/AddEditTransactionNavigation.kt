package dev.muffar.moneyfikasi.transaction.add_edit.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.transaction.add_edit.AddEditTransactionEvent
import dev.muffar.moneyfikasi.transaction.add_edit.AddEditTransactionScreen
import dev.muffar.moneyfikasi.transaction.add_edit.AddEditTransactionViewModel
import java.util.UUID

fun NavGraphBuilder.addEditTransactionNavigation(
    onNavigateBack: () -> Unit,
    onNavigateToAddWallet : () -> Unit,
    onNavigateToAddCategory : (CategoryType) -> Unit
) {
    composable(Screen.AddEditTransaction.route) {
        val viewModel = hiltViewModel<AddEditTransactionViewModel>()
        val state by viewModel.state.collectAsState()
        val event = viewModel::onEvent
        val eventFlow = viewModel.eventFlow

        AddEditTransactionScreen(
            modifier = Modifier,
            state = state,
            eventFlow = eventFlow,
            onTypeChange = { type -> event(AddEditTransactionEvent.OnTypeChange(type)) },
            onRecurringChange = { event(AddEditTransactionEvent.OnRecurringChange(it)) },
            onNameChange = { event(AddEditTransactionEvent.OnNameChange(it)) },
            onHasEndChange = { event(AddEditTransactionEvent.OnHasEndChange(it)) },
            onTotalPaymentsChange = { event(AddEditTransactionEvent.OnTotalPaymentsChange(it)) },
            onFirstPaymentDateSelect = { event(AddEditTransactionEvent.OnFirstPaymentDateSelect(it)) },
            onAmountChange = { amount ->
                event(AddEditTransactionEvent.OnAmountChange(amount))
            },
            onNoteChange = { note ->
                event(AddEditTransactionEvent.OnNoteChange(note))
            },
            onCategorySelect = { category ->
                event(AddEditTransactionEvent.OnCategorySelect(category))
            },
            onWalletSelect = { wallet ->
                event(AddEditTransactionEvent.OnWalletSelect(wallet))
            },
            onDateSelect = { date ->
                event(AddEditTransactionEvent.OnDateSelect(date))
            },
            onTimeSelect = { hour, minute ->
                event(AddEditTransactionEvent.OnTimeSelect(hour, minute))
            },
            onBackClick = onNavigateBack,
            onCreateClick = { event(AddEditTransactionEvent.OnCreateClicked) },
            onShowBottomSheet = { sheetType ->
                event(AddEditTransactionEvent.OnBottomSheetChange(sheetType))
            },
            onAddWallet = onNavigateToAddWallet,
            onAddCategory = onNavigateToAddCategory
        )
    }
}

fun NavController.toAddEditTransactionScreen(
    type: TransactionType,
    id: UUID? = null,
    repeat: Boolean = false,
) {
    navigate(Screen.AddEditTransaction.routeWithArg(type, id, repeat))
}