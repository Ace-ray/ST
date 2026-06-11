package com.sillytavern.android.image.domain.repository

import com.sillytavern.android.image.domain.model.GeneratedImage
import kotlinx.coroutines.flow.Flow

interface ImageRepository {
    fun getGeneratedImages(): Flow<List<GeneratedImage>>
    suspend fun generateImage(prompt: String): GeneratedImage
    suspend fun deleteImage(image: GeneratedImage)
}
