package dev.muffar.moneyfikasi.statistic.spending

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.spending.SpendingUseCases
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.threeten.bp.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SpendingPatternsViewModel @Inject constructor(
    spendingUseCases: SpendingUseCases,
) : ViewModel() {

    private val today = LocalDate.now()
    private val leftOut = MutableStateFlow(emptySet<UUID>())

    val state: StateFlow<SpendingPatternsState> =
        combine(spendingUseCases.getSpendingHistory(today), leftOut) { history, leftOut ->
            SpendingPatternsState(
                patterns = history.patterns(today, leftOut),
                categories = history.categories,
                leftOut = leftOut
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.Eagerly, SpendingPatternsState())

    fun onEvent(event: SpendingPatternsEvent) {
        when (event) {
            is SpendingPatternsEvent.OnCategoryToggle -> toggle(event.category.id)
        }
    }

    private fun toggle(id: UUID) {
        leftOut.update { if (id in it) it - id else it + id }
    }
}
