package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.MediaPreset
import com.example.ui.theme.BrightIrisCard
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.IlluminatedDeck
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.VoidCharcoal
import kotlin.random.Random

private data class PixelParticle(
    val xFrac: Float,
    val yFrac: Float,
    val sizeDp: Float,
    val speed: Float,
    val color: Color,
    val baseAlpha: Float
)

/**
 * Animated twilight charcoal-violet cyberpunk universe backdrop with illuminated nebula pools,
 * drifting pixel-art particles, and subtle experimental scanlines. Avoids excessive pure black.
 */
@Composable
fun BreezyUniverseBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val particles = remember {
        val rng = Random(2026)
        val palette = listOf(HoloCyan, CyberMagenta, NeonPurple, ElectricBlue, SunsetOrange)
        List(26) { i ->
            PixelParticle(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                sizeDp = 3f + rng.nextFloat() * 5f,
                speed = 0.08f + rng.nextFloat() * 0.22f,
                color = palette[i % palette.size],
                baseAlpha = 0.22f + rng.nextFloat() * 0.45f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "universe_drift")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pixel_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF281C4B),
                        VoidCharcoal,
                        Color(0xFF261D46),
                        Color(0xFF1F2248)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Illuminated atmospheric glow pools for visual depth
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(w * 0.16f, h * 0.14f),
                    radius = w * 0.62f
                ),
                center = Offset(w * 0.16f, h * 0.14f),
                radius = w * 0.62f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(HoloCyan.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.90f, h * 0.34f),
                    radius = w * 0.55f
                ),
                center = Offset(w * 0.90f, h * 0.34f),
                radius = w * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunsetOrange.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.86f),
                    radius = w * 0.52f
                ),
                center = Offset(w * 0.22f, h * 0.86f),
                radius = w * 0.52f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CyberMagenta.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.78f),
                    radius = w * 0.48f
                ),
                center = Offset(w * 0.82f, h * 0.78f),
                radius = w * 0.48f
            )

            // Faint retro arcade pixel grid lines at bottom
            val gridStep = 44.dp.toPx()
            var x = 0f
            while (x < w) {
                drawLine(
                    color = Color(0xFF7B61C8).copy(alpha = 0.06f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridStep
            }

            // Drifting pixel-art particles
            particles.forEach { p ->
                val py = ((p.yFrac - drift * p.speed + 2f) % 1f) * h
                val px = p.xFrac * w
                val sz = p.sizeDp.dp.toPx()
                drawRect(
                    color = p.color.copy(alpha = p.baseAlpha),
                    topLeft = Offset(px, py),
                    size = Size(sz, sz)
                )
            }
        }
        content()
    }
}

/**
 * Futuristic translucent glass panel with neon gradient border.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    illuminated: Boolean = false,
    accentBrush: Brush = Brush.linearGradient(
        listOf(
            HoloCyan.copy(alpha = 0.55f),
            NeonPurple.copy(alpha = 0.55f),
            CyberMagenta.copy(alpha = 0.45f)
        )
    ),
    content: @Composable BoxScope.() -> Unit
) {
    val bgBrush = if (illuminated) {
        Brush.linearGradient(
            listOf(
                BrightIrisCard.copy(alpha = 0.78f),
                IlluminatedDeck.copy(alpha = 0.74f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                GlassPlum.copy(alpha = 0.76f),
                CharcoalSurface.copy(alpha = 0.80f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = accentBrush, shape = shape),
        content = content
    )
}

/**
 * Animated primary neon CTA button (used for ENTER WORLD, SUBMIT, LOGIN/REGISTER).
 */
@Composable
fun NeonPulseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    accentStart: Color = CyberMagenta,
    accentMid: Color = NeonPurple,
    accentEnd: Color = HoloCyan
) {
    val infinite = rememberInfiniteTransition(label = "neon_btn")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "btn_phase"
    )
    val glowBorder by animateColorAsState(
        targetValue = if (enabled) {
            if (phase > 0.5f) HoloCyan else SunsetOrange
        } else {
            Color(0xFF5A4E7A)
        },
        animationSpec = tween(600),
        label = "btn_border"
    )
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    listOf(glowBorder, ChromeWhite.copy(alpha = 0.8f), CyberMagenta)
                ),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (enabled) {
                        Brush.horizontalGradient(listOf(accentStart, accentMid, accentEnd))
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xFF3E3557), Color(0xFF312A48)))
                    }
                )
                .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leadingIcon != null) leadingIcon()
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (enabled) Color(0xFF140D24) else Color(0xFF9F94BC)
                )
            }
        }
    }
}

@Composable
fun GlitchStatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.18f))
            .border(BorderStroke(1.dp, color.copy(alpha = 0.80f)), shape)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}

fun statusColor(status: String): Color = when (status) {
    "APPROVED" -> StatusApproved
    "REJECTED" -> StatusRejected
    else -> StatusPending
}

@Composable
fun PixelAccentBar(
    modifier: Modifier = Modifier,
    height: Dp = 4.dp
) {
    val colors = listOf(CyberMagenta, NeonPurple, ElectricBlue, HoloCyan, SunsetOrange)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        colors.forEachIndexed { idx, c ->
            Box(
                modifier = Modifier
                    .weight(if (idx == 0 || idx == 3) 1.5f else 1f)
                    .height(height)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c)
            )
        }
        Box(
            modifier = Modifier
                .width(height * 1.5f)
                .height(height)
                .background(ChromeWhite)
        )
    }
}

@DrawableRes
fun presetDrawableRes(key: String?): Int = when (MediaPreset.fromKey(key)) {
    MediaPreset.NEON -> R.drawable.img_edit_thumb_neon
    MediaPreset.ARCADE -> R.drawable.img_edit_thumb_arcade
    MediaPreset.CITY -> R.drawable.img_hero_cyber_city
    MediaPreset.STUDIO -> R.drawable.img_studio_atmosphere
}

@Composable
fun MediaThumbnail(
    uri: String?,
    presetKey: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val fallback = presetDrawableRes(presetKey)
    if (!uri.isNullOrBlank()) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(uri)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            placeholder = painterResource(fallback),
            error = painterResource(fallback),
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(fallback),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
