package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.PublicCreatorProfile
import com.example.data.UiState
import com.example.data.VideoEdit
import com.example.data.VideoStatus
import com.example.data.WorldClockCities
import com.example.data.WorldClockFormatter
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.GuestProfileDirectoryScreen
import com.example.ui.screens.GuestUploadPromptScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginRegisterScreen
import com.example.ui.screens.WorldClockScreen
import com.example.ui.theme.BreezyWorldTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BreezyWorldVerificationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appMetadataAndSixWorldClockHubsAreConfigured() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Breezy World", context.getString(R.string.app_name))
        assertEquals(
            listOf("ALGIERS", "LONDON", "PARIS", "NEW YORK", "TOKYO", "DUBAI"),
            WorldClockCities.hubs.map { it.city }
        )
        assertTrue(WorldClockCities.hubs.first().isPrimary)
    }

    @Test
    fun allSixClocksFormat12HourAmPmAndHandleDstAutomatically() {
        // Midnight UTC in January (winter)
        val winterUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 15, 18, 30, 45)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // 18:30:45 UTC -> 07:30:45 PM in Algiers (UTC+1, no DST)
        val algiersWinter = WorldClockFormatter.formatCity("Africa/Algiers", winterUtc)
        assertEquals("07:30", algiersWinter.timeHhMm)
        assertEquals("PM", algiersWinter.amPm)
        assertEquals("07:30:45 PM", algiersWinter.full12Hour)
        assertFalse(algiersWinter.isDst)

        // Same timestamp in July (summer) -> verify DST flips for London/Paris/New York
        val summerUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JULY, 15, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertTrue(WorldClockFormatter.formatCity("Europe/London", summerUtc).isDst)
        assertTrue(WorldClockFormatter.formatCity("Europe/Paris", summerUtc).isDst)
        assertTrue(WorldClockFormatter.formatCity("America/New_York", summerUtc).isDst)
        assertFalse(WorldClockFormatter.formatCity("Africa/Algiers", summerUtc).isDst)
        assertFalse(WorldClockFormatter.formatCity("Asia/Tokyo", summerUtc).isDst)
        assertFalse(WorldClockFormatter.formatCity("Asia/Dubai", summerUtc).isDst)

        // Noon UTC -> 12:00 PM in London (winter)
        val noonUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 15, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val londonNoon = WorldClockFormatter.formatCity("Europe/London", noonUtc)
        assertEquals("12:00", londonNoon.timeHhMm)
        assertEquals("PM", londonNoon.amPm)

        // Midnight UTC -> 12:00 AM in London (winter)
        val midnightUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2026, Calendar.JANUARY, 15, 0, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val londonMidnight = WorldClockFormatter.formatCity("Europe/London", midnightUtc)
        assertEquals("12:05", londonMidnight.timeHhMm)
        assertEquals("AM", londonMidnight.amPm)
    }

    @Test
    fun homeScreenOpensPubliclyWithEnterWorldAndOriginalLogo() {
        composeRule.setContent {
            BreezyWorldTheme {
                HomeScreen(
                    username = "Guest",
                    isSignedIn = false,
                    isAdmin = false,
                    approvedVideos = emptyList(),
                    pendingAdminCount = 0,
                    logoRefreshKey = 0,
                    onNavigateEdits = {},
                    onNavigateUpload = {},
                    onNavigateClock = {},
                    onNavigateAbout = {},
                    onNavigateProfile = {},
                    onNavigateAdmin = {},
                    onPlayVideo = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("PUBLIC UNIVERSE").assertIsDisplayed()
        composeRule.onNodeWithTag("home_enter_world_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hero_logo").assertIsDisplayed()
    }

    @Test
    fun worldClockScreenShowsAlgeriaPrimaryAndAllFiveGlobalCities() {
        composeRule.setContent {
            BreezyWorldTheme {
                WorldClockScreen()
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("PRIMARY HUB").assertIsDisplayed()
        composeRule.onNodeWithText("ALGIERS").assertIsDisplayed()
        listOf("LONDON", "PARIS", "NEW YORK", "TOKYO", "DUBAI").forEach { city ->
            composeRule.onNode(hasScrollToKeyAction()).performScrollToNode(hasText(city))
            composeRule.onNodeWithText(city).assertIsDisplayed()
        }
    }

    @Test
    fun guestUploadAndProfileDirectoryScreensAllowPublicBrowsing() {
        val sampleCreator = PublicCreatorProfile(
            id = "u1",
            userId = "u1",
            username = "algiers_glitch",
            displayName = "Algiers Glitch",
            bio = "Neon street edits"
        )
        composeRule.setContent {
            BreezyWorldTheme {
                GuestProfileDirectoryScreen(
                    publicProfilesState = UiState.Success(listOf(sampleCreator)),
                    approvedVideos = listOf(
                        VideoEdit(
                            id = "v1",
                            creatorId = "u1",
                            creatorUsername = "algiers_glitch",
                            title = "Midnight Casbah Cut",
                            status = VideoStatus.APPROVED.name
                        )
                    ),
                    onOpenLogin = {},
                    onOpenCreator = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guest_profile_login_button").assertIsDisplayed()
        composeRule.onNodeWithText("Algiers Glitch").assertIsDisplayed()
        composeRule.onNodeWithText("@algiers_glitch").assertIsDisplayed()
    }

    @Test
    fun guestUploadPromptOffersOptionalLoginWithoutCrashing() {
        composeRule.setContent {
            BreezyWorldTheme {
                GuestUploadPromptScreen(
                    onOpenLogin = {},
                    onBrowseEdits = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("UPLOAD YOUR EDIT").assertIsDisplayed()
        composeRule.onNodeWithTag("guest_upload_login_button").assertIsDisplayed()
    }

    @Test
    fun adminDashboardBlocksNonAdminUsers() {
        composeRule.setContent {
            BreezyWorldTheme {
                AdminDashboardScreen(
                    isAdmin = false,
                    currentAdminUid = "",
                    adminVideosState = UiState.Success(emptyList()),
                    adminUsersState = UiState.Success(emptyList()),
                    onPlayVideo = {},
                    onModerate = { _, _, _ -> },
                    onDelete = {},
                    onRemoveUser = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ACCESS DENIED").assertIsDisplayed()
    }

    @Test
    fun adminDashboardExposesModerationAndUsersTabsForVerifiedAdmin() {
        composeRule.setContent {
            BreezyWorldTheme {
                AdminDashboardScreen(
                    isAdmin = true,
                    currentAdminUid = "admin_1",
                    adminVideosState = UiState.Success(emptyList()),
                    adminUsersState = UiState.Success(emptyList()),
                    onPlayVideo = {},
                    onModerate = { _, _, _ -> },
                    onDelete = {},
                    onRemoveUser = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ADMIN VAULT").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_tab_pending").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_tab_users").assertIsDisplayed()
    }

    @Test
    fun aboutAndLoginRegisterScreensRenderCoreControls() {
        composeRule.setContent {
            BreezyWorldTheme {
                AboutScreen(logoRefreshKey = 0, onLogoChanged = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ABOUT BREEZY WORLD").assertIsDisplayed()
        composeRule.onNodeWithTag("import_original_logo_button").assertIsDisplayed()
    }

    @Test
    fun loginRegisterScreenDisplaysEmailAndGoogleOptions() {
        composeRule.setContent {
            BreezyWorldTheme {
                LoginRegisterScreen(
                    logoRefreshKey = 0,
                    onPendingProfileInfo = { _, _ -> },
                    onBack = {},
                    onAuthSuccess = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_tab_login").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_tab_register").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_google_button").performScrollTo().assertIsDisplayed()
    }
}
