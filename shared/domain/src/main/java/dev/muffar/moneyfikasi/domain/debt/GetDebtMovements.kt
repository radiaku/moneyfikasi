package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.threeten.bp.LocalDate

class GetDebtMovements(
    private val repository: DebtRepository,
) {
    /** What debts did to any of [wallets] from [start] to [end], both included. */
    operator fun invoke(
        start: LocalDate,
        end: LocalDate,
        wallets: Set<Wallet>,
    ): Flow<List<DebtMovement>> {
        val walletIds = wallets.map { it.id }.toSet()
        return repository.getDebts().map { debts ->
            debts.flatMap { it.movements() }.filter {
                val day = it.date.toLocalDate()
                it.wallet.id in walletIds && !day.isBefore(start) && !day.isAfter(end)
            }
        }
    }
}
