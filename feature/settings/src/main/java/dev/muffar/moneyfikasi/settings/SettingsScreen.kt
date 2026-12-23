package dev.muffar.moneyfikasi.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.settings.component.SettingsGroup
import dev.muffar.moneyfikasi.settings.component.SettingsItem
import dev.muffar.moneyfikasi.settings.component.SettingsTopBar
import dev.muffar.moneyfikasi.settings.component.ThemeModePicker

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onEvent: (SettingsEvent) -> Unit,
    onWalletsClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onRecurringClick: () -> Unit,
    onBillRemindersClick: () -> Unit,
    onDebtsClick: () -> Unit,
    onBackupRestoreClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            SettingsTopBar(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) {
        Column(
            modifier = modifier
                .padding(it)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            SettingsGroup(title = stringResource(R.string.settings_money)) {
                SettingsItem(
                    title = stringResource(R.string.wallets),
                    description = stringResource(R.string.wallets_description),
                    icon = painterResource(id = R.drawable.ic_wallet),
                    onClick = onWalletsClick
                )
                ItemDivider()
                SettingsItem(
                    title = stringResource(R.string.categories),
                    description = stringResource(R.string.categories_description),
                    icon = painterResource(id = R.drawable.ic_category),
                    onClick = onCategoriesClick
                )
                ItemDivider()
                SettingsItem(
                    title = stringResource(R.string.recurring_transactions),
                    description = stringResource(R.string.recurring_transactions_description),
                    icon = rememberVectorPainter(Icons.Rounded.EventRepeat),
                    onClick = onRecurringClick
                )
                ItemDivider()
                SettingsItem(
                    title = stringResource(R.string.bill_reminders),
                    description = stringResource(R.string.bill_reminders_description),
                    icon = rememberVectorPainter(Icons.Rounded.Notifications),
                    onClick = onBillRemindersClick
                )
                ItemDivider()
                SettingsItem(
                    title = stringResource(R.string.debts),
                    description = stringResource(R.string.debts_description),
                    icon = rememberVectorPainter(Icons.Rounded.Handshake),
                    onClick = onDebtsClick
                )
            }
            SettingsGroup(title = stringResource(R.string.settings_appearance)) {
                ThemeModePicker(
                    selected = state.themeMode,
                    onSelect = { mode -> onEvent(SettingsEvent.OnThemeModeSelect(mode)) }
                )
            }
            SettingsGroup(title = stringResource(R.string.settings_data)) {
                SettingsItem(
                    title = stringResource(R.string.backup_restore),
                    description = stringResource(R.string.backup_restore_description),
                    icon = painterResource(id = R.drawable.ic_restore_backup),
                    onClick = onBackupRestoreClick
                )
            }
        }
    }
}

/** Lines up with the text, past the icon. */
@Composable
private fun ItemDivider() {
    HorizontalDivider(modifier = Modifier.padding(start = 70.dp, end = 16.dp))
}
