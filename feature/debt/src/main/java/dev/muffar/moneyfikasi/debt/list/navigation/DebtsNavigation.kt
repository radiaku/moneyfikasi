package dev.muffar.moneyfikasi.debt.list.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.debt.list.DebtsScreen
import dev.muffar.moneyfikasi.debt.list.DebtsViewModel
import dev.muffar.moneyfikasi.navigation.Screen
import java.util.UUID

fun NavGraphBuilder.debtsNavigation(
    navigateToAdd: () -> Unit,
    navigateToDebt: (UUID) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(Screen.Debts.route) {
        val viewModel = hiltViewModel<DebtsViewModel>()
        val state by viewModel.state.collectAsState()

        DebtsScreen(
            state = state,
            onAddClick = navigateToAdd,
            onDebtClick = navigateToDebt,
            onBackClick = navigateBack
        )
    }
}

fun NavController.toDebtsScreen() {
    navigate(Screen.Debts.route)
}
