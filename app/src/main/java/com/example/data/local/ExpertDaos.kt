package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET content = :content WHERE id = :id")
    suspend fun updateContent(id: Long, content: String)

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface MemoryNoteDao {
    @Query("SELECT * FROM memory_notes ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MemoryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: MemoryNoteEntity): Long

    @Delete
    suspend fun delete(note: MemoryNoteEntity)
}

@Dao
interface CustomSkillDao {
    @Query("SELECT * FROM custom_skills ORDER BY id ASC")
    fun observeAll(): Flow<List<CustomSkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(skill: CustomSkillEntity): Long

    @Update
    suspend fun update(skill: CustomSkillEntity)

    @Delete
    suspend fun delete(skill: CustomSkillEntity)

    @Query("SELECT COUNT(*) FROM custom_skills")
    suspend fun count(): Int
}

@Dao
interface SwarmLogDao {
    @Query("SELECT * FROM swarm_logs ORDER BY timestamp ASC, id ASC")
    fun observeAll(): Flow<List<SwarmLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SwarmLogEntity>)

    @Query("DELETE FROM swarm_logs")
    suspend fun clearAll()
}
