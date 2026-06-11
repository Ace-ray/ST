package com.sillytavern.android.world.domain.repository

import com.sillytavern.android.world.domain.model.WorldBook
import kotlinx.coroutines.flow.Flow

interface WorldBookRepository {
    fun getAllWorldBooks(): Flow<List<WorldBook>>
    suspend fun getWorldBookById(id: Long): WorldBook?
    suspend fun createWorldBook(worldBook: WorldBook): Long
    suspend fun updateWorldBook(worldBook: WorldBook)
    suspend fun deleteWorldBook(worldBook: WorldBook)
}
