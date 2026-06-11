package com.sillytavern.android.tts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TtsViewModel(
    private val ttsRepository: TtsRepository
) : ViewModel() {

    private val _voices = MutableStateFlow<List<TtsVoice>>(emptyList())
    val voices: StateFlow<List<TtsVoice>> = _voices.asStateFlow()

    private val _selectedVoice = MutableStateFlow<TtsVoice?>(null)
    val selectedVoice: StateFlow<TtsVoice?> = _selectedVoice.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _pitch = MutableStateFlow(1.0f)
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var cachedVoices: List<TtsVoice>? = null

    init {
        loadVoices()
    }

    private fun loadVoices() {
        if (cachedVoices != null) {
            _voices.value = cachedVoices!!
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            ttsRepository.getAvailableVoices()
                .catch { e ->
                    _voices.value = emptyList()
                    _isLoading.value = false
                }
                .collect { voiceList ->
                    cachedVoices = voiceList
                    _voices.value = voiceList
                    if (_selectedVoice.value == null && voiceList.isNotEmpty()) {
                        _selectedVoice.value = voiceList.first()
                    }
                    _isLoading.value = false
                }
        }
    }

    fun selectVoice(voice: TtsVoice) {
        _selectedVoice.value = voice
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate.coerceIn(0.5f, 2.0f)
    }

    fun setPitch(pitch: Float) {
        _pitch.value = pitch.coerceIn(0.5f, 2.0f)
    }

    fun speak(text: String) {
        viewModelScope.launch {
            _isSpeaking.value = true
            try {
                ttsRepository.speak(
                    text = text,
                    voiceId = _selectedVoice.value?.id,
                    rate = _speechRate.value,
                    pitch = _pitch.value
                )
            } finally {
                _isSpeaking.value = false
            }
        }
    }

    fun stop() {
        viewModelScope.launch {
            ttsRepository.stop()
            _isSpeaking.value = false
        }
    }
}
