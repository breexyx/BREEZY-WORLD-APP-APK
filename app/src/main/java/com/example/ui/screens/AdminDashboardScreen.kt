package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaPreset
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoEdit
import com.example.data.VideoStatus
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.PixelAccentBar
import com.example.ui.components.statusColor
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    currentAdminUid: String,
    adminVideosState: UiState<List<VideoEdit>>,
    adminUsersState: UiState<List<UserProfile>>,
    onPlayVideo: (VideoEdit) -> Unit,
    onModerate: (video: VideoEdit, status: VideoStatus, note: String) -> Unit,
    onDelete: (VideoEdit) -> Unit,
    onRemoveUser: (UserProfile) -> Unit
) {
    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassPanel(
                accentBrush = Brush.linearGradient(listOf(StatusRejected, SunsetOrange))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlitchStatusBadge(label = "ACCESS DENIED", color = StatusRejected)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "This private moderation vault is restricted to the BREEZY WORLD administrator.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChromeWhite
                    )
                }
            }
        }
        return
    }

    var filterTab by remember { mutableStateOf("PENDING") }
    var rejectingTarget by remember { mutableStateOf<VideoEdit?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    if (rejectingTarget != null) {
        val target = rejectingTarget!!
        AlertDialog(
            onDismissRequest = { rejectingTarget = null },
            containerColor = GlassPlum,
            title = {
                Text("Reject Submission", color = ChromeWhite, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Add an optional review note for \"${target.title}\":",
                        color = MutedLavender,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it.take(240) },
                        label = { Text("Reason (optional)") },
                        singleLine = false,
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onModerate(target, VideoStatus.REJECTED, rejectReason)
                        rejectReason = ""
                        rejectingTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRejected)
                ) {
                    Text("REJECT", color = ChromeWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingTarget = null }) {
                    Text("CANCEL", color = HoloCyan)
                }
            }
        )
    }

    val allVideos = (adminVideosState as? UiState.Success)?.data ?: emptyList()
    val pendingCount = allVideos.count { it.status == VideoStatus.PENDING.name }
    val approvedCount = allVideos.count { it.status == VideoStatus.APPROVED.name }
    val rejectedCount = allVideos.count { it.status == VideoStatus.REJECTED.name }

    val filtered = remember(allVideos, filterTab) {
        if (filterTab == "ALL") allVideos
        else allVideos.filter { it.status == filterTab }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ADMIN VAULT",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChromeWhite
                    )
                    GlitchStatusBadge(label = "PRIVATE", color = StatusApproved)
                }
                Text(
                    text = "Approve, reject, preview, and manage all community submissions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender
                )
                Spacer(Modifier.height(10.dp))
                PixelAccentBar(height = 3.dp)
            }
        }

        // KPI Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("PENDING", "$pendingCount", StatusPending, Modifier.weight(1f))
                StatChip("APPROVED", "$approvedCount", StatusApproved, Modifier.weight(1f))
                StatChip("REJECTED", "$rejectedCount", StatusRejected, Modifier.weight(1f))
            }
        }

        // Filter Tabs (including USERS management tab!)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("PENDING", "APPROVED", "REJECTED", "ALL", "USERS")) { tab ->
                    FilterChip(
                        selected = filterTab == tab,
                        onClick = { filterTab = tab },
                        label = { Text(tab, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.35f),
                            selectedLabelColor = ChromeWhite
                        ),
                        modifier = Modifier.testTag("admin_tab_${tab.lowercase()}")
                    )
                }
            }
        }

        if (filterTab == "USERS") {
            when (adminUsersState) {
                is UiState.Loading -> {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = HoloCyan)
                        }
                    }
                }
                is UiState.Error -> {
                    item { Text(adminUsersState.message, color = StatusRejected, style = MaterialTheme.typography.bodyMedium) }
                }
                is UiState.Success -> {
                    val users = adminUsersState.data
                    if (users.isEmpty()) {
                        item {
                            GlassPanel {
                                Text(
                                    text = "No registered user profiles found.",
                                    color = MutedLavender,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(users, key = { it.userId.ifBlank { it.id } }) { profile ->
                            val subCount = allVideos.count { it.creatorId == profile.userId }
                            val isSelf = profile.userId == currentAdminUid
                            GlassPanel {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    MediaThumbnail(
                                        uri = profile.avatarUrl.takeIf { it.isNotBlank() },
                                        presetKey = if (profile.avatarPreset == "custom") MediaPreset.NEON.key else profile.avatarPreset,
                                        contentDescription = profile.username,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = profile.displayName.ifBlank { profile.username },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ChromeWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            GlitchStatusBadge(
                                                label = profile.role,
                                                color = if (profile.role == "ADMIN") SunsetOrange else HoloCyan
                                            )
                                        }
                                        Text(
                                            text = "@${profile.username}  •  $subCount submissions",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedLavender
                                        )
                                        if (profile.bio.isNotBlank()) {
                                            Text(
                                                text = profile.bio,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ChromeWhite.copy(alpha = 0.78f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (!isSelf) {
                                        IconButton(onClick = { onRemoveUser(profile) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Remove user profile", tint = StatusRejected)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else when (adminVideosState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HoloCyan)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Text(adminVideosState.message, color = StatusRejected, style = MaterialTheme.typography.bodyMedium)
                }
            }

            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        GlassPanel {
                            Text(
                                text = "No submissions in $filterTab queue.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { video ->
                        GlassPanel(illuminated = video.status == VideoStatus.PENDING.name) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    MediaThumbnail(
                                        uri = video.thumbnailUri,
                                        presetKey = video.thumbnailPreset,
                                        contentDescription = video.title,
                                        modifier = Modifier
                                            .size(width = 88.dp, height = 62.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            GlitchStatusBadge(label = video.status, color = statusColor(video.status))
                                            GlitchStatusBadge(label = video.category, color = HoloCyan)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChromeWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "@${video.creatorUsername} • ${video.videoSourceType} • ${video.durationLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedLavender
                                        )
                                    }
                                }

                                if (video.description.isNotBlank()) {
                                    Text(
                                        text = video.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChromeWhite.copy(alpha = 0.85f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onPlayVideo(video) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("PLAY", style = MaterialTheme.typography.labelMedium)
                                    }

                                    if (video.status != VideoStatus.APPROVED.name) {
                                        Button(
                                            onClick = {
                                                onModerate(video, VideoStatus.APPROVED, "Approved for BREEZY WORLD")
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusApproved,
                                                contentColor = Color(0xFF0A241A)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("admin_approve_${video.id}")
                                        ) {
                                            Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("OK", style = MaterialTheme.typography.labelMedium)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onModerate(video, VideoStatus.PENDING, "Returned for review") },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Restore, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("HOLD", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }

                                    if (video.status != VideoStatus.REJECTED.name) {
                                        IconButton(
                                            onClick = {
                                                rejectReason = ""
                                                rejectingTarget = video
                                            }
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Reject", tint = SunsetOrange)
                                        }
                                    }

                                    IconButton(onClick = { onDelete(video) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = StatusRejected)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassPanel(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        accentBrush = Brush.linearGradient(listOf(color.copy(alpha = 0.7f), Color(0x33FFFFFF)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = ChromeWhite)
        }
    }
}
