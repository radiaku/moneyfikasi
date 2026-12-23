package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CategoryFilterItem
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.resource.R
import java.util.UUID

/** A ticked category counts. The figures behind the sheet change right away. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountedCategoriesSheet(
    categories: List<Category>,
    leftOut: Set<UUID>,
    onToggle: (Category) -> Unit,
    onClose: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = stringResource(R.string.spending_categories),
            style = MaterialTheme.typography.titleLarge
        )
        SpendingNote(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            text = stringResource(R.string.spending_categories_note)
        )
        LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
            items(categories, key = { it.id }) { category ->
                CategoryFilterItem(
                    category = category,
                    isSelect = category.id !in leftOut,
                    onSelect = onToggle
                )
            }
        }
    }
}
