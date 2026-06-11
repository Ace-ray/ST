package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.WorldBookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldBookDao {
    @Query("SELECT * FROM world_books ORDER BY updatedAt DESC")
    fun getAllWorldBooks(): Flow<List<WorldBookEntity>>

    @Query("SELECT * FROM world_books WHERE id = :id")
    suspend fun getWorldBookById(id: Long): WorldBookEntity?

    @Insert
    suspend fun insertWorldBook(worldBook: WorldBookEntity): Long

    @Update
    suspend fun updateWorldBook(worldBook: WorldBookEntity)

    @Delete
    suspend fun deleteWorldBook(worldBook: WorldBookEntity)
}