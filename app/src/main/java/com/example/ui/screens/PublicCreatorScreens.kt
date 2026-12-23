package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MediaPreset
import com.example.data.PublicCreatorProfile
import com.example.data.UiState
import com.example.data.VideoEdit
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SunsetOrange

/**
 * Publicly viewable showcase profile for any BREEZY WORLD creator.
 * Displays only non-sensitive metadata and their APPROVED public video edits.
 */
@Composable
fun PublicCreatorProfileScreen(
    creatorId: String,
    fallbackUsername: String,
    publicProfilesState: UiState<List<PublicCreatorProfile>>,
    approvedVideos: List<VideoEdit>,
    onBack: () -> Unit,
    onPlayVideo: (VideoEdit) -> Unit
) {
    BackHandler { onBack() }

    val profiles = (publicProfilesState as? UiState.Success)?.data ?: emptyList()
    val profile = profiles.firstOrNull { it.userId == creatorId || it.id == creatorId }
    val creatorVideos = approvedVideos.filter { it.creatorId == creatorId }
    val displayTitle = profile?.displayName?.ifBlank { profile.username }
        ?: fallbackUsername.ifBlank { "Creator" }
    val handle = profile?.username?.ifBlank { fallbackUsername }
        ?: fallbackUsername.ifBlank { "creator" }
    val totalLikes = creatorVideos.sumOf { it.likesCount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("public_profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ChromeWhite
                    )
                }
                GlitchStatusBadge(label = "CREATOR PROFILE", color = HoloCyan)
                Spacer(Modifier.size(48.dp))
            }
            PixelAccentBar(height = 3.dp)
        }

        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                illuminated = true,
                accentBrush = Brush.linearGradient(listOf(HoloCyan, NeonPurple, CyberMagenta))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MediaThumbnail(
                        uri = profile?.avatarUrl?.takeIf { it.isNotBlank() },
                        presetKey = if (profile?.avatarPreset == "custom" || profile?.avatarPreset.isNullOrBlank()) {
                            creatorVideos.firstOrNull()?.creatorAvatarPreset?.takeIf { it != "custom" }
                                ?: MediaPreset.NEON.key
                        } else {
                            profile!!.avatarPreset
                        },
                        contentDescription = displayTitle,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                Brush.linearGradient(listOf(HoloCyan, CyberMagenta, SunsetOrange)),
                                CircleShape
                            )
                    )
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChromeWhite,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "@$handle",
                        style = MaterialTheme.typography.labelMedium,
                        color = HoloCyan
                    )
                    if (!profile?.bio.isNullOrBlank()) {
                        Text(
                            text = profile!!.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1D1533))
                                .border(1.dp, HoloCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${creatorVideos.size}", style = MaterialTheme.typography.titleLarge, color = HoloCyan)
                                Text("APPROVED", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1D1533))
                                .border(1.dp, CyberMagenta.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalLikes", style = MaterialTheme.typography.titleLarge, color = CyberMagenta)
                                Text("LIKES", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "PUBLIC EDITS BY @$handle".uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = SunsetOrange
            )
        }

        if (creatorVideos.isEmpty()) {
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No approved public edits yet from @$handle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(creatorVideos, key = { it.id }) { video ->
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onPlayVideo(video) },
                    illuminated = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(116.dp)
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(12.dp))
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
                                    contentDescription = stringResource(R.string.cd_play_video),
                                    tint = ChromeWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            GlitchStatusBadge(label = video.category, color = HoloCyan)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChromeWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${video.durationLabel}  •  ${video.likesCount} likes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

/**
 * Shown on the UPLOAD tab when a public visitor is signed out.
 * Never pops up automatically while browsing — only appears when choosing Upload.
 */
@Composable
fun GuestUploadPromptScreen(
    onOpenLogin: () -> Unit,
    onBrowseEdits: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            illuminated = true,
            accentBrush = Brush.linearGradient(listOf(SunsetOrange, CyberMagenta, HoloCyan))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SunsetOrange.copy(alpha = 0.20f))
                        .border(1.5.dp, SunsetOrange, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = null,
                        tint = SunsetOrange,
                        modifier = Modifier.size(30.dp)
                    )
                }
                GlitchStatusBadge(label = "CREATOR ACCOUNT", color = HoloCyan)
                Text(
                    text = "UPLOAD YOUR EDIT",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChromeWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Sign in or register to submit videos for admin review and publish your creator profile. Browsing and watching approved edits is always free.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                NeonPulseButton(
                    text = "LOGIN / REGISTER",
                    onClick = onOpenLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_upload_login_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = Color(0xFF140D24),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
                Text(
                    text = "CONTINUE BROWSING EDITS →",
                    style = MaterialTheme.typography.labelMedium,
                    color = HoloCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBrowseEdits)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/**
 * Shown on the PROFILE tab when a public visitor is signed out:
 * Lets visitors browse public creator profiles freely, with an optional LOGIN / REGISTER card.
 */
@Composable
fun GuestProfileDirectoryScreen(
    publicProfilesState: UiState<List<PublicCreatorProfile>>,
    approvedVideos: List<VideoEdit>,
    onOpenLogin: () -> Unit,
    onOpenCreator: (creatorId: String, username: String) -> Unit
) {
    val profiles = (publicProfilesState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "CREATORS",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChromeWhite
                )
                Text(
                    text = "Explore public creator profiles or sign in to create your own",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender
                )
                Spacer(Modifier.height(8.dp))
                PixelAccentBar(height = 3.dp)
            }
        }

        item {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                illuminated = true,
                accentBrush = Brush.linearGradient(listOf(HoloCyan, NeonPurple, CyberMagenta))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "YOUR PERSONAL PROFILE",
                        style = MaterialTheme.typography.titleSmall,
                        color = HoloCyan
                    )
                    Text(
                        text = "Create or sign in to your account to customize your username, display name, avatar, bio, and track your video submissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender
                    )
                    NeonPulseButton(
                        text = "LOGIN / REGISTER",
                        onClick = onOpenLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_profile_login_button"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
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
            Text(
                text = "PUBLIC CREATOR PROFILES",
                style = MaterialTheme.typography.titleSmall,
                color = SunsetOrange
            )
        }

        if (profiles.isEmpty()) {
            // Also derive creators from approved videos if profiles haven't synced yet
            val derivedCreators = approvedVideos
                .groupBy { it.creatorId }
                .entries
                .toList()
            if (derivedCreators.isEmpty()) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No public creator profiles yet. Sign in to claim your creator handle!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(derivedCreators, key = { it.key }) { (creatorId, vids) ->
                    val sample = vids.first()
                    CreatorDirectoryCard(
                        displayName = sample.creatorUsername,
                        handle = sample.creatorUsername,
                        bio = "${vids.size} approved public edit${if (vids.size == 1) "" else "s"}",
                        avatarUrl = null,
                        avatarPreset = sample.creatorAvatarPreset,
                        approvedCount = vids.size,
                        onClick = { onOpenCreator(creatorId, sample.creatorUsername) }
                    )
                }
            }
        } else {
            items(profiles, key = { it.userId.ifBlank { it.id } }) { creator ->
                val count = approvedVideos.count { it.creatorId == creator.userId }
                CreatorDirectoryCard(
                    displayName = creator.displayName.ifBlank { creator.username },
                    handle = creator.username,
                    bio = creator.bio,
                    avatarUrl = creator.avatarUrl.takeIf { it.isNotBlank() },
                    avatarPreset = creator.avatarPreset,
                    approvedCount = count,
                    onClick = { onOpenCreator(creator.userId, creator.username) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CreatorDirectoryCard(
    displayName: String,
    handle: String,
    bio: String,
    avatarUrl: String?,
    avatarPreset: String,
    approvedCount: Int,
    onClick: () -> Unit
) {
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MediaThumbnail(
                uri = avatarUrl,
                presetKey = if (avatarPreset == "custom" || avatarPreset.isBlank()) MediaPreset.NEON.key else avatarPreset,
                contentDescription = displayName,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, HoloCyan.copy(alpha = 0.7f), CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ChromeWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "@$handle",
                    style = MaterialTheme.typography.labelSmall,
                    color = HoloCyan
                )
                if (bio.isNotBlank()) {
                    Text(
                        text = bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            GlitchStatusBadge(label = "$approvedCount EDITS", color = SunsetOrange)
        }
    }
}
