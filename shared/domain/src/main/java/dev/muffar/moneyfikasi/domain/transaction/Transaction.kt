package dev.muffar.moneyfikasi.domain.transaction

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import java.util.UUID
import org.threeten.bp.LocalDateTime

data class Transaction(
    val id: UUID,
    val category: Category,
    val wallet: Wallet,
    val type: TransactionType,
    val amount: Double,
    val date: LocalDateTime,
    val note: String? = null,
)

data class InvalidTransactionException(override val message: String) : Exception()