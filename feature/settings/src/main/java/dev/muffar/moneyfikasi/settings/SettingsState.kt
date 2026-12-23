package dev.muffar.moneyfikasi.settings

import dev.muffar.moneyfikasi.domain.appearance.ThemeMode

data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
