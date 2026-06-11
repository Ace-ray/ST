package com.sillytavern.android.character.domain.model

data class Character(
    val id: Long = 0,
    val name: String,
    val description: String,
    val personality: String,
    val scenario: String,
    val firstMessage: String,
    val avatarUri: String? = null
)
