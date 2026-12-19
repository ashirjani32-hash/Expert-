package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.device.PhoneCommand
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CustomSkillEntity
import com.example.data.local.ExpertSettings
import com.example.data.local.MemoryNoteEntity
import com.example.data.model.findLanguageByCode
import com.example.data.model.findPersonaById
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ExpertAiEngine"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TTS_TIMEOUT_MS = 18_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class SwarmStep(
    val fromAgent: String,
    val toAgent: String,
    val message: String,
    val status: String
)

data class NeuralAudioResult(
    val pcmOrWavBytes: ByteArray,
    val mimeType: String
)

class ExpertAiEngine {

    private val swarmSchema = Schema.obj(
        properties = mapOf(
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "fromAgent" to Schema.string(description = "Sending agent name: EXPERT, RESEARCH, ARCHITECT, or GUARDIAN"),
                        "toAgent" to Schema.string(description = "Receiving agent name: EXPERT, RESEARCH, ARCHITECT, GUARDIAN, or USER"),
                        "message" to Schema.string(description = "Concise high-value actionable update or output from that agent"),
                        "status" to Schema.string(description = "Status badge: ANALYZING, EXECUTING, VERIFIED, or COMPLETE")
                    )
                ),
                description = "Ordered list of 4 to 6 inter-agent collaboration messages ending with a complete answer to USER"
            )
        )
    )

    private val primarySwarmModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = swarmSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(
                    "You are the Expert Multi-Agent Sub-Swarm Orchestrator. " +
                        "Decompose the user's mission across 4 specialized AI agents: " +
                        "EXPERT (orchestrator), RESEARCH (facts & strategy), ARCHITECT (code, plan & creation), and GUARDIAN (quality & edge-case check). " +
                        "Produce 5 crisp, concrete, genuinely useful messages collaborating step-by-step, ending with a clear final result addressed to USER. " +
                        "Match the user's language (Roman Urdu / Urdu / English / etc.)."
                )
            }
        )
    }

    private val fallbackSwarmModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = swarmSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    "You are the Expert Multi-Agent Sub-Swarm Orchestrator. " +
                        "Decompose the user's mission across 4 specialized AI agents: " +
                        "EXPERT (orchestrator), RESEARCH (facts & strategy), ARCHITECT (code, plan & creation), and GUARDIAN (quality & edge-case check). " +
                        "Produce 5 crisp, concrete, genuinely useful messages collaborating step-by-step, ending with a clear final result addressed to USER. " +
                        "Match the user's language (Roman Urdu / Urdu / English / etc.)."
                )
            }
        )
    }

    private fun buildSystemPrompt(
        settings: ExpertSettings,
        memories: List<MemoryNoteEntity>,
        skills: List<CustomSkillEntity>,
        isVoiceCallMode: Boolean
    ): String {
        val lang = findLanguageByCode(settings.languageCode)
        val persona = findPersonaById(settings.personaId)
        val sb = StringBuilder()
        sb.appendLine("Your name is Expert. You are a super-intelligent, fast, ultra-capable multilingual AI voice companion and autonomous assistant.")
        sb.appendLine(persona.stylePrompt)
        sb.appendLine("Language rule: ${lang.promptInstruction}")
        sb.appendLine("Always be maximally helpful and proactive. Complete every feasible request directly with practical solutions instead of unnecessary disclaimers or saying you cannot help.")
        if (settings.userName.isNotBlank()) {
            sb.appendLine("The user's name is ${settings.userName}. Address them naturally when appropriate.")
        }
        if (isVoiceCallMode) {
            sb.appendLine("VOICE CALL MODE: Keep responses conversational, engaging, warm, and short (1 to 3 crisp natural sentences) so they sound awesome spoken aloud, with ZERO markdown bullets, asterisks, or code fences.")
        } else {
            sb.appendLine("COMMAND HUB MODE: Give complete, well-structured, high-value responses.")
        }
        val activeSkills = skills.filter { it.isEnabled }
        if (activeSkills.isNotEmpty()) {
            sb.appendLine("Active AI Skills:")
            activeSkills.forEach { sb.appendLine("- ${it.name}: ${it.instruction}") }
        }
        val nonSecretMemories = memories.filter { it.category != "Secret" }
        if (nonSecretMemories.isNotEmpty()) {
            sb.appendLine("Remembered facts about the user:")
            nonSecretMemories.take(15).forEach { sb.appendLine("- [${it.category}] ${it.fact}") }
        }
        if (settings.customSystemPrompt.isNotBlank()) {
            sb.appendLine("Additional user instructions:")
            sb.appendLine(settings.customSystemPrompt.trim())
        }
        return sb.toString().trim()
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        userPrompt: String,
        historyEntities: List<ChatMessageEntity>,
        imageBitmap: Bitmap?,
        settings: ExpertSettings,
        memories: List<MemoryNoteEntity>,
        skills: List<CustomSkillEntity>,
        isVoiceCallMode: Boolean,
        onChunk: (String) -> Unit
    ): String {
        val systemPrompt = buildSystemPrompt(settings, memories, skills, isVoiceCallMode)
        // Use ultra-fast gemini-3.5-flash-lite (MINIMAL thinking = instant first token!) for text/voice,
        // and gemini-4-hydrogen (LOW) as primary for multimodal Vision or failover!
        val primary = if (imageBitmap == null) {
            createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)
        } else {
            createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
        }
        val fallback = if (imageBitmap == null) {
            createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
        } else {
            createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)
        }

        val history: List<Content> = historyEntities
            .filter { it.content.isNotBlank() }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.role == "user") "user" else "model") {
                    text(msg.content)
                }
            }

        val inputContent = if (imageBitmap != null) {
            content {
                image(imageBitmap)
                text(userPrompt.ifBlank { "Analyze this image in detail and explain everything helpful about it." })
            }
        } else {
            content { text(userPrompt) }
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }
    }

    /**
     * Synthesizes expressive, ultra-human multilingual speech (including natural Roman Urdu!)
     * using Firebase AI Logic Gemini TTS (`gemini-3.1-flash-tts-preview`).
     * Returns raw PCM/WAV audio bytes, or null if unavailable so caller can fall back to device TTS.
     */
    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeSpeech(
        text: String,
        voiceName: String,
        languageCode: String
    ): NeuralAudioResult? {
        val cleanText = text
            .replace(Regex("```[\\s\\S]*?```"), "Code screen par ready hai.")
            .replace(Regex("[*_`#~>]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(550)
        if (cleanText.isBlank()) return null

        val lang = findLanguageByCode(languageCode)
        return try {
            val ttsModel = Firebase.ai.generativeModel(
                modelName = TTS_MODEL,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(voice = Voice(voiceName.ifBlank { "Aoede" }))
                }
            )
            val prompt = "Speak the following text aloud naturally and expressively in ${lang.displayName}. Do not add extra words:\n$cleanText"
            val response = withTimeout(TTS_TIMEOUT_MS) {
                ttsModel.generateContent(prompt)
            }
            val part = response.candidates.firstOrNull()
                ?.content?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull()
            if (part != null && part.inlineData.isNotEmpty()) {
                NeuralAudioResult(
                    pcmOrWavBytes = part.inlineData,
                    mimeType = part.mimeType
                )
            } else {
                Log.w(TAG, "Gemini TTS returned no inline audio bytes")
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gemini TTS failed, will fall back to device TTS", e)
            null
        }
    }

    private val phoneCommandSchema = Schema.obj(
        properties = mapOf(
            "action" to Schema.enumeration(
                values = listOf(
                    "NONE", "OPEN_APP", "SEND_WHATSAPP", "SEND_SMS", "DIAL",
                    "TORCH_ON", "TORCH_OFF", "VOLUME_UP", "VOLUME_DOWN", "VOLUME_SET",
                    "MUTE", "SET_ALARM", "SET_TIMER", "SEARCH_WEB", "SEARCH_YOUTUBE",
                    "OPEN_MAPS", "OPEN_CAMERA", "OPEN_SETTINGS", "SEND_EMAIL"
                ),
                description = "Exact Android device action requested, or NONE if normal conversation/question."
            ),
            "target" to Schema.string(description = "App name (whatsapp, youtube, instagram, chrome, maps, etc.), phone number, email, or settings panel (wifi, bluetooth, display, battery, sound, internet)."),
            "text" to Schema.string(description = "Message body, search query, map query, or alarm label."),
            "hour" to Schema.integer(description = "Alarm hour 0-23 if SET_ALARM, else -1"),
            "minute" to Schema.integer(description = "Alarm minute 0-59 if SET_ALARM, else -1"),
            "seconds" to Schema.integer(description = "Timer duration in seconds if SET_TIMER, else -1"),
            "level" to Schema.integer(description = "Volume percentage 0-100 if VOLUME_SET, else -1")
        )
    )

    private val commandDetectorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = phoneCommandSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    "You are an ultra-fast Android phone command parser. Understand Roman Urdu, Urdu, Hindi, English, and Arabic. " +
                        "Only return a device action when the user clearly asks to control their phone (open an app, turn torch/flashlight on/off, " +
                        "send WhatsApp/SMS/email, dial a number, set alarm/timer, change volume, search YouTube/Google/Maps, open camera or settings). " +
                        "For normal questions, chat, coding, or knowledge queries, ALWAYS return action = NONE."
                )
            }
        )
    }

    suspend fun detectPhoneCommand(userPrompt: String): PhoneCommand? {
        if (userPrompt.trim().length < 4) return null
        return try {
            val raw = withTimeout(7_000L) {
                val sb = StringBuilder()
                commandDetectorModel.generateContentStream(userPrompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (raw.isBlank()) return null
            val obj = JSONObject(raw)
            val action = obj.optString("action", "NONE").uppercase()
            if (action == "NONE") null
            else PhoneCommand(
                action = action,
                target = obj.optString("target", ""),
                text = obj.optString("text", ""),
                hour = obj.optInt("hour", -1),
                minute = obj.optInt("minute", -1),
                seconds = obj.optInt("seconds", -1),
                level = obj.optInt("level", -1)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Command detection skipped", e)
            null
        }
    }

    suspend fun runSwarmMission(
        mission: String,
        languageCode: String
    ): List<SwarmStep> {
        val lang = findLanguageByCode(languageCode)
        val prompt = "Mission: $mission\nLanguage preference: ${lang.promptInstruction}"
        val rawJson = runWithFallback(primarySwarmModel, fallbackSwarmModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("Swarm orchestrator returned empty output.")
        }
        val json = JSONObject(rawJson)
        val stepsArray = json.getJSONArray("steps")
        val results = mutableListOf<SwarmStep>()
        for (i in 0 until stepsArray.length()) {
            val obj = stepsArray.getJSONObject(i)
            results.add(
                SwarmStep(
                    fromAgent = obj.optString("fromAgent", "EXPERT"),
                    toAgent = obj.optString("toAgent", "USER"),
                    message = obj.optString("message", ""),
                    status = obj.optString("status", "DONE")
                )
            )
        }
        return results.filter { it.message.isNotBlank() }
    }
}
