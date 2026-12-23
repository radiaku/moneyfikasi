package dev.muffar.moneyfikasi.recurring.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.model.RecurringTransaction
import dev.muffar.moneyfikasi.domain.usecase.recurring.RecurringTransactionUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecurringTransactionsViewModel @Inject constructor(
    private val recurringTransactionUseCases: RecurringTransactionUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(RecurringTransactionsState())
    val state = _state.asStateFlow()

    init {
        loadRecurringTransactions()
    }

    private fun loadRecurringTransactions() {
        viewModelScope.launch {
            recurringTransactionUseCases.getRecurringTransactions()
                .collectLatest {
                    _state.update { state ->
                        state.copy(recurringTransactions = it.sortedForList())
                    }
                }
        }
    }

    /** Active and unfinished first, by next date; then paused; then finished. */
    private fun List<RecurringTransaction>.sortedForList(): List<RecurringTransaction> {
        return sortedWith(
            compareBy<RecurringTransaction> {
                when {
                    it.isFinished -> 2
                    !it.isActive -> 1
                    else -> 0
                }
            }.thenBy { it.nextDate }
        )
    }
}
