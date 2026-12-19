package com.example.data.local

import com.example.data.device.PhoneCommand

data class ParsedMemoryIntent(
    val fact: String,
    val category: String, // "Identity", "Secret", "Personal"
    val extractedUserName: String? = null
)

/**
 * Zero-latency (< 1ms) on-device parser for:
 * 1. Instant phone control commands (avoids blocking cloud round-trips on normal questions!)
 * 2. Automatic memory saving ("Mera naam ...", "Yaad rakhna ...", "Mera ... password ... hai")
 * 3. Instant local recall ("Mera naam kya hai?", "Mera saved password batao")
 */
object InstantCommandParser {

    private val namePatterns = listOf(
        Regex("""(?:mera naam|mera name|my name is|i am|mujhe)\s+([A-Za-z][A-Za-z\s]{1,28}?)(?:\s+(?:hai|hy|h|bulana|bulao|kaho|rakhna)|\s*$)""", RegexOption.IGNORE_CASE),
        Regex("""(?:call me)\s+([A-Za-z][A-Za-z\s]{1,28})""", RegexOption.IGNORE_CASE)
    )

    private val rememberKeywords = listOf(
        "yaad rakhna", "yad rakhna", "yaad rakho", "yad rakho",
        "yaad rakh", "yad rakh", "remember that", "remember my",
        "remember this", "save this", "note this", "save kar",
        "note kar", "yaad kar lo", "yad kar lo"
    )

    private val secretKeywords = listOf(
        "password", "passcode", "pass ", "pin ", "pin:", "pin code",
        "wifi code", "secret code", "lock code", "atm pin", "otp", "wifi key", "secret"
    )

    fun detectMemoryToSave(rawText: String): ParsedMemoryIntent? {
        val text = rawText.trim()
        if (text.length < 5) return null
        val lower = text.lowercase()

        // Don't treat questions as save commands
        if (lower.contains("kya hai") || lower.contains("kya tha") || lower.contains("what is") || lower.endsWith("?")) {
            return null
        }

        // 1. Name capture
        for (regex in namePatterns) {
            val match = regex.find(text)
            if (match != null) {
                val name = match.groupValues[1].trim()
                    .replace(Regex("""\b(hai|hy|mera|naam|name)\b""", RegexOption.IGNORE_CASE), "")
                    .trim()
                if (name.length in 2..28 && !name.lowercase().contains("kya")) {
                    return ParsedMemoryIntent(
                        fact = "User's name is $name",
                        category = "Identity",
                        extractedUserName = name
                    )
                }
            }
        }

        // 2. Explicit remember or secret fact capture
        val hasRemember = rememberKeywords.any { lower.contains(it) }
        val hasSecret = secretKeywords.any { lower.contains(it) }
        if (hasRemember || (hasSecret && (lower.contains("hai") || lower.contains("hy") || lower.contains("is") || lower.contains("=" ) || lower.contains(":")))) {
            val cleaned = text
                .replace(Regex("""^(?:bhai|expert|please|plz|yaar)?\s*,?\s*(?:yeh|ye|meri|mera)?\s*(?:baat\s+)?(?:yaad rakhna|yad rakhna|yaad rakho|yad rakho|yaad rakh|yad rakh|remember that|remember this|remember|save kar lo|save karo|save this|note kar lo|note karo)\s*(?:ke|k|ki|that|:)?\s*""", RegexOption.IGNORE_CASE), "")
                .trim()
            if (cleaned.length >= 3) {
                return ParsedMemoryIntent(
                    fact = cleaned,
                    category = if (hasSecret) "Secret" else "Personal"
                )
            }
        }
        return null
    }

    /**
     * Checks if user is directly asking to recall saved local memories (name, password, or saved facts).
     * Returns an instant (< 2ms) answer directly from Room state!
     */
    fun tryInstantRecall(
        rawText: String,
        userName: String,
        memories: List<MemoryNoteEntity>
    ): String? {
        val lower = rawText.trim().lowercase()
        val isQuestion = lower.contains("kya") || lower.contains("batao") || lower.contains("bata") ||
            lower.contains("what") || lower.contains("tell me") || lower.contains("show") || lower.contains("recall") || lower.endsWith("?")
        if (!isQuestion) return null

        // Asking for their name
        if (lower.contains("mera naam") || lower.contains("mera name") || lower.contains("my name")) {
            val name = userName.ifBlank {
                memories.firstOrNull { it.category == "Identity" }?.fact
                    ?.substringAfter("is ")?.trim().orEmpty()
            }
            return if (name.isNotBlank()) "Aapka naam $name hai! Mujhe bilkul yaad hai."
            else "Aapne abhi tak apna naam nahi bataya. Sirf bolein 'Mera naam ___ hai', main foran yaad rakh loonga!"
        }

        // Asking for saved password / PIN / secret
        if (secretKeywords.any { lower.contains(it) }) {
            val secrets = memories.filter { it.category == "Secret" }
            return if (secrets.isNotEmpty()) {
                val queryWords = lower.split(Regex("\\s+")).filter { it.length >= 3 && it !in listOf("mera", "meri", "kya", "hai", "tha", "batao", "password", "pin", "code", "what", "tell", "show", "the", "my") }
                val best = secrets.firstOrNull { s -> queryWords.any { q -> s.fact.lowercase().contains(q) } } ?: secrets.first()
                "Aapki local memory vault mein yeh saved hai: ${best.fact}"
            } else {
                "Abhi koi password ya secret save nahi hai. Sirf bolein 'Yaad rakhna mera wifi password ___ hai', main sirf aapke phone mein safely save kar loonga."
            }
        }

        // Asking what Expert remembers about them
        if ((lower.contains("yaad") || lower.contains("yad") || lower.contains("remember")) &&
            (lower.contains("kya") || lower.contains("what") || lower.contains("bata"))
        ) {
            val nonSecrets = memories.filter { it.category != "Secret" }
            return if (nonSecrets.isNotEmpty()) {
                "Mujhe yeh baatein yaad hain: " + nonSecrets.take(5).joinToString("; ") { it.fact }
            } else {
                "Abhi meri memory khali hai. Mujhe jo bhi yaad rakhne ko bolein, main foran save kar loonga!"
            }
        }

        return null
    }

    /**
     * Ultra-fast (< 1ms) local device command detector so normal questions go straight to Gemini
     * with ZERO extra cloud parsing delay!
     */
    fun detectFastPhoneCommand(rawText: String): PhoneCommand? {
        val lower = rawText.trim().lowercase()

        // Never hijack informational or coding questions as device commands
        val infoPrefixes = listOf(
            "how to", "how ", "kaise", "kese", "why ", "kyun", "what is", "what are",
            "write ", "create ", "build ", "explain ", "tell me about", "code "
        )
        if (infoPrefixes.any { lower.startsWith(it) }) return null

        // Torch ON / OFF
        if ((lower.contains("torch") || lower.contains("flashlight") || lower.contains("flash light") || lower.contains("light")) &&
            (lower.contains("on") || lower.contains("jala") || lower.contains("khol") || lower.contains("start"))
        ) {
            return PhoneCommand("TORCH_ON")
        }
        if ((lower.contains("torch") || lower.contains("flashlight") || lower.contains("flash light") || lower.contains("light")) &&
            (lower.contains("off") || lower.contains("band") || lower.contains("bujha") || lower.contains("stop"))
        ) {
            return PhoneCommand("TORCH_OFF")
        }

        // Volume controls
        if (lower.contains("volume") || lower.contains("awaaz") || lower.contains("awaz") || lower.contains("sound")) {
            return when {
                lower.contains("mute") || lower.contains("band") || lower.contains("zero") -> PhoneCommand("MUTE")
                lower.contains("full") || lower.contains("100") || lower.contains("max") -> PhoneCommand("VOLUME_SET", level = 100)
                lower.contains("up") || lower.contains("badha") || lower.contains("zyada") || lower.contains("tez") || lower.contains("increase") -> PhoneCommand("VOLUME_UP")
                lower.contains("down") || lower.contains("kam") || lower.contains("low") || lower.contains("decrease") -> PhoneCommand("VOLUME_DOWN")
                else -> null
            }
        }

        // Quick Alarm (e.g. "7 baje alarm lagao")
        if (lower.contains("alarm")) {
            val hourMatch = Regex("""(\d{1,2})\s*(?::(\d{2}))?\s*(am|pm|baje|bj)?""").find(lower)
            var hour = hourMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 7
            val min = hourMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
            val ampm = hourMatch?.groupValues?.getOrNull(3).orEmpty()
            if (ampm == "pm" && hour in 1..11) hour += 12
            if (ampm == "am" && hour == 12) hour = 0
            return PhoneCommand("SET_ALARM", hour = hour, minute = min, text = "Expert Alarm")
        }

        // Quick Timer (e.g. "5 minute ka timer")
        if (lower.contains("timer")) {
            val num = Regex("""(\d+)""").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
            val secs = if (lower.contains("sec") || lower.contains("second")) num else num * 60
            return PhoneCommand("SET_TIMER", seconds = secs, text = "Expert Timer")
        }

        // Dial / Call number
        val phoneNum = Regex("""(\+?\d[\d\s-]{6,14})""").find(lower)?.groupValues?.getOrNull(1)?.replace(Regex("[\\s-]"), "")
        if (phoneNum != null && (lower.contains("call") || lower.contains("dial") || lower.contains("mila"))) {
            return PhoneCommand("DIAL", target = phoneNum)
        }

        // WhatsApp message shortcut
        if (lower.contains("whatsapp") && (lower.contains("message") || lower.contains("msj") || lower.contains("msg") || lower.contains("bhejo") || lower.contains("send"))) {
            val msg = rawText.replace(Regex("""(?i).*?(?:likho|bhejo|send|say|msg|msj|message)\s*:?\s*"""), "").trim()
            return PhoneCommand("SEND_WHATSAPP", target = phoneNum.orEmpty(), text = msg)
        }

        // SMS shortcut
        if ((lower.contains("sms") || lower.contains("text message")) && (lower.contains("bhejo") || lower.contains("send") || lower.contains("likho"))) {
            val msg = rawText.replace(Regex("""(?i).*?(?:likho|bhejo|send|say|sms)\s*:?\s*"""), "").trim()
            return PhoneCommand("SEND_SMS", target = phoneNum.orEmpty(), text = msg)
        }

        // Open popular apps & settings
        val isOpen = lower.contains("open") || lower.contains("khol") || lower.contains("chalao") || lower.contains("launch") || lower.contains("start")
        if (isOpen) {
            val targets = listOf(
                "whatsapp", "youtube", "instagram", "insta", "chrome", "browser",
                "maps", "facebook", "tiktok", "telegram", "play store", "playstore",
                "calculator", "gmail", "camera", "wifi", "wi-fi", "bluetooth",
                "battery", "display", "settings", "phone"
            )
            val hit = targets.firstOrNull { lower.contains(it) }
            if (hit != null) {
                return when (hit) {
                    "camera" -> PhoneCommand("OPEN_CAMERA")
                    "wifi", "wi-fi", "bluetooth", "battery", "display", "settings" -> PhoneCommand("OPEN_SETTINGS", target = hit.replace("-", ""))
                    else -> PhoneCommand("OPEN_APP", target = hit)
                }
            }
        }

        // YouTube search
        if (lower.contains("youtube") && (lower.contains("search") || lower.contains("play") || lower.contains("lagao"))) {
            val q = rawText.replace(Regex("""(?i)(youtube|par|pe|search|play|karo|lagao|open|kholo)"""), "").trim()
            if (q.isNotBlank()) return PhoneCommand("SEARCH_YOUTUBE", text = q)
        }

        // Google search
        if (lower.contains("google") && lower.contains("search")) {
            val q = rawText.replace(Regex("""(?i)(google|par|pe|search|karo|find|for)"""), "").trim()
            if (q.isNotBlank()) return PhoneCommand("SEARCH_WEB", text = q)
        }

        return null
    }
}
