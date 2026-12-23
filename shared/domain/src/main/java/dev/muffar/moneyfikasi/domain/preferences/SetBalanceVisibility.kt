package dev.muffar.moneyfikasi.domain.preferences

class SetBalanceVisibility(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(isVisible: Boolean) =
        preferencesRepository.setBalanceVisibility(isVisible)
}