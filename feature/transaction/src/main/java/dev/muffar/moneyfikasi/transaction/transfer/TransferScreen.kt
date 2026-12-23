package dev.muffar.moneyfikasi.transaction.transfer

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
import dev.muffar.moneyfikasi.resource.R
import dev.muffar.moneyfikasi.transaction.add_edit.component.AddEditTransactionButton
import dev.muffar.moneyfikasi.transaction.transfer.component.TransferForm
import dev.muffar.moneyfikasi.transaction.transfer.component.TransferSheetContent
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest

/** [typeTabs] is shown above the form when adding, to switch to an income or expense. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    modifier: Modifier = Modifier,
    state: TransferState,
    eventFlow: SharedFlow<TransferViewModel.UiEvent>,
    onEvent: (TransferEvent) -> Unit,
    onBackClick: () -> Unit,
    onAddWallet: () -> Unit,
    onAddCategory: () -> Unit,
    typeTabs: @Composable () -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(eventFlow) {
        eventFlow.collectLatest {
            when (it) {
                is TransferViewModel.UiEvent.Done -> onBackClick()
                is TransferViewModel.UiEvent.ShowMessage ->
                    snackbarHostState.showSnackbar(it.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CommonTopAppBar(
                title = stringResource(
                    if (state.isEdit) R.string.transfer else R.string.create_transaction
                ),
                onBackClick = onBackClick,
                action = {
                    if (state.isEdit) {
                        IconButton(onClick = { onEvent(TransferEvent.OnShowDeleteAlert(true)) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.delete_transfer)
                            )
                        }
                    }
                }
            )
        },
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = it.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
        ) {
            typeTabs()
            Spacer(modifier = Modifier.height(16.dp))
            TransferForm(state = state, onEvent = onEvent)
            Spacer(modifier = Modifier.height(32.dp))
            AddEditTransactionButton(onCreate = { onEvent(TransferEvent.OnSave) })
        }

        val dismissSheet = { onEvent(TransferEvent.OnShowSheet(null)) }
        state.sheet?.let { sheet ->
            ModalBottomSheet(onDismissRequest = dismissSheet, sheetState = sheetState) {
                TransferSheetContent(
                    sheet = sheet,
                    state = state,
                    onEvent = onEvent,
                    onDismiss = dismissSheet,
                    onAddWallet = onAddWallet,
                    onAddCategory = onAddCategory
                )
            }
        }

        if (state.showDeleteAlert) {
            CommonAlertDialog(
                title = stringResource(R.string.delete_transfer),
                message = stringResource(R.string.delete_transfer_confirmation),
                positiveText = stringResource(R.string.delete),
                negativeText = stringResource(R.string.cancel),
                onDismiss = { onEvent(TransferEvent.OnShowDeleteAlert(false)) },
                onConfirm = {
                    onEvent(TransferEvent.OnShowDeleteAlert(false))
                    onEvent(TransferEvent.OnDelete)
                }
            )
        }
    }
}
