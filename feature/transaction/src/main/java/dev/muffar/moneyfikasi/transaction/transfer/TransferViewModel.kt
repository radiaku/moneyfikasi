package dev.muffar.moneyfikasi.transaction.transfer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.category.CategoryUseCases
import dev.muffar.moneyfikasi.domain.transfer.InvalidTransferException
import dev.muffar.moneyfikasi.domain.transfer.TransferUseCases
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.wallet.WalletUseCases
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.utils.formatThousand
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalTime
import java.util.UUID
import javax.inject.Inject

/** Adds a transfer, or edits the one whose id is in the route. */
@HiltViewModel
class TransferViewModel @Inject constructor(
    private val transferUseCases: TransferUseCases,
    private val walletUseCases: WalletUseCases,
    private val categoryUseCases: CategoryUseCases,
    handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(TransferState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    // A second tap while saving, or before the screen has closed, must not move the money twice.
    private var isSubmitted = false

    init {
        handle.get<String>(Screen.EditTransfer.TRANSFER_ID)?.let { loadTransfer(UUID.fromString(it)) }
        loadWallets()
        loadCategories()
    }

    fun onEvent(event: TransferEvent) {
        when (event) {
            is TransferEvent.OnAmountChange -> onAmountChange(event.amount)
            is TransferEvent.OnFromSelect -> onFromSelect(event.wallet)
            is TransferEvent.OnToSelect -> onToSelect(event.wallet)
            is TransferEvent.OnFeeChange -> onFeeChange(event.fee)
            is TransferEvent.OnFeeCategorySelect ->
                _state.update { it.copy(feeCategory = event.category) }
            is TransferEvent.OnNoteChange -> onNoteChange(event.note)
            is TransferEvent.OnDateSelect -> onDateSelect(event.pickerMillis)
            is TransferEvent.OnTimeSelect ->
                _state.update { it.copy(time = LocalTime.of(event.hour, event.minute)) }
            is TransferEvent.OnShowSheet -> _state.update { it.copy(sheet = event.sheet) }
            is TransferEvent.OnShowDeleteAlert ->
                _state.update { it.copy(showDeleteAlert = event.show) }
            is TransferEvent.OnSave -> submit { transferUseCases.saveTransfer(state.value.toDraft()) }
            is TransferEvent.OnDelete -> state.value.stored?.let { stored ->
                submit { transferUseCases.deleteTransfer(stored.id) }
            }
        }
    }

    private fun loadTransfer(id: UUID) {
        viewModelScope.launch {
            val transfer = transferUseCases.getTransferById(id) ?: return@launch
            _state.update {
                it.copy(
                    stored = transfer,
                    from = transfer.from,
                    to = transfer.to,
                    amount = transfer.amount.toLong().formatThousand(),
                    fee = (transfer.fee?.amount ?: 0.0).toLong().formatThousand(),
                    feeCategory = transfer.fee?.category,
                    date = transfer.date.toLocalDate(),
                    time = transfer.date.toLocalTime(),
                    note = transfer.note.orEmpty(),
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
                        from = wallets.current(state.from),
                        to = wallets.current(state.to),
                    )
                }
            }
        }
    }

    private fun List<Wallet>.current(wallet: Wallet?): Wallet? =
        find { it.id == wallet?.id } ?: wallet

    private fun loadCategories() {
        viewModelScope.launch {
            categoryUseCases.getAllCategories().collectLatest { categories ->
                val expense = categories.filter { it.isActive && it.type == CategoryType.EXPENSE }
                _state.update { it.copy(categories = expense) }
            }
        }
    }

    private fun onAmountChange(amount: String) {
        if (amount.length > MAX_AMOUNT_LENGTH) return
        _state.update { it.copy(amount = amount) }
    }

    private fun onFeeChange(fee: String) {
        if (fee.length > MAX_AMOUNT_LENGTH) return
        _state.update { it.copy(fee = fee) }
    }

    /** Picking the wallet that is already on the other side swaps the two. */
    private fun onFromSelect(wallet: Wallet) {
        _state.update {
            it.copy(from = wallet, to = if (it.to?.id == wallet.id) it.from else it.to)
        }
    }

    private fun onToSelect(wallet: Wallet) {
        _state.update {
            it.copy(to = wallet, from = if (it.from?.id == wallet.id) it.to else it.from)
        }
    }

    private fun onNoteChange(note: String) {
        if (note.length > 255) return
        _state.update { it.copy(note = note) }
    }

    private fun onDateSelect(pickerMillis: Long) {
        // The picker returns 0 when nothing is selected.
        if (pickerMillis == 0L) return
        _state.update { it.copy(date = pickerMillis.toPickerDate()) }
    }

    private fun submit(action: suspend () -> Unit) {
        if (isSubmitted) return
        isSubmitted = true
        viewModelScope.launch {
            try {
                action()
                _eventFlow.emit(UiEvent.Done)
            } catch (e: InvalidTransferException) {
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
        const val MAX_AMOUNT_LENGTH = 17
    }
}
