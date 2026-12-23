package dev.muffar.moneyfikasi.domain.recurring

import dev.muffar.moneyfikasi.domain.recurring.InvalidRecurringTransactionException
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransactionRepository
import java.util.UUID

class SaveRecurringTransaction(
    private val repository: RecurringTransactionRepository,
) {

    @Throws(InvalidRecurringTransactionException::class)
    suspend operator fun invoke(recurring: RecurringTransaction) {
        val stored = repository.getById(recurring.id)
        // The app may have added a payment while the edit screen was open: keep its count and
        // next date, or that payment would be added a second time.
        val current = if (stored != null && stored.paidCount != recurring.paidCount) {
            recurring.copy(paidCount = stored.paidCount, nextDate = stored.nextDate)
        } else {
            recurring
        }
        validate(current)
        repository.save(current.copy(name = current.name.trim(), note = current.note?.trim()))
    }

    private fun validate(recurring: RecurringTransaction) {
        with(recurring) {
            when {
                name.isBlank() -> invalid("Enter a name please")
                type == TransactionType.TRANSFER -> invalid("Choose income or expense")
                amount <= 0.0 -> invalid("Amount cannot be zero")
                category.id == EMPTY_ID -> invalid("Select category please")
                wallet.id == EMPTY_ID -> invalid("Select wallet please")
                dayOfMonth !in 1..31 -> invalid("Pick a day between 1 and 31")
                totalPayments != null && totalPayments < 1 ->
                    invalid("Number of payments must be at least 1")
                totalPayments != null && totalPayments < paidCount ->
                    invalid("$paidCount payments are already recorded")
                else -> Unit
            }
        }
    }

    private fun invalid(message: String): Nothing = throw InvalidRecurringTransactionException(message)

    private companion object {
        val EMPTY_ID: UUID = UUID.fromString("00000000-0000-0000-0000-000000000000")
    }
}
