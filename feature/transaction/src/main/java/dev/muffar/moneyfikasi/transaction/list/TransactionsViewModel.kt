package dev.muffar.moneyfikasi.transaction.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.debt.DebtMovement
import dev.muffar.moneyfikasi.domain.debt.DebtUseCases
import dev.muffar.moneyfikasi.domain.preferences.PreferencesUseCases
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.transfer.TransferUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.utils.toLastDay
import dev.muffar.moneyfikasi.utils.toLocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionUseCases: TransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val preferenceUseCases: PreferencesUseCases,
    private val recurringUseCases: RecurringTransactionUseCases,
    private val transferUseCases: TransferUseCases,
    private val debtUseCases: DebtUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(TransactionsState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadTransactions()
        loadCategories()
        loadWallets()
        loadPreferences()
    }

    fun onEvent(event: TransactionsEvent) {
        when (event) {
            is TransactionsEvent.OnFilterChanged -> onFilterChanged(event.filter)
            is TransactionsEvent.OnLocalDateTimeChange -> onLocalDateTimeChange(event.localDateTime)
            is TransactionsEvent.OnDateRangeChanged -> onDateRangeChanged(event.start, event.end)
            is TransactionsEvent.OnShowFilterSheet -> onShowFilterSheet(event.show)
            is TransactionsEvent.OnFilterCategories -> onFilterCategories(event.categories)
            is TransactionsEvent.OnFilterWallets -> onFilterWallets(event.wallets)
            is TransactionsEvent.OnOrderChange -> onOrderChange(event.order)
            is TransactionsEvent.OnVisibilityClicked -> onVisibilityClicked()
            is TransactionsEvent.OnApplyFilter -> reloadTransactions()
            is TransactionsEvent.OnScheduledLongPress -> _state.update {
                it.copy(scheduledMenuPayment = event.payment)
            }
            is TransactionsEvent.OnDismissScheduledMenu -> _state.update {
                it.copy(scheduledMenuPayment = null)
            }
            is TransactionsEvent.OnRecordScheduledNow -> onRecordScheduledNow(event.payment)
            is TransactionsEvent.OnDismissRecordScheduled -> dismissRecordScheduled()
            is TransactionsEvent.OnShowRecordingDatePicker -> _state.update {
                it.copy(showRecordingDatePicker = true)
            }
            is TransactionsEvent.OnDismissRecordingDatePicker -> _state.update {
                it.copy(showRecordingDatePicker = false)
            }
            is TransactionsEvent.OnRecordingDateSelect -> onRecordingDateSelect(event.date)
            is TransactionsEvent.OnConfirmRecordScheduled -> onConfirmRecordScheduled()
        }
    }

    private fun loadTransactions() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val current = _state.value
            val categories = current.selectedCategories.toSet()
            val wallets = current.selectedWallets.toSet()
            combine(
                transactionUseCases.getAllTransactions(
                    current.startDateRange,
                    current.endDateRange,
                    categories,
                    wallets
                ),
                recurringUseCases.getScheduledPayments(
                    current.startDateRange.toLocalDate(),
                    current.endDateRange.toLastDay(),
                    LocalDate.now(),
                    categories,
                    wallets
                ),
                loadTransfers(current),
                loadDebtMovements(current)
            ) { transactions, scheduled, transfers, debtMovements ->
                Triple(
                    transactions,
                    scheduled,
                    listItems(transactions, transfers, debtMovements, scheduled)
                )
            }
                .onStart { _state.update { it.copy(isLoading = true) } }
                .collectLatest { (transactions, scheduled, items) ->
                    val recordedIncome = transactions.filter { it.type == TransactionType.INCOME }
                        .sumOf { it.amount }
                    val recordedExpense = transactions.filter { it.type == TransactionType.EXPENSE }
                        .sumOf { it.amount }
                    val scheduledIncome = scheduled
                        .filter { it.recurring.type == TransactionType.INCOME }
                        .sumOf { it.recurring.amount }
                    val scheduledExpense = scheduled
                        .filter { it.recurring.type == TransactionType.EXPENSE }
                        .sumOf { it.recurring.amount }
                    val overviewIncome = recordedIncome + scheduledIncome
                    val overviewExpense = recordedExpense + scheduledExpense
                    _state.update { state ->
                        state.copy(
                            transactions = transactions,
                            scheduledPayments = scheduled,
                            items = items,
                            sections = items.inOrder(state.order),
                            isLoading = false,
                            overviewIncome = overviewIncome,
                            overviewExpense = overviewExpense,
                            scheduledIncome = scheduledIncome,
                            scheduledExpense = scheduledExpense,
                            overviewTotal = overviewIncome - overviewExpense
                        )
                    }
                }
        }
    }

    /** A transfer has no category, so filtering by category hides them all. */
    private fun loadTransfers(state: TransactionsState): Flow<List<Transfer>> {
        if (state.isCategoriesFiltered) return flowOf(emptyList())
        return transferUseCases.getTransfers(
            state.startDateRange,
            state.endDateRange,
            state.selectedWallets
        )
    }

    /** Hidden by a category filter, for the same reason. */
    private fun loadDebtMovements(state: TransactionsState): Flow<List<DebtMovement>> {
        if (state.isCategoriesFiltered) return flowOf(emptyList())
        return debtUseCases.getDebtMovements(
            state.startDateRange.toLocalDate(),
            state.endDateRange.toLocalDate(),
            state.selectedWallets
        )
    }

    /** A transfer goes before its fee, which has the same time. */
    private fun listItems(
        transactions: List<Transaction>,
        transfers: List<Transfer>,
        debtMovements: List<DebtMovement>,
        scheduled: List<ScheduledPayment>,
    ): List<TransactionListItem> =
        transfers.map { TransactionListItem.Transferred(it) } +
            debtMovements.map { TransactionListItem.DebtMoved(it) } +
            transactions.map { TransactionListItem.Recorded(it) } +
            scheduled.map { TransactionListItem.Scheduled(it) }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryUseCases.getAllCategories()
                .collectLatest { categories ->
                    _state.update { state ->
                        state.copy(
                            categories = categories,
                            selectedCategories = keepSelection(
                                selected = state.selectedCategories,
                                old = state.categories,
                                new = categories,
                                id = { it.id }
                            )
                        )
                    }
                    loadTransactions()
                }
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            walletUseCases.getAllWallets()
                .collectLatest { wallets ->
                    _state.update { state ->
                        state.copy(
                            wallets = wallets,
                            selectedWallets = keepSelection(
                                selected = state.selectedWallets,
                                old = state.wallets,
                                new = wallets,
                                id = { it.id }
                            ),
                            totalBalance = wallets.sumOf { it.balance }
                        )
                    }
                    loadTransactions()
                }
        }
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            preferenceUseCases.isBalanceVisible()
                .collectLatest { isVisible ->
                    _state.update { state ->
                        state.copy(
                            isBalanceVisible = isVisible
                        )
                    }
                }
        }
    }

    private fun onFilterChanged(filter: TransactionDateFilter) {
        _state.update { it.copy(filter = filter) }
    }

    private fun onLocalDateTimeChange(localDateTime: LocalDateTime) {
        _state.update { it.copy(currentLocalDateTime = localDateTime) }
    }

    private fun onDateRangeChanged(start: Long, end: Long) {
        _state.update { it.copy(startDateRange = start, endDateRange = end) }
        loadTransactions()
    }

    private fun onShowFilterSheet(show: Boolean) {
        _state.update { it.copy(showFilterSheet = show) }
    }

    private fun onFilterCategories(categories: Set<Category>) {
        _state.update { it.copy(selectedCategories = categories) }
    }

    private fun onFilterWallets(wallets: Set<Wallet>) {
        _state.update { it.copy(selectedWallets = wallets) }
    }

    private fun onOrderChange(order: TransactionOrder) {
        _state.update { it.copy(order = order, sections = it.items.inOrder(order)) }
    }

    private fun onVisibilityClicked() {
        viewModelScope.launch {
            preferenceUseCases.setBalanceVisibility(!_state.value.isBalanceVisible)
        }
    }

    private fun reloadTransactions() {
        loadTransactions()
    }

    private fun onRecordScheduledNow(payment: ScheduledPayment) {
        _state.update {
            it.copy(
                scheduledMenuPayment = null,
                recordingScheduledPayment = payment,
                recordingDate = LocalDate.now(),
                showRecordingDatePicker = false,
            )
        }
    }

    private fun onRecordingDateSelect(date: LocalDate) {
        _state.update {
            if (date.isAfter(LocalDate.now())) {
                it.copy(showRecordingDatePicker = false)
            } else {
                it.copy(recordingDate = date, showRecordingDatePicker = false)
            }
        }
    }

    private fun dismissRecordScheduled() {
        _state.update {
            it.copy(recordingScheduledPayment = null, showRecordingDatePicker = false)
        }
    }

    /** The use case closes the dialog first; a stale schedule just writes nothing, not twice. */
    private fun onConfirmRecordScheduled() {
        val current = _state.value
        val payment = current.recordingScheduledPayment ?: return
        val date = current.recordingDate
        dismissRecordScheduled()
        viewModelScope.launch {
            recurringUseCases.recordScheduledPayment(payment, date, LocalDate.now())
        }
    }
}