package com.feko.generictabletoprpg.shared.features.encounter.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feko.generictabletoprpg.Res
import com.feko.generictabletoprpg.add
import com.feko.generictabletoprpg.edit
import com.feko.generictabletoprpg.legendary_action_used
import com.feko.generictabletoprpg.shared.common.domain.model.IText
import com.feko.generictabletoprpg.shared.common.domain.model.IText.StringResourceText.Companion.asText
import com.feko.generictabletoprpg.shared.common.domain.model.IText.StringText.Companion.asText
import com.feko.generictabletoprpg.shared.common.ui.ToastMessage
import com.feko.generictabletoprpg.shared.features.encounter.InitiativeEntryDao
import com.feko.generictabletoprpg.shared.features.encounter.InitiativeEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EncounterViewModel(
    private val encounterId: Long,
    private val dao: InitiativeEntryDao
) : ViewModel() {

    val entries: Flow<List<InitiativeEntryEntity>> = dao.getAllSortedByInitiative(encounterId)

    val dialog: Flow<IEncounterDialog>
        field = MutableStateFlow<IEncounterDialog>(IEncounterDialog.None)

    private var areLairActionsAdded = false

    val currentRound: Flow<Int>
        field = dao.encounterRound(encounterId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val toastMessage: Flow<ToastMessage?>
        field = MutableStateFlow<ToastMessage?>(null)

    val encounterState: Flow<EncounterState> =
        entries.map { entry ->
            if (entry.isEmpty()) return@map EncounterState.Empty
            val indexOfEntryWithCurrentTurn = entry.indexOfFirst { it.hasTurn }
            if (indexOfEntryWithCurrentTurn == -1) return@map EncounterState.ReadyToStart
            return@map if (entry[indexOfEntryWithCurrentTurn].isTurnCompleted)
                EncounterState.TurnCompletedChoiceRequired
            else
                EncounterState.TurnInProgress
        }

    val maxAvailableLegendaryActionCount: Flow<Int> =
        entries.map { entriesList ->
            entriesList
                .filter { it.canUseLegendaryActions(1) }
                .maxOfOrNull { it.availableLegendaryActions }
                ?: 0
        }

    init {
        viewModelScope.launch {
            entries.collect { entries -> areLairActionsAdded = entries.any { it.isLairAction } }
        }
    }

    val scrollToItemWithIndex: Flow<Int>
        field = MutableSharedFlow<Int>()

    fun createOrUpdateInitiativeEntry(entity: InitiativeEntryEntity) {
        viewModelScope.launch {
            if (entity.isSavedInDatabase) {
                dao.update(entity)
            } else {
                dao.insert(entity)
            }
        }
    }

    fun heal(initiativeEntry: InitiativeEntryEntity, amount: Int) {
        viewModelScope.launch {
            dao.update(initiativeEntry.copy(health = initiativeEntry.health + amount))
        }
    }

    fun damage(initiativeEntry: InitiativeEntryEntity, amount: Int) {
        viewModelScope.launch {
            val newHealthValue = (initiativeEntry.health - amount).coerceAtLeast(0)
            dao.update(initiativeEntry.copy(health = newHealthValue))
            if (newHealthValue == 0 && !initiativeEntry.keepOnRefresh) {
                dialog.update { IEncounterDialog.RemoveAfterTakingDamageDialog(initiativeEntry) }
            }
        }
    }

    fun showCreateNewDialog() =
        dialog.update {
            IEncounterDialog.EditDialog(
                InitiativeEntryEntity.empty(encounterId),
                isLairActionsButtonVisible = !areLairActionsAdded,
                IText.StringResourceText(Res.string.add)
            )
        }

    fun showInitiativeDialog(initiativeEntry: InitiativeEntryEntity) =
        dialog.update { IEncounterDialog.InitiativeDialog(initiativeEntry) }

    fun showHealDialog(initiativeEntry: InitiativeEntryEntity) =
        dialog.update { IEncounterDialog.HealDialog(initiativeEntry) }

    fun showDamageDialog(initiativeEntry: InitiativeEntryEntity) =
        dialog.update { IEncounterDialog.DamageDialog(initiativeEntry) }

    fun duplicateEntry(initiativeEntry: InitiativeEntryEntity) =
        dialog.update {
            IEncounterDialog.EditDialog(
                initiativeEntry.copy(id = 0L, hasTurn = false, isTurnCompleted = false),
                isLairActionsButtonVisible = !areLairActionsAdded,
                IText.StringResourceText(Res.string.add)
            )
        }

    fun showEditDialog(initiativeEntry: InitiativeEntryEntity) =
        dialog.update {
            IEncounterDialog.EditDialog(
                initiativeEntry,
                isLairActionsButtonVisible = !areLairActionsAdded,
                IText.StringResourceText(Res.string.edit)
            )
        }

    fun showDeleteDialog(initiativeEntry: InitiativeEntryEntity) =
        dialog.update { IEncounterDialog.ConfirmDeletionDialog(initiativeEntry) }

    fun showResetDialog() = dialog.update { IEncounterDialog.ConfirmResetDialog }

    fun addLairActions() {
        viewModelScope.launch {
            dao.insert(InitiativeEntryEntity.createLairActionEntry(encounterId))
        }
    }

    fun updateInitiative(initiativeEntry: InitiativeEntryEntity, initiative: Int) {
        viewModelScope.launch {
            dao.update(initiativeEntry.copy(initiative = initiative))
        }
    }

    fun updateKeepOnReset(initiativeEntry: InitiativeEntryEntity, keepOnReset: Boolean) {
        viewModelScope.launch {
            dao.update(initiativeEntry.copy(keepOnRefresh = keepOnReset))
        }
    }

    fun deleteEntry(initiativeEntry: InitiativeEntryEntity) {
        viewModelScope.launch {
            dao.delete(initiativeEntry)
        }
    }

    fun resetInitiative() {
        viewModelScope.launch {
            dao.setEncounterRound(encounterId, 0)
            dao.resetInitiative()
            dao.resetAvailableLegendaryActions()
            dao.setCurrentTurn(0L)
            dao.setTurnCompleted(0L)
        }
    }

    fun startInitiative() {
        viewModelScope.launch {
            val entries = entries.first()
            dao.setEncounterRound(encounterId, 1)
            dao.setCurrentTurn(entries.first().id)
        }
    }

    fun concludeTurnOfCurrentEntry() {
        viewModelScope.launch {
            val entries = entries.first()
            val indexOfCurrentEntry = entries.indexOfFirst { it.hasTurn }
            val currentEntry = entries[indexOfCurrentEntry]
            if (currentEntry.isLairAction
                || !entries.any { it.canUseLegendaryActions(count = 1) }
            ) {
                progressInitiativeInternal()
            } else {
                dao.setTurnCompleted(currentEntry.id)
                scrollToItemWithIndex.emit(indexOfCurrentEntry)
            }
        }
    }

    fun progressInitiative() {
        viewModelScope.launch {
            progressInitiativeInternal()
        }
    }

    fun progressInitiativeWithLegendaryAction(count: Int) {
        viewModelScope.launch {
            val entries = entries.first()
            val entriesWithLegendaryActions =
                entries.filter { it.canUseLegendaryActions(count) }
            val numberOfEntriesWithLegendaryActions = entriesWithLegendaryActions.size
            if (numberOfEntriesWithLegendaryActions > 1) {
                dialog.update {
                    IEncounterDialog.PickLegendaryActionDialog(entriesWithLegendaryActions, count)
                }
            } else if (numberOfEntriesWithLegendaryActions == 1) {
                useLegendaryActionAndProgressInitiative(entriesWithLegendaryActions.first(), count)
            }
        }
    }

    fun useLegendaryActionAndProgressInitiative(
        initiativeEntryEntity: InitiativeEntryEntity,
        count: Int
    ) {
        viewModelScope.launch {
            useLegendaryAction(initiativeEntryEntity, count)
            progressInitiativeInternal()
        }
    }

    private suspend fun useLegendaryAction(entry: InitiativeEntryEntity, count: Int) {
        toastMessage.emit(
            ToastMessage(
                Res.string.legendary_action_used.asText(listOf(entry.name.asText())),
                toastMessage
            )
        )
        dao.update(entry.copy(availableLegendaryActions = entry.availableLegendaryActions - count))
    }

    private suspend fun progressInitiativeInternal() {
        val entries = entries.first()
        val indexOfCurrentEntry = entries.indexOfFirst { it.hasTurn }
        val indexOfNextEntry = (indexOfCurrentEntry + 1) % entries.size
        val isNewRound = indexOfNextEntry == 0
        if (isNewRound) {
            dao.setEncounterRound(encounterId, currentRound.value + 1)
            dao.resetAvailableLegendaryActions()
        }
        dao.setCurrentTurn(entries[indexOfNextEntry].id)
        dao.setTurnCompleted(0L)
        scrollToItemWithIndex.emit(indexOfNextEntry)
    }

    fun dismissDialog() {
        dialog.update { IEncounterDialog.None }
    }

    fun editDialogItemUpdated(entry: InitiativeEntryEntity) {
        dialog.update {
            if (it !is IEncounterDialog.EditDialog) return
            it.copy(entry = entry)
        }
    }
}