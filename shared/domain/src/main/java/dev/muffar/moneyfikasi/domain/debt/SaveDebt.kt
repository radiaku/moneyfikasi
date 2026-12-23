package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.flow.first
import java.util.UUID

class SaveDebt(
    private val repository: DebtRepository,
) {

    @Throws(InvalidDebtException::class)
    suspend operator fun invoke(draft: DebtDraft) {
        if (draft.person.isBlank()) invalid("Enter a name please")
        if (draft.amount <= 0.0) invalid("Amount cannot be zero")
        val wallet = walletToChange(draft.changesWallet, draft.wallet)

        val stored = draft.id?.let { repository.getDebt(it).first() }
        if (stored != null) checkPayments(stored, draft)
        repository.saveDebt(
            Debt(
                id = draft.id ?: UUID.randomUUID(),
                direction = draft.direction,
                person = draft.person.trim(),
                amount = draft.amount,
                date = draft.date,
                dueDate = draft.dueDate,
                wallet = wallet,
                note = draft.note.trim().ifBlank { null },
                payments = stored?.payments.orEmpty(),
            )
        )
    }

    /** What was already paid back has to stay true. */
    private fun checkPayments(stored: Debt, draft: DebtDraft) {
        if (draft.amount < stored.paid) invalid("More than this is already paid back")
        if (draft.direction != stored.direction && stored.payments.isNotEmpty()) {
            invalid("Delete its payments first")
        }
    }

    private fun invalid(message: String): Nothing = throw InvalidDebtException(message)
}
