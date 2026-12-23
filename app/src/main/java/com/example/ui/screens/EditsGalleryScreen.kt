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
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UiState
import com.example.data.VideoCategory
import com.example.data.VideoEdit
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.MediaThumbnail
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange

@Composable
fun EditsGalleryScreen(
    videosState: UiState<List<VideoEdit>>,
    likedIds: Set<String>,
    onPlayVideo: (VideoEdit) -> Unit,
    onToggleLike: (VideoEdit) -> Unit,
    onOpenCreator: (creatorId: String, username: String) -> Unit = { _, _ -> },
    onNavigateUpload: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String>("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }

    val categories = remember { listOf("ALL") + VideoCategory.entries.map { it.name } }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PUBLIC EDITS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ChromeWhite
                    )
                    Text(
                        text = "Approved community drops only",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedLavender
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier.testTag("edits_toggle_layout_button")
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.Filled.ViewAgenda else Icons.Filled.GridView,
                            contentDescription = if (isGridView) "Switch to list view" else "Switch to grid view",
                            tint = HoloCyan
                        )
                    }
                    GlitchStatusBadge(label = "VERIFIED", color = StatusApproved)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text("Search title or creator...", color = MutedLavender)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = HoloCyan)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HoloCyan,
                    unfocusedBorderColor = NeonPurple.copy(alpha = 0.5f),
                    focusedTextColor = ChromeWhite,
                    unfocusedTextColor = ChromeWhite,
                    focusedContainerColor = GlassPlum.copy(alpha = 0.6f),
                    unfocusedContainerColor = GlassPlum.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edits_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberMagenta.copy(alpha = 0.30f),
                            selectedLabelColor = ChromeWhite,
                            containerColor = GlassPlum.copy(alpha = 0.6f),
                            labelColor = MutedLavender
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NeonPurple.copy(alpha = 0.4f),
                            selectedBorderColor = HoloCyan
                        )
                    )
                }
            }
        }

        PixelAccentBar(modifier = Modifier.padding(horizontal = 16.dp), height = 3.dp)

        when (videosState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HoloCyan)
                }
            }

            is UiState.Error -> {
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
                            Text(
                                text = "FEED SIGNAL LOST",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusRejected
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = videosState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChromeWhite
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                val filtered = remember(videosState.data, selectedCategory, searchQuery) {
                    videosState.data.filter { video ->
                        val catOk = selectedCategory == "ALL" || video.category == selectedCategory
                        val q = searchQuery.trim().lowercase()
                        val searchOk = q.isEmpty() ||
                            video.title.lowercase().contains(q) ||
                            video.creatorUsername.lowercase().contains(q)
                        catOk && searchOk
                    }
                }

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            illuminated = true
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_edit_thumb_arcade),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = if (videosState.data.isEmpty()) "NO APPROVED EDITS YET" else "NO MATCHES FOUND",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HoloCyan
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Submitted edits enter the admin review vault first. Once approved, they light up this public gallery.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLavender
                                )
                                Spacer(Modifier.height(16.dp))
                                NeonPulseButton(
                                    text = "UPLOAD YOUR EDIT",
                                    onClick = onNavigateUpload,
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.CloudUpload,
                                            contentDescription = null,
                                            tint = Color(0xFF140D24),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                } else if (isGridView) {
                    val rows = filtered.chunked(2)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { video ->
                                    val isLiked = likedIds.contains(video.id)
                                    GlassPanel(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onPlayVideo(video) }
                                            .testTag("video_grid_card_${video.id}"),
                                        illuminated = true
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(4f / 3f)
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
                                                        .background(Color(0x4D1B1330)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayCircleFilled,
                                                        contentDescription = stringResource(R.string.cd_play_video),
                                                        tint = ChromeWhite,
                                                        modifier = Modifier.size(36.dp)
                                                    )
                                                }
                                                GlitchStatusBadge(
                                                    label = video.durationLabel,
                                                    color = SunsetOrange,
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(6.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = video.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ChromeWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "@${video.creatorUsername}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = HoloCyan,
                                                    maxLines = 1,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .clickable {
                                                            onOpenCreator(video.creatorId, video.creatorUsername)
                                                        }
                                                        .padding(vertical = 2.dp)
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = video.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MutedLavender
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                            contentDescription = null,
                                                            tint = if (isLiked) CyberMagenta else MutedLavender,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(Modifier.width(3.dp))
                                                        Text("${video.likesCount}", style = MaterialTheme.typography.labelSmall, color = ChromeWhite)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(filtered, key = { it.id }) { video ->
                            val isLiked = likedIds.contains(video.id)
                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onPlayVideo(video) }
                                    .testTag("video_card_${video.id}"),
                                illuminated = true
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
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
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0x22000000), Color(0xAA1C1432))
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color(0x99261D46))
                                                    .border(
                                                        1.5.dp,
                                                        HoloCyan.copy(alpha = 0.85f),
                                                        RoundedCornerShape(16.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayCircleFilled,
                                                    contentDescription = stringResource(R.string.cd_play_video),
                                                    tint = ChromeWhite,
                                                    modifier = Modifier.size(34.dp)
                                                )
                                            }
                                        }
                                        GlitchStatusBadge(
                                            label = video.category,
                                            color = HoloCyan,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        )
                                        GlitchStatusBadge(
                                            label = video.durationLabel,
                                            color = SunsetOrange,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(10.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = video.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = ChromeWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "@${video.creatorUsername.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = HoloCyan,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        onOpenCreator(video.creatorId, video.creatorUsername)
                                                    }
                                                    .padding(vertical = 2.dp)
                                            )
                                            if (video.description.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = video.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MutedLavender,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onToggleLike(video) }) {
                                                Icon(
                                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                    contentDescription = stringResource(R.string.cd_like_video),
                                                    tint = if (isLiked) CyberMagenta else ChromeWhite
                                                )
                                            }
                                            Text(
                                                text = "${video.likesCount}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ChromeWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}
