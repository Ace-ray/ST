package com.sillytavern.android.vn.domain.model

data class Dialogue(
    val id: Long = 0,
    val characterName: String,
    val text: String,
    val voiceUrl: String? = null,
    val sprites: List<CharacterSprite> = emptyList(),
    val background: Background? = null,
    val bgmUrl: String? = null,
    val sfxUrls: List<String> = emptyList()
)
