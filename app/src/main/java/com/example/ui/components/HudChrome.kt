package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalExpertTheme
import kotlin.math.abs
import kotlin.math.sin

/**
 * Animated neon edge frame mirroring the glowing live border around the anime companion screen.
 */
@Composable
fun NeonScreenPerimeter(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val preset = LocalExpertTheme.current
    val infinite = rememberInfiniteTransition(label = "neon_border")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3200 else 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "border_shift"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokePx = if (active) 4.dp.toPx() else 2.dp.toPx()
        val brush = Brush.sweepGradient(
            colors = listOf(
                preset.glowBorderStart.copy(alpha = if (active) 0.95f else 0.45f),
                preset.glowBorderEnd.copy(alpha = if (active) 0.9f else 0.35f),
                preset.tertiary.copy(alpha = if (active) 0.8f else 0.3f),
                preset.glowBorderStart.copy(alpha = if (active) 0.95f else 0.45f)
            )
        )
        rotate(degrees = shift) {
            drawRoundRect(
                brush = brush,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Glowing futuristic Arc Reactor HUD orb inspired by the JarvisHUD screenshots.
 */
@Composable
fun ArcReactorCore(
    isActive: Boolean,
    audioLevel: Float,
    modifier: Modifier = Modifier,
    coreSize: Dp = 160.dp
) {
    val preset = LocalExpertTheme.current
    val infinite = rememberInfiniteTransition(label = "reactor")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 3800 else 9000, easing = LinearEasing)
        ),
        label = "reactor_spin"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 700 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reactor_pulse"
    )
    Box(modifier = modifier.size(coreSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val glowFactor = (pulse + audioLevel * 0.25f).coerceIn(0.85f, 1.3f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        preset.primary.copy(alpha = if (isActive) 0.45f else 0.22f),
                        preset.secondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * glowFactor
                ),
                radius = radius * glowFactor,
                center = center
            )

            rotate(degrees = spin, pivot = center) {
                val segCount = 24
                val outerR = radius * 0.86f
                for (i in 0 until segCount) {
                    val start = i * (360f / segCount)
                    val sweep = if (i % 3 == 0) 9f else 6f
                    drawArc(
                        color = if (i % 2 == 0) preset.primary else preset.secondary.copy(alpha = 0.7f),
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(center.x - outerR, center.y - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = if (i % 3 == 0) 9.dp.toPx() else 5.dp.toPx(), cap = StrokeCap.Butt)
                    )
                }
            }

            rotate(degrees = -spin * 1.4f, pivot = center) {
                val innerR = radius * 0.62f
                drawCircle(
                    color = preset.secondary.copy(alpha = 0.55f),
                    radius = innerR,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawArc(
                    color = preset.tertiary,
                    startAngle = 20f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerR, center.y - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = preset.primary,
                    startAngle = 200f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerR, center.y - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            val coreR = radius * 0.30f * (1f + audioLevel * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, preset.primary, preset.secondary.copy(alpha = 0.2f)),
                    center = center,
                    radius = coreR * 1.4f
                ),
                radius = coreR,
                center = center
            )
        }
    }
}

/**
 * Real-time voice waveform bars that animate smoothly while Expert is listening or speaking.
 */
@Composable
fun VoiceWaveformBars(
    active: Boolean,
    audioLevel: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 7,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing)
        ),
        label = "wave_phase"
    )
    Canvas(modifier = modifier.height(24.dp)) {
        val barWidth = size.width / (barCount * 1.9f)
        val gap = barWidth * 0.9f
        val totalWidth = barCount * barWidth + (barCount - 1) * gap
        val startX = (size.width - totalWidth) / 2f
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val factor = if (active) {
                val base = 0.28f + 0.55f * abs(sin(phase + i * 0.9f))
                (base + audioLevel * 0.45f).coerceIn(0.22f, 1f)
            } else {
                0.22f
            }
            val h = size.height * factor
            val x = startX + i * (barWidth + gap)
            drawRoundRect(
                color = tint,
                topLeft = Offset(x, centerY - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

/**
 * Glassmorphic neon status pill shown at the top of the Live Companion Call screen.
 */
@Composable
fun LiveStatusPill(
    text: String,
    dotColor: Color,
    isPulsing: Boolean,
    modifier: Modifier = Modifier
) {
    val preset = LocalExpertTheme.current
    val infinite = rememberInfiniteTransition(label = "pill_dot")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC0A101E))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(preset.glowBorderStart.copy(alpha = 0.8f), preset.glowBorderEnd.copy(alpha = 0.6f))
                ),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = if (isPulsing) dotAlpha else 0.9f))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
