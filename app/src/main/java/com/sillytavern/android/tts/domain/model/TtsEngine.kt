package com.sillytavern.android.tts.domain.model

data class TtsEngine(
    val id: String,
    val name: String,
    val type: TtsEngineType,
    val isAvailable: Boolean = true
)

enum class TtsEngineType {
    SYSTEM, ONLINE, CUSTOM
}