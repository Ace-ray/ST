package com.sillytavern.android.character.domain.usecase

import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository

class CreateCharacterUseCase(private val characterRepository: CharacterRepository) {
    suspend operator fun invoke(character: Character): Long {
        return characterRepository.createCharacter(character)
    }
}
