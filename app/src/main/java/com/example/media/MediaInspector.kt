package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MediaProbeResult(
    val displayName: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val isImage: Boolean,
)

object MediaInspector {
    private val thumbnailCache = object : LruCache<String, Bitmap>(48) {}

    suspend fun probeUri(context: Context, uri: Uri, indexFallback: Int = 1): MediaProbeResult =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri).orEmpty()
            val isImage = mimeType.startsWith("image/")
            val displayName = queryDisplayName(context, uri)
                ?: if (isImage) "ছবি $indexFallback" else "ভিডিও $indexFallback"

            if (isImage) {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                runCatching {
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                }
                return@withContext MediaProbeResult(
                    displayName = displayName,
                    durationMs = 4000L,
                    width = opts.outWidth.coerceAtLeast(720),
                    height = opts.outHeight.coerceAtLeast(720),
                    isImage = true,
                )
            }

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 5000L
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: 1280
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 720
                MediaProbeResult(
                    displayName = displayName,
                    durationMs = dur.coerceAtLeast(800L),
                    width = w,
                    height = h,
                    isImage = false,
                )
            } catch (_: Throwable) {
                MediaProbeResult(
                    displayName = displayName,
                    durationMs = 5000L,
                    width = 1280,
                    height = 720,
                    isImage = false,
                )
            } finally {
                runCatching { retriever.release() }
            }
        }

    suspend fun loadThumbnail(
        context: Context,
        uriString: String,
        isImage: Boolean,
        frameTimeMs: Long = 500L,
    ): Bitmap? = withContext(Dispatchers.IO) {
        val key = "$uriString@${frameTimeMs / 500L}"
        thumbnailCache.get(key)?.let { return@withContext it }

        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext null
        val bitmap = if (isImage) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            }.getOrNull()
        } else {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val raw = retriever.getFrameAtTime(
                    frameTimeMs * 1000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                ) ?: retriever.frameAtTime
                raw?.let {
                    val targetW = 192
                    val targetH = ((it.height.toFloat() / it.width.coerceAtLeast(1)) * targetW)
                        .toInt().coerceIn(72, 192)
                    Bitmap.createScaledBitmap(it, targetW, targetH, true).also { scaled ->
                        if (scaled !== it) it.recycle()
                    }
                }
            } catch (_: Throwable) {
                null
            } finally {
                runCatching { retriever.release() }
            }
        }

        if (bitmap != null) {
            thumbnailCache.put(key, bitmap)
        }
        bitmap
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? =
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
}
