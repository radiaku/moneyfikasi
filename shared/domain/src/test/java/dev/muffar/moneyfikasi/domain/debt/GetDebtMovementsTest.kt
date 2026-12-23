package dev.muffar.moneyfikasi.domain.debt

import dev.muffar.moneyfikasi.domain.wallet.Wallet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.threeten.bp.LocalDate

class GetDebtMovementsTest {

    private val december = LocalDate.of(2026, 12, 1) to LocalDate.of(2026, 12, 31)

    @Test
    fun `a debt and its payments each have their own row`() {
        val payment = testPayment(250_000.0, cash)
        val lent = testDebt(DebtDirection.LENT, payments = listOf(payment))
        val borrowed = testDebt(DebtDirection.BORROWED, payments = listOf(testPayment()))

        val movements = movements(lent, borrowed)
        assertEquals(
            listOf(
                DebtMovementKind.LENT,
                DebtMovementKind.GOT_BACK,
                DebtMovementKind.BORROWED,
                DebtMovementKind.PAID_BACK,
            ),
            movements.map { it.kind }
        )
        assertEquals(lent.id, movements[0].id)
        assertEquals("opens its debt", lent.id, movements[1].debtId)
        assertEquals(payment.id, movements[1].id)
        assertEquals(cash, movements[1].wallet)
    }

    @Test
    fun `what didn't change a wallet isn't shown`() {
        val old = testDebt(wallet = null, payments = listOf(testPayment(wallet = null)))
        assertEquals(emptyList<DebtMovement>(), movements(old))
    }

    @Test
    fun `only the days in the range, both ends included`() {
        val first = testDebt(date = LocalDate.of(2026, 12, 1).atStartOfDay())
        val last = testDebt(date = LocalDate.of(2026, 12, 31).atTime(23, 59))
        val before = testDebt(date = LocalDate.of(2026, 11, 30).atTime(23, 59))
        val after = testDebt(date = LocalDate.of(2027, 1, 1).atStartOfDay())
        assertEquals(
            listOf(first.id, last.id),
            movements(first, last, before, after).map { it.id }
        )
    }

    @Test
    fun `a wallet filter keeps only that wallet`() {
        val payment = testPayment(wallet = cash)
        val debt = testDebt(wallet = bca, payments = listOf(payment))
        assertEquals(listOf(payment.id), movements(debt, wallets = setOf(cash)).map { it.id })
        assertEquals(emptyList<DebtMovement>(), movements(debt, wallets = emptySet()))
    }

    private fun movements(vararg debts: Debt, wallets: Set<Wallet> = setOf(bca, cash)) =
        runBlocking {
            val (start, end) = december
            GetDebtMovements(FakeDebtRepository(*debts))(start, end, wallets).first()
        }
}
