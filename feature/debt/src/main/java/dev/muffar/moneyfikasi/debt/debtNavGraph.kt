package dev.muffar.moneyfikasi.debt

import androidx.navigation.NavGraphBuilder
import dev.muffar.moneyfikasi.debt.add_edit.navigation.addEditDebtNavigation
import dev.muffar.moneyfikasi.debt.detail.navigation.debtDetailNavigation
import dev.muffar.moneyfikasi.debt.list.navigation.debtsNavigation
import dev.muffar.moneyfikasi.debt.payment.navigation.debtPaymentNavigation
import java.util.UUID

/** [navigateToPayment] gets the debt's id and the payment's; without the last it adds a payment. */
fun NavGraphBuilder.debtNavGraph(
    navigateToDebt: (UUID) -> Unit,
    navigateToAddDebt: () -> Unit,
    navigateToEditDebt: (UUID) -> Unit,
    navigateToPayment: (UUID, UUID?) -> Unit,
    navigateToAddWallet: () -> Unit,
    navigateBack: () -> Unit,
) {
    debtsNavigation(
        navigateToAdd = navigateToAddDebt,
        navigateToDebt = navigateToDebt,
        navigateBack = navigateBack
    )

    debtDetailNavigation(
        navigateToEdit = navigateToEditDebt,
        navigateToPayment = navigateToPayment,
        navigateBack = navigateBack
    )

    addEditDebtNavigation(
        navigateToAddWallet = navigateToAddWallet,
        navigateBack = navigateBack
    )

    debtPaymentNavigation(
        navigateToAddWallet = navigateToAddWallet,
        navigateBack = navigateBack
    )
}
