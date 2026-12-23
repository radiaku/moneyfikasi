package dev.muffar.moneyfikasi.recurring

import androidx.navigation.NavGraphBuilder
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.recurring.add_edit.navigation.addEditRecurringTransactionNavigation
import dev.muffar.moneyfikasi.recurring.list.navigation.recurringTransactionsNavigation
import java.util.UUID

fun NavGraphBuilder.recurringNavGraph(
    navigateToAddRecurring: () -> Unit,
    navigateToEditRecurring: (UUID) -> Unit,
    navigateToAddWallet: () -> Unit,
    navigateToAddCategory: (CategoryType) -> Unit,
    navigateBack: () -> Unit,
) {
    recurringTransactionsNavigation(
        navigateToAdd = navigateToAddRecurring,
        navigateToEdit = navigateToEditRecurring,
        navigateBack = navigateBack,
    )

    addEditRecurringTransactionNavigation(
        navigateBack = navigateBack,
        navigateToAddWallet = navigateToAddWallet,
        navigateToAddCategory = navigateToAddCategory,
    )
}
