package dev.muffar.moneyfikasi.recurring.add_edit.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.recurring.add_edit.AddEditRecurringTransactionEvent
import dev.muffar.moneyfikasi.recurring.add_edit.AddEditRecurringTransactionScreen
import dev.muffar.moneyfikasi.recurring.add_edit.AddEditRecurringTransactionViewModel
import java.util.UUID

fun NavGraphBuilder.addEditRecurringTransactionNavigation(
    navigateBack: () -> Unit,
    navigateToAddWallet: () -> Unit,
    navigateToAddCategory: (CategoryType) -> Unit,
) {
    composable(Screen.AddEditRecurringTransaction.route) {
        val viewModel = hiltViewModel<AddEditRecurringTransactionViewModel>()
        val state by viewModel.state.collectAsState()
        val event = viewModel::onEvent

        AddEditRecurringTransactionScreen(
            state = state,
            eventFlow = viewModel.eventFlow,
            onTypeChange = { event(AddEditRecurringTransactionEvent.OnTypeChange(it)) },
            onNameChange = { event(AddEditRecurringTransactionEvent.OnNameChange(it)) },
            onAmountChange = { event(AddEditRecurringTransactionEvent.OnAmountChange(it)) },
            onCategorySelect = { event(AddEditRecurringTransactionEvent.OnCategorySelect(it)) },
            onWalletSelect = { event(AddEditRecurringTransactionEvent.OnWalletSelect(it)) },
            onDateSelect = { event(AddEditRecurringTransactionEvent.OnDateSelect(it)) },
            onHasEndChange = { event(AddEditRecurringTransactionEvent.OnHasEndChange(it)) },
            onTotalPaymentsChange = {
                event(AddEditRecurringTransactionEvent.OnTotalPaymentsChange(it))
            },
            onNoteChange = { event(AddEditRecurringTransactionEvent.OnNoteChange(it)) },
            onShowBottomSheet = { event(AddEditRecurringTransactionEvent.OnBottomSheetChange(it)) },
            onShowAlert = { event(AddEditRecurringTransactionEvent.OnShowAlert(it)) },
            onSubmit = { event(AddEditRecurringTransactionEvent.OnSubmit) },
            onToggleActive = { event(AddEditRecurringTransactionEvent.OnToggleActive) },
            onDelete = { event(AddEditRecurringTransactionEvent.OnDelete) },
            onAddWallet = navigateToAddWallet,
            onAddCategory = navigateToAddCategory,
            onBackClick = navigateBack
        )
    }
}

fun NavController.toAddEditRecurringTransactionScreen(id: UUID? = null) {
    navigate(Screen.AddEditRecurringTransaction.routeWithArg(id))
}
