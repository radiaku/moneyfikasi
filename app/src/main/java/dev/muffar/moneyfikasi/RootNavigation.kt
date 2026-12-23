package dev.muffar.moneyfikasi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import dev.muffar.moneyfikasi.backup_restore.navigation.backupRestoreNavGraph
import dev.muffar.moneyfikasi.backup_restore.navigation.toBackupRestoreScreen
import dev.muffar.moneyfikasi.category.add_edit.navigation.toAddEditCategoryScreen
import dev.muffar.moneyfikasi.category.categoriesNavGraph
import dev.muffar.moneyfikasi.category.list.navigation.toCategoriesScreen
import dev.muffar.moneyfikasi.debt.add_edit.navigation.toAddEditDebtScreen
import dev.muffar.moneyfikasi.debt.debtNavGraph
import dev.muffar.moneyfikasi.debt.detail.navigation.toDebtDetailScreen
import dev.muffar.moneyfikasi.debt.list.navigation.toDebtsScreen
import dev.muffar.moneyfikasi.debt.payment.navigation.toDebtPaymentScreen
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.recurring.add_edit.navigation.toAddEditRecurringTransactionScreen
import dev.muffar.moneyfikasi.recurring.list.navigation.toRecurringTransactionsScreen
import dev.muffar.moneyfikasi.recurring.recurringNavGraph
import dev.muffar.moneyfikasi.search.navigation.searchNavigation
import dev.muffar.moneyfikasi.settings.navigation.settingsNavGraph
import dev.muffar.moneyfikasi.settings.reminder.navigation.toBillRemindersScreen
import dev.muffar.moneyfikasi.statistic.detail.navigation.toStatisticDetailScreen
import dev.muffar.moneyfikasi.statistic.spending.navigation.toSpendingPatternsScreen
import dev.muffar.moneyfikasi.statistic.statisticNavGraph
import dev.muffar.moneyfikasi.transaction.add_edit.navigation.toAddEditTransactionScreen
import dev.muffar.moneyfikasi.transaction.detail.navigation.toTransactionDetail
import dev.muffar.moneyfikasi.transaction.transactionsNavGraph
import dev.muffar.moneyfikasi.transaction.transfer.navigation.toEditTransferScreen
import dev.muffar.moneyfikasi.wallet.add_edit.navigation.toAddEditWalletScreen
import dev.muffar.moneyfikasi.wallet.list.navigation.toWalletsScreen
import dev.muffar.moneyfikasi.wallet.walletsNavGraph
import java.util.UUID

@Composable
fun RootNavigation(
    navController: NavHostController,
    billToOpen: UUID?,
    onBillOpened: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Transactions.route
    ) {

        transactionsNavGraph(
            onNavigateBack = { navController.navigateUp() },
            onNavigateToTransactionDetail = { navController.toTransactionDetail(it) },
            onNavigateToEditTransaction = { type, id ->
                navController.toAddEditTransactionScreen(type, id)
            },
            onNavigateToAddWallet = { navController.toAddEditWalletScreen() },
            onNavigateToAddCategory = { navController.toAddEditCategoryScreen(it) },
            onNavigateToEditRecurring = { navController.toAddEditRecurringTransactionScreen(it) },
            onNavigateToEditTransfer = { navController.toEditTransferScreen(it) },
            onNavigateToDebt = { navController.toDebtDetailScreen(it) }
        )

        val dateRange = navController.previousBackStackEntry
            ?.savedStateHandle?.get<Pair<Long, Long>>(Screen.StatisticDetail.DATE_RANGE)
        val category = navController.previousBackStackEntry
            ?.savedStateHandle?.get<String>(Screen.StatisticDetail.CATEGORY)

        statisticNavGraph(
            dateRange = dateRange,
            category = category?.let { UUID.fromString(it) },
            onNavigateToStatisticDetail = { dateRange, categoryId ->
                navController.toStatisticDetailScreen(
                    dateRange,
                    categoryId.toString()
                )
            },
            onNavigateToTransactionDetail = { navController.toTransactionDetail(it) },
            onNavigateToEditRecurring = { navController.toAddEditRecurringTransactionScreen(it) },
            onNavigateToSpendingPatterns = { navController.toSpendingPatternsScreen() },
            onNavigateBack = { navController.navigateUp() }
        )

        searchNavigation(
            onNavigateToTransactionDetail = { navController.toTransactionDetail(it) },
        )

        settingsNavGraph(
            navigateToWallets = { navController.toWalletsScreen() },
            navigateToCategories = { navController.toCategoriesScreen() },
            navigateToRecurring = { navController.toRecurringTransactionsScreen() },
            navigateToBillReminders = { navController.toBillRemindersScreen() },
            navigateToDebts = { navController.toDebtsScreen() },
            navigateToBackupRestore = { navController.toBackupRestoreScreen() },
            navigateBack = { navController.navigateUp() }
        )

        recurringNavGraph(
            navigateToAddRecurring = {
                navController.toAddEditTransactionScreen(TransactionType.EXPENSE, repeat = true)
            },
            navigateToEditRecurring = { navController.toAddEditRecurringTransactionScreen(it) },
            navigateToAddWallet = { navController.toAddEditWalletScreen() },
            navigateToAddCategory = { navController.toAddEditCategoryScreen(it) },
            navigateBack = { navController.navigateUp() }
        )

        debtNavGraph(
            navigateToDebt = { navController.toDebtDetailScreen(it) },
            navigateToAddDebt = { navController.toAddEditDebtScreen() },
            navigateToEditDebt = { navController.toAddEditDebtScreen(it) },
            navigateToPayment = { debtId, paymentId ->
                navController.toDebtPaymentScreen(debtId, paymentId)
            },
            navigateToAddWallet = { navController.toAddEditWalletScreen() },
            navigateBack = { navController.navigateUp() }
        )

        categoriesNavGraph(
            navigateToAddCategory = {
                navController.toAddEditCategoryScreen(it)
            },
            navigateToEditCategory = { type, id ->
                navController.toAddEditCategoryScreen(type, id)
            },
            navigateBack = { navController.navigateUp() }
        )

        walletsNavGraph(
            navigateToAddWallet = { navController.toAddEditWalletScreen() },
            navigateToEditWallet = { navController.toAddEditWalletScreen(it) },
            navigateBack = { navController.navigateUp() }
        )

        backupRestoreNavGraph(
            navigateBack = { navController.navigateUp() }
        )
    }

    // After NavHost, because the controller can't navigate before it has the graph.
    LaunchedEffect(billToOpen) {
        if (billToOpen != null) {
            navController.toAddEditRecurringTransactionScreen(billToOpen)
            onBillOpened()
        }
    }
}
