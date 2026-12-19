package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "expert_preferences")

data class ExpertSettings(
    val themeId: String = "emerald_gaze",
    val languageCode: String = "roman_ur",
    val personaId: String = "companion",
    val voiceName: String = "",
    val geminiVoiceName: String = "Aoede",
    val useNeuralVoice: Boolean = true,
    val speechPitch: Float = 1.05f,
    val speechRate: Float = 1.0f,
    val autoSpeak: Boolean = true,
    val alwaysOnMicEnabled: Boolean = false,
    val wakeWord: String = "expert",
    val showLiveAvatarOverlay: Boolean = true,
    val animateThemeBackground: Boolean = true,
    val customSystemPrompt: String = "",
    val userName: String = ""
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val PERSONA_ID = stringPreferencesKey("persona_id")
        val VOICE_NAME = stringPreferencesKey("voice_name")
        val GEMINI_VOICE_NAME = stringPreferencesKey("gemini_voice_name")
        val USE_NEURAL_VOICE = booleanPreferencesKey("use_neural_voice")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val ALWAYS_ON_MIC = booleanPreferencesKey("always_on_mic")
        val WAKE_WORD = stringPreferencesKey("wake_word")
        val SHOW_AVATAR_OVERLAY = booleanPreferencesKey("show_avatar_overlay")
        val ANIMATE_BG = booleanPreferencesKey("animate_bg")
        val CUSTOM_PROMPT = stringPreferencesKey("custom_prompt")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settingsFlow: Flow<ExpertSettings> = context.dataStore.data.map { prefs ->
        ExpertSettings(
            themeId = prefs[Keys.THEME_ID] ?: "emerald_gaze",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "roman_ur",
            personaId = prefs[Keys.PERSONA_ID] ?: "companion",
            voiceName = prefs[Keys.VOICE_NAME] ?: "",
            geminiVoiceName = prefs[Keys.GEMINI_VOICE_NAME] ?: "Aoede",
            useNeuralVoice = prefs[Keys.USE_NEURAL_VOICE] ?: true,
            speechPitch = prefs[Keys.SPEECH_PITCH] ?: 1.05f,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            alwaysOnMicEnabled = prefs[Keys.ALWAYS_ON_MIC] ?: false,
            wakeWord = prefs[Keys.WAKE_WORD] ?: "expert",
            showLiveAvatarOverlay = prefs[Keys.SHOW_AVATAR_OVERLAY] ?: true,
            animateThemeBackground = prefs[Keys.ANIMATE_BG] ?: true,
            customSystemPrompt = prefs[Keys.CUSTOM_PROMPT] ?: "",
            userName = prefs[Keys.USER_NAME] ?: ""
        )
    }

    suspend fun setThemeId(id: String) = context.dataStore.edit { it[Keys.THEME_ID] = id }
    suspend fun setLanguageCode(code: String) = context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    suspend fun setPersonaId(id: String) = context.dataStore.edit { it[Keys.PERSONA_ID] = id }
    suspend fun setVoiceName(name: String) = context.dataStore.edit { it[Keys.VOICE_NAME] = name }
    suspend fun setGeminiVoiceName(name: String) = context.dataStore.edit { it[Keys.GEMINI_VOICE_NAME] = name }
    suspend fun setUseNeuralVoice(enabled: Boolean) = context.dataStore.edit { it[Keys.USE_NEURAL_VOICE] = enabled }
    suspend fun setSpeechPitch(pitch: Float) = context.dataStore.edit { it[Keys.SPEECH_PITCH] = pitch }
    suspend fun setSpeechRate(rate: Float) = context.dataStore.edit { it[Keys.SPEECH_RATE] = rate }
    suspend fun setAutoSpeak(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    suspend fun setAlwaysOnMic(enabled: Boolean) = context.dataStore.edit { it[Keys.ALWAYS_ON_MIC] = enabled }
    suspend fun setWakeWord(word: String) = context.dataStore.edit { it[Keys.WAKE_WORD] = word.trim() }
    suspend fun setShowAvatarOverlay(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_AVATAR_OVERLAY] = show }
    suspend fun setAnimateBackground(animate: Boolean) = context.dataStore.edit { it[Keys.ANIMATE_BG] = animate }
    suspend fun setCustomSystemPrompt(prompt: String) = context.dataStore.edit { it[Keys.CUSTOM_PROMPT] = prompt }
    suspend fun setUserName(name: String) = context.dataStore.edit { it[Keys.USER_NAME] = name.trim() }
}
