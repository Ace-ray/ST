package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<CharacterEntity>>
    suspend fun getCharacterById(id: Long): CharacterEntity?
    fun searchCharacters(query: String): Flow<List<CharacterEntity>>
    suspend fun insertCharacter(character: CharacterEntity): Long
    suspend fun updateCharacter(character: CharacterEntity)
    suspend fun deleteCharacter(character: CharacterEntity)
    suspend fun deleteCharacterById(id: Long)
}
