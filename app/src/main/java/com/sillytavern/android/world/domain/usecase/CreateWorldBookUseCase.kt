package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository

class CreateWorldBookUseCase(private val worldBookRepository: WorldBookRepository) {
    suspend operator fun invoke(worldBook: WorldBook): Long {
        return worldBookRepository.createWorldBook(worldBook)
    }
}
