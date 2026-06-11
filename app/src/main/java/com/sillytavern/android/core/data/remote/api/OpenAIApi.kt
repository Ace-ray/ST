package com.sillytavern.android.core.data.remote.api

import com.sillytavern.android.core.data.remote.dto.ChatCompletionRequest
import com.sillytavern.android.core.data.remote.dto.ChatCompletionResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIApi {
    @POST("v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest
    ): ChatCompletionResponse
}
