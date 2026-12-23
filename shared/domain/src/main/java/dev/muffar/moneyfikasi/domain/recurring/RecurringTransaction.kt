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

    /** The name shown for payment number [number]: the name, its count of a loan, and the note. */
    fun paymentLabel(number: Int): String = buildString {
        append(name)
        if (totalPayments != null) append(" ($number/$totalPayments)")
        note?.takeIf { it.isNotBlank() }?.let { append(" - ").append(it) }
    }

    /**
     * The payments that fall strictly after [today] and between [from] and [to] (both included),
     * oldest first. Payments the app has not added yet but are due by [today] are skipped but
     * still counted, so the numbering stays right.
     */
    fun scheduledPayments(from: LocalDate, to: LocalDate, today: LocalDate): List<ScheduledPayment> {
        if (!isActive) return emptyList()
        val payments = mutableListOf<ScheduledPayment>()
        var date = nextDate
        var paid = paidCount
        while (!date.isAfter(to) && (totalPayments == null || paid < totalPayments)) {
            if (date.isAfter(today) && !date.isBefore(from)) {
                payments += ScheduledPayment(this, date, paid + 1)
            }
            paid++
            date = MonthlySchedule.following(date, dayOfMonth)
        }
        return payments
    }

    /** The transaction for payment number [number] (counted from 1), due on [date]. */
    fun paymentOn(date: LocalDate, number: Int): Transaction {
        return Transaction(
            id = UUID.randomUUID(),
            category = category,
            wallet = wallet,
            type = type,
            amount = amount,
            date = date.atStartOfDay(),
            note = paymentLabel(number),
        )
    }
}

/** A payment of a [recurring] transaction that is due on [date] and has not happened yet. */
data class ScheduledPayment(
    val recurring: RecurringTransaction,
    val date: LocalDate,
    val number: Int,
) {
    val label: String
        get() = recurring.paymentLabel(number)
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
