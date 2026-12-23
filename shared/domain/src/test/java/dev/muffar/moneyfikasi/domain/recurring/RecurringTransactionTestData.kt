package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID
import org.threeten.bp.LocalDate

fun testRecurring(
    name: String = "Salary",
    type: TransactionType = TransactionType.INCOME,
    amount: Double = 100.0,
    dayOfMonth: Int = 5,
    nextDate: LocalDate = LocalDate.of(2024, 1, 5),
    totalPayments: Int? = null,
    paidCount: Int = 0,
    isActive: Boolean = true,
    note: String? = null,
) = RecurringTransaction(
    id = UUID.randomUUID(),
    name = name,
    type = type,
    amount = amount,
    wallet = Wallet(UUID.randomUUID(), "Cash", "icon", 0L, 1000.0),
    category = Category(UUID.randomUUID(), "Work", "icon", 0L, CategoryType.INCOME),
    dayOfMonth = dayOfMonth,
    nextDate = nextDate,
    totalPayments = totalPayments,
    paidCount = paidCount,
    isActive = isActive,
    note = note,
)
