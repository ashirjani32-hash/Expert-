package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ExpertRepository(private val db: ExpertDatabase) {
    val messages: Flow<List<ChatMessageEntity>> = db.chatMessageDao().observeAll()
    val memories: Flow<List<MemoryNoteEntity>> = db.memoryNoteDao().observeAll()
    val skills: Flow<List<CustomSkillEntity>> = db.customSkillDao().observeAll()
    val swarmLogs: Flow<List<SwarmLogEntity>> = db.swarmLogDao().observeAll()

    suspend fun insertMessage(role: String, content: String, imageUri: String? = null, mode: String = "LIVE"): Long =
        db.chatMessageDao().insert(
            ChatMessageEntity(role = role, content = content, imageUri = imageUri, mode = mode)
        )

    suspend fun updateMessageContent(id: Long, content: String) =
        db.chatMessageDao().updateContent(id, content)

    suspend fun deleteMessage(id: Long) = db.chatMessageDao().deleteById(id)

    suspend fun clearChat() = db.chatMessageDao().clearAll()

    suspend fun addMemory(fact: String, category: String = "Preference") {
        db.memoryNoteDao().insert(MemoryNoteEntity(fact = fact.trim(), category = category))
    }

    suspend fun deleteMemory(note: MemoryNoteEntity) = db.memoryNoteDao().delete(note)

    suspend fun addSkill(name: String, description: String, instruction: String, iconKey: String = "bolt") {
        db.customSkillDao().insert(
            CustomSkillEntity(
                name = name.trim(),
                description = description.trim(),
                instruction = instruction.trim(),
                isEnabled = true,
                iconKey = iconKey
            )
        )
    }

    suspend fun toggleSkill(skill: CustomSkillEntity) {
        db.customSkillDao().update(skill.copy(isEnabled = !skill.isEnabled))
    }

    suspend fun deleteSkill(skill: CustomSkillEntity) = db.customSkillDao().delete(skill)

    suspend fun seedDefaultSkillsIfEmpty() {
        if (db.customSkillDao().count() == 0) {
            val defaults = listOf(
                CustomSkillEntity(
                    name = "Universal Translator",
                    description = "Instant fluent translation across 100+ languages & Roman Urdu",
                    instruction = "When asked to translate, provide natural idiomatic translation plus brief pronunciation tips.",
                    isEnabled = true,
                    iconKey = "translate"
                ),
                CustomSkillEntity(
                    name = "Senior Code Architect",
                    description = "Writes clean Kotlin, Python, JS, Flutter, HTML & fixes bugs",
                    instruction = "When coding is requested, deliver complete runnable code with concise explanation and edge-case safety.",
                    isEnabled = true,
                    iconKey = "code"
                ),
                CustomSkillEntity(
                    name = "Shayari & Story Ustad",
                    description = "Poetic Urdu ghazals, Roman Urdu quotes & cinematic scripts",
                    instruction = "Craft emotionally resonant poetry, ghazals, or stories with vivid imagery.",
                    isEnabled = false,
                    iconKey = "auto_awesome"
                ),
                CustomSkillEntity(
                    name = "Deep Research Analyst",
                    description = "Breaks down complex topics into clear steps & comparisons",
                    instruction = "Structure analytical answers clearly with pros, cons, key insights, and a direct recommendation.",
                    isEnabled = true,
                    iconKey = "psychology"
                )
            )
            defaults.forEach { db.customSkillDao().insert(it) }
        }
    }

    suspend fun addSwarmLogs(logs: List<SwarmLogEntity>) = db.swarmLogDao().insertAll(logs)

    suspend fun clearSwarmLogs() = db.swarmLogDao().clearAll()
}
