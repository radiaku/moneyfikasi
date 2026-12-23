package dev.muffar.moneyfikasi.domain.appearance

import kotlinx.coroutines.flow.Flow

interface AppearanceRepository {
    /** [ThemeMode.SYSTEM] until the user picks one. */
    fun getThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
