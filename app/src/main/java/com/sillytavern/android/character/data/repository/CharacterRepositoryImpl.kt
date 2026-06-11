package com.sillytavern.android.character.data.repository

import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository
import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.domain.model.CharacterEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterRepositoryImpl(
    private val characterDao: CharacterDao
) : CharacterRepository {

    override fun getAllCharacters(): Flow<List<Character>> {
        return characterDao.getAllCharacters().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getCharacterById(id: Long): Character? {
        return characterDao.getCharacterById(id)?.toDomain()
    }

    override fun searchCharacters(query: String): Flow<List<Character>> {
        return characterDao.searchCharacters(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun createCharacter(character: Character): Long {
        return characterDao.insertCharacter(character.toEntity())
    }

    override suspend fun updateCharacter(character: Character) {
        characterDao.updateCharacter(character.toEntity())
    }

    override suspend fun deleteCharacter(character: Character) {
        characterDao.deleteCharacter(character.toEntity())
    }

    override suspend fun deleteCharacterById(id: Long) {
        characterDao.deleteCharacterById(id)
    }

    private fun CharacterEntity.toDomain(): Character {
        return Character(
            id = id,
            name = name,
            description = description,
            personality = personality,
            scenario = scenario,
            firstMessage = firstMessage,
            avatarUri = avatarUri
        )
    }

    private fun Character.toEntity(): CharacterEntity {
        return CharacterEntity(
            id = id,
            name = name,
            description = description,
            personality = personality,
            scenario = scenario,
            firstMessage = firstMessage,
            avatarUri = avatarUri
        )
    }
}
