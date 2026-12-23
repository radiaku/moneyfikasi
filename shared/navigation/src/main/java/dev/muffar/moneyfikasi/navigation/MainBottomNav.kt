package dev.muffar.moneyfikasi.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.muffar.moneyfikasi.resource.R

private enum class MainTab(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
) {
    HOME(Screen.Transactions.route, R.string.home_menu, Icons.Rounded.Home),
    SEARCH(Screen.Search.route, R.string.search_menu, Icons.Rounded.Search),
    STATISTIC(Screen.Statistic.route, R.string.statistic_menu, Icons.Rounded.BarChart),
    SETTINGS(Screen.Settings.route, R.string.settings_menu, Icons.Rounded.Settings),
}

/** The four main screens, with the add button in the middle so it's within reach on all of them. */
@Composable
fun MainBottomNav(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    onAddClick: () -> Unit,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    @Composable
    fun Tab(tab: MainTab, modifier: Modifier) {
        MainTabItem(
            modifier = modifier,
            tab = tab,
            isSelected = tab.route == currentRoute,
            onClick = { navController.toMainTab(tab) }
        )
    }

    // The colour also fills the area behind the phone's own buttons.
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
                    .height(68.dp)
                    .padding(horizontal = 4.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Tab(MainTab.HOME, Modifier.weight(1f))
                Tab(MainTab.SEARCH, Modifier.weight(1f))
                AddButton(modifier = Modifier.weight(1f), onClick = onAddClick)
                Tab(MainTab.STATISTIC, Modifier.weight(1f))
                Tab(MainTab.SETTINGS, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MainTabItem(
    modifier: Modifier,
    tab: MainTab,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 30.dp)
                .background(
                    if (isSelected) colors.primaryContainer else Color.Transparent,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = stringResource(tab.label),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AddButton(
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(52.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.create_transaction),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private fun NavHostController.toMainTab(tab: MainTab) {
    if (currentDestination?.route == tab.route) return
    navigate(tab.route) {
        popUpTo(Screen.Transactions.route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
