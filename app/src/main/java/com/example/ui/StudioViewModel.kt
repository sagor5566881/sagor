package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ClipType
import com.example.data.model.ColorFilterPreset
import com.example.data.model.ExportResolution
import com.example.data.model.StudioTemplate
import com.example.data.model.TextOverlay
import com.example.data.model.TextPosition
import com.example.data.model.TransitionType
import com.example.data.model.VideoClip
import com.example.data.model.VideoProject
import com.example.data.model.activePlacedClipAt
import com.example.data.model.defaultWaveformForId
import com.example.data.model.placedClips
import com.example.data.repository.ProjectRepository
import com.example.media.ExportState
import com.example.media.MediaInspector
import com.example.media.VideoExporter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

enum class StudioDestination {
    HOME,
    EDITOR,
}

enum class LeftDockTab(val labelBn: String) {
    MEDIA("মিডিয়া"),
    CARDS("কার্ড"),
    TEMPLATES("টেমপ্লেট"),
}

enum class InspectorTab(val labelBn: String) {
    ADJUST("এডিট"),
    COLOR("ফিল্টার"),
    AUDIO("অডিও"),
    TEXT("টেক্সট"),
}

data class StudioUiState(
    val destination: StudioDestination = StudioDestination.HOME,
    val project: VideoProject? = null,
    val selectedClipId: String? = null,
    val selectedTextId: String? = null,
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val isLooping: Boolean = false,
    val isMasterMuted: Boolean = false,
    val isFullscreenPreview: Boolean = false,
    val timelinePixelsPerSecond: Float = 86f,
    val leftDockTab: LeftDockTab = LeftDockTab.MEDIA,
    val inspectorTab: InspectorTab = InspectorTab.ADJUST,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isSaving: Boolean = false,
    val lastSavedLabelBn: String = "সংরক্ষিত",
    val showNewProjectDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val showShortcutsDialog: Boolean = false,
    val exportState: ExportState = ExportState.Idle,
    val toastMessage: String? = null,
    val importInProgress: Boolean = false,
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProjectRepository(
        AppDatabase.getInstance(application).projectDao()
    )
    private val exporter = VideoExporter(application)

    val savedProjects: StateFlow<List<VideoProject>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()
    private var playbackJob: Job? = null
    private var autoSaveJob: Job? = null

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun openNewProjectDialog(show: Boolean) {
        _uiState.update { it.copy(showNewProjectDialog = show) }
    }

    fun openShortcutsDialog(show: Boolean) {
        _uiState.update { it.copy(showShortcutsDialog = show) }
    }

    fun openExportDialog(show: Boolean) {
        if (!show && _uiState.value.exportState is ExportState.Running) {
            exporter.cancel()
        }
        _uiState.update {
            it.copy(
                showExportDialog = show,
                exportState = if (show) it.exportState else ExportState.Idle,
            )
        }
    }

    fun toggleFullscreenPreview() {
        _uiState.update { it.copy(isFullscreenPreview = !it.isFullscreenPreview) }
    }

    fun selectLeftDockTab(tab: LeftDockTab) {
        _uiState.update { it.copy(leftDockTab = tab) }
    }

    fun selectInspectorTab(tab: InspectorTab) {
        _uiState.update { it.copy(inspectorTab = tab) }
    }

    fun createNewProject(title: String, aspectRatio: AspectRatioPreset) {
        val cleanTitle = title.trim().ifBlank { "নতুন প্রজেক্ট" }
        val project = VideoProject(
            title = cleanTitle,
            aspectRatio = aspectRatio,
            clips = listOf(
                VideoClip(
                    name = "শুরুর দৃশ্য",
                    type = ClipType.COLOR_MATTE,
                    matteColorHex = 0xFF0A2236,
                    matteSecondaryHex = 0xFF00D4FF,
                    matteSubtitle = cleanTitle,
                    sourceDurationMs = 4000L,
                    trimEndMs = 4000L,
                    transition = TransitionType.FADE_IN,
                    waveformSeeds = defaultWaveformForId("starter_$cleanTitle"),
                )
            ),
        )
        openProjectInEditor(project)
        persistProject(project)
        _uiState.update { it.copy(showNewProjectDialog = false) }
        showToast("নতুন প্রজেক্ট তৈরি হয়েছে")
    }

    fun createFromTemplate(template: StudioTemplate) {
        val project = template.buildProject().copy(
            clips = template.buildProject().clips.map { clip ->
                clip.copy(waveformSeeds = defaultWaveformForId(clip.id))
            }
        )
        openProjectInEditor(project)
        persistProject(project)
        showToast("টেমপ্লেট চালু হয়েছে: ${template.titleBn}")
    }

    fun openProjectInEditor(project: VideoProject) {
        stopPlayback()
        undoStack.clear()
        redoStack.clear()
        val hydrated = project.copy(
            clips = project.clips.map {
                if (it.waveformSeeds.isEmpty()) it.copy(waveformSeeds = defaultWaveformForId(it.id)) else it
            }
        )
        _uiState.update {
            it.copy(
                destination = StudioDestination.EDITOR,
                project = hydrated,
                selectedClipId = hydrated.clips.firstOrNull()?.id,
                selectedTextId = null,
                playheadMs = 0L,
                isPlaying = false,
                isFullscreenPreview = false,
                canUndo = false,
                canRedo = false,
                showNewProjectDialog = false,
                lastSavedLabelBn = "সংরক্ষিত",
            )
        }
    }

    fun navigateHome() {
        stopPlayback()
        _uiState.value.project?.let { persistProject(it) }
        _uiState.update {
            it.copy(
                destination = StudioDestination.HOME,
                isPlaying = false,
                isFullscreenPreview = false,
            )
        }
    }

    fun deleteSavedProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            showToast("প্রজেক্ট মুছে ফেলা হয়েছে")
        }
    }

    fun duplicateSavedProject(project: VideoProject) {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} (কপি)",
            createdAtMs = System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis(),
        )
        persistProject(copy)
        showToast("প্রজেক্ট ডুপ্লিকেট করা হয়েছে")
    }

    fun importMediaAndOpenIfHome(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            _uiState.update { it.copy(importInProgress = true) }
            val currentProject = _uiState.value.project
            val startIndex = currentProject?.clips?.size ?: 0
            val newClips = uris.mapIndexed { idx, uri ->
                runCatching {
                    ctx.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
                val probe = MediaInspector.probeUri(ctx, uri, startIndex + idx + 1)
                val clipId = UUID.randomUUID().toString()
                VideoClip(
                    id = clipId,
                    name = probe.displayName.substringBeforeLast('.').ifBlank { "ক্লিপ ${startIndex + idx + 1}" },
                    uriString = uri.toString(),
                    type = if (probe.isImage) ClipType.IMAGE else ClipType.VIDEO,
                    sourceDurationMs = probe.durationMs,
                    trimStartMs = 0L,
                    trimEndMs = probe.durationMs,
                    waveformSeeds = defaultWaveformForId(clipId),
                )
            }

            if (_uiState.value.destination == StudioDestination.HOME || currentProject == null) {
                val created = VideoProject(
                    title = newClips.firstOrNull()?.name?.take(22) ?: "নতুন ভিডিও",
                    aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
                    clips = newClips,
                )
                openProjectInEditor(created)
                persistProject(created)
            } else {
                mutateProject { p -> p.copy(clips = p.clips + newClips) }
                _uiState.update {
                    it.copy(
                        selectedClipId = newClips.lastOrNull()?.id ?: it.selectedClipId,
                        selectedTextId = null,
                    )
                }
            }
            _uiState.update { it.copy(importInProgress = false) }
            showToast("${newClips.size}টি মিডিয়া ক্লিপ যুক্ত হয়েছে")
        }
    }

    fun addColorMatteClip(
        name: String,
        primaryHex: Long,
        accentHex: Long,
        subtitle: String,
        durationMs: Long = 4000L,
    ) {
        val id = UUID.randomUUID().toString()
        val clip = VideoClip(
            id = id,
            name = name,
            type = ClipType.COLOR_MATTE,
            matteColorHex = primaryHex,
            matteSecondaryHex = accentHex,
            matteSubtitle = subtitle,
            sourceDurationMs = durationMs,
            trimEndMs = durationMs,
            transition = TransitionType.CROSS_DISSOLVE,
            waveformSeeds = defaultWaveformForId(id),
        )
        mutateProject { p -> p.copy(clips = p.clips + clip) }
        _uiState.update { it.copy(selectedClipId = clip.id, selectedTextId = null) }
        showToast("কালার কার্ড যুক্ত হয়েছে")
    }

    fun updateProjectTitle(newTitle: String) {
        val clean = newTitle.take(40)
        mutateProject(recordUndo = false) { it.copy(title = clean) }
    }

    fun updateAspectRatio(aspectRatio: AspectRatioPreset) {
        mutateProject { it.copy(aspectRatio = aspectRatio) }
        showToast("ফ্রেম সাইজ: ${aspectRatio.badge}")
    }

    fun selectClip(clipId: String) {
        _uiState.update {
            it.copy(
                selectedClipId = clipId,
                selectedTextId = null,
                inspectorTab = if (it.inspectorTab == InspectorTab.TEXT) InspectorTab.ADJUST else it.inspectorTab,
            )
        }
    }

    fun selectTextOverlay(textId: String) {
        _uiState.update {
            it.copy(
                selectedTextId = textId,
                selectedClipId = null,
                inspectorTab = InspectorTab.TEXT,
            )
        }
    }

    fun seekTo(ms: Long) {
        val total = _uiState.value.project?.totalDurationMs ?: 0L
        _uiState.update { it.copy(playheadMs = ms.coerceIn(0L, total)) }
    }

    fun stepPlayhead(deltaMs: Long) {
        seekTo(_uiState.value.playheadMs + deltaMs)
    }

    fun skipToStart() = seekTo(0L)

    fun skipToEnd() {
        seekTo(_uiState.value.project?.totalDurationMs ?: 0L)
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun toggleLoop() {
        _uiState.update { it.copy(isLooping = !it.isLooping) }
    }

    fun toggleMasterMute() {
        _uiState.update { it.copy(isMasterMuted = !it.isMasterMuted) }
    }

    fun zoomTimeline(delta: Float) {
        _uiState.update {
            it.copy(timelinePixelsPerSecond = (it.timelinePixelsPerSecond + delta).coerceIn(36f, 200f))
        }
    }

    fun setTimelineZoom(pps: Float) {
        _uiState.update { it.copy(timelinePixelsPerSecond = pps.coerceIn(36f, 200f)) }
    }

    fun splitAtPlayhead() {
        val project = _uiState.value.project ?: return
        val pos = _uiState.value.playheadMs
        val placed = project.activePlacedClipAt(pos) ?: return
        val clip = placed.clip
        val localOffsetEffective = pos - placed.timelineStartMs
        if (localOffsetEffective < 450L || (clip.effectiveDurationMs - localOffsetEffective) < 450L) {
            showToast("স্প্লিট করতে প্লেহেড ক্লিপের মাঝখানে আনুন")
            return
        }

        val splitSourceDelta = (localOffsetEffective * clip.speed).toLong()
        val splitPointSource = (clip.trimStartMs + splitSourceDelta)
            .coerceIn(clip.trimStartMs + 300L, clip.trimEndMs - 300L)

        val firstId = clip.id
        val secondId = UUID.randomUUID().toString()
        val firstPart = clip.copy(
            id = firstId,
            trimEndMs = splitPointSource,
        )
        val secondPart = clip.copy(
            id = secondId,
            name = "${clip.name} (২)",
            trimStartMs = splitPointSource,
            waveformSeeds = defaultWaveformForId(secondId),
        )

        mutateProject { p ->
            val list = p.clips.toMutableList()
            list.removeAt(placed.index)
            list.add(placed.index, firstPart)
            list.add(placed.index + 1, secondPart)
            p.copy(clips = list)
        }
        _uiState.update { it.copy(selectedClipId = secondPart.id) }
        showToast("ক্লিপ স্প্লিট করা হয়েছে")
    }

    fun duplicateSelectedClip() {
        val project = _uiState.value.project ?: return
        val targetId = _uiState.value.selectedClipId ?: return
        val idx = project.clips.indexOfFirst { it.id == targetId }
        if (idx < 0) return
        val original = project.clips[idx]
        val newId = UUID.randomUUID().toString()
        val clone = original.copy(
            id = newId,
            name = "${original.name} (কপি)",
            waveformSeeds = defaultWaveformForId(newId),
        )
        mutateProject { p ->
            val list = p.clips.toMutableList()
            list.add(idx + 1, clone)
            p.copy(clips = list)
        }
        _uiState.update { it.copy(selectedClipId = newId) }
        showToast("ক্লিপ ডুপ্লিকেট হয়েছে")
    }

    fun deleteSelectedItem() {
        val textId = _uiState.value.selectedTextId
        if (textId != null) {
            deleteTextOverlay(textId)
            return
        }
        val project = _uiState.value.project ?: return
        val targetId = _uiState.value.selectedClipId ?: return
        if (project.clips.none { it.id == targetId }) return
        mutateProject { p ->
            p.copy(clips = p.clips.filterNot { it.id == targetId })
        }
        val next = _uiState.value.project?.clips?.firstOrNull()?.id
        val newTotal = _uiState.value.project?.totalDurationMs ?: 0L
        _uiState.update {
            it.copy(
                selectedClipId = next,
                playheadMs = it.playheadMs.coerceAtMost(newTotal),
            )
        }
        showToast("ক্লিপ মুছে ফেলা হয়েছে")
    }

    fun moveSelectedClip(direction: Int) {
        val project = _uiState.value.project ?: return
        val targetId = _uiState.value.selectedClipId ?: return
        val idx = project.clips.indexOfFirst { it.id == targetId }
        val newIdx = idx + direction
        if (idx < 0 || newIdx !in project.clips.indices) return
        mutateProject { p ->
            val list = p.clips.toMutableList()
            val item = list.removeAt(idx)
            list.add(newIdx, item)
            p.copy(clips = list)
        }
    }

    fun updateSelectedClip(recordUndo: Boolean = true, transform: (VideoClip) -> VideoClip) {
        val targetId = _uiState.value.selectedClipId ?: return
        mutateProject(recordUndo = recordUndo) { p ->
            p.copy(clips = p.clips.map { if (it.id == targetId) transform(it) else it })
        }
    }

    fun updateClipTrim(clipId: String, trimStartMs: Long, trimEndMs: Long) {
        mutateProject(recordUndo = false) { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) {
                        val safeStart = trimStartMs.coerceIn(0L, max(0L, clip.sourceDurationMs - 500L))
                        val safeEnd = trimEndMs.coerceIn(safeStart + 500L, clip.sourceDurationMs)
                        clip.copy(trimStartMs = safeStart, trimEndMs = safeEnd)
                    } else clip
                }
            )
        }
    }

    fun updateClipDurationForMatteOrImage(clipId: String, newDurationMs: Long) {
        val safe = newDurationMs.coerceIn(1000L, 30000L)
        mutateProject(recordUndo = true) { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) clip.copy(
                        sourceDurationMs = safe,
                        trimStartMs = 0L,
                        trimEndMs = safe,
                    ) else clip
                }
            )
        }
    }

    fun applyFilterToSelected(filter: ColorFilterPreset) {
        updateSelectedClip { it.copy(filter = filter) }
    }

    fun applyTransitionToSelected(transition: TransitionType) {
        updateSelectedClip { it.copy(transition = transition) }
    }

    fun rotateSelectedClip() {
        updateSelectedClip { it.copy(rotationDegrees = (it.rotationDegrees + 90) % 360) }
    }

    fun flipSelectedClipHorizontal() {
        updateSelectedClip { it.copy(flipHorizontal = !it.flipHorizontal) }
    }

    fun addTextOverlay(text: String = "নতুন শিরোনাম লিখুন") {
        val project = _uiState.value.project ?: return
        val start = _uiState.value.playheadMs.coerceAtMost(max(0L, project.totalDurationMs - 500L))
        val dur = min(3500L, max(1200L, project.totalDurationMs - start).coerceAtLeast(3000L))
        val overlay = TextOverlay(
            text = text,
            startTimeMs = start,
            durationMs = dur,
            position = TextPosition.BOTTOM,
            fontSizeSp = 24f,
            colorHex = 0xFFFFFFFF,
            showBackgroundPill = true,
        )
        mutateProject { p -> p.copy(textOverlays = p.textOverlays + overlay) }
        _uiState.update {
            it.copy(
                selectedTextId = overlay.id,
                selectedClipId = null,
                inspectorTab = InspectorTab.TEXT,
            )
        }
        showToast("টেক্সট ওভারলে যুক্ত হয়েছে")
    }

    fun updateSelectedText(recordUndo: Boolean = false, transform: (TextOverlay) -> TextOverlay) {
        val targetId = _uiState.value.selectedTextId ?: return
        mutateProject(recordUndo = recordUndo) { p ->
            p.copy(textOverlays = p.textOverlays.map { if (it.id == targetId) transform(it) else it })
        }
    }

    fun deleteTextOverlay(textId: String) {
        mutateProject { p -> p.copy(textOverlays = p.textOverlays.filterNot { it.id == textId }) }
        _uiState.update {
            it.copy(
                selectedTextId = null,
                selectedClipId = it.project?.clips?.firstOrNull()?.id,
                inspectorTab = InspectorTab.ADJUST,
            )
        }
        showToast("টেক্সট মুছে ফেলা হয়েছে")
    }

    fun undo() {
        val current = _uiState.value.project ?: return
        if (undoStack.isEmpty()) return
        redoStack.addLast(current)
        val previous = undoStack.removeLast()
        _uiState.update {
            it.copy(
                project = previous,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedClipId = previous.clips.firstOrNull { c -> c.id == it.selectedClipId }?.id
                    ?: previous.clips.firstOrNull()?.id,
            )
        }
        scheduleAutoSave(previous)
        showToast("আনডু করা হয়েছে")
    }

    fun redo() {
        val current = _uiState.value.project ?: return
        if (redoStack.isEmpty()) return
        undoStack.addLast(current)
        val next = redoStack.removeLast()
        _uiState.update {
            it.copy(
                project = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedClipId = next.clips.firstOrNull { c -> c.id == it.selectedClipId }?.id
                    ?: next.clips.firstOrNull()?.id,
            )
        }
        scheduleAutoSave(next)
        showToast("রিডু করা হয়েছে")
    }

    fun saveNow() {
        val project = _uiState.value.project ?: return
        persistProject(project)
        showToast("প্রজেক্ট সংরক্ষিত হয়েছে")
    }

    fun startExport(resolution: ExportResolution) {
        val project = _uiState.value.project ?: return
        stopPlayback()
        exporter.exportProject(project, resolution) { state ->
            _uiState.update { it.copy(exportState = state) }
        }
    }

    fun cancelExport() {
        exporter.cancel()
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    private fun startPlayback() {
        val project = _uiState.value.project ?: return
        val total = project.totalDurationMs
        if (total <= 0L) return

        val startPos = if (_uiState.value.playheadMs >= total - 50L) 0L else _uiState.value.playheadMs
        _uiState.update { it.copy(isPlaying = true, playheadMs = startPos) }

        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (_uiState.value.isPlaying) {
                delay(33L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceIn(10L, 120L)
                lastTick = now
                val currentProject = _uiState.value.project ?: break
                val duration = currentProject.totalDurationMs
                if (duration <= 0L) {
                    _uiState.update { it.copy(isPlaying = false) }
                    break
                }
                val next = _uiState.value.playheadMs + delta
                if (next >= duration) {
                    if (_uiState.value.isLooping) {
                        _uiState.update { it.copy(playheadMs = 0L) }
                    } else {
                        _uiState.update { it.copy(playheadMs = duration, isPlaying = false) }
                        break
                    }
                } else {
                    _uiState.update { it.copy(playheadMs = next) }
                }
            }
        }
    }

    private fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    private fun mutateProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val current = _uiState.value.project ?: return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > 30) undoStack.removeFirst()
            redoStack.clear()
        }
        val updated = transform(current).copy(updatedAtMs = System.currentTimeMillis())
        _uiState.update {
            it.copy(
                project = updated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                lastSavedLabelBn = "অসংরক্ষিত পরিবর্তন...",
            )
        }
        scheduleAutoSave(updated)
    }

    private fun scheduleAutoSave(project: VideoProject) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(750L)
            persistProject(project)
        }
    }

    private fun persistProject(project: VideoProject) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            repository.saveProject(project)
            _uiState.update { it.copy(isSaving = false, lastSavedLabelBn = "সংরক্ষিত") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        exporter.cancel()
        playbackJob?.cancel()
    }
}
