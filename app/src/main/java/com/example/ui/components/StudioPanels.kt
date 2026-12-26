package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ClipType
import com.example.data.model.ColorFilterPreset
import com.example.data.model.StudioTemplate
import com.example.data.model.TextOverlay
import com.example.data.model.TextPosition
import com.example.data.model.TransitionType
import com.example.data.model.VideoClip
import com.example.data.model.VideoProject
import com.example.data.model.colorFromLong
import com.example.data.model.defaultStudioTemplates
import com.example.data.model.formatTimecode
import com.example.ui.InspectorTab
import com.example.ui.LeftDockTab
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderSubtle
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackAudioEmerald
import com.example.ui.theme.TrackTextViolet

private data class MattePreset(
    val name: String,
    val subtitle: String,
    val primaryHex: Long,
    val accentHex: Long,
)

private val mattePresets = listOf(
    MattePreset("সাগর ইন্ট্রো", "স্বাগতম", 0xFF0A2438, 0xFF00D4FF),
    MattePreset("কোরাল সানসেট", "পরবর্তী দৃশ্য", 0xFF331814, 0xFFFF6B4A),
    MattePreset("রয়্যাল ভায়োলেট", "মূল বিষয়", 0xFF1F1635, 0xFFA78BFA),
    MattePreset("এমেরাল্ড নোট", "গুরুত্বপূর্ণ তথ্য", 0xFF0B2E2B, 0xFF10B981),
    MattePreset("ক্লাসিক ডার্ক", "ধন্যবাদ", 0xFF111520, 0xFFE2E8F0),
)

@Composable
fun LeftMediaDock(
    activeTab: LeftDockTab,
    project: VideoProject,
    onSelectTab: (LeftDockTab) -> Unit,
    onImportMedia: () -> Unit,
    onAddColorMatte: (name: String, primaryHex: Long, accentHex: Long, subtitle: String) -> Unit,
    onApplyTemplate: (StudioTemplate) -> Unit,
    onSelectClip: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val templates = remember { defaultStudioTemplates() }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ObsidianPanel),
    ) {
        // Tab Switcher Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBase)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LeftDockTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) SagarCyan.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, SagarCyan.copy(alpha = 0.5f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("left_tab_${tab.name.lowercase()}"),
                ) {
                    Text(
                        text = tab.labelBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SagarCyan else TextSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
        HorizontalDivider(color = StudioBorderSubtle)

        when (activeTab) {
            LeftDockTab.MEDIA -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Button(
                            onClick = onImportMedia,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SagarCyan,
                                contentColor = TextOnAccent,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dock_import_media_button"),
                        ) {
                            Icon(Icons.Rounded.UploadFile, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ভিডিও / ছবি যুক্ত করুন",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Icon(Icons.Outlined.PermMedia, null, tint = TextMuted, modifier = Modifier.size(15.dp))
                            Text(
                                text = "প্রজেক্টের ক্লিপ (${project.clips.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                    }

                    items(project.clips, key = { it.id }) { clip ->
                        Surface(
                            onClick = { onSelectClip(clip.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, StudioBorderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    colorFromLong(clip.matteColorHex),
                                                    colorFromLong(clip.matteSecondaryHex).copy(alpha = 0.6f),
                                                )
                                            )
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = clip.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = formatTimecode(clip.effectiveDurationMs),
                                        style = MonoBadgeStyle,
                                        color = TextMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LeftDockTab.CARDS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Text(
                            text = "টাইটেল / কালার কার্ড যোগ করুন",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                    items(mattePresets, key = { it.name }) { preset ->
                        Surface(
                            onClick = {
                                onAddColorMatte(preset.name, preset.primaryHex, preset.accentHex, preset.subtitle)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, StudioBorderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 48.dp, height = 32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    colorFromLong(preset.primaryHex),
                                                    colorFromLong(preset.accentHex),
                                                )
                                            )
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("ক্লিক করে টাইমলাইনে দিন", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Icon(Icons.Rounded.Add, null, tint = SagarCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            LeftDockTab.TEMPLATES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(templates, key = { it.id }) { tpl ->
                        Surface(
                            onClick = { onApplyTemplate(tpl) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, StudioBorderSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, null, tint = colorFromLong(tpl.accentHex), modifier = Modifier.size(16.dp))
                                    Text(tpl.aspectRatio.badge, style = MonoBadgeStyle, color = TextMuted)
                                }
                                Text(tpl.titleBn, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(tpl.subtitleBn, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RightInspectorPanel(
    activeTab: InspectorTab,
    selectedClip: VideoClip?,
    selectedText: TextOverlay?,
    onSelectTab: (InspectorTab) -> Unit,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onUpdateTrim: (String, Long, Long) -> Unit,
    onUpdateMatteDuration: (String, Long) -> Unit,
    onApplyFilter: (ColorFilterPreset) -> Unit,
    onApplyTransition: (TransitionType) -> Unit,
    onRotate: () -> Unit,
    onFlip: () -> Unit,
    onAddText: () -> Unit,
    onUpdateText: ((TextOverlay) -> TextOverlay) -> Unit,
    onDeleteText: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ObsidianPanel),
    ) {
        // Inspector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianBase)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            InspectorTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) SagarCyan.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, SagarCyan.copy(alpha = 0.5f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inspector_tab_${tab.name.lowercase()}"),
                ) {
                    Text(
                        text = tab.labelBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) SagarCyan else TextSecondary,
                        maxLines = 1,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = StudioBorderSubtle)

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (activeTab) {
                InspectorTab.ADJUST -> {
                    if (selectedClip == null) {
                        item { EmptyInspectorHint("এডিট করতে টাইমলাইন থেকে একটি ক্লিপ নির্বাচন করুন।") }
                    } else {
                        item {
                            ClipTitleBadge(selectedClip)
                        }

                        // Card subtitle editor if color matte
                        if (selectedClip.type == ClipType.COLOR_MATTE) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("কার্ডের শিরোনাম", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    OutlinedTextField(
                                        value = selectedClip.matteSubtitle,
                                        onValueChange = { txt -> onUpdateClip { it.copy(matteSubtitle = txt) } },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = studioTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            item {
                                InspectorSlider(
                                    label = "দৃশ্যের স্থায়িত্ব",
                                    valueText = "%.1f সে".format(selectedClip.sourceDurationMs / 1000f),
                                    value = selectedClip.sourceDurationMs.toFloat(),
                                    range = 1000f..15000f,
                                    onValueChange = { onUpdateMatteDuration(selectedClip.id, it.toLong()) },
                                )
                            }
                        } else {
                            // Trim Controls for real video / image clips
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("ট্রিম (কাটিং)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                    InspectorSlider(
                                        label = "শুরুর সময়",
                                        valueText = formatTimecode(selectedClip.trimStartMs),
                                        value = selectedClip.trimStartMs.toFloat(),
                                        range = 0f..(selectedClip.trimEndMs - 500L).coerceAtLeast(500L).toFloat(),
                                        onValueChange = {
                                            onUpdateTrim(selectedClip.id, it.toLong(), selectedClip.trimEndMs)
                                        },
                                    )
                                    InspectorSlider(
                                        label = "শেষের সময়",
                                        valueText = formatTimecode(selectedClip.trimEndMs),
                                        value = selectedClip.trimEndMs.toFloat(),
                                        range = (selectedClip.trimStartMs + 500L).toFloat()..selectedClip.sourceDurationMs.toFloat(),
                                        onValueChange = {
                                            onUpdateTrim(selectedClip.id, selectedClip.trimStartMs, it.toLong())
                                        },
                                    )
                                }
                            }
                        }

                        // Speed Selector
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ভিডিওর গতি (Speed)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { spd ->
                                        val active = kotlin.math.abs(selectedClip.speed - spd) < 0.05f
                                        Surface(
                                            onClick = { onUpdateClip { it.copy(speed = spd) } },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (active) SagarCyan.copy(alpha = 0.2f) else ObsidianElevated,
                                            border = BorderStroke(1.dp, if (active) SagarCyan else StudioBorder),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = "${spd}x",
                                                style = MonoBadgeStyle,
                                                color = if (active) SagarCyan else TextPrimary,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 10.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Transform Buttons
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ট্রান্সফর্ম", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onRotate,
                                        border = BorderStroke(1.dp, StudioBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.RotateRight, null, tint = SagarCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${selectedClip.rotationDegrees}°", color = TextPrimary, style = MonoBadgeStyle)
                                    }
                                    OutlinedButton(
                                        onClick = onFlip,
                                        border = BorderStroke(1.dp, if (selectedClip.flipHorizontal) SagarCyan else StudioBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Outlined.Flip, null, tint = if (selectedClip.flipHorizontal) SagarCyan else TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ফ্লিপ", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        // Transition Selector
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("ট্রানজিশন", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TransitionType.entries.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { t ->
                                                val active = selectedClip.transition == t
                                                Surface(
                                                    onClick = { onApplyTransition(t) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (active) SagarCyan.copy(alpha = 0.18f) else ObsidianElevated,
                                                    border = BorderStroke(1.dp, if (active) SagarCyan else StudioBorder),
                                                    modifier = Modifier.weight(1f),
                                                ) {
                                                    Text(
                                                        text = t.labelBn,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (active) SagarCyan else TextPrimary,
                                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                InspectorTab.COLOR -> {
                    if (selectedClip == null) {
                        item { EmptyInspectorHint("ফিল্টার প্রয়োগ করতে একটি ক্লিপ নির্বাচন করুন।") }
                    } else {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.ColorLens, null, tint = SagarCyan, modifier = Modifier.size(18.dp))
                                Text("কালার ফিল্টার প্রিসেট", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ColorFilterPreset.entries.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        pair.forEach { filter ->
                                            val active = selectedClip.filter == filter
                                            Surface(
                                                onClick = { onApplyFilter(filter) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (active) SagarCyan.copy(alpha = 0.16f) else ObsidianElevated,
                                                border = BorderStroke(
                                                    width = if (active) 1.5.dp else 1.dp,
                                                    color = if (active) SagarCyan else StudioBorder,
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("filter_chip_${filter.id}"),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(26.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(
                                                                Brush.horizontalGradient(
                                                                    listOf(
                                                                        colorFromLong(filter.previewColor).copy(alpha = 0.45f),
                                                                        colorFromLong(filter.previewColor),
                                                                    )
                                                                )
                                                            )
                                                    )
                                                    Text(
                                                        text = filter.labelBn,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (active) SagarCyan else TextPrimary,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            InspectorSlider(
                                label = "উজ্জ্বলতা (Brightness)",
                                valueText = "%+d%%".format((selectedClip.brightness * 100).toInt()),
                                value = selectedClip.brightness,
                                range = -0.4f..0.4f,
                                onValueChange = { b -> onUpdateClip { it.copy(brightness = b) } },
                            )
                        }
                        item {
                            InspectorSlider(
                                label = "কনট্রাস্ট (Contrast)",
                                valueText = "%.2fx".format(selectedClip.contrast),
                                value = selectedClip.contrast,
                                range = 0.6f..1.5f,
                                onValueChange = { c -> onUpdateClip { it.copy(contrast = c) } },
                            )
                        }
                        item {
                            InspectorSlider(
                                label = "স্যাচুরেশন (Saturation)",
                                valueText = "%.2fx".format(selectedClip.saturation),
                                value = selectedClip.saturation,
                                range = 0f..1.8f,
                                onValueChange = { s -> onUpdateClip { it.copy(saturation = s) } },
                            )
                        }
                    }
                }

                InspectorTab.AUDIO -> {
                    if (selectedClip == null) {
                        item { EmptyInspectorHint("অডিও নিয়ন্ত্রণ করতে একটি ক্লিপ নির্বাচন করুন।") }
                    } else {
                        item { ClipTitleBadge(selectedClip) }
                        item {
                            Surface(
                                color = ObsidianElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (selectedClip.isMuted) {
                                                Icons.AutoMirrored.Rounded.VolumeOff
                                            } else {
                                                Icons.AutoMirrored.Rounded.VolumeUp
                                            },
                                            contentDescription = null,
                                            tint = if (selectedClip.isMuted) StudioCoral else TrackAudioEmerald,
                                        )
                                        Text(
                                            text = "ক্লিপ মিউট করুন",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                        )
                                    }
                                    Switch(
                                        checked = selectedClip.isMuted,
                                        onCheckedChange = { m -> onUpdateClip { it.copy(isMuted = m) } },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = TextOnAccent,
                                            checkedTrackColor = StudioCoral,
                                        ),
                                    )
                                }
                            }
                        }
                        item {
                            InspectorSlider(
                                label = "ভলিউম লেভেল",
                                valueText = "${(selectedClip.volume * 100).toInt()}%",
                                value = selectedClip.volume,
                                range = 0f..1.5f,
                                accentColor = TrackAudioEmerald,
                                onValueChange = { v -> onUpdateClip { it.copy(volume = v, isMuted = v <= 0.01f) } },
                            )
                        }
                        if (selectedClip.type != ClipType.VIDEO) {
                            item {
                                Text(
                                    text = "নোট: টাইটেল কার্ড ও স্থির ছবিতে মূল অডিও ট্র্যাক থাকে না।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }

                InspectorTab.TEXT -> {
                    item {
                        Button(
                            onClick = onAddText,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TrackTextViolet,
                                contentColor = TextOnAccent,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Title, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "নতুন টেক্সট যুক্ত করুন",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    if (selectedText == null) {
                        item {
                            EmptyInspectorHint("সম্পাদনা করতে টাইমলাইনের T1 ট্র্যাক থেকে একটি টেক্সট নির্বাচন করুন বা নতুন টেক্সট যুক্ত করুন।")
                        }
                    } else {
                        item {
                            OutlinedTextField(
                                value = selectedText.text,
                                onValueChange = { txt -> onUpdateText { it.copy(text = txt) } },
                                label = { Text("টেক্সট লিখুন") },
                                shape = RoundedCornerShape(10.dp),
                                colors = studioTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("text_overlay_input"),
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("অবস্থান (Position)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextPosition.entries.forEach { pos ->
                                        val active = selectedText.position == pos
                                        Surface(
                                            onClick = { onUpdateText { it.copy(position = pos) } },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (active) TrackTextViolet.copy(alpha = 0.24f) else ObsidianElevated,
                                            border = BorderStroke(1.dp, if (active) TrackTextViolet else StudioBorder),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = pos.labelBn,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) TrackTextViolet else TextPrimary,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 10.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            InspectorSlider(
                                label = "ফন্টের আকার",
                                valueText = "${selectedText.fontSizeSp.toInt()}sp",
                                value = selectedText.fontSizeSp,
                                range = 14f..42f,
                                accentColor = TrackTextViolet,
                                onValueChange = { s -> onUpdateText { it.copy(fontSizeSp = s) } },
                            )
                        }
                        item {
                            InspectorSlider(
                                label = "স্থায়িত্ব",
                                valueText = "%.1f সে".format(selectedText.durationMs / 1000f),
                                value = selectedText.durationMs.toFloat(),
                                range = 1000f..12000f,
                                accentColor = TrackTextViolet,
                                onValueChange = { d -> onUpdateText { it.copy(durationMs = d.toLong()) } },
                            )
                        }
                        item {
                            val colors = listOf(0xFFFFFFFF, 0xFF00D4FF, 0xFFFFD166, 0xFFFF6B4A, 0xFF10B981, 0xFFA78BFA)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("টেক্সটের রঙ", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    colors.forEach { hex ->
                                        val isPicked = selectedText.colorHex == hex
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(colorFromLong(hex))
                                                .border(
                                                    width = if (isPicked) 2.5.dp else 1.dp,
                                                    color = if (isPicked) SagarCyan else StudioBorder,
                                                    shape = CircleShape,
                                                )
                                                .clickable { onUpdateText { it.copy(colorHex = hex) } },
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("ব্যাকগ্রাউন্ড বক্স", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Switch(
                                    checked = selectedText.showBackgroundPill,
                                    onCheckedChange = { show -> onUpdateText { it.copy(showBackgroundPill = show) } },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = TextOnAccent,
                                        checkedTrackColor = TrackTextViolet,
                                    ),
                                )
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { onDeleteText(selectedText.id) },
                                border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Outlined.Delete, null, tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("টেক্সট মুছে ফেলুন", color = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipTitleBadge(clip: VideoClip) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, StudioBorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.Tune, null, tint = SagarCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = clip.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatTimecode(clip.effectiveDurationMs),
                style = MonoBadgeStyle,
                color = SagarCyan,
            )
        }
    }
}

@Composable
private fun InspectorSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accentColor: Color = SagarCyan,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(valueText, style = MonoBadgeStyle, color = accentColor)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = ObsidianElevated,
            ),
        )
    }
}

@Composable
private fun EmptyInspectorHint(message: String) {
    Surface(
        color = ObsidianElevated.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, StudioBorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(14.dp),
        )
    }
}

@Composable
private fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SagarCyan,
    unfocusedBorderColor = StudioBorder,
    focusedLabelColor = SagarCyan,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = SagarCyan,
)
