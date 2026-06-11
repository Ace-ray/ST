package com.sillytavern.android.tts.domain.usecase

import com.sillytavern.android.tts.domain.repository.TtsRepository

class SpeakTextUseCase(private val ttsRepository: TtsRepository) {
    suspend operator fun invoke(
        text: String,
        voiceId: String? = null,
        rate: Float = 1.0f,
        pitch: Float = 1.0f
    ) {
        ttsRepository.speak(text, voiceId, rate, pitch)
    }
}
