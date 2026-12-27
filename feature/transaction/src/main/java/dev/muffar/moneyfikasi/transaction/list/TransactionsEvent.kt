package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime

sealed class TransactionsEvent {
    data class OnFilterChanged(val filter: TransactionDateFilter) : TransactionsEvent()
    data class OnDateRangeChanged(val start: Long, val end: Long) : TransactionsEvent()
    data class OnShowFilterSheet(val show: Boolean) : TransactionsEvent()
    data class OnFilterCategories(val categories: Set<Category>) : TransactionsEvent()
    data class OnFilterWallets(val wallets: Set<Wallet>) : TransactionsEvent()
    data class OnLocalDateTimeChange(val localDateTime: LocalDateTime) : TransactionsEvent()
    data class OnOrderChange(val order: TransactionOrder) : TransactionsEvent()
    data object OnVisibilityClicked : TransactionsEvent()
    data object OnApplyFilter : TransactionsEvent()
    data class OnScheduledLongPress(val payment: ScheduledPayment) : TransactionsEvent()
    data object OnDismissScheduledMenu : TransactionsEvent()
    data class OnRecordScheduledNow(val payment: ScheduledPayment) : TransactionsEvent()
    data object OnDismissRecordScheduled : TransactionsEvent()
    data object OnShowRecordingDatePicker : TransactionsEvent()
    data object OnDismissRecordingDatePicker : TransactionsEvent()
    data class OnRecordingDateSelect(val date: LocalDate) : TransactionsEvent()
    data object OnConfirmRecordScheduled : TransactionsEvent()
}