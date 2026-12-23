package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VideoEdit
import com.example.ui.components.BreezyWorldLogo
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.data.WorldClockFormatter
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

@Composable
fun HomeScreen(
    username: String,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    approvedVideos: List<VideoEdit>,
    pendingAdminCount: Int,
    logoRefreshKey: Int,
    onNavigateEdits: () -> Unit,
    onNavigateUpload: () -> Unit,
    onNavigateClock: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onOpenCreator: (creatorId: String, username: String) -> Unit = { _, _ -> },
    onPlayVideo: (VideoEdit) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var logoReplayKey by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val algiersClock = remember(nowMs) {
        WorldClockFormatter.formatAlgiers12Hour(nowMs)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Immersive pixel-art hero environment with BREEZY WORLD original logo
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(332.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(HoloCyan, NeonPurple, CyberMagenta, SunsetOrange)),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_cyber_city),
                    contentDescription = "Futuristic pixel-art city backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x99161028),
                                    Color(0xCC1A1332),
                                    Color(0xEE1A1230)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlitchStatusBadge(
                            label = when {
                                isAdmin -> "ADMIN ACTIVE"
                                isSignedIn -> "HEY @$username".take(18).uppercase()
                                else -> "PUBLIC UNIVERSE"
                            },
                            color = if (isAdmin) SunsetOrange else HoloCyan
                        )
                        GlitchStatusBadge(
                            label = "DZ $algiersClock",
                            color = StatusApproved
                        )
                    }

                    BreezyWorldLogo(
                        size = 184.dp,
                        animated = true,
                        showGlowRing = true,
                        playEntranceAnimation = true,
                        logoRefreshKey = logoRefreshKey,
                        replayTrigger = logoReplayKey,
                        modifier = Modifier
                            .clip(RoundedCornerShape(92.dp))
                            .clickable { logoReplayKey++ }
                            .testTag("home_hero_logo")
                    )

                    NeonPulseButton(
                        text = stringResource(R.string.action_enter_world),
                        onClick = onNavigateEdits,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_enter_world_button"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF140D24),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }

        item {
            PixelAccentBar(height = 4.dp)
        }

        // Welcome introduction card
        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                accentBrush = Brush.linearGradient(listOf(NeonPurple, HoloCyan))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "WELCOME TO BREEZY WORLD",
                        style = MaterialTheme.typography.titleSmall,
                        color = HoloCyan
                    )
                    Text(
                        text = "A futuristic street-art and cyberpunk universe for video edits, digital expression, and live global timezones synced from Algeria.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChromeWhite.copy(alpha = 0.90f)
                    )
                }
            }
        }

        // Floating interactive quick-portal grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PORTAL ZONES",
                    style = MaterialTheme.typography.titleSmall,
                    color = HoloCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTile(
                        title = "EDITS",
                        subtitle = "${approvedVideos.size} LIVE",
                        icon = Icons.Filled.Movie,
                        accent = CyberMagenta,
                        onClick = onNavigateEdits,
                        modifier = Modifier.weight(1f).testTag("portal_edits_tile")
                    )
                    PortalTile(
                        title = "UPLOAD",
                        subtitle = "DROP EDIT",
                        icon = Icons.Filled.CloudUpload,
                        accent = SunsetOrange,
                        onClick = onNavigateUpload,
                        modifier = Modifier.weight(1f).testTag("portal_upload_tile")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTile(
                        title = "CLOCK",
                        subtitle = "6 HUBS",
                        icon = Icons.Filled.Schedule,
                        accent = HoloCyan,
                        onClick = onNavigateClock,
                        modifier = Modifier.weight(1f).testTag("portal_clock_tile")
                    )
                    PortalTile(
                        title = "PROFILE",
                        subtitle = "IDENTITY",
                        icon = Icons.Filled.Person,
                        accent = NeonPurple,
                        onClick = onNavigateProfile,
                        modifier = Modifier.weight(1f).testTag("portal_profile_tile")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTile(
                        title = "ABOUT",
                        subtitle = "LOGO & LORE",
                        icon = Icons.Filled.Info,
                        accent = ElectricBlue,
                        onClick = onNavigateAbout,
                        modifier = Modifier.weight(1f).testTag("portal_about_tile")
                    )
                    if (isAdmin) {
                        PortalTile(
                            title = "ADMIN",
                            subtitle = "$pendingAdminCount PENDING",
                            icon = Icons.Filled.AdminPanelSettings,
                            accent = StatusApproved,
                            onClick = onNavigateAdmin,
                            modifier = Modifier.weight(1f).testTag("portal_admin_tile")
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Featured Approved Drops Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FEATURED DROPS",
                    style = MaterialTheme.typography.titleSmall,
                    color = SunsetOrange
                )
                Text(
                    text = "VIEW ALL →",
                    style = MaterialTheme.typography.labelMedium,
                    color = HoloCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onNavigateEdits)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        if (approvedVideos.isEmpty()) {
            item {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentBrush = Brush.linearGradient(listOf(NeonPurple, SunsetOrange))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_edit_thumb_neon),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "The stage is ready.",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChromeWhite
                            )
                            Text(
                                text = "Upload the first BREEZY WORLD edit to appear here once approved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedLavender
                            )
                        }
                    }
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(approvedVideos.take(6), key = { it.id }) { video ->
                        GlassPanel(
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onPlayVideo(video) },
                            illuminated = true
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 10f)
                                ) {
                                    MediaThumbnail(
                                        uri = video.thumbnailUri,
                                        presetKey = video.thumbnailPreset,
                                        contentDescription = video.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x441B1330)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayCircleFilled,
                                            contentDescription = "Play ${video.title}",
                                            tint = ChromeWhite.copy(alpha = 0.92f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                    GlitchStatusBadge(
                                        label = video.category,
                                        color = HoloCyan,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    )
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChromeWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "@${video.creatorUsername} • ${video.durationLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HoloCyan,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .clickable {
                                                onOpenCreator(video.creatorId, video.creatorUsername)
                                            }
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Creative studio workspace banner
        item {
            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onNavigateClock),
                accentBrush = Brush.linearGradient(listOf(HoloCyan, CyberMagenta))
            ) {
                Box(modifier = Modifier.height(148.dp)) {
                    Image(
                        painter = painterResource(R.drawable.img_studio_atmosphere),
                        contentDescription = "Creative editing loft atmosphere",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xDF1E1635), Color(0x88241A45), Color(0x331E1635))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "PRIMARY HUB • ALGERIA",
                            style = MaterialTheme.typography.labelMedium,
                            color = SunsetOrange
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = algiersClock,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = ChromeWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Algiers • London • Paris • NY • Tokyo • Dubai",
                            style = MaterialTheme.typography.bodySmall,
                            color = HoloCyan
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PortalTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        illuminated = true,
        accentBrush = Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), Color(0x55FFFFFF)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.20f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ChromeWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}
