package dev.muffar.moneyfikasi.utils

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AmountTest {

    private val phoneLocale = Locale.getDefault()

    @After
    fun restoreLocale() = Locale.setDefault(phoneLocale)

    @Test
    fun `an amount is read back the same in every region`() {
        listOf(Locale.US, Locale("in", "ID"), Locale.GERMANY).forEach { locale ->
            Locale.setDefault(locale)
            listOf(0L, 500L, 500_000L, 1_500_000L, -250_000L).forEach { amount ->
                val shown = amount.formatThousand()
                assertEquals("$shown in $locale", amount.toDouble(), shown.toAmount(), 0.0)
            }
        }
    }

    @Test
    fun `Indonesia writes dots between the thousands`() {
        Locale.setDefault(Locale("in", "ID"))
        assertEquals("1.500.000", 1_500_000L.formatThousand())
        assertEquals("1.500.000", "1500000".filterAmount())
    }

    @Test
    fun `a short amount keeps one decimal at most`() {
        Locale.setDefault(Locale.US)
        val expected = mapOf(
            0.0 to "0", 400.0 to "400", 1_500.0 to "1.5k", 210_000.0 to "210k", 999_999.0 to "1M",
            2_562_000.0 to "2.6M", 12_000_000.0 to "12M", 1_250_000_000.0 to "1.2B",
        )
        expected.forEach { (amount, shown) -> assertEquals(shown, amount.formatShort()) }
    }

    @Test
    fun `no digits counts as zero`() {
        listOf("", " ", "-").forEach { assertEquals(0.0, it.toAmount(), 0.0) }
    }
}
