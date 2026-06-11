package com.sillytavern.android.world.domain.repository

import com.sillytavern.android.world.domain.model.CharacterRelation
import kotlinx.coroutines.flow.Flow

interface CharacterRelationRepository {
    fun getRelationsByCharacterId(characterId: Long): Flow<List<CharacterRelation>>
    suspend fun createRelation(relation: CharacterRelation): Long
    suspend fun updateRelation(relation: CharacterRelation)
    suspend fun deleteRelation(relation: CharacterRelation)
}
