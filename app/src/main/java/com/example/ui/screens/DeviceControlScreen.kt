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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalExpertTheme

private data class AppQuickTile(
    val label: String,
    val appKey: String,
    val icon: ImageVector,
    val accent: Color
)

private val quickApps = listOf(
    AppQuickTile("WhatsApp", "whatsapp", Icons.AutoMirrored.Rounded.Message, Color(0xFF25D366)),
    AppQuickTile("YouTube", "youtube", Icons.Rounded.PlayArrow, Color(0xFFFF3B30)),
    AppQuickTile("Instagram", "instagram", Icons.Rounded.CameraAlt, Color(0xFFE1306C)),
    AppQuickTile("Chrome", "chrome", Icons.Rounded.Public, Color(0xFF38BDF8)),
    AppQuickTile("Maps", "maps", Icons.Rounded.Map, Color(0xFF34D399)),
    AppQuickTile("Camera", "camera", Icons.Rounded.CameraAlt, Color(0xFFA855F7)),
    AppQuickTile("Phone", "phone", Icons.Rounded.Call, Color(0xFF10B981)),
    AppQuickTile("Settings", "settings", Icons.Rounded.Settings, Color(0xFF94A3B8)),
    AppQuickTile("Play Store", "play store", Icons.Rounded.Shop, Color(0xFF22D3EE)),
    AppQuickTile("Calculator", "calculator", Icons.Rounded.Calculate, Color(0xFFF5B942))
)

@Composable
fun DeviceControlScreen(
    torchOn: Boolean,
    volumeFraction: Float,
    onBack: () -> Unit,
    onToggleTorch: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onVolumeStep: (Int) -> Unit,
    onOpenApp: (String) -> Unit,
    onOpenSettingsPanel: (String) -> Unit,
    onSendWhatsApp: (String, String) -> Unit,
    onSendSms: (String, String) -> Unit,
    onDialNumber: (String) -> Unit,
    onSetAlarm: (Int, Int) -> Unit,
    onSetTimer: (Int) -> Unit
) {
    val preset = LocalExpertTheme.current
    var targetNumber by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("device_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Icon(
                imageVector = Icons.Rounded.PhoneAndroid,
                contentDescription = null,
                tint = preset.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Phone Control Hub",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Voice & 1-tap control for apps, calls & hardware",
                    style = MaterialTheme.typography.labelSmall,
                    color = preset.primary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hardware Torch & Volume Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "HARDWARE CONTROLS",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onToggleTorch(!torchOn) },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("device_torch_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (torchOn) Color(0xFFFFC83D) else preset.surfaceVariant,
                                contentColor = if (torchOn) Color(0xFF0A0D16) else Color.White
                            )
                        ) {
                            Icon(
                                imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (torchOn) "Torch ON" else "Torch OFF", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onSetAlarm(7, 0) },
                            modifier = Modifier.height(54.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = null, tint = preset.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("Alarm", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { onSetTimer(300) },
                            modifier = Modifier.height(54.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = preset.secondary)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = { onVolumeChange(0f) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeMute, contentDescription = "Mute", tint = Color.White)
                        }
                        Slider(
                            value = volumeFraction,
                            onValueChange = onVolumeChange,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = preset.primary,
                                activeTrackColor = preset.primary
                            )
                        )
                        IconButton(onClick = { onVolumeStep(2) }) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume up", tint = preset.primary)
                        }
                    }
                }
            }

            // Send WhatsApp / SMS / Dial Composer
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
                    Text(
                        text = "MESSAGE & CALL DISPATCH",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    OutlinedTextField(
                        value = targetNumber,
                        onValueChange = { targetNumber = it },
                        label = { Text("Phone number (optional for WhatsApp)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { messageBody = it },
                        label = { Text("Message text...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onSendWhatsApp(targetNumber, messageBody) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("device_whatsapp_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF25D366),
                                contentColor = Color(0xFF041016)
                            )
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = { onSendSms(targetNumber, messageBody) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = preset.secondary,
                                contentColor = Color(0xFF041016)
                            )
                        ) {
                            Text("SMS", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onDialNumber(targetNumber) },
                            modifier = Modifier
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = preset.primary,
                                contentColor = Color(0xFF041016)
                            )
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Dial number")
                        }
                    }
                }
            }

            // Quick App Launchers
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = preset.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "QUICK LAUNCH APPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = preset.primary
                        )
                    }
                    quickApps.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { tile ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, tile.accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                        .clickable { onOpenApp(tile.appKey) }
                                        .padding(14.dp)
                                        .testTag("launch_${tile.appKey.replace(" ", "_")}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(tile.accent.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tile.icon, contentDescription = null, tint = tile.accent, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = tile.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // System Settings Panels
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SYSTEM PANELS",
                        style = MaterialTheme.typography.labelMedium,
                        color = preset.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SystemChip("Wi-Fi", Icons.Rounded.Wifi) { onOpenSettingsPanel("wifi") }
                        SystemChip("Internet", Icons.Rounded.Public) { onOpenSettingsPanel("internet") }
                        SystemChip("Bluetooth", Icons.Rounded.Bluetooth) { onOpenSettingsPanel("bluetooth") }
                        SystemChip("Display", Icons.Rounded.Settings) { onOpenSettingsPanel("display") }
                        SystemChip("Battery", Icons.Rounded.BatteryChargingFull) { onOpenSettingsPanel("battery") }
                    }
                }
            }

            // Honest Safety Note
            item {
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
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = preset.primary, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Try saying: \"Torch on karo\", \"YouTube kholo\", \"WhatsApp par message likho\", \"7 baje alarm lagao\", or \"Volume badhao\". Calls & messages open pre-filled so you confirm with 1 tap.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemChip(label: String, icon: ImageVector, onClick: () -> Unit) {
    val preset = LocalExpertTheme.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, preset.primary.copy(alpha = 0.35f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = preset.primary, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}
