package dev.muffar.moneyfikasi.transaction.transfer.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.transaction.transfer.TransferScreen
import dev.muffar.moneyfikasi.transaction.transfer.TransferViewModel
import java.util.UUID

fun NavGraphBuilder.editTransferNavigation(
    onNavigateBack: () -> Unit,
    onNavigateToAddWallet: () -> Unit,
    onNavigateToAddCategory: (CategoryType) -> Unit,
) {
    composable(Screen.EditTransfer.route) {
        TransferDestination(
            onNavigateBack = onNavigateBack,
            onNavigateToAddWallet = onNavigateToAddWallet,
            onNavigateToAddCategory = onNavigateToAddCategory
        )
    }
}

/** The transfer form with its view model, also used as the add form's Transfer tab. */
@Composable
internal fun TransferDestination(
    onNavigateBack: () -> Unit,
    onNavigateToAddWallet: () -> Unit,
    onNavigateToAddCategory: (CategoryType) -> Unit,
    typeTabs: @Composable () -> Unit = {},
) {
    val viewModel = hiltViewModel<TransferViewModel>()
    val state by viewModel.state.collectAsState()

    TransferScreen(
        state = state,
        eventFlow = viewModel.eventFlow,
        onEvent = viewModel::onEvent,
        onBackClick = onNavigateBack,
        onAddWallet = onNavigateToAddWallet,
        onAddCategory = { onNavigateToAddCategory(CategoryType.EXPENSE) },
        typeTabs = typeTabs
    )
}

fun NavController.toEditTransferScreen(id: UUID) {
    navigate(Screen.EditTransfer.routeWithArg(id))
}
