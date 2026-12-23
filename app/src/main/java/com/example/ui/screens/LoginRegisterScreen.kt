package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.BreezyUniverseBackdrop
import com.example.ui.components.BreezyWorldLogo
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.NeonPulseButton
import com.example.ui.components.PixelAccentBar
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange

private enum class AuthMode { LOGIN, REGISTER }

/**
 * Dedicated LOGIN / REGISTER screen reached when the user taps "ENTER WORLD".
 * Offers:
 * 1. Email / Username / Display Name & Password form (with honest status notice explaining that
 *    native Email/Password sign-in requires enabling the Email/Password provider in Firebase Console,
 *    while preserving entered username/display name when creating the profile via Google Sign-In).
 * 2. Working Google Sign-In / Registration via Jetpack Credential Manager.
 */
@Composable
fun LoginRegisterScreen(
    logoRefreshKey: Int,
    onPendingProfileInfo: (username: String, displayName: String) -> Unit,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(AuthMode.REGISTER) }
    var emailOrUsername by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var formMessage by remember { mutableStateOf<String?>(null) }
    var formIsError by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HoloCyan,
        unfocusedBorderColor = NeonPurple.copy(alpha = 0.55f),
        focusedTextColor = ChromeWhite,
        unfocusedTextColor = ChromeWhite,
        focusedContainerColor = GlassPlum.copy(alpha = 0.65f),
        unfocusedContainerColor = GlassPlum.copy(alpha = 0.45f),
        focusedLabelColor = HoloCyan,
        unfocusedLabelColor = MutedLavender
    )

    val launchGoogleAuth = {
        formMessage = null
        formIsError = false
        // Preserve any handle/display name the user typed so ensureUserProfile applies it!
        val desiredHandle = if (mode == AuthMode.REGISTER) username.trim() else ""
        val desiredDisplay = if (mode == AuthMode.REGISTER) displayName.trim() else ""
        onPendingProfileInfo(desiredHandle, desiredDisplay)

        isGoogleLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isGoogleLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isGoogleLoading = false
                formIsError = true
                formMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isGoogleLoading = false
            }
        )
    }

    BreezyUniverseBackdrop {
        Image(
            painter = painterResource(R.drawable.img_studio_atmosphere),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.30f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xC921183D),
                            Color(0xDF1D1633),
                            Color(0xEC241B42)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Back arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("auth_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to welcome screen",
                        tint = ChromeWhite
                    )
                }
                GlitchStatusBadge(
                    label = if (mode == AuthMode.LOGIN) "ACCESS PORTAL" else "CREATE IDENTITY",
                    color = HoloCyan
                )
                Spacer(Modifier.size(48.dp))
            }

            BreezyWorldLogo(
                size = 128.dp,
                animated = true,
                showGlowRing = true,
                logoRefreshKey = logoRefreshKey
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (mode == AuthMode.LOGIN) "WELCOME BACK" else "JOIN BREEZY WORLD",
                style = MaterialTheme.typography.headlineMedium,
                color = ChromeWhite,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Login or register to upload edits, customize your profile, and explore the full universe.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedLavender,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            PixelAccentBar(modifier = Modifier.width(160.dp), height = 3.dp)
            Spacer(Modifier.height(16.dp))

            // Mode toggle tabs: LOGIN | REGISTER
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AuthMode.entries.forEach { tab ->
                        val selected = tab == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(listOf(NeonPurple, CyberMagenta))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .clickable {
                                    mode = tab
                                    formMessage = null
                                }
                                .padding(vertical = 12.dp)
                                .testTag("auth_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ChromeWhite else MutedLavender
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Email / Username / Password Card
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                illuminated = true,
                accentBrush = Brush.linearGradient(listOf(HoloCyan.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.65f)))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Text(
                        text = if (mode == AuthMode.LOGIN) "LOGIN WITH EMAIL / USERNAME" else "REGISTER WITH EMAIL & USERNAME",
                        style = MaterialTheme.typography.labelMedium,
                        color = HoloCyan
                    )

                    if (mode == AuthMode.REGISTER) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.take(30) },
                            label = { Text("Username (handle)") },
                            leadingIcon = { Icon(Icons.Filled.AlternateEmail, null, tint = HoloCyan) },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_username_input")
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(50) },
                            label = { Text("Display Name") },
                            leadingIcon = { Icon(Icons.Filled.Badge, null, tint = SunsetOrange) },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_displayname_input")
                        )
                    }

                    OutlinedTextField(
                        value = emailOrUsername,
                        onValueChange = { emailOrUsername = it.take(80) },
                        label = { Text(if (mode == AuthMode.LOGIN) "Email or Username" else "Email address") },
                        leadingIcon = { Icon(Icons.Filled.Email, null, tint = CyberMagenta) },
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it.take(64) },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Filled.Lock, null, tint = NeonPurple) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = MutedLavender
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    Button(
                        onClick = {
                            val idText = emailOrUsername.trim()
                            when {
                                mode == AuthMode.REGISTER && username.trim().length < 2 -> {
                                    formIsError = true
                                    formMessage = "Please enter a username (at least 2 characters)."
                                }
                                idText.isBlank() || (mode == AuthMode.REGISTER && !idText.contains("@")) -> {
                                    formIsError = true
                                    formMessage = "Please enter a valid email address."
                                }
                                password.length < 6 -> {
                                    formIsError = true
                                    formMessage = "Password must be at least 6 characters."
                                }
                                else -> {
                                    onPendingProfileInfo(username.trim(), displayName.trim())
                                    formIsError = false
                                    formMessage = "Email/Password sign-in isn't enabled on this project yet (only Google Sign-In is auto-provisioned). Enable Email/Password in Firebase Console to activate it, or tap 'LOGIN / REGISTER WITH GOOGLE' below — your username and display name will be saved automatically!"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = ChromeWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_email_submit_button")
                    ) {
                        Text(
                            text = if (mode == AuthMode.LOGIN) "LOGIN" else "CREATE ACCOUNT",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    // Honest provider capability notice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33140E24))
                            .border(0.5.dp, StatusPending.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = StatusPending,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Google Sign-In is live now. Email/Password login can be switched on in your Firebase Console.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedLavender
                        )
                    }
                }
            }

            if (formMessage != null) {
                Spacer(Modifier.height(12.dp))
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentBrush = Brush.linearGradient(
                        listOf(
                            if (formIsError) StatusRejected else StatusPending,
                            SunsetOrange
                        )
                    )
                ) {
                    Text(
                        text = formMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (formIsError) StatusRejected else ChromeWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // OR divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = NeonPurple.copy(alpha = 0.45f))
                Text("OR", style = MaterialTheme.typography.labelMedium, color = HoloCyan)
                HorizontalDivider(modifier = Modifier.weight(1f), color = NeonPurple.copy(alpha = 0.45f))
            }

            Spacer(Modifier.height(16.dp))

            // Primary working Google Sign-In / Registration option
            NeonPulseButton(
                text = if (isGoogleLoading) "CONNECTING TO GOOGLE..." else "LOGIN / REGISTER WITH GOOGLE",
                onClick = launchGoogleAuth,
                enabled = !isGoogleLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_google_button"),
                accentStart = HoloCyan,
                accentMid = NeonPurple,
                accentEnd = CyberMagenta,
                leadingIcon = {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color(0xFF140D24),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = Color(0xFF140D24),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}
