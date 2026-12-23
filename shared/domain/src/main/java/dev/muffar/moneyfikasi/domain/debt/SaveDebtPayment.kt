package dev.muffar.moneyfikasi.domain.debt

import kotlinx.coroutines.flow.first
import java.util.UUID

class SaveDebtPayment(
    private val repository: DebtRepository,
) {

    @Throws(InvalidDebtException::class)
    suspend operator fun invoke(draft: DebtPaymentDraft) {
        if (draft.amount <= 0.0) invalid("Amount cannot be zero")
        val wallet = walletToChange(draft.changesWallet, draft.wallet)
        val debt = repository.getDebt(draft.debtId).first() ?: invalid("This debt was deleted")
        if (draft.amount > debt.leftWithout(draft.id)) invalid("This is more than what is left")

        repository.savePayment(
            debtId = debt.id,
            payment = DebtPayment(
                id = draft.id ?: UUID.randomUUID(),
                amount = draft.amount,
                date = draft.date,
                wallet = wallet,
                note = draft.note.trim().ifBlank { null },
            )
        )
    }

    private fun invalid(message: String): Nothing = throw InvalidDebtException(message)
}
