package dev.muffar.moneyfikasi.debt.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtUseCases
import dev.muffar.moneyfikasi.navigation.Screen
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DebtDetailViewModel @Inject constructor(
    private val debtUseCases: DebtUseCases,
    handle: SavedStateHandle,
) : ViewModel() {

    private val id = UUID.fromString(checkNotNull(handle.get<String>(Screen.DebtDetail.DEBT_ID)))

    /** Null until it is loaded, and again once it is deleted. */
    val debt: StateFlow<Debt?> =
        debtUseCases.getDebt(id).stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _deleted = MutableSharedFlow<Unit>()
    val deleted = _deleted.asSharedFlow()

    private var isDeleting = false

    fun onDelete() {
        if (isDeleting) return
        isDeleting = true
        viewModelScope.launch {
            debtUseCases.deleteDebt(id)
            _deleted.emit(Unit)
        }
    }
}
