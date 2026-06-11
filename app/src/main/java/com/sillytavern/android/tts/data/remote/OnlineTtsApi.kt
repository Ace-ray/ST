package com.sillytavern.android.tts.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OnlineTtsApi {
    /**
     * Creates speech audio from text using the OpenAI-compatible TTS API.
     *
     * IMPORTANT: The returned [ResponseBody] MUST be closed by the caller after consuming
     * the body bytes. Failing to close will leak the underlying HTTP connection.
     *
     * Recommended usage:
     * ```
     * val response = api.createSpeech(authorization, request)
     * response.use { body ->
     *     val bytes = body.bytes()
     *     // process bytes
     * }
     * ```
     *
     * @param authorization The Authorization header value (e.g., "Bearer sk-...")
     * @param request The TTS request parameters
     * @return [ResponseBody] containing audio data. Caller MUST close.
     */
    @POST("v1/audio/speech")
    suspend fun createSpeech(
        @Header("Authorization") authorization: String,
        @Body request: TtsRequest
    ): ResponseBody
}

data class TtsRequest(
    @SerializedName("model")
    val model: String,
    @SerializedName("input")
    val input: String,
    @SerializedName("voice")
    val voice: String,
    @SerializedName("response_format")
    val responseFormat: String = "mp3",
    @SerializedName("speed")
    val speed: Float = 1.0f
)
