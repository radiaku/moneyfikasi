package dev.muffar.moneyfikasi.statistic.main.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.EmptyDataList
import dev.muffar.moneyfikasi.common_ui.component.TransactionPieChart
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.statistic.main.CategoryTotal

@Composable
fun TransactionStatisticContent(
    modifier: Modifier = Modifier,
    totals: List<CategoryTotal>,
    onClick: (Category) -> Unit,
) {
    if (totals.isEmpty()) {
        EmptyDataList(
            painter = painterResource(id = R.drawable.ic_empty_transactions),
            description = stringResource(id = R.string.no_transactions)
        )
        return
    }

    val ctx = LocalContext.current
    val total = totals.sumOf { it.amount }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            TransactionPieChart(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                valueColor = ctx.getColor(R.color.white),
                amounts = totals.associate { it.category to it.amount }
            )
        }

        items(totals) { item ->
            StatisticTransactionItem(
                modifier = Modifier
                    .clickable { onClick(item.category) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                total = item,
                percentage = item.amount / total
            )
        }
    }
}
