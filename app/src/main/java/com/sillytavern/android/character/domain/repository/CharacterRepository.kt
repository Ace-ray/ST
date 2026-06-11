package com.sillytavern.android.character.domain.repository

import com.sillytavern.android.character.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<Character>>
    suspend fun getCharacterById(id: Long): Character?
    fun searchCharacters(query: String): Flow<List<Character>>
    suspend fun createCharacter(character: Character): Long
    suspend fun updateCharacter(character: Character)
    suspend fun deleteCharacter(character: Character)
    suspend fun deleteCharacterById(id: Long)
}
