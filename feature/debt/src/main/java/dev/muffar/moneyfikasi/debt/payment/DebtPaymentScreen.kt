package dev.muffar.moneyfikasi.debt.payment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.muffar.moneyfikasi.common_ui.component.CommonAlertDialog
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.debt.component.WideButton
import dev.muffar.moneyfikasi.debt.payment.component.DebtPaymentForm
import dev.muffar.moneyfikasi.debt.payment.component.DebtPaymentSheetContent
import dev.muffar.moneyfikasi.resource.R
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtPaymentScreen(
    modifier: Modifier = Modifier,
    state: DebtPaymentState,
    eventFlow: SharedFlow<DebtPaymentViewModel.UiEvent>,
    onEvent: (DebtPaymentEvent) -> Unit,
    onAddWallet: () -> Unit,
    onBackClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(eventFlow) {
        eventFlow.collectLatest {
            when (it) {
                is DebtPaymentViewModel.UiEvent.Done -> onBackClick()
                is DebtPaymentViewModel.UiEvent.ShowMessage ->
                    snackbarHostState.showSnackbar(it.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CommonTopAppBar(
                title = stringResource(R.string.debt_payment),
                onBackClick = onBackClick,
                action = {
                    if (state.isEdit) {
                        IconButton(
                            onClick = { onEvent(DebtPaymentEvent.OnShowDeleteAlert(true)) }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.debt_delete_payment)
                            )
                        }
                    }
                }
            )
        }
    ) {
        val debt = state.debt ?: return@Scaffold

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = it.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
        ) {
            DebtPaymentForm(debt = debt, state = state, onEvent = onEvent)
            Spacer(modifier = Modifier.height(32.dp))
            WideButton(
                text = stringResource(R.string.save),
                onClick = { onEvent(DebtPaymentEvent.OnSave) }
            )
        }

        val dismissSheet = { onEvent(DebtPaymentEvent.OnShowSheet(null)) }
        state.sheet?.let { sheet ->
            ModalBottomSheet(onDismissRequest = dismissSheet, sheetState = sheetState) {
                DebtPaymentSheetContent(
                    sheet = sheet,
                    state = state,
                    onEvent = onEvent,
                    onDismiss = dismissSheet,
                    onAddWallet = onAddWallet
                )
            }
        }

        if (state.showDeleteAlert) {
            CommonAlertDialog(
                title = stringResource(R.string.debt_delete_payment),
                message = stringResource(R.string.debt_delete_payment_confirmation),
                positiveText = stringResource(R.string.delete),
                negativeText = stringResource(R.string.cancel),
                onDismiss = { onEvent(DebtPaymentEvent.OnShowDeleteAlert(false)) },
                onConfirm = {
                    onEvent(DebtPaymentEvent.OnShowDeleteAlert(false))
                    onEvent(DebtPaymentEvent.OnDelete)
                }
            )
        }
    }
}
