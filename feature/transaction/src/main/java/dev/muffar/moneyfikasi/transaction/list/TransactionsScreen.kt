package dev.muffar.moneyfikasi.transaction.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.EmptyDataList
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsDateFilterSection
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsFilterSheet
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsList
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsLoading
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsTopBar
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDateTime
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    modifier: Modifier = Modifier,
    state: TransactionsState,
    onTransactionItemClick: (UUID) -> Unit,
    onTransferItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
    onNavigateToAddScreen: (TransactionType) -> Unit,
    onFilterChanged: (TransactionDateFilter) -> Unit,
    onLocalDateTimeChange: (LocalDateTime) -> Unit,
    onDateRangeChange: (Long, Long) -> Unit,
    onVisibilityClick: () -> Unit,
    onShowFilterSheet: (Boolean) -> Unit,
    onFilterCategories: (Set<Category>) -> Unit,
    onFilterWallets: (Set<Wallet>) -> Unit,
    onApplyFilter: () -> Unit,
) {
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isCategoriesFiltered = state.isCategoriesFiltered
    val isWalletsFiltered = state.wallets.size != state.selectedWallets.size
    val scope = rememberCoroutineScope()
    val hideFilterSheet = {
        onShowFilterSheet(false)
        scope.launch { filterSheetState.hide() }
    }

    Scaffold(
        topBar = {
            TransactionsTopBar(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                totalBalance = state.totalBalance,
                isBalanceVisible = state.isBalanceVisible,
                onVisibilityClick = onVisibilityClick,
                isFilterApplied = isCategoriesFiltered || isWalletsFiltered,
                onFilterClick = { onShowFilterSheet(true) }
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToAddScreen(TransactionType.EXPENSE) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_create),
                    contentDescription = stringResource(R.string.create_transaction),
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    ) {
        Column(
            modifier = modifier.padding(it)
        ) {
            TransactionsDateFilterSection(
                filter = state.filter,
                currentLocalDateTime = state.currentLocalDateTime,
                startDateMillis = state.startDateRange,
                endDateMillis = state.endDateRange,
                onLocalDateTimeChange = onLocalDateTimeChange,
                onDateChange = onDateRangeChange
            )

            if (state.itemsByDate.isNotEmpty()) {
                val dates = state.itemsByDate.keys.toList()
                val items = state.itemsByDate.values.toList()

                TransactionsList(
                    dates = dates,
                    items = items,
                    overviewIncome = state.overviewIncome,
                    overviewExpense = state.overviewExpense,
                    scheduledIncome = state.scheduledIncome,
                    scheduledExpense = state.scheduledExpense,
                    onItemClick = onTransactionItemClick,
                    onTransferItemClick = onTransferItemClick,
                    onScheduledItemClick = onScheduledItemClick
                )
            } else {
                if (state.isLoading) {
                    TransactionsLoading()
                } else {
                    EmptyDataList(
                        painter = painterResource(id = R.drawable.ic_empty_transactions),
                        description = stringResource(id = R.string.no_transactions)
                    )
                }
            }

            AnimatedVisibility(state.showFilterSheet) {
                ModalBottomSheet(
                    onDismissRequest = { hideFilterSheet() },
                    sheetState = filterSheetState
                ) {
                    TransactionsFilterSheet(
                        filter = state.filter,
                        categories = state.categories,
                        isCategoriesFiltered = isCategoriesFiltered,
                        isWalletsFiltered = isWalletsFiltered,
                        wallets = state.wallets,
                        selectedCategories = state.selectedCategories,
                        selectedWallets = state.selectedWallets,
                        startDateMillis = state.startDateRange,
                        endDateMillis = state.endDateRange,
                        onApply = { filter, startDate, endDate, categories, wallets ->
                            onFilterChanged(filter)
                            if (filter == TransactionDateFilter.CUSTOM) {
                                onDateRangeChange(startDate, endDate)
                            }
                            onFilterCategories(categories)
                            onFilterWallets(wallets)
                            onApplyFilter()
                            hideFilterSheet()
                        },
                        onClose = { hideFilterSheet() }
                    )
                }
            }
        }
    }
}