package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ColorFilterPreset
import com.example.data.model.StudioTemplate
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoClip
import com.example.ui.InspectorTab
import com.example.ui.LeftDockTab
import com.example.ui.StudioUiState
import com.example.ui.components.LeftMediaDock
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.PreviewMonitor
import com.example.ui.components.RightInspectorPanel
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderSubtle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    uiState: StudioUiState,
    onNavigateHome: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAspectRatioChange: (AspectRatioPreset) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onExportClick: () -> Unit,
    onShowShortcuts: () -> Unit,
    onImportMedia: () -> Unit,
    onSelectLeftTab: (LeftDockTab) -> Unit,
    onSelectInspectorTab: (InspectorTab) -> Unit,
    onAddColorMatte: (String, Long, Long, String) -> Unit,
    onApplyTemplate: (StudioTemplate) -> Unit,
    onSelectClip: (String) -> Unit,
    onSelectText: (String) -> Unit,
    onSeek: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipStart: () -> Unit,
    onSkipEnd: () -> Unit,
    onStepBack: () -> Unit,
    onStepForward: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onAddText: () -> Unit,
    onZoomChange: (Float) -> Unit,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onUpdateTrim: (String, Long, Long) -> Unit,
    onUpdateMatteDuration: (String, Long) -> Unit,
    onApplyFilter: (ColorFilterPreset) -> Unit,
    onApplyTransition: (TransitionType) -> Unit,
    onRotate: () -> Unit,
    onFlip: () -> Unit,
    onUpdateText: ((TextOverlay) -> TextOverlay) -> Unit,
    onDeleteText: (String) -> Unit,
) {
    val project = uiState.project ?: return
    val selectedClip = remember(project, uiState.selectedClipId) {
        project.clips.firstOrNull { it.id == uiState.selectedClipId }
    }
    val selectedText = remember(project, uiState.selectedTextId) {
        project.textOverlays.firstOrNull { it.id == uiState.selectedTextId }
    }

    // Handle Android / ChromeOS back button cleanly
    BackHandler {
        if (uiState.isFullscreenPreview) {
            onToggleFullscreen()
        } else {
            onNavigateHome()
        }
    }

    // For compact / portrait windows, allow bottom sheet inspector
    var compactSheetMode by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val isDesktopWide = maxWidth >= 840.dp
        val isLargeDesktop = maxWidth >= 1120.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Studio Header Bar
            EditorTopBar(
                title = project.title,
                aspectRatio = project.aspectRatio,
                savedLabel = uiState.lastSavedLabelBn,
                isSaving = uiState.isSaving,
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                isWide = isDesktopWide,
                onNavigateHome = onNavigateHome,
                onTitleChange = onTitleChange,
                onAspectRatioChange = onAspectRatioChange,
                onUndo = onUndo,
                onRedo = onRedo,
                onSave = onSave,
                onShowShortcuts = onShowShortcuts,
                onExportClick = onExportClick,
            )

            HorizontalDivider(color = StudioBorder)

            if (uiState.isFullscreenPreview) {
                PreviewMonitor(
                    project = project,
                    playheadMs = uiState.playheadMs,
                    isPlaying = uiState.isPlaying,
                    isLooping = uiState.isLooping,
                    isMasterMuted = uiState.isMasterMuted,
                    isFullscreen = true,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipStart = onSkipStart,
                    onSkipEnd = onSkipEnd,
                    onStepBack = onStepBack,
                    onStepForward = onStepForward,
                    onToggleLoop = onToggleLoop,
                    onToggleMute = onToggleMute,
                    onToggleFullscreen = onToggleFullscreen,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else if (isDesktopWide) {
                // Classic 4-Zone Chromebook Desktop NLE Layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.58f),
                ) {
                    // Left Media / Cards / Templates Dock
                    LeftMediaDock(
                        activeTab = uiState.leftDockTab,
                        project = project,
                        onSelectTab = onSelectLeftTab,
                        onImportMedia = onImportMedia,
                        onAddColorMatte = onAddColorMatte,
                        onApplyTemplate = onApplyTemplate,
                        onSelectClip = onSelectClip,
                        modifier = Modifier.width(if (isLargeDesktop) 264.dp else 218.dp),
                    )
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(StudioBorder))

                    // Center Monitor Preview Stage
                    PreviewMonitor(
                        project = project,
                        playheadMs = uiState.playheadMs,
                        isPlaying = uiState.isPlaying,
                        isLooping = uiState.isLooping,
                        isMasterMuted = uiState.isMasterMuted,
                        isFullscreen = false,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipStart = onSkipStart,
                        onSkipEnd = onSkipEnd,
                        onStepBack = onStepBack,
                        onStepForward = onStepForward,
                        onToggleLoop = onToggleLoop,
                        onToggleMute = onToggleMute,
                        onToggleFullscreen = onToggleFullscreen,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(StudioBorder))

                    // Right Inspector Panel
                    RightInspectorPanel(
                        activeTab = uiState.inspectorTab,
                        selectedClip = selectedClip,
                        selectedText = selectedText,
                        onSelectTab = onSelectInspectorTab,
                        onUpdateClip = onUpdateClip,
                        onUpdateTrim = onUpdateTrim,
                        onUpdateMatteDuration = onUpdateMatteDuration,
                        onApplyFilter = onApplyFilter,
                        onApplyTransition = onApplyTransition,
                        onRotate = onRotate,
                        onFlip = onFlip,
                        onAddText = onAddText,
                        onUpdateText = onUpdateText,
                        onDeleteText = onDeleteText,
                        modifier = Modifier.width(if (isLargeDesktop) 292.dp else 248.dp),
                    )
                }

                // Bottom Multi-Track Timeline
                MultiTrackTimeline(
                    project = project,
                    selectedClipId = uiState.selectedClipId,
                    selectedTextId = uiState.selectedTextId,
                    playheadMs = uiState.playheadMs,
                    pixelsPerSecond = uiState.timelinePixelsPerSecond,
                    isMasterMuted = uiState.isMasterMuted,
                    onSeek = onSeek,
                    onSelectClip = onSelectClip,
                    onSelectText = onSelectText,
                    onSplit = onSplit,
                    onDuplicate = onDuplicate,
                    onDelete = onDelete,
                    onMoveClip = onMoveClip,
                    onAddMedia = onImportMedia,
                    onAddText = onAddText,
                    onZoomChange = onZoomChange,
                    modifier = Modifier.weight(0.42f).fillMaxWidth(),
                )
            } else {
                // Compact / Medium Adaptive Layout (Phones & Narrow Split Windows)
                PreviewMonitor(
                    project = project,
                    playheadMs = uiState.playheadMs,
                    isPlaying = uiState.isPlaying,
                    isLooping = uiState.isLooping,
                    isMasterMuted = uiState.isMasterMuted,
                    isFullscreen = false,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipStart = onSkipStart,
                    onSkipEnd = onSkipEnd,
                    onStepBack = onStepBack,
                    onStepForward = onStepForward,
                    onToggleLoop = onToggleLoop,
                    onToggleMute = onToggleMute,
                    onToggleFullscreen = onToggleFullscreen,
                    modifier = Modifier.weight(0.56f).fillMaxWidth(),
                )

                MultiTrackTimeline(
                    project = project,
                    selectedClipId = uiState.selectedClipId,
                    selectedTextId = uiState.selectedTextId,
                    playheadMs = uiState.playheadMs,
                    pixelsPerSecond = uiState.timelinePixelsPerSecond,
                    isMasterMuted = uiState.isMasterMuted,
                    onSeek = onSeek,
                    onSelectClip = onSelectClip,
                    onSelectText = onSelectText,
                    onSplit = onSplit,
                    onDuplicate = onDuplicate,
                    onDelete = onDelete,
                    onMoveClip = onMoveClip,
                    onAddMedia = onImportMedia,
                    onAddText = onAddText,
                    onZoomChange = onZoomChange,
                    modifier = Modifier.weight(0.44f).fillMaxWidth(),
                )

                // Compact Bottom Tool Strip
                HorizontalDivider(color = StudioBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianPanel)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CompactToolChip(Icons.Outlined.PermMedia, "মিডিয়া") { compactSheetMode = "MEDIA" }
                    CompactToolChip(Icons.Outlined.Tune, "এডিট") {
                        onSelectInspectorTab(InspectorTab.ADJUST)
                        compactSheetMode = "INSPECTOR"
                    }
                    CompactToolChip(Icons.Outlined.ColorLens, "ফিল্টার") {
                        onSelectInspectorTab(InspectorTab.COLOR)
                        compactSheetMode = "INSPECTOR"
                    }
                    CompactToolChip(Icons.Outlined.GraphicEq, "অডিও") {
                        onSelectInspectorTab(InspectorTab.AUDIO)
                        compactSheetMode = "INSPECTOR"
                    }
                    CompactToolChip(Icons.Rounded.Title, "টেক্সট") {
                        onSelectInspectorTab(InspectorTab.TEXT)
                        compactSheetMode = "INSPECTOR"
                    }
                }
            }
        }

        // Modal sheet for compact mode editing panels
        if (!isDesktopWide && compactSheetMode != null) {
            ModalBottomSheet(
                onDismissRequest = { compactSheetMode = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = ObsidianPanel,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                ) {
                    if (compactSheetMode == "MEDIA") {
                        LeftMediaDock(
                            activeTab = uiState.leftDockTab,
                            project = project,
                            onSelectTab = onSelectLeftTab,
                            onImportMedia = {
                                compactSheetMode = null
                                onImportMedia()
                            },
                            onAddColorMatte = { name, c1, c2, sub ->
                                onAddColorMatte(name, c1, c2, sub)
                                compactSheetMode = null
                            },
                            onApplyTemplate = {
                                onApplyTemplate(it)
                                compactSheetMode = null
                            },
                            onSelectClip = {
                                onSelectClip(it)
                                compactSheetMode = null
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        RightInspectorPanel(
                            activeTab = uiState.inspectorTab,
                            selectedClip = selectedClip,
                            selectedText = selectedText,
                            onSelectTab = onSelectInspectorTab,
                            onUpdateClip = onUpdateClip,
                            onUpdateTrim = onUpdateTrim,
                            onUpdateMatteDuration = onUpdateMatteDuration,
                            onApplyFilter = onApplyFilter,
                            onApplyTransition = onApplyTransition,
                            onRotate = onRotate,
                            onFlip = onFlip,
                            onAddText = onAddText,
                            onUpdateText = onUpdateText,
                            onDeleteText = onDeleteText,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorTopBar(
    title: String,
    aspectRatio: AspectRatioPreset,
    savedLabel: String,
    isSaving: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    isWide: Boolean,
    onNavigateHome: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAspectRatioChange: (AspectRatioPreset) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onShowShortcuts: () -> Unit,
    onExportClick: () -> Unit,
) {
    var ratioMenuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianBase)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Back + Brand Logo + Editable Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
        ) {
            IconButton(
                onClick = onNavigateHome,
                modifier = Modifier.testTag("editor_back_home_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_home),
                    tint = TextPrimary,
                )
            }
            if (isWide) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aisagar_fg),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    cursorBrush = SolidColor(SagarCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_project_title_input"),
                )
                AnimatedVisibility(visible = isWide) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSaving) SagarCyan else SuccessGreen)
                        )
                        Text(
                            text = if (isSaving) "সংরক্ষণ হচ্ছে..." else savedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }
            }
        }

        // Right Controls: Aspect Ratio, Undo/Redo, Save, Shortcuts, Export
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box {
                Surface(
                    onClick = { ratioMenuOpen = true },
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.testTag("editor_ratio_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.AspectRatio, null, tint = SagarCyan, modifier = Modifier.size(15.dp))
                        Text(aspectRatio.badge, style = MonoBadgeStyle, color = TextPrimary)
                    }
                }
                DropdownMenu(
                    expanded = ratioMenuOpen,
                    onDismissRequest = { ratioMenuOpen = false },
                    containerColor = ObsidianElevated,
                ) {
                    AspectRatioPreset.entries.forEach { preset ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${preset.badge}  •  ${preset.labelBn}",
                                    color = if (preset == aspectRatio) SagarCyan else TextPrimary,
                                )
                            },
                            onClick = {
                                ratioMenuOpen = false
                                onAspectRatioChange(preset)
                            },
                        )
                    }
                }
            }

            IconButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier.testTag("editor_undo_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = stringResource(R.string.action_undo),
                    tint = if (canUndo) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onRedo,
                enabled = canRedo,
                modifier = Modifier.testTag("editor_redo_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Redo,
                    contentDescription = stringResource(R.string.action_redo),
                    tint = if (canRedo) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp),
                )
            }

            if (isWide) {
                IconButton(
                    onClick = onSave,
                    modifier = Modifier.testTag("editor_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = stringResource(R.string.action_save),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onShowShortcuts,
                    modifier = Modifier.testTag("editor_shortcuts_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = stringResource(R.string.action_shortcuts),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))
            Button(
                onClick = onExportClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SagarCyan,
                    contentColor = TextOnAccent,
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = if (isWide) 16.dp else 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("editor_export_button"),
            ) {
                Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.action_export),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun CompactToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icon, contentDescription = label, tint = SagarCyan, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
