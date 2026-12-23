package dev.muffar.moneyfikasi.transaction.list

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class FilterSelectionTest {

    private val bca = wallet("BCA")
    private val cash = wallet("Cash")
    private val gopay = wallet("GoPay")

    private fun wallet(name: String) = Wallet(UUID.randomUUID(), name, "icon", 0L, 1000.0)

    private fun keep(selected: Set<Wallet>, old: List<Wallet>, new: List<Wallet>) =
        keepSelection(selected, old, new) { it.id }

    @Test
    fun `everything is selected at first`() {
        assertEquals(setOf(bca, cash), keep(emptySet(), emptyList(), listOf(bca, cash)))
    }

    @Test
    fun `a filter stays on when a balance changes`() {
        val spent = bca.copy(balance = 900.0)
        assertEquals(setOf(spent), keep(setOf(bca), listOf(bca, cash), listOf(spent, cash)))
    }

    @Test
    fun `a new wallet is selected only when there is no filter`() {
        val old = listOf(bca, cash)
        val new = listOf(bca, cash, gopay)
        assertEquals(new.toSet(), keep(old.toSet(), old, new))
        assertEquals(setOf(bca), keep(setOf(bca), old, new))
    }

    @Test
    fun `a deleted wallet leaves the filter`() {
        val old = listOf(bca, cash, gopay)
        assertEquals(setOf(bca), keep(setOf(bca, cash), old, listOf(bca, gopay)))
    }

    @Test
    fun `everything is selected again when all the chosen ones are gone`() {
        val old = listOf(bca, cash, gopay)
        assertEquals(setOf(cash, gopay), keep(setOf(bca), old, listOf(cash, gopay)))
    }

    @Test
    fun `choosing nothing stays that way`() {
        val spent = bca.copy(balance = 900.0)
        assertEquals(emptySet<Wallet>(), keep(emptySet(), listOf(bca, cash), listOf(spent, cash)))
    }
}
