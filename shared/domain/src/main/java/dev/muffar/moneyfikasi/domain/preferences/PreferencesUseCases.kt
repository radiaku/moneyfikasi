package dev.muffar.moneyfikasi.domain.preferences

data class PreferencesUseCases(
    val isBalanceVisible: IsBalanceVisible,
    val setBalanceVisibility: SetBalanceVisibility
)
