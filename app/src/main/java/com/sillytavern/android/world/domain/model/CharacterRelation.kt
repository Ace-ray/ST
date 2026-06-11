package com.sillytavern.android.world.domain.model

data class CharacterRelation(
    val id: Long = 0,
    val character1Id: Long,
    val character2Id: Long,
    val relationType: String,
    val description: String = ""
)
