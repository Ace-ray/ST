package com.sillytavern.android.image.domain.usecase

import com.sillytavern.android.image.domain.model.GeneratedImage
import com.sillytavern.android.image.domain.repository.ImageRepository

class GenerateImageUseCase(private val imageRepository: ImageRepository) {
    suspend operator fun invoke(prompt: String): Result<GeneratedImage> {
        return try {
            val image = imageRepository.generateImage(prompt)
            Result.success(image)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
