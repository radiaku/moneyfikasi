package dev.muffar.moneyfikasi.domain.transfer

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetTransfers(
    private val repository: TransferRepository,
) {
    /** The transfers in the range that touch at least one of [wallets], on either side. */
    operator fun invoke(start: Long, end: Long, wallets: Set<Wallet>): Flow<List<Transfer>> {
        val walletIds = wallets.map { it.id }.toSet()
        return repository.getTransfers(start, end).map { transfers ->
            transfers.filter { it.from.id in walletIds || it.to.id in walletIds }
        }
    }
}
