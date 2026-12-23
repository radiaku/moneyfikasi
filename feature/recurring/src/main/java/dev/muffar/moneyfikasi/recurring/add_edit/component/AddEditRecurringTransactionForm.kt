package dev.muffar.moneyfikasi.recurring.add_edit.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonTextInput
import dev.muffar.moneyfikasi.common_ui.component.IconFieldButton
import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.transaction.TransactionType
import dev.muffar.moneyfikasi.domain.wallet.Wallet
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.filterAmount

private val selectableTypes = listOf(TransactionType.INCOME, TransactionType.EXPENSE)

@Composable
fun AddEditRecurringTransactionForm(
    modifier: Modifier = Modifier,
    type: TransactionType,
    name: String,
    amount: String,
    category: Category,
    wallet: Wallet,
    date: String,
    dayOfMonth: Int,
    hasEnd: Boolean,
    totalPayments: String,
    paidCount: Int,
    note: String,
    onTypeChange: (TransactionType) -> Unit,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategoryClick: () -> Unit,
    onWalletClick: () -> Unit,
    onDateClick: () -> Unit,
    onHasEndChange: (Boolean) -> Unit,
    onTotalPaymentsChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
) {
    Column(modifier = modifier) {
        TabRow(selectedTabIndex = selectableTypes.indexOf(type), divider = {}) {
            selectableTypes.forEach { item ->
                val selected = item == type
                Tab(selected = selected, onClick = { onTypeChange(item) }) {
                    Text(
                        text = stringResource(
                            if (item == TransactionType.INCOME) R.string.income else R.string.expense
                        ),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.name),
            placeholder = stringResource(R.string.recurring_name_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        Spacer(modifier = Modifier.height(16.dp))
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = TextFieldValue(amount, TextRange(amount.length)),
            onValueChange = { it.text.filterAmount()?.let(onAmountChange) },
            label = stringResource(R.string.amount),
            placeholder = stringResource(R.string.enter_amount),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Number
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CommonTextInput(
                modifier = Modifier.weight(1f),
                value = category.name,
                onValueChange = {},
                label = stringResource(R.string.category),
                placeholder = stringResource(R.string.select_category),
                isClickable = true,
                onClick = onCategoryClick
            )
            Spacer(modifier = Modifier.width(16.dp))
            IconFieldButton(
                icon = category.icon,
                color = category.color,
                showLabel = false,
                onIconClick = onCategoryClick
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CommonTextInput(
                modifier = Modifier.weight(1f),
                value = wallet.name,
                onValueChange = {},
                label = stringResource(R.string.wallet),
                placeholder = stringResource(R.string.select_wallet),
                isClickable = true,
                onClick = onWalletClick
            )
            Spacer(modifier = Modifier.width(16.dp))
            IconFieldButton(
                icon = wallet.icon,
                color = wallet.color,
                showLabel = false,
                onIconClick = onWalletClick
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = date,
            onValueChange = {},
            label = stringResource(R.string.recurring_next_payment_date),
            placeholder = stringResource(R.string.select_date),
            isClickable = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = stringResource(R.string.select_date),
                    modifier = Modifier.size(20.dp)
                )
            },
            onClick = onDateClick
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.recurring_repeats_helper, dayOfMonth),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.recurring_stops_after_payments),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Switch(checked = hasEnd, onCheckedChange = onHasEndChange)
        }
        if (hasEnd) {
            Spacer(modifier = Modifier.height(8.dp))
            CommonTextInput(
                modifier = Modifier.fillMaxWidth(),
                value = totalPayments,
                onValueChange = onTotalPaymentsChange,
                label = stringResource(R.string.recurring_number_of_payments),
                placeholder = stringResource(R.string.recurring_enter_number_of_payments),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Number
                )
            )
            if (paidCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.recurring_already_paid, paidCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = note,
            onValueChange = onNoteChange,
            label = stringResource(R.string.note),
            placeholder = stringResource(R.string.enter_note),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
    }
}
