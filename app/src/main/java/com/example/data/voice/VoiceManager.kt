package com.example.data.voice

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.model.findLanguageByCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

private const val TAG = "VoiceManager"

data class VoiceOption(
    val name: String,
    val displayLabel: String,
    val localeTag: String,
    val languageName: String,
    val isNetworkRequired: Boolean,
    val quality: Int
)

private data class PendingSpeech(
    val rawText: String,
    val languageCode: String,
    val voiceName: String,
    val pitch: Float,
    val rate: Float,
    val onFinished: (() -> Unit)?
)

class VoiceManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioExecutor = Executors.newSingleThreadExecutor()
    private val playbackCancelled = AtomicBoolean(false)
    private var activeAudioTrack: AudioTrack? = null

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var retriedGoogleTts = false
    private var pendingSpeech: PendingSpeech? = null

    private var speechRecognizer: SpeechRecognizer? = null
    private var continuousListen = false
    private var currentLanguageCode = "roman_ur"
    private var onFinalUtterance: ((String) -> Unit)? = null
    private var onSpeechError: ((String) -> Unit)? = null
    private var onTtsComplete: (() -> Unit)? = null
    var onTtsError: ((String) -> Unit)? = null

    private val _availableVoices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<VoiceOption>> = _availableVoices.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _ttsInitialized = MutableStateFlow(false)
    val ttsInitialized: StateFlow<Boolean> = _ttsInitialized.asStateFlow()

    private val speechAudioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }

    init {
        initTts(enginePackage = null)
    }

    private fun initTts(enginePackage: String?) {
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        ttsReady = false
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setAudioAttributes(speechAudioAttributes)
                    ttsReady = true
                    _ttsInitialized.value = true
                    loadDeviceVoices()
                    setupTtsListener()
                    val queued = pendingSpeech
                    pendingSpeech = null
                    if (queued != null) {
                        mainHandler.post {
                            speakDeviceTts(
                                queued.rawText,
                                queued.languageCode,
                                queued.voiceName,
                                queued.pitch,
                                queued.rate,
                                queued.onFinished
                            )
                        }
                    }
                } else {
                    Log.w(TAG, "TTS init status=$status engine=$enginePackage")
                    if (!retriedGoogleTts && enginePackage == null) {
                        retriedGoogleTts = true
                        mainHandler.post { initTts("com.google.android.tts") }
                    } else {
                        _ttsInitialized.value = false
                    }
                }
            }
            tts = if (enginePackage != null) {
                TextToSpeech(context.applicationContext, listener, enginePackage)
            } else {
                TextToSpeech(context.applicationContext, listener)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            if (!retriedGoogleTts && enginePackage == null) {
                retriedGoogleTts = true
                initTts("com.google.android.tts")
            }
        }
    }

    private fun loadDeviceVoices() {
        val engine = tts ?: return
        val voices = try {
            engine.voices.orEmpty()
                .sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.locale.displayLanguage }, { -it.quality }))
                .map { v ->
                    val country = v.locale.displayCountry.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                    val cleanName = v.name.substringAfterLast("-").replace("_", " ").uppercase(Locale.US)
                    VoiceOption(
                        name = v.name,
                        displayLabel = "${v.locale.displayLanguage}$country • $cleanName",
                        localeTag = v.locale.toLanguageTag(),
                        languageName = v.locale.displayLanguage,
                        isNetworkRequired = v.isNetworkConnectionRequired,
                        quality = v.quality
                    )
                }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query TTS voices", e)
            emptyList()
        }
        _availableVoices.value = voices
    }

    private fun setupTtsListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
                _audioLevel.value = 0.6f
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
                _audioLevel.value = 0f
                mainHandler.post { onTtsComplete?.invoke() }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                _audioLevel.value = 0f
                mainHandler.post {
                    onTtsError?.invoke("Device voice failed — try enabling Gemini HD Voice.")
                    onTtsComplete?.invoke()
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.w(TAG, "TTS utterance error code=$errorCode")
                _isSpeaking.value = false
                _audioLevel.value = 0f
                mainHandler.post {
                    onTtsError?.invoke("Device voice error ($errorCode). Check phone media volume or TTS pack.")
                    onTtsComplete?.invoke()
                }
            }
        })
    }

    /**
     * Plays Gemini Neural TTS raw 16-bit PCM or WAV audio directly through AudioTrack
     * with real-time RMS waveform feedback!
     */
    fun playNeuralAudio(
        audioBytes: ByteArray,
        mimeType: String,
        onFinished: (() -> Unit)? = null
    ) {
        pauseRecognizerForSpeech()
        stopSpeaking()
        playbackCancelled.set(false)
        onTtsComplete = onFinished

        val sampleRate = Regex("rate=(\\d+)").find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
        val hasWavHeader = audioBytes.size > 44 &&
            audioBytes[0] == 'R'.code.toByte() &&
            audioBytes[1] == 'I'.code.toByte() &&
            audioBytes[2] == 'F'.code.toByte() &&
            audioBytes[3] == 'F'.code.toByte()
        val pcmStart = if (hasWavHeader) 44 else 0
        val pcmLength = audioBytes.size - pcmStart
        if (pcmLength <= 0) {
            onFinished?.invoke()
            return
        }

        audioExecutor.execute {
            var track: AudioTrack? = null
            try {
                val minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(speechAudioAttributes)
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                activeAudioTrack = track
                _isSpeaking.value = true
                track.play()

                val chunkSize = minBuffer
                var offset = pcmStart
                while (offset < audioBytes.size && !playbackCancelled.get()) {
                    val toWrite = minOf(chunkSize, audioBytes.size - offset)
                    val written = track.write(audioBytes, offset, toWrite)
                    if (written <= 0) break

                    // Live RMS level for glowing waveform bars
                    var peak = 0
                    var i = offset
                    while (i + 1 < offset + toWrite) {
                        val low = audioBytes[i].toInt() and 0xFF
                        val high = audioBytes[i + 1].toInt()
                        val sample = (high shl 8) or low
                        val a = abs(sample)
                        if (a > peak) peak = a
                        i += 64
                    }
                    _audioLevel.value = (peak / 18000f).coerceIn(0.15f, 1f)
                    offset += written
                }

                if (!playbackCancelled.get()) {
                    try {
                        track.stop()
                    } catch (_: Exception) {
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "AudioTrack neural playback failed", e)
                mainHandler.post {
                    onTtsError?.invoke("Audio playback error: ${e.localizedMessage ?: "unknown"}")
                }
            } finally {
                try {
                    track?.release()
                } catch (_: Exception) {
                }
                if (activeAudioTrack == track) activeAudioTrack = null
                _isSpeaking.value = false
                _audioLevel.value = 0f
                val done = onTtsComplete
                onTtsComplete = null
                if (!playbackCancelled.get()) {
                    mainHandler.post { done?.invoke() }
                }
            }
        }
    }

    /**
     * Upgraded Android TextToSpeech with AudioAttributes.USAGE_MEDIA, smart Roman Urdu mapping,
     * pending queue while warming up, and automatic Locale.US fallback.
     */
    fun speakDeviceTts(
        rawText: String,
        languageCode: String,
        voiceName: String,
        pitch: Float,
        rate: Float,
        onFinished: (() -> Unit)? = null
    ) {
        val cleanText = sanitizeForSpeech(rawText)
        if (cleanText.isBlank()) {
            onFinished?.invoke()
            return
        }
        pauseRecognizerForSpeech()
        val engine = tts
        if (!ttsReady || engine == null) {
            pendingSpeech = PendingSpeech(cleanText, languageCode, voiceName, pitch, rate, onFinished)
            if (engine == null) initTts("com.google.android.tts")
            return
        }

        stopNeuralTrackOnly()
        onTtsComplete = onFinished
        try {
            engine.setAudioAttributes(speechAudioAttributes)
            val voices = engine.voices.orEmpty()

            val chosenVoice = when {
                voiceName.isNotBlank() -> voices.firstOrNull { it.name == voiceName }
                // CRITICAL: Roman Urdu uses Latin script — send to en-IN / hi-IN / en-GB / en-US offline voice
                // instead of Arabic-script ur-PK voice which stays silent on many devices!
                languageCode == "roman_ur" || languageCode == "auto" -> {
                    voices.firstOrNull { !it.isNetworkConnectionRequired && it.locale.language == "en" && it.locale.country == "IN" }
                        ?: voices.firstOrNull { !it.isNetworkConnectionRequired && it.locale.language == "hi" }
                        ?: voices.firstOrNull { !it.isNetworkConnectionRequired && it.locale.language == "en" && it.locale.country == "GB" }
                        ?: voices.firstOrNull { !it.isNetworkConnectionRequired && it.locale.language == "en" }
                }
                else -> {
                    val targetLocale = Locale.forLanguageTag(findLanguageByCode(languageCode).sttTag)
                    voices.firstOrNull {
                        !it.isNetworkConnectionRequired &&
                            it.locale.language.equals(targetLocale.language, ignoreCase = true)
                    } ?: voices.firstOrNull {
                        it.locale.language.equals(targetLocale.language, ignoreCase = true)
                    }
                }
            }

            if (chosenVoice != null) {
                engine.voice = chosenVoice
            } else {
                val targetLocale = if (languageCode == "roman_ur") Locale("en", "IN")
                else Locale.forLanguageTag(findLanguageByCode(languageCode).sttTag)
                val res = engine.setLanguage(targetLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
            }

            engine.setPitch(pitch.coerceIn(0.5f, 2.0f))
            engine.setSpeechRate(rate.coerceIn(0.5f, 2.0f))

            val id = UUID.randomUUID().toString()
            val speakResult = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, id)
            if (speakResult == TextToSpeech.ERROR) {
                Log.w(TAG, "TTS speak returned ERROR; retrying with Locale.US")
                engine.setLanguage(Locale.US)
                val retryResult = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
                if (retryResult == TextToSpeech.ERROR) {
                    _isSpeaking.value = false
                    onTtsError?.invoke("Phone TTS voice is unavailable. Turn on Gemini HD Voice or install Google Speech Services.")
                    onFinished?.invoke()
                    return
                }
            }
            _isSpeaking.value = true
        } catch (e: Exception) {
            Log.e(TAG, "TTS speak failed", e)
            _isSpeaking.value = false
            onTtsError?.invoke("Voice error: ${e.localizedMessage ?: "unable to speak"}")
            onFinished?.invoke()
        }
    }

    private fun stopNeuralTrackOnly() {
        playbackCancelled.set(true)
        try {
            activeAudioTrack?.pause()
            activeAudioTrack?.flush()
            activeAudioTrack?.stop()
        } catch (_: Exception) {
        }
    }

    private fun pauseRecognizerForSpeech() {
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
            } catch (_: Exception) {
            }
            _isListening.value = false
        }
    }

    fun stopSpeaking() {
        stopNeuralTrackOnly()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
        _audioLevel.value = 0f
        onTtsComplete = null
    }

    fun startListening(
        languageCode: String,
        continuous: Boolean,
        onResult: (String) -> Unit,
        onError: ((String) -> Unit)? = null
    ) {
        currentLanguageCode = languageCode
        continuousListen = continuous
        onFinalUtterance = onResult
        onSpeechError = onError

        mainHandler.post {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _isListening.value = false
                onSpeechError?.invoke("Speech recognition unavailable on this device.")
                return@post
            }
            stopSpeaking()
            launchRecognizerInternal()
        }
    }

    private fun launchRecognizerInternal() {
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                        _partialText.value = ""
                    }

                    override fun onBeginningOfSpeech() {
                        _isListening.value = true
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        _audioLevel.value = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        _audioLevel.value = 0f
                    }

                    override fun onError(error: Int) {
                        _audioLevel.value = 0f
                        _isListening.value = false
                        val shouldRetry = continuousListen && (
                            error == SpeechRecognizer.ERROR_NO_MATCH ||
                                error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                            )
                        if (shouldRetry) {
                            mainHandler.postDelayed({
                                if (continuousListen && !_isSpeaking.value) {
                                    launchRecognizerInternal()
                                }
                            }, 500L)
                        } else if (error != SpeechRecognizer.ERROR_CLIENT) {
                            val msg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Mic audio error"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic permission denied"
                                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network needed for speech recognition"
                                else -> "Didn't catch that — tap mic to try again"
                            }
                            onSpeechError?.invoke(msg)
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        _audioLevel.value = 0f
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()?.trim().orEmpty()
                        _partialText.value = ""
                        if (text.isNotBlank()) {
                            onFinalUtterance?.invoke(text)
                        } else if (continuousListen && !_isSpeaking.value) {
                            mainHandler.postDelayed({
                                if (continuousListen && !_isSpeaking.value) {
                                    launchRecognizerInternal()
                                }
                            }, 400L)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull()?.trim().orEmpty()
                        if (partial.isNotBlank()) {
                            _partialText.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }

            val lang = findLanguageByCode(currentLanguageCode)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.sttTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "SpeechRecognizer start failed", e)
            _isListening.value = false
            onSpeechError?.invoke(e.localizedMessage ?: "Mic start failed")
        }
    }

    fun resumeListeningIfContinuous() {
        if (continuousListen && !_isListening.value && !_isSpeaking.value) {
            mainHandler.postDelayed({
                if (continuousListen && !_isListening.value && !_isSpeaking.value) {
                    launchRecognizerInternal()
                }
            }, 350L)
        }
    }

    fun stopListening() {
        continuousListen = false
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
            speechRecognizer = null
            _isListening.value = false
            _partialText.value = ""
            _audioLevel.value = 0f
        }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        audioExecutor.shutdownNow()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    private fun sanitizeForSpeech(text: String): String = text
        .replace(Regex("```[\\s\\S]*?```"), "Code block ready on screen.")
        .replace(Regex("[*_`#~>]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
}
