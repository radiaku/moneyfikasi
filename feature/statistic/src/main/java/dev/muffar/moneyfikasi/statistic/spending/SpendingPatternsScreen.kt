package dev.muffar.moneyfikasi.statistic.spending

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.common_ui.component.EmptyDataList
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.statistic.spending.component.CategoryChangesSection
import dev.muffar.moneyfikasi.statistic.spending.component.CountedCategoriesSheet
import dev.muffar.moneyfikasi.statistic.spending.component.MonthsSection
import dev.muffar.moneyfikasi.statistic.spending.component.SpendingNote
import dev.muffar.moneyfikasi.statistic.spending.component.ThisMonthSection
import dev.muffar.moneyfikasi.statistic.spending.component.WeekdaysSection

@Composable
fun SpendingPatternsScreen(
    modifier: Modifier = Modifier,
    state: SpendingPatternsState,
    onEvent: (SpendingPatternsEvent) -> Unit,
    onBackClick: () -> Unit,
) {
    var isChoosingCategories by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.spending_patterns),
                onBackClick = onBackClick,
                action = {
                    if (state.categories.isNotEmpty()) {
                        IconButton(onClick = { isChoosingCategories = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_filter),
                                contentDescription = stringResource(R.string.spending_categories),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            )
        }
    ) {
        val patterns = state.patterns ?: return@Scaffold

        if (patterns.hasSpending) {
            Column(
                modifier = modifier
                    .padding(it)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val leftOut = state.categories.filter { category -> category.id in state.leftOut }
                if (leftOut.isNotEmpty()) {
                    SpendingNote(
                        text = stringResource(
                            R.string.spending_left_out,
                            leftOut.joinToString { category -> category.name }
                        )
                    )
                }
                ThisMonthSection(patterns)
                CategoryChangesSection(patterns)
                MonthsSection(patterns)
                WeekdaysSection(patterns)
            }
        } else {
            EmptyDataList(
                painter = painterResource(R.drawable.ic_empty_transactions),
                description = stringResource(R.string.spending_nothing)
            )
        }

        if (isChoosingCategories) {
            CountedCategoriesSheet(
                categories = state.categories,
                leftOut = state.leftOut,
                onToggle = { category ->
                    onEvent(SpendingPatternsEvent.OnCategoryToggle(category))
                },
                onClose = { isChoosingCategories = false }
            )
        }
    }
}
