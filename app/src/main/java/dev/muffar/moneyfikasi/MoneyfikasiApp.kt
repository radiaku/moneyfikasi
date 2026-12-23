package dev.muffar.moneyfikasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.navigation.MainBottomNav
import dev.muffar.moneyfikasi.navigation.Screen
import dev.muffar.moneyfikasi.transaction.add_edit.navigation.toAddEditTransactionScreen
import java.util.UUID

@Composable
fun MoneyfikasiApp(
    navController: NavHostController,
    billToOpen: UUID?,
    onBillOpened: () -> Unit,
) {
    val mainRoute = listOf(
        Screen.Transactions.route,
        Screen.Search.route,
        Screen.Statistic.route,
        Screen.Settings.route,
    )

    val navigationBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navigationBackStackEntry?.destination?.route
    val isBottomNavVisible = mainRoute.contains(currentRoute)

    Scaffold(
        bottomBar = {
            if (isBottomNavVisible) {
                MainBottomNav(
                    navController = navController,
                    onAddClick = {
                        navController.toAddEditTransactionScreen(TransactionType.EXPENSE)
                    }
                )
            }
        },
    ) {
        Box(
            modifier = Modifier.padding(it)
        ) {
            RootNavigation(
                navController = navController,
                billToOpen = billToOpen,
                onBillOpened = onBillOpened
            )
        }
    }
}