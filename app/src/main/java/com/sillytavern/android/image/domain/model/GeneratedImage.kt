package com.sillytavern.android.image.domain.model

data class GeneratedImage(
    val id: Long = 0,
    val prompt: String,
    val imageUrl: String,
    val createdAt: Long = System.currentTimeMillis()
)
