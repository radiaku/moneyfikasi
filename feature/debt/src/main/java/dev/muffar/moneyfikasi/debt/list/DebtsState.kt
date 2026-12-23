package dev.muffar.moneyfikasi.debt.list

import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtDirection
import dev.muffar.moneyfikasi.domain.debt.left
import org.threeten.bp.LocalDate

data class DebtsState(
    /** Null until they are loaded, so the screen doesn't say there are none first. */
    val debts: List<Debt>? = null,
) {
    val youOwe: Double get() = debts.orEmpty().left(DebtDirection.BORROWED)
    val owedToYou: Double get() = debts.orEmpty().left(DebtDirection.LENT)
}

/** Open debts first, the earliest due date on top and those without one last; then settled ones. */
internal fun List<Debt>.sortedForList(): List<Debt> =
    sortedWith(
        compareBy<Debt> { it.isSettled }
            .thenBy { it.dueDate ?: LocalDate.MAX }
            .thenByDescending { it.date }
    )
