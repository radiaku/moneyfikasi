package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.domain.transaction.TransactionDateFilter
import dev.muffar.moneyfikasi.utils.endOfMonth
import dev.muffar.moneyfikasi.utils.startOfMonth
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime

data class TransactionsState(
    val transactions: List<Transaction> = emptyList(),
    val scheduledPayments: List<ScheduledPayment> = emptyList(),
    val items: List<TransactionListItem> = emptyList(),
    val order: TransactionOrder = TransactionOrder.NEWEST,
    /** The [items] in the chosen [order]. */
    val sections: List<TransactionListSection> = emptyList(),
    val isLoading: Boolean = false,
    val filter: TransactionDateFilter = TransactionDateFilter.MONTHLY,
    val categories: List<Category> = emptyList(),
    val wallets: List<Wallet> = emptyList(),
    val selectedCategories: Set<Category> = emptySet(),
    val selectedWallets: Set<Wallet> = emptySet(),
    val currentLocalDateTime: LocalDateTime = LocalDateTime.now().with(LocalTime.MIN),
    val startDateRange: Long = LocalDateTime.now().startOfMonth(),
    val endDateRange: Long = LocalDateTime.now().endOfMonth(),
    val showFilterSheet: Boolean = false,
    val showDateRangeSheet: Boolean = false,
    /** The scheduled row whose long-press menu is open. */
    val scheduledMenuPayment: ScheduledPayment? = null,
    /** The scheduled payment being confirmed for recording, and the day it becomes real. */
    val recordingScheduledPayment: ScheduledPayment? = null,
    val recordingDate: LocalDate = LocalDate.now(),
    val showRecordingDatePicker: Boolean = false,
    // Overview figures are a projection: recorded transactions plus the scheduled payments in
    // the range. The scheduled parts are kept apart so the screen can say how much is scheduled.
    val overviewIncome: Double = 0.0,
    val overviewExpense: Double = 0.0,
    val scheduledIncome: Double = 0.0,
    val scheduledExpense: Double = 0.0,
    val overviewTotal: Double = 0.0,
    val totalBalance: Double = 0.0,
    val isBalanceVisible: Boolean = true,
    val isFilterBadgeVisible: Boolean = false
) {
    val isCategoriesFiltered: Boolean get() = categories.size != selectedCategories.size
}
