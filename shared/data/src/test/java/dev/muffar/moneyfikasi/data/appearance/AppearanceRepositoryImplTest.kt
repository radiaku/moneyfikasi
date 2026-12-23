package dev.muffar.moneyfikasi.data.appearance

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import dev.muffar.moneyfikasi.domain.appearance.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceRepositoryImplTest {

    @Test
    fun `follows the phone until the user picks a theme`() {
        assertEquals(ThemeMode.SYSTEM, themeStoredIn(InMemoryDataStore()))
    }

    @Test
    fun `remembers the theme the user picked`() {
        val dataStore = InMemoryDataStore()
        ThemeMode.entries.forEach { mode ->
            runBlocking { AppearanceRepositoryImpl(dataStore).setThemeMode(mode) }
            assertEquals(mode, themeStoredIn(dataStore))
        }
    }

    @Test
    fun `follows the phone when the stored theme is unknown`() {
        val dataStore = InMemoryDataStore(
            preferencesOf(AppearanceRepositoryImpl.THEME_MODE to "SEPIA")
        )
        assertEquals(ThemeMode.SYSTEM, themeStoredIn(dataStore))
    }

    private fun themeStoredIn(dataStore: DataStore<Preferences>) =
        runBlocking { AppearanceRepositoryImpl(dataStore).getThemeMode().first() }
}

private class InMemoryDataStore(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {
    private val stored = MutableStateFlow(initial)

    override val data: Flow<Preferences> = stored

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences = transform(stored.value).also { stored.value = it }
}
