package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.CharacterRelation
import com.sillytavern.android.world.domain.repository.CharacterRelationRepository
import kotlinx.coroutines.flow.Flow

class GetCharacterRelationsUseCase(private val characterRelationRepository: CharacterRelationRepository) {
    operator fun invoke(characterId: Long): Flow<List<CharacterRelation>> {
        return characterRelationRepository.getRelationsByCharacterId(characterId)
    }
}
