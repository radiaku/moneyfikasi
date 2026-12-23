package dev.muffar.moneyfikasi.settings

import dev.muffar.moneyfikasi.domain.appearance.ThemeMode

sealed class SettingsEvent {
    data class OnThemeModeSelect(val mode: ThemeMode) : SettingsEvent()
}
