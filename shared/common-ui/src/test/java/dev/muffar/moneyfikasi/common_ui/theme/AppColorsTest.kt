package dev.muffar.moneyfikasi.common_ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text needs a contrast of at least 4.5 with what's behind it to be readable (WCAG AA). */
class AppColorsTest {

    @Test
    fun `text is readable in the light theme`() = assertReadable("light", LightAppColors)

    @Test
    fun `text is readable in the dark theme`() = assertReadable("dark", DarkAppColors)

    private fun assertReadable(theme: String, colors: AppColors) = with(colors) {
        val pages = mapOf("background" to background, "surface" to surface)
        val everywhere = pages + ("field" to field)

        check(theme, "text", text, everywhere + ("transferTile" to transferTile))
        check(theme, "softText", softText, everywhere)
        check(theme, "primary", primary, pages)
        check(theme, "income", income, pages)
        check(theme, "expense", expense, pages)
        check(theme, "onPrimary", onPrimary, mapOf("primary" to primary))
        check(theme, "onPrimarySoft", onPrimarySoft, mapOf("primarySoft" to primarySoft))
        check(theme, "onExpense", onExpense, mapOf("expense" to expense))
    }

    private fun check(theme: String, name: String, text: Color, behind: Map<String, Color>) {
        behind.forEach { (behindName, color) ->
            val contrast = contrast(text, color)
            assertTrue("$theme: $name on $behindName is only $contrast", contrast >= 4.5f)
        }
    }

    private fun contrast(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
