package com.feko.generictabletoprpg.shared.features.encounter.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.delete
import com.feko.generictabletoprpg.edit
import com.feko.generictabletoprpg.encounters
import com.feko.generictabletoprpg.shared.common.domain.model.IText.StringResourceText.Companion.asText
import com.feko.generictabletoprpg.shared.common.ui.RootDestinations
import com.feko.generictabletoprpg.shared.common.ui.components.AddFABButton
import com.feko.generictabletoprpg.shared.common.ui.components.GttrpgContextMenu
import com.feko.generictabletoprpg.shared.common.ui.components.GttrpgTopAppBar
import com.feko.generictabletoprpg.shared.common.ui.components.SearchableReorderableLazyItems
import com.feko.generictabletoprpg.shared.common.ui.components.deleteIcon
import com.feko.generictabletoprpg.shared.common.ui.components.draggableEffects
import com.feko.generictabletoprpg.shared.common.ui.components.editIcon
import com.feko.generictabletoprpg.shared.common.ui.viewmodel.AppViewModel
import com.feko.generictabletoprpg.shared.features.encounter.EncounterEntity
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
fun EncounterListScreen(
    appViewModel: AppViewModel,
    onNavigationIconClick: () -> Unit,
    onNavigateToEncounterScreen: (Long) -> Unit
) {
    val viewModel: EncounterListViewModel = koinViewModel()
    appViewModel.updateActiveDrawerItem(RootDestinations.Encounters.destination)
    Scaffold(
        topBar = {
            GttrpgTopAppBar(Res.string.encounters.asText(), onNavigationIconClick)
        },
        floatingActionButton = { AddFABButton { viewModel.newEncounterRequested() } }
    ) { paddingValues ->
        SearchableReorderableLazyItems(
            viewModel = viewModel,
            item = { item, isDragged, scope ->
                EncounterListItem(
                    item,
                    isDragged,
                    scope,
                    onEditRequested = viewModel::editItemRequested,
                    onDeleteRequested = viewModel::deleteItemRequested,
                    onClick = { onNavigateToEncounterScreen(item.id) })
            },
            Modifier.padding(paddingValues),
            bottomContentPadding = 60.dp,
            onItemReordered = { from, to -> viewModel.itemReordered(from.index, to.index) }
        )
    }
    EncounterListAlertDialog(viewModel)
}

@Composable
fun EncounterListItem(
    item: EncounterEntity,
    isDragged: Boolean,
    scope: ReorderableCollectionItemScope,
    onEditRequested: (EncounterEntity) -> Unit,
    onDeleteRequested: (EncounterEntity) -> Unit,
    onClick: (Long) -> Unit
) {
    Card(
        onClick = { onClick(item.id) },
        modifier = Modifier.draggableEffects(isDragged, scope),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        ListItem(
            headlineContent = { Text(item.name) },
            trailingContent = {
                var expanded by remember { mutableStateOf(false) }
                GttrpgContextMenu(
                    expanded,
                    onDropdownExpandedStateChanged = { expanded = it }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.edit)) },
                        onClick = {
                            onEditRequested(item)
                            expanded = false
                        },
                        leadingIcon = {
                            Icon(editIcon, "")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.delete)) },
                        onClick = {
                            onDeleteRequested(item)
                            expanded = false
                        },
                        leadingIcon = { Icon(deleteIcon, "") }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ListItemDefaults.colors(containerColor = CardDefaults.cardColors().containerColor)
        )
    }
}