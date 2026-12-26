package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClipType
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoClip
import com.example.data.model.VideoProject
import com.example.data.model.colorFromLong
import com.example.data.model.formatTimeShort
import com.example.data.model.placedClips
import com.example.media.MediaInspector
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderSubtle
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackAudioDark
import com.example.ui.theme.TrackAudioEmerald
import com.example.ui.theme.TrackTextDark
import com.example.ui.theme.TrackTextViolet
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun MultiTrackTimeline(
    project: VideoProject,
    selectedClipId: String?,
    selectedTextId: String?,
    playheadMs: Long,
    pixelsPerSecond: Float,
    isMasterMuted: Boolean,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectText: (String) -> Unit,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onAddMedia: () -> Unit,
    onAddText: () -> Unit,
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val placedClips = remember(project) { project.placedClips() }
    val totalMs = max(10_000L, project.totalDurationMs + 3_000L)
    val totalSeconds = (totalMs / 1000f)
    val timelineWidthDp = (totalSeconds * pixelsPerSecond).dp.coerceAtLeast(640.dp)
    val ppsPx = with(density) { pixelsPerSecond.dp.toPx() }
    val playheadOffsetPx = ((playheadMs / 1000f) * ppsPx).roundToInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianBase),
    ) {
        HorizontalDivider(color = StudioBorder)

        // Timeline Action Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianPanel)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                TimelineToolButton(
                    icon = Icons.Outlined.ContentCut,
                    label = "স্প্লিট",
                    enabled = project.clips.isNotEmpty(),
                    onClick = onSplit,
                    testTag = "timeline_split_button",
                )
                TimelineToolButton(
                    icon = Icons.Outlined.ContentCopy,
                    label = "ডুপ্লিকেট",
                    enabled = selectedClipId != null,
                    onClick = onDuplicate,
                    testTag = "timeline_duplicate_button",
                )
                TimelineToolButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    label = "বামে",
                    enabled = selectedClipId != null && project.clips.indexOfFirst { it.id == selectedClipId } > 0,
                    onClick = { onMoveClip(-1) },
                    testTag = "timeline_move_left_button",
                )
                TimelineToolButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    label = "ডানে",
                    enabled = selectedClipId != null && project.clips.indexOfFirst { it.id == selectedClipId } in 0 until project.clips.lastIndex,
                    onClick = { onMoveClip(1) },
                    testTag = "timeline_move_right_button",
                )
                TimelineToolButton(
                    icon = Icons.Outlined.Delete,
                    label = "মুছুন",
                    tint = ErrorCrimson,
                    enabled = selectedClipId != null || selectedTextId != null,
                    onClick = onDelete,
                    testTag = "timeline_delete_button",
                )

                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(StudioBorder)
                )
                Spacer(modifier = Modifier.width(8.dp))

                TimelineToolButton(
                    icon = Icons.Rounded.Add,
                    label = "মিডিয়া",
                    tint = SagarCyan,
                    onClick = onAddMedia,
                    testTag = "timeline_add_media_button",
                )
                TimelineToolButton(
                    icon = Icons.Rounded.Title,
                    label = "টেক্সট",
                    tint = TrackTextViolet,
                    onClick = onAddText,
                    testTag = "timeline_add_text_button",
                )
            }

            // Zoom Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                IconButton(
                    onClick = { onZoomChange(-20f) },
                    modifier = Modifier.testTag("timeline_zoom_out"),
                ) {
                    Icon(Icons.Rounded.Remove, "জুম আউট", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "${((pixelsPerSecond / 86f) * 100).roundToInt()}%",
                    style = MonoBadgeStyle,
                    color = TextMuted,
                )
                IconButton(
                    onClick = { onZoomChange(20f) },
                    modifier = Modifier.testTag("timeline_zoom_in"),
                ) {
                    Icon(Icons.Rounded.Add, "জুম ইন", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        HorizontalDivider(color = StudioBorderSubtle)

        // Tracks Row: Fixed Header Column + Horizontally Scrollable Canvas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            // Fixed Track Labels Column
            Column(
                modifier = Modifier
                    .width(58.dp)
                    .fillMaxHeight()
                    .background(ObsidianPanel),
            ) {
                // Ruler Spacer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(ObsidianVoid),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("সময়", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                HorizontalDivider(color = StudioBorderSubtle)

                TrackHeaderCell(
                    code = "V1",
                    icon = Icons.Outlined.Videocam,
                    accent = SagarCyan,
                    height = 60.dp,
                )
                HorizontalDivider(color = StudioBorderSubtle)

                TrackHeaderCell(
                    code = "T1",
                    icon = Icons.Outlined.TextFields,
                    accent = TrackTextViolet,
                    height = 36.dp,
                )
                HorizontalDivider(color = StudioBorderSubtle)

                TrackHeaderCell(
                    code = "A1",
                    icon = Icons.Outlined.GraphicEq,
                    accent = TrackAudioEmerald,
                    height = 38.dp,
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(StudioBorder)
            )

            // Scrollable Tracks Area + Playhead Needle
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(scrollState)
                    .background(ObsidianVoid),
            ) {
                Box(
                    modifier = Modifier
                        .width(timelineWidthDp)
                        .fillMaxHeight(),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Interactive Time Ruler
                        TimeRuler(
                            totalSeconds = totalSeconds.toInt(),
                            pixelsPerSecond = pixelsPerSecond,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .pointerInput(ppsPx, project.totalDurationMs) {
                                    detectTapGestures { offset ->
                                        val ms = ((offset.x / ppsPx) * 1000f).toLong()
                                        onSeek(ms)
                                    }
                                }
                                .pointerInput(ppsPx, project.totalDurationMs) {
                                    detectDragGestures { change, _ ->
                                        change.consume()
                                        val ms = ((change.position.x / ppsPx) * 1000f).toLong()
                                        onSeek(ms)
                                    }
                                },
                        )
                        HorizontalDivider(color = StudioBorderSubtle)

                        // V1 Video Track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(ObsidianBase.copy(alpha = 0.65f))
                                .padding(vertical = 5.dp),
                        ) {
                            placedClips.forEach { placed ->
                                val startDp = ((placed.timelineStartMs / 1000f) * pixelsPerSecond).dp
                                val widthDp = ((placed.clip.effectiveDurationMs / 1000f) * pixelsPerSecond)
                                    .dp
                                    .coerceAtLeast(36.dp)
                                VideoClipBlock(
                                    clip = placed.clip,
                                    isSelected = placed.clip.id == selectedClipId,
                                    onClick = { onSelectClip(placed.clip.id) },
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(widthDp - 2.dp)
                                        .fillMaxHeight(),
                                )
                            }
                            if (placedClips.isEmpty()) {
                                Text(
                                    text = "+ মিডিয়া বোতামে ক্লিক করে ভিডিও যুক্ত করুন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(start = 16.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = StudioBorderSubtle)

                        // T1 Text Overlay Track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .background(ObsidianBase.copy(alpha = 0.45f))
                                .padding(vertical = 4.dp),
                        ) {
                            project.textOverlays.forEach { overlay ->
                                val startDp = ((overlay.startTimeMs / 1000f) * pixelsPerSecond).dp
                                val widthDp = ((overlay.durationMs / 1000f) * pixelsPerSecond)
                                    .dp
                                    .coerceAtLeast(48.dp)
                                TextClipBlock(
                                    overlay = overlay,
                                    isSelected = overlay.id == selectedTextId,
                                    onClick = { onSelectText(overlay.id) },
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(widthDp)
                                        .fillMaxHeight(),
                                )
                            }
                        }
                        HorizontalDivider(color = StudioBorderSubtle)

                        // A1 Audio Waveform Track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .background(ObsidianBase.copy(alpha = 0.35f))
                                .padding(vertical = 5.dp),
                        ) {
                            placedClips.forEach { placed ->
                                val startDp = ((placed.timelineStartMs / 1000f) * pixelsPerSecond).dp
                                val widthDp = ((placed.clip.effectiveDurationMs / 1000f) * pixelsPerSecond)
                                    .dp
                                    .coerceAtLeast(36.dp)
                                AudioWaveformBlock(
                                    clip = placed.clip,
                                    isMuted = isMasterMuted || placed.clip.isMuted || placed.clip.type != ClipType.VIDEO,
                                    isSelected = placed.clip.id == selectedClipId,
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(widthDp - 2.dp)
                                        .fillMaxHeight(),
                                )
                            }
                        }
                    }

                    // Playhead Coral Vertical Needle + Draggable Diamond Cap
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(playheadOffsetPx - 12, 0) }
                            .width(24.dp)
                            .fillMaxHeight()
                            .pointerInput(ppsPx, project.totalDurationMs) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val deltaMs = ((dragAmount.x / ppsPx) * 1000f).toLong()
                                    onSeek(playheadMs + deltaMs)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cap = Path().apply {
                                moveTo(cx - 7.dp.toPx(), 2.dp.toPx())
                                lineTo(cx + 7.dp.toPx(), 2.dp.toPx())
                                lineTo(cx + 7.dp.toPx(), 11.dp.toPx())
                                lineTo(cx, 19.dp.toPx())
                                lineTo(cx - 7.dp.toPx(), 11.dp.toPx())
                                close()
                            }
                            drawPath(cap, color = StudioCoral)
                            drawLine(
                                color = StudioCoral,
                                start = Offset(cx, 17.dp.toPx()),
                                end = Offset(cx, size.height),
                                strokeWidth = 2.dp.toPx(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
    tint: Color = TextPrimary,
) {
    val activeTint = if (enabled) tint else TextMuted.copy(alpha = 0.45f)
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = activeTint,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = activeTint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TrackHeaderCell(
    code: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    height: androidx.compose.ui.unit.Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = code, tint = accent, modifier = Modifier.size(15.dp))
        Text(text = code, style = MonoBadgeStyle, color = TextMuted)
    }
}

@Composable
private fun TimeRuler(
    totalSeconds: Int,
    pixelsPerSecond: Float,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(ObsidianVoid)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pps = pixelsPerSecond.dp.toPx()
            for (sec in 0..totalSeconds) {
                val x = sec * pps
                val isMajor = sec % 2 == 0 || pixelsPerSecond >= 110f
                drawLine(
                    color = if (isMajor) StudioBorder else StudioBorderSubtle,
                    start = Offset(x, if (isMajor) size.height * 0.48f else size.height * 0.72f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
        val step = if (pixelsPerSecond < 60f) 4 else if (pixelsPerSecond < 95f) 2 else 1
        for (sec in 0..totalSeconds step step) {
            Text(
                text = formatTimeShort(sec * 1000L),
                style = MonoBadgeStyle.copy(fontSize = 9.sp),
                color = TextMuted,
                modifier = Modifier
                    .offset(x = (sec * pixelsPerSecond).dp + 3.dp, y = 2.dp),
            )
        }
    }
}

@Composable
private fun VideoClipBlock(
    clip: VideoClip,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var thumb by remember(clip.uriString, clip.trimStartMs) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(clip.uriString, clip.type, clip.trimStartMs) {
        if (!clip.uriString.isNullOrBlank()) {
            thumb = MediaInspector.loadThumbnail(
                context = context,
                uriString = clip.uriString,
                isImage = clip.type == ClipType.IMAGE,
                frameTimeMs = clip.trimStartMs + 250L,
            )
        } else {
            thumb = null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        colorFromLong(clip.matteColorHex),
                        colorFromLong(clip.matteSecondaryHex).copy(alpha = 0.52f),
                    )
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) SagarCyan else StudioBorder,
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .testTag("timeline_clip_${clip.id}"),
    ) {
        val bmp = thumb
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = clip.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
            )
        }

        // Trim side grips when selected
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(SagarCyan)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(SagarCyan)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = clip.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "%.1fসে".format(clip.effectiveDurationMs / 1000f),
                        style = MonoBadgeStyle.copy(fontSize = 9.sp),
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    if (clip.transition != TransitionType.NONE) {
                        Text(
                            text = "• ${clip.transition.labelBn}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = SagarCyan,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextClipBlock(
    overlay: TextOverlay,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("timeline_text_${overlay.id}"),
        color = if (isSelected) TrackTextViolet.copy(alpha = 0.42f) else TrackTextDark,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) TrackTextViolet else TrackTextViolet.copy(alpha = 0.45f),
        ),
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                Icons.Rounded.Title,
                contentDescription = null,
                tint = TrackTextViolet,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = overlay.text,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AudioWaveformBlock(
    clip: VideoClip,
    isMuted: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isMuted) ObsidianElevated.copy(alpha = 0.55f) else TrackAudioDark)
            .border(
                width = 1.dp,
                color = if (isSelected) SagarCyan.copy(alpha = 0.65f) else if (isMuted) StudioBorderSubtle else TrackAudioEmerald.copy(alpha = 0.45f),
                shape = RoundedCornerShape(6.dp),
            ),
    ) {
        if (isMuted) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = if (clip.type == ClipType.VIDEO) "মিউট" else "অডিও নেই",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextMuted,
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                val seeds = if (clip.waveformSeeds.isNotEmpty()) clip.waveformSeeds else listOf(0.4f, 0.7f, 0.5f, 0.8f)
                val barGap = 4.dp.toPx()
                val barWidth = 2.dp.toPx()
                val totalBars = ((size.width / (barWidth + barGap)).toInt()).coerceAtLeast(1)
                for (i in 0 until totalBars) {
                    val amp = seeds[i % seeds.size] * clip.volume.coerceIn(0.15f, 1.2f)
                    val barH = (size.height * amp).coerceIn(3f, size.height)
                    val x = i * (barWidth + barGap)
                    drawRoundRect(
                        color = TrackAudioEmerald.copy(alpha = 0.8f),
                        topLeft = Offset(x, (size.height - barH) / 2f),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                }
            }
        }
    }
}
