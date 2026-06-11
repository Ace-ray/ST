package com.sillytavern.android.image.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.image.domain.model.GeneratedImage
import com.sillytavern.android.image.domain.repository.ImageRepository
import com.sillytavern.android.image.domain.usecase.GenerateImageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ImageViewModel(
    private val generateImageUseCase: GenerateImageUseCase,
    private val imageRepository: ImageRepository
) : ViewModel() {

    private val _images = MutableStateFlow<List<GeneratedImage>>(emptyList())
    val images: StateFlow<List<GeneratedImage>> = _images.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadImages()
    }

    private fun loadImages() {
        viewModelScope.launch {
            imageRepository.getGeneratedImages().collect { imageList ->
                _images.value = imageList
            }
        }
    }

    fun generateImage(prompt: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _error.value = null

            val result = generateImageUseCase(prompt)
            result.fold(
                onSuccess = { image ->
                    // Image will be added via the Flow
                },
                onFailure = { exception ->
                    _error.value = exception.message
                }
            )

            _isGenerating.value = false
        }
    }

    fun deleteImage(image: GeneratedImage) {
        viewModelScope.launch {
            imageRepository.deleteImage(image)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
