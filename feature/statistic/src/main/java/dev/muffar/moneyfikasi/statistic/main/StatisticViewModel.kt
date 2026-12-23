package dev.muffar.moneyfikasi.statistic.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.statistic.main.component.StatisticSheetType
import dev.muffar.moneyfikasi.utils.toLastDay
import dev.muffar.moneyfikasi.utils.toLocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class StatisticViewModel @Inject constructor(
    private val transactionUseCases: TransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val recurringUseCases: RecurringTransactionUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadOverviews()
        loadCategories()
        loadWallets()
    }

    fun onEvent(event: StatisticEvent) {
        when (event) {
            is StatisticEvent.OnLocalDateTimeChange -> onLocalDateTimeChange(event.localDateTime)
            is StatisticEvent.OnDateRangeChanged -> onDateRangeChange(event.start, event.end)
            is StatisticEvent.OnShowBottomSheet -> onShowBottomSheet(event.type)
            is StatisticEvent.OnFilterChanged -> onFilterChanged(event.filter)
        }
    }

    private fun loadOverviews() {
        // Stops listening for the earlier period, or its figures could replace the ones shown now.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val current = _state.value
            combine(
                transactionUseCases.getAllTransactions(
                    current.startDateRange,
                    current.endDateRange,
                    current.categories,
                    current.wallets
                ),
                recurringUseCases.getScheduledPayments(
                    current.startDateRange.toLocalDate(),
                    current.endDateRange.toLastDay(),
                    LocalDate.now(),
                    current.categories,
                    current.wallets
                )
            ) { transactions, scheduled ->
                categoryTotals(TransactionType.INCOME, transactions, scheduled) to
                    categoryTotals(TransactionType.EXPENSE, transactions, scheduled)
            }.collectLatest { (income, expense) ->
                _state.update { it.copy(income = income, expense = expense) }
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryUseCases.getAllCategories()
                .collectLatest { categories ->
                    _state.update {
                        it.copy(categories = categories.toSet())
                    }
                    loadOverviews()
                }
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            walletUseCases.getAllWallets()
                .collectLatest { wallets ->
                    _state.update { state ->
                        state.copy(wallets = wallets.toSet())
                    }
                    loadOverviews()
                }
        }
    }

    private fun onLocalDateTimeChange(localDateTime: LocalDateTime) {
        _state.update { it.copy(currentLocalDateTime = localDateTime) }
    }

    private fun onDateRangeChange(start: Long, end: Long) {
        _state.update { state ->
            state.copy(
                startDateRange = start,
                endDateRange = end
            )
        }
        loadOverviews()
    }

    private fun onShowBottomSheet(type: StatisticSheetType?) {
        _state.update {
            it.copy(sheetType = type)
        }
    }

    private fun onFilterChanged(filter: TransactionDateFilter) {
        _state.update {
            it.copy(filter = filter)
        }
        loadOverviews()
    }
}
