package com.sillytavern.android.tts.data.repository

import com.sillytavern.android.tts.data.local.TtsSettings
import com.sillytavern.android.tts.data.remote.OnlineTtsApi
import com.sillytavern.android.tts.data.remote.TtsRequest
import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import okhttp3.ResponseBody

class TtsRepositoryImpl(
    private val ttsSettings: TtsSettings,
    private val onlineTtsApi: OnlineTtsApi
) : TtsRepository {

    override val voiceId: Flow<String?> = ttsSettings.voiceId

    override val speechRate: Flow<Float> = ttsSettings.speechRate

    override val pitch: Flow<Float> = ttsSettings.pitch

    override suspend fun setVoiceId(voiceId: String) = ttsSettings.setVoiceId(voiceId)

    override suspend fun setSpeechRate(rate: Float) = ttsSettings.setSpeechRate(rate)

    override suspend fun setPitch(pitch: Float) = ttsSettings.setPitch(pitch)

    /**
     * Creates speech audio from the given text.
     *
     * IMPORTANT: The caller MUST close the returned [ResponseBody] after use.
     * Use [ResponseBody.byteStream] or [ResponseBody.bytes] and then close,
     * or wrap in a `use {}` block.
     */
    override suspend fun createSpeech(authorization: String, text: String): ResponseBody {
        val currentVoiceId = ttsSettings.voiceId.first() ?: "alloy"
        val currentSpeed = ttsSettings.speechRate.first()

        val request = TtsRequest(
            model = "tts-1",
            input = text,
            voice = currentVoiceId,
            speed = currentSpeed
        )

        return onlineTtsApi.createSpeech(authorization, request)
    }

    override fun getAvailableVoices(): Flow<List<TtsVoice>> = flowOf(emptyList())

    override suspend fun speak(text: String, voiceId: String?, rate: Float, pitch: Float) {
        TODO("Not yet implemented")
    }

    override suspend fun stop() {
        TODO("Not yet implemented")
    }

    override suspend fun isSpeaking(): Boolean {
        TODO("Not yet implemented")
    }
}
