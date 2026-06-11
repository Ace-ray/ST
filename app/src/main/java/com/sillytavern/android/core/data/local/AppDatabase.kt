package com.sillytavern.android.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.data.local.dao.ConversationDao
import com.sillytavern.android.core.data.local.dao.MessageDao
import com.sillytavern.android.core.data.local.entity.CharacterEntity
import com.sillytavern.android.core.data.local.entity.ConversationEntity
import com.sillytavern.android.core.data.local.entity.MessageEntity

@Database(
    entities = [
        CharacterEntity::class,
        ConversationEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sillytavern_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
