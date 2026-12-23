package dev.muffar.moneyfikasi.settings.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.settings.SettingsScreen
import dev.muffar.moneyfikasi.settings.SettingsViewModel
import dev.muffar.moneyfikasi.settings.reminder.navigation.billRemindersNavigation

fun NavGraphBuilder.settingsNavGraph(
    navigateToWallets: () -> Unit,
    navigateToCategories: () -> Unit,
    navigateToRecurring: () -> Unit,
    navigateToBillReminders: () -> Unit,
    navigateToDebts: () -> Unit,
    navigateToBackupRestore: () -> Unit,
    navigateBack: () -> Unit,
) {
    composable(route = Screen.Settings.route) {
        val viewModel = hiltViewModel<SettingsViewModel>()
        val state by viewModel.state.collectAsState()

        SettingsScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onWalletsClick = navigateToWallets,
            onCategoriesClick = navigateToCategories,
            onRecurringClick = navigateToRecurring,
            onBillRemindersClick = navigateToBillReminders,
            onDebtsClick = navigateToDebts,
            onBackupRestoreClick = navigateToBackupRestore
        )
    }

    billRemindersNavigation(navigateBack = navigateBack)
}
