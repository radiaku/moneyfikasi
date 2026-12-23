package dev.muffar.moneyfikasi.statistic.spending.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.statistic.spending.SpendingPatternsScreen
import dev.muffar.moneyfikasi.statistic.spending.SpendingPatternsViewModel

fun NavGraphBuilder.spendingPatternsNavigation(
    onNavigateBack: () -> Unit,
) {
    composable(Screen.SpendingPatterns.route) {
        val viewModel = hiltViewModel<SpendingPatternsViewModel>()
        val state by viewModel.state.collectAsState()

        SpendingPatternsScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onBackClick = onNavigateBack
        )
    }
}

fun NavController.toSpendingPatternsScreen() {
    navigate(Screen.SpendingPatterns.route)
}
