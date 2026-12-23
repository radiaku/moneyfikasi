package dev.muffar.moneyfikasi.debt.payment.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentScreen
import dev.muffar.moneyfikasi.debt.payment.DebtPaymentViewModel
import dev.muffar.moneyfikasi.navigation.Screen
import java.util.UUID

fun NavGraphBuilder.debtPaymentNavigation(
    navigateToAddWallet: () -> Unit,
    navigateBack: () -> Unit,
) {
    composable(Screen.DebtPayment.route) {
        val viewModel = hiltViewModel<DebtPaymentViewModel>()
        val state by viewModel.state.collectAsState()

        DebtPaymentScreen(
            state = state,
            eventFlow = viewModel.eventFlow,
            onEvent = viewModel::onEvent,
            onAddWallet = navigateToAddWallet,
            onBackClick = navigateBack
        )
    }
}

/** Without a [paymentId] it adds a payment. */
fun NavController.toDebtPaymentScreen(debtId: UUID, paymentId: UUID? = null) {
    navigate(Screen.DebtPayment.routeWithArg(debtId, paymentId))
}
