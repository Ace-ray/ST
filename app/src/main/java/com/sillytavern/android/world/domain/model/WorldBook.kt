package com.sillytavern.android.world.domain.model

data class WorldBook(
    val id: Long = 0,
    val name: String,
    val description: String,
    val entries: List<WorldEntry> = emptyList()
)
