package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.WorldEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldEntryDao {
    @Query("SELECT * FROM world_entries WHERE worldBookId = :worldBookId ORDER BY key ASC")
    fun getEntriesByWorldBookId(worldBookId: Long): Flow<List<WorldEntryEntity>>

    @Query("SELECT * FROM world_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): WorldEntryEntity?

    @Insert
    suspend fun insertEntry(entry: WorldEntryEntity): Long

    @Insert
    suspend fun insertEntries(entries: List<WorldEntryEntity>)

    @Update
    suspend fun updateEntry(entry: WorldEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: WorldEntryEntity)
}