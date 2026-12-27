package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneOffset

// The Material 3 date picker works in UTC-midnight millis. Never use the system zone here: it
// shifts the day for users west of UTC.

fun LocalDate.toPickerMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun Long.toPickerDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Dates from [today] on; earlier days are greyed out in the picker. */
@OptIn(ExperimentalMaterial3Api::class)
class FromDateSelectable(today: LocalDate) : SelectableDates {
    private val firstMillis = today.toPickerMillis()

    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= firstMillis
}

/** Dates up to [today]; later days are greyed out in the picker. */
@OptIn(ExperimentalMaterial3Api::class)
class ToDateSelectable(today: LocalDate) : SelectableDates {
    private val lastMillis = today.toPickerMillis()

    override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= lastMillis
}
