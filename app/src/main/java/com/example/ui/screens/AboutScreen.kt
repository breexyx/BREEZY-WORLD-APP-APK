package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.MediaStorage
import com.example.ui.components.BreezyLogoVariant
import com.example.ui.components.BreezyWorldLogo
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SunsetOrange
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(
    logoRefreshKey: Int,
    onLogoChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hasCustomLogo = MediaStorage.customLogoFile(context).exists()

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = MediaStorage.persistCustomLogo(context, uri)
                if (res.isSuccess) {
                    onLogoChanged()
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ABOUT BREEZY WORLD",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ChromeWhite
                )
                Text(
                    text = "An original digital universe & moderated creator hub",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedLavender
                )
                Spacer(Modifier.height(10.dp))
                PixelAccentBar(height = 3.dp)
            }
        }

        // Brand Logo Showcase (Chrome Light + Dark Leather editions)
        item {
            GlassPanel(
                illuminated = true,
                accentBrush = Brush.linearGradient(listOf(HoloCyan, CyberMagenta, SunsetOrange))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "OFFICIAL EMBLEM",
                        style = MaterialTheme.typography.titleSmall,
                        color = HoloCyan
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BreezyWorldLogo(
                                size = 104.dp,
                                variant = BreezyLogoVariant.CHROME_LIGHT,
                                animated = true,
                                showGlowRing = false,
                                logoRefreshKey = logoRefreshKey
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("CHROME", style = MaterialTheme.typography.labelSmall, color = ChromeWhite)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFEDE8F6)),
                                contentAlignment = Alignment.Center
                            ) {
                                BreezyWorldLogo(
                                    size = 96.dp,
                                    variant = BreezyLogoVariant.DARK_LEATHER,
                                    animated = false,
                                    showGlowRing = false,
                                    logoRefreshKey = logoRefreshKey
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("LEATHER", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BreezyWorldLogo(
                                size = 104.dp,
                                variant = BreezyLogoVariant.POSTER,
                                animated = false,
                                showGlowRing = false,
                                logoRefreshKey = logoRefreshKey
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("POSTER", style = MaterialTheme.typography.labelSmall, color = HoloCyan)
                        }
                    }

                    Text(
                        text = "Your original unmodified BREEZY WORLD logo assets are bundled directly into the app in all three editions (Chrome, Black Leather, and Dark Textured Poster).",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChromeWhite.copy(alpha = 0.88f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                logoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HoloCyan,
                                contentColor = Color(0xFF0A1D24)
                            ),
                            modifier = Modifier.testTag("import_original_logo_button")
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = stringResource(R.string.cd_import_logo), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("IMPORT LOGO PNG", style = MaterialTheme.typography.labelMedium)
                        }
                        if (hasCustomLogo) {
                            OutlinedButton(
                                onClick = {
                                    MediaStorage.clearCustomLogo(context)
                                    onLogoChanged()
                                }
                            ) {
                                Icon(Icons.Filled.Restore, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("RESET", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Studio Visual Card
        item {
            GlassPanel {
                Column {
                    Image(
                        painter = painterResource(R.drawable.img_studio_atmosphere),
                        contentDescription = "Breezy World creative loft studio",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "FOUR VISUAL PILLARS",
                            style = MaterialTheme.typography.titleSmall,
                            color = SunsetOrange
                        )
                        PillarRow("01", "Colorful Futuristic Street Art", CyberMagenta)
                        PillarRow("02", "Cyberpunk Neon Universe", HoloCyan)
                        PillarRow("03", "Graffiti × Modern Luxury", NeonPurple)
                        PillarRow("04", "Experimental Digital Glitch", ElectricBlue)
                    }
                }
            }
        }

        // Moderation transparency card
        item {
            GlassPanel {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlitchStatusBadge(label = "CURATED COMMUNITY", color = HoloCyan)
                    Text(
                        text = "How Submissions Work",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChromeWhite
                    )
                    Text(
                        text = "Registered creators can customize their profile, upload video edits directly from their device or via HTTPS stream URL, and track status from PENDING to APPROVED. Every user-submitted video requires private administrator review before going live in the public EDITS gallery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedLavender
                    )
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun PillarRow(index: String, title: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        GlitchStatusBadge(label = index, color = color)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = ChromeWhite
        )
    }
}
