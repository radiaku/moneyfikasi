package dev.muffar.moneyfikasi.transaction.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.InvalidRecurringTransactionException
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionUseCases
import dev.muffar.moneyfikasi.domain.transaction.InvalidTransactionException
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.transaction.TransactionUseCases
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionSheetType
import dev.muffar.moneyfikasi.utils.clearThousandFormat
import dev.muffar.moneyfikasi.utils.formatThousand
import dev.muffar.moneyfikasi.utils.toFormattedDateTime
import dev.muffar.moneyfikasi.utils.toMilliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val transactionUseCases: TransactionUseCases,
    private val recurringUseCases: RecurringTransactionUseCases,
    private val categoryUseCases: CategoryUseCases,
    private val walletUseCases: WalletUseCases,
    private val handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditTransactionState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var oldAmount = 0.0
    private var oldWallet: Wallet? = null
    private val isEditRoute = !handle.get<String>(Screen.AddEditTransaction.TRANSACTION_ID).isNullOrEmpty()
    private var categoriesJob: Job? = null
    private var walletsJob: Job? = null

    init {
        initState()
        loadCategories()
        loadWallets()
    }

    fun onEvent(event: AddEditTransactionEvent) {
        when (event) {
            is AddEditTransactionEvent.OnTypeChange -> onTypeChange(event.type)
            is AddEditTransactionEvent.OnRecurringChange -> onRecurringChange(event.isRecurring)
            is AddEditTransactionEvent.OnNameChange -> onNameChange(event.name)
            is AddEditTransactionEvent.OnHasEndChange -> onHasEndChange(event.hasEnd)
            is AddEditTransactionEvent.OnTotalPaymentsChange ->
                onTotalPaymentsChange(event.totalPayments)
            is AddEditTransactionEvent.OnFirstPaymentDateSelect ->
                onFirstPaymentDateSelect(event.millis)
            is AddEditTransactionEvent.OnAmountChange -> onAmountChange(event.amount)
            is AddEditTransactionEvent.OnCategorySelect -> onCategorySelect(event.category)
            is AddEditTransactionEvent.OnWalletSelect -> onWalletSelect(event.wallet)
            is AddEditTransactionEvent.OnDateSelect -> onDateSelect(event.date)
            is AddEditTransactionEvent.OnTimeSelect -> onTimeSelect(event.hour, event.minute)
            is AddEditTransactionEvent.OnNoteChange -> onNoteChange(event.note)
            is AddEditTransactionEvent.OnCreateClicked -> onCreateClicked()
            is AddEditTransactionEvent.OnBottomSheetChange -> onBottomSheetChange(event.type)
        }
    }

    private fun initState() {
        val routeType = handle.get<String>(Screen.AddEditTransaction.TYPE)
            ?.let { TransactionType.fromString(it) }
            ?: TransactionType.EXPENSE
        val repeat = handle.get<String>(Screen.AddEditTransaction.REPEAT) == "true"
        _state.update { it.copy(type = routeType, isRecurring = !isEditRoute && repeat) }

        handle.get<String>(Screen.AddEditTransaction.TRANSACTION_ID)?.let { id ->
            if (id.isEmpty()) return
            val transactionId = UUID.fromString(id)
            viewModelScope.launch {
                transactionUseCases.getTransactionById(transactionId)?.let { transaction ->
                    oldAmount = transaction.amount
                    oldWallet = transaction.wallet

                    _state.update { state ->
                        val date = transaction.date.toMilliseconds()

                        with(transaction) {
                            state.copy(
                                id = transactionId,
                                type = type,
                                amount = amount.toLong().formatThousand(),
                                category = category,
                                wallet = wallet,
                                note = note ?: "",
                                date = date,
                                hour = date.toFormattedDateTime("H").toInt(),
                                minute = date.toFormattedDateTime("mm").toInt()
                            )
                        }
                    }
                    // The loaded type is the one that counts for the category list.
                    loadCategories()
                }
            }
        }
    }

    private fun onTypeChange(type: TransactionType) {
        // The wallet balance math on save assumes the type of an existing transaction is fixed.
        if (isEditRoute) return
        _state.update {
            it.copy(
                type = type,
                category = if (it.category.type.name == type.name) {
                    it.category
                } else {
                    AddEditTransactionState().category
                }
            )
        }
        loadCategories()
    }

    private fun loadCategories() {
        categoriesJob?.cancel()
        categoriesJob = viewModelScope.launch {
            categoryUseCases.getAllCategories().collectLatest { categories ->
                val filteredCategories =
                    categories.filter { it.type.name == state.value.type.name }
                        .filter { it.isActive }
                _state.update { it.copy(categories = filteredCategories) }
            }
        }
    }

    private fun loadWallets() {
        walletsJob?.cancel()
        walletsJob = viewModelScope.launch {
            walletUseCases.getAllWallets().collectLatest { wallets ->
                val activeWallets = wallets.filter { it.isActive }
                _state.update { it.copy(wallets = activeWallets) }
            }
        }
    }

    private fun onRecurringChange(isRecurring: Boolean) {
        if (isEditRoute) return
        _state.update { it.copy(isRecurring = isRecurring) }
    }

    private fun onNameChange(name: String) {
        if (name.length > 100) return
        _state.update { it.copy(name = name) }
    }

    private fun onHasEndChange(hasEnd: Boolean) {
        _state.update { it.copy(hasEnd = hasEnd) }
    }

    private fun onTotalPaymentsChange(totalPayments: String) {
        val digits = totalPayments.filter { it.isDigit() }
        if (digits.length > 4) return
        _state.update { it.copy(totalPayments = digits) }
    }

    private fun onFirstPaymentDateSelect(millis: Long) {
        // The picker returns 0 when nothing is selected.
        if (millis == 0L) return
        _state.update { it.copy(firstPaymentDate = millis.toPickerDate()) }
    }

    private fun onAmountChange(amount: String) {
        if (amount.length > 17) return
        _state.update { it.copy(amount = amount) }
    }

    private fun onNoteChange(note: String) {
        if (note.length > 255) return
        _state.update { it.copy(note = note) }
    }

    private fun onCategorySelect(category: Category) {
        _state.update {
            it.copy(
                category = category,
                // Suggest the category as the name of a repeating item, never overwrite typing.
                name = if (it.name.isEmpty()) category.name else it.name
            )
        }
    }

    private fun onWalletSelect(wallet: Wallet) {
        _state.update {
            it.copy(wallet = wallet)
        }
    }

    private fun onDateSelect(date: Long) {
        _state.update { it.copy(date = date) }
    }

    private fun onTimeSelect(hour: Int, minute: Int) {
        _state.update { it.copy(hour = hour, minute = minute) }
    }

    private fun onCreateClicked() {
        viewModelScope.launch {
            try {
                if (state.value.isRecurring) {
                    recurringUseCases.saveRecurringTransaction(createRecurringTransaction())
                    // A payment due today shows up straight away.
                    recurringUseCases.addDueRecurringTransactions(LocalDate.now())
                    _eventFlow.emit(UiEvent.SaveTransaction)
                    return@launch
                }
                val transaction = createTransactionData()
                if (isEdit()) {
                    if (oldWallet?.id == state.value.wallet.id) {
                        transactionUseCases.saveTransaction(transaction, updatedOldWalletBalance())
                    } else {
                        val oldWallet = restoredOldWalletBalance()
                        val newWallet = updatedNewWalletBalance()
                        transactionUseCases.saveTransaction(transaction, oldWallet!!, newWallet)
                    }
                } else {
                    transactionUseCases.saveTransaction(transaction, updatedWalletBalance())
                }
                _eventFlow.emit(UiEvent.SaveTransaction)
            } catch (e: InvalidTransactionException) {
                _eventFlow.emit(UiEvent.ShowMessage(e.message))
            } catch (e: InvalidRecurringTransactionException) {
                _eventFlow.emit(UiEvent.ShowMessage(e.message))
            }
        }
    }

    private fun onBottomSheetChange(type: AddEditTransactionSheetType?) {
        _state.update { it.copy(bottomSheetType = type) }
    }

    private fun getFormattedDate(): LocalDateTime {
        return LocalDateTime
            .ofInstant(Instant.ofEpochMilli(state.value.date), ZoneId.systemDefault())
            .withHour(state.value.hour)
            .withMinute(state.value.minute)
    }

    private fun createTransactionData(): Transaction {
        return Transaction(
            id = state.value.id ?: UUID.randomUUID(),
            amount = state.value.amount.clearThousandFormat().toDouble(),
            note = state.value.note.trim(),
            type = state.value.type,
            category = state.value.category,
            wallet = state.value.wallet,
            date = getFormattedDate(),
        )
    }

    private fun createRecurringTransaction(): RecurringTransaction {
        val current = state.value
        return RecurringTransaction(
            id = UUID.randomUUID(),
            name = current.name,
            type = current.type,
            amount = current.amount.clearThousandFormat().toDoubleOrNull() ?: 0.0,
            wallet = current.wallet,
            category = current.category,
            dayOfMonth = current.firstPaymentDate.dayOfMonth,
            nextDate = current.firstPaymentDate,
            // An empty number counts as 0, so the domain rejects it instead of the payment
            // silently never ending.
            totalPayments = if (current.hasEnd) current.totalPayments.toIntOrNull() ?: 0 else null,
            paidCount = 0,
            isActive = true,
            note = current.note.trim().ifBlank { null },
        )
    }

    private fun getFormattedAmount(): Double {
        return if (state.value.type == TransactionType.INCOME) {
            state.value.amount.clearThousandFormat().toDouble()
        } else {
            -state.value.amount.clearThousandFormat().toDouble()
        }
    }

    private fun getFormattedOldAmount(): Double {
        return if (state.value.type == TransactionType.INCOME) {
            oldAmount
        } else {
            -oldAmount
        }
    }

    private fun updatedWalletBalance(): Wallet {
        return state.value.wallet.copy(
            balance = state.value.wallet.balance + getFormattedAmount()
        )
    }

    private fun updatedOldWalletBalance(): Wallet {
        val differentAmount = getFormattedAmount() - getFormattedOldAmount()
        return state.value.wallet.copy(
            balance = state.value.wallet.balance + differentAmount
        )
    }

    private fun restoredOldWalletBalance(): Wallet? {
        return oldWallet?.let {
            it.copy(
                balance = it.balance - getFormattedOldAmount()
            )
        }
    }

    private fun updatedNewWalletBalance(): Wallet {
        return state.value.wallet.copy(
            balance = state.value.wallet.balance + getFormattedAmount()
        )
    }

    private fun isEdit() = state.value.id != null

    sealed class UiEvent {
        data class ShowMessage(val message: String) : UiEvent()
        data object SaveTransaction : UiEvent()
        data object DeleteTransaction : UiEvent()
    }
}