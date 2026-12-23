package dev.muffar.moneyfikasi.data.debt

import dev.muffar.moneyfikasi.data.wallet.toModel
import dev.muffar.moneyfikasi.domain.debt.Debt
import dev.muffar.moneyfikasi.domain.debt.DebtPayment
import java.util.UUID

/** The payments come newest first. */
fun DebtWithPayments.toModel(): Debt {
    return Debt(
        id = debt.id,
        direction = debt.direction,
        person = debt.person,
        amount = debt.amount,
        date = debt.date,
        dueDate = debt.dueDate,
        wallet = wallet?.toModel(),
        note = debt.note,
        payments = payments.map { it.toModel() }.sortedByDescending { it.date },
    )
}

fun DebtPaymentWithWallet.toModel(): DebtPayment {
    return DebtPayment(
        id = payment.id,
        amount = payment.amount,
        date = payment.date,
        wallet = wallet?.toModel(),
        note = payment.note,
    )
}

fun Debt.toEntity(): DebtEntity {
    return DebtEntity(
        id = id,
        direction = direction,
        person = person,
        amount = amount,
        date = date,
        dueDate = dueDate,
        walletId = wallet?.id,
        note = note,
    )
}

fun DebtPayment.toEntity(debtId: UUID): DebtPaymentEntity {
    return DebtPaymentEntity(
        id = id,
        debtId = debtId,
        amount = amount,
        date = date,
        walletId = wallet?.id,
        note = note,
    )
}
