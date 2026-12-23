package dev.muffar.moneyfikasi.debt.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.debt.DebtUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebtsViewModel @Inject constructor(
    private val debtUseCases: DebtUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(DebtsState())
    val state = _state.asStateFlow()

    init {
        loadDebts()
    }

    private fun loadDebts() {
        viewModelScope.launch {
            debtUseCases.getDebts().collectLatest { debts ->
                _state.update { it.copy(debts = debts.sortedForList()) }
            }
        }
    }
}
