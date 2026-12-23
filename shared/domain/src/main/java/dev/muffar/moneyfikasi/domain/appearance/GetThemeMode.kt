package dev.muffar.moneyfikasi.domain.appearance

import kotlinx.coroutines.flow.Flow

class GetThemeMode(
    private val repository: AppearanceRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = repository.getThemeMode()
}
