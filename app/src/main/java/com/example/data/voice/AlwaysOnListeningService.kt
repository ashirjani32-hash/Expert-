package com.example.data.voice

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "AlwaysOnService"
private const val CHANNEL_ID = "expert_always_on_channel"
private const val NOTIFICATION_ID = 4109

object AlwaysOnBus {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _heardText = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val heardText: SharedFlow<String> = _heardText.asSharedFlow()

    private val _statusNote = MutableStateFlow("Off")
    val statusNote: StateFlow<String> = _statusNote.asStateFlow()

    internal fun setRunning(running: Boolean, note: String) {
        _isRunning.value = running
        _statusNote.value = note
    }

    internal fun emitHeard(text: String) {
        _heardText.tryEmit(text)
    }
}

class AlwaysOnListeningService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var keepAlive = false
    private var languageTag = "ur-PK"
    private var wakeWord = "expert"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfCleanly()
            return START_NOT_STICKY
        }

        val hasMicPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasMicPermission) {
            Log.w(TAG, "Cannot start always-on mic without RECORD_AUDIO permission.")
            AlwaysOnBus.setRunning(false, "Mic permission required")
            stopSelf()
            return START_NOT_STICKY
        }

        languageTag = intent?.getStringExtra(EXTRA_LANGUAGE_TAG) ?: "ur-PK"
        wakeWord = intent?.getStringExtra(EXTRA_WAKE_WORD)?.trim()?.lowercase().orEmpty()
        keepAlive = true

        try {
            val notification = buildNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            acquireWakeLock()
            AlwaysOnBus.setRunning(true, "Always-On Listening")
            startRecognitionLoop()
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException starting microphone FGS", e)
            AlwaysOnBus.setRunning(false, "Blocked by OS permission")
            stopSelf()
            return START_NOT_STICKY
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start microphone FGS", e)
            AlwaysOnBus.setRunning(false, e.localizedMessage ?: "Start failed")
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (wakeLock == null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ExpertAI::AlwaysOnMic").apply {
                    setReferenceCounted(false)
                }
            }
            wakeLock?.acquire(60 * 60 * 1000L) // capped 1-hour renewable window for safety
        } catch (e: Exception) {
            Log.w(TAG, "Could not acquire wake lock", e)
        }
    }

    private fun startRecognitionLoop() {
        if (!keepAlive) return
        mainHandler.post {
            if (!keepAlive || !SpeechRecognizer.isRecognitionAvailable(this)) return@post
            try {
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            AlwaysOnBus.setRunning(true, "Listening in background")
                        }

                        override fun onBeginningOfSpeech() = Unit
                        override fun onRmsChanged(rmsdB: Float) = Unit
                        override fun onBufferReceived(buffer: ByteArray?) = Unit
                        override fun onEndOfSpeech() = Unit
                        override fun onPartialResults(partialResults: Bundle?) = Unit
                        override fun onEvent(eventType: Int, params: Bundle?) = Unit

                        override fun onError(error: Int) {
                            if (keepAlive) {
                                val delay = if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 1200L else 600L
                                mainHandler.postDelayed({ startRecognitionLoop() }, delay)
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            val heard = results
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (heard.isNotBlank()) {
                                if (wakeWord.isBlank() || heard.lowercase().contains(wakeWord)) {
                                    AlwaysOnBus.emitHeard(heard)
                                }
                            }
                            if (keepAlive) {
                                mainHandler.postDelayed({ startRecognitionLoop() }, 400L)
                            }
                        }
                    })
                }
                val recIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
                }
                recognizer?.startListening(recIntent)
            } catch (e: Exception) {
                Log.w(TAG, "Background recognizer loop error", e)
                if (keepAlive) {
                    mainHandler.postDelayed({ startRecognitionLoop() }, 1500L)
                }
            }
        }
    }

    private fun stopSelfCleanly() {
        keepAlive = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        AlwaysOnBus.setRunning(false, "Off")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        keepAlive = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        AlwaysOnBus.setRunning(false, "Off")
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AlwaysOnListeningService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.notification_listening_title))
            .setContentText(getString(R.string.notification_listening_text))
            .setOngoing(true)
            .setContentIntent(openPi)
            .addAction(0, getString(R.string.action_stop), stopPi)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val ACTION_START = "com.example.action.ALWAYS_ON_START"
        const val ACTION_STOP = "com.example.action.ALWAYS_ON_STOP"
        const val EXTRA_LANGUAGE_TAG = "extra_language_tag"
        const val EXTRA_WAKE_WORD = "extra_wake_word"

        fun start(context: Context, languageTag: String, wakeWord: String) {
            val intent = Intent(context, AlwaysOnListeningService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_LANGUAGE_TAG, languageTag)
                putExtra(EXTRA_WAKE_WORD, wakeWord)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AlwaysOnListeningService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
