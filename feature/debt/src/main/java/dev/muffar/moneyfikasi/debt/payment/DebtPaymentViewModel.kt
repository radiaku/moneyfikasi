package dev.muffar.moneyfikasi.debt.payment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.common_ui.component.toPickerDate
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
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

/** Adds a payment to the debt in the route, or edits the payment that is there too. */
@HiltViewModel
class DebtPaymentViewModel @Inject constructor(
    private val debtUseCases: DebtUseCases,
    private val walletUseCases: WalletUseCases,
    handle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(DebtPaymentState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    // A second tap while saving, or before the screen has closed, must not pay twice.
    private var isSubmitted = false

    init {
        val debtId = checkNotNull(handle.get<String>(Screen.DebtPayment.DEBT_ID))
        val paymentId = handle.get<String>(Screen.DebtPayment.PAYMENT_ID)
        loadDebt(
            id = UUID.fromString(debtId),
            paymentId = if (paymentId.isNullOrEmpty()) null else UUID.fromString(paymentId)
        )
        loadWallets()
    }

    fun onEvent(event: DebtPaymentEvent) {
        when (event) {
            is DebtPaymentEvent.OnAmountChange -> onAmountChange(event.amount)
            is DebtPaymentEvent.OnPayAll ->
                _state.update { it.copy(amount = it.left.toLong().formatThousand()) }
            is DebtPaymentEvent.OnChangesWalletChange ->
                _state.update { it.copy(changesWallet = event.changesWallet) }
            is DebtPaymentEvent.OnWalletSelect -> _state.update { it.copy(wallet = event.wallet) }
            is DebtPaymentEvent.OnDateSelect -> onDateSelect(event.pickerMillis)
            is DebtPaymentEvent.OnTimeSelect ->
                _state.update { it.copy(time = LocalTime.of(event.hour, event.minute)) }
            is DebtPaymentEvent.OnNoteChange -> onNoteChange(event.note)
            is DebtPaymentEvent.OnShowSheet -> _state.update { it.copy(sheet = event.sheet) }
            is DebtPaymentEvent.OnShowDeleteAlert ->
                _state.update { it.copy(showDeleteAlert = event.show) }
            is DebtPaymentEvent.OnSave -> state.value.debt?.let { debt ->
                submit { debtUseCases.saveDebtPayment(state.value.toDraft(debt)) }
            }
            is DebtPaymentEvent.OnDelete -> state.value.stored?.let { stored ->
                submit { debtUseCases.deleteDebtPayment(stored.id) }
            }
        }
    }

    private fun loadDebt(id: UUID, paymentId: UUID?) {
        viewModelScope.launch {
            val debt = debtUseCases.getDebt(id).first() ?: return@launch
            val payment = debt.payments.find { it.id == paymentId }
            _state.update {
                if (payment == null) it.newPayment(debt) else it.editPayment(debt, payment)
            }
        }
    }

    /** Suggests the wallet the debt started with, when it can still be used. */
    private fun DebtPaymentState.newPayment(debt: Debt) = copy(
        debt = debt,
        wallet = debt.wallet?.takeIf { it.isActive },
    )

    private fun DebtPaymentState.editPayment(debt: Debt, payment: DebtPayment) = copy(
        debt = debt,
        stored = payment,
        amount = payment.amount.toLong().formatThousand(),
        changesWallet = payment.wallet != null,
        wallet = payment.wallet,
        date = payment.date.toLocalDate(),
        time = payment.date.toLocalTime(),
        note = payment.note.orEmpty(),
    )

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

    private fun onAmountChange(amount: String) {
        if (amount.length > MAX_AMOUNT_LENGTH) return
        _state.update { it.copy(amount = amount) }
    }

    private fun onNoteChange(note: String) {
        if (note.length > MAX_NOTE_LENGTH) return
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
        const val MAX_AMOUNT_LENGTH = 17
        const val MAX_NOTE_LENGTH = 255
    }
}
