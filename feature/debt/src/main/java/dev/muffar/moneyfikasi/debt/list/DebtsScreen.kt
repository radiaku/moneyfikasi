package dev.muffar.moneyfikasi.debt.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonAddButton
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.common_ui.component.EmptyDataList
import dev.muffar.moneyfikasi.debt.list.component.DebtItem
import dev.muffar.moneyfikasi.debt.list.component.DebtTotals
import dev.muffar.moneyfikasi.resource.R
import java.util.UUID

@Composable
fun DebtsScreen(
    modifier: Modifier = Modifier,
    state: DebtsState,
    onAddClick: () -> Unit,
    onDebtClick: (UUID) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.debts),
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            CommonAddButton(
                contentDescription = stringResource(R.string.debt_add),
                onClick = onAddClick
            )
        }
    ) {
        val debts = state.debts ?: return@Scaffold
        if (debts.isEmpty()) {
            EmptyDataList(
                painter = painterResource(id = R.drawable.ic_empty_transactions),
                description = stringResource(id = R.string.no_debts)
            )
            return@Scaffold
        }
        LazyColumn(
            modifier = modifier.padding(it),
            // Room at the end, so the add button never covers the last debt.
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                DebtTotals(youOwe = state.youOwe, owedToYou = state.owedToYou)
            }
            items(items = debts, key = { debt -> debt.id }) { debt ->
                DebtItem(debt = debt, onClick = { onDebtClick(debt.id) })
            }
        }
    }
}
