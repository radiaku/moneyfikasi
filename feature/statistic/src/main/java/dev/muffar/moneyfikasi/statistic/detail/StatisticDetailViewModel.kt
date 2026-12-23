package dev.muffar.moneyfikasi.statistic.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.utils.toLastDay
import dev.muffar.moneyfikasi.utils.toLocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class StatisticDetailViewModel @Inject constructor(
    private val transactionUseCases: TransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val recurringUseCases: RecurringTransactionUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticDetailState())
    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    fun onEvent(event: StatisticDetailEvent) {
        when (event) {
            is StatisticDetailEvent.OnInitState -> initState(event.dateRange, event.categoryId)
        }
    }

    private fun initState(dateRange: Pair<Long, Long>, categoryId: UUID) {
        // Called again when coming back to this screen.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val category = categoryUseCases.getCategoryById(categoryId) ?: return@launch
            val wallets = walletUseCases.getAllWallets().first().toSet()
            combine(
                transactionUseCases.getAllTransactions(
                    startDateRange = dateRange.first,
                    endDateRange = dateRange.second,
                    categories = setOf(category),
                    wallets = wallets
                ),
                recurringUseCases.getScheduledPayments(
                    from = dateRange.first.toLocalDate(),
                    to = dateRange.second.toLastDay(),
                    today = LocalDate.now(),
                    categories = setOf(category),
                    wallets = wallets
                )
            ) { transactions, scheduled -> statisticDays(transactions, scheduled) }
                .collectLatest { days ->
                    _state.update { it.copy(days = days, type = category.type) }
                }
        }
    }
}