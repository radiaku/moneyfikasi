package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate

/** The recurring payments still to come in a date range, for showing next to real transactions. */
class GetScheduledPayments(
    private val repository: RecurringTransactionRepository,
) {

    /**
     * An empty [categories] or [wallets] set means no filter on it. A null [to] means the range has
     * no end. It then stops at the end of this month, because a salary would go on forever.
     */
    operator fun invoke(
        from: LocalDate,
        to: LocalDate?,
        today: LocalDate,
        categories: Set<Category>,
        wallets: Set<Wallet>,
    ): Flow<List<ScheduledPayment>> {
        val categoryIds = categories.map { it.id }.toSet()
        val walletIds = wallets.map { it.id }.toSet()
        val lastDay = to ?: today.withDayOfMonth(today.lengthOfMonth())
        return repository.getAll().map { items ->
            items
                .filter { categoryIds.isEmpty() || it.category.id in categoryIds }
                .filter { walletIds.isEmpty() || it.wallet.id in walletIds }
                .flatMap { it.scheduledPayments(from, lastDay, today) }
                .sortedBy { it.date }
        }
    }
}
