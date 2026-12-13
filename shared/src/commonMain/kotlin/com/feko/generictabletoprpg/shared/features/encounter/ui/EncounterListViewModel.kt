package com.feko.generictabletoprpg.shared.features.encounter.ui

import androidx.lifecycle.viewModelScope
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.add_new
import com.feko.generictabletoprpg.delete_dialog_title
import com.feko.generictabletoprpg.edit
import com.feko.generictabletoprpg.shared.common.domain.model.IText
import com.feko.generictabletoprpg.shared.common.ui.viewmodel.OverviewViewModel
import com.feko.generictabletoprpg.shared.features.encounter.EncounterDao
import com.feko.generictabletoprpg.shared.features.encounter.EncounterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EncounterListViewModel(
    private val dao: EncounterDao
) : OverviewViewModel<EncounterEntity>(null) {

    val dialog: Flow<IEncounterListDialog>
        field = MutableStateFlow<IEncounterListDialog>(IEncounterListDialog.None)

    fun newEncounterRequested() {
        dialog.update {
            IEncounterListDialog.EditDialog(
                EncounterEntity(0L, "", _items.value.size),
                IText.StringResourceText(Res.string.add_new)
            )
        }
    }

    fun editItemRequested(item: EncounterEntity) {
        dialog.update {
            IEncounterListDialog.EditDialog(
                item,
                IText.StringResourceText(Res.string.edit)
            )
        }
    }

    fun deleteItemRequested(item: EncounterEntity) {
        dialog.update {
            IEncounterListDialog.DeleteDialog(
                item.id,
                IText.StringResourceText(Res.string.delete_dialog_title)
            )
        }
    }

    fun insertOrUpdate(item: EncounterEntity) {
        viewModelScope.launch {
            val isNewEntry = item.id == 0L
            if (isNewEntry) {
                val trackedThingId = dao.insert(item)
                item.id = trackedThingId
                scrollToEnd()
            } else {
                dao.update(item)
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            dao.delete(id)
            updateItemOrder()
        }
    }

    fun editDialogValueUpdated(item: EncounterEntity) {
        dialog.update {
            if (it !is IEncounterListDialog.EditDialog) return
            it.copy(item = item)
        }
    }

    fun dismissDialog() {
        dialog.update { IEncounterListDialog.None }
    }

    fun itemReordered(from: Int, to: Int) {
        val itemCount = _items.value.size
        if (from == itemCount || to == itemCount) return

        updateItemOrder { add(to, removeAt(from)) }
    }

    private fun updateItemOrder(transformList: (MutableList<EncounterEntity>.() -> Unit)? = null) {
        viewModelScope.launch {
            val newList =
                _items
                    .value
                    .toMutableList()
                    .apply {
                        transformList?.invoke(this)
                        forEachIndexed { index, item ->
                            item.index = index
                        }
                    }
            dao.updateAll(newList)
        }
    }

    override fun getAllItems(): Flow<List<EncounterEntity>> = dao.getAllSortedByIndex()
}