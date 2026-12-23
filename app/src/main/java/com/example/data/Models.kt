package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object AdminConfig {
    const val PRIMARY_ADMIN_EMAIL = "aissa25cheddad@gmail.com"
}

enum class VideoCategory(val label: String) {
    STREET("STREET"),
    CYBERPUNK("CYBERPUNK"),
    GLITCH("GLITCH"),
    ARCADE("ARCADE"),
    CINEMATIC("CINEMATIC"),
    FREESTYLE("FREESTYLE");

    companion object {
        fun fromRaw(raw: String?): VideoCategory =
            entries.firstOrNull { it.name == raw } ?: CYBERPUNK
    }
}

enum class VideoStatus(val label: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED");

    companion object {
        fun fromRaw(raw: String?): VideoStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class VideoSourceType {
    LOCAL,
    REMOTE_URL;

    companion object {
        fun fromRaw(raw: String?): VideoSourceType =
            entries.firstOrNull { it.name == raw } ?: REMOTE_URL
    }
}

enum class MediaPreset(val key: String, val label: String) {
    NEON("neon", "NEON GLITCH"),
    ARCADE("arcade", "ARCADE AVE"),
    CITY("city", "PIXEL CITY"),
    STUDIO("studio", "LOFT STUDIO");

    companion object {
        fun fromKey(raw: String?): MediaPreset =
            entries.firstOrNull { it.key == raw } ?: NEON
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val avatarPreset: String = "neon",
    val role: String = "USER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicCreatorProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val avatarPreset: String = "neon",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoEdit(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorUsername: String = "",
    val creatorAvatarPreset: String = "neon",
    val title: String = "",
    val description: String = "",
    val category: String = VideoCategory.CYBERPUNK.name,
    val videoSourceType: String = VideoSourceType.REMOTE_URL.name,
    val videoUri: String = "",
    val thumbnailUri: String = "",
    val thumbnailPreset: String = MediaPreset.NEON.key,
    val durationLabel: String = "00:00",
    val status: String = VideoStatus.PENDING.name,
    val moderationNote: String = "",
    val reviewedBy: String = "",
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class WorldCitySpec(
    val city: String,
    val country: String,
    val timeZoneId: String,
    val hubCode: String,
    val isPrimary: Boolean = false
)

object WorldClockCities {
    val hubs = listOf(
        WorldCitySpec("ALGIERS", "ALGERIA", "Africa/Algiers", "ALG-HQ", isPrimary = true),
        WorldCitySpec("LONDON", "UNITED KINGDOM", "Europe/London", "LDN-02"),
        WorldCitySpec("PARIS", "FRANCE", "Europe/Paris", "PAR-03"),
        WorldCitySpec("NEW YORK", "UNITED STATES", "America/New_York", "NYC-04"),
        WorldCitySpec("TOKYO", "JAPAN", "Asia/Tokyo", "TYO-05"),
        WorldCitySpec("DUBAI", "UAE", "Asia/Dubai", "DXB-06")
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
