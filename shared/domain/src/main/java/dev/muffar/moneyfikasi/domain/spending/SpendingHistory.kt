package dev.muffar.moneyfikasi.domain.spending

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.Transaction
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.YearMonth
import org.threeten.bp.temporal.ChronoUnit
import java.util.UUID
import kotlin.math.abs

/** The expenses that [SpendingPatterns] are worked out from. */
data class SpendingHistory(
    val expenses: List<Transaction>,
    /** The day of the first transaction of any kind. Null when there are none. */
    val trackedSince: LocalDate?,
) {
    /** Every category with an expense, the most expensive first. */
    val categories: List<Category>
        get() = expenses.groupBy { it.category }.toList()
            .sortedByDescending { (_, expenses) -> expenses.total() }
            .map { (category, _) -> category }

    /** The patterns as of [today], without the categories in [leftOut]. */
    fun patterns(today: LocalDate, leftOut: Set<UUID> = emptySet()): SpendingPatterns {
        val since = trackedSince ?: today
        val thisMonth = YearMonth.from(today)
        val counted = expenses.filter { it.category.id !in leftOut && it.day <= today }

        val byMonth = counted.groupBy { it.month }
        val months = (MONTHS - 1 downTo 0)
            .map { thisMonth.minusMonths(it.toLong()) }
            .filter { it >= YearMonth.from(since) }
            .map { MonthSpending(it, byMonth[it].orEmpty().total()) }
        // A month that tracking started in the middle of would look cheaper than it was.
        val fullMonths = months.filter { it.month < thisMonth && it.month.atDay(1) >= since }

        val compared = fullMonths.takeLast(COMPARED_MONTHS).map { it.month }
        val sameDays = counted.filter { it.date.dayOfMonth <= today.dayOfMonth }
        val comparable = sameDays.filter { it.month == thisMonth || it.month in compared }
        val weeks = (ChronoUnit.DAYS.between(since, today) / DAYS_IN_WEEK).toInt()
            .coerceAtMost(MAX_WEEKS)

        return SpendingPatterns(
            today = today,
            spentThisMonth = byMonth[thisMonth].orEmpty().total(),
            comparedMonths = compared.size,
            thisMonth = if (compared.isEmpty()) null else comparable.compare(thisMonth, compared.size),
            changes = if (compared.isEmpty()) emptyList() else comparable.changes(thisMonth, compared.size),
            months = months,
            monthlyAverage = if (fullMonths.isEmpty()) null else fullMonths.map { it.amount }.average(),
            weekdays = if (weeks < MIN_WEEKS) emptyList() else counted.weekdays(today, weeks),
            weeks = weeks,
        )
    }

    private fun List<Transaction>.compare(thisMonth: YearMonth, earlierMonths: Int): SpendingComparison {
        val (current, earlier) = partition { it.month == thisMonth }
        return SpendingComparison(spent = current.total(), usual = earlier.total() / earlierMonths)
    }

    private fun List<Transaction>.changes(thisMonth: YearMonth, earlierMonths: Int) =
        groupBy { it.category }
            .map { (category, expenses) ->
                CategoryChange(category, expenses.compare(thisMonth, earlierMonths))
            }
            .filter { abs(it.comparison.difference) >= 1 }
            // By amount, so going from 5,000 to 15,000 doesn't come first.
            .sortedByDescending { abs(it.comparison.difference) }
            .take(MAX_CHANGES)

    /** Whole weeks up to yesterday, so every weekday counts as often and today isn't cut short. */
    private fun List<Transaction>.weekdays(today: LocalDate, weeks: Int): List<WeekdaySpending> {
        val start = today.minusDays(weeks * DAYS_IN_WEEK)
        val byDay = filter { it.day >= start && it.day < today }.groupBy { it.date.dayOfWeek }
        return DayOfWeek.values().map { WeekdaySpending(it, byDay[it].orEmpty().total() / weeks) }
    }

    companion object {
        const val MIN_WEEKS = 4
        private const val MAX_WEEKS = 12
        private const val MONTHS = 6
        private const val COMPARED_MONTHS = 3
        private const val MAX_CHANGES = 5
        private const val DAYS_IN_WEEK = 7L

        /** The first day that [patterns] looks at. The 12 weeks always fall inside the 6 months. */
        fun firstDay(today: LocalDate): LocalDate =
            YearMonth.from(today).minusMonths(MONTHS - 1L).atDay(1)
    }
}

private val Transaction.day: LocalDate get() = date.toLocalDate()

private val Transaction.month: YearMonth get() = YearMonth.from(date)

private fun List<Transaction>.total(): Double = sumOf { it.amount }
