package com.feko.generictabletoprpg.shared.features.encounter

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EncounterDao {
    @Insert
    suspend fun insert(entity: EncounterEntity): Long

    @Update
    suspend fun update(entity: EncounterEntity)

    @Update
    suspend fun updateAll(entities: List<EncounterEntity>)

    @Query("delete from encounters where id = :id")
    suspend fun delete(id: Long)

    @Query("select * from encounters order by [index]")
    fun getAllSortedByIndex(): Flow<List<EncounterEntity>>
}