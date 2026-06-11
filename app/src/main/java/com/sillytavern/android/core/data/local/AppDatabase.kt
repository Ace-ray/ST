package com.sillytavern.android.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.data.local.dao.ConversationDao
import com.sillytavern.android.core.data.local.dao.MessageDao
import com.sillytavern.android.core.domain.model.CharacterEntity
import com.sillytavern.android.core.domain.model.ConversationEntity
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.world.data.local.dao.CharacterRelationDao
import com.sillytavern.android.world.data.local.dao.WorldBookDao
import com.sillytavern.android.world.data.local.dao.WorldEntryDao
import com.sillytavern.android.world.data.local.entity.CharacterRelationEntity
import com.sillytavern.android.world.data.local.entity.WorldBookEntity
import com.sillytavern.android.world.data.local.entity.WorldEntryEntity

@Database(
    entities = [
        CharacterEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        WorldBookEntity::class,
        WorldEntryEntity::class,
        CharacterRelationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun worldBookDao(): WorldBookDao
    abstract fun worldEntryDao(): WorldEntryDao
    abstract fun characterRelationDao(): CharacterRelationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sillytavern_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
