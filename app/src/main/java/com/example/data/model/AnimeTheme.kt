package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AppScreen {
    LIVE_CALL,
    CHAT_HUB,
    DEVICE_CONTROL,
    SWARM,
    THEMES,
    VOICE_STUDIO,
    SKILLS_MEMORY
}

enum class ThemeCategory(val label: String) {
    ALL("All"),
    BOYS_AURA("Boys Aura"),
    ANIME("Anime"),
    HUD("HUD")
}

data class AnimeThemePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val category: ThemeCategory,
    @DrawableRes val imageRes: Int?,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val glowBorderStart: Color,
    val glowBorderEnd: Color,
    val isLivePortrait: Boolean = true
)

val ExpertThemes: List<AnimeThemePreset> = listOf(
    // --- Existing Flagship Anime Themes (4) ---
    AnimeThemePreset(
        id = "emerald_gaze",
        title = "Emerald Gaze",
        subtitle = "Mystic Anime • Glowing Emerald",
        badge = "LIVE",
        category = ThemeCategory.ANIME,
        imageRes = R.drawable.img_theme_emerald_gaze,
        background = Color(0xFF050D0B),
        surface = Color(0xFF0A1916),
        surfaceVariant = Color(0xFF102823),
        primary = Color(0xFF2EFFA8),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFFFF6EC7),
        glowBorderStart = Color(0xFF2EFFA8),
        glowBorderEnd = Color(0xFF00C2FF)
    ),
    AnimeThemePreset(
        id = "neon_daydream",
        title = "Neon Daydream",
        subtitle = "Cyber Tokyo • Sapphire & Pink",
        badge = "LIVE",
        category = ThemeCategory.ANIME,
        imageRes = R.drawable.img_theme_neon_daydream,
        background = Color(0xFF060916),
        surface = Color(0xFF0C1228),
        surfaceVariant = Color(0xFF151E3F),
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFFFF4DCA),
        tertiary = Color(0xFFA78BFA),
        glowBorderStart = Color(0xFF38BDF8),
        glowBorderEnd = Color(0xFFFF4DCA)
    ),
    AnimeThemePreset(
        id = "mystic_veil",
        title = "Behind The Veil",
        subtitle = "Golden Dusk • Warm Obsidian",
        badge = "LIVE",
        category = ThemeCategory.ANIME,
        imageRes = R.drawable.img_theme_mystic_veil,
        background = Color(0xFF0E0A07),
        surface = Color(0xFF1A120C),
        surfaceVariant = Color(0xFF291D14),
        primary = Color(0xFFF5B942),
        secondary = Color(0xFFFF7A59),
        tertiary = Color(0xFF38BDF8),
        glowBorderStart = Color(0xFFF5B942),
        glowBorderEnd = Color(0xFFFF6B9D)
    ),
    AnimeThemePreset(
        id = "crimson_ronin",
        title = "Crimson Ronin",
        subtitle = "Neural Visor • Crimson & Gold",
        badge = "LIVE",
        category = ThemeCategory.ANIME,
        imageRes = R.drawable.img_theme_crimson_ronin,
        background = Color(0xFF0C0509),
        surface = Color(0xFF1A0A12),
        surfaceVariant = Color(0xFF2B101E),
        primary = Color(0xFFFF476F),
        secondary = Color(0xFFFFB020),
        tertiary = Color(0xFF38F2E6),
        glowBorderStart = Color(0xFFFF476F),
        glowBorderEnd = Color(0xFFFFB020)
    ),

    // --- 10 Boys Aura Anime Themes ---
    AnimeThemePreset(
        id = "shadow_monarch",
        title = "Shadow Monarch",
        subtitle = "Dark King • Violet Flame Aura",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_shadow_monarch,
        background = Color(0xFF06040F),
        surface = Color(0xFF0E0A21),
        surfaceVariant = Color(0xFF1A1238),
        primary = Color(0xFF8B5CF6),
        secondary = Color(0xFF3B82F6),
        tertiary = Color(0xFFC084FC),
        glowBorderStart = Color(0xFF8B5CF6),
        glowBorderEnd = Color(0xFF3B82F6)
    ),
    AnimeThemePreset(
        id = "thunder_blade",
        title = "Thunder Blade",
        subtitle = "Storm Katana • Electric Cyan",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_thunder_blade,
        background = Color(0xFF030A10),
        surface = Color(0xFF081826),
        surfaceVariant = Color(0xFF0F2A40),
        primary = Color(0xFF00F0FF),
        secondary = Color(0xFF38BDF8),
        tertiary = Color(0xFFA5F3FC),
        glowBorderStart = Color(0xFF00F0FF),
        glowBorderEnd = Color(0xFF2563EB)
    ),
    AnimeThemePreset(
        id = "limitless_eyes",
        title = "Limitless Infinity",
        subtitle = "Cosmic Eyes • Galaxy Blue",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_limitless_eyes,
        background = Color(0xFF030714),
        surface = Color(0xFF081129),
        surfaceVariant = Color(0xFF112047),
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFF818CF8),
        tertiary = Color(0xFF22D3EE),
        glowBorderStart = Color(0xFF38BDF8),
        glowBorderEnd = Color(0xFF818CF8)
    ),
    AnimeThemePreset(
        id = "inferno_king",
        title = "Inferno King",
        subtitle = "Blaze Armor • Molten Amber",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_inferno_king,
        background = Color(0xFF0F0604),
        surface = Color(0xFF1E0D08),
        surfaceVariant = Color(0xFF33170E),
        primary = Color(0xFFFF8C24),
        secondary = Color(0xFFFF3B30),
        tertiary = Color(0xFFFFD166),
        glowBorderStart = Color(0xFFFF8C24),
        glowBorderEnd = Color(0xFFFF3B30)
    ),
    AnimeThemePreset(
        id = "phantom_ninja",
        title = "Phantom Shinobi",
        subtitle = "Masked Assassin • Crimson Smoke",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_phantom_ninja,
        background = Color(0xFF0B0408),
        surface = Color(0xFF180810),
        surfaceVariant = Color(0xFF2B0F1C),
        primary = Color(0xFFFF2E5B),
        secondary = Color(0xFFFF758F),
        tertiary = Color(0xFF38BDF8),
        glowBorderStart = Color(0xFFFF2E5B),
        glowBorderEnd = Color(0xFF7F1D1D)
    ),
    AnimeThemePreset(
        id = "emerald_dragon",
        title = "Emerald Dragon",
        subtitle = "Jade Fighter • Dragon Wind",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_emerald_dragon,
        background = Color(0xFF030E09),
        surface = Color(0xFF071E14),
        surfaceVariant = Color(0xFF0E3323),
        primary = Color(0xFF10F58A),
        secondary = Color(0xFF34D399),
        tertiary = Color(0xFFFACC15),
        glowBorderStart = Color(0xFF10F58A),
        glowBorderEnd = Color(0xFF059669)
    ),
    AnimeThemePreset(
        id = "golden_emperor",
        title = "Golden Emperor",
        subtitle = "Royal Crown • Gold & Obsidian",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_golden_emperor,
        background = Color(0xFF0A0803),
        surface = Color(0xFF171207),
        surfaceVariant = Color(0xFF281F0C),
        primary = Color(0xFFFFC83D),
        secondary = Color(0xFFF59E0B),
        tertiary = Color(0xFFFFF0A6),
        glowBorderStart = Color(0xFFFFC83D),
        glowBorderEnd = Color(0xFFB45309)
    ),
    AnimeThemePreset(
        id = "void_reaper",
        title = "Void Reaper",
        subtitle = "Hooded Shadow • Indigo Mist",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_void_reaper,
        background = Color(0xFF080412),
        surface = Color(0xFF120A26),
        surfaceVariant = Color(0xFF211342),
        primary = Color(0xFFA855F7),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFF6366F1),
        glowBorderStart = Color(0xFFA855F7),
        glowBorderEnd = Color(0xFFEC4899)
    ),
    AnimeThemePreset(
        id = "cyber_wolf",
        title = "Cyber Wolf",
        subtitle = "Neon Visor • Ice Blue Tokyo",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_cyber_wolf,
        background = Color(0xFF040914),
        surface = Color(0xFF091529),
        surfaceVariant = Color(0xFF112647),
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFF60A5FA),
        glowBorderStart = Color(0xFF00E5FF),
        glowBorderEnd = Color(0xFFEC4899)
    ),
    AnimeThemePreset(
        id = "blood_moon",
        title = "Blood Moon Ronin",
        subtitle = "Crimson Moon • Silent Power",
        badge = "AURA",
        category = ThemeCategory.BOYS_AURA,
        imageRes = R.drawable.img_aura_blood_moon,
        background = Color(0xFF0C0305),
        surface = Color(0xFF1A070B),
        surfaceVariant = Color(0xFF2E0D14),
        primary = Color(0xFFFF3855),
        secondary = Color(0xFFFDE68A),
        tertiary = Color(0xFFFB7185),
        glowBorderStart = Color(0xFFFF3855),
        glowBorderEnd = Color(0xFFFDE68A)
    ),

    // --- Pure Sci-Fi HUD Themes (2) ---
    AnimeThemePreset(
        id = "arc_reactor",
        title = "Arc Reactor HUD",
        subtitle = "Pure Sci-Fi • Cyan Hologram",
        badge = "HUD",
        category = ThemeCategory.HUD,
        imageRes = null,
        background = Color(0xFF040914),
        surface = Color(0xFF081426),
        surfaceVariant = Color(0xFF0E223D),
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF3B82F6),
        tertiary = Color(0xFF10F5A8),
        glowBorderStart = Color(0xFF00E5FF),
        glowBorderEnd = Color(0xFF7C3AED),
        isLivePortrait = false
    ),
    AnimeThemePreset(
        id = "void_nebula",
        title = "Void Nebula",
        subtitle = "Cosmic Dark • Violet & Mint",
        badge = "HUD",
        category = ThemeCategory.HUD,
        imageRes = null,
        background = Color(0xFF070512),
        surface = Color(0xFF110D26),
        surfaceVariant = Color(0xFF1C163B),
        primary = Color(0xFFA855F7),
        secondary = Color(0xFF2DD4BF),
        tertiary = Color(0xFFF472B6),
        glowBorderStart = Color(0xFFA855F7),
        glowBorderEnd = Color(0xFF2DD4BF),
        isLivePortrait = false
    )
)

fun findThemeById(id: String): AnimeThemePreset =
    ExpertThemes.firstOrNull { it.id == id } ?: ExpertThemes.first()
