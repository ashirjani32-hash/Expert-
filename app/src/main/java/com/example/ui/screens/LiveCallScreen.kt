package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ExpertSettings
import com.example.data.model.AppScreen
import com.example.data.model.ExpertPersonas
import com.example.data.model.findLanguageByCode
import com.example.data.model.findPersonaById
import com.example.ui.components.ArcReactorCore
import com.example.ui.components.LiveStatusPill
import com.example.ui.components.NeonScreenPerimeter
import com.example.ui.components.VoiceWaveformBars
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.LocalExpertTheme
import com.example.ui.theme.SuccessMint

@Composable
fun LiveCallScreen(
    settings: ExpertSettings,
    liveCallActive: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    alwaysOnRunning: Boolean,
    partialText: String,
    liveSubtitle: String,
    audioLevel: Float,
    lastShareableText: String,
    onOpenDrawer: () -> Unit,
    onToggleCall: () -> Unit,
    onQuickMic: () -> Unit,
    onStopAll: () -> Unit,
    onToggleAlwaysOn: () -> Unit,
    onPickImageForVision: () -> Unit,
    onSelectPersona: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val preset = LocalExpertTheme.current
    val context = LocalContext.current
    val currentLang = findLanguageByCode(settings.languageCode)

    val infinite = rememberInfiniteTransition(label = "bg_motion")
    val bgScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_scale"
    )
    val avatarFloat by infinite.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_float"
    )

    val isSessionHot = liveCallActive || isListening || isSpeaking || isThinking
    val statusText = when {
        isThinking -> "Soch Raha Hoon..."
        isSpeaking -> "Expert Bol Raha Hai"
        isListening -> "Live Hai — Sun Raha Hoon"
        alwaysOnRunning -> "Always-On Listening ON"
        liveCallActive -> "Connected — Ready"
        else -> "Expert Live • ${currentLang.nativeLabel}"
    }
    val statusDotColor = when {
        isSpeaking -> preset.primary
        isListening || alwaysOnRunning -> SuccessMint
        isThinking -> preset.secondary
        else -> preset.primary
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(preset.background)
    ) {
        // Full-bleed live anime theme background OR futuristic HUD backdrop
        if (preset.imageRes != null) {
            Image(
                painter = painterResource(id = preset.imageRes),
                contentDescription = preset.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(if (settings.animateThemeBackground) bgScale else 1f)
            )
            // Dramatic atmospheric scrim for top & bottom legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x99030710),
                            0.22f to Color.Transparent,
                            0.50f to Color(0x33050914),
                            0.74f to Color(0xBB050914),
                            1.0f to Color(0xF0040710)
                        )
                    )
            )
        } else {
            // Pure sci-fi HUD dark gradient canvas with centered Arc Reactor
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(preset.surfaceVariant, preset.background),
                            radius = 950f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                ArcReactorCore(
                    isActive = isSessionHot || alwaysOnRunning,
                    audioLevel = audioLevel,
                    coreSize = 230.dp
                )
            }
        }

        // Animated neon edge glow around the screen
        NeonScreenPerimeter(
            active = isSessionHot || alwaysOnRunning,
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        )

        // Foreground HUD Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Bell (Always-On Mic toggle), Center Status Pill, Hamburger Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (alwaysOnRunning) preset.primary.copy(alpha = 0.25f)
                            else Color(0xAA0A101E)
                        )
                        .border(
                            1.dp,
                            if (alwaysOnRunning) preset.primary else Color.White.copy(alpha = 0.22f),
                            CircleShape
                        )
                ) {
                    IconButton(
                        onClick = onToggleAlwaysOn,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("live_always_on_button")
                    ) {
                        Icon(
                            imageVector = if (alwaysOnRunning) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            contentDescription = stringResource(R.string.cd_notifications),
                            tint = if (alwaysOnRunning) preset.primary else Color(0xFFFFD166),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                LiveStatusPill(
                    text = statusText,
                    dotColor = statusDotColor,
                    isPulsing = isSessionHot || alwaysOnRunning,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA0A101E))
                        .border(1.dp, preset.glowBorderStart.copy(alpha = 0.65f), CircleShape)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("open_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Active theme label chip
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x99050914))
                    .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .clickable { onNavigate(AppScreen.THEMES) }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("live_theme_chip")
            ) {
                Text(
                    text = preset.badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF041016),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(preset.primary)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
                Text(
                    text = "${preset.title} • Tap for themes",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }

            // Quick 1-Tap Talking Style Switcher (Friendly • Girlfriend • Partner • Bhai Bro • ...)
            val activePersona = findPersonaById(settings.personaId)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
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
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color(0xFF041016) else Color.White,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) accent else Color(0xAA070C18))
                            .border(
                                width = 1.dp,
                                color = if (selected) accent else Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { onSelectPersona(persona.id) }
                            .padding(horizontal = 13.dp, vertical = 9.dp)
                            .testTag("live_persona_${persona.id}")
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Optional floating companion avatar badge (as in Mayra video)
            AnimatedVisibility(
                visible = settings.showLiveAvatarOverlay && preset.imageRes != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .scale(if (isSpeaking || isListening) avatarFloat else 1f)
                        .size(86.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSpeaking || isListening) 3.dp else 2.dp,
                            brush = Brush.sweepGradient(
                                listOf(preset.glowBorderStart, preset.secondary, preset.tertiary, preset.glowBorderStart)
                            ),
                            shape = CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(id = preset.imageRes ?: R.drawable.img_expert_icon),
                        contentDescription = "Expert live avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Live glowing subtitles area (shows partial user speech OR streaming AI voice reply)
            val displayedSubtitle = partialText.takeIf { it.isNotBlank() }?.let { "“$it”" } ?: liveSubtitle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayedSubtitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        lineHeight = 27.sp,
                        shadow = Shadow(
                            color = preset.primary.copy(alpha = 0.75f),
                            offset = Offset(0f, 0f),
                            blurRadius = 18f
                        )
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Voice Waveform indicator right above dock
            VoiceWaveformBars(
                active = isSpeaking || isListening || isThinking,
                audioLevel = audioLevel,
                barCount = 9,
                tint = if (isListening) SuccessMint else preset.primary,
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .padding(vertical = 4.dp)
            )

            Spacer(Modifier.height(6.dp))

            // Iconic Neon Glass Floating Action Dock (matching the video!)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xBB0B1020))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                preset.tertiary,
                                preset.primary,
                                preset.secondary,
                                Color(0xFFFFB020)
                            )
                        ),
                        shape = RoundedCornerShape(30.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                DockActionButton(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share response",
                    tint = Color(0xFFA78BFA),
                    tag = "dock_share"
                ) {
                    if (lastShareableText.isNotBlank()) {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, lastShareableText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share via"))
                    }
                }
                DockActionButton(
                    icon = Icons.Rounded.Stop,
                    contentDescription = "Stop audio",
                    tint = DangerCrimson,
                    tag = "dock_stop",
                    onClick = onStopAll
                )
                DockActionButton(
                    icon = Icons.Rounded.Palette,
                    contentDescription = "Anime themes",
                    tint = preset.primary,
                    tag = "dock_themes"
                ) { onNavigate(AppScreen.THEMES) }
                DockActionButton(
                    icon = Icons.Rounded.Hub,
                    contentDescription = "Multi-Agent Swarm",
                    tint = Color(0xFFFFB020),
                    tag = "dock_swarm"
                ) { onNavigate(AppScreen.SWARM) }
                DockActionButton(
                    icon = Icons.Rounded.ImageSearch,
                    contentDescription = "Vision AI photo",
                    tint = preset.secondary,
                    tag = "dock_vision",
                    onClick = onPickImageForVision
                )
                DockActionButton(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Open chat hub",
                    tint = Color.White,
                    tag = "dock_chat"
                ) { onNavigate(AppScreen.CHAT_HUB) }
            }

            Spacer(Modifier.height(14.dp))

            // Primary bottom call control row (Mic • Call/End • Voice Studio)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                // Quick Mic / Push-to-Talk button
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (isListening) preset.primary.copy(alpha = 0.28f)
                            else Color(0xCC11182C)
                        )
                        .border(
                            1.5.dp,
                            if (isListening) preset.primary else Color.White.copy(alpha = 0.28f),
                            CircleShape
                        )
                ) {
                    IconButton(
                        onClick = onQuickMic,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("live_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                            contentDescription = stringResource(R.string.cd_mic_toggle),
                            tint = if (isListening) preset.primary else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Main Live Call / Hangup Button
                val callColor = if (liveCallActive) DangerCrimson else Color(0xFF10B981)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(callColor)
                        .border(3.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable(onClick = onToggleCall)
                        .testTag("live_call_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (liveCallActive) Icons.Rounded.CallEnd else Icons.Rounded.PhoneInTalk,
                        contentDescription = stringResource(R.string.cd_live_call),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Voice & Language Studio shortcut
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC11182C))
                        .border(1.5.dp, preset.secondary.copy(alpha = 0.55f), CircleShape)
                ) {
                    IconButton(
                        onClick = { onNavigate(AppScreen.VOICE_STUDIO) },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("live_voice_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Voice and language options",
                            tint = preset.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
