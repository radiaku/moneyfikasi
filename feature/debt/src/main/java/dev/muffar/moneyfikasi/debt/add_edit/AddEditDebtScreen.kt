package dev.muffar.moneyfikasi.debt.add_edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import dev.muffar.moneyfikasi.common_ui.component.CommonTopAppBar
import dev.muffar.moneyfikasi.debt.add_edit.component.AddEditDebtForm
import dev.muffar.moneyfikasi.debt.add_edit.component.AddEditDebtSheetContent
import dev.muffar.moneyfikasi.debt.component.WideButton
import dev.muffar.moneyfikasi.resource.R
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDebtScreen(
    modifier: Modifier = Modifier,
    state: AddEditDebtState,
    eventFlow: SharedFlow<AddEditDebtViewModel.UiEvent>,
    onEvent: (AddEditDebtEvent) -> Unit,
    onAddWallet: () -> Unit,
    onBackClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(eventFlow) {
        eventFlow.collectLatest {
            when (it) {
                is AddEditDebtViewModel.UiEvent.Done -> onBackClick()
                is AddEditDebtViewModel.UiEvent.ShowMessage ->
                    snackbarHostState.showSnackbar(it.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CommonTopAppBar(
                title = stringResource(if (state.isEdit) R.string.debt_edit else R.string.debt_add),
                onBackClick = onBackClick
            )
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = it.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
        ) {
            AddEditDebtForm(state = state, onEvent = onEvent)
            Spacer(modifier = Modifier.height(32.dp))
            WideButton(
                text = stringResource(R.string.save),
                onClick = { onEvent(AddEditDebtEvent.OnSave) }
            )
        }

        val dismissSheet = { onEvent(AddEditDebtEvent.OnShowSheet(null)) }
        state.sheet?.let { sheet ->
            ModalBottomSheet(onDismissRequest = dismissSheet, sheetState = sheetState) {
                AddEditDebtSheetContent(
                    sheet = sheet,
                    state = state,
                    onEvent = onEvent,
                    onDismiss = dismissSheet,
                    onAddWallet = onAddWallet
                )
            }
        }
    }
}
