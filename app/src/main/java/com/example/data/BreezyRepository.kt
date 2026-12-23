package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BreezyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Breezy World data.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified &&
            user.email.equals(AdminConfig.PRIMARY_ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun checkAdminDocument(userId: String): Boolean {
        if (isCurrentUserAdmin()) return true
        return try {
            val snap = db.collection("admins").document(userId).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        suggestedUsername: String,
        suggestedDisplayName: String = ""
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in account changed." }
            val ref = db.collection("users").document(userId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = suggestedUsername.trim()
                    .take(30)
                    .ifBlank { "Creator_${userId.take(5)}" }
                    .let { if (it.length < 2) "${it}_BW" else it }
                val safeDisplayName = suggestedDisplayName.trim()
                    .ifBlank { safeName }
                    .take(50)
                val role = if (isCurrentUserAdmin()) "ADMIN" else "USER"
                val payload = mapOf(
                    "userId" to userId,
                    "username" to safeName,
                    "displayName" to safeDisplayName,
                    "bio" to "Exploring the BREEZY WORLD universe.",
                    "avatarPreset" to MediaPreset.NEON.key,
                    "role" to role,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val publicPayload = mapOf(
                    "userId" to userId,
                    "username" to safeName,
                    "displayName" to safeDisplayName,
                    "bio" to "Exploring the BREEZY WORLD universe.",
                    "avatarPreset" to MediaPreset.NEON.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.set(ref, payload)
                batch.set(db.collection("publicProfiles").document(userId), publicPayload)
                batch.commit().await()
            } else {
                // Backfill public profile card if missing for an older account
                val pubRef = db.collection("publicProfiles").document(userId)
                val pubSnap = pubRef.get().await()
                if (!pubSnap.exists()) {
                    val existingUser = snap.toObject(UserProfile::class.java)
                    if (existingUser != null) {
                        val safeName = existingUser.username.trim().take(30)
                            .ifBlank { "Creator_${userId.take(5)}" }
                            .let { if (it.length < 2) "${it}_BW" else it }
                        val publicPayload = mutableMapOf<String, Any>(
                            "userId" to userId,
                            "username" to safeName,
                            "displayName" to existingUser.displayName.ifBlank { safeName }.take(50),
                            "bio" to existingUser.bio.take(200),
                            "avatarPreset" to existingUser.avatarPreset.ifBlank { MediaPreset.NEON.key },
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        if (existingUser.avatarUrl.isNotBlank()) {
                            publicPayload["avatarUrl"] = existingUser.avatarUrl.take(600)
                        }
                        pubRef.set(publicPayload).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        username: String,
        displayName: String,
        bio: String,
        avatarPreset: String,
        avatarUrl: String?
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cannot edit another user's profile." }
            val cleanName = username.trim()
            require(cleanName.length in 2..30) { "Username must be between 2 and 30 characters." }
            val cleanDisplayName = displayName.trim().ifBlank { cleanName }.take(50)
            val cleanBio = bio.trim().take(200)
            val safePreset = if (avatarPreset in setOf("neon", "arcade", "city", "studio", "custom")) {
                avatarPreset
            } else {
                MediaPreset.NEON.key
            }
            val updates = mutableMapOf<String, Any>(
                "username" to cleanName,
                "displayName" to cleanDisplayName,
                "bio" to cleanBio,
                "avatarPreset" to safePreset,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val publicPayload = mutableMapOf<String, Any>(
                "userId" to userId,
                "username" to cleanName,
                "displayName" to cleanDisplayName,
                "bio" to cleanBio,
                "avatarPreset" to safePreset,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!avatarUrl.isNullOrBlank()) {
                val safeAvatar = avatarUrl.take(600)
                updates["avatarUrl"] = safeAvatar
                publicPayload["avatarUrl"] = safeAvatar
            } else {
                updates["avatarUrl"] = ""
                publicPayload["avatarUrl"] = ""
            }
            val batch = db.batch()
            batch.update(db.collection("users").document(userId), updates)
            batch.set(db.collection("publicProfiles").document(userId), publicPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Public read — works for signed-out visitors and signed-in users alike
    fun observePublicProfiles(): Flow<List<PublicCreatorProfile>> = flow {
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PublicCreatorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Public read for a specific creator showcase profile
    fun observePublicProfile(userId: String): Flow<PublicCreatorProfile?> = flow {
        val path = "publicProfiles/$userId"
        emitAll(
            db.collection("publicProfiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(PublicCreatorProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    // Admin-only query: unfiltered users list matches rule `allow list: if isAdmin();`
    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun deleteUserProfile(targetUserId: String): Result<Unit> {
        val docPath = "users/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "User ID is required." }
            val batch = db.batch()
            batch.delete(db.collection("users").document(targetUserId))
            batch.delete(db.collection("publicProfiles").document(targetUserId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // Public read — matches rule: allow list: if existing().status == 'APPROVED'
    fun observeApprovedVideos(): Flow<List<VideoEdit>> = flow {
        val path = "videos"
        emitAll(
            db.collection("videos")
                .whereEqualTo("status", VideoStatus.APPROVED.name)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VideoEdit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Matches rule: allow list: if isSignedIn() && existing().creatorId == request.auth.uid
    fun observeMySubmissions(userId: String): Flow<List<VideoEdit>> = flow {
        val uid = requireUserId()
        val path = "videos"
        emitAll(
            db.collection("videos")
                .whereEqualTo("creatorId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VideoEdit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Admin-only query: unfiltered collection matches rule `isAdmin()`
    fun observeAllVideosForAdmin(): Flow<List<VideoEdit>> = flow {
        val uid = requireUserId()
        val path = "videos"
        emitAll(
            db.collection("videos")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VideoEdit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitVideo(
        creatorUsername: String,
        creatorAvatarPreset: String,
        title: String,
        description: String,
        category: VideoCategory,
        sourceType: VideoSourceType,
        videoUri: String,
        thumbnailUri: String?,
        thumbnailPreset: MediaPreset,
        durationLabel: String,
        publishImmediatelyAsAdmin: Boolean = false
    ): Result<String> {
        var docPath = "videos"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            require(cleanTitle.length in 2..80) { "Title must be between 2 and 80 characters." }
            val cleanUri = videoUri.trim()
            require(cleanUri.isNotBlank() && cleanUri.length <= 800) { "Please select a video file or enter a valid HTTPS video URL." }
            if (sourceType == VideoSourceType.REMOTE_URL) {
                require(cleanUri.startsWith("https://", ignoreCase = true)) {
                    "Video URL must start with https:// for secure playback on Android."
                }
            }
            val safeName = creatorUsername.trim().take(30).ifBlank { "Creator_${uid.take(5)}" }
            val safeStatus = if (isCurrentUserAdmin() && publishImmediatelyAsAdmin) {
                VideoStatus.APPROVED.name
            } else {
                VideoStatus.PENDING.name
            }
            val docRef = db.collection("videos").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "creatorId" to uid,
                "creatorUsername" to safeName,
                "creatorAvatarPreset" to creatorAvatarPreset,
                "title" to cleanTitle,
                "description" to description.trim().take(400),
                "category" to category.name,
                "videoSourceType" to sourceType.name,
                "videoUri" to cleanUri,
                "thumbnailPreset" to thumbnailPreset.key,
                "durationLabel" to durationLabel.ifBlank { "00:00" }.take(16),
                "status" to safeStatus,
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val safeThumb = thumbnailUri?.takeIf { it.isNotBlank() }?.take(800)
            if (safeThumb != null) {
                payload["thumbnailUri"] = safeThumb
            }

            docRef.set(payload).await()
            Result.success(safeStatus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun moderateVideo(
        videoId: String,
        newStatus: VideoStatus,
        note: String
    ): Result<Unit> {
        val docPath = "videos/$videoId"
        return try {
            val adminUid = requireUserId()
            require(videoId.isNotBlank()) { "Video ID is required." }
            val updates = mapOf(
                "status" to newStatus.name,
                "moderationNote" to note.trim().take(240),
                "reviewedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("videos").document(videoId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVideo(videoId: String): Result<Unit> {
        val docPath = "videos/$videoId"
        return try {
            requireUserId()
            require(videoId.isNotBlank()) { "Video ID is required." }
            db.collection("videos").document(videoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(videoId: String, currentLikesCount: Long): Result<Boolean> {
        val docPath = "videos/$videoId"
        return try {
            val uid = requireUserId()
            val videoRef = db.collection("videos").document(videoId)
            val likeRef = videoRef.collection("likes").document(uid)
            val existingLike = likeRef.get().await()
            val batch = db.batch()
            val nowLiked: Boolean
            if (existingLike.exists()) {
                val nextCount = (currentLikesCount - 1L).coerceAtLeast(0L)
                batch.delete(likeRef)
                batch.update(
                    videoRef,
                    mapOf(
                        "likesCount" to nextCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nowLiked = false
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    videoRef,
                    mapOf(
                        "likesCount" to (currentLikesCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nowLiked = true
            }
            batch.commit().await()
            Result.success(nowLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun hasUserLiked(videoId: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val snap = db.collection("videos").document(videoId)
                .collection("likes").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }
}
