package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExpertSettings
import com.example.data.model.AppScreen
import com.example.data.model.ExpertThemes
import com.example.data.model.findLanguageByCode
import com.example.ui.theme.LocalExpertTheme

@Composable
fun ExpertControlDrawer(
    currentScreen: AppScreen,
    settings: ExpertSettings,
    alwaysOnRunning: Boolean,
    onNavigate: (AppScreen) -> Unit,
    onToggleAlwaysOn: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val preset = LocalExpertTheme.current
    val currentLang = findLanguageByCode(settings.languageCode)

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(310.dp)
            .background(
                Brush.verticalGradient(
                    listOf(preset.surface.copy(alpha = 0.98f), preset.background.copy(alpha = 0.99f))
                )
            )
            .border(
                width = 1.dp,
                color = preset.primary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(2.dp, preset.primary, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_expert_icon),
                    contentDescription = "Expert logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Expert OS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ULTRA AI • ${ExpertThemes.size} THEMES",
                    style = MaterialTheme.typography.labelSmall,
                    color = preset.primary
                )
            }
        }

        // Language quick badge (like video)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(preset.surfaceVariant.copy(alpha = 0.85f))
                .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .clickable {
                    onNavigate(AppScreen.VOICE_STUDIO)
                    onClose()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("drawer_language_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = preset.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = currentLang.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = preset.primary
            )
        }

        // Always-On Background Mic Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (alwaysOnRunning) preset.primary.copy(alpha = 0.16f)
                    else preset.surfaceVariant.copy(alpha = 0.65f)
                )
                .border(
                    1.dp,
                    if (alwaysOnRunning) preset.primary else Color.White.copy(alpha = 0.12f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = if (alwaysOnRunning) preset.primary else Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Always-On Mic",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = if (alwaysOnRunning) "Background listening ON" else "Listen continuously",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (alwaysOnRunning) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = alwaysOnRunning,
                onCheckedChange = onToggleAlwaysOn,
                modifier = Modifier.testTag("drawer_always_on_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF041016),
                    checkedTrackColor = preset.primary
                )
            )
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

        Text(
            text = "CORE MATRIX",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        DrawerNavRow(
            icon = Icons.Rounded.PhoneInTalk,
            title = "Live Voice Call",
            subtitle = "Anime companion & real-time talk",
            selected = currentScreen == AppScreen.LIVE_CALL,
            badge = "LIVE",
            tag = "drawer_nav_live"
        ) {
            onNavigate(AppScreen.LIVE_CALL)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.ChatBubbleOutline,
            title = "Command Chat & Vision",
            subtitle = "Text, photo analysis & code hub",
            selected = currentScreen == AppScreen.CHAT_HUB,
            tag = "drawer_nav_chat"
        ) {
            onNavigate(AppScreen.CHAT_HUB)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.PhoneAndroid,
            title = "Phone Control Hub",
            subtitle = "Apps, torch, volume, SMS & WhatsApp",
            selected = currentScreen == AppScreen.DEVICE_CONTROL,
            badge = "CTRL",
            tag = "drawer_nav_device"
        ) {
            onNavigate(AppScreen.DEVICE_CONTROL)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.Hub,
            title = "Multi-Agent Swarm",
            subtitle = "4 AI agents solve big tasks",
            selected = currentScreen == AppScreen.SWARM,
            badge = "4X",
            tag = "drawer_nav_swarm"
        ) {
            onNavigate(AppScreen.SWARM)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.Palette,
            title = "Anime Themes",
            subtitle = "${ExpertThemes.size} dark neon & portrait skins",
            selected = currentScreen == AppScreen.THEMES,
            tag = "drawer_nav_themes"
        ) {
            onNavigate(AppScreen.THEMES)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.GraphicEq,
            title = "Voice & Languages",
            subtitle = "All voices, pitch, speed & wake word",
            selected = currentScreen == AppScreen.VOICE_STUDIO,
            tag = "drawer_nav_voice"
        ) {
            onNavigate(AppScreen.VOICE_STUDIO)
            onClose()
        }

        DrawerNavRow(
            icon = Icons.Rounded.Psychology,
            title = "Skills & Memory",
            subtitle = "Train Expert, custom prompt & tools",
            selected = currentScreen == AppScreen.SKILLS_MEMORY,
            tag = "drawer_nav_skills"
        ) {
            onNavigate(AppScreen.SKILLS_MEMORY)
            onClose()
        }

        Spacer(Modifier.height(6.dp))

        // Engine status card (mirrors free API integration clearly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(preset.primary.copy(alpha = 0.08f))
                .border(1.dp, preset.primary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = preset.primary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = "Gemini Engine Active",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Text(
                    text = "Connected • No API key needed",
                    style = MaterialTheme.typography.labelSmall,
                    color = preset.primary
                )
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    tag: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    val preset = LocalExpertTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) preset.primary.copy(alpha = 0.16f)
                else Color.White.copy(alpha = 0.04f)
            )
            .border(
                width = 1.dp,
                color = if (selected) preset.primary else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (selected) preset.primary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) preset.primary else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF041016),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(preset.primary)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (selected) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
