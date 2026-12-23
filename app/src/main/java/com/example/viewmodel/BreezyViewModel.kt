package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BreezyRepository
import com.example.data.MediaPreset
import com.example.data.PublicCreatorProfile
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoCategory
import com.example.data.VideoEdit
import com.example.data.VideoSourceType
import com.example.data.VideoStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BreezyViewModel(
    private val repository: BreezyRepository,
    val currentUserId: String?,
    private val initialUsername: String,
    private val initialDisplayName: String,
    val userEmail: String?
) : ViewModel() {

    private val isSignedIn: Boolean get() = !currentUserId.isNullOrBlank()

    private val _isAdmin = MutableStateFlow(if (isSignedIn) repository.isCurrentUserAdmin() else false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _likedVideoIds = MutableStateFlow<Set<String>>(emptySet())
    val likedVideoIds: StateFlow<Set<String>> = _likedVideoIds.asStateFlow()

    private val _activeVideo = MutableStateFlow<VideoEdit?>(null)
    val activeVideo: StateFlow<VideoEdit?> = _activeVideo.asStateFlow()

    private val _adminVideos = MutableStateFlow<UiState<List<VideoEdit>>>(UiState.Success(emptyList()))
    val adminVideos: StateFlow<UiState<List<VideoEdit>>> = _adminVideos.asStateFlow()

    private val _adminUsers = MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
    val adminUsers: StateFlow<UiState<List<UserProfile>>> = _adminUsers.asStateFlow()

    // Public gallery — accessible to EVERYONE (signed out or signed in)
    val approvedVideosState: StateFlow<UiState<List<VideoEdit>>> = repository.observeApprovedVideos()
        .map<List<VideoEdit>, UiState<List<VideoEdit>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing approved gallery", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load gallery"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    // Public creator directory — accessible to EVERYONE
    val publicProfilesState: StateFlow<UiState<List<PublicCreatorProfile>>> = repository.observePublicProfiles()
        .map<List<PublicCreatorProfile>, UiState<List<PublicCreatorProfile>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing public profiles", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load creators"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val profileState: StateFlow<UiState<UserProfile?>> = (
        if (currentUserId.isNullOrBlank()) {
            flowOf<UiState<UserProfile?>>(UiState.Success(null))
        } else {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing profile", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load profile"))
                }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(null) else UiState.Loading
    )

    val mySubmissionsState: StateFlow<UiState<List<VideoEdit>>> = (
        if (currentUserId.isNullOrBlank()) {
            flowOf<UiState<List<VideoEdit>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMySubmissions(currentUserId)
                .map<List<VideoEdit>, UiState<List<VideoEdit>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing submissions", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load your submissions"))
                }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = if (currentUserId.isNullOrBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    init {
        val uid = currentUserId
        if (!uid.isNullOrBlank()) {
            _adminVideos.value = UiState.Loading
            _adminUsers.value = UiState.Loading
            viewModelScope.launch {
                val result = repository.ensureUserProfile(
                    userId = uid,
                    suggestedUsername = initialUsername,
                    suggestedDisplayName = initialDisplayName
                )
                result.onFailure { err ->
                    _bannerMessage.value = err.message ?: "Could not initialize creator profile"
                }
                val adminVerified = repository.checkAdminDocument(uid)
                _isAdmin.value = adminVerified
                if (adminVerified) {
                    observeAdminQueue()
                    observeAdminUsers()
                } else {
                    _adminVideos.value = UiState.Success(emptyList())
                    _adminUsers.value = UiState.Success(emptyList())
                }
            }
        }
    }

    private fun observeAdminQueue() {
        viewModelScope.launch {
            repository.observeAllVideosForAdmin()
                .map<List<VideoEdit>, UiState<List<VideoEdit>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing admin queue", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load admin queue"))
                }
                .collect { state ->
                    _adminVideos.value = state
                }
        }
    }

    private fun observeAdminUsers() {
        viewModelScope.launch {
            repository.observeAllUsersForAdmin()
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing admin users", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load users"))
                }
                .collect { state ->
                    _adminUsers.value = state
                }
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun postMessage(msg: String) {
        _bannerMessage.value = msg
    }

    fun openPlayer(video: VideoEdit) {
        _activeVideo.value = video
        if (!isSignedIn) return
        viewModelScope.launch {
            if (video.id.isNotBlank() && video.status == VideoStatus.APPROVED.name) {
                val liked = repository.hasUserLiked(video.id)
                _likedVideoIds.value = if (liked) _likedVideoIds.value + video.id else _likedVideoIds.value - video.id
            }
        }
    }

    fun closePlayer() {
        _activeVideo.value = null
    }

    fun saveProfile(
        username: String,
        displayName: String,
        bio: String,
        avatarPreset: String,
        avatarUrl: String?
    ) {
        val uid = currentUserId ?: run {
            _bannerMessage.value = "Sign in to edit your profile."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(
                userId = uid,
                username = username,
                displayName = displayName,
                bio = bio,
                avatarPreset = avatarPreset,
                avatarUrl = avatarUrl
            )
            _isBusy.value = false
            result
                .onSuccess { _bannerMessage.value = "Profile saved to BREEZY WORLD." }
                .onFailure { _bannerMessage.value = it.message ?: "Could not update profile." }
        }
    }

    fun removeUserProfile(targetUser: UserProfile) {
        if (!_isAdmin.value) {
            _bannerMessage.value = "Admin authorization required."
            return
        }
        if (targetUser.userId == currentUserId) {
            _bannerMessage.value = "You cannot delete your own active admin profile."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteUserProfile(targetUser.userId)
            _isBusy.value = false
            result
                .onSuccess { _bannerMessage.value = "Removed profile @${targetUser.username}." }
                .onFailure { _bannerMessage.value = it.message ?: "Could not remove profile." }
        }
    }

    fun submitVideoEdit(
        title: String,
        description: String,
        category: VideoCategory,
        sourceType: VideoSourceType,
        videoUri: String,
        thumbnailUri: String?,
        thumbnailPreset: MediaPreset,
        durationLabel: String,
        publishImmediatelyAsAdmin: Boolean,
        onSubmitted: () -> Unit
    ) {
        if (!isSignedIn) {
            _bannerMessage.value = "Please sign in to upload your edit."
            return
        }
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val creatorName = currentProfile?.username?.ifBlank { initialDisplayName } ?: initialDisplayName
        val creatorPreset = currentProfile?.avatarPreset ?: MediaPreset.NEON.key

        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitVideo(
                creatorUsername = creatorName,
                creatorAvatarPreset = creatorPreset,
                title = title,
                description = description,
                category = category,
                sourceType = sourceType,
                videoUri = videoUri,
                thumbnailUri = thumbnailUri,
                thumbnailPreset = thumbnailPreset,
                durationLabel = durationLabel,
                publishImmediatelyAsAdmin = publishImmediatelyAsAdmin && _isAdmin.value
            )
            _isBusy.value = false
            result
                .onSuccess { savedStatus ->
                    _bannerMessage.value = if (savedStatus == VideoStatus.APPROVED.name) {
                        "Official drop published straight to EDITS gallery!"
                    } else {
                        "Submitted! Awaiting administrator approval before going public."
                    }
                    onSubmitted()
                }
                .onFailure {
                    _bannerMessage.value = it.message ?: "Failed to submit video edit."
                }
        }
    }

    fun moderateVideo(video: VideoEdit, targetStatus: VideoStatus, note: String) {
        if (!_isAdmin.value) {
            _bannerMessage.value = "Admin authorization required."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.moderateVideo(video.id, targetStatus, note)
            _isBusy.value = false
            result
                .onSuccess {
                    _bannerMessage.value = when (targetStatus) {
                        VideoStatus.APPROVED -> "\"${video.title}\" approved and live in EDITS."
                        VideoStatus.REJECTED -> "\"${video.title}\" marked rejected."
                        VideoStatus.PENDING -> "\"${video.title}\" moved back to review queue."
                    }
                }
                .onFailure {
                    _bannerMessage.value = it.message ?: "Moderation action failed."
                }
        }
    }

    fun deleteVideo(video: VideoEdit) {
        if (!isSignedIn) {
            _bannerMessage.value = "Sign in required."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteVideo(video.id)
            _isBusy.value = false
            result
                .onSuccess {
                    if (_activeVideo.value?.id == video.id) _activeVideo.value = null
                    _bannerMessage.value = "Deleted \"${video.title}\"."
                }
                .onFailure {
                    _bannerMessage.value = it.message ?: "Could not delete submission."
                }
        }
    }

    fun toggleLike(video: VideoEdit, onAuthRequired: () -> Unit = {}) {
        if (!isSignedIn) {
            _bannerMessage.value = "Sign in to like edits."
            onAuthRequired()
            return
        }
        if (video.id.isBlank() || video.status != VideoStatus.APPROVED.name) return
        viewModelScope.launch {
            val result = repository.toggleLike(video.id, video.likesCount)
            result
                .onSuccess { nowLiked ->
                    _likedVideoIds.value = if (nowLiked) {
                        _likedVideoIds.value + video.id
                    } else {
                        _likedVideoIds.value - video.id
                    }
                }
                .onFailure {
                    _bannerMessage.value = it.message ?: "Could not update like."
                }
        }
    }

    private companion object {
        const val TAG = "BreezyVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
