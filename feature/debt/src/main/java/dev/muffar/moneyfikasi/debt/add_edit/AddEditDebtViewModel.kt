package dev.muffar.moneyfikasi.debt.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.domain.debt.DebtUseCases
import dev.muffar.moneyfikasi.domain.debt.InvalidDebtException
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.utils.formatThousand
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalTime
import java.util.UUID
import javax.inject.Inject

/** Adds a debt, or edits the one whose id is in the route. */
@HiltViewModel
class AddEditDebtViewModel @Inject constructor(
    private val debtUseCases: DebtUseCases,
    private val walletUseCases: WalletUseCases,
    handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditDebtState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    // A second tap while saving, or before the screen has closed, must not add the debt twice.
    private var isSubmitted = false

    init {
        val id = handle.get<String>(Screen.AddEditDebt.DEBT_ID)
        if (!id.isNullOrEmpty()) loadDebt(UUID.fromString(id))
        loadWallets()
    }

    fun onEvent(event: AddEditDebtEvent) {
        when (event) {
            is AddEditDebtEvent.OnDirectionSelect ->
                _state.update { it.copy(direction = event.direction) }
            is AddEditDebtEvent.OnPersonChange -> onPersonChange(event.person)
            is AddEditDebtEvent.OnAmountChange -> onAmountChange(event.amount)
            is AddEditDebtEvent.OnChangesWalletChange ->
                _state.update { it.copy(changesWallet = event.changesWallet) }
            is AddEditDebtEvent.OnWalletSelect -> _state.update { it.copy(wallet = event.wallet) }
            is AddEditDebtEvent.OnDateSelect -> onDateSelect(event.pickerMillis)
            is AddEditDebtEvent.OnTimeSelect ->
                _state.update { it.copy(time = LocalTime.of(event.hour, event.minute)) }
            is AddEditDebtEvent.OnDueDateSelect -> onDueDateSelect(event.pickerMillis)
            is AddEditDebtEvent.OnDueDateRemove -> _state.update { it.copy(dueDate = null) }
            is AddEditDebtEvent.OnNoteChange -> onNoteChange(event.note)
            is AddEditDebtEvent.OnShowSheet -> _state.update { it.copy(sheet = event.sheet) }
            is AddEditDebtEvent.OnSave -> onSave()
        }
    }

    private fun loadDebt(id: UUID) {
        viewModelScope.launch {
            val debt = debtUseCases.getDebt(id).first() ?: return@launch
            _state.update {
                it.copy(
                    stored = debt,
                    direction = debt.direction,
                    person = debt.person,
                    amount = debt.amount.toLong().formatThousand(),
                    changesWallet = debt.wallet != null,
                    wallet = debt.wallet,
                    date = debt.date.toLocalDate(),
                    time = debt.date.toLocalTime(),
                    dueDate = debt.dueDate,
                    note = debt.note.orEmpty(),
                )
            }
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            walletUseCases.getAllWallets().collectLatest { wallets ->
                _state.update { state ->
                    state.copy(
                        wallets = wallets.filter { it.isActive },
                        // Keeps the balance preview right when a balance changes meanwhile.
                        wallet = wallets.find { it.id == state.wallet?.id } ?: state.wallet,
                    )
                }
            }
        }
    }

    private fun onPersonChange(person: String) {
        if (person.length > MAX_PERSON_LENGTH) return
        _state.update { it.copy(person = person) }
    }

    private fun onAmountChange(amount: String) {
        if (amount.length > MAX_AMOUNT_LENGTH) return
        _state.update { it.copy(amount = amount) }
    }

    private fun onNoteChange(note: String) {
        if (note.length > MAX_NOTE_LENGTH) return
        _state.update { it.copy(note = note) }
    }

    // The picker returns 0 when nothing is selected.
    private fun onDateSelect(pickerMillis: Long) {
        if (pickerMillis == 0L) return
        _state.update { it.copy(date = pickerMillis.toPickerDate()) }
    }

    private fun onDueDateSelect(pickerMillis: Long) {
        if (pickerMillis == 0L) return
        _state.update { it.copy(dueDate = pickerMillis.toPickerDate()) }
    }

    private fun onSave() {
        if (isSubmitted) return
        isSubmitted = true
        viewModelScope.launch {
            try {
                debtUseCases.saveDebt(state.value.toDraft())
                _eventFlow.emit(UiEvent.Done)
            } catch (e: InvalidDebtException) {
                isSubmitted = false
                _eventFlow.emit(UiEvent.ShowMessage(e.message))
            }
        }
    }

    sealed class UiEvent {
        data class ShowMessage(val message: String) : UiEvent()
        data object Done : UiEvent()
    }

    private companion object {
        const val MAX_PERSON_LENGTH = 50
        const val MAX_AMOUNT_LENGTH = 17
        const val MAX_NOTE_LENGTH = 255
    }
}
