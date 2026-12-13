package com.feko.generictabletoprpg.shared.features.tracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.delete
import com.feko.generictabletoprpg.edit
import com.feko.generictabletoprpg.export
import com.feko.generictabletoprpg.shared.common.domain.model.INamed
import com.feko.generictabletoprpg.shared.common.domain.model.IText.StringResourceText.Companion.asText
import com.feko.generictabletoprpg.shared.common.ui.RootDestinations
import com.feko.generictabletoprpg.shared.common.ui.components.AddFABButton
import com.feko.generictabletoprpg.shared.common.ui.components.GttrpgContextMenu
import com.feko.generictabletoprpg.shared.common.ui.components.GttrpgTopAppBar
import com.feko.generictabletoprpg.shared.common.ui.components.SearchableLazyItems
import com.feko.generictabletoprpg.shared.common.ui.components.ToastMessage
import com.feko.generictabletoprpg.shared.common.ui.components.deleteIcon
import com.feko.generictabletoprpg.shared.common.ui.components.editIcon
import com.feko.generictabletoprpg.shared.common.ui.components.sendToMobileIcon
import com.feko.generictabletoprpg.shared.common.ui.viewmodel.AppViewModel
import com.feko.generictabletoprpg.shared.features.tracker.model.TrackedThingGroup
import com.feko.generictabletoprpg.tracker_title
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.compose.SaverResultLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFileSaverLauncher
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TrackerGroupsScreen(
    appViewModel: AppViewModel,
    onNavigationIconClick: () -> Unit,
    onNavigateToTrackerScreen: (Long, String) -> Unit
) {
    val viewModel: TrackerGroupViewModel = koinViewModel()
    val coroutineScope = rememberCoroutineScope()
    val fileSaverLauncher =
        rememberFileSaverLauncher(FileKitDialogSettings.createDefault()) { file ->
            coroutineScope.launch { viewModel.onFileSaveLocationSelected(file) }
        }
    appViewModel.updateActiveDrawerItem(RootDestinations.Tracker.destination)
    Scaffold(
        topBar = {
            GttrpgTopAppBar(Res.string.tracker_title.asText(), onNavigationIconClick) {
                val exportButtonVisible by viewModel.exportButtonVisible.collectAsState(false)
                if (exportButtonVisible) {
                    IconButton(onClick = {
                        viewModel.exportAll(fileSaverLauncher)
                    }) { Icon(sendToMobileIcon, "") }
                }
            }
        },
        floatingActionButton = { AddFABButton { viewModel.newTrackedThingGroupRequested() } }
    ) { paddingValues ->
        SearchableLazyItems(
            viewModel = viewModel,
            item = { item ->
                TrackerGroupListItem(
                    item = item,
                    viewModel = viewModel,
                    fileSaverLauncher,
                    onNavigateToTrackerScreen
                )
            },
            Modifier.padding(paddingValues),
            addFabButtonSpacer = true
        )
    }
    val toastMessage by viewModel.exportToast.collectAsState(initial = null)
    ToastMessage(toastMessage)
    val dialog by viewModel.dialog.collectAsState(ITrackerGroupDialog.None)
    TrackerGroupsAlertDialog(dialog, viewModel)
}

@Composable
fun TrackerGroupListItem(
    item: TrackedThingGroup,
    viewModel: TrackerGroupViewModel,
    fileSaverLauncher: SaverResultLauncher,
    onTrackerGroupClick: (Long, String) -> Unit
) {
    Card(shape = MaterialTheme.shapes.extraLarge) {
        ListItem(
            headlineContent = { Text((item as INamed).name) },
            trailingContent = {
                var expanded by remember { mutableStateOf(false) }
                GttrpgContextMenu(
                    expanded,
                    onDropdownExpandedStateChanged = { expanded = it }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.export)) },
                        onClick = {
                            viewModel.export(item, fileSaverLauncher)
                            expanded = false
                        },
                        leadingIcon = {
                            Icon(sendToMobileIcon, "")
                        })
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.edit)) },
                        onClick = {
                            viewModel.editItemRequested(item)
                            expanded = false
                        },
                        leadingIcon = {
                            Icon(editIcon, "")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.delete)) },
                        onClick = {
                            viewModel.deleteItemRequested(item)
                            expanded = false
                        },
                        leadingIcon = { Icon(deleteIcon, "") }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { onTrackerGroupClick(item.id, item.name) }),
            colors = ListItemDefaults.colors(containerColor = CardDefaults.cardColors().containerColor)
        )
    }
}
