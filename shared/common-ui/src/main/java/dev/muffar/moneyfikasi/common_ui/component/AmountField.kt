package dev.muffar.moneyfikasi.common_ui.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.utils.filterAmount

/** An amount of money, which gets its thousands separators while typing. */
@Composable
fun AmountField(
    modifier: Modifier = Modifier,
    label: String,
    amount: String,
    onAmountChange: (String) -> Unit,
) {
    CommonTextInput(
        modifier = modifier,
        value = TextFieldValue(amount, TextRange(amount.length)),
        onValueChange = { it.text.filterAmount()?.let(onAmountChange) },
        label = label,
        placeholder = stringResource(R.string.enter_amount),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Number
        )
    )
}
