package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** One day of a transactions list: a header that stays visible while the day scrolls, then its rows. */
@OptIn(ExperimentalFoundationApi::class)
fun <T> LazyListScope.transactionDay(
    items: List<T>,
    key: (T) -> Any,
    header: @Composable () -> Unit,
    row: @Composable (T) -> Unit,
) {
    stickyHeader { header() }
    transactionRows(items, key, row)
}

/** The rows of a transactions list, with a line between them. */
fun <T> LazyListScope.transactionRows(
    items: List<T>,
    key: (T) -> Any,
    row: @Composable (T) -> Unit,
) {
    itemsIndexed(
        items = items,
        key = { _, item -> key(item) }
    ) { index, item ->
        if (index > 0) {
            HorizontalDivider(
                // Lines up with the text, past the icon.
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(start = 70.dp, end = 16.dp)
            )
        }
        row(item)
    }
}
