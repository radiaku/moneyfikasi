package dev.muffar.moneyfikasi.domain.preferences

import dev.muffar.moneyfikasi.domain.preferences.PreferencesRepository

class IsBalanceVisible(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke() = preferencesRepository.isBalanceVisible()
}