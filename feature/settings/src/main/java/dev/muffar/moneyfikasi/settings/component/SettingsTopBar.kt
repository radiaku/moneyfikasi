package dev.muffar.moneyfikasi.settings.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.muffar.moneyfikasi.resource.R

@Composable
fun SettingsTopBar(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.settings_menu),
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
    )
}
