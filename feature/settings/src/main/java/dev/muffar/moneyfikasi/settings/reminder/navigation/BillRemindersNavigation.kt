package dev.muffar.moneyfikasi.settings.reminder.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.settings.reminder.BillRemindersScreen
import dev.muffar.moneyfikasi.settings.reminder.BillRemindersViewModel

fun NavGraphBuilder.billRemindersNavigation(
    navigateBack: () -> Unit,
) {
    composable(route = Screen.BillReminders.route) {
        val viewModel = hiltViewModel<BillRemindersViewModel>()
        val settings by viewModel.settings.collectAsState()

        BillRemindersScreen(
            settings = settings,
            onEvent = viewModel::onEvent,
            onBackClick = navigateBack
        )
    }
}

fun NavController.toBillRemindersScreen() {
    navigate(Screen.BillReminders.route)
}
