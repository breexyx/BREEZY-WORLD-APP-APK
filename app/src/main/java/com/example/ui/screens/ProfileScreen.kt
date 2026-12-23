package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MediaPreset
import com.example.data.MediaStorage
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoEdit
import com.example.data.VideoStatus
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.components.presetDrawableRes
import com.example.ui.components.statusColor
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile?>,
    submissionsState: UiState<List<VideoEdit>>,
    userEmail: String?,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveProfile: (username: String, displayName: String, bio: String, avatarPreset: String, avatarUrl: String?) -> Unit,
    onPlayVideo: (VideoEdit) -> Unit,
    onDeleteSubmission: (VideoEdit) -> Unit,
    onNavigateAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val loadedProfile = (profileState as? UiState.Success)?.data
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var avatarPreset by remember { mutableStateOf(MediaPreset.NEON.key) }
    var customAvatarUri by remember { mutableStateOf<String?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(loadedProfile?.userId, loadedProfile?.username, loadedProfile?.displayName, loadedProfile?.avatarUrl) {
        if (loadedProfile != null && !initialized) {
            username = loadedProfile.username
            displayName = loadedProfile.displayName.ifBlank { loadedProfile.username }
            bio = loadedProfile.bio
            avatarPreset = loadedProfile.avatarPreset.ifBlank { MediaPreset.NEON.key }
            customAvatarUri = loadedProfile.avatarUrl.takeIf { it.isNotBlank() }
            initialized = true
        } else if (loadedProfile != null && customAvatarUri.isNullOrBlank() && loadedProfile.avatarUrl.isNotBlank()) {
            customAvatarUri = loadedProfile.avatarUrl
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = MediaStorage.persistImage(context, uri, subdir = "breezy_avatars", prefix = "av")
                res.onSuccess { savedUri ->
                    customAvatarUri = savedUri
                    avatarPreset = "custom"
                    isEditing = true
                }
            }
        }
    }

    val submissions = (submissionsState as? UiState.Success)?.data ?: emptyList()
    val approvedCount = submissions.count { it.status == VideoStatus.APPROVED.name }
    val pendingCount = submissions.count { it.status == VideoStatus.PENDING.name }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HoloCyan,
        unfocusedBorderColor = NeonPurple.copy(alpha = 0.55f),
        focusedTextColor = ChromeWhite,
        unfocusedTextColor = ChromeWhite,
        focusedContainerColor = GlassPlum.copy(alpha = 0.6f),
        unfocusedContainerColor = GlassPlum.copy(alpha = 0.4f),
        focusedLabelColor = HoloCyan,
        unfocusedLabelColor = MutedLavender
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("YOUR PROFILE", style = MaterialTheme.typography.headlineLarge, color = ChromeWhite)
                    if (!userEmail.isNullOrBlank()) {
                        Text(userEmail, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                    }
                }
                GlitchStatusBadge(
                    label = if (isAdmin) "ADMIN" else "CREATOR",
                    color = if (isAdmin) SunsetOrange else HoloCyan
                )
            }
            Spacer(Modifier.height(8.dp))
            PixelAccentBar(height = 3.dp)
        }

        // Profile identity card
        item {
            GlassPanel(illuminated = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_avatar_button")
                        ) {
                            MediaThumbnail(
                                uri = customAvatarUri,
                                presetKey = if (avatarPreset == "custom") MediaPreset.NEON.key else avatarPreset,
                                contentDescription = stringResource(R.string.cd_pick_avatar),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(
                                        2.dp,
                                        Brush.linearGradient(listOf(HoloCyan, CyberMagenta, SunsetOrange)),
                                        CircleShape
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(CyberMagenta)
                                    .border(1.5.dp, ChromeWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CameraAlt, null, tint = ChromeWhite, modifier = Modifier.size(14.dp))
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName.ifBlank { username.ifBlank { "Creator" } },
                                style = MaterialTheme.typography.titleLarge,
                                color = ChromeWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${username.ifBlank { "creator" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HoloCyan
                            )
                            if (bio.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { isEditing = !isEditing },
                            modifier = Modifier.testTag("toggle_edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit profile",
                                tint = if (isEditing) SunsetOrange else HoloCyan
                            )
                        }
                    }

                    // Stats strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("UPLOADS", "${submissions.size}", HoloCyan, Modifier.weight(1f))
                        ProfileStatBox("LIVE", "$approvedCount", StatusApproved, Modifier.weight(1f))
                        ProfileStatBox("PENDING", "$pendingCount", StatusPending, Modifier.weight(1f))
                    }

                    if (isEditing) {
                        Text("AVATAR PRESETS", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MediaPreset.entries) { preset ->
                                val selected = avatarPreset == preset.key && customAvatarUri.isNullOrBlank()
                                Image(
                                    painter = painterResource(presetDrawableRes(preset.key)),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) HoloCyan else Color(0x55FFFFFF),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            avatarPreset = preset.key
                                            customAvatarUri = null
                                        }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(50) },
                            label = { Text("Display Name") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_displayname_input")
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.take(30) },
                            label = { Text("Username (2–30 chars)") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_username_input")
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(200) },
                            label = { Text("Bio") },
                            minLines = 2,
                            maxLines = 3,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_bio_input")
                        )

                        NeonPulseButton(
                            text = if (isBusy) "SAVING..." else stringResource(R.string.action_save_profile),
                            enabled = !isBusy && username.trim().length >= 2,
                            onClick = {
                                onSaveProfile(username, displayName, bio, avatarPreset, customAvatarUri)
                                isEditing = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_profile_button")
                        )
                    } else {
                        OutlinedButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Edit, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("EDIT PROFILE", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onNavigateAdmin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusApproved,
                        contentColor = Color(0xFF0A241A)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_admin_dashboard_button")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, null)
                    Spacer(Modifier.width(8.dp))
                    Text("OPEN PRIVATE ADMIN DASHBOARD", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            Text("SUBMISSION HISTORY", style = MaterialTheme.typography.titleSmall, color = SunsetOrange)
        }

        when (submissionsState) {
            is UiState.Loading -> {
                item { Text("Loading your submissions...", color = MutedLavender, style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Error -> {
                item { Text(submissionsState.message, color = StatusRejected, style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Success -> {
                if (submissionsState.data.isEmpty()) {
                    item {
                        GlassPanel {
                            Text(
                                text = "You haven't uploaded any video edits yet. Head to UPLOAD to submit your first drop!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(submissionsState.data, key = { it.id }) { video ->
                        GlassPanel {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MediaThumbnail(
                                    uri = video.thumbnailUri,
                                    presetKey = video.thumbnailPreset,
                                    contentDescription = video.title,
                                    modifier = Modifier
                                        .size(width = 76.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    GlitchStatusBadge(label = video.status, color = statusColor(video.status))
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChromeWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (video.moderationNote.isNotBlank()) {
                                        Text(
                                            text = "Note: ${video.moderationNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SunsetOrange,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Column {
                                    IconButton(onClick = { onPlayVideo(video) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Preview", tint = HoloCyan)
                                    }
                                    if (video.status != VideoStatus.APPROVED.name || isAdmin) {
                                        IconButton(onClick = { onDeleteSubmission(video) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = StatusRejected)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_sign_out), style = MaterialTheme.typography.labelLarge)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1D1533))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedLavender)
        }
    }
}
