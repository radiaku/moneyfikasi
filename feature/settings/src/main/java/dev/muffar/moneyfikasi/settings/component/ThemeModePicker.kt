package dev.muffar.moneyfikasi.settings.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.SegmentedPicker
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import dev.muffar.moneyfikasi.resource.R

@Composable
fun ThemeModePicker(
    modifier: Modifier = Modifier,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleMedium
        )
        SegmentedPicker(
            modifier = Modifier.padding(vertical = 8.dp),
            options = ThemeMode.entries,
            selected = selected,
            label = { stringResource(it.label) },
            onSelect = onSelect
        )
        Text(
            text = stringResource(R.string.theme_system_helper),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@get:StringRes
private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
