package dev.muffar.moneyfikasi.data.appearance

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.muffar.moneyfikasi.domain.appearance.AppearanceRepository
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppearanceRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : AppearanceRepository {

    override fun getThemeMode(): Flow<ThemeMode> = dataStore.data.map { preferences ->
        ThemeMode.entries.find { it.name == preferences[THEME_MODE] } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    internal companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
