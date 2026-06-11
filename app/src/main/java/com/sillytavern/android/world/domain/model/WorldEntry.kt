package com.sillytavern.android.world.domain.model

data class WorldEntry(
    val id: Long = 0,
    val key: String,
    val content: String,
    val comment: String = "",
    val enabled: Boolean = true
)
