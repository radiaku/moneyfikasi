package dev.muffar.moneyfikasi.debt.detail.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.debt.detail.DebtDetailScreen
import dev.muffar.moneyfikasi.debt.detail.DebtDetailViewModel
import dev.muffar.moneyfikasi.navigation.Screen
import java.util.UUID

fun NavGraphBuilder.debtDetailNavigation(
    navigateToEdit: (UUID) -> Unit,
    navigateToPayment: (UUID, UUID?) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(Screen.DebtDetail.route) {
        val viewModel = hiltViewModel<DebtDetailViewModel>()
        val debt by viewModel.debt.collectAsState()

        DebtDetailScreen(
            debt = debt,
            deleted = viewModel.deleted,
            onEditClick = { debt?.let { navigateToEdit(it.id) } },
            onPaymentClick = { paymentId -> debt?.let { navigateToPayment(it.id, paymentId) } },
            onDelete = viewModel::onDelete,
            onBackClick = navigateBack
        )
    }
}

fun NavController.toDebtDetailScreen(id: UUID) {
    navigate(Screen.DebtDetail.routeWithArg(id))
}
