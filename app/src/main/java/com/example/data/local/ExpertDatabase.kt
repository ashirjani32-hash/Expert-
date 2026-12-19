package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatMessageEntity::class,
        MemoryNoteEntity::class,
        CustomSkillEntity::class,
        SwarmLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ExpertDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun memoryNoteDao(): MemoryNoteDao
    abstract fun customSkillDao(): CustomSkillDao
    abstract fun swarmLogDao(): SwarmLogDao

    companion object {
        @Volatile
        private var INSTANCE: ExpertDatabase? = null

        fun getInstance(context: Context): ExpertDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExpertDatabase::class.java,
                    "expert_ai_db"
                ).build().also { INSTANCE = it }
            }
    }
}
