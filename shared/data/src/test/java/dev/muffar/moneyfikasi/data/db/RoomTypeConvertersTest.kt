package dev.muffar.moneyfikasi.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.threeten.bp.LocalDate
import java.util.UUID

class RoomTypeConvertersTest {

    private val converters = RoomTypeConverters()

    @Test
    fun `an id is read back as it was saved`() {
        val id = UUID.randomUUID()
        assertEquals(id, converters.parseUUID(converters.saveUUID(id)))
    }

    /** Such as the fee of a transfer without one. */
    @Test
    fun `an empty id stays empty`() {
        assertNull(converters.saveUUID(null))
        assertNull(converters.parseUUID(null))
    }

    @Test
    fun `a day is read back as it was saved`() {
        val day = LocalDate.of(2026, 12, 24)
        assertEquals(day, converters.parseLocalDate(converters.saveLocalDate(day)))
    }

    /** Such as the due date of a debt without one. */
    @Test
    fun `an empty day stays empty`() {
        assertNull(converters.saveLocalDate(null))
        assertNull(converters.parseLocalDate(null))
    }
}
