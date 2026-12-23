package dev.muffar.moneyfikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.appearance.AppearanceUseCases
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import java.util.UUID
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class RootViewModel @Inject constructor(
    appearanceUseCases: AppearanceUseCases,
    private val recurringTransactionUseCases: RecurringTransactionUseCases,
) : ViewModel() {

    /** Null until the saved setting has been read. */
    val themeMode: StateFlow<ThemeMode?> = appearanceUseCases.getThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _billToOpen = MutableStateFlow<UUID?>(null)
    val billToOpen = _billToOpen.asStateFlow()

    /** Only when it still exists: the form would show a deleted item as a new, empty one. */
    fun openBill(recurringId: UUID) {
        viewModelScope.launch {
            _billToOpen.value =
                recurringTransactionUseCases.getRecurringTransactionById(recurringId)?.id
        }
    }

    fun onBillOpened() {
        _billToOpen.value = null
    }
}
