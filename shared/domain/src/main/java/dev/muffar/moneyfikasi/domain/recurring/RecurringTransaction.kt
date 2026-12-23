package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID
import org.threeten.bp.LocalDate

/**
 * A transaction the app adds by itself once a month, such as a salary or a loan installment.
 *
 * [totalPayments] is null for one that never ends (a salary) and a number for one that stops
 * after that many payments (a loan). [paidCount] is how many payments the app has added so far,
 * and [nextDate] is when the next one is due. [dayOfMonth] is the day the user picked; in a
 * shorter month the payment falls on that month's last day instead.
 */
data class RecurringTransaction(
    val id: UUID,
    val name: String,
    val type: TransactionType,
    val amount: Double,
    val wallet: Wallet,
    val category: Category,
    val dayOfMonth: Int,
    val nextDate: LocalDate,
    val totalPayments: Int? = null,
    val paidCount: Int = 0,
    val isActive: Boolean = true,
    val note: String? = null,
) {
    val isFinished: Boolean
        get() = totalPayments != null && paidCount >= totalPayments

    val remainingPayments: Int?
        get() = totalPayments?.let { (it - paidCount).coerceAtLeast(0) }

    val remainingAmount: Double?
        get() = remainingPayments?.let { it * amount }

    /** How a payment changes the wallet's balance: up for income, down for an expense. */
    val balanceChange: Double
        get() = if (type == TransactionType.INCOME) amount else -amount

    /** Every payment due on or before [today] that the app has not added yet, oldest first. */
    fun dueDates(today: LocalDate): List<LocalDate> {
        if (!isActive) return emptyList()
        val dates = mutableListOf<LocalDate>()
        var date = nextDate
        var paid = paidCount
        while (!date.isAfter(today) && (totalPayments == null || paid < totalPayments)) {
            dates += date
            paid++
            date = MonthlySchedule.following(date, dayOfMonth)
        }
        return dates
    }

    /** The transaction for payment number [number] (counted from 1), due on [date]. */
    fun paymentOn(date: LocalDate, number: Int): Transaction {
        val label = buildString {
            append(name)
            if (totalPayments != null) append(" ($number/$totalPayments)")
            note?.takeIf { it.isNotBlank() }?.let { append(" - ").append(it) }
        }
        return Transaction(
            id = UUID.randomUUID(),
            category = category,
            wallet = wallet,
            type = type,
            amount = amount,
            date = date.atStartOfDay(),
            note = label,
        )
    }
}

class InvalidRecurringTransactionException(override val message: String) : Exception(message)

/** Monthly dates on a chosen day, falling back to the month's last day when it is shorter. */
object MonthlySchedule {

    /** The payment date in the month after [date]. */
    fun following(date: LocalDate, dayOfMonth: Int): LocalDate {
        val nextMonth = date.withDayOfMonth(1).plusMonths(1)
        return nextMonth.withDayOfMonth(minOf(dayOfMonth, nextMonth.lengthOfMonth()))
    }

    /** The first payment date that is on or after [today]. */
    fun firstOnOrAfter(today: LocalDate, dayOfMonth: Int): LocalDate {
        val thisMonth = today.withDayOfMonth(minOf(dayOfMonth, today.lengthOfMonth()))
        return if (thisMonth.isBefore(today)) following(thisMonth, dayOfMonth) else thisMonth
    }
}
