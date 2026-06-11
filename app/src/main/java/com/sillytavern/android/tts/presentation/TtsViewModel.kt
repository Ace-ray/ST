package com.sillytavern.android.tts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    init {
        loadVoices()
    }

    private fun loadVoices() {
        viewModelScope.launch {
            ttsRepository.getAvailableVoices().collect { voiceList ->
                _voices.value = voiceList
                if (_selectedVoice.value == null && voiceList.isNotEmpty()) {
                    _selectedVoice.value = voiceList.first()
                }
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
            ttsRepository.speak(
                text = text,
                voiceId = _selectedVoice.value?.id,
                rate = _speechRate.value,
                pitch = _pitch.value
            )
            _isSpeaking.value = false
        }
    }

    fun stop() {
        viewModelScope.launch {
            ttsRepository.stop()
            _isSpeaking.value = false
        }
    }
}
