package dev.muffar.moneyfikasi.transaction.list

import java.util.UUID

/**
 * What stays selected in a filter when its choices change from [old] to [new]. Matches by [id],
 * because a wallet with another balance is still the same wallet.
 *
 * Without a filter everything is selected, and that includes a choice that was just added. If all the
 * selected ones are gone, everything is selected again.
 */
internal fun <T> keepSelection(
    selected: Set<T>,
    old: List<T>,
    new: List<T>,
    id: (T) -> UUID,
): Set<T> {
    val isFiltered = selected.size != old.size
    if (!isFiltered) return new.toSet()

    val selectedIds = selected.map(id).toSet()
    val kept = new.filter { id(it) in selectedIds }.toSet()
    val allGone = selected.isNotEmpty() && kept.isEmpty()
    return if (allGone) new.toSet() else kept
}
