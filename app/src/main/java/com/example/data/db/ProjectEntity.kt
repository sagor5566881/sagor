package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ClipType
import com.example.data.model.ColorFilterPreset
import com.example.data.model.TextOverlay
import com.example.data.model.TextPosition
import com.example.data.model.TransitionType
import com.example.data.model.VideoClip
import com.example.data.model.VideoProject
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val aspectRatioId: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val clipsJson: String,
    val textsJson: String,
)

fun VideoProject.toEntity(): ProjectEntity = ProjectEntity(
    id = id,
    title = title,
    aspectRatioId = aspectRatio.id,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
    clipsJson = clips.toClipsJson(),
    textsJson = textOverlays.toTextsJson(),
)

fun ProjectEntity.toDomain(): VideoProject = VideoProject(
    id = id,
    title = title,
    aspectRatio = AspectRatioPreset.fromId(aspectRatioId),
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
    clips = parseClipsJson(clipsJson),
    textOverlays = parseTextsJson(textsJson),
)

private fun List<VideoClip>.toClipsJson(): String {
    val array = JSONArray()
    forEach { clip ->
        val obj = JSONObject().apply {
            put("id", clip.id)
            put("name", clip.name)
            put("uriString", clip.uriString ?: JSONObject.NULL)
            put("type", clip.type.name)
            put("matteColorHex", clip.matteColorHex)
            put("matteSecondaryHex", clip.matteSecondaryHex)
            put("matteSubtitle", clip.matteSubtitle)
            put("sourceDurationMs", clip.sourceDurationMs)
            put("trimStartMs", clip.trimStartMs)
            put("trimEndMs", clip.trimEndMs)
            put("speed", clip.speed.toDouble())
            put("volume", clip.volume.toDouble())
            put("isMuted", clip.isMuted)
            put("rotationDegrees", clip.rotationDegrees)
            put("flipHorizontal", clip.flipHorizontal)
            put("filter", clip.filter.id)
            put("brightness", clip.brightness.toDouble())
            put("contrast", clip.contrast.toDouble())
            put("saturation", clip.saturation.toDouble())
            put("transition", clip.transition.id)
        }
        array.put(obj)
    }
    return array.toString()
}

private fun parseClipsJson(json: String): List<VideoClip> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val uriRaw = if (obj.isNull("uriString")) null else obj.optString("uriString").ifBlank { null }
                val typeName = obj.optString("type", ClipType.VIDEO.name)
                val clipType = runCatching { ClipType.valueOf(typeName) }.getOrDefault(ClipType.VIDEO)
                val sourceDuration = obj.optLong("sourceDurationMs", 5000L).coerceAtLeast(500L)
                add(
                    VideoClip(
                        id = obj.optString("id"),
                        name = obj.optString("name", "ক্লিপ ${i + 1}"),
                        uriString = uriRaw,
                        type = clipType,
                        matteColorHex = obj.optLong("matteColorHex", 0xFF0B2336),
                        matteSecondaryHex = obj.optLong("matteSecondaryHex", 0xFF00D4FF),
                        matteSubtitle = obj.optString("matteSubtitle", ""),
                        sourceDurationMs = sourceDuration,
                        trimStartMs = obj.optLong("trimStartMs", 0L).coerceIn(0L, sourceDuration),
                        trimEndMs = obj.optLong("trimEndMs", sourceDuration).coerceIn(500L, sourceDuration),
                        speed = obj.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 4.0f),
                        volume = obj.optDouble("volume", 1.0).toFloat().coerceIn(0f, 1.5f),
                        isMuted = obj.optBoolean("isMuted", false),
                        rotationDegrees = obj.optInt("rotationDegrees", 0),
                        flipHorizontal = obj.optBoolean("flipHorizontal", false),
                        filter = ColorFilterPreset.fromId(obj.optString("filter", "normal")),
                        brightness = obj.optDouble("brightness", 0.0).toFloat(),
                        contrast = obj.optDouble("contrast", 1.0).toFloat(),
                        saturation = obj.optDouble("saturation", 1.0).toFloat(),
                        transition = TransitionType.fromId(obj.optString("transition", "none")),
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private fun List<TextOverlay>.toTextsJson(): String {
    val array = JSONArray()
    forEach { overlay ->
        val obj = JSONObject().apply {
            put("id", overlay.id)
            put("text", overlay.text)
            put("startTimeMs", overlay.startTimeMs)
            put("durationMs", overlay.durationMs)
            put("position", overlay.position.id)
            put("fontSizeSp", overlay.fontSizeSp.toDouble())
            put("colorHex", overlay.colorHex)
            put("showBackgroundPill", overlay.showBackgroundPill)
            put("backgroundHex", overlay.backgroundHex)
        }
        array.put(obj)
    }
    return array.toString()
}

private fun parseTextsJson(json: String): List<TextOverlay> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    TextOverlay(
                        id = obj.optString("id"),
                        text = obj.optString("text", ""),
                        startTimeMs = obj.optLong("startTimeMs", 0L).coerceAtLeast(0L),
                        durationMs = obj.optLong("durationMs", 3000L).coerceAtLeast(500L),
                        position = TextPosition.fromId(obj.optString("position", "bottom")),
                        fontSizeSp = obj.optDouble("fontSizeSp", 24.0).toFloat().coerceIn(12f, 48f),
                        colorHex = obj.optLong("colorHex", 0xFFFFFFFF),
                        showBackgroundPill = obj.optBoolean("showBackgroundPill", true),
                        backgroundHex = obj.optLong("backgroundHex", 0xCC090B10),
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
