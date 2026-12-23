package dev.muffar.moneyfikasi.domain.spending

import dev.muffar.moneyfikasi.domain.transaction.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

class GetSpendingHistory(
    private val transactionRepository: TransactionRepository,
) {

    operator fun invoke(today: LocalDate): Flow<SpendingHistory> = combine(
        transactionRepository.getExpenses(
            start = SpendingHistory.firstDay(today).atStartOfDay(),
            end = today.atTime(LocalTime.MAX)
        ),
        transactionRepository.getFirstTransactionDate()
    ) { expenses, firstDate ->
        SpendingHistory(expenses, firstDate?.toLocalDate())
    }
}
