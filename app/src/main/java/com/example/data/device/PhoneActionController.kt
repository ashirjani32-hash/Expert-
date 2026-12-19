package com.example.data.device

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URLEncoder

private const val TAG = "PhoneActionController"

data class PhoneCommand(
    val action: String, // "NONE", "OPEN_APP", "SEND_WHATSAPP", "SEND_SMS", "DIAL", "TORCH_ON", "TORCH_OFF", "VOLUME_UP", "VOLUME_DOWN", "VOLUME_SET", "MUTE", "SET_ALARM", "SET_TIMER", "SEARCH_WEB", "SEARCH_YOUTUBE", "OPEN_MAPS", "OPEN_CAMERA", "OPEN_SETTINGS", "SEND_EMAIL"
    val target: String = "",
    val text: String = "",
    val hour: Int = -1,
    val minute: Int = -1,
    val seconds: Int = -1,
    val level: Int = -1
)

class PhoneActionController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    private val _torchOn = MutableStateFlow(false)
    val torchOn: StateFlow<Boolean> = _torchOn.asStateFlow()

    private val _volumeFraction = MutableStateFlow(readCurrentMediaVolumeFraction())
    val volumeFraction: StateFlow<Float> = _volumeFraction.asStateFlow()

    private val appPackageMap = mapOf(
        "whatsapp" to "com.whatsapp",
        "wa" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "youtube" to "com.google.android.youtube",
        "yt" to "com.google.android.youtube",
        "instagram" to "com.instagram.android",
        "insta" to "com.instagram.android",
        "chrome" to "com.android.chrome",
        "browser" to "com.android.chrome",
        "maps" to "com.google.android.apps.maps",
        "google maps" to "com.google.android.apps.maps",
        "facebook" to "com.facebook.katana",
        "fb" to "com.facebook.katana",
        "tiktok" to "com.zhiliaoapp.musically",
        "telegram" to "org.telegram.messenger",
        "play store" to "com.android.vending",
        "playstore" to "com.android.vending",
        "calculator" to "com.google.android.calculator",
        "gmail" to "com.google.android.gm",
        "email" to "com.google.android.gm",
        "messages" to "com.google.android.apps.messaging",
        "sms" to "com.google.android.apps.messaging"
    )

    fun refreshVolume() {
        _volumeFraction.value = readCurrentMediaVolumeFraction()
    }

    private fun readCurrentMediaVolumeFraction(): Float {
        return try {
            val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            cur.toFloat() / max.toFloat()
        } catch (_: Exception) {
            0.5f
        }
    }

    fun setMediaVolumeFraction(fraction: Float): String {
        return try {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).toInt()
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            _volumeFraction.value = target.toFloat() / max.toFloat()
            val percent = ((target.toFloat() / max.toFloat()) * 100).toInt()
            "Media volume set to $percent%."
        } catch (e: Exception) {
            Log.e(TAG, "Volume set failed", e)
            "Could not adjust volume: ${e.localizedMessage ?: "error"}"
        }
    }

    fun adjustVolume(deltaSteps: Int): String {
        return try {
            val dir = if (deltaSteps >= 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
            repeat(kotlin.math.abs(deltaSteps).coerceIn(1, 5)) {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI)
            }
            refreshVolume()
            val pct = (_volumeFraction.value * 100).toInt()
            "Volume adjusted to $pct%."
        } catch (e: Exception) {
            "Volume change failed."
        }
    }

    fun toggleTorch(enable: Boolean): String {
        return try {
            val camId = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (camId == null) {
                return "No flashlight available on this device."
            }
            cameraManager.setTorchMode(camId, enable)
            _torchOn.value = enable
            if (enable) "Flashlight turned ON." else "Flashlight turned OFF."
        } catch (e: Exception) {
            Log.e(TAG, "Torch toggle failed", e)
            "Could not toggle flashlight: ${e.localizedMessage ?: "unavailable"}"
        }
    }

    fun openApp(nameOrPkg: String): String {
        val key = nameOrPkg.trim().lowercase()
        when (key) {
            "camera" -> return openCamera()
            "settings" -> return openSettingsPanel("main")
            "phone", "dialer", "call" -> return dialNumber("")
            "wifi", "wi-fi" -> return openSettingsPanel("wifi")
            "bluetooth" -> return openSettingsPanel("bluetooth")
            "display", "brightness" -> return openSettingsPanel("display")
            "sound" -> return openSettingsPanel("sound")
            "battery" -> return openSettingsPanel("battery")
        }
        val pkg = appPackageMap[key]
            ?: appPackageMap.entries.firstOrNull { key.contains(it.key) }?.value
            ?: if (key.contains(".")) key else null

        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                return "Opening ${nameOrPkg.ifBlank { pkg }}."
            }
        }
        // Fallback to safe web/store lookup
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=${encode(nameOrPkg)}&c=apps"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "$nameOrPkg not found on device — opened Play Store search."
        } catch (_: Exception) {
            "Could not find app '$nameOrPkg' on this phone."
        }
    }

    fun sendWhatsApp(phoneOrBlank: String, message: String): String {
        val digits = phoneOrBlank.filter { it.isDigit() }
        val encoded = encode(message)
        return try {
            val url = if (digits.length >= 7) {
                "https://api.whatsapp.com/send?phone=$digits&text=$encoded"
            } else {
                "https://api.whatsapp.com/send?text=$encoded"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opened WhatsApp with your message ready — tap Send."
        } catch (_: Exception) {
            sendSms(phoneOrBlank, message)
        }
    }

    fun sendSms(phone: String, message: String): String {
        return try {
            val uri = Uri.parse("smsto:${Uri.encode(phone.trim())}")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opened SMS composer with your message ready — tap Send."
        } catch (_: Exception) {
            "Could not open SMS app on this device."
        }
    }

    fun dialNumber(number: String): String {
        return try {
            val cleaned = number.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            if (cleaned.isBlank()) "Opened Phone dialer." else "Dialer ready for $cleaned — tap Call."
        } catch (_: Exception) {
            "Could not open Phone dialer."
        }
    }

    fun openCamera(): String {
        return try {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Camera opened."
        } catch (_: Exception) {
            "Could not open Camera app."
        }
    }

    fun setAlarm(hour: Int, minute: Int, label: String): String {
        return try {
            val safeHour = if (hour in 0..23) hour else 7
            val safeMin = if (minute in 0..59) minute else 0
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, safeHour)
                putExtra(AlarmClock.EXTRA_MINUTES, safeMin)
                putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "Expert Alarm" })
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Alarm set for %02d:%02d.".format(safeHour, safeMin)
        } catch (_: Exception) {
            "Could not open Clock alarm app."
        }
    }

    fun setTimer(seconds: Int, label: String): String {
        return try {
            val safeSec = seconds.coerceAtLeast(5)
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, safeSec)
                putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "Expert Timer" })
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Timer set for ${safeSec}s."
        } catch (_: Exception) {
            "Could not open Clock timer app."
        }
    }

    fun searchWeb(query: String): String {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${encode(query)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Searching Google for \"$query\"."
        } catch (_: Exception) {
            "Could not open browser."
        }
    }

    fun searchYouTube(query: String): String {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${encode(query)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opening YouTube for \"$query\"."
        } catch (_: Exception) {
            "Could not open YouTube."
        }
    }

    fun openMaps(query: String): String {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${encode(query)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opening Maps for \"$query\"."
        } catch (_: Exception) {
            searchWeb("$query map")
        }
    }

    fun sendEmail(to: String, subject: String, body: String): String {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(to)}")).apply {
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Opened Email draft — review and tap Send."
        } catch (_: Exception) {
            "Could not open Email app."
        }
    }

    fun openSettingsPanel(panel: String): String {
        val action = when (panel.lowercase()) {
            "wifi", "wi-fi" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_WIFI else Settings.ACTION_WIFI_SETTINGS
            "internet", "data" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_NETWORK_OPERATOR_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "display", "brightness" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound", "volume" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_VOLUME else Settings.ACTION_SOUND_SETTINGS
            "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "apps" -> Settings.ACTION_APPLICATION_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        return try {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            "Opened ${panel.replaceFirstChar { it.uppercase() }} settings."
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Opened phone Settings."
            } catch (_: Exception) {
                "Could not open Settings."
            }
        }
    }

    fun execute(command: PhoneCommand): String? {
        return when (command.action.uppercase()) {
            "OPEN_APP" -> openApp(command.target)
            "SEND_WHATSAPP" -> sendWhatsApp(command.target, command.text)
            "SEND_SMS" -> sendSms(command.target, command.text)
            "DIAL" -> dialNumber(command.target)
            "TORCH_ON" -> toggleTorch(true)
            "TORCH_OFF" -> toggleTorch(false)
            "VOLUME_UP" -> adjustVolume(2)
            "VOLUME_DOWN" -> adjustVolume(-2)
            "MUTE" -> setMediaVolumeFraction(0f)
            "VOLUME_SET" -> setMediaVolumeFraction((command.level.coerceIn(0, 100)) / 100f)
            "SET_ALARM" -> setAlarm(command.hour, command.minute, command.text)
            "SET_TIMER" -> setTimer(if (command.seconds > 0) command.seconds else 60, command.text)
            "SEARCH_WEB" -> searchWeb(command.text.ifBlank { command.target })
            "SEARCH_YOUTUBE" -> searchYouTube(command.text.ifBlank { command.target })
            "OPEN_MAPS" -> openMaps(command.text.ifBlank { command.target })
            "OPEN_CAMERA" -> openCamera()
            "OPEN_SETTINGS" -> openSettingsPanel(command.target.ifBlank { "main" })
            "SEND_EMAIL" -> sendEmail(command.target, "Message from Expert", command.text)
            else -> null
        }
    }

    private fun encode(s: String): String = try {
        URLEncoder.encode(s, "UTF-8")
    } catch (_: Exception) {
        s
    }
}
