package dev.muffar.moneyfikasi.domain.spending

import dev.muffar.moneyfikasi.domain.category.Category
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.YearMonth
import kotlin.math.roundToInt

/** How spending behaves over time, as of [today]. A part without enough history is null or empty. */
data class SpendingPatterns(
    val today: LocalDate,
    val spentThisMonth: Double,
    /** How many full months before this one [thisMonth] and [changes] are compared with. */
    val comparedMonths: Int,
    val thisMonth: SpendingComparison?,
    /** The categories that moved most, up or down, the largest amount first. */
    val changes: List<CategoryChange>,
    /** The oldest first. The last one is this month so far. */
    val months: List<MonthSpending>,
    /** Of the full months in [months], so without this month. */
    val monthlyAverage: Double?,
    /** Monday to Sunday. */
    val weekdays: List<WeekdaySpending>,
    /** How many weeks [weekdays] is the average of. */
    val weeks: Int,
) {
    val hasSpending: Boolean get() = months.any { it.amount > 0 }
}

/** What was spent, next to the average of the same days in earlier months. */
data class SpendingComparison(val spent: Double, val usual: Double) {
    val difference: Double get() = spent - usual

    /** Null when nothing is usually spent, because then there's nothing to take a percentage of. */
    val percent: Int? get() = if (usual > 0) (difference / usual * 100).roundToInt() else null
}

data class CategoryChange(val category: Category, val comparison: SpendingComparison)

data class MonthSpending(val month: YearMonth, val amount: Double)

data class WeekdaySpending(val day: DayOfWeek, val average: Double)
