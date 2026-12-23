package dev.muffar.moneyfikasi.statistic

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.recurring.ScheduledPayment
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.threeten.bp.LocalDate
import java.util.UUID

val cash = Wallet(UUID.randomUUID(), "Cash", "icon", 0L, 0.0)
val salary = Category(UUID.randomUUID(), "Salary", "icon", 0L, CategoryType.INCOME)
val food = Category(UUID.randomUUID(), "Food", "icon", 0L, CategoryType.EXPENSE)
val house = Category(UUID.randomUUID(), "House", "icon", 0L, CategoryType.EXPENSE)

fun recorded(category: Category, amount: Double, day: Int, hour: Int = 12) = Transaction(
    id = UUID.randomUUID(),
    category = category,
    wallet = cash,
    type = TransactionType.valueOf(category.type.name),
    amount = amount,
    date = LocalDate.of(2024, 1, day).atTime(hour, 0),
)

fun scheduled(category: Category, amount: Double, day: Int): ScheduledPayment {
    val date = LocalDate.of(2024, 1, day)
    return RecurringTransaction(
        id = UUID.randomUUID(),
        name = category.name,
        type = TransactionType.valueOf(category.type.name),
        amount = amount,
        wallet = cash,
        category = category,
        dayOfMonth = day,
        nextDate = date,
    ).scheduledPayments(date, date, date.minusDays(1)).single()
}
