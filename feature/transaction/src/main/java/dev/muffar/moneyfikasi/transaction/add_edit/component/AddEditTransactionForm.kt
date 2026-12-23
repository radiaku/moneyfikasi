package dev.muffar.moneyfikasi.transaction.add_edit.component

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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Checkbox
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
fun AddEditTransactionForm(
    modifier: Modifier = Modifier,
    type: TransactionType,
    isEdit: Boolean,
    isRecurring: Boolean,
    name: String,
    hasEnd: Boolean,
    totalPayments: String,
    dayOfMonth: Int,
    amount: String,
    note: String,
    category: Category,
    wallet: Wallet,
    date: String,
    time: String,
    onTypeChange: (TransactionType) -> Unit,
    onRecurringChange: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onHasEndChange: (Boolean) -> Unit,
    onTotalPaymentsChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onCategoryClick: () -> Unit,
    onWalletClick: () -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    Column(modifier = modifier) {
        TabRow(selectedTabIndex = selectableTypes.indexOf(type), divider = {}) {
            selectableTypes.forEach { item ->
                val selected = item == type
                // The type of an existing transaction is locked: the wallet balance math on
                // save assumes it did not change.
                Tab(
                    selected = selected,
                    enabled = !isEdit,
                    onClick = { onTypeChange(item) }
                ) {
                    Text(
                        text = stringResource(
                            if (item == TransactionType.INCOME) R.string.income else R.string.expense
                        ),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (!isEdit) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isRecurring, onCheckedChange = onRecurringChange)
                Text(
                    text = stringResource(R.string.recurring_repeat_every_month),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (isRecurring) {
            CommonTextInput(
                modifier = Modifier.fillMaxWidth(),
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.name),
                placeholder = stringResource(R.string.recurring_name_placeholder),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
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
        CommonTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = note,
            onValueChange = onNoteChange,
            label = stringResource(R.string.note),
            placeholder = stringResource(R.string.enter_note),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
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
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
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
        Row {
            CommonTextInput(
                modifier = if (isRecurring) Modifier.weight(1f) else Modifier.weight(0.6f),
                value = date,
                onValueChange = {},
                label = stringResource(
                    if (isRecurring) R.string.recurring_first_payment_date else R.string.date
                ),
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
            // Repeating payments are recorded at 00:00, so there is no time to pick.
            if (!isRecurring) {
                Spacer(modifier = Modifier.width(16.dp))
                CommonTextInput(
                    modifier = Modifier.weight(0.4f),
                    value = time,
                    onValueChange = {},
                    label = stringResource(R.string.time),
                    placeholder = stringResource(R.string.select_time),
                    isClickable = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = stringResource(R.string.select_time),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onTimeClick
                )
            }
        }
        if (isRecurring) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.recurring_repeats_helper, dayOfMonth),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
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
            }
        }
    }
}
