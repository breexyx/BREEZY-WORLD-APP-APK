package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.MediaStorage
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SunsetOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BreezyLogoVariant {
    CHROME_LIGHT,
    DARK_LEATHER,
    POSTER
}

/**
 * Displays the user's EXACT, UNMODIFIED original BREEZY WORLD logo asset.
 * Zero redrawing, zero recoloring, zero typography replacement, zero proportion distortion.
 *
 * Premium animation strictly frames and reveals the untouched source artwork:
 * - Subtle dark radial stage behind the logo.
 * - Entrance neon light-sweep curtain reveal (horizontal clip + leading-edge beam).
 * - Subtle metallic sheen gliding strictly across opaque logo pixels via SrcAtop.
 * - Gentle glowing neon outline & breathing halo strictly behind the logo.
 * - Floating orbital particles & subtle outer-perimeter digital glitch ticks (never over the artwork).
 * - Smooth entrance ease-in and delicate vertical floating motion.
 */
@Composable
fun BreezyWorldLogo(
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    variant: BreezyLogoVariant = BreezyLogoVariant.CHROME_LIGHT,
    animated: Boolean = true,
    showGlowRing: Boolean = true,
    playEntranceAnimation: Boolean = true,
    logoRefreshKey: Int = 0,
    replayTrigger: Int = 0
) {
    val context = LocalContext.current
    val logoDesc = stringResource(R.string.cd_breezy_logo)
    val customFile = remember(logoRefreshKey) {
        MediaStorage.customLogoFile(context).takeIf { it.exists() && it.length() > 0L }
    }

    // One-shot elegant neon reveal on mount (or when replayTrigger increments)
    val revealProgress = remember(logoRefreshKey, replayTrigger, playEntranceAnimation) {
        Animatable(if (playEntranceAnimation && animated && variant != BreezyLogoVariant.POSTER) 0f else 1f)
    }
    LaunchedEffect(logoRefreshKey, replayTrigger, playEntranceAnimation, animated, variant) {
        if (playEntranceAnimation && animated && variant != BreezyLogoVariant.POSTER) {
            revealProgress.snapTo(0f)
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1450, easing = FastOutSlowInEasing)
            )
        } else {
            revealProgress.snapTo(1f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "logo_ambient")

    // Gentle ambient glow pulse
    val pulse by if (animated && showGlowRing) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "logo_pulse"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    // Smooth vertical breathing float once revealed
    val floatPhase by if (animated && showGlowRing) {
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "logo_float"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // Continuous outer particle orbit
    val orbitAngle by if (animated && showGlowRing) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "logo_orbit"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // Periodic subtle metallic sheen sweeping diagonally across the logo surface
    val metallicSweep by if (animated && showGlowRing && variant != BreezyLogoVariant.POSTER) {
        infiniteTransition.animateFloat(
            initialValue = -0.8f,
            targetValue = 2.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(5400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "logo_metallic_sweep"
        )
    } else {
        remember { mutableFloatStateOf(-1f) }
    }

    // Subtle perimeter glitch clock (ticks strictly outside the logo artwork)
    val glitchPhase by if (animated && showGlowRing && variant != BreezyLogoVariant.POSTER) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "logo_glitch_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val reveal = revealProgress.value
    val entranceScale = 0.93f + 0.07f * reveal
    val floatOffsetPx = if (animated && showGlowRing) floatPhase * 9f * reveal else 0f

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = logoDesc },
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Subtle dark vignette stage + glowing neon outline + floating outer particles + perimeter glitch ticks
        // All strictly BEHIND or AROUND the original logo artwork (NEVER covering it).
        if (showGlowRing && variant != BreezyLogoVariant.POSTER) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f

                // Subtle dark backing halo for high contrast & luxury depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xBB160F2A),
                            Color(0x701B1334),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = r
                    ),
                    radius = r
                )

                // Soft breathing neon aura behind the emblem
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = (0.26f + pulse * 0.14f) * reveal),
                            CyberMagenta.copy(alpha = (0.12f + pulse * 0.08f) * reveal),
                            HoloCyan.copy(alpha = (0.06f + pulse * 0.05f) * reveal),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = r * 0.94f
                    ),
                    radius = r * 0.94f
                )

                // Gentle glowing neon outline ring framing the circular logo
                val ringRadius = r * 0.89f
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            HoloCyan.copy(alpha = (0.45f + 0.25f * pulse) * reveal),
                            NeonPurple.copy(alpha = (0.40f + 0.20f * pulse) * reveal),
                            CyberMagenta.copy(alpha = (0.50f + 0.22f * pulse) * reveal),
                            SunsetOrange.copy(alpha = (0.30f + 0.15f * pulse) * reveal),
                            HoloCyan.copy(alpha = (0.45f + 0.25f * pulse) * reveal)
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = ringRadius,
                    style = Stroke(width = (r * 0.018f).coerceAtLeast(1.8f))
                )

                // Soft outer halo ring with counter-rotating holographic accent arcs
                drawCircle(
                    color = HoloCyan.copy(alpha = (0.12f + 0.08f * pulse) * reveal),
                    radius = r * 0.95f,
                    style = Stroke(width = 1.2f)
                )
                val arcSize = Size(r * 1.90f, r * 1.90f)
                val arcTopLeft = Offset(cx - r * 0.95f, cy - r * 0.95f)
                drawArc(
                    color = CyberMagenta.copy(alpha = (0.38f + 0.20f * pulse) * reveal),
                    startAngle = -orbitAngle,
                    sweepAngle = 42f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = HoloCyan.copy(alpha = (0.42f + 0.22f * pulse) * reveal),
                    startAngle = -orbitAngle + 180f,
                    sweepAngle = 48f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )

                // Floating pixel particles orbiting strictly OUTSIDE the logo frame
                val particleColors = listOf(HoloCyan, CyberMagenta, SunsetOrange, ElectricBlue, NeonPurple, HoloCyan)
                particleColors.forEachIndexed { idx, color ->
                    val speedFactor = if (idx % 2 == 0) 1f else -0.7f
                    val angleDeg = orbitAngle * speedFactor + idx * 60f
                    val rad = angleDeg * PI / 180.0
                    val dist = r * (0.91f + 0.06f * sin((orbitAngle + idx * 72f) * PI / 180.0).toFloat())
                    val dx = cx + (dist * cos(rad)).toFloat()
                    val dy = cy + (dist * sin(rad)).toFloat()
                    val px = (r * (0.028f + (idx % 3) * 0.008f)).coerceAtLeast(2.5f)
                    drawRect(
                        color = color.copy(alpha = (0.55f + 0.35f * pulse) * reveal),
                        topLeft = Offset(dx - px / 2f, dy - px / 2f),
                        size = Size(px, px)
                    )
                }

                // Brief subtle digital glitch micro-bars strictly along outer perimeter (never over the logo)
                val glitchActive = (glitchPhase in 0.84f..0.89f) || (glitchPhase in 0.41f..0.44f)
                if (glitchActive && reveal > 0.95f) {
                    val tickW = r * 0.16f
                    val tickH = (r * 0.018f).coerceAtLeast(2f)
                    drawRect(
                        color = HoloCyan.copy(alpha = 0.72f),
                        topLeft = Offset(cx - r * 0.99f, cy - r * 0.22f),
                        size = Size(tickW, tickH)
                    )
                    drawRect(
                        color = CyberMagenta.copy(alpha = 0.70f),
                        topLeft = Offset(cx + r * 0.83f, cy + r * 0.26f),
                        size = Size(tickW, tickH)
                    )
                    drawRect(
                        color = SunsetOrange.copy(alpha = 0.55f),
                        topLeft = Offset(cx - r * 0.94f, cy + r * 0.38f),
                        size = Size(tickW * 0.65f, tickH * 0.8f)
                    )
                }
            }
        }

        // Layer 2: EXACT, UNMODIFIED original logo artwork with reveal sweep & subtle metallic surface sheen
        val artworkModifier = Modifier
            .fillMaxSize()
            .padding(if (showGlowRing && variant != BreezyLogoVariant.POSTER) 16.dp else 0.dp)
            .graphicsLayer {
                scaleX = entranceScale
                scaleY = entranceScale
                translationY = floatOffsetPx
                if (animated && showGlowRing && variant != BreezyLogoVariant.POSTER) {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
            }
            .drawWithContent {
                if (variant == BreezyLogoVariant.POSTER || !animated || !showGlowRing) {
                    drawContent()
                    return@drawWithContent
                }

                // Reveal original artwork cleanly left-to-right (pixels remain 100% original!)
                val revealX = this.size.width * reveal
                clipRect(right = revealX) {
                    this@drawWithContent.drawContent()
                }

                // Subtle metallic reflection gliding strictly over opaque pixels of the original logo
                if (reveal > 0.98f && metallicSweep in -0.4f..1.4f) {
                    val eased = (metallicSweep + 0.4f) / 1.8f
                    val bandCenter = this.size.width * (-0.25f + eased * 1.50f)
                    val bandWidth = this.size.width * 0.24f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x2200F0FF),
                                Color(0x42FFFFFF),
                                Color(0x1EFF2E97),
                                Color.Transparent
                            ),
                            start = Offset(bandCenter - bandWidth, 0f),
                            end = Offset(bandCenter + bandWidth, this.size.height)
                        ),
                        blendMode = BlendMode.SrcAtop
                    )
                }

                // Leading-edge neon light sweep beam during the entrance reveal only
                if (reveal in 0.02f..0.98f) {
                    val beamWidth = (this.size.width * 0.14f).coerceAtLeast(18f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                CyberMagenta.copy(alpha = 0.40f),
                                HoloCyan.copy(alpha = 0.78f),
                                Color.White.copy(alpha = 0.85f),
                                Color.Transparent
                            ),
                            startX = revealX - beamWidth,
                            endX = revealX + beamWidth * 0.35f
                        ),
                        topLeft = Offset((revealX - beamWidth).coerceAtLeast(0f), 0f),
                        size = Size(beamWidth * 1.35f, this.size.height),
                        blendMode = BlendMode.SrcOver
                    )
                }
            }

        if (customFile != null && variant == BreezyLogoVariant.CHROME_LIGHT) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(customFile)
                    .setParameter("v", logoRefreshKey, memoryCacheKey = "custom_logo_$logoRefreshKey")
                    .crossfade(false)
                    .build(),
                contentDescription = logoDesc,
                contentScale = ContentScale.Fit,
                modifier = artworkModifier
            )
        } else {
            val resId = when (variant) {
                BreezyLogoVariant.CHROME_LIGHT -> R.drawable.img_breezy_logo_chrome
                BreezyLogoVariant.DARK_LEATHER -> R.drawable.img_breezy_logo_leather
                BreezyLogoVariant.POSTER -> R.drawable.img_breezy_logo_poster
            }
            val shapeModifier = if (variant == BreezyLogoVariant.POSTER) {
                Modifier.clip(RoundedCornerShape(16.dp))
            } else {
                Modifier
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = logoDesc,
                contentScale = ContentScale.Fit,
                modifier = artworkModifier.then(shapeModifier)
            )
        }
    }
}

@Composable
fun BreezyMiniBadge(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    logoRefreshKey: Int = 0
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF1A1330)),
        contentAlignment = Alignment.Center
    ) {
        BreezyWorldLogo(
            size = size,
            variant = BreezyLogoVariant.CHROME_LIGHT,
            animated = false,
            showGlowRing = false,
            playEntranceAnimation = false,
            logoRefreshKey = logoRefreshKey,
            modifier = Modifier.padding(2.dp)
        )
    }
}
