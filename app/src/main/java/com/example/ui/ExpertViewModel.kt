package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ExpertAiEngine
import com.example.data.device.PhoneActionController
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CustomSkillEntity
import com.example.data.local.ExpertDatabase
import com.example.data.local.ExpertRepository
import com.example.data.local.ExpertSettings
import com.example.data.local.InstantCommandParser
import com.example.data.local.MemoryNoteEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.SwarmLogEntity
import com.example.data.model.AppScreen
import com.example.data.model.findLanguageByCode
import com.example.data.model.findPersonaById
import com.example.data.voice.AlwaysOnBus
import com.example.data.voice.AlwaysOnListeningService
import com.example.data.voice.VoiceManager
import com.example.data.voice.VoiceOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.max

private const val TAG = "ExpertViewModel"

class ExpertViewModel(application: Application) : AndroidViewModel(application) {

    private val context get() = getApplication<Application>()
    private val db = ExpertDatabase.getInstance(context)
    private val repository = ExpertRepository(db)
    private val prefs = PreferencesManager(context)
    private val aiEngine = ExpertAiEngine()
    val voiceManager = VoiceManager(context)
    val phoneController = PhoneActionController(context)

    val torchOn: StateFlow<Boolean> = phoneController.torchOn
    val volumeFraction: StateFlow<Float> = phoneController.volumeFraction

    val settings: StateFlow<ExpertSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ExpertSettings())

    val messages: StateFlow<List<ChatMessageEntity>> = repository.messages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryNoteEntity>> = repository.memories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<CustomSkillEntity>> = repository.skills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val swarmLogs: StateFlow<List<SwarmLogEntity>> = repository.swarmLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableVoices: StateFlow<List<VoiceOption>> = voiceManager.availableVoices
    val isListening: StateFlow<Boolean> = voiceManager.isListening
    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking
    val partialText: StateFlow<String> = voiceManager.partialText
    val audioLevel: StateFlow<Float> = voiceManager.audioLevel
    val alwaysOnRunning: StateFlow<Boolean> = AlwaysOnBus.isRunning
    val alwaysOnStatus: StateFlow<String> = AlwaysOnBus.statusNote

    private val _currentScreen = MutableStateFlow(AppScreen.LIVE_CALL)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _liveCallActive = MutableStateFlow(false)
    val liveCallActive: StateFlow<Boolean> = _liveCallActive.asStateFlow()

    private val _liveSubtitle = MutableStateFlow("Assalam-o-Alaikum! Call button ya Mic dabayein — main sun raha hoon.")
    val liveSubtitle: StateFlow<String> = _liveSubtitle.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _isSwarmRunning = MutableStateFlow(false)
    val isSwarmRunning: StateFlow<Boolean> = _isSwarmRunning.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _attachedImageUri = MutableStateFlow<Uri?>(null)
    val attachedImageUri: StateFlow<Uri?> = _attachedImageUri.asStateFlow()

    private val _infoToast = MutableStateFlow<String?>(null)
    val infoToast: StateFlow<String?> = _infoToast.asStateFlow()

    private var activeAiJob: Job? = null
    private var activeSpeakJob: Job? = null

    init {
        voiceManager.onTtsError = { err ->
            _errorMessage.value = err
        }
        viewModelScope.launch {
            repository.seedDefaultSkillsIfEmpty()
        }
        viewModelScope.launch {
            AlwaysOnBus.heardText.collect { heard ->
                Log.d(TAG, "Always-on heard: $heard")
                sendPrompt(
                    prompt = heard,
                    isVoiceCallMode = true,
                    fromVoice = true
                )
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearToast() {
        _infoToast.value = null
    }

    fun attachImage(uri: Uri?) {
        _attachedImageUri.value = uri
    }

    fun toggleLiveCall() {
        if (_liveCallActive.value) {
            endLiveCall()
        } else {
            startLiveCall()
        }
    }

    fun startLiveCall() {
        _liveCallActive.value = true
        _errorMessage.value = null
        val persona = findPersonaById(settings.value.personaId)
        val greeting = when (settings.value.languageCode) {
            "ur" -> "السلام علیکم! میں سن رہا ہوں، بتائیں کیا بات کرنی ہے؟"
            "en" -> "Hey! I am in ${persona.title} and listening. What is on your mind?"
            "hi" -> "नमस्ते! मैं सुन रहा हूँ, बताइए क्या बात करनी है?"
            else -> persona.liveGreeting
        }
        _liveSubtitle.value = greeting

        // Speak greeting out loud FIRST, then automatically begin continuous listening!
        speakText(greeting) {
            if (_liveCallActive.value) {
                voiceManager.startListening(
                    languageCode = settings.value.languageCode,
                    continuous = true,
                    onResult = { spokenText ->
                        _liveSubtitle.value = "You: $spokenText"
                        sendPrompt(
                            prompt = spokenText,
                            isVoiceCallMode = true,
                            fromVoice = true
                        )
                    },
                    onError = { err ->
                        _errorMessage.value = err
                    }
                )
            }
        }
    }

    fun endLiveCall() {
        _liveCallActive.value = false
        activeAiJob?.cancel()
        activeSpeakJob?.cancel()
        voiceManager.stopListening()
        voiceManager.stopSpeaking()
        _isThinking.value = false
        _liveSubtitle.value = "Call paused. Tap green Call button anytime to talk live."
    }

    fun startSingleVoiceInput(forLiveMode: Boolean) {
        _errorMessage.value = null
        activeSpeakJob?.cancel()
        voiceManager.startListening(
            languageCode = settings.value.languageCode,
            continuous = forLiveMode && _liveCallActive.value,
            onResult = { spoken ->
                sendPrompt(
                    prompt = spoken,
                    isVoiceCallMode = forLiveMode,
                    fromVoice = true
                )
            },
            onError = { err ->
                _errorMessage.value = err
            }
        )
    }

    fun stopAllAudio() {
        activeAiJob?.cancel()
        activeSpeakJob?.cancel()
        voiceManager.stopSpeaking()
        voiceManager.stopListening()
        _isThinking.value = false
        _liveCallActive.value = false
        _infoToast.value = "Audio stopped"
    }

    fun toggleAlwaysOnService(enable: Boolean) {
        viewModelScope.launch {
            prefs.setAlwaysOnMic(enable)
        }
        val langTag = findLanguageByCode(settings.value.languageCode).sttTag
        val wakeWord = settings.value.wakeWord
        if (enable) {
            try {
                AlwaysOnListeningService.start(context, langTag, wakeWord)
                _infoToast.value = "Always-On mic active in background"
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start always-on service", e)
                _errorMessage.value = e.localizedMessage ?: "Could not start background mic"
                viewModelScope.launch { prefs.setAlwaysOnMic(false) }
            }
        } else {
            try {
                AlwaysOnListeningService.stop(context)
                _infoToast.value = "Always-On mic paused"
            } catch (_: Exception) {
            }
        }
    }

    fun sendPrompt(
        prompt: String,
        isVoiceCallMode: Boolean = false,
        fromVoice: Boolean = false
    ) {
        val imageUri = _attachedImageUri.value
        val trimmed = prompt.trim()
        if (trimmed.isBlank() && imageUri == null) return

        val displayUserText = if (trimmed.isBlank()) "Analyze this photo" else trimmed
        _attachedImageUri.value = null
        _errorMessage.value = null
        activeSpeakJob?.cancel()
        voiceManager.stopSpeaking()

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _isThinking.value = true
            val currentSettings = settings.value
            val currentHistory = messages.value
            val currentMemories = memories.value
            val currentSkills = skills.value
            val modeLabel = if (isVoiceCallMode) "LIVE" else "CHAT"

            var assistantRowId = -1L
            try {
                repository.insertMessage(
                    role = "user",
                    content = displayUserText,
                    imageUri = imageUri?.toString(),
                    mode = modeLabel
                )
                assistantRowId = repository.insertMessage(
                    role = "model",
                    content = "",
                    mode = modeLabel
                )

                val bitmap = imageUri?.let { loadScaledBitmap(it) }
                if (isVoiceCallMode) {
                    _liveSubtitle.value = "Soch raha hoon..."
                }

                // 1. ZERO-DELAY LOCAL MEMORY SAVE ("Mera naam...", "Yaad rakhna...", "password ...")
                if (bitmap == null) {
                    val memoryIntent = InstantCommandParser.detectMemoryToSave(displayUserText)
                    if (memoryIntent != null) {
                        if (!memoryIntent.extractedUserName.isNullOrBlank()) {
                            prefs.setUserName(memoryIntent.extractedUserName)
                        }
                        repository.addMemory(memoryIntent.fact, memoryIntent.category)
                        val reply = when (memoryIntent.category) {
                            "Identity" -> "Yaad rakh liya! Aaj se main aapko ${memoryIntent.extractedUserName} bulaoonga."
                            "Secret" -> "Done! Yeh private info maine sirf aapke phone ki local memory vault mein safely save kar li hai. Jab bhi poochein main bata doonga."
                            else -> "Bilkul yaad rakh liya! Jab bhi aap poocheinge mujhe yeh yaad rahega."
                        }
                        repository.updateMessageContent(assistantRowId, reply)
                        if (isVoiceCallMode) _liveSubtitle.value = reply
                        if (currentSettings.autoSpeak || isVoiceCallMode || fromVoice) {
                            speakText(reply) {
                                if (_liveCallActive.value) voiceManager.resumeListeningIfContinuous()
                            }
                        }
                        return@launch
                    }

                    // 2. ZERO-DELAY LOCAL MEMORY RECALL ("Mera naam kya hai?", "Mera password batao")
                    val instantRecall = InstantCommandParser.tryInstantRecall(
                        rawText = displayUserText,
                        userName = currentSettings.userName,
                        memories = currentMemories
                    )
                    if (instantRecall != null) {
                        repository.updateMessageContent(assistantRowId, instantRecall)
                        if (isVoiceCallMode) _liveSubtitle.value = instantRecall
                        if (currentSettings.autoSpeak || isVoiceCallMode || fromVoice) {
                            speakText(instantRecall) {
                                if (_liveCallActive.value) voiceManager.resumeListeningIfContinuous()
                            }
                        }
                        return@launch
                    }

                    // 3. ZERO-DELAY LOCAL PHONE COMMAND (< 1ms instead of blocking cloud call!)
                    val fastCmd = InstantCommandParser.detectFastPhoneCommand(displayUserText)
                    if (fastCmd != null) {
                        val actionSummary = phoneController.execute(fastCmd)
                        if (actionSummary != null) {
                            repository.updateMessageContent(assistantRowId, actionSummary)
                            if (isVoiceCallMode) _liveSubtitle.value = actionSummary
                            _infoToast.value = actionSummary
                            if (currentSettings.autoSpeak || isVoiceCallMode || fromVoice) {
                                speakText(actionSummary) {
                                    if (_liveCallActive.value) voiceManager.resumeListeningIfContinuous()
                                }
                            }
                            return@launch
                        }
                    }
                }

                // 4. Instant streaming Gemini reply via gemini-3.5-flash-lite MINIMAL (no thinking wait!)
                val fullReply = aiEngine.streamReply(
                    userPrompt = displayUserText,
                    historyEntities = currentHistory,
                    imageBitmap = bitmap,
                    settings = currentSettings,
                    memories = currentMemories,
                    skills = currentSkills,
                    isVoiceCallMode = isVoiceCallMode,
                    onChunk = { accumulated ->
                        if (isVoiceCallMode) {
                            _liveSubtitle.value = accumulated
                        }
                        if (assistantRowId > 0L) {
                            viewModelScope.launch {
                                repository.updateMessageContent(assistantRowId, accumulated)
                            }
                        }
                    }
                )

                if (fullReply.isBlank()) {
                    if (assistantRowId > 0L) repository.deleteMessage(assistantRowId)
                    val msg = "Model returned an empty response. Please try again."
                    _errorMessage.value = msg
                    if (isVoiceCallMode) _liveSubtitle.value = msg
                } else {
                    if (assistantRowId > 0L) {
                        repository.updateMessageContent(assistantRowId, fullReply)
                    }
                    if (isVoiceCallMode) {
                        _liveSubtitle.value = fullReply
                    }
                    if (currentSettings.autoSpeak || isVoiceCallMode || fromVoice) {
                        speakText(fullReply) {
                            if (_liveCallActive.value) {
                                voiceManager.resumeListeningIfContinuous()
                            }
                        }
                    } else if (_liveCallActive.value) {
                        voiceManager.resumeListeningIfContinuous()
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                if (assistantRowId > 0L) repository.deleteMessage(assistantRowId)
                val msg = "Connection timed out. Please try again."
                _errorMessage.value = msg
                if (isVoiceCallMode) _liveSubtitle.value = msg
                if (_liveCallActive.value) voiceManager.resumeListeningIfContinuous()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                if (assistantRowId > 0L) repository.deleteMessage(assistantRowId)
                val msg = e.localizedMessage ?: "AI request failed. Please try again."
                _errorMessage.value = msg
                if (isVoiceCallMode) _liveSubtitle.value = msg
                if (_liveCallActive.value) voiceManager.resumeListeningIfContinuous()
            } finally {
                _isThinking.value = false
            }
        }
    }

    fun launchSwarmMission(mission: String) {
        val clean = mission.trim()
        if (clean.isBlank() || _isSwarmRunning.value) return
        _errorMessage.value = null
        viewModelScope.launch {
            _isSwarmRunning.value = true
            try {
                val steps = aiEngine.runSwarmMission(clean, settings.value.languageCode)
                if (steps.isEmpty()) {
                    _errorMessage.value = "Swarm returned no steps. Try a more specific directive."
                } else {
                    val entities = steps.map {
                        SwarmLogEntity(
                            mission = clean,
                            fromAgent = it.fromAgent,
                            toAgent = it.toAgent,
                            message = it.message,
                            status = it.status
                        )
                    }
                    repository.addSwarmLogs(entities)
                    val finalMessage = steps.lastOrNull()?.message.orEmpty()
                    if (settings.value.autoSpeak && finalMessage.isNotBlank()) {
                        speakText(finalMessage)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Swarm mission timed out", e)
                _errorMessage.value = "Swarm timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Swarm mission failed", e)
                _errorMessage.value = e.localizedMessage ?: "Swarm mission failed."
            } finally {
                _isSwarmRunning.value = false
            }
        }
    }

    /**
     * Speaks text using ultra-human Gemini Neural TTS first (when enabled),
     * falling back automatically to upgraded Android TextToSpeech with Roman Urdu smart routing!
     */
    fun speakText(text: String, onFinished: (() -> Unit)? = null) {
        val s = settings.value
        activeSpeakJob?.cancel()
        if (!s.useNeuralVoice) {
            voiceManager.speakDeviceTts(
                rawText = text,
                languageCode = s.languageCode,
                voiceName = s.voiceName,
                pitch = s.speechPitch,
                rate = s.speechRate,
                onFinished = onFinished
            )
            return
        }
        activeSpeakJob = viewModelScope.launch {
            val neural = aiEngine.synthesizeSpeech(
                text = text,
                voiceName = s.geminiVoiceName,
                languageCode = s.languageCode
            )
            if (neural != null && neural.pcmOrWavBytes.isNotEmpty()) {
                voiceManager.playNeuralAudio(
                    audioBytes = neural.pcmOrWavBytes,
                    mimeType = neural.mimeType,
                    onFinished = onFinished
                )
            } else {
                // Seamless fallback to upgraded device TTS
                voiceManager.speakDeviceTts(
                    rawText = text,
                    languageCode = s.languageCode,
                    voiceName = s.voiceName,
                    pitch = s.speechPitch,
                    rate = s.speechRate,
                    onFinished = onFinished
                )
            }
        }
    }

    fun previewCurrentVoice() {
        val s = settings.value
        val persona = findPersonaById(s.personaId)
        val sample = when (s.languageCode) {
            "ur" -> "السلام علیکم! میں ایکسپرٹ ہوں، آپ کا سمارٹ اے آئی اسسٹنٹ۔ بتائیں کیا مدد کروں؟"
            "hi" -> "नमस्ते! मैं एक्सपर्ट हूँ, आपका एडवांस्ड एआई असिस्टेंट। बताइए आज क्या करना है?"
            "ar" -> "مرحباً! أنا إكسبرت، مساعدك الذكي المتعدد اللغات. كيف يمكنني مساعدتك اليوم؟"
            "es" -> "¡Hola! Soy Expert, tu asistente de inteligencia artificial. ¿En qué puedo ayudarte?"
            "ja" -> "こんにちは！エキスパートです。今日はどんなお手伝いをしましょうか？"
            "en" -> "Hello! I am Expert in ${persona.title}. Ready whenever you are."
            else -> persona.liveGreeting
        }
        _infoToast.value = if (s.useNeuralVoice) "${persona.shortLabel} • HD Voice (${s.geminiVoiceName})" else "${persona.shortLabel} • Device voice"
        speakText(sample)
    }

    fun toggleTorch(enable: Boolean) {
        val msg = phoneController.toggleTorch(enable)
        _infoToast.value = msg
    }

    fun setMediaVolume(fraction: Float) {
        phoneController.setMediaVolumeFraction(fraction)
    }

    fun stepMediaVolume(delta: Int) {
        phoneController.adjustVolume(delta)
    }

    fun openDeviceApp(name: String) {
        _infoToast.value = phoneController.openApp(name)
    }

    fun openSettingsPanel(panel: String) {
        _infoToast.value = phoneController.openSettingsPanel(panel)
    }

    fun dispatchWhatsApp(number: String, message: String) {
        _infoToast.value = phoneController.sendWhatsApp(number, message)
    }

    fun dispatchSms(number: String, message: String) {
        _infoToast.value = phoneController.sendSms(number, message)
    }

    fun dialPhoneNumber(number: String) {
        _infoToast.value = phoneController.dialNumber(number)
    }

    fun setDeviceAlarm(hour: Int, minute: Int) {
        _infoToast.value = phoneController.setAlarm(hour, minute, "Expert Alarm")
    }

    fun setDeviceTimer(seconds: Int) {
        _infoToast.value = phoneController.setTimer(seconds, "Expert Timer")
    }

    fun selectTheme(themeId: String) {
        viewModelScope.launch {
            prefs.setThemeId(themeId)
            _infoToast.value = "Theme applied"
        }
    }

    fun selectLanguage(code: String) {
        viewModelScope.launch {
            prefs.setLanguageCode(code)
            _infoToast.value = "Language: ${findLanguageByCode(code).nativeLabel}"
        }
    }

    fun selectPersona(id: String) {
        val persona = findPersonaById(id)
        viewModelScope.launch {
            prefs.setPersonaId(persona.id)
            prefs.setGeminiVoiceName(persona.suggestedVoice)
            prefs.setSpeechPitch(persona.defaultPitch)
            prefs.setSpeechRate(persona.defaultRate)
            _infoToast.value = "Mode: ${persona.title}"
        }
    }

    fun selectVoice(name: String) {
        viewModelScope.launch {
            prefs.setVoiceName(name)
        }
    }

    fun selectGeminiVoice(name: String) {
        viewModelScope.launch {
            prefs.setGeminiVoiceName(name)
            _infoToast.value = "HD Voice: $name"
        }
    }

    fun setUseNeuralVoice(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setUseNeuralVoice(enabled)
            _infoToast.value = if (enabled) "Gemini HD Voice ON" else "Device TTS mode"
        }
    }

    fun setSpeechPitch(pitch: Float) {
        viewModelScope.launch { prefs.setSpeechPitch(pitch) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { prefs.setSpeechRate(rate) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoSpeak(enabled) }
    }

    fun setWakeWord(word: String) {
        viewModelScope.launch { prefs.setWakeWord(word) }
    }

    fun setShowAvatarOverlay(show: Boolean) {
        viewModelScope.launch { prefs.setShowAvatarOverlay(show) }
    }

    fun setAnimateBackground(animate: Boolean) {
        viewModelScope.launch { prefs.setAnimateBackground(animate) }
    }

    fun setCustomSystemPrompt(prompt: String) {
        viewModelScope.launch {
            prefs.setCustomSystemPrompt(prompt)
            _infoToast.value = "Brain prompt saved"
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefs.setUserName(name) }
    }

    fun addMemory(fact: String, category: String) {
        if (fact.isBlank()) return
        viewModelScope.launch {
            repository.addMemory(fact, category)
            _infoToast.value = "Memory saved"
        }
    }

    fun deleteMemory(note: MemoryNoteEntity) {
        viewModelScope.launch { repository.deleteMemory(note) }
    }

    fun addSkill(name: String, description: String, instruction: String) {
        if (name.isBlank() || instruction.isBlank()) return
        viewModelScope.launch {
            repository.addSkill(name, description.ifBlank { "Custom AI skill" }, instruction)
            _infoToast.value = "Skill added"
        }
    }

    fun toggleSkill(skill: CustomSkillEntity) {
        viewModelScope.launch { repository.toggleSkill(skill) }
    }

    fun deleteSkill(skill: CustomSkillEntity) {
        viewModelScope.launch { repository.deleteSkill(skill) }
    }

    fun deleteMessage(id: Long) {
        viewModelScope.launch { repository.deleteMessage(id) }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
            _infoToast.value = "Chat cleared"
        }
    }

    fun clearSwarmLogs() {
        viewModelScope.launch {
            repository.clearSwarmLogs()
            _infoToast.value = "Swarm logs cleared"
        }
    }

    private suspend fun loadScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 1024) (maxDim / 1024).coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode attached image", e)
            null
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeSpeakJob?.cancel()
        voiceManager.release()
    }
}
