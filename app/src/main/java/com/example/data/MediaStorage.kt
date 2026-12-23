package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class PersistedVideoAsset(
    val videoFileUri: String,
    val thumbnailFileUri: String?,
    val durationLabel: String
)

object MediaStorage {
    private const val DIR_VIDEOS = "breezy_videos"
    private const val DIR_THUMBS = "breezy_thumbs"
    private const val DIR_AVATARS = "breezy_avatars"
    private const val CUSTOM_LOGO_FILE = "breezy_custom_logo.png"

    fun customLogoFile(context: Context): File =
        File(context.applicationContext.filesDir, CUSTOM_LOGO_FILE)

    suspend fun persistVideo(context: Context, sourceUri: Uri): Result<PersistedVideoAsset> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                val videoDir = File(appCtx.filesDir, DIR_VIDEOS).apply { mkdirs() }
                val thumbDir = File(appCtx.filesDir, DIR_THUMBS).apply { mkdirs() }
                val assetId = UUID.randomUUID().toString().replace("-", "").take(16)
                val destFile = File(videoDir, "bw_$assetId.mp4")

                appCtx.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                } ?: error("Could not read the selected video file.")

                var thumbUri: String? = null
                var durationLabel = "00:00"
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(destFile.absolutePath)
                    val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                    if (durationMs > 0L) {
                        val totalSec = durationMs / 1000L
                        val mins = totalSec / 60L
                        val secs = totalSec % 60L
                        durationLabel = String.format(Locale.US, "%02d:%02d", mins, secs)
                    }
                    val frame: Bitmap? = retriever.getFrameAtTime(
                        (durationMs.coerceAtLeast(1000L) / 3L) * 1000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    ) ?: retriever.frameAtTime
                    if (frame != null) {
                        val thumbFile = File(thumbDir, "thumb_$assetId.jpg")
                        FileOutputStream(thumbFile).use { out ->
                            frame.compress(Bitmap.CompressFormat.JPEG, 82, out)
                        }
                        frame.recycle()
                        thumbUri = Uri.fromFile(thumbFile).toString()
                    }
                } catch (_: Exception) {
                    // Metadata extraction is best-effort; fallback preset art handles missing frames
                } finally {
                    try {
                        retriever.release()
                    } catch (_: Exception) {
                    }
                }

                PersistedVideoAsset(
                    videoFileUri = Uri.fromFile(destFile).toString(),
                    thumbnailFileUri = thumbUri,
                    durationLabel = durationLabel
                )
            }
        }

    suspend fun persistImage(
        context: Context,
        sourceUri: Uri,
        subdir: String = DIR_AVATARS,
        prefix: String = "img"
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val appCtx = context.applicationContext
            val dir = File(appCtx.filesDir, subdir).apply { mkdirs() }
            val destFile = File(dir, "${prefix}_${UUID.randomUUID().toString().take(12)}.jpg")
            appCtx.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: error("Could not read the selected image file.")
            Uri.fromFile(destFile).toString()
        }
    }

    suspend fun persistCustomLogo(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                val destFile = customLogoFile(appCtx)
                appCtx.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                    }
                } ?: error("Could not read logo image.")
                Uri.fromFile(destFile).toString()
            }
        }

    fun clearCustomLogo(context: Context) {
        val file = customLogoFile(context)
        if (file.exists()) file.delete()
    }
}
