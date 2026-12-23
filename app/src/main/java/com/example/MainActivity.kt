package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.BreezyRepository
import com.example.data.UiState
import com.example.data.VideoStatus
import com.example.data.authStateFlow
import com.example.data.performSignOut
import com.example.ui.components.BreezyMiniBadge
import com.example.ui.components.BreezyUniverseBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlitchStatusBadge
import com.example.ui.components.VideoPlayerModal
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.EditsGalleryScreen
import com.example.ui.screens.GuestProfileDirectoryScreen
import com.example.ui.screens.GuestUploadPromptScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginRegisterScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicCreatorProfileScreen
import com.example.ui.screens.UploadEditScreen
import com.example.ui.screens.WorldClockScreen
import com.example.ui.theme.BreezyWorldTheme
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ChromeWhite
import com.example.ui.theme.CyberMagenta
import com.example.ui.theme.GlassPlum
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.SunsetOrange
import com.example.viewmodel.BreezyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed class BreezyRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : BreezyRoute("home", "HOME", Icons.Filled.Home)
    data object Edits : BreezyRoute("edits", "EDITS", Icons.Filled.Movie)
    data object Upload : BreezyRoute("upload", "UPLOAD", Icons.Filled.CloudUpload)
    data object Clock : BreezyRoute("clock", "CLOCK", Icons.Filled.Schedule)
    data object About : BreezyRoute("about", "ABOUT", Icons.Filled.Info)
    data object Profile : BreezyRoute("profile", "PROFILE", Icons.Filled.Person)
    data object Admin : BreezyRoute("admin", "ADMIN", Icons.Filled.AdminPanelSettings)
    data object Auth : BreezyRoute("auth", "LOGIN", Icons.AutoMirrored.Filled.Login)
}

private const val ROUTE_PUBLIC_CREATOR = "creator/{creatorId}/{username}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BreezyWorldTheme {
                BreezyAppRoot()
            }
        }
    }
}

/**
 * Unified root: BREEZY WORLD opens directly into the PUBLIC experience for everyone.
 * Login and registration are optional and never block HOME, EDITS, video playback,
 * WORLD CLOCK, ABOUT, or public creator profiles.
 */
@Composable
private fun BreezyAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var logoRefreshKey by remember { mutableIntStateOf(0) }
    var pendingUsername by remember { mutableStateOf("") }
    var pendingDisplayName by remember { mutableStateOf("") }

    val shellKey = currentUser?.uid ?: "guest"
    key(shellKey) {
        BreezyAppShell(
            user = currentUser,
            pendingUsername = pendingUsername,
            pendingDisplayName = pendingDisplayName,
            logoRefreshKey = logoRefreshKey,
            onPendingProfileInfo = { username, displayName ->
                pendingUsername = username
                pendingDisplayName = displayName
            },
            onLogoChanged = { logoRefreshKey++ }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BreezyAppShell(
    user: FirebaseUser?,
    pendingUsername: String,
    pendingDisplayName: String,
    logoRefreshKey: Int,
    onPendingProfileInfo: (username: String, displayName: String) -> Unit,
    onLogoChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isSignedIn = user != null

    val viewModel: BreezyViewModel = viewModel(
        key = user?.uid ?: "guest",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = BreezyRepository(db = db, auth = Firebase.auth)
                BreezyViewModel(
                    repository = repo,
                    currentUserId = user?.uid,
                    initialUsername = pendingUsername.ifBlank {
                        user?.email?.substringBefore("@") ?: user?.displayName ?: "Creator"
                    },
                    initialDisplayName = pendingDisplayName.ifBlank {
                        user?.displayName ?: user?.email?.substringBefore("@") ?: "Creator"
                    },
                    userEmail = user?.email
                )
            }
        }
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val publicProfilesState by viewModel.publicProfilesState.collectAsStateWithLifecycle()
    val approvedState by viewModel.approvedVideosState.collectAsStateWithLifecycle()
    val mySubmissionsState by viewModel.mySubmissionsState.collectAsStateWithLifecycle()
    val adminVideosState by viewModel.adminVideos.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsers.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedVideoIds.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: BreezyRoute.Home.route
    val isAuthScreen = currentRoute == BreezyRoute.Auth.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showPortalMenu by remember { mutableStateOf(false) }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    val navigateTo: (BreezyRoute) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(BreezyRoute.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPublicCreator: (String, String) -> Unit = { creatorId, username ->
        if (creatorId.isNotBlank()) {
            val encodedId = Uri.encode(creatorId)
            val encodedName = Uri.encode(username.ifBlank { "Creator" })
            navController.navigate("creator/$encodedId/$encodedName") {
                launchSingleTop = true
            }
        }
    }

    val primaryTabs = remember {
        listOf(
            BreezyRoute.Home,
            BreezyRoute.Edits,
            BreezyRoute.Upload,
            BreezyRoute.Clock,
            BreezyRoute.About,
            BreezyRoute.Profile
        )
    }

    val allMenuRoutes = remember(isAdmin, isSignedIn) {
        buildList {
            add(BreezyRoute.Home)
            add(BreezyRoute.Edits)
            add(BreezyRoute.Upload)
            add(BreezyRoute.Clock)
            add(BreezyRoute.About)
            add(BreezyRoute.Profile)
            if (isAdmin) add(BreezyRoute.Admin)
            if (!isSignedIn) add(BreezyRoute.Auth)
        }
    }

    val approvedList = (approvedState as? UiState.Success)?.data ?: emptyList()
    val pendingAdminCount = (adminVideosState as? UiState.Success)?.data
        ?.count { it.status == VideoStatus.PENDING.name } ?: 0
    val activeUsername = (profileState as? UiState.Success)?.data?.username
        ?.ifBlank { user?.displayName ?: "Creator" } ?: (user?.displayName ?: "Guest")

    val onSignOut: () -> Unit = {
        performSignOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = {}
        )
    }

    BreezyUniverseBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!isAuthScreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .background(CharcoalSurface.copy(alpha = 0.80f))
                                .border(
                                    width = 0.5.dp,
                                    color = HoloCyan.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(0.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { navigateTo(BreezyRoute.Home) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                BreezyMiniBadge(size = 38.dp, logoRefreshKey = logoRefreshKey)
                                Column {
                                    Text(
                                        text = "BREEZY WORLD",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChromeWhite
                                    )
                                    Text(
                                        text = if (currentRoute.startsWith("creator/")) "CREATOR" else currentRoute.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HoloCyan
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isSignedIn) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(NeonPurple.copy(alpha = 0.28f))
                                            .border(
                                                0.8.dp,
                                                HoloCyan.copy(alpha = 0.55f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable { navigateTo(BreezyRoute.Auth) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("topbar_login_button"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = "Login or Register",
                                            tint = HoloCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "LOGIN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChromeWhite
                                        )
                                    }
                                }
                                if (isAdmin) {
                                    IconButton(
                                        onClick = { navigateTo(BreezyRoute.Admin) },
                                        modifier = Modifier.testTag("topbar_admin_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AdminPanelSettings,
                                            contentDescription = "Admin Vault",
                                            tint = StatusApproved
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showPortalMenu = true },
                                    modifier = Modifier.testTag("topbar_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = stringResource(R.string.cd_open_menu),
                                        tint = ChromeWhite
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!isExpanded && !isAuthScreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CharcoalSurface.copy(alpha = 0.92f))
                                .border(
                                    width = 0.5.dp,
                                    color = NeonPurple.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(0.dp)
                                )
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) NeonPurple.copy(alpha = 0.34f) else Color.Transparent
                                        )
                                        .clickable { navigateTo(tab) }
                                        .padding(horizontal = 2.dp, vertical = 6.dp)
                                        .testTag("nav_${tab.route}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (selected) HoloCyan else MutedLavender,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (selected) HoloCyan else MutedLavender,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded && !isAuthScreen) {
                        NavigationRail(
                            containerColor = CharcoalSurface.copy(alpha = 0.88f),
                            contentColor = ChromeWhite,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(8.dp))
                            allMenuRoutes.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = HoloCyan,
                                        selectedTextColor = HoloCyan,
                                        indicatorColor = NeonPurple.copy(alpha = 0.35f),
                                        unselectedIconColor = MutedLavender,
                                        unselectedTextColor = MutedLavender
                                    )
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = BreezyRoute.Home.route,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(BreezyRoute.Home.route) {
                            HomeScreen(
                                username = activeUsername,
                                isSignedIn = isSignedIn,
                                isAdmin = isAdmin,
                                approvedVideos = approvedList,
                                pendingAdminCount = pendingAdminCount,
                                logoRefreshKey = logoRefreshKey,
                                onNavigateEdits = { navigateTo(BreezyRoute.Edits) },
                                onNavigateUpload = { navigateTo(BreezyRoute.Upload) },
                                onNavigateClock = { navigateTo(BreezyRoute.Clock) },
                                onNavigateAbout = { navigateTo(BreezyRoute.About) },
                                onNavigateProfile = { navigateTo(BreezyRoute.Profile) },
                                onNavigateAdmin = { navigateTo(BreezyRoute.Admin) },
                                onOpenCreator = openPublicCreator,
                                onPlayVideo = { viewModel.openPlayer(it) }
                            )
                        }
                        composable(BreezyRoute.Edits.route) {
                            EditsGalleryScreen(
                                videosState = approvedState,
                                likedIds = likedIds,
                                onPlayVideo = { viewModel.openPlayer(it) },
                                onToggleLike = {
                                    viewModel.toggleLike(it, onAuthRequired = { navigateTo(BreezyRoute.Auth) })
                                },
                                onOpenCreator = openPublicCreator,
                                onNavigateUpload = { navigateTo(BreezyRoute.Upload) }
                            )
                        }
                        composable(BreezyRoute.Upload.route) {
                            if (isSignedIn) {
                                UploadEditScreen(
                                    isAdmin = isAdmin,
                                    isBusy = isBusy,
                                    onSubmit = { title, desc, cat, source, uri, thumb, preset, duration, direct, onDone ->
                                        viewModel.submitVideoEdit(
                                            title = title,
                                            description = desc,
                                            category = cat,
                                            sourceType = source,
                                            videoUri = uri,
                                            thumbnailUri = thumb,
                                            thumbnailPreset = preset,
                                            durationLabel = duration,
                                            publishImmediatelyAsAdmin = direct,
                                            onSubmitted = {
                                                onDone()
                                                navigateTo(if (isAdmin && direct) BreezyRoute.Edits else BreezyRoute.Profile)
                                            }
                                        )
                                    }
                                )
                            } else {
                                GuestUploadPromptScreen(
                                    onOpenLogin = { navigateTo(BreezyRoute.Auth) },
                                    onBrowseEdits = { navigateTo(BreezyRoute.Edits) }
                                )
                            }
                        }
                        composable(BreezyRoute.Clock.route) {
                            WorldClockScreen()
                        }
                        composable(BreezyRoute.About.route) {
                            AboutScreen(
                                logoRefreshKey = logoRefreshKey,
                                onLogoChanged = onLogoChanged
                            )
                        }
                        composable(BreezyRoute.Profile.route) {
                            if (isSignedIn) {
                                ProfileScreen(
                                    profileState = profileState,
                                    submissionsState = mySubmissionsState,
                                    userEmail = user?.email,
                                    isAdmin = isAdmin,
                                    isBusy = isBusy,
                                    onSaveProfile = { name, display, bio, preset, avatar ->
                                        viewModel.saveProfile(name, display, bio, preset, avatar)
                                    },
                                    onPlayVideo = { viewModel.openPlayer(it) },
                                    onDeleteSubmission = { viewModel.deleteVideo(it) },
                                    onNavigateAdmin = { navigateTo(BreezyRoute.Admin) },
                                    onSignOut = onSignOut
                                )
                            } else {
                                GuestProfileDirectoryScreen(
                                    publicProfilesState = publicProfilesState,
                                    approvedVideos = approvedList,
                                    onOpenLogin = { navigateTo(BreezyRoute.Auth) },
                                    onOpenCreator = openPublicCreator
                                )
                            }
                        }
                        composable(BreezyRoute.Admin.route) {
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                currentAdminUid = user?.uid ?: "",
                                adminVideosState = adminVideosState,
                                adminUsersState = adminUsersState,
                                onPlayVideo = { viewModel.openPlayer(it) },
                                onModerate = { video, status, note ->
                                    viewModel.moderateVideo(video, status, note)
                                },
                                onDelete = { viewModel.deleteVideo(it) },
                                onRemoveUser = { viewModel.removeUserProfile(it) }
                            )
                        }
                        composable(BreezyRoute.Auth.route) {
                            LoginRegisterScreen(
                                logoRefreshKey = logoRefreshKey,
                                onPendingProfileInfo = onPendingProfileInfo,
                                onBack = { navController.popBackStack() },
                                onAuthSuccess = { navigateTo(BreezyRoute.Home) }
                            )
                        }
                        composable(
                            route = ROUTE_PUBLIC_CREATOR,
                            arguments = listOf(
                                navArgument("creatorId") { type = NavType.StringType },
                                navArgument("username") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val cid = Uri.decode(entry.arguments?.getString("creatorId") ?: "")
                            val cname = Uri.decode(entry.arguments?.getString("username") ?: "Creator")
                            PublicCreatorProfileScreen(
                                creatorId = cid,
                                fallbackUsername = cname,
                                publicProfilesState = publicProfilesState,
                                approvedVideos = approvedList,
                                onBack = { navController.popBackStack() },
                                onPlayVideo = { viewModel.openPlayer(it) }
                            )
                        }
                    }
                }
            }

            // Full Portal Navigation Menu Sheet
            if (showPortalMenu) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showPortalMenu = false },
                    sheetState = sheetState,
                    containerColor = GlassPlum,
                    contentColor = ChromeWhite
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BreezyMiniBadge(size = 44.dp, logoRefreshKey = logoRefreshKey)
                            Column {
                                Text("BREEZY WORLD PORTAL", style = MaterialTheme.typography.titleSmall, color = HoloCyan)
                                Text(
                                    text = when {
                                        isAdmin -> "Signed in as Admin"
                                        isSignedIn -> "Signed in as @$activeUsername"
                                        else -> "Browsing publicly as Guest"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedLavender
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        allMenuRoutes.forEach { dest ->
                            val active = currentRoute == dest.route
                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showPortalMenu = false
                                        navigateTo(dest)
                                    },
                                illuminated = active,
                                accentBrush = Brush.linearGradient(
                                    listOf(
                                        if (active) HoloCyan else NeonPurple.copy(alpha = 0.4f),
                                        if (active) CyberMagenta else Color(0x22FFFFFF)
                                    )
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = null,
                                            tint = if (active) HoloCyan else ChromeWhite
                                        )
                                        Text(
                                            text = when (dest) {
                                                BreezyRoute.Upload -> "UPLOAD YOUR EDIT"
                                                BreezyRoute.Clock -> "WORLD CLOCK"
                                                BreezyRoute.Profile -> if (isSignedIn) "YOUR PROFILE" else "CREATORS & PROFILE"
                                                BreezyRoute.Admin -> "ADMIN DASHBOARD"
                                                BreezyRoute.Auth -> "LOGIN / REGISTER"
                                                else -> dest.label
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) HoloCyan else ChromeWhite
                                        )
                                    }
                                    if (dest == BreezyRoute.Admin && pendingAdminCount > 0) {
                                        GlitchStatusBadge(label = "$pendingAdminCount", color = SunsetOrange)
                                    }
                                }
                            }
                        }
                        if (isSignedIn) {
                            Spacer(Modifier.height(4.dp))
                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showPortalMenu = false
                                        onSignOut()
                                    },
                                accentBrush = Brush.linearGradient(listOf(StatusRejected, SunsetOrange))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = StatusRejected)
                                    Text("LOG OUT", style = MaterialTheme.typography.labelLarge, color = StatusRejected)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }

            // Active Video Player Modal (publicly playable for APPROVED edits!)
            activeVideo?.let { playing ->
                VideoPlayerModal(
                    video = playing,
                    isLiked = likedIds.contains(playing.id),
                    isAdmin = isAdmin,
                    onToggleLike = {
                        viewModel.toggleLike(playing, onAuthRequired = {
                            viewModel.closePlayer()
                            navigateTo(BreezyRoute.Auth)
                        })
                    },
                    onOpenCreator = { cid, uname ->
                        viewModel.closePlayer()
                        openPublicCreator(cid, uname)
                    },
                    onApprove = if (isAdmin) {
                        {
                            viewModel.moderateVideo(playing, VideoStatus.APPROVED, "Approved from preview")
                            viewModel.closePlayer()
                        }
                    } else null,
                    onReject = if (isAdmin) {
                        {
                            viewModel.moderateVideo(playing, VideoStatus.REJECTED, "Needs revision")
                            viewModel.closePlayer()
                        }
                    } else null,
                    onDismiss = { viewModel.closePlayer() }
                )
            }
        }
    }
}
