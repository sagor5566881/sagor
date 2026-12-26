package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

enum class AspectRatioPreset(
    val id: String,
    val labelBn: String,
    val badge: String,
    val ratio: Float,
    val exportWidth: Int,
    val exportHeight: Int,
) {
    LANDSCAPE_16_9("16_9", "ইউটিউব / ক্রোমবুক", "16:9", 16f / 9f, 1280, 720),
    PORTRAIT_9_16("9_16", "রিলস / শর্টস", "9:16", 9f / 16f, 720, 1280),
    SQUARE_1_1("1_1", "ইনস্টাগ্রাম স্কয়ার", "1:1", 1f, 720, 720),
    SOCIAL_4_5("4_5", "পোর্ট্রেট পোস্ট", "4:5", 4f / 5f, 720, 900);

    companion object {
        fun fromId(id: String): AspectRatioPreset =
            entries.firstOrNull { it.id == id } ?: LANDSCAPE_16_9
    }
}

enum class ExportResolution(
    val id: String,
    val labelBn: String,
    val shortBadge: String,
    val scaleFactor: Float,
) {
    FHD_1080("1080p", "১০৮০p ফুল এইচডি", "1080p", 1.5f),
    HD_720("720p", "৭২০p এইচডি", "720p", 1.0f),
    SD_480("480p", "৪৮০p স্ট্যান্ডার্ড", "480p", 0.66f);
}

enum class ClipType {
    VIDEO,
    IMAGE,
    COLOR_MATTE,
}

enum class ColorFilterPreset(
    val id: String,
    val labelBn: String,
    val previewColor: Long,
    val redScale: Float = 1f,
    val greenScale: Float = 1f,
    val blueScale: Float = 1f,
    val saturation: Float = 1f,
) {
    NORMAL("normal", "স্বাভাবিক", 0xFF64748B),
    CINEMATIC("cinematic", "সিনেম্যাটিক", 0xFF0EA5E9, 0.96f, 1.02f, 1.12f, 0.92f),
    VIVID("vivid", "উজ্জ্বল", 0xFFFF6B4A, 1.08f, 1.04f, 1.04f, 1.38f),
    NOIR("noir", "সাদা-কালো", 0xFF94A3B8, 1.0f, 1.0f, 1.0f, 0.0f),
    OCEAN_TEAL("ocean_teal", "সাগর টিল", 0xFF00D4FF, 0.85f, 1.08f, 1.18f, 1.15f),
    WARM_SUNSET("warm_sunset", "সূর্যাস্ত", 0xFFF59E0B, 1.18f, 1.02f, 0.82f, 1.22f);

    companion object {
        fun fromId(id: String): ColorFilterPreset =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

enum class TransitionType(val id: String, val labelBn: String) {
    NONE("none", "কোনটি নয়"),
    FADE_IN("fade_in", "ফেড ইন"),
    FADE_OUT("fade_out", "ফেড আউট"),
    CROSS_DISSOLVE("dissolve", "ডিজলভ");

    companion object {
        fun fromId(id: String): TransitionType =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class TextPosition(val id: String, val labelBn: String) {
    TOP("top", "উপরে"),
    CENTER("center", "মাঝে"),
    BOTTOM("bottom", "নিচে");

    companion object {
        fun fromId(id: String): TextPosition =
            entries.firstOrNull { it.id == id } ?: BOTTOM
    }
}

data class VideoClip(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val uriString: String? = null,
    val type: ClipType = ClipType.VIDEO,
    val matteColorHex: Long = 0xFF0B2336,
    val matteSecondaryHex: Long = 0xFF00D4FF,
    val matteSubtitle: String = "",
    val sourceDurationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = sourceDurationMs,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val isMuted: Boolean = false,
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val filter: ColorFilterPreset = ColorFilterPreset.NORMAL,
    val brightness: Float = 0f,     // -0.5f .. +0.5f
    val contrast: Float = 1f,       // 0.5f .. 1.6f
    val saturation: Float = 1f,     // 0.0f .. 2.0f
    val transition: TransitionType = TransitionType.NONE,
    val waveformSeeds: List<Float> = emptyList(),
) {
    val trimmedSourceDurationMs: Long
        get() = max(500L, trimEndMs - trimStartMs)

    val effectiveDurationMs: Long
        get() = max(400L, (trimmedSourceDurationMs / speed.coerceIn(0.25f, 4f)).toLong())
}

data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 3500L,
    val position: TextPosition = TextPosition.BOTTOM,
    val fontSizeSp: Float = 24f,
    val colorHex: Long = 0xFFFFFFFF,
    val showBackgroundPill: Boolean = true,
    val backgroundHex: Long = 0xCC090B10,
) {
    val endTimeMs: Long
        get() = startTimeMs + durationMs
}

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "নতুন ভিডিও প্রজেক্ট",
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.LANDSCAPE_16_9,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val clips: List<VideoClip> = emptyList(),
    val textOverlays: List<TextOverlay> = emptyList(),
) {
    val totalDurationMs: Long
        get() = clips.sumOf { it.effectiveDurationMs }

    val primaryThumbnailUri: String?
        get() = clips.firstOrNull { !it.uriString.isNullOrBlank() }?.uriString

    val primaryMatteColorHex: Long
        get() = clips.firstOrNull()?.matteColorHex ?: 0xFF0B2336

    val primaryMatteSecondaryHex: Long
        get() = clips.firstOrNull()?.matteSecondaryHex ?: 0xFF00D4FF
}

data class PlacedClip(
    val clip: VideoClip,
    val index: Int,
    val timelineStartMs: Long,
    val timelineEndMs: Long,
)

fun VideoProject.placedClips(): List<PlacedClip> {
    var cursor = 0L
    return clips.mapIndexed { idx, clip ->
        val start = cursor
        val end = start + clip.effectiveDurationMs
        cursor = end
        PlacedClip(clip = clip, index = idx, timelineStartMs = start, timelineEndMs = end)
    }
}

fun VideoProject.activePlacedClipAt(positionMs: Long): PlacedClip? {
    val placed = placedClips()
    if (placed.isEmpty()) return null
    val clamped = positionMs.coerceIn(0L, max(0L, totalDurationMs))
    return placed.firstOrNull { clamped >= it.timelineStartMs && clamped < it.timelineEndMs }
        ?: placed.last()
}

fun VideoProject.activeTextsAt(positionMs: Long): List<TextOverlay> =
    textOverlays.filter { positionMs >= it.startTimeMs && positionMs <= it.endTimeMs }

data class StudioTemplate(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val aspectRatio: AspectRatioPreset,
    val primaryHex: Long,
    val accentHex: Long,
    val buildProject: () -> VideoProject,
)

fun defaultStudioTemplates(): List<StudioTemplate> = listOf(
    StudioTemplate(
        id = "youtube_intro",
        titleBn = "ইউটিউব ইন্ট্রো (16:9)",
        subtitleBn = "৩টি সিন • টাইটেল কার্ড ও ট্রানজিশন",
        aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
        primaryHex = 0xFF092338,
        accentHex = 0xFF00D4FF,
        buildProject = {
            VideoProject(
                title = "ইউটিউব ইন্ট্রো",
                aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
                clips = listOf(
                    VideoClip(
                        name = "ইন্ট্রো সিন",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF092338,
                        matteSecondaryHex = 0xFF00D4FF,
                        matteSubtitle = "এআই সাগর স্টুডিও",
                        sourceDurationMs = 3500L,
                        trimEndMs = 3500L,
                        transition = TransitionType.FADE_IN,
                        filter = ColorFilterPreset.OCEAN_TEAL,
                    ),
                    VideoClip(
                        name = "মূল দৃশ্য কার্ড",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF1F1635,
                        matteSecondaryHex = 0xFFA78BFA,
                        matteSubtitle = "এখানে আপনার ভিডিও যুক্ত করুন",
                        sourceDurationMs = 4500L,
                        trimEndMs = 4500L,
                        transition = TransitionType.CROSS_DISSOLVE,
                    ),
                    VideoClip(
                        name = "আউটরো",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF331814,
                        matteSecondaryHex = 0xFFFF6B4A,
                        matteSubtitle = "সাবস্ক্রাইব করুন",
                        sourceDurationMs = 3000L,
                        trimEndMs = 3000L,
                        transition = TransitionType.FADE_OUT,
                    ),
                ),
                textOverlays = listOf(
                    TextOverlay(
                        text = "স্বাগতম আমাদের চ্যানেলে!",
                        startTimeMs = 300L,
                        durationMs = 3000L,
                        position = TextPosition.CENTER,
                        fontSizeSp = 26f,
                        colorHex = 0xFFFFFFFF,
                        showBackgroundPill = true,
                    ),
                    TextOverlay(
                        text = "লাইক ও সাবস্ক্রাইব করতে ভুলবেন না",
                        startTimeMs = 8200L,
                        durationMs = 2600L,
                        position = TextPosition.BOTTOM,
                        fontSizeSp = 20f,
                        colorHex = 0xFFFFD166,
                        showBackgroundPill = true,
                    ),
                ),
            )
        },
    ),
    StudioTemplate(
        id = "reels_story",
        titleBn = "রিলস / শর্টস স্টোরি (9:16)",
        subtitleBn = "দ্রুত কাট • ভার্টিক্যাল ফরম্যাট",
        aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
        primaryHex = 0xFF281236,
        accentHex = 0xFFFF6B4A,
        buildProject = {
            VideoProject(
                title = "রিলস স্টোরি",
                aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
                clips = listOf(
                    VideoClip(
                        name = "হুক সিন",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF281236,
                        matteSecondaryHex = 0xFFFF6B4A,
                        matteSubtitle = "দৃশ্য ১",
                        sourceDurationMs = 3000L,
                        trimEndMs = 3000L,
                        transition = TransitionType.FADE_IN,
                    ),
                    VideoClip(
                        name = "ক্লাইম্যাক্স",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF0B2E2B,
                        matteSecondaryHex = 0xFF10B981,
                        matteSubtitle = "দৃশ্য ২",
                        sourceDurationMs = 3000L,
                        trimEndMs = 3000L,
                        transition = TransitionType.CROSS_DISSOLVE,
                    ),
                ),
                textOverlays = listOf(
                    TextOverlay(
                        text = "আজকের সেরা টিপস",
                        startTimeMs = 200L,
                        durationMs = 2600L,
                        position = TextPosition.CENTER,
                        fontSizeSp = 24f,
                        colorHex = 0xFFFFFFFF,
                        showBackgroundPill = true,
                    ),
                ),
            )
        },
    ),
    StudioTemplate(
        id = "vlog_starter",
        titleBn = "ভ্লগ স্টার্টার (16:9)",
        subtitleBn = "ক্লিন টাইটেল ও সিনেমাটিক লুক",
        aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
        primaryHex = 0xFF0E2A2B,
        accentHex = 0xFF10B981,
        buildProject = {
            VideoProject(
                title = "আমার ভ্লগ",
                aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
                clips = listOf(
                    VideoClip(
                        name = "শিরোনাম কার্ড",
                        type = ClipType.COLOR_MATTE,
                        matteColorHex = 0xFF0E2A2B,
                        matteSecondaryHex = 0xFF10B981,
                        matteSubtitle = "নতুন পর্ব",
                        sourceDurationMs = 4000L,
                        trimEndMs = 4000L,
                        filter = ColorFilterPreset.CINEMATIC,
                        transition = TransitionType.FADE_IN,
                    ),
                ),
                textOverlays = listOf(
                    TextOverlay(
                        text = "আমার প্রতিদিনের গল্প",
                        startTimeMs = 400L,
                        durationMs = 3200L,
                        position = TextPosition.BOTTOM,
                        fontSizeSp = 22f,
                        colorHex = 0xFFFFFFFF,
                        showBackgroundPill = true,
                    ),
                ),
            )
        },
    ),
)

fun buildComposeColorMatrix(
    filter: ColorFilterPreset,
    brightness: Float,
    contrast: Float,
    saturation: Float,
): ColorMatrix {
    val totalSat = (filter.saturation * saturation).coerceIn(0f, 2.5f)
    val satMatrix = ColorMatrix().apply { setToSaturation(totalSat) }

    val c = contrast.coerceIn(0.4f, 2.0f)
    val bOffset = brightness * 255f + (1f - c) * 128f
    val adjMatrix = ColorMatrix(
        floatArrayOf(
            c * filter.redScale, 0f, 0f, 0f, bOffset,
            0f, c * filter.greenScale, 0f, 0f, bOffset,
            0f, 0f, c * filter.blueScale, 0f, bOffset,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    adjMatrix.timesAssign(satMatrix)
    return adjMatrix
}

fun formatTimecode(ms: Long): String {
    val safeMs = max(0L, ms)
    val totalSeconds = safeMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val tenths = (safeMs % 1000L) / 100L
    return "%02d:%02d.%d".format(minutes, seconds, tenths)
}

fun formatTimeShort(ms: Long): String {
    val safeMs = max(0L, ms)
    val totalSeconds = safeMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%02d:%02d".format(minutes, seconds)
}

fun formatRelativeTimeBn(timestampMs: Long): String {
    val diffSec = max(0L, (System.currentTimeMillis() - timestampMs) / 1000L)
    return when {
        diffSec < 60L -> "এইমাত্র"
        diffSec < 3600L -> "${diffSec / 60L} মিনিট আগে"
        diffSec < 86400L -> "${diffSec / 3600L} ঘণ্টা আগে"
        else -> "${diffSec / 86400L} দিন আগে"
    }
}

fun defaultWaveformForId(seedKey: String, count: Int = 24): List<Float> {
    var h = seedKey.hashCode().toLong() and 0xFFFFFFFFL
    return List(count) { i ->
        h = (h * 1103515245L + 12345L) and 0x7FFFFFFFL
        val raw = ((h shr 16) % 100) / 100f
        val envelope = 0.35f + 0.65f * min(1f, (i + 1).toFloat() / 3f)
        (0.18f + raw * 0.78f) * envelope
    }
}

fun colorFromLong(hex: Long): Color = Color(hex)
