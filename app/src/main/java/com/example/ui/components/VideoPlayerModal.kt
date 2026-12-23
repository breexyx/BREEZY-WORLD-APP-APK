package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.VideoEdit
import com.example.data.VideoStatus
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange

@Composable
fun VideoPlayerModal(
    video: VideoEdit,
    isLiked: Boolean,
    isAdmin: Boolean,
    onToggleLike: () -> Unit,
    onOpenCreator: ((creatorId: String, username: String) -> Unit)? = null,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    DisposableEffect(video.videoUri) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD9161028))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                illuminated = true,
                accentBrush = Brush.linearGradient(
                    listOf(HoloCyan, NeonPurple, CyberMagenta, SunsetOrange)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                                GlitchStatusBadge(
                                    label = video.category,
                                    color = HoloCyan
                                )
                                GlitchStatusBadge(
                                    label = video.status,
                                    color = statusColor(video.status)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = ChromeWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_video_player_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_close_player),
                                tint = ChromeWhite
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Video playback viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF140F24))
                            .border(
                                1.dp,
                                HoloCyan.copy(alpha = 0.45f),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playbackError == null) {
                            val localMissing = remember(video.videoUri) {
                                if (video.videoUri.startsWith("file://")) {
                                    val path = Uri.parse(video.videoUri).path
                                    path.isNullOrBlank() || !java.io.File(path).exists()
                                } else {
                                    false
                                }
                            }
                            if (localMissing) {
                                isBuffering = false
                                playbackError = "This clip is stored on the uploader's device. Use an HTTPS MP4 URL for playback across multiple devices."
                            } else {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            val controller = MediaController(ctx)
                                            controller.setAnchorView(this)
                                            setMediaController(controller)
                                            setOnPreparedListener { mp ->
                                                isBuffering = false
                                                mp.isLooping = true
                                                start()
                                            }
                                            setOnErrorListener { _, what, extra ->
                                                isBuffering = false
                                                playbackError = "Cannot play stream (code $what/$extra). Verify the video file exists on this device or use a direct HTTPS MP4 URL."
                                                true
                                            }
                                            setVideoURI(Uri.parse(video.videoUri))
                                            videoViewRef = this
                                        }
                                    }
                                )
                            }
                        }

                        if (isBuffering && playbackError == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x8818122B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = HoloCyan,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "LOADING STREAM...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HoloCyan
                                    )
                                }
                            }
                        }

                        if (playbackError != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VideocamOff,
                                    contentDescription = null,
                                    tint = SunsetOrange,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = playbackError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        playbackError = null
                                        isBuffering = true
                                    }
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("RETRY", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "BY @${video.creatorUsername.uppercase()}  •  ${video.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HoloCyan,
                        modifier = if (onOpenCreator != null) {
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenCreator(video.creatorId, video.creatorUsername) }
                                .padding(vertical = 4.dp)
                        } else {
                            Modifier
                        }
                    )

                    if (video.description.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = video.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChromeWhite.copy(alpha = 0.90f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (video.moderationNote.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "REVIEW NOTE: ${video.moderationNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SunsetOrange
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (video.status == VideoStatus.APPROVED.name) {
                            OutlinedButton(
                                onClick = onToggleLike,
                                modifier = Modifier.testTag("player_like_button")
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_like_video),
                                    tint = if (isLiked) CyberMagenta else ChromeWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${video.likesCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChromeWhite
                                )
                            }
                        } else {
                            Text(
                                text = if (video.status == VideoStatus.PENDING.name) "PENDING REVIEW" else "NOT PUBLIC",
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor(video.status)
                            )
                        }

                        if (isAdmin && onApprove != null && onReject != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (video.status != VideoStatus.REJECTED.name) {
                                    OutlinedButton(
                                        onClick = onReject,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected)
                                    ) {
                                        Text("REJECT", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (video.status != VideoStatus.APPROVED.name) {
                                    Button(
                                        onClick = onApprove,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = StatusApproved,
                                            contentColor = Color(0xFF0A241A)
                                        )
                                    ) {
                                        Text("APPROVE", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
