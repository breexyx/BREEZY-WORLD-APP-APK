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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MediaPreset
import com.example.data.MediaStorage
import com.example.data.VideoCategory
import com.example.data.VideoSourceType
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.components.presetDrawableRes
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
fun UploadEditScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    onSubmit: (
        title: String,
        description: String,
        category: VideoCategory,
        sourceType: VideoSourceType,
        videoUri: String,
        thumbnailUri: String?,
        thumbnailPreset: MediaPreset,
        durationLabel: String,
        publishImmediatelyAsAdmin: Boolean,
        onDone: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(VideoCategory.CYBERPUNK) }
    var sourceType by remember { mutableStateOf(VideoSourceType.LOCAL) }
    var remoteUrl by remember { mutableStateOf("") }
    var localVideoUri by remember { mutableStateOf<String?>(null) }
    var localThumbUri by remember { mutableStateOf<String?>(null) }
    var durationLabel by remember { mutableStateOf("00:00") }
    var selectedPreset by remember { mutableStateOf(MediaPreset.NEON) }
    var publishDirect by remember { mutableStateOf(isAdmin) }
    var isCopyingMedia by remember { mutableStateOf(false) }
    var uploadStage by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker for videos
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localError = null
            isCopyingMedia = true
            uploadStage = "Saving video persistently & generating thumbnail..."
            scope.launch {
                val res = MediaStorage.persistVideo(context, uri)
                isCopyingMedia = false
                res.onSuccess { asset ->
                    localVideoUri = asset.videoFileUri
                    durationLabel = asset.durationLabel
                    uploadStage = "Video ready (${asset.durationLabel}) — fill details & submit."
                    if (!asset.thumbnailFileUri.isNullOrBlank()) {
                        localThumbUri = asset.thumbnailFileUri
                    }
                }.onFailure { err ->
                    uploadStage = ""
                    localError = err.message ?: "Failed to save video on device."
                }
            }
        }
    }

    // Zero-permission Android Photo Picker for cover thumbnail
    val thumbPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingMedia = true
            scope.launch {
                val res = MediaStorage.persistImage(context, uri, subdir = "breezy_thumbs", prefix = "cover")
                isCopyingMedia = false
                res.onSuccess { localThumbUri = it }
                    .onFailure { localError = it.message ?: "Could not load thumbnail." }
            }
        }
    }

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
            Column {
                Text(
                    text = "UPLOAD YOUR EDIT",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChromeWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Videos persist securely and enter moderation before appearing in the public gallery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender
                )
                Spacer(Modifier.height(10.dp))
                PixelAccentBar(height = 3.dp)
            }
        }

        // Moderation policy notice
        item {
            GlassPanel(
                accentBrush = Brush.linearGradient(
                    listOf(if (isAdmin) StatusApproved else StatusPending, NeonPurple)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = if (isAdmin) StatusApproved else StatusPending,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdmin) "ADMIN VERIFIED CREATOR" else "APPROVAL REQUIRED",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isAdmin) StatusApproved else StatusPending
                        )
                        Text(
                            text = if (isAdmin) {
                                "Toggle below to publish straight to EDITS or send to the review queue."
                            } else {
                                "All user-submitted edits remain private until approved by the administrator."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeWhite.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        // Video Source Selector
        item {
            GlassPanel(illuminated = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "VIDEO SOURCE",
                        style = MaterialTheme.typography.titleSmall,
                        color = HoloCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = sourceType == VideoSourceType.LOCAL,
                            onClick = { sourceType = VideoSourceType.LOCAL },
                            label = { Text("DEVICE FILE", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Filled.VideoFile, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HoloCyan.copy(alpha = 0.25f),
                                selectedLabelColor = ChromeWhite,
                                selectedLeadingIconColor = HoloCyan
                            ),
                            modifier = Modifier.testTag("upload_source_local")
                        )
                        FilterChip(
                            selected = sourceType == VideoSourceType.REMOTE_URL,
                            onClick = { sourceType = VideoSourceType.REMOTE_URL },
                            label = { Text("HTTPS URL", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Filled.Link, null, Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberMagenta.copy(alpha = 0.25f),
                                selectedLabelColor = ChromeWhite,
                                selectedLeadingIconColor = CyberMagenta
                            ),
                            modifier = Modifier.testTag("upload_source_url")
                        )
                    }

                    if (sourceType == VideoSourceType.LOCAL) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1E1635))
                                .border(
                                    1.dp,
                                    if (localVideoUri != null) StatusApproved else HoloCyan.copy(alpha = 0.6f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = !isCopyingMedia) {
                                    videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                }
                                .padding(18.dp)
                                .testTag("pick_video_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCopyingMedia) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(Modifier.size(20.dp), color = HoloCyan, strokeWidth = 2.dp)
                                    Text("Saving video persistently...", color = HoloCyan, style = MaterialTheme.typography.bodyMedium)
                                }
                            } else if (localVideoUri != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = StatusApproved)
                                    Column {
                                        Text(
                                            text = "VIDEO READY ($durationLabel)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StatusApproved
                                        )
                                        Text(
                                            text = "Tap to replace selected video",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedLavender
                                        )
                                    }
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudUpload,
                                        contentDescription = stringResource(R.string.cd_pick_video),
                                        tint = HoloCyan,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "PICK VIDEO FROM GALLERY",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChromeWhite
                                    )
                                    Text(
                                        text = "Zero-permission Photo Picker • stored locally",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedLavender
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = remoteUrl,
                            onValueChange = { remoteUrl = it },
                            label = { Text("Direct Video URL (https://...mp4)") },
                            placeholder = { Text("https://example.com/my-edit.mp4", color = MutedLavender) },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_url_input")
                        )
                    }
                }
            }
        }

        // Metadata fields
        item {
            GlassPanel {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "EDIT DETAILS",
                        style = MaterialTheme.typography.titleSmall,
                        color = SunsetOrange
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text("Title (2–80 chars)") },
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_title_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(400) },
                        label = { Text("Description / Credits (optional)") },
                        minLines = 3,
                        maxLines = 5,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_description_input")
                    )

                    Text(
                        text = "STYLE CATEGORY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedLavender
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoCategory.entries) { cat ->
                            val selected = cat == category
                            FilterChip(
                                selected = selected,
                                onClick = { category = cat },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberMagenta.copy(alpha = 0.28f),
                                    selectedLabelColor = ChromeWhite
                                )
                            )
                        }
                    }

                    // Cover thumbnail preview & picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MediaThumbnail(
                            uri = localThumbUri,
                            presetKey = selectedPreset.key,
                            contentDescription = "Edit cover preview",
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, HoloCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "COVER ART",
                                style = MaterialTheme.typography.labelMedium,
                                color = HoloCyan
                            )
                            OutlinedButton(
                                onClick = {
                                    thumbPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.Image, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "CUSTOM COVER",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MediaPreset.entries) { preset ->
                            val active = preset == selectedPreset && localThumbUri == null
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (active) 2.dp else 1.dp,
                                        color = if (active) HoloCyan else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedPreset = preset
                                        localThumbUri = null
                                    }
                                    .padding(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(presetDrawableRes(preset.key)),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 74.dp, height = 46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) HoloCyan else MutedLavender
                                )
                            }
                        }
                    }

                    if (isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Publish Immediately (Admin)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChromeWhite
                                )
                                Text(
                                    text = "Skip pending queue for official drops",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender
                                )
                            }
                            Switch(
                                checked = publishDirect,
                                onCheckedChange = { publishDirect = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = StatusApproved)
                            )
                        }
                    }
                }
            }
        }

        if (isCopyingMedia || isBusy || uploadStage.isNotBlank()) {
            item {
                GlassPanel(
                    accentBrush = Brush.linearGradient(
                        listOf(
                            if (isBusy || isCopyingMedia) HoloCyan else StatusApproved,
                            NeonPurple
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    isCopyingMedia -> "PROCESSING MEDIA"
                                    isBusy -> "UPLOADING TO QUEUE"
                                    else -> "SUBMISSION STATUS"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isBusy || isCopyingMedia) HoloCyan else StatusApproved
                            )
                            GlitchStatusBadge(
                                label = if (isAdmin && publishDirect) "DIRECT LIVE" else "PENDING APPROVAL",
                                color = if (isAdmin && publishDirect) StatusApproved else StatusPending
                            )
                        }
                        if (isCopyingMedia || isBusy) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = HoloCyan,
                                trackColor = Color(0xFF1D1533)
                            )
                        }
                        Text(
                            text = when {
                                isBusy -> "Submitting your edit metadata & status to Firebase..."
                                uploadStage.isNotBlank() -> uploadStage
                                else -> "Ready to submit."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ChromeWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        if (localError != null) {
            item {
                GlitchStatusBadge(label = localError ?: "", color = StatusRejected)
            }
        }

        item {
            NeonPulseButton(
                text = when {
                    isBusy -> "SUBMITTING..."
                    isAdmin && publishDirect -> "PUBLISH TO EDITS"
                    else -> stringResource(R.string.action_submit_edit)
                },
                enabled = !isBusy && !isCopyingMedia,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_video_button"),
                onClick = {
                    val chosenUri = if (sourceType == VideoSourceType.LOCAL) localVideoUri else remoteUrl.trim()
                    when {
                        title.trim().length < 2 -> localError = "Enter a title (at least 2 characters)."
                        chosenUri.isNullOrBlank() -> localError = "Select a video file or enter an HTTPS video URL."
                        sourceType == VideoSourceType.REMOTE_URL &&
                            !chosenUri.startsWith("https://", ignoreCase = true) -> {
                            localError = "Video URL must begin with https://"
                        }
                        else -> {
                            localError = null
                            onSubmit(
                                title.trim(),
                                description.trim(),
                                category,
                                sourceType,
                                chosenUri,
                                localThumbUri,
                                selectedPreset,
                                if (sourceType == VideoSourceType.LOCAL) durationLabel else "STREAM",
                                isAdmin && publishDirect
                            ) {
                                title = ""
                                description = ""
                                remoteUrl = ""
                                localVideoUri = null
                                localThumbUri = null
                                durationLabel = "00:00"
                            }
                        }
                    }
                }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
