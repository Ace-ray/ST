package com.sillytavern.android.tts.data.remote

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OnlineTtsApi {
    @POST("v1/audio/speech")
    suspend fun createSpeech(
        @Header("Authorization") authorization: String,
        @Body request: TtsRequest
    ): ResponseBody
}

data class TtsRequest(
    val model: String,
    val input: String,
    val voice: String,
    val response_format: String = "mp3",
    val speed: Float = 1.0f
)
