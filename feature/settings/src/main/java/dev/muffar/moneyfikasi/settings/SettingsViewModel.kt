package dev.muffar.moneyfikasi.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.appearance.AppearanceUseCases
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appearanceUseCases: AppearanceUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        loadThemeMode()
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnThemeModeSelect -> onThemeModeSelect(event.mode)
        }
    }

    private fun loadThemeMode() {
        viewModelScope.launch {
            appearanceUseCases.getThemeMode().collectLatest { mode ->
                _state.update { it.copy(themeMode = mode) }
            }
        }
    }

    private fun onThemeModeSelect(mode: ThemeMode) {
        viewModelScope.launch { appearanceUseCases.setThemeMode(mode) }
    }
}
