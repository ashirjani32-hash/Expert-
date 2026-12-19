package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimeThemePreset
import com.example.data.model.ExpertThemes

val LocalExpertTheme = staticCompositionLocalOf { ExpertThemes.first() }

val ExpertShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ExpertTheme(
    preset: AnimeThemePreset = ExpertThemes.first(),
    content: @Composable () -> Unit
) {
    val scheme = darkColorScheme(
        primary = preset.primary,
        onPrimary = Color(0xFF041016),
        primaryContainer = preset.primary.copy(alpha = 0.18f),
        onPrimaryContainer = preset.primary,
        secondary = preset.secondary,
        onSecondary = Color(0xFF060E18),
        secondaryContainer = preset.secondary.copy(alpha = 0.18f),
        onSecondaryContainer = preset.secondary,
        tertiary = preset.tertiary,
        onTertiary = Color(0xFF100616),
        background = preset.background,
        onBackground = GlassWhite,
        surface = preset.surface,
        onSurface = GlassWhite,
        surfaceVariant = preset.surfaceVariant,
        onSurfaceVariant = MutedSteel,
        outline = preset.primary.copy(alpha = 0.30f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
        error = DangerCrimson,
        onError = Color.White
    )

    CompositionLocalProvider(LocalExpertTheme provides preset) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            shapes = ExpertShapes,
            content = content
        )
    }
}
