package com.sillytavern.android.character.domain.usecase

import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow

class GetCharactersUseCase(private val characterRepository: CharacterRepository) {
    operator fun invoke(): Flow<List<Character>> {
        return characterRepository.getAllCharacters()
    }
}
