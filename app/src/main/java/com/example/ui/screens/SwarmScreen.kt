package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SwarmLogEntity
import com.example.ui.theme.LocalExpertTheme

private data class AgentNode(
    val id: String,
    val role: String,
    val color: Color,
    val icon: ImageVector
)

private val agentNodes = listOf(
    AgentNode("EXPERT", "Orchestrator", Color(0xFFFFB020), Icons.Rounded.Hub),
    AgentNode("RESEARCH", "Facts & Strategy", Color(0xFF38BDF8), Icons.Rounded.Search),
    AgentNode("ARCHITECT", "Plan & Code", Color(0xFF2EFFA8), Icons.Rounded.Code),
    AgentNode("GUARDIAN", "Safety & Audit", Color(0xFFFF4DCA), Icons.Rounded.Shield)
)

private val missionTemplates = listOf(
    "Plan a 7-day YouTube growth strategy in Roman Urdu",
    "Design an online store launch checklist for beginners",
    "Compare Kotlin vs Flutter for building AI apps in 2026"
)

@Composable
fun SwarmScreen(
    logs: List<SwarmLogEntity>,
    isRunning: Boolean,
    onBack: () -> Unit,
    onLaunchMission: (String) -> Unit,
    onClearLogs: () -> Unit
) {
    val preset = LocalExpertTheme.current
    var missionText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(preset.surface, preset.background)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("swarm_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "EXPERT SUB-SWARM",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "4 COLLABORATING AI AGENTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = preset.primary,
                    maxLines = 1
                )
            }
            IconButton(onClick = onClearLogs, modifier = Modifier.testTag("swarm_clear_button")) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Clear swarm logs",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Agent Status Cards Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            agentNodes.forEach { agent ->
                Column(
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(preset.surfaceVariant.copy(alpha = 0.72f))
                        .border(1.dp, agent.color.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = agent.icon,
                            contentDescription = null,
                            tint = agent.color,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = agent.id,
                            style = MaterialTheme.typography.labelSmall,
                            color = agent.color,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = agent.role,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Mission Quick Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            missionTemplates.forEach { tpl ->
                Text(
                    text = tpl,
                    style = MaterialTheme.typography.labelMedium,
                    color = preset.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(preset.primary.copy(alpha = 0.12f))
                        .border(1.dp, preset.primary.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .clickable { onLaunchMission(tpl) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Message Bus Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = null,
                tint = Color(0xFFFFB020),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isRunning) "INTER-AGENT BUS // EXECUTING..." else "INTER-AGENT MESSAGE BUS",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFB020),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isRunning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFFFFB020)
                )
            }
        }

        // Live Log Feed
        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = preset.primary.copy(alpha = 0.55f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Swarm standing by for your directive.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Give any complex goal below and watch 4 AI agents collaborate step-by-step.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(logs, key = { it.id }) { item ->
                    val accent = when {
                        item.fromAgent.contains("RESEARCH", true) -> Color(0xFF38BDF8)
                        item.fromAgent.contains("ARCHITECT", true) -> Color(0xFF2EFFA8)
                        item.fromAgent.contains("GUARDIAN", true) -> Color(0xFFFF4DCA)
                        else -> Color(0xFFFFB020)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xCC0A1120))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(86.dp)
                                .background(accent)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.fromAgent} → ${item.toAgent}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = item.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(accent.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Swarm Command Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xEE0B1324))
                    .border(1.dp, preset.primary.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (missionText.isEmpty()) {
                        Text(
                            text = "Command the Sub-Swarm...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = missionText,
                        onValueChange = { missionText = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        cursorBrush = SolidColor(preset.primary),
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("swarm_mission_input")
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (isRunning) preset.surfaceVariant else Color(0xFFFFB020))
            ) {
                IconButton(
                    enabled = !isRunning && missionText.isNotBlank(),
                    onClick = {
                        onLaunchMission(missionText)
                        missionText = ""
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("swarm_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Launch swarm mission",
                        tint = Color(0xFF0A0D16)
                    )
                }
            }
        }
    }
}
