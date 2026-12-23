package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.format
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun DateAndTimeFields(
    modifier: Modifier = Modifier,
    date: LocalDate,
    time: LocalTime,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DateField(
            modifier = Modifier.weight(0.6f),
            label = stringResource(R.string.date),
            date = date,
            onClick = onDateClick
        )
        CommonTextInput(
            modifier = Modifier.weight(0.4f),
            value = date.atTime(time).format("HH:mm"),
            onValueChange = {},
            label = stringResource(R.string.time),
            placeholder = stringResource(R.string.select_time),
            isClickable = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = stringResource(R.string.select_time),
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = onTimeClick
        )
    }
}

@Composable
fun DateField(
    modifier: Modifier = Modifier,
    label: String,
    date: LocalDate?,
    onClick: () -> Unit,
) {
    CommonTextInput(
        modifier = modifier,
        value = date?.format(DateTimeFormatter.ofPattern("MMM, dd yyyy")).orEmpty(),
        onValueChange = {},
        label = label,
        placeholder = stringResource(R.string.select_date),
        isClickable = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = stringResource(R.string.select_date),
                modifier = Modifier.size(20.dp)
            )
        },
        onClick = onClick
    )
}
