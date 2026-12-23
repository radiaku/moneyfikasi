package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.threeten.bp.LocalDateTime
import java.util.UUID

val bca = Wallet(UUID.randomUUID(), "BCA", "icon", 0L, 9_346_000.0)
val gopay = Wallet(UUID.randomUUID(), "Gopay", "icon", 0L, 52_000.0)
val cash = Wallet(UUID.randomUUID(), "Cash", "icon", 0L, 100_000.0)
val feeCategory = Category(UUID.randomUUID(), "Other", "icon", 0L, CategoryType.EXPENSE)
val transferDate: LocalDateTime = LocalDateTime.of(2026, 12, 23, 9, 15)

fun testDraft(
    from: Wallet? = bca,
    to: Wallet? = gopay,
    amount: Double = 500_000.0,
    feeAmount: Double = 0.0,
) = TransferDraft(
    from = from,
    to = to,
    amount = amount,
    feeAmount = feeAmount,
    feeCategory = feeCategory,
    date = transferDate,
)

fun testTransfer(from: Wallet = bca, to: Wallet = gopay) = Transfer(
    id = UUID.randomUUID(),
    from = from,
    to = to,
    amount = 500_000.0,
    date = transferDate,
)

class FakeTransferRepository(vararg initial: Transfer) : TransferRepository {
    val items = initial.associateBy { it.id }.toMutableMap()

    override fun getTransfers(start: Long, end: Long): Flow<List<Transfer>> =
        flowOf(items.values.toList())

    override suspend fun getTransferById(id: UUID): Transfer? = items[id]

    override suspend fun saveTransfer(transfer: Transfer) {
        items[transfer.id] = transfer
    }

    override suspend fun deleteTransfer(id: UUID) {
        items.remove(id)
    }
}
