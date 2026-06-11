package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.CharacterRelationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterRelationDao {
    @Query("SELECT * FROM character_relations WHERE character1Id = :characterId OR character2Id = :characterId")
    fun getRelationsByCharacterId(characterId: Long): Flow<List<CharacterRelationEntity>>

    @Query("SELECT * FROM character_relations WHERE id = :id")
    suspend fun getRelationById(id: Long): CharacterRelationEntity?

    @Insert
    suspend fun insertRelation(relation: CharacterRelationEntity): Long

    @Update
    suspend fun updateRelation(relation: CharacterRelationEntity)

    @Delete
    suspend fun deleteRelation(relation: CharacterRelationEntity)
}