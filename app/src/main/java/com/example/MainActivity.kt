package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.StudioDestination
import com.example.ui.StudioViewModel
import com.example.ui.components.ExportVideoDialog
import com.example.ui.components.KeyboardShortcutsDialog
import com.example.ui.components.NewProjectDialog
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AISagarTheme
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AISagarTheme {
                AISagarApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AISagarApp(viewModel: StudioViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val rootFocusRequester = remember { FocusRequester() }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importMediaAndOpenIfHome(uris)
        }
    }

    val launchMediaPicker: () -> Unit = {
        mediaPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    // Auto-dismiss transient Bengali studio toast pill
    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2200L)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val ctrl = event.isCtrlPressed || event.isMetaPressed
                val shift = event.isShiftPressed
                val inEditor = uiState.destination == StudioDestination.EDITOR

                when {
                    event.key == Key.F1 -> {
                        viewModel.openShortcutsDialog(!uiState.showShortcutsDialog)
                        true
                    }
                    ctrl && event.key == Key.O -> {
                        launchMediaPicker()
                        true
                    }
                    !inEditor -> false
                    event.key == Key.Spacebar -> {
                        viewModel.togglePlayPause()
                        true
                    }
                    ctrl && event.key == Key.B -> {
                        viewModel.splitAtPlayhead()
                        true
                    }
                    !ctrl && event.key == Key.S -> {
                        viewModel.splitAtPlayhead()
                        true
                    }
                    ctrl && event.key == Key.S -> {
                        viewModel.saveNow()
                        true
                    }
                    ctrl && shift && event.key == Key.Z -> {
                        viewModel.redo()
                        true
                    }
                    ctrl && event.key == Key.Z -> {
                        viewModel.undo()
                        true
                    }
                    ctrl && event.key == Key.Y -> {
                        viewModel.redo()
                        true
                    }
                    ctrl && event.key == Key.M -> {
                        viewModel.toggleMasterMute()
                        true
                    }
                    ctrl && event.key == Key.E -> {
                        viewModel.openExportDialog(true)
                        true
                    }
                    event.key == Key.DirectionLeft -> {
                        viewModel.stepPlayhead(if (shift) -200L else -1000L)
                        true
                    }
                    event.key == Key.DirectionRight -> {
                        viewModel.stepPlayhead(if (shift) 200L else 1000L)
                        true
                    }
                    event.key == Key.Delete || event.key == Key.Backspace -> {
                        // Only delete clip when not actively editing a text field
                        if (uiState.selectedTextId == null && uiState.selectedClipId != null && ctrl) {
                            viewModel.deleteSelectedItem()
                            true
                        } else if (event.key == Key.Delete && uiState.selectedClipId != null) {
                            viewModel.deleteSelectedItem()
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
    ) {
        Crossfade(
            targetState = uiState.destination,
            label = "studio_destination",
        ) { destination ->
            when (destination) {
                StudioDestination.HOME -> {
                    HomeScreen(
                        projects = savedProjects,
                        importInProgress = uiState.importInProgress,
                        onNewProjectClick = { viewModel.openNewProjectDialog(true) },
                        onImportMediaClick = launchMediaPicker,
                        onTemplateClick = { viewModel.createFromTemplate(it) },
                        onOpenProject = { viewModel.openProjectInEditor(it) },
                        onDuplicateProject = { viewModel.duplicateSavedProject(it) },
                        onDeleteProject = { viewModel.deleteSavedProject(it) },
                        onShowShortcuts = { viewModel.openShortcutsDialog(true) },
                    )
                }

                StudioDestination.EDITOR -> {
                    EditorScreen(
                        uiState = uiState,
                        onNavigateHome = { viewModel.navigateHome() },
                        onTitleChange = { viewModel.updateProjectTitle(it) },
                        onAspectRatioChange = { viewModel.updateAspectRatio(it) },
                        onUndo = { viewModel.undo() },
                        onRedo = { viewModel.redo() },
                        onSave = { viewModel.saveNow() },
                        onExportClick = { viewModel.openExportDialog(true) },
                        onShowShortcuts = { viewModel.openShortcutsDialog(true) },
                        onImportMedia = launchMediaPicker,
                        onSelectLeftTab = { viewModel.selectLeftDockTab(it) },
                        onSelectInspectorTab = { viewModel.selectInspectorTab(it) },
                        onAddColorMatte = { name, c1, c2, sub ->
                            viewModel.addColorMatteClip(name, c1, c2, sub)
                        },
                        onApplyTemplate = { viewModel.createFromTemplate(it) },
                        onSelectClip = { viewModel.selectClip(it) },
                        onSelectText = { viewModel.selectTextOverlay(it) },
                        onSeek = { viewModel.seekTo(it) },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onSkipStart = { viewModel.skipToStart() },
                        onSkipEnd = { viewModel.skipToEnd() },
                        onStepBack = { viewModel.stepPlayhead(-1000L) },
                        onStepForward = { viewModel.stepPlayhead(1000L) },
                        onToggleLoop = { viewModel.toggleLoop() },
                        onToggleMute = { viewModel.toggleMasterMute() },
                        onToggleFullscreen = { viewModel.toggleFullscreenPreview() },
                        onSplit = { viewModel.splitAtPlayhead() },
                        onDuplicate = { viewModel.duplicateSelectedClip() },
                        onDelete = { viewModel.deleteSelectedItem() },
                        onMoveClip = { viewModel.moveSelectedClip(it) },
                        onAddText = { viewModel.addTextOverlay() },
                        onZoomChange = { viewModel.zoomTimeline(it) },
                        onUpdateClip = { transform -> viewModel.updateSelectedClip(transform = transform) },
                        onUpdateTrim = { id, start, end -> viewModel.updateClipTrim(id, start, end) },
                        onUpdateMatteDuration = { id, dur -> viewModel.updateClipDurationForMatteOrImage(id, dur) },
                        onApplyFilter = { viewModel.applyFilterToSelected(it) },
                        onApplyTransition = { viewModel.applyTransitionToSelected(it) },
                        onRotate = { viewModel.rotateSelectedClip() },
                        onFlip = { viewModel.flipSelectedClipHorizontal() },
                        onUpdateText = { transform -> viewModel.updateSelectedText(transform = transform) },
                        onDeleteText = { viewModel.deleteTextOverlay(it) },
                    )
                }
            }
        }

        // Studio Floating Toast Notification
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp),
        ) {
            uiState.toastMessage?.let { msg ->
                Surface(
                    color = ObsidianElevated.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, SagarCyan.copy(alpha = 0.5f)),
                    shadowElevation = 8.dp,
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    )
                }
            }
        }

        // Dialogs
        if (uiState.showNewProjectDialog) {
            NewProjectDialog(
                onDismiss = { viewModel.openNewProjectDialog(false) },
                onCreate = { title, ratio -> viewModel.createNewProject(title, ratio) },
            )
        }

        if (uiState.showShortcutsDialog) {
            KeyboardShortcutsDialog(
                onDismiss = { viewModel.openShortcutsDialog(false) }
            )
        }

        val activeProject = uiState.project
        if (uiState.showExportDialog && activeProject != null) {
            ExportVideoDialog(
                project = activeProject,
                exportState = uiState.exportState,
                onStartExport = { res -> viewModel.startExport(res) },
                onCancelExport = { viewModel.cancelExport() },
                onDismiss = { viewModel.openExportDialog(false) },
            )
        }
    }
}
