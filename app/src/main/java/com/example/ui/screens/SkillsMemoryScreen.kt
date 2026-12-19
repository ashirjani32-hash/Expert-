package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomSkillEntity
import com.example.data.local.ExpertSettings
import com.example.data.local.MemoryNoteEntity
import com.example.ui.theme.LocalExpertTheme

@Composable
fun SkillsMemoryScreen(
    settings: ExpertSettings,
    memories: List<MemoryNoteEntity>,
    skills: List<CustomSkillEntity>,
    onBack: () -> Unit,
    onSaveUserName: (String) -> Unit,
    onSaveCustomPrompt: (String) -> Unit,
    onAddMemory: (String, String) -> Unit,
    onDeleteMemory: (MemoryNoteEntity) -> Unit,
    onAddSkill: (String, String, String) -> Unit,
    onToggleSkill: (CustomSkillEntity) -> Unit,
    onDeleteSkill: (CustomSkillEntity) -> Unit
) {
    val preset = LocalExpertTheme.current
    val clipboard = LocalClipboardManager.current
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var promptInput by remember(settings.customSystemPrompt) { mutableStateOf(settings.customSystemPrompt) }
    var memoryInput by remember { mutableStateOf("") }
    var memoryCategory by remember { mutableStateOf("Personal") }
    val revealedSecrets = remember { mutableStateMapOf<Long, Boolean>() }
    var skillName by remember { mutableStateOf("") }
    var skillInstruction by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = preset.primary,
        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = preset.primary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(preset.surface, preset.background)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("skills_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = null,
                tint = preset.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Train Expert & Skills",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity & Master Prompt Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, preset.primary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CORE IDENTITY & BRAIN PROMPT",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("What should Expert call you?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = { Text("Custom instructions / style rules") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_prompt_input"),
                        colors = fieldColors
                    )
                    Button(
                        onClick = {
                            onSaveUserName(nameInput)
                            onSaveCustomPrompt(promptInput)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_prompt_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = preset.primary,
                            contentColor = Color(0xFF041016)
                        )
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Brain Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Custom Skills Section
            item {
                Text(
                    text = "AI SKILLS MANAGER (${skills.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = preset.primary
                )
            }

            items(skills, key = { "skill_${it.id}" }) { skill ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (skill.isEnabled) preset.primary.copy(alpha = 0.12f)
                            else Color.White.copy(alpha = 0.04f)
                        )
                        .border(
                            1.dp,
                            if (skill.isEnabled) preset.primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = skill.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = skill.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = skill.isEnabled,
                        onCheckedChange = { onToggleSkill(skill) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF041016),
                            checkedTrackColor = preset.primary
                        )
                    )
                    IconButton(onClick = { onDeleteSkill(skill) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete skill",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Add Custom Skill
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Add New Skill",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    OutlinedTextField(
                        value = skillName,
                        onValueChange = { skillName = it },
                        label = { Text("Skill name (e.g. Exam Tutor)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = skillInstruction,
                        onValueChange = { skillInstruction = it },
                        label = { Text("What should Expert do?") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    Button(
                        onClick = {
                            if (skillName.isNotBlank() && skillInstruction.isNotBlank()) {
                                onAddSkill(skillName, "Custom trained skill", skillInstruction)
                                skillName = ""
                                skillInstruction = ""
                            }
                        },
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = preset.secondary,
                            contentColor = Color(0xFF041016)
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Skill", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Long-term Memories & Local Private Vault Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TRAINED MEMORIES & PRIVATE VAULT (${memories.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(preset.primary.copy(alpha = 0.08f))
                            .border(1.dp, preset.primary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = preset.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Passwords & PINs stay only on your phone and are never sent to cloud AI.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Personal", "Secret").forEach { cat ->
                            val selected = memoryCategory == cat
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) {
                                            if (cat == "Secret") Color(0xFFEF4444).copy(alpha = 0.26f)
                                            else preset.primary.copy(alpha = 0.25f)
                                        } else Color.White.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) {
                                            if (cat == "Secret") Color(0xFFEF4444) else preset.primary
                                        } else Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { memoryCategory = cat }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("memory_cat_${cat.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (cat == "Secret") {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (selected) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (cat == "Secret") "Local Secret" else "Personal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.75f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = memoryInput,
                            onValueChange = { memoryInput = it },
                            label = {
                                Text(
                                    if (memoryCategory == "Secret") "Save password / PIN locally..."
                                    else "Teach Expert a fact about you..."
                                )
                            },
                            singleLine = true,
                            visualTransformation = if (memoryCategory == "Secret") PasswordVisualTransformation() else VisualTransformation.None,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("memory_input"),
                            colors = fieldColors
                        )
                        Button(
                            onClick = {
                                if (memoryInput.isNotBlank()) {
                                    onAddMemory(memoryInput.trim(), memoryCategory)
                                    memoryInput = ""
                                }
                            },
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("save_memory_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (memoryCategory == "Secret") Color(0xFFEF4444) else preset.primary,
                                contentColor = if (memoryCategory == "Secret") Color.White else Color(0xFF041016)
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Save memory")
                        }
                    }
                }
            }

            items(memories, key = { "mem_${it.id}" }) { mem ->
                val isSecret = mem.category == "Secret"
                val isIdentity = mem.category == "Identity"
                val isRevealed = revealedSecrets[mem.id] == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                isSecret -> Color(0xFFEF4444).copy(alpha = 0.08f)
                                isIdentity -> preset.secondary.copy(alpha = 0.1f)
                                else -> Color.White.copy(alpha = 0.05f)
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isSecret -> Color(0xFFEF4444).copy(alpha = 0.35f)
                                isIdentity -> preset.secondary.copy(alpha = 0.4f)
                                else -> Color.White.copy(alpha = 0.1f)
                            },
                            RoundedCornerShape(14.dp)
                        )
                        .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSecret) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = when {
                                    isSecret -> "LOCAL SECRET"
                                    isIdentity -> "IDENTITY"
                                    else -> "MEMORY"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isSecret -> Color(0xFFFCA5A5)
                                    isIdentity -> preset.secondary
                                    else -> preset.primary
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isSecret && !isRevealed) "••••••••••••" else mem.fact,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                    if (isSecret) {
                        IconButton(
                            onClick = { revealedSecrets[mem.id] = !isRevealed },
                            modifier = Modifier.testTag("toggle_secret_${mem.id}")
                        ) {
                            Icon(
                                imageVector = if (isRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (isRevealed) "Hide secret" else "Reveal secret",
                                tint = Color(0xFFFCA5A5)
                            )
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(mem.fact)) },
                            modifier = Modifier.testTag("copy_secret_${mem.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy secret",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onDeleteMemory(mem) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove memory",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
