package com.feko.generictabletoprpg.shared.features.encounter

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.feko.generictabletoprpg.shared.common.domain.model.DoNotObfuscate
import com.feko.generictabletoprpg.shared.common.domain.model.IMutableIdentifiable
import com.feko.generictabletoprpg.shared.common.domain.model.INamed

@Immutable
@DoNotObfuscate
@Entity(
    tableName = "initiative_entries",
    foreignKeys = [
        ForeignKey(
            entity = EncounterEntity::class,
            parentColumns = ["id"],
            childColumns = ["encounterId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class InitiativeEntryEntity(
    @PrimaryKey(autoGenerate = true)
    override var id: Long,
    override val name: String,
    val initiative: Int,
    val health: Int,
    val armorClass: Int,
    val legendaryActions: Int,
    val availableLegendaryActions: Int,
    val spellSaveDc: Int,
    val spellAttackModifier: Int,
    val keepOnRefresh: Boolean,
    val hasTurn: Boolean,
    val isTurnCompleted: Boolean,
    @ColumnInfo(index = true, defaultValue = "1")
    val encounterId: Long
) : IMutableIdentifiable, INamed {

    val hasHealth by lazy { health > 0 }
    val hasArmorClass by lazy { armorClass > 0 }
    val hasLegendaryActions by lazy { legendaryActions > 0 }
    val hasSpellSaveDc by lazy { spellSaveDc > 0 }
    val hasSpellAttackModifier by lazy { spellAttackModifier > 0 }
    val isSavedInDatabase by lazy { id > 0L }
    val isLairAction by lazy {
        (name.isEmpty()
                && initiative == 20
                && armorClass == 0
                && health == 0)
    }
    val isNameValid by lazy { name.isNotEmpty() }
    val isEntryValid by lazy { isNameValid }
    val printableLegendaryActions by lazy { "$availableLegendaryActions/$legendaryActions" }

    fun canUseLegendaryActions(count: Int) =
        availableLegendaryActions >= count && !hasTurn && !isLairAction

    companion object {
        fun empty(encounterId: Long) =
            InitiativeEntryEntity(0L, "", 0, 0, 0, 0, 0, 0, 0, false, false, false, encounterId)

        fun createLairActionEntry(encounterId: Long): InitiativeEntryEntity =
            empty(encounterId).copy(initiative = 20)
    }
}