package com.feko.generictabletoprpg.shared.features.encounter.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.ImeAction
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.confirm
import com.feko.generictabletoprpg.delete_dialog_title
import com.feko.generictabletoprpg.name
import com.feko.generictabletoprpg.shared.common.ui.components.AlertDialogBase
import com.feko.generictabletoprpg.shared.common.ui.components.ConfirmationDialog
import com.feko.generictabletoprpg.shared.common.ui.components.DialogButton
import com.feko.generictabletoprpg.shared.common.ui.components.DialogInputField
import com.feko.generictabletoprpg.shared.common.ui.components.DialogTitle
import com.feko.generictabletoprpg.shared.features.encounter.EncounterEntity
import org.jetbrains.compose.resources.stringResource

@Composable
fun EncounterListAlertDialog(viewModel: EncounterListViewModel) {
    val dialog by viewModel.dialog.collectAsState(IEncounterListDialog.None)
    EncounterListAlertDialog(dialog, viewModel)
}

@Composable
private fun EncounterListAlertDialog(
    dialog: IEncounterListDialog,
    viewModel: EncounterListViewModel
) {
    when (dialog) {
        is IEncounterListDialog.EditDialog ->
            EditDialog(
                dialog,
                onValueUpdate = viewModel::editDialogValueUpdated,
                onConfirm = viewModel::insertOrUpdate,
                onDismiss = viewModel::dismissDialog
            )

        is IEncounterListDialog.DeleteDialog ->
            ConfirmDeletionDialog(dialog, viewModel::delete, viewModel::dismissDialog)

        IEncounterListDialog.None -> Unit
    }
}

@Composable
fun EditDialog(
    dialog: IEncounterListDialog.EditDialog,
    onValueUpdate: (EncounterEntity) -> Unit,
    onConfirm: (EncounterEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val canConfirmEditOperation = dialog.item.name.isNotBlank()
    AlertDialogBase(
        onDismiss,
        screenHeight = 0.6f,
        dialogTitle = { DialogTitle(dialog.dialogTitle.text()) },
        dialogButtons = {
            DialogButton(
                stringResource(Res.string.confirm),
                onClick = {
                    onConfirm(dialog.item)
                    onDismiss()
                },
                isEnabled = canConfirmEditOperation
            )
        }) {
        val onFormSubmit = {
            if (canConfirmEditOperation) {
                onConfirm(dialog.item)
                onDismiss()
            }
        }
        DialogInputField(
            dialog.item.name,
            stringResource(Res.string.name),
            onValueChange = {
                onValueUpdate(dialog.item.copy(name = it))
            },
            onFormSubmit = onFormSubmit,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            autoFocus = true
        )
    }
}

@Composable
private fun ConfirmDeletionDialog(
    dialog: IEncounterListDialog.DeleteDialog,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    ConfirmationDialog(
        onConfirm = { onConfirm(dialog.id) },
        onDialogDismiss = onDismiss,
        stringResource(Res.string.delete_dialog_title)
    )
}