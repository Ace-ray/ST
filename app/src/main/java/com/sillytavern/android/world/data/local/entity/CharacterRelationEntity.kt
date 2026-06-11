package com.sillytavern.android.world.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "character_relations")
data class CharacterRelationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val character1Id: Long,
    val character2Id: Long,
    val relationType: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)