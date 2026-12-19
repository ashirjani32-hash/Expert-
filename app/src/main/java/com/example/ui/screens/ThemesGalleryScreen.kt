package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExpertSettings
import com.example.data.model.AnimeThemePreset
import com.example.data.model.ExpertThemes
import com.example.data.model.ThemeCategory
import com.example.ui.components.ArcReactorCore
import com.example.ui.theme.LocalExpertTheme

@Composable
fun ThemesGalleryScreen(
    settings: ExpertSettings,
    onBack: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onToggleAvatarOverlay: (Boolean) -> Unit,
    onToggleAnimateBg: (Boolean) -> Unit
) {
    val activeTheme = LocalExpertTheme.current
    var selectedCategory by remember { mutableStateOf(ThemeCategory.ALL) }

    val filteredThemes = remember(selectedCategory) {
        if (selectedCategory == ThemeCategory.ALL) ExpertThemes
        else ExpertThemes.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(activeTheme.surface, activeTheme.background)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = activeTheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.size(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Anime & Aura Themes",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "${ExpertThemes.size} dark live skins • 10 Boys Aura",
                    style = MaterialTheme.typography.labelSmall,
                    color = activeTheme.primary
                )
            }
        }

        // Category Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeCategory.entries.forEach { cat ->
                val count = if (cat == ThemeCategory.ALL) ExpertThemes.size
                else ExpertThemes.count { it.category == cat }
                val active = selectedCategory == cat
                Text(
                    text = "${cat.label} ($count)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) Color(0xFF041016) else Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (active) activeTheme.primary else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            if (active) activeTheme.primary else Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(50)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("theme_filter_${cat.name.lowercase()}")
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToggleOptionCard(
                        title = "Live Avatar on Screen",
                        subtitle = "Show floating animated companion portrait in call mode",
                        checked = settings.showLiveAvatarOverlay,
                        accent = activeTheme.primary,
                        tag = "toggle_live_avatar",
                        onCheckedChange = onToggleAvatarOverlay
                    )
                    ToggleOptionCard(
                        title = "Live Motion Effect",
                        subtitle = "Gentle breathing zoom across anime portrait themes",
                        checked = settings.animateThemeBackground,
                        accent = activeTheme.secondary,
                        tag = "toggle_animate_bg",
                        onCheckedChange = onToggleAnimateBg
                    )
                }
            }

            items(filteredThemes, key = { it.id }) { preset ->
                ThemeCard(
                    preset = preset,
                    isSelected = settings.themeId == preset.id,
                    onClick = { onSelectTheme(preset.id) }
                )
            }
        }
    }
}

@Composable
private fun ToggleOptionCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
        Spacer(Modifier.size(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF041016),
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun ThemeCard(
    preset: AnimeThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                brush = if (isSelected) {
                    Brush.linearGradient(listOf(preset.glowBorderStart, preset.glowBorderEnd))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.08f)))
                },
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .testTag("theme_card_${preset.id}")
    ) {
        if (preset.imageRes != null) {
            Image(
                painter = painterResource(id = preset.imageRes),
                contentDescription = preset.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.radialGradient(listOf(preset.surfaceVariant, preset.background))),
                contentAlignment = Alignment.Center
            ) {
                ArcReactorCore(
                    isActive = isSelected,
                    audioLevel = 0.1f,
                    coreSize = 100.dp
                )
            }
        }

        // Gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x55000000),
                        0.45f to Color.Transparent,
                        1.0f to Color(0xEE040710)
                    )
                )
        )

        // LIVE / AURA / HUD badge
        Text(
            text = preset.badge,
            style = MaterialTheme.typography.labelSmall,
            color = if (preset.badge == "AURA") Color(0xFF041016) else Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(preset.primary.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC041016))
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected theme",
                    tint = preset.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = preset.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = preset.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
