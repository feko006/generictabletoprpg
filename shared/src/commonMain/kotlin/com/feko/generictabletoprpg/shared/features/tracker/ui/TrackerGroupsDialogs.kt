package com.feko.generictabletoprpg.shared.features.tracker.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.cancel
import com.feko.generictabletoprpg.confirm
import com.feko.generictabletoprpg.name
import com.feko.generictabletoprpg.shared.common.domain.model.IText
import com.feko.generictabletoprpg.shared.common.ui.components.AlertDialogBase
import com.feko.generictabletoprpg.shared.common.ui.components.ConfirmationDialog
import com.feko.generictabletoprpg.shared.common.ui.components.DialogButton
import com.feko.generictabletoprpg.shared.common.ui.components.DialogInputField
import com.feko.generictabletoprpg.shared.common.ui.components.DialogTitle
import com.feko.generictabletoprpg.shared.common.ui.components.OutlinedDialogButton
import com.feko.generictabletoprpg.shared.features.tracker.model.TrackedThingGroup
import org.jetbrains.compose.resources.stringResource

@Composable
fun TrackerGroupsAlertDialog(
    dialog: ITrackerGroupDialog,
    viewModel: TrackerGroupViewModel
) {
    when (dialog) {
        is ITrackerGroupDialog.DeleteDialog ->
            DeleteDialog(
                dialog.dialogTitle,
                onConfirm = { viewModel.deleteGroup(dialog.id) },
                onDialogDismissed = viewModel::dismissDialog
            )

        is ITrackerGroupDialog.EditDialog ->
            EditDialog(
                dialogState = dialog,
                onValueUpdate = viewModel::editDialogValueUpdated,
                onDialogDismiss = viewModel::dismissDialog,
                onConfirm = viewModel::insertOrUpdateGroup
            )

        ITrackerGroupDialog.None -> {}
    }
}

@Composable
fun DeleteDialog(
    dialogTitle: IText,
    onConfirm: () -> Unit,
    onDialogDismissed: () -> Unit
) {
    ConfirmationDialog(onConfirm, onDialogDismissed, dialogTitle.text())
}

@Composable
fun EditDialog(
    dialogState: ITrackerGroupDialog.EditDialog,
    onValueUpdate: (TrackedThingGroup) -> Unit,
    onDialogDismiss: () -> Unit,
    onConfirm: (TrackedThingGroup) -> Unit
) {
    AlertDialogBase(
        onDialogDismiss,
        dialogTitle = {
            DialogTitle(dialogState.dialogTitle.text())
        },
        dialogButtons = {
            DialogButton(
                stringResource(Res.string.confirm),
                onClick = {
                    onConfirm(dialogState.trackedThingGroup)
                    onDialogDismiss()
                },
                isEnabled = dialogState.trackedThingGroup.name.isNotEmpty(),
            )
            OutlinedDialogButton(stringResource(Res.string.cancel), onDialogDismiss)
        }
    ) {
        DialogInputField(
            dialogState.trackedThingGroup.name,
            stringResource(Res.string.name),
            onValueChange = { onValueUpdate(dialogState.trackedThingGroup.copy(name = it)) },
            onFormSubmit = {
                onConfirm(dialogState.trackedThingGroup)
                onDialogDismiss()
            },
            canSubmitForm = { it.isNotEmpty() },
            isInputFieldValid = { it.isNotEmpty() },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            autoFocus = true
        )
    }
}