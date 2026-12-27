package dev.muffar.moneyfikasi.transaction.list.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.transaction.list.TransactionsEvent
import dev.muffar.moneyfikasi.transaction.list.TransactionsScreen
import dev.muffar.moneyfikasi.transaction.list.TransactionsViewModel
import java.util.UUID

fun NavGraphBuilder.transactionsNavigation(
    onNavigateToTransactionDetail: (UUID) -> Unit,
    onNavigateToEditTransfer: (UUID) -> Unit,
    onNavigateToDebt: (UUID) -> Unit,
    onNavigateToEditRecurring: (UUID) -> Unit,
) {
    composable(Screen.Transactions.route) {
        val viewModel = hiltViewModel<TransactionsViewModel>()
        val state by viewModel.state.collectAsState()
        val event = viewModel::onEvent

        TransactionsScreen(
            modifier = Modifier,
            state = state,
            onTransactionItemClick = onNavigateToTransactionDetail,
            onTransferItemClick = onNavigateToEditTransfer,
            onDebtItemClick = onNavigateToDebt,
            onScheduledItemClick = onNavigateToEditRecurring,
            onScheduledItemLongClick = { event(TransactionsEvent.OnScheduledLongPress(it)) },
            onScheduledMenuDismiss = { event(TransactionsEvent.OnDismissScheduledMenu) },
            onRecordScheduledClick = { event(TransactionsEvent.OnRecordScheduledNow(it)) },
            onDismissRecordScheduled = { event(TransactionsEvent.OnDismissRecordScheduled) },
            onShowRecordingDatePicker = { event(TransactionsEvent.OnShowRecordingDatePicker) },
            onDismissRecordingDatePicker = { event(TransactionsEvent.OnDismissRecordingDatePicker) },
            onRecordingDateSelect = { event(TransactionsEvent.OnRecordingDateSelect(it)) },
            onConfirmRecordScheduled = { event(TransactionsEvent.OnConfirmRecordScheduled) },
            onFilterChanged = { event(TransactionsEvent.OnFilterChanged(it)) },
            onLocalDateTimeChange = { event(TransactionsEvent.OnLocalDateTimeChange(it)) },
            onDateRangeChange = { start, end ->
                event(TransactionsEvent.OnDateRangeChanged(start, end))
            },
            onShowFilterSheet = { event(TransactionsEvent.OnShowFilterSheet(it)) },
            onFilterCategories = { event(TransactionsEvent.OnFilterCategories(it)) },
            onFilterWallets = { event(TransactionsEvent.OnFilterWallets(it)) },
            onOrderChange = { event(TransactionsEvent.OnOrderChange(it)) },
            onVisibilityClick = { event(TransactionsEvent.OnVisibilityClicked) },
            onApplyFilter = { event(TransactionsEvent.OnApplyFilter) }
        )
    }
}