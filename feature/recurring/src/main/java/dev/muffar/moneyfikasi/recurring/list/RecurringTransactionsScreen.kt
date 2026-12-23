package dev.muffar.moneyfikasi.recurring.list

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
import dev.muffar.moneyfikasi.recurring.list.component.RecurringTransactionItem
import dev.muffar.moneyfikasi.resource.R
import java.util.UUID

@Composable
fun RecurringTransactionsScreen(
    modifier: Modifier = Modifier,
    state: RecurringTransactionsState,
    onAddClick: () -> Unit,
    onItemClick: (UUID) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.recurring_transactions),
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            CommonAddButton(
                onClick = onAddClick
            )
        }
    ) {
        if (state.recurringTransactions.isNotEmpty()) {
            LazyColumn(
                modifier = modifier.padding(it),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = state.recurringTransactions,
                    key = { recurring -> recurring.id }
                ) { recurring ->
                    RecurringTransactionItem(
                        recurring = recurring,
                        onClick = { onItemClick(recurring.id) }
                    )
                }
            }
        } else {
            EmptyDataList(
                painter = painterResource(id = R.drawable.ic_empty_transactions),
                description = stringResource(id = R.string.no_recurring_transactions)
            )
        }
    }
}
