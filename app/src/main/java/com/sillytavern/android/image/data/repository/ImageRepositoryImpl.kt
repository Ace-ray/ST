package com.sillytavern.android.image.data.repository

import com.sillytavern.android.image.data.remote.ImageData
import com.sillytavern.android.image.data.remote.ImageGenerationApi
import com.sillytavern.android.image.data.remote.ImageGenerationRequest
import com.sillytavern.android.image.domain.model.GeneratedImage
import com.sillytavern.android.image.domain.repository.ImageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ImageRepositoryImpl(
    private val imageGenerationApi: ImageGenerationApi
) : ImageRepository {

    private val _images = MutableStateFlow<List<GeneratedImage>>(emptyList())

    var authorization: String = ""

    override fun getGeneratedImages(): Flow<List<GeneratedImage>> = _images.asStateFlow()

    override suspend fun generateImage(prompt: String): GeneratedImage {
        val request = ImageGenerationRequest(prompt = prompt)
        val response = imageGenerationApi.generateImage(authorization, request)
        val imageData = response.data.firstOrNull()
            ?: throw IllegalStateException("No image data in response")

        val imageUrl = imageData.url ?: imageData.b64Json
            ?: throw IllegalStateException("Response contains neither url nor b64_json")

        val image = GeneratedImage(
            prompt = prompt,
            imageUrl = imageUrl
        )

        _images.update { current -> current + image }

        return image
    }

    override suspend fun deleteImage(image: GeneratedImage) {
        _images.update { current -> current.filter { it.id != image.id } }
    }
}
