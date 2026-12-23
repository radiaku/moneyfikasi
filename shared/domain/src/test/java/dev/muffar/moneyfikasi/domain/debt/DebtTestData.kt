package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import java.util.UUID

val bca = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 2_000_000.0)
val cash = Wallet(UUID.randomUUID(), "Cash", "icon", 0L, 100_000.0)
val debtDate: LocalDateTime = LocalDateTime.of(2026, 12, 1, 9, 0)

fun testDebt(
    direction: DebtDirection = DebtDirection.LENT,
    amount: Double = 750_000.0,
    wallet: Wallet? = bca,
    date: LocalDateTime = debtDate,
    dueDate: LocalDate? = null,
    payments: List<DebtPayment> = emptyList(),
) = Debt(
    id = UUID.randomUUID(),
    direction = direction,
    person = "Budi",
    amount = amount,
    date = date,
    dueDate = dueDate,
    wallet = wallet,
    payments = payments,
)

fun testPayment(
    amount: Double = 250_000.0,
    wallet: Wallet? = bca,
    date: LocalDateTime = debtDate.plusDays(7),
) = DebtPayment(UUID.randomUUID(), amount, date, wallet)

class FakeDebtRepository(vararg initial: Debt) : DebtRepository {
    val items = initial.associateBy { it.id }.toMutableMap()

    override fun getDebts(): Flow<List<Debt>> = flowOf(items.values.toList())

    override fun getDebt(id: UUID): Flow<Debt?> = flowOf(items[id])

    override suspend fun saveDebt(debt: Debt) {
        items[debt.id] = debt
    }

    override suspend fun deleteDebt(id: UUID) {
        items.remove(id)
    }

    override suspend fun savePayment(debtId: UUID, payment: DebtPayment) {
        val debt = items.getValue(debtId)
        items[debtId] = debt.copy(payments = debt.payments.filter { it.id != payment.id } + payment)
    }

    override suspend fun deletePayment(id: UUID) {
        items.replaceAll { _, debt -> debt.copy(payments = debt.payments.filter { it.id != id }) }
    }
}
