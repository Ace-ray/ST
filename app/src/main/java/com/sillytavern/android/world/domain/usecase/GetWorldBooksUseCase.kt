package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import kotlinx.coroutines.flow.Flow

class GetWorldBooksUseCase(private val worldBookRepository: WorldBookRepository) {
    operator fun invoke(): Flow<List<WorldBook>> {
        return worldBookRepository.getAllWorldBooks()
    }
}
