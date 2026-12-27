package dev.muffar.moneyfikasi.transaction.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.DatePickerSheet
import dev.muffar.moneyfikasi.common_ui.component.DateRangeSheet
import dev.muffar.moneyfikasi.common_ui.component.EmptyDataList
import dev.muffar.moneyfikasi.common_ui.component.ToDateSelectable
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.common_ui.component.toPickerMillis
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.list.component.RecordScheduledPaymentSheetContent
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsDateFilterSection
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsFilterSheet
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsList
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsLoading
import dev.muffar.moneyfikasi.transaction.list.component.TransactionsTopBar
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    modifier: Modifier = Modifier,
    state: TransactionsState,
    onTransactionItemClick: (UUID) -> Unit,
    onTransferItemClick: (UUID) -> Unit,
    onDebtItemClick: (UUID) -> Unit,
    onScheduledItemClick: (UUID) -> Unit,
    onScheduledItemLongClick: (ScheduledPayment) -> Unit,
    onScheduledMenuDismiss: () -> Unit,
    onRecordScheduledClick: (ScheduledPayment) -> Unit,
    onDismissRecordScheduled: () -> Unit,
    onShowRecordingDatePicker: () -> Unit,
    onDismissRecordingDatePicker: () -> Unit,
    onRecordingDateSelect: (LocalDate) -> Unit,
    onConfirmRecordScheduled: () -> Unit,
    onFilterChanged: (TransactionDateFilter) -> Unit,
    onLocalDateTimeChange: (LocalDateTime) -> Unit,
    onDateRangeChange: (Long, Long) -> Unit,
    onOrderChange: (TransactionOrder) -> Unit,
    onVisibilityClick: () -> Unit,
    onShowFilterSheet: (Boolean) -> Unit,
    onFilterCategories: (Set<Category>) -> Unit,
    onFilterWallets: (Set<Wallet>) -> Unit,
    onApplyFilter: () -> Unit,
) {
    val filterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recordSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recordDateSelectable = remember { ToDateSelectable(LocalDate.now()) }
    val isCategoriesFiltered = state.isCategoriesFiltered
    val isWalletsFiltered = state.wallets.size != state.selectedWallets.size
    var showDateRangeSheet by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val hideFilterSheet = {
        onShowFilterSheet(false)
        scope.launch { filterSheetState.hide() }
    }

    Scaffold(
        topBar = {
            TransactionsTopBar(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp),
                totalBalance = state.totalBalance,
                isBalanceVisible = state.isBalanceVisible,
                onVisibilityClick = onVisibilityClick,
                isFilterApplied = isCategoriesFiltered || isWalletsFiltered,
                onFilterClick = { onShowFilterSheet(true) }
            )
        },
        contentWindowInsets = WindowInsets(0.dp)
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
                onDateChange = onDateRangeChange,
                onPeriodSelect = { period ->
                    if (period == TransactionDateFilter.CUSTOM) {
                        showDateRangeSheet = true
                    } else {
                        onFilterChanged(period)
                    }
                }
            )

            if (state.sections.isNotEmpty()) {
                TransactionsList(
                    sections = state.sections,
                    order = state.order,
                    overviewIncome = state.overviewIncome,
                    overviewExpense = state.overviewExpense,
                    scheduledIncome = state.scheduledIncome,
                    scheduledExpense = state.scheduledExpense,
                    scheduledMenuPayment = state.scheduledMenuPayment,
                    onOrderChange = onOrderChange,
                    onItemClick = onTransactionItemClick,
                    onTransferItemClick = onTransferItemClick,
                    onDebtItemClick = onDebtItemClick,
                    onScheduledItemClick = onScheduledItemClick,
                    onScheduledItemLongClick = onScheduledItemLongClick,
                    onScheduledMenuDismiss = onScheduledMenuDismiss,
                    onRecordScheduledClick = onRecordScheduledClick,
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

            if (showDateRangeSheet) {
                val isCustom = state.filter == TransactionDateFilter.CUSTOM
                ModalBottomSheet(
                    onDismissRequest = { showDateRangeSheet = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ) {
                    DateRangeSheet(
                        startDateMillis = state.startDateRange.takeIf { isCustom },
                        endDateMillis = state.endDateRange.takeIf { isCustom },
                        onDateChange = { start, end ->
                            onFilterChanged(TransactionDateFilter.CUSTOM)
                            onDateRangeChange(start, end)
                        },
                        onClose = { showDateRangeSheet = false }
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

            state.recordingScheduledPayment?.let { payment ->
                ModalBottomSheet(
                    onDismissRequest = {
                        if (state.showRecordingDatePicker) {
                            onDismissRecordingDatePicker()
                        } else {
                            onDismissRecordScheduled()
                        }
                    },
                    sheetState = recordSheetState
                ) {
                    if (state.showRecordingDatePicker) {
                        DatePickerSheet(
                            currentDate = state.recordingDate.toPickerMillis(),
                            selectableDates = recordDateSelectable,
                            onDateSelect = { onRecordingDateSelect(it.toPickerDate()) }
                        )
                    } else {
                        RecordScheduledPaymentSheetContent(
                            payment = payment,
                            date = state.recordingDate,
                            onDateClick = onShowRecordingDatePicker,
                            onDismiss = onDismissRecordScheduled,
                            onConfirm = onConfirmRecordScheduled
                        )
                    }
                }
            }
        }
    }
}