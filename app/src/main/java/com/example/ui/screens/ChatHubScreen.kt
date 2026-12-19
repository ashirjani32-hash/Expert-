package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.model.AppScreen
import com.example.data.model.ExpertPersonas
import com.example.data.model.findPersonaById
import com.example.ui.components.ArcReactorCore
import com.example.ui.theme.LocalExpertTheme

private data class QuickProtocol(
    val icon: ImageVector,
    val label: String,
    val prompt: String
)

private val quickProtocols = listOf(
    QuickProtocol(Icons.Rounded.Code, "Write Code", "Write a clean modern Kotlin Compose snippet with animation."),
    QuickProtocol(Icons.Rounded.Translate, "Translate", "Translate this sentence into Urdu, Arabic, Japanese, and Spanish: Hello, how are you?"),
    QuickProtocol(Icons.Rounded.AutoAwesome, "Shayari", "Ek khoobsurat aur dil ko chhoo lene wali 4-line Roman Urdu shayari sunao."),
    QuickProtocol(Icons.Rounded.Lightbulb, "Business Idea", "Give me 3 smart online earning ideas I can start from my phone today.")
)

@Composable
fun ChatHubScreen(
    messages: List<ChatMessageEntity>,
    isThinking: Boolean,
    isListening: Boolean,
    audioLevel: Float,
    attachedImageUri: Uri?,
    activePersonaId: String,
    onOpenDrawer: () -> Unit,
    onBackToLive: () -> Unit,
    onSend: (String) -> Unit,
    onVoiceInput: () -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onClearChat: () -> Unit,
    onSelectPersona: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val preset = LocalExpertTheme.current
    val clipboard = LocalClipboardManager.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(preset.surface, preset.background, preset.background))
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // JarvisHUD Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackToLive,
                    modifier = Modifier.testTag("chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("chat_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_open_menu),
                        tint = preset.primary
                    )
                }
            }

            // Protocol / Expert Mode Toggle Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC060C18))
                    .border(1.dp, preset.primary.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(preset.primary)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "EXPERT HUD",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF041016),
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onNavigate(AppScreen.LIVE_CALL) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("chat_switch_live_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneInTalk,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            IconButton(
                onClick = onClearChat,
                modifier = Modifier.testTag("chat_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Clear conversation",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Main Chat Content
        if (messages.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ArcReactorCore(
                    isActive = isListening || isThinking,
                    audioLevel = audioLevel,
                    coreSize = 148.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "At your service.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "How can Expert help you?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = preset.primary
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "QUICK PROTOCOLS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quickProtocols.forEach { proto ->
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(preset.surfaceVariant.copy(alpha = 0.72f))
                                .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .clickable { onSend(proto.prompt) }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = proto.icon,
                                contentDescription = null,
                                tint = preset.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = proto.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        onCopy = { clipboard.setText(AnnotatedString(msg.content)) },
                        onSpeak = { onSpeakMessage(msg.content) },
                        onDelete = { onDeleteMessage(msg.id) }
                    )
                }
                if (isThinking && messages.lastOrNull()?.content.isNullOrBlank()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = preset.primary
                            )
                            Text(
                                text = "Expert is generating response...",
                                style = MaterialTheme.typography.labelMedium,
                                color = preset.primary
                            )
                        }
                    }
                }
            }
        }

        // Attached Photo Preview Chip for Vision AI
        if (attachedImageUri != null) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(preset.surfaceVariant)
                    .border(1.dp, preset.secondary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = attachedImageUri,
                    contentDescription = "Attached photo for Vision AI",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Text(
                    text = "Vision photo ready",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClearImage) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove image",
                        tint = Color.White
                    )
                }
            }
        }

        // Talking Style Quick Switcher (Friendly • Girlfriend • Partner • Bhai Bro • ...)
        val activePersona = findPersonaById(activePersonaId)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpertPersonas.forEach { persona ->
                val selected = activePersona.id == persona.id
                val accent = when (persona.id) {
                    "girlfriend" -> Color(0xFFFF5FA2)
                    "partner" -> Color(0xFF38BDF8)
                    "friendly" -> Color(0xFF34D399)
                    "bhai_bro" -> Color(0xFFFFB020)
                    else -> preset.primary
                }
                Text(
                    text = persona.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color(0xFF041016) else Color.White.copy(alpha = 0.85f),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) accent else Color(0xBB0A1222))
                        .border(
                            1.dp,
                            if (selected) accent else Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(50)
                        )
                        .clickable { onSelectPersona(persona.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("chat_persona_${persona.id}")
                )
            }
        }

        // Action Shortcut Pills above input (matching JarvisHUD!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudMiniActionChip(
                icon = Icons.Rounded.ImageSearch,
                label = "VISION",
                accent = preset.primary,
                onClick = onPickImage,
                modifier = Modifier.weight(1f)
            )
            HudMiniActionChip(
                icon = Icons.Rounded.Lightbulb,
                label = "PHONE CTRL",
                accent = Color(0xFF25D366),
                onClick = { onNavigate(AppScreen.DEVICE_CONTROL) },
                modifier = Modifier.weight(1f)
            )
            HudMiniActionChip(
                icon = Icons.Rounded.AutoAwesome,
                label = "SWARM",
                accent = preset.secondary,
                onClick = { onNavigate(AppScreen.SWARM) },
                modifier = Modifier.weight(1f)
            )
        }

        // Bottom Command Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isListening) preset.primary else preset.surfaceVariant)
                    .border(1.dp, preset.primary.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            ) {
                IconButton(
                    onClick = onVoiceInput,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("chat_mic_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.cd_mic_toggle),
                        tint = if (isListening) Color(0xFF041016) else preset.primary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xDD0B1324))
                    .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "> Type a command...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        cursorBrush = SolidColor(preset.primary),
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .testTag("chat_command_input")
                    )
                }
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() || attachedImageUri != null) {
                            onSend(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = preset.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HudMiniActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xBB0A1222))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageEntity,
    onCopy: () -> Unit,
    onSpeak: () -> Unit,
    onDelete: () -> Unit
) {
    val preset = LocalExpertTheme.current
    val isUser = message.role == "user"
    if (!isUser && message.content.isBlank()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .background(
                    if (isUser) preset.primary.copy(alpha = 0.18f)
                    else preset.surfaceVariant.copy(alpha = 0.85f)
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) preset.primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .padding(12.dp)
        ) {
            if (message.imageUri != null) {
                AsyncImage(
                    model = Uri.parse(message.imageUri),
                    contentDescription = "Attached image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            if (!isUser) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onSpeak) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_message),
                            tint = preset.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_message),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
