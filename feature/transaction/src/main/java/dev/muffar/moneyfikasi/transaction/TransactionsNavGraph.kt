package dev.muffar.moneyfikasi.transaction

import androidx.navigation.NavGraphBuilder
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.transaction.add_edit.navigation.addEditTransactionNavigation
import dev.muffar.moneyfikasi.transaction.detail.navigation.transactionDetailNavigation
import dev.muffar.moneyfikasi.transaction.list.navigation.transactionsNavigation
import dev.muffar.moneyfikasi.transaction.transfer.navigation.editTransferNavigation
import java.util.UUID

fun NavGraphBuilder.transactionsNavGraph(
    onNavigateToTransactionDetail: (UUID) -> Unit,
    onNavigateToEditTransaction : (TransactionType, UUID) -> Unit,
    onNavigateToAddTransaction : (TransactionType) -> Unit,
    onNavigateToAddWallet : () -> Unit,
    onNavigateToAddCategory : (CategoryType) -> Unit,
    onNavigateToEditRecurring: (UUID) -> Unit,
    onNavigateToEditTransfer: (UUID) -> Unit,
    onNavigateBack: () -> Unit,
) {

    transactionsNavigation(
        onNavigateToTransactionDetail = onNavigateToTransactionDetail,
        onNavigateToEditTransfer = onNavigateToEditTransfer,
        onNavigateToAddScreen = onNavigateToAddTransaction,
        onNavigateToEditRecurring = onNavigateToEditRecurring
    )

    addEditTransactionNavigation(
        onNavigateBack = onNavigateBack,
        onNavigateToAddWallet = onNavigateToAddWallet,
        onNavigateToAddCategory = onNavigateToAddCategory
    )

    editTransferNavigation(
        onNavigateBack = onNavigateBack,
        onNavigateToAddWallet = onNavigateToAddWallet,
        onNavigateToAddCategory = onNavigateToAddCategory
    )

    transactionDetailNavigation(
        onNavigateToEditTransaction = onNavigateToEditTransaction,
        onNavigateBack = onNavigateBack,
    )
}