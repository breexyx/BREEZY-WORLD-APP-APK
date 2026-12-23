package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.ui.components.BreezyUniverseBackdrop
import com.example.ui.components.BreezyWorldLogo
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SunsetOrange
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class WelcomeTab { HOME, CLOCK, ABOUT, AUTH }

/**
 * Unauthenticated entry experience:
 * - Tapping "ENTER WORLD" navigates to the dedicated LoginRegisterScreen (does NOT pop up Google directly).
 * - Logged-out visitors can also inspect the live WORLD CLOCK and ABOUT screens immediately.
 */
@Composable
fun AuthWelcomeScreen(
    logoRefreshKey: Int,
    onLogoChanged: () -> Unit,
    onPendingProfileInfo: (username: String, displayName: String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(WelcomeTab.HOME) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    if (activeTab == WelcomeTab.AUTH) {
        LoginRegisterScreen(
            logoRefreshKey = logoRefreshKey,
            onPendingProfileInfo = onPendingProfileInfo,
            onBack = { activeTab = WelcomeTab.HOME },
            onAuthSuccess = onAuthSuccess
        )
        return
    }

    if (activeTab != WelcomeTab.HOME) {
        BackHandler { activeTab = WelcomeTab.HOME }
    }

    val algiersTime = remember(nowMs) {
        SimpleDateFormat("hh:mm:ss a", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Africa/Algiers")
        }.format(Date(nowMs))
    }

    BreezyUniverseBackdrop {
        Image(
            painter = painterResource(R.drawable.img_hero_cyber_city),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.42f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xB821183D),
                            Color(0xCC1E1636),
                            Color(0xE8251C42)
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .safeDrawingPadding()
            ) {
                when (activeTab) {
                    WelcomeTab.CLOCK -> WorldClockScreen(modifier = Modifier.fillMaxSize())
                    WelcomeTab.ABOUT -> AboutScreen(
                        logoRefreshKey = logoRefreshKey,
                        onLogoChanged = onLogoChanged,
                        modifier = Modifier.fillMaxSize()
                    )
                    WelcomeTab.HOME -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                                .widthIn(max = 600.dp)
                                .align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlitchStatusBadge(label = "BREEZY UNIVERSE", color = HoloCyan)
                                GlitchStatusBadge(label = "DZ $algiersTime", color = SunsetOrange)
                            }

                            Spacer(Modifier.height(18.dp))

                            BreezyWorldLogo(
                                size = 216.dp,
                                animated = true,
                                showGlowRing = true,
                                logoRefreshKey = logoRefreshKey
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.welcome_tagline),
                                style = MaterialTheme.typography.labelMedium,
                                color = HoloCyan,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            PixelAccentBar(modifier = Modifier.width(180.dp), height = 4.dp)
                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = "A colorful street-art and cyberpunk creative universe for video edits, live world timezones, and curated community drops.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = ChromeWhite.copy(alpha = 0.92f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(22.dp))

                            // Navigates to the dedicated LOGIN / REGISTER page!
                            NeonPulseButton(
                                text = stringResource(R.string.action_enter_world),
                                onClick = { activeTab = WelcomeTab.AUTH },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enter_world_button"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color(0xFF140D24),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            )

                            Spacer(Modifier.height(12.dp))

                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeTab = WelcomeTab.AUTH }
                                    .testTag("login_register_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.AccountCircle, null, tint = HoloCyan, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "LOGIN / REGISTER",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChromeWhite
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Preview cards for Clock & About
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlassPanel(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { activeTab = WelcomeTab.CLOCK }
                                        .testTag("welcome_clock_panel"),
                                    illuminated = true,
                                    accentBrush = Brush.linearGradient(listOf(HoloCyan, NeonPurple))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Icon(Icons.Filled.Schedule, null, tint = HoloCyan, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("WORLD CLOCK", style = MaterialTheme.typography.labelMedium, color = ChromeWhite)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = algiersTime,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = SunsetOrange
                                        )
                                        Text("ALGERIA • LIVE", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                                    }
                                }
                                GlassPanel(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { activeTab = WelcomeTab.ABOUT }
                                        .testTag("welcome_about_panel"),
                                    illuminated = true,
                                    accentBrush = Brush.linearGradient(listOf(CyberMagenta, SunsetOrange))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Icon(Icons.Filled.Info, null, tint = CyberMagenta, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("ABOUT", style = MaterialTheme.typography.labelMedium, color = ChromeWhite)
                                        Spacer(Modifier.height(4.dp))
                                        Text("3 Logos", style = MaterialTheme.typography.titleMedium, color = HoloCyan)
                                        Text("BRAND & LORE", style = MaterialTheme.typography.labelSmall, color = MutedLavender)
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                    WelcomeTab.AUTH -> Unit
                }
            }

            // Sleek logged-out bottom navigation bar (HOME | CLOCK | ABOUT | LOGIN)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSurface.copy(alpha = 0.90f))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple(WelcomeTab.HOME, "HOME", Icons.Filled.Home),
                    Triple(WelcomeTab.CLOCK, "CLOCK", Icons.Filled.Schedule),
                    Triple(WelcomeTab.ABOUT, "ABOUT", Icons.Filled.Info),
                    Triple(WelcomeTab.AUTH, "LOGIN", Icons.Filled.AccountCircle)
                ).forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) NeonPurple.copy(alpha = 0.30f) else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 8.dp)
                            .testTag("welcome_nav_${label.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) HoloCyan else MutedLavender,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) HoloCyan else MutedLavender,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
