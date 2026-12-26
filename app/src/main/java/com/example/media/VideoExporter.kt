package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.R
import com.example.data.model.ClipType
import com.example.data.model.ExportResolution
import com.example.data.model.VideoClip
import com.example.data.model.VideoProject
import java.io.File
import java.io.FileOutputStream

sealed interface ExportState {
    data object Idle : ExportState
    data class Running(val progressPercent: Int, val stageBn: String) : ExportState
    data class Success(
        val outputFile: File,
        val shareUri: Uri,
        val mediaStoreUri: Uri?,
        val fileSizeMb: Double,
        val fileName: String,
    ) : ExportState
    data class Error(val messageBn: String) : ExportState
}

@androidx.annotation.OptIn(UnstableApi::class)
class VideoExporter(private val context: Context) {

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null

    fun exportProject(
        project: VideoProject,
        resolution: ExportResolution,
        onState: (ExportState) -> Unit,
    ) {
        if (project.clips.isEmpty()) {
            onState(ExportState.Error("এক্সপোর্ট করার জন্য টাইমলাইনে অন্তত একটি ক্লিপ যোগ করুন।"))
            return
        }

        cancel()
        onState(ExportState.Running(2, "ক্লিপ ও ইফেক্ট প্রস্তুত হচ্ছে..."))

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeTitle = project.title
            .replace(Regex("[^a-zA-Z0-9_\\-\\u0980-\\u09FF]"), "_")
            .take(24)
            .ifBlank { "ai_sagar_video" }
        val fileName = "AISagar_${safeTitle}_${System.currentTimeMillis()}.mp4"
        val outputFile = File(exportDir, fileName)
        if (outputFile.exists()) outputFile.delete()

        val width = ((project.aspectRatio.exportWidth * resolution.scaleFactor).toInt() / 2) * 2
        val height = ((project.aspectRatio.exportHeight * resolution.scaleFactor).toInt() / 2) * 2

        val tempImages = mutableListOf<File>()
        try {
            val editedItems = project.clips.mapIndexed { index, clip ->
                buildEditedMediaItem(
                    clip = clip,
                    index = index,
                    width = width,
                    height = height,
                    project = project,
                    tempDir = exportDir,
                    tempFilesOut = tempImages,
                )
            }

            val sequence = EditedMediaItemSequence.Builder(editedItems).build()
            val composition = Composition.Builder(sequence).build()

            val transformer = Transformer.Builder(context)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, result: ExportResult) {
                        stopProgressPolling()
                        tempImages.forEach { runCatching { it.delete() } }

                        val savedUri = runCatching {
                            saveToMediaStore(context, outputFile, fileName)
                        }.getOrNull()

                        val shareUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            outputFile,
                        )
                        val sizeMb = outputFile.length() / (1024.0 * 1024.0)
                        onState(
                            ExportState.Success(
                                outputFile = outputFile,
                                shareUri = shareUri,
                                mediaStoreUri = savedUri,
                                fileSizeMb = sizeMb,
                                fileName = fileName,
                            )
                        )
                        activeTransformer = null
                    }

                    override fun onError(
                        composition: Composition,
                        result: ExportResult,
                        exception: ExportException,
                    ) {
                        stopProgressPolling()
                        tempImages.forEach { runCatching { it.delete() } }
                        activeTransformer = null
                        onState(
                            ExportState.Error(
                                "এক্সপোর্ট সম্পন্ন হয়নি: ${exception.localizedMessage ?: "ভিডিও কোডেক ত্রুটি"}। অন্য রেজোলিউশন বা ক্লিপ দিয়ে চেষ্টা করুন।"
                            )
                        )
                    }
                })
                .build()

            activeTransformer = transformer
            transformer.start(composition, outputFile.absolutePath)

            val holder = ProgressHolder()
            val runnable = object : Runnable {
                override fun run() {
                    val t = activeTransformer ?: return
                    val state = t.getProgress(holder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onState(
                            ExportState.Running(
                                progressPercent = holder.progress.coerceIn(5, 99),
                                stageBn = "ভিডিও রেন্ডার হচ্ছে (${holder.progress}%)...",
                            )
                        )
                    }
                    if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                        mainHandler.postDelayed(this, 350L)
                    }
                }
            }
            progressRunnable = runnable
            mainHandler.postDelayed(runnable, 350L)
        } catch (t: Throwable) {
            stopProgressPolling()
            tempImages.forEach { runCatching { it.delete() } }
            onState(
                ExportState.Error(
                    "এক্সপোর্ট শুরু করা যায়নি: ${t.localizedMessage ?: "অজানা ত্রুটি"}"
                )
            )
        }
    }

    fun cancel() {
        stopProgressPolling()
        activeTransformer?.let { runCatching { it.cancel() } }
        activeTransformer = null
    }

    private fun stopProgressPolling() {
        progressRunnable?.let { mainHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    private fun buildEditedMediaItem(
        clip: VideoClip,
        index: Int,
        width: Int,
        height: Int,
        project: VideoProject,
        tempDir: File,
        tempFilesOut: MutableList<File>,
    ): EditedMediaItem {
        val effects = buildVideoEffects(clip)

        return if (clip.type == ClipType.VIDEO && !clip.uriString.isNullOrBlank()) {
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(clip.uriString))
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                        .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 500L))
                        .build()
                )
                .build()

            EditedMediaItem.Builder(mediaItem)
                .setRemoveAudio(clip.isMuted || clip.volume <= 0.01f)
                .setEffects(androidx.media3.transformer.Effects(emptyList(), effects))
                .build()
        } else if (clip.type == ClipType.IMAGE && !clip.uriString.isNullOrBlank()) {
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(clip.uriString))
                .setImageDurationMs(clip.effectiveDurationMs)
                .build()

            EditedMediaItem.Builder(mediaItem)
                .setFrameRate(30)
                .setEffects(androidx.media3.transformer.Effects(emptyList(), effects))
                .build()
        } else {
            // Render Color Matte / Title Card clip to a real PNG frame so Media3 Transformer exports real H.264 MP4
            val pngFile = File(tempDir, "matte_${index}_${System.nanoTime()}.png")
            val activeText = project.textOverlays.firstOrNull {
                val clipStart = project.clips.take(index).sumOf { c -> c.effectiveDurationMs }
                val clipEnd = clipStart + clip.effectiveDurationMs
                it.startTimeMs < clipEnd && it.endTimeMs > clipStart
            }?.text
            renderMattePng(
                outputFile = pngFile,
                width = width,
                height = height,
                clip = clip,
                overlayText = activeText,
            )
            tempFilesOut.add(pngFile)

            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(pngFile))
                .setImageDurationMs(clip.effectiveDurationMs)
                .build()

            EditedMediaItem.Builder(mediaItem)
                .setFrameRate(30)
                .setEffects(androidx.media3.transformer.Effects(emptyList(), effects))
                .build()
        }
    }

    private fun buildVideoEffects(clip: VideoClip): List<Effect> {
        val list = mutableListOf<Effect>()
        val scaleX = if (clip.flipHorizontal) -1f else 1f
        if (clip.rotationDegrees % 360 != 0 || clip.flipHorizontal) {
            list.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees((clip.rotationDegrees % 360).toFloat())
                    .setScale(scaleX, 1f)
                    .build()
            )
        }
        val bBoost = (1f + clip.brightness).coerceIn(0.4f, 1.8f)
        val r = (clip.filter.redScale * bBoost).coerceIn(0.2f, 2.0f)
        val g = (clip.filter.greenScale * bBoost).coerceIn(0.2f, 2.0f)
        val b = (clip.filter.blueScale * bBoost).coerceIn(0.2f, 2.0f)
        if (r != 1f || g != 1f || b != 1f) {
            list.add(
                RgbAdjustment.Builder()
                    .setRedScale(r)
                    .setGreenScale(g)
                    .setBlueScale(b)
                    .build()
            )
        }
        return list
    }

    private fun renderMattePng(
        outputFile: File,
        width: Int,
        height: Int,
        clip: VideoClip,
        overlayText: String?,
    ) {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val startColor = clip.matteColorHex.toInt()
        val endColor = clip.matteSecondaryHex.toInt()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(startColor, blendColor(startColor, endColor, 0.35f)),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Accent bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = endColor
            alpha = 190
        }
        val barWidth = width * 0.14f
        canvas.drawRoundRect(
            RectF(
                (width - barWidth) / 2f,
                height * 0.41f,
                (width + barWidth) / 2f,
                height * 0.41f + 6f,
            ),
            4f, 4f, accentPaint
        )

        val typeface: Typeface = runCatching {
            ResourcesCompat.getFont(context, R.font.hind_siliguri)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        val mainText = overlayText?.ifBlank { null } ?: clip.matteSubtitle.ifBlank { clip.name }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = (width.coerceAtMost(height) * 0.085f).coerceAtLeast(28f)
            this.typeface = typeface
        }
        canvas.drawText(mainText, width / 2f, height * 0.54f, textPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 255, 255, 255)
            textAlign = Paint.Align.CENTER
            textSize = (width.coerceAtMost(height) * 0.032f).coerceAtLeast(16f)
            this.typeface = typeface
        }
        canvas.drawText("এআই সাগর স্টুডিও", width / 2f, height * 0.88f, brandPaint)

        FileOutputStream(outputFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        bmp.recycle()
    }

    private fun blendColor(c1: Int, c2: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val r = (Color.red(c1) * inv + Color.red(c2) * ratio).toInt()
        val g = (Color.green(c1) * inv + Color.green(c2) * ratio).toInt()
        val b = (Color.blue(c1) * inv + Color.blue(c2) * ratio).toInt()
        return Color.rgb(r, g, b)
    }

    private fun saveToMediaStore(context: Context, sourceFile: File, displayName: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AISagar")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        resolver.openOutputStream(uri)?.use { out ->
            sourceFile.inputStream().use { input -> input.copyTo(out) }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return uri
    }
}
