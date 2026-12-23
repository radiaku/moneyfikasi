package dev.muffar.moneyfikasi.settings.reminder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.common_ui.component.SegmentedPicker
import dev.muffar.moneyfikasi.common_ui.component.TimePickerSheet
import dev.muffar.moneyfikasi.domain.reminder.BillReminderSettings
import dev.muffar.moneyfikasi.resource.R
import org.threeten.bp.LocalTime
import org.threeten.bp.format.DateTimeFormatter

@Composable
fun BillRemindersScreen(
    modifier: Modifier = Modifier,
    settings: BillReminderSettings?,
    onEvent: (BillRemindersEvent) -> Unit,
    onBackClick: () -> Unit,
) {
    val access = rememberNotificationAccess()

    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.bill_reminders),
                onBackClick = onBackClick
            )
        }
    ) {
        // Empty for a moment, so the switch doesn't jump from off to on.
        if (settings == null) return@Scaffold

        Column(
            modifier = modifier
                .padding(it)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    EnabledRow(
                        isEnabled = settings.isEnabled,
                        onChange = { isEnabled ->
                            if (isEnabled) {
                                access.request { onEvent(BillRemindersEvent.OnEnabledChange(true)) }
                            } else {
                                onEvent(BillRemindersEvent.OnEnabledChange(false))
                            }
                        }
                    )
                    if (settings.isEnabled) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        DaysBeforeRow(
                            daysBefore = settings.daysBefore,
                            onSelect = { days ->
                                onEvent(BillRemindersEvent.OnDaysBeforeSelect(days))
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        TimeRow(
                            time = settings.time,
                            onSelect = { time -> onEvent(BillRemindersEvent.OnTimeSelect(time)) }
                        )
                    }
                }
            }
            if (!access.isAllowed && (access.wasRefused || settings.isEnabled)) {
                BlockedNotice(onOpenPhoneSettings = access::openPhoneSettings)
            }
            Text(
                text = stringResource(R.string.bill_reminders_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun EnabledRow(isEnabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isEnabled, role = Role.Switch, onValueChange = onChange)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.bill_reminders_switch),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.bill_reminders_switch_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // The whole row is the switch.
        Switch(checked = isEnabled, onCheckedChange = null)
    }
}

@Composable
private fun DaysBeforeRow(daysBefore: Int, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.bill_reminders_days_before),
            style = MaterialTheme.typography.titleMedium
        )
        SegmentedPicker(
            options = BillReminderSettings.DAYS_BEFORE_OPTIONS,
            selected = daysBefore,
            label = { it.toString() },
            onSelect = onSelect
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeRow(time: LocalTime, onSelect: (LocalTime) -> Unit) {
    var isPicking by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isPicking = true }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.bill_reminders_time),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }

    if (isPicking) {
        ModalBottomSheet(
            onDismissRequest = { isPicking = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            TimePickerSheet(
                hour = time.hour,
                minute = time.minute,
                onTimeSelect = { hour, minute ->
                    isPicking = false
                    onSelect(LocalTime.of(hour, minute))
                }
            )
        }
    }
}

@Composable
private fun BlockedNotice(onOpenPhoneSettings: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)) {
            Text(
                text = stringResource(R.string.bill_reminders_blocked),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            TextButton(onClick = onOpenPhoneSettings, modifier = Modifier.align(Alignment.End)) {
                Text(text = stringResource(R.string.open_phone_settings))
            }
        }
    }
}
