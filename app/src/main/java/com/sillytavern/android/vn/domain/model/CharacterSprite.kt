package com.sillytavern.android.vn.domain.model

data class CharacterSprite(
    val id: Long = 0,
    val characterId: Long,
    val name: String,
    val imageUrl: String,
    val expression: String = "default",
    val position: SpritePosition = SpritePosition.CENTER
)

enum class SpritePosition {
    LEFT, CENTER, RIGHT
}
