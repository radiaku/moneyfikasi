package dev.muffar.moneyfikasi.common_ui.component

import org.junit.Assert.assertEquals
import org.junit.Test

class RowTitleTest {

    @Test
    fun `the note is the title`() {
        assertEquals("Lunch with the team", rowTitle("Food", "Lunch with the team"))
    }

    @Test
    fun `without a note, the category is the title`() {
        listOf(null, "", "  ").forEach { note -> assertEquals("Food", rowTitle("Food", note)) }
    }
}
