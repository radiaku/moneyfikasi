package dev.muffar.moneyfikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.muffar.moneyfikasi.domain.appearance.AppearanceUseCases
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
    appearanceUseCases: AppearanceUseCases,
) : ViewModel() {

    /** Null until the saved setting has been read. */
    val themeMode: StateFlow<ThemeMode?> = appearanceUseCases.getThemeMode()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
