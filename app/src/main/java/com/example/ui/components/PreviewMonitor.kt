package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.ClipType
import com.example.data.model.ColorFilterPreset
import com.example.data.model.TextPosition
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import com.example.data.model.activePlacedClipAt
import com.example.data.model.activeTextsAt
import com.example.data.model.buildComposeColorMatrix
import com.example.data.model.colorFromLong
import com.example.data.model.formatTimecode
import com.example.media.MediaInspector
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun PreviewMonitor(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    isLooping: Boolean,
    isMasterMuted: Boolean,
    isFullscreen: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipStart: () -> Unit,
    onSkipEnd: () -> Unit,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activePlaced = remember(project, playheadMs) { project.activePlacedClipAt(playheadMs) }
    val activeClip = activePlaced?.clip
    val activeTexts = remember(project, playheadMs) { project.activeTextsAt(playheadMs) }

    // Dedicated ExoPlayer for real video clip playback
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
        }
    }
    var loadedClipUri by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    // Keep ExoPlayer synchronized with active video clip
    LaunchedEffect(activeClip?.id, activeClip?.uriString, activeClip?.type, isPlaying, isMasterMuted, activeClip?.volume, activeClip?.isMuted, activeClip?.speed) {
        if (activeClip != null && activeClip.type == ClipType.VIDEO && !activeClip.uriString.isNullOrBlank()) {
            val targetUri = activeClip.uriString
            if (loadedClipUri != targetUri) {
                loadedClipUri = targetUri
                exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(targetUri)))
                exoPlayer.prepare()
            }
            val effectiveVol = if (isMasterMuted || activeClip.isMuted) 0f else activeClip.volume.coerceIn(0f, 1f)
            exoPlayer.volume = effectiveVol
            exoPlayer.playbackParameters = PlaybackParameters(activeClip.speed.coerceIn(0.25f, 3f))

            val localOffset = (playheadMs - (activePlaced?.timelineStartMs ?: 0L)).coerceAtLeast(0L)
            val desiredSourcePos = (activeClip.trimStartMs + (localOffset * activeClip.speed).toLong())
                .coerceIn(0L, activeClip.sourceDurationMs)

            if (abs(exoPlayer.currentPosition - desiredSourcePos) > if (isPlaying) 420L else 120L) {
                exoPlayer.seekTo(desiredSourcePos)
            }
            if (isPlaying && !exoPlayer.isPlaying) {
                exoPlayer.play()
            } else if (!isPlaying && exoPlayer.isPlaying) {
                exoPlayer.pause()
            }
        } else {
            if (exoPlayer.isPlaying) exoPlayer.pause()
        }
    }

    // Also update seek while scrubbing paused video
    LaunchedEffect(playheadMs) {
        if (!isPlaying && activeClip != null && activeClip.type == ClipType.VIDEO && !activeClip.uriString.isNullOrBlank()) {
            val localOffset = (playheadMs - (activePlaced?.timelineStartMs ?: 0L)).coerceAtLeast(0L)
            val desiredSourcePos = (activeClip.trimStartMs + (localOffset * activeClip.speed).toLong())
                .coerceIn(0L, activeClip.sourceDurationMs)
            if (abs(exoPlayer.currentPosition - desiredSourcePos) > 100L) {
                exoPlayer.seekTo(desiredSourcePos)
            }
        }
    }

    // Load bitmap if active clip is an image
    var activeImageBitmap by remember(activeClip?.uriString, activeClip?.type) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(activeClip?.uriString, activeClip?.type) {
        if (activeClip?.type == ClipType.IMAGE && !activeClip.uriString.isNullOrBlank()) {
            activeImageBitmap = MediaInspector.loadThumbnail(context, activeClip.uriString, isImage = true)
        } else {
            activeImageBitmap = null
        }
    }

    // Transition alpha calculation
    val transitionAlpha = remember(activePlaced, playheadMs) {
        if (activePlaced == null) 1f else {
            val local = (playheadMs - activePlaced.timelineStartMs).coerceAtLeast(0L)
            val dur = activePlaced.clip.effectiveDurationMs.coerceAtLeast(1L)
            val fadeWindow = (dur * 0.22f).coerceIn(250f, 800f)
            when (activePlaced.clip.transition) {
                TransitionType.NONE -> 1f
                TransitionType.FADE_IN -> (local / fadeWindow).coerceIn(0.08f, 1f)
                TransitionType.FADE_OUT -> ((dur - local) / fadeWindow).coerceIn(0.08f, 1f)
                TransitionType.CROSS_DISSOLVE -> {
                    val fadeInVal = (local / fadeWindow).coerceIn(0.18f, 1f)
                    val fadeOutVal = ((dur - local) / fadeWindow).coerceIn(0.18f, 1f)
                    minOf(fadeInVal, fadeOutVal)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .background(ObsidianVoid)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Preview Stage Container
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            val targetRatio = project.aspectRatio.ratio
            val containerRatio = maxWidth / maxHeight.coerceAtLeast(1.dp)
            val stageModifier = if (containerRatio > targetRatio) {
                Modifier
                    .height(maxHeight)
                    .aspectRatio(targetRatio)
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(targetRatio)
            }

            Box(
                modifier = stageModifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF04060A))
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (activeClip == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "টাইমলাইনে ক্লিপ যুক্ত করুন",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary,
                        )
                    }
                } else {
                    val colorFilter = remember(activeClip.filter, activeClip.brightness, activeClip.contrast, activeClip.saturation) {
                        ColorFilter.colorMatrix(
                            buildComposeColorMatrix(
                                filter = activeClip.filter,
                                brightness = activeClip.brightness,
                                contrast = activeClip.contrast,
                                saturation = activeClip.saturation,
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(transitionAlpha)
                            .graphicsLayer {
                                rotationZ = activeClip.rotationDegrees.toFloat()
                                scaleX = if (activeClip.flipHorizontal) -1f else 1f
                            },
                    ) {
                        when (activeClip.type) {
                            ClipType.VIDEO -> {
                                AndroidView(
                                    factory = { ctx ->
                                        PlayerView(ctx).apply {
                                            useController = false
                                            player = exoPlayer
                                            layoutParams = FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                            )
                                        }
                                    },
                                    update = { pv -> pv.player = exoPlayer },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                // Live filter color-grading tint preview on top of SurfaceView/PlayerView
                                LiveVideoFilterOverlay(
                                    filter = activeClip.filter,
                                    brightness = activeClip.brightness,
                                    contrast = activeClip.contrast,
                                )
                            }

                            ClipType.IMAGE -> {
                                val bmp = activeImageBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = activeClip.name,
                                        colorFilter = colorFilter,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(ObsidianElevated),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("ছবি লোড হচ্ছে...", color = TextSecondary)
                                    }
                                }
                            }

                            ClipType.COLOR_MATTE -> {
                                val c1 = colorFromLong(activeClip.matteColorHex)
                                val c2 = colorFromLong(activeClip.matteSecondaryHex)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(c1, c2.copy(alpha = 0.42f), c1)
                                            )
                                        ),
                                ) {
                                    // Subtle cinema grid & glowing ocean waves
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val step = size.width / 8f
                                        for (i in 1 until 8) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.05f),
                                                start = Offset(step * i, 0f),
                                                end = Offset(step * i, size.height),
                                                strokeWidth = 1f,
                                            )
                                        }
                                        val localProgress = if (activePlaced != null && activeClip.effectiveDurationMs > 0L) {
                                            ((playheadMs - activePlaced.timelineStartMs).toFloat() / activeClip.effectiveDurationMs)
                                                .coerceIn(0f, 1f)
                                        } else 0f
                                        drawCircle(
                                            color = c2.copy(alpha = 0.16f),
                                            radius = size.minDimension * (0.28f + localProgress * 0.1f),
                                            center = Offset(
                                                x = size.width * (0.22f + localProgress * 0.56f),
                                                y = size.height * 0.5f,
                                            ),
                                        )
                                    }
                                    // Filter tint
                                    LiveVideoFilterOverlay(
                                        filter = activeClip.filter,
                                        brightness = activeClip.brightness,
                                        contrast = activeClip.contrast,
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(horizontal = 24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(44.dp)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(c2)
                                        )
                                        Text(
                                            text = activeClip.matteSubtitle.ifBlank { activeClip.name },
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active Text Overlays rendered cleanly on top
                    activeTexts.forEach { overlay ->
                        val align = when (overlay.position) {
                            TextPosition.TOP -> Alignment.TopCenter
                            TextPosition.CENTER -> Alignment.Center
                            TextPosition.BOTTOM -> Alignment.BottomCenter
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            contentAlignment = align,
                        ) {
                            Surface(
                                color = if (overlay.showBackgroundPill) {
                                    colorFromLong(overlay.backgroundHex)
                                } else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = overlay.text,
                                    color = colorFromLong(overlay.colorHex),
                                    fontSize = overlay.fontSizeSp.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    // Corner aspect badge + clip name
                    androidx.compose.animation.AnimatedVisibility(
                        visible = activeClip.filter != ColorFilterPreset.NORMAL,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SagarCyan.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = activeClip.filter.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = SagarCyan,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = project.aspectRatio.badge,
                            style = MonoBadgeStyle,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // Studio Transport Bar
        Surface(
            color = ObsidianBase,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, StudioBorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Timecode Readout
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formatTimecode(playheadMs),
                        style = MonoTimecodeStyle,
                        color = SagarCyan,
                    )
                    Text(
                        text = "/ ${formatTimecode(project.totalDurationMs)}",
                        style = MonoTimecodeStyle,
                        color = TextMuted,
                    )
                }

                // Playback Transport Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    IconButton(
                        onClick = onSkipStart,
                        modifier = Modifier.testTag("transport_skip_start"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_skip_start),
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onStepBack,
                        modifier = Modifier.testTag("transport_step_back"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = stringResource(R.string.cd_step_back),
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = SagarCyan,
                        modifier = Modifier.testTag("transport_play_pause"),
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = TextOnAccent,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = onStepForward,
                        modifier = Modifier.testTag("transport_step_forward"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(R.string.cd_step_forward),
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    IconButton(
                        onClick = onSkipEnd,
                        modifier = Modifier.testTag("transport_skip_end"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_skip_end),
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Right Auxiliary Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    IconButton(
                        onClick = onToggleLoop,
                        modifier = Modifier.testTag("transport_loop"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "লুপ প্লেব্যাক",
                            tint = if (isLooping) SagarCyan else TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("transport_mute"),
                    ) {
                        Icon(
                            imageVector = if (isMasterMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = stringResource(R.string.cd_mute),
                            tint = if (isMasterMuted) Color(0xFFFF6B4A) else TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("transport_fullscreen"),
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) {
                                Icons.Rounded.FullscreenExit
                            } else {
                                Icons.Rounded.Fullscreen
                            },
                            contentDescription = "ফুলস্ক্রিন প্রিভিউ",
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveVideoFilterOverlay(
    filter: ColorFilterPreset,
    brightness: Float,
    contrast: Float,
) {
    val tint = when (filter) {
        ColorFilterPreset.NORMAL -> Color.Transparent
        ColorFilterPreset.CINEMATIC -> Color(0x280E3B55)
        ColorFilterPreset.VIVID -> Color(0x18FF6B4A)
        ColorFilterPreset.NOIR -> Color(0x8814181F)
        ColorFilterPreset.OCEAN_TEAL -> Color(0x2E00C2E0)
        ColorFilterPreset.WARM_SUNSET -> Color(0x2CF59E0B)
    }
    if (tint != Color.Transparent) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tint)
        )
    }
    if (brightness > 0.02f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = (brightness * 0.65f).coerceIn(0f, 0.35f)))
        )
    } else if (brightness < -0.02f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (abs(brightness) * 0.85f).coerceIn(0f, 0.55f)))
        )
    }
    if (contrast > 1.25f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = ((contrast - 1.2f) * 0.2f).coerceIn(0f, 0.16f)))
        )
    }
}
