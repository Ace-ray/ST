package com.sillytavern.android.tts.domain.repository

import com.sillytavern.android.tts.domain.model.TtsVoice
import kotlinx.coroutines.flow.Flow
import okhttp3.ResponseBody

interface TtsRepository {
    val voiceId: Flow<String?>
    val speechRate: Flow<Float>
    val pitch: Flow<Float>

    suspend fun setVoiceId(voiceId: String)
    suspend fun setSpeechRate(rate: Float)
    suspend fun setPitch(pitch: Float)

    /**
     * Creates speech audio from the given text using the configured voice and settings.
     *
     * IMPORTANT: The returned [ResponseBody] must be closed by the caller after consuming
     * the response body bytes. Failure to close will leak the underlying connection.
     *
     * @param authorization The authorization header value (e.g., "Bearer sk-...")
     * @param text The text to synthesize
     * @return [ResponseBody] containing the audio data. Caller MUST close this.
     */
    suspend fun createSpeech(authorization: String, text: String): ResponseBody

    fun getAvailableVoices(): Flow<List<TtsVoice>>

    suspend fun speak(text: String, voiceId: String?, rate: Float, pitch: Float)

    suspend fun stop()

    suspend fun isSpeaking(): Boolean
}
