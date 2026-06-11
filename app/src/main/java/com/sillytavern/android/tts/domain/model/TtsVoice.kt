package com.sillytavern.android.tts.domain.model

data class TtsVoice(
    val id: String,
    val name: String,
    val language: String,
    val isOnline: Boolean = false
)
