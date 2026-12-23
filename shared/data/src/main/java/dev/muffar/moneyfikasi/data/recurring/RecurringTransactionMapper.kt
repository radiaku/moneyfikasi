package dev.muffar.moneyfikasi.data.recurring

import dev.muffar.moneyfikasi.data.category.toModel
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionEntity
import dev.muffar.moneyfikasi.data.recurring.RecurringTransactionWithWalletAndCategory
import dev.muffar.moneyfikasi.data.wallet.toModel
import dev.muffar.moneyfikasi.domain.recurring.RecurringTransaction

fun RecurringTransactionWithWalletAndCategory.toModel(): RecurringTransaction {
    return RecurringTransaction(
        id = recurring.id,
        name = recurring.name,
        type = recurring.type,
        amount = recurring.amount,
        wallet = wallet.toModel(),
        category = category.toModel(),
        dayOfMonth = recurring.dayOfMonth,
        nextDate = recurring.nextDate,
        totalPayments = recurring.totalPayments,
        paidCount = recurring.paidCount,
        isActive = recurring.isActive,
        note = recurring.note,
    )
}

fun RecurringTransaction.toEntity(): RecurringTransactionEntity {
    return RecurringTransactionEntity(
        id = id,
        name = name,
        type = type,
        amount = amount,
        walletId = wallet.id,
        categoryId = category.id,
        dayOfMonth = dayOfMonth,
        nextDate = nextDate,
        totalPayments = totalPayments,
        paidCount = paidCount,
        isActive = isActive,
        note = note,
    )
}

fun List<RecurringTransactionWithWalletAndCategory>.mapToModel(): List<RecurringTransaction> {
    return map { it.toModel() }
}
