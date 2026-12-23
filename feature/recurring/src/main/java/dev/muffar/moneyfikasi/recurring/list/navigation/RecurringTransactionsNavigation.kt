package dev.muffar.moneyfikasi.recurring.list.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.recurring.list.RecurringTransactionsScreen
import dev.muffar.moneyfikasi.recurring.list.RecurringTransactionsViewModel
import java.util.UUID

fun NavGraphBuilder.recurringTransactionsNavigation(
    navigateToAdd: () -> Unit,
    navigateToEdit: (UUID) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(route = Screen.RecurringTransactions.route) {
        val viewModel = hiltViewModel<RecurringTransactionsViewModel>()
        val state by viewModel.state.collectAsState()

        RecurringTransactionsScreen(
            state = state,
            onAddClick = navigateToAdd,
            onItemClick = navigateToEdit,
            onBackClick = navigateBack
        )
    }
}

fun NavController.toRecurringTransactionsScreen() {
    navigate(Screen.RecurringTransactions.route)
}
