package com.sillytavern.android.world.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "world_entries",
    foreignKeys = [
        ForeignKey(
            entity = WorldBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["worldBookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("worldBookId")]
)
data class WorldEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val worldBookId: Long,
    val key: String,
    val content: String,
    val comment: String = "",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)