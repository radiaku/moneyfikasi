package dev.muffar.moneyfikasi.debt.add_edit.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtScreen
import dev.muffar.moneyfikasi.debt.add_edit.AddEditDebtViewModel
import dev.muffar.moneyfikasi.navigation.Screen
import java.util.UUID

fun NavGraphBuilder.addEditDebtNavigation(
    navigateToAddWallet: () -> Unit,
    navigateBack: () -> Unit,
) {
    composable(Screen.AddEditDebt.route) {
        val viewModel = hiltViewModel<AddEditDebtViewModel>()
        val state by viewModel.state.collectAsState()

        AddEditDebtScreen(
            state = state,
            eventFlow = viewModel.eventFlow,
            onEvent = viewModel::onEvent,
            onAddWallet = navigateToAddWallet,
            onBackClick = navigateBack
        )
    }
}

/** Without an [id] it adds a debt. */
fun NavController.toAddEditDebtScreen(id: UUID? = null) {
    navigate(Screen.AddEditDebt.routeWithArg(id))
}
