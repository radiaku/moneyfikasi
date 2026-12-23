package dev.muffar.moneyfikasi.domain.appearance

class SetThemeMode(
    private val repository: AppearanceRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
