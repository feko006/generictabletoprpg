package com.feko.generictabletoprpg.shared.features.encounter.ui

import androidx.compose.runtime.Immutable
import com.feko.generictabletoprpg.shared.common.domain.model.IText
import com.feko.generictabletoprpg.shared.features.encounter.EncounterEntity

sealed interface IEncounterListDialog {
    @Immutable
    data object None : IEncounterListDialog

    @Immutable
    data class EditDialog(
        val item: EncounterEntity,
        val dialogTitle: IText
    ) : IEncounterListDialog

    @Immutable
    data class DeleteDialog(
        val id: Long,
        val dialogTitle: IText
    ) : IEncounterListDialog
}