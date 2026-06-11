package com.sillytavern.android.core.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ChatCompletionRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double? = null,
    @SerializedName("max_tokens")
    val maxTokens: Int? = null,
    val stream: Boolean? = null
) {
    data class Message(
        val role: String,
        val content: String
    )
}
