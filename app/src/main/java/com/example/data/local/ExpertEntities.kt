package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val content: String,
    val imageUri: String? = null,
    val mode: String = "LIVE", // "LIVE" or "CHAT"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "memory_notes")
data class MemoryNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fact: String,
    val category: String = "Preference",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_skills")
data class CustomSkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val instruction: String,
    val isEnabled: Boolean = true,
    val iconKey: String = "bolt"
)

@Entity(tableName = "swarm_logs")
data class SwarmLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mission: String,
    val fromAgent: String,
    val toAgent: String,
    val message: String,
    val status: String = "DONE",
    val timestamp: Long = System.currentTimeMillis()
)
