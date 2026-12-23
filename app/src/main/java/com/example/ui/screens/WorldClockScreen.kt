package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldCitySpec
import com.example.data.WorldClockCities
import com.example.data.WorldClockFormatter
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.SunsetOrange
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun snapshotFor(spec: WorldCitySpec, nowMs: Long) =
    WorldClockFormatter.formatCity(spec.timeZoneId, nowMs)

@Composable
fun WorldClockScreen(modifier: Modifier = Modifier) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val primary = WorldClockCities.hubs.first()
    val secondary = WorldClockCities.hubs.drop(1)
    val primarySnap = remember(nowMs) { snapshotFor(primary, nowMs) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "WORLD CLOCK",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChromeWhite
                )
                Text(
                    text = stringResource(R.string.world_clock_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = HoloCyan
                )
                Spacer(Modifier.height(10.dp))
                PixelAccentBar(height = 3.dp)
            }
        }

        // PRIMARY HERO HUB: ALGERIA (Algiers)
        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                illuminated = true,
                accentBrush = Brush.linearGradient(
                    listOf(SunsetOrange, CyberMagenta, NeonPurple, HoloCyan)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0x55FF7A1A),
                                    Color(0x33A259FF),
                                    Color(0x4400F0FF)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlitchStatusBadge(label = "PRIMARY HUB", color = SunsetOrange)
                                GlitchStatusBadge(
                                    label = if (primarySnap.isDaytime) "DAY" else "NIGHT",
                                    color = if (primarySnap.isDaytime) StatusApproved else HoloCyan
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = primary.country,
                                style = MaterialTheme.typography.titleSmall,
                                color = SunsetOrange
                            )
                            Text(
                                text = primary.city,
                                style = MaterialTheme.typography.displayMedium,
                                color = ChromeWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = primarySnap.timeHhMm,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = ChromeWhite
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(
                                    modifier = Modifier.padding(bottom = 6.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = primarySnap.amPm,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = SunsetOrange
                                    )
                                    Text(
                                        text = ":${primarySnap.seconds}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = HoloCyan
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${primarySnap.dateLabel}  •  ${primarySnap.utcOffset}${if (primarySnap.isDst) " • DST" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        NeonAnalogClock(
                            hour = primarySnap.hour24,
                            minute = primarySnap.minute,
                            second = primarySnap.second,
                            size = 96.dp,
                            ringColor = SunsetOrange,
                            secondColor = HoloCyan
                        )
                    }
                }
            }
        }

        // Secondary global hubs in exact requested order: London, Paris, New York, Tokyo, Dubai
        items(secondary, key = { it.hubCode }) { spec ->
            val snap = snapshotFor(spec, nowMs)
            val accent = when (spec.city) {
                "LONDON" -> ElectricBlue
                "PARIS" -> CyberMagenta
                "NEW YORK" -> HoloCyan
                "TOKYO" -> NeonPurple
                else -> SunsetOrange
            }
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                accentBrush = Brush.linearGradient(listOf(accent.copy(alpha = 0.75f), Color(0x44FFFFFF)))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        NeonAnalogClock(
                            hour = snap.hour24,
                            minute = snap.minute,
                            second = snap.second,
                            size = 52.dp,
                            ringColor = accent,
                            secondColor = ChromeWhite
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = spec.city,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChromeWhite
                                )
                                GlitchStatusBadge(label = spec.hubCode, color = accent)
                            }
                            Text(
                                text = "${spec.country}  •  ${snap.utcOffset}${if (snap.isDst) " • DST" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                            Text(
                                text = snap.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = snap.timeHhMm,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = ChromeWhite
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = snap.amPm,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = accent,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Text(
                            text = ":${snap.seconds}  ${if (snap.isDaytime) "☀" else "☾"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (snap.isDaytime) SunsetOrange else HoloCyan
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun NeonAnalogClock(
    hour: Int,
    minute: Int,
    second: Int,
    size: Dp,
    ringColor: Color,
    secondColor: Color
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF1A132F)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f

            drawCircle(
                color = ringColor.copy(alpha = 0.78f),
                radius = r - 3f,
                style = Stroke(width = 3f)
            )
            // Hour ticks
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val inner = r * if (i % 3 == 0) 0.76f else 0.84f
                val outer = r * 0.92f
                drawLine(
                    color = if (i % 3 == 0) ChromeWhite else ringColor.copy(alpha = 0.6f),
                    start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                    end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                    strokeWidth = if (i % 3 == 0) 2.5f else 1.5f,
                    cap = StrokeCap.Round
                )
            }
            // Hour hand
            val hourAngle = (((hour % 12) + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
            drawLine(
                color = ChromeWhite,
                start = Offset(cx, cy),
                end = Offset(
                    cx + (r * 0.48f * cos(hourAngle)).toFloat(),
                    cy + (r * 0.48f * sin(hourAngle)).toFloat()
                ),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            // Minute hand
            val minAngle = ((minute + second / 60.0) * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = ringColor,
                start = Offset(cx, cy),
                end = Offset(
                    cx + (r * 0.68f * cos(minAngle)).toFloat(),
                    cy + (r * 0.68f * sin(minAngle)).toFloat()
                ),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Second hand
            val secAngle = (second * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = secondColor,
                start = Offset(cx, cy),
                end = Offset(
                    cx + (r * 0.76f * cos(secAngle)).toFloat(),
                    cy + (r * 0.76f * sin(secAngle)).toFloat()
                ),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawCircle(color = secondColor, radius = 3.5f, center = Offset(cx, cy))
        }
    }
}
