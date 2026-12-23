package dev.muffar.moneyfikasi.recurring.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.InvalidRecurringTransactionException
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.recurring.add_edit.component.AddEditRecurringSheetType
import dev.muffar.moneyfikasi.utils.clearThousandFormat
import dev.muffar.moneyfikasi.utils.formatThousand
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddEditRecurringTransactionViewModel @Inject constructor(
    private val recurringTransactionUseCases: RecurringTransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditRecurringTransactionState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var allCategories: List<Category> = emptyList()

    init {
        initState()
        loadCategories()
        loadWallets()
    }

    fun onEvent(event: AddEditRecurringTransactionEvent) {
        when (event) {
            is AddEditRecurringTransactionEvent.OnTypeChange -> onTypeChange(event.type)
            is AddEditRecurringTransactionEvent.OnNameChange -> onNameChange(event.name)
            is AddEditRecurringTransactionEvent.OnAmountChange -> onAmountChange(event.amount)
            is AddEditRecurringTransactionEvent.OnCategorySelect -> onCategorySelect(event.category)
            is AddEditRecurringTransactionEvent.OnWalletSelect -> onWalletSelect(event.wallet)
            is AddEditRecurringTransactionEvent.OnDateSelect -> onDateSelect(event.date)
            is AddEditRecurringTransactionEvent.OnHasEndChange -> onHasEndChange(event.hasEnd)
            is AddEditRecurringTransactionEvent.OnTotalPaymentsChange ->
                onTotalPaymentsChange(event.totalPayments)
            is AddEditRecurringTransactionEvent.OnNoteChange -> onNoteChange(event.note)
            is AddEditRecurringTransactionEvent.OnBottomSheetChange -> onBottomSheetChange(event.type)
            is AddEditRecurringTransactionEvent.OnShowAlert -> onShowAlert(event.showAlert)
            is AddEditRecurringTransactionEvent.OnSubmit -> onSubmit()
            is AddEditRecurringTransactionEvent.OnToggleActive -> onToggleActive()
            is AddEditRecurringTransactionEvent.OnDelete -> onDelete()
        }
    }

    private fun initState() {
        handle.get<String?>(Screen.AddEditRecurringTransaction.RECURRING_ID)?.let { id ->
            if (id.isEmpty()) return
            viewModelScope.launch {
                recurringTransactionUseCases.getRecurringTransactionById(UUID.fromString(id))?.let {
                    _state.update { state ->
                        state.copy(
                            id = it.id,
                            type = it.type,
                            name = it.name,
                            amount = it.amount.toLong().formatThousand(),
                            category = it.category,
                            wallet = it.wallet,
                            nextDate = it.nextDate,
                            dayOfMonth = it.dayOfMonth,
                            hasEnd = it.totalPayments != null,
                            totalPayments = it.totalPayments?.toString() ?: "",
                            paidCount = it.paidCount,
                            isActive = it.isActive,
                            note = it.note ?: "",
                        )
                    }
                    updateCategories()
                }
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryUseCases.getAllCategories().collect { categories ->
                allCategories = categories
                updateCategories()
            }
        }
    }

    private fun updateCategories() {
        _state.update { state ->
            state.copy(
                categories = allCategories
                    .filter { it.type.name == state.type.name }
                    .filter { it.isActive }
            )
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            walletUseCases.getAllWallets().collect { wallets ->
                val activeWallets = wallets.filter { it.isActive }
                _state.update { it.copy(wallets = activeWallets) }
            }
        }
    }

    private fun onTypeChange(type: TransactionType) {
        _state.update { state ->
            val category = state.category
            state.copy(
                type = type,
                category = if (category.type.name == type.name) {
                    category
                } else {
                    AddEditRecurringTransactionState().category
                }
            )
        }
        updateCategories()
    }

    private fun onNameChange(name: String) {
        if (name.length > 100) return
        _state.update { it.copy(name = name) }
    }

    private fun onAmountChange(amount: String) {
        if (amount.length > 17) return
        _state.update { it.copy(amount = amount) }
    }

    private fun onCategorySelect(category: Category) {
        _state.update { it.copy(category = category) }
    }

    private fun onWalletSelect(wallet: Wallet) {
        _state.update { it.copy(wallet = wallet) }
    }

    private fun onDateSelect(millis: Long) {
        // The picker returns 0 when nothing is selected.
        if (millis == 0L) return
        val date = millis.toPickerDate()
        _state.update { it.copy(nextDate = date, dayOfMonth = date.dayOfMonth) }
    }

    private fun onHasEndChange(hasEnd: Boolean) {
        _state.update { it.copy(hasEnd = hasEnd) }
    }

    private fun onTotalPaymentsChange(totalPayments: String) {
        val digits = totalPayments.filter { it.isDigit() }
        if (digits.length > 4) return
        _state.update { it.copy(totalPayments = digits) }
    }

    private fun onNoteChange(note: String) {
        if (note.length > 255) return
        _state.update { it.copy(note = note) }
    }

    private fun onBottomSheetChange(type: AddEditRecurringSheetType?) {
        _state.update { it.copy(bottomSheetType = type) }
    }

    private fun onShowAlert(showAlert: Boolean) {
        _state.update { it.copy(showAlert = showAlert) }
    }

    private fun onSubmit() {
        viewModelScope.launch {
            try {
                recurringTransactionUseCases.saveRecurringTransaction(createRecurringTransaction())
                // A payment due today shows up straight away.
                recurringTransactionUseCases.addDueRecurringTransactions(LocalDate.now())
                _eventFlow.emit(UiEvent.Saved)
            } catch (e: InvalidRecurringTransactionException) {
                _eventFlow.emit(UiEvent.ShowMessage(e.message))
            }
        }
    }

    private fun createRecurringTransaction(): RecurringTransaction {
        val current = state.value
        return RecurringTransaction(
            id = current.id ?: UUID.randomUUID(),
            name = current.name,
            type = current.type,
            amount = current.amount.clearThousandFormat().toDoubleOrNull() ?: 0.0,
            wallet = current.wallet,
            category = current.category,
            dayOfMonth = current.dayOfMonth,
            nextDate = current.nextDate,
            // An empty number counts as 0, so the domain rejects it instead of the payment
            // silently never ending.
            totalPayments = if (current.hasEnd) current.totalPayments.toIntOrNull() ?: 0 else null,
            paidCount = current.paidCount,
            isActive = current.isActive,
            note = current.note.ifBlank { null },
        )
    }

    private fun onToggleActive() {
        val id = state.value.id ?: return
        val isActive = !state.value.isActive
        viewModelScope.launch {
            recurringTransactionUseCases.setRecurringTransactionActive(id, isActive, LocalDate.now())
            if (isActive) {
                recurringTransactionUseCases.addDueRecurringTransactions(LocalDate.now())
            }
            _eventFlow.emit(UiEvent.Saved)
        }
    }

    private fun onDelete() {
        val id = state.value.id ?: return
        viewModelScope.launch {
            try {
                recurringTransactionUseCases.deleteRecurringTransaction(id)
                _eventFlow.emit(UiEvent.Deleted)
            } catch (e: Exception) {
                _eventFlow.emit(UiEvent.ShowMessage(e.message ?: "Error deleting recurring transaction"))
            }
        }
    }

    sealed class UiEvent {
        data class ShowMessage(val message: String) : UiEvent()
        data object Saved : UiEvent()
        data object Deleted : UiEvent()
    }
}
