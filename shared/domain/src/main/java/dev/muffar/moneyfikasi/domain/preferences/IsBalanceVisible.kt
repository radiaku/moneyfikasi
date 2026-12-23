package dev.muffar.moneyfikasi.domain.preferences

class IsBalanceVisible(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke() = preferencesRepository.isBalanceVisible()
}