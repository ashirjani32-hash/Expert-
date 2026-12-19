package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExpertSettings
import com.example.data.model.ExpertPersonas
import com.example.data.model.GeminiNeuralVoices
import com.example.data.model.WorldLanguages
import com.example.data.voice.VoiceOption
import com.example.ui.theme.LocalExpertTheme

@Composable
fun VoiceStudioScreen(
    settings: ExpertSettings,
    availableVoices: List<VoiceOption>,
    alwaysOnRunning: Boolean,
    onBack: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectPersona: (String) -> Unit,
    onSelectVoice: (String) -> Unit,
    onSelectGeminiVoice: (String) -> Unit,
    onUseNeuralVoiceChange: (Boolean) -> Unit,
    onPitchChange: (Float) -> Unit,
    onRateChange: (Float) -> Unit,
    onAutoSpeakChange: (Boolean) -> Unit,
    onAlwaysOnChange: (Boolean) -> Unit,
    onWakeWordChange: (String) -> Unit,
    onPreviewVoice: () -> Unit
) {
    val preset = LocalExpertTheme.current
    var voiceFilter by remember { mutableStateOf("") }
    var wakeWordInput by remember(settings.wakeWord) { mutableStateOf(settings.wakeWord) }

    val filteredVoices = remember(availableVoices, voiceFilter) {
        if (voiceFilter.isBlank()) availableVoices.take(40)
        else availableVoices.filter {
            it.displayLabel.contains(voiceFilter, true) || it.localeTag.contains(voiceFilter, true)
        }.take(40)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(preset.surface, preset.background)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("voice_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = preset.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Voice & Language Studio",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Gemini Ultra-Human HD Neural Voice Card (natural Roman Urdu + all languages!)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (settings.useNeuralVoice) preset.primary.copy(alpha = 0.14f)
                            else Color.White.copy(alpha = 0.05f)
                        )
                        .border(
                            1.dp,
                            if (settings.useNeuralVoice) preset.primary else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = preset.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gemini HD Neural Voice",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Real human-like Urdu, Roman Urdu & world accents",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (settings.useNeuralVoice) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.useNeuralVoice,
                            onCheckedChange = onUseNeuralVoiceChange,
                            modifier = Modifier.testTag("toggle_neural_voice"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF041016),
                                checkedTrackColor = preset.primary
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeminiNeuralVoices.forEach { voice ->
                            val selected = settings.geminiVoiceName == voice.id
                            Column(
                                modifier = Modifier
                                    .width(138.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) preset.primary.copy(alpha = 0.25f)
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) preset.primary else Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onSelectGeminiVoice(voice.id)
                                        onUseNeuralVoiceChange(true)
                                    }
                                    .padding(10.dp)
                                    .testTag("neural_voice_${voice.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = voice.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = voice.genderTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = preset.secondary
                                    )
                                }
                                Text(
                                    text = voice.style,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onPreviewVoice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("preview_voice_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = preset.primary,
                            contentColor = Color(0xFF041016)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Test Voice Now", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Always-On Background Mic Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (alwaysOnRunning) preset.primary.copy(alpha = 0.14f)
                            else Color.White.copy(alpha = 0.05f)
                        )
                        .border(
                            1.dp,
                            if (alwaysOnRunning) preset.primary else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = preset.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Always-On Background Mic",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (alwaysOnRunning) "Sun raha hai — band karne ke liye OFF karein"
                                else "Keeps listening in background until you stop it",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (alwaysOnRunning) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = alwaysOnRunning,
                            onCheckedChange = onAlwaysOnChange,
                            modifier = Modifier.testTag("voice_always_on_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF041016),
                                checkedTrackColor = preset.primary
                            )
                        )
                    }
                    OutlinedTextField(
                        value = wakeWordInput,
                        onValueChange = {
                            wakeWordInput = it
                            onWakeWordChange(it)
                        },
                        label = { Text("Wake word (blank = respond to everything)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wake_word_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = preset.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = preset.primary
                        )
                    )
                }
            }

            // World Languages Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "WORLD LANGUAGES (${WorldLanguages.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WorldLanguages.forEach { lang ->
                            val selected = settings.languageCode == lang.code
                            Text(
                                text = lang.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF041016) else Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) preset.primary else Color.White.copy(alpha = 0.08f))
                                    .border(
                                        1.dp,
                                        if (selected) preset.primary else Color.White.copy(alpha = 0.16f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { onSelectLanguage(lang.code) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }

            // Talking Style / Persona Picker (Friendly • Girlfriend • Partner • Bhai Bro • ...)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TALKING STYLE • BOLNE KA TARIKA (${ExpertPersonas.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    ExpertPersonas.forEach { persona ->
                        val selected = settings.personaId == persona.id
                        val accent = when (persona.id) {
                            "girlfriend" -> Color(0xFFFF5FA2)
                            "partner" -> Color(0xFF38BDF8)
                            "friendly" -> Color(0xFF34D399)
                            "bhai_bro" -> Color(0xFFFFB020)
                            else -> preset.primary
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = 0.05f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) accent else Color.White.copy(alpha = 0.12f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    onSelectPersona(persona.id)
                                    onPitchChange(persona.defaultPitch)
                                    onRateChange(persona.defaultRate)
                                }
                                .padding(14.dp)
                                .testTag("voice_persona_${persona.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = persona.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) accent else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = persona.suggestedVoice,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = persona.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = accent
                                )
                            }
                        }
                    }
                }
            }

            // Pitch, Speed, Auto-Speak
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto-Speak Replies",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.autoSpeak,
                            onCheckedChange = onAutoSpeakChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF041016),
                                checkedTrackColor = preset.primary
                            )
                        )
                    }

                    Text(
                        text = "Offline TTS Pitch: ${"%.2f".format(settings.speechPitch)}x",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Slider(
                        value = settings.speechPitch,
                        onValueChange = onPitchChange,
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = preset.primary, activeTrackColor = preset.primary)
                    )

                    Text(
                        text = "Offline TTS Speed: ${"%.2f".format(settings.speechRate)}x",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Slider(
                        value = settings.speechRate,
                        onValueChange = onRateChange,
                        valueRange = 0.6f..1.6f,
                        colors = SliderDefaults.colors(thumbColor = preset.secondary, activeTrackColor = preset.secondary)
                    )
                }
            }

            // Installed Device Voice Models Browser
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "OFFLINE DEVICE VOICE MODELS (${availableVoices.size} FOUND)",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    OutlinedTextField(
                        value = voiceFilter,
                        onValueChange = { voiceFilter = it },
                        label = { Text("Search language or voice model...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = preset.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = preset.primary
                        )
                    )
                }
            }

            if (filteredVoices.isEmpty()) {
                item {
                    Text(
                        text = "Gemini HD Voice works online without needing device packs. For offline voices, install Google TTS packs in Android Settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(filteredVoices, key = { it.name }) { voice ->
                    val selected = !settings.useNeuralVoice && settings.voiceName == voice.name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) preset.secondary.copy(alpha = 0.16f)
                                else Color.White.copy(alpha = 0.04f)
                            )
                            .border(
                                1.dp,
                                if (selected) preset.secondary else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                onSelectVoice(voice.name)
                                onUseNeuralVoiceChange(false)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = voice.displayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${voice.localeTag} • ${if (voice.isNetworkRequired) "HD Neural" else "Offline"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) preset.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected voice",
                                tint = preset.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
