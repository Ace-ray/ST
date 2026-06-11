package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.data.local.entity.CharacterEntity
import com.sillytavern.android.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow

class CharacterRepositoryImpl(
    private val characterDao: CharacterDao
) : CharacterRepository {
    override fun getAllCharacters(): Flow<List<CharacterEntity>> = characterDao.getAllCharacters()

    override suspend fun getCharacterById(id: Long): CharacterEntity? = characterDao.getCharacterById(id)

    override fun searchCharacters(query: String): Flow<List<CharacterEntity>> = characterDao.searchCharacters(query)

    override suspend fun insertCharacter(character: CharacterEntity): Long = characterDao.insertCharacter(character)

    override suspend fun updateCharacter(character: CharacterEntity) = characterDao.updateCharacter(character)

    override suspend fun deleteCharacter(character: CharacterEntity) = characterDao.deleteCharacter(character)

    override suspend fun deleteCharacterById(id: Long) = characterDao.deleteCharacterById(id)
}
