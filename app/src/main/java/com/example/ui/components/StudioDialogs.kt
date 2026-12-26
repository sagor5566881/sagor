package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ExportResolution
import com.example.data.model.VideoProject
import com.example.data.model.formatTimecode
import com.example.media.ExportState
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NewProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, aspectRatio: AspectRatioPreset) -> Unit,
) {
    var title by remember { mutableStateOf("আমার ভিডিও প্রজেক্ট") }
    var selectedRatio by remember { mutableStateOf(AspectRatioPreset.LANDSCAPE_16_9) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianPanel,
            border = BorderStroke(1.dp, StudioBorder),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "নতুন প্রজেক্ট তৈরি করুন",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "বন্ধ করুন", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    label = { Text("প্রজেক্টের নাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SagarCyan,
                        unfocusedBorderColor = StudioBorder,
                        focusedLabelColor = SagarCyan,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = SagarCyan,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_project_title_input"),
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ভিডিও ফ্রেম সাইজ (Aspect Ratio)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AspectRatioPreset.entries.forEach { preset ->
                            val isSelected = selectedRatio == preset
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedRatio = preset }
                                    .testTag("ratio_option_${preset.id}"),
                                color = if (isSelected) SagarCyan.copy(alpha = 0.16f) else ObsidianElevated,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) SagarCyan else StudioBorder,
                                ),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = preset.badge,
                                        style = MonoBadgeStyle,
                                        color = if (isSelected) SagarCyan else TextPrimary,
                                    )
                                    Text(
                                        text = preset.labelBn.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) TextPrimary else TextMuted,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, StudioBorder),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text("বাতিল", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { onCreate(title, selectedRatio) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SagarCyan,
                            contentColor = TextOnAccent,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("confirm_create_project_button"),
                    ) {
                        Text(
                            text = "তৈরি করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardShortcutsDialog(onDismiss: () -> Unit) {
    val shortcuts = remember {
        listOf(
            "Space" to "ভিডিও প্লে / পজ",
            "S / Ctrl+B" to "প্লেহেডে ক্লিপ স্প্লিট (কাট)",
            "← / →" to "১ সেকেন্ড পিছনে / সামনে",
            "Shift + ←/→" to "০.২ সেকেন্ড সূক্ষ্ম স্ক্রাব",
            "Delete" to "নির্বাচিত ক্লিপ বা টেক্সট মুছুন",
            "Ctrl + Z" to "আনডু (Undo)",
            "Ctrl + Y" to "রিডু (Redo)",
            "Ctrl + M" to "অডিও মিউট / আনমিউট",
            "Ctrl + S" to "প্রজেক্ট সংরক্ষণ",
            "Ctrl + O" to "নতুন ভিডিও ইমপোর্ট",
            "Ctrl + E" to "এক্সপোর্ট ডায়ালগ খুলুন",
            "F1 / ?" to "এই শর্টকাট তালিকা দেখুন",
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianPanel,
            border = BorderStroke(1.dp, StudioBorder),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.Keyboard, null, tint = SagarCyan)
                        Text(
                            text = "ক্রোমবুক কীবোর্ড শর্টকাট",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "বন্ধ করুন", tint = TextSecondary)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    shortcuts.forEach { (key, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianElevated.copy(alpha = 0.7f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                color = ObsidianBase,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SagarCyan.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = key,
                                    style = MonoBadgeStyle,
                                    color = SagarCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = SagarCyan, contentColor = TextOnAccent),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("ঠিক আছে", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ExportVideoDialog(
    project: VideoProject,
    exportState: ExportState,
    onStartExport: (ExportResolution) -> Unit,
    onCancelExport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var selectedRes by remember { mutableStateOf(ExportResolution.HD_720) }

    Dialog(onDismissRequest = { if (exportState !is ExportState.Running) onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianPanel,
            border = BorderStroke(1.dp, StudioBorder),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.FileDownload, null, tint = SagarCyan)
                        Text(
                            text = "ভিডিও এক্সপোর্ট (MP4)",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }
                    if (exportState !is ExportState.Running) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, "বন্ধ করুন", tint = TextSecondary)
                        }
                    }
                }

                // Summary Strip
                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("প্রজেক্ট", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(project.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("মোট সময়", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = formatTimecode(project.totalDurationMs),
                                style = MonoTimecodeStyle,
                                color = SagarCyan,
                            )
                        }
                    }
                }

                when (exportState) {
                    is ExportState.Idle -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "রেজোলিউশন বেছে নিন",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary,
                            )
                            ExportResolution.entries.forEach { res ->
                                val selected = selectedRes == res
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedRes = res }
                                        .testTag("export_res_${res.id}"),
                                    color = if (selected) SagarCyan.copy(alpha = 0.14f) else ObsidianBase,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) SagarCyan else StudioBorder,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = res.labelBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                        )
                                        Surface(
                                            color = if (selected) SagarCyan else ObsidianElevated,
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = res.shortBadge,
                                                style = MonoBadgeStyle,
                                                color = if (selected) TextOnAccent else TextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "রেন্ডারকৃত MP4 ফাইল আপনার ডিভাইসের Movies/AISagar ফোল্ডারে স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                border = BorderStroke(1.dp, StudioBorder),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("বাতিল", color = TextSecondary)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { onStartExport(selectedRes) },
                                colors = ButtonDefaults.buttonColors(containerColor = SagarCyan, contentColor = TextOnAccent),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("start_export_button"),
                            ) {
                                Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "রেন্ডার শুরু করুন",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    is ExportState.Running -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = exportState.stageBn,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            LinearProgressIndicator(
                                progress = { exportState.progressPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = SagarCyan,
                                trackColor = ObsidianElevated,
                            )
                            Text(
                                text = "${exportState.progressPercent}%",
                                style = MonoTimecodeStyle,
                                color = SagarCyan,
                            )
                            OutlinedButton(
                                onClick = onCancelExport,
                                border = BorderStroke(1.dp, StudioCoral),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("রেন্ডার বাতিল করুন", color = StudioCoral)
                            }
                        }
                    }

                    is ExportState.Success -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(34.dp))
                            }
                            Text(
                                text = "ভিডিও সফলভাবে এক্সপোর্ট হয়েছে!",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${exportState.fileName} (%.2f MB)".format(exportState.fileSizeMb),
                                style = MonoTimecodeStyle,
                                color = TextSecondary,
                            )
                            Text(
                                text = "Movies/AISagar ফোল্ডারে সংরক্ষিত",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/mp4"
                                            putExtra(Intent.EXTRA_STREAM, exportState.shareUri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "ভিডিও শেয়ার করুন")
                                        )
                                    },
                                    border = BorderStroke(1.dp, SagarCyan),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Share, null, tint = SagarCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("শেয়ার করুন", color = SagarCyan)
                                }
                                Button(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.buttonColors(containerColor = SagarCyan, contentColor = TextOnAccent),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("সম্পন্ন", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    is ExportState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Outlined.ErrorOutline, null, tint = ErrorCrimson, modifier = Modifier.size(36.dp))
                            Text(
                                text = exportState.messageBn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = StudioCoral, contentColor = TextOnAccent),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("বন্ধ করুন")
                            }
                        }
                    }
                }
            }
        }
    }
}
