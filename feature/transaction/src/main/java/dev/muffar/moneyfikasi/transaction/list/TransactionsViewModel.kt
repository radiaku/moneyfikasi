package dev.muffar.moneyfikasi.transaction.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.preferences.PreferencesUseCases
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.transfer.Transfer
import dev.muffar.moneyfikasi.domain.transfer.TransferUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.utils.format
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
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionUseCases: TransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val preferenceUseCases: PreferencesUseCases,
    private val recurringUseCases: RecurringTransactionUseCases,
    private val transferUseCases: TransferUseCases,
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
            is TransactionsEvent.OnVisibilityClicked -> onVisibilityClicked()
            is TransactionsEvent.OnApplyFilter -> reloadTransactions()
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
                    current.endDateRange.toLocalDate(),
                    LocalDate.now(),
                    categories,
                    wallets
                ),
                loadTransfers(current)
            ) { transactions, scheduled, transfers -> Triple(transactions, scheduled, transfers) }
                .onStart { _state.update { it.copy(isLoading = true) } }
                .collectLatest { (transactions, scheduled, transfers) ->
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
                            itemsByDate = groupByDate(transactions, transfers, scheduled),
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

    private fun Long.toLocalDate(): LocalDate =
        Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    /**
     * Newest day first. Within a day, what already happened comes first, newest on top, and then
     * the scheduled payments. A transfer comes before its fee, which has the same time.
     */
    private fun groupByDate(
        transactions: List<Transaction>,
        transfers: List<Transfer>,
        scheduled: List<ScheduledPayment>,
    ): Map<String, List<TransactionListItem>> {
        val items = transfers.map { TransactionListItem.Transferred(it) } +
            transactions.map { TransactionListItem.Recorded(it) } +
            scheduled.map { TransactionListItem.Scheduled(it) }
        val rowOrder = compareBy<TransactionListItem> { it is TransactionListItem.Scheduled }
            .thenByDescending { it.date }
        return items
            .groupBy { it.date.format("yyyy-MM-dd") }
            .toSortedMap(compareByDescending { it })
            .mapValues { (_, day) -> day.sortedWith(rowOrder) }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryUseCases.getAllCategories()
                .collectLatest { categories ->
                    _state.update {
                        it.copy(
                            categories = categories,
                            selectedCategories = categories.toSet()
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
                            selectedWallets = wallets.toSet(),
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

    private fun onVisibilityClicked() {
        viewModelScope.launch {
            preferenceUseCases.setBalanceVisibility(!_state.value.isBalanceVisible)
        }
    }

    private fun reloadTransactions() {
        loadTransactions()
    }
}