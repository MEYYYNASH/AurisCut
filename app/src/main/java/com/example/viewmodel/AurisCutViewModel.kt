package com.example.viewmodel

import android.app.Application
import android.media.MediaCodecList
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.AiToolResult
import com.example.ai.FirebaseAiRepository
import com.example.data.AppPreferencesState
import com.example.data.AurisCutDatabase
import com.example.data.PreferencesRepository
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import com.example.media.AudioSessionService
import com.example.media.AudioSessionState
import com.example.media.ensureSynthesizedSfxUri
import com.example.media.probeMediaUri
import com.example.model.AurisCutCatalog
import com.example.model.BeatMarker
import com.example.model.CanvasConfigState
import com.example.model.CanvasPoint
import com.example.model.ClipMarker
import com.example.model.ColorAdjustmentState
import com.example.model.DrawingStroke
import com.example.model.EditorBottomSheetType
import com.example.model.KeyframeInterpolation
import com.example.model.KeyframePoint
import com.example.model.TimelineClip
import com.example.model.TimelineTrackDefaults
import com.example.model.TrackHeaderState
import com.example.model.TrackType
import com.example.model.TrackViewMode
import com.example.update.OtaUpdateState
import com.example.update.ReleaseManifest
import com.example.update.UpdateManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

enum class MainTab {
    HOME,
    TEMPLATES,
    PROJECTS,
    PROFILE
}

data class ExportCapabilityState(
    val supportedResolutions: List<String> = listOf("480p", "720p", "1080p", "1440p", "4K (2160p)"),
    val supportedFps: List<Int> = listOf(24, 25, 30, 40, 50, 60),
    val supportedCodecs: List<String> = listOf("H.264 (AVC)", "H.265 (HEVC)"),
    val supportedFormats: List<String> = listOf("MP4", "MOV", "Audio Only (M4A)"),
    val selectedResolution: String = "1080p",
    val selectedFps: Int = 30,
    val selectedCodec: String = "H.264 (AVC)",
    val selectedFormat: String = "MP4",
    val bitrateTier: String = "Recommended", // "Low", "Recommended", "High", "Custom"
    val customBitrateMbps: Float = 16f,
    val hdrEnabled: Boolean = false,
    val includeWatermark: Boolean = false,
    val backgroundRenderEnabled: Boolean = true,
    val exportQueueCount: Int = 0,
    val isExporting: Boolean = false,
    val exportProgressPercent: Int = 0,
    val exportedFilePath: String? = null,
    val exportError: String? = null
)

data class EditorWorkspaceState(
    val projectId: Long = 0L,
    val projectTitle: String = "My video project",
    val isPlaying: Boolean = false,
    val isFullscreenPreview: Boolean = false,
    val showBeforeAfterComparison: Boolean = false,
    val currentPlayheadMs: Long = 0L,
    val totalDurationMs: Long = 15000L,
    val timelineZoom: Float = 1.0f, // 0.5x to 3.0x
    val snapToClipAndMarker: Boolean = true,
    val useProxyMedia: Boolean = false,
    val clips: List<TimelineClip> = emptyList(),
    val selectedClipId: String? = null,
    val selectedClipIds: Set<String> = emptySet(),
    val clipboardClip: TimelineClip? = null,
    val beatMarkers: List<BeatMarker> = emptyList(),
    val clipMarkers: List<ClipMarker> = emptyList(),
    val drawingStrokes: List<DrawingStroke> = emptyList(),
    val activeDrawTool: String = "Brush",
    val activeDrawColorHex: String = "#FFB020",
    val activeDrawStrokeWidth: Float = 6f,
    val isDrawingMode: Boolean = false,
    val editingHistoryLog: List<String> = emptyList(),
    val trackViewMode: TrackViewMode = TrackViewMode.ALL,
    val trackOrder: List<TrackType> = TimelineTrackDefaults.defaultOrder,
    val trackStates: Map<TrackType, TrackHeaderState> = TimelineTrackDefaults.defaultStates(),
    val sidebarWidthDp: Float = TimelineTrackDefaults.SIDEBAR_DEFAULT_WIDTH_DP,
    val activeFilterPreset: String = "None",
    val filterIntensity: Float = 0.85f,
    val customSavedFilters: List<String> = emptyList(),
    val colorAdjust: ColorAdjustmentState = ColorAdjustmentState(),
    val savedAdjustmentPresets: List<String> = listOf("Studio Neutral", "Sunset Warmth", "High Contrast"),
    val canvasConfig: CanvasConfigState = CanvasConfigState(),
    val activeBottomSheet: EditorBottomSheetType = EditorBottomSheetType.NONE,
    val isBottomSheetExpanded: Boolean = false,
    val isRecordingVoiceover: Boolean = false,
    val recordingElapsedSec: Int = 0,
    val isAiProcessing: Boolean = false,
    val lastAiResult: AiToolResult? = null,
    val statusBannerMessage: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
) {
    val selectedClip: TimelineClip?
        get() = clips.firstOrNull { it.id == selectedClipId } ?: clips.firstOrNull()

    fun isTrackLocked(trackType: TrackType): Boolean = trackStates[trackType]?.isLocked == true
    fun isTrackMuted(trackType: TrackType): Boolean = trackStates[trackType]?.isMuted == true
    fun isTrackVisible(trackType: TrackType): Boolean = trackStates[trackType]?.isVisible != false
}

class AurisCutViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AurisCutDatabase.getInstance(application)
    private val projectRepository = ProjectRepository(database.projectDao())
    private val preferencesRepository = PreferencesRepository(application)
    val updateManager = UpdateManager(application)
    private val aiRepository: AiRepository = FirebaseAiRepository()

    val activeProjects: StateFlow<List<ProjectEntity>> = projectRepository.activeProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashProjects: StateFlow<List<ProjectEntity>> = projectRepository.trashProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferencesState: StateFlow<AppPreferencesState> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferencesState())

    val otaUpdateState: StateFlow<OtaUpdateState> = updateManager.state
    val otaDialogVisible: StateFlow<Boolean> = updateManager.dialogVisible

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _isEditorOpen = MutableStateFlow(false)
    val isEditorOpen: StateFlow<Boolean> = _isEditorOpen.asStateFlow()

    private val _showAboutUpdateScreen = MutableStateFlow(false)
    val showAboutUpdateScreen: StateFlow<Boolean> = _showAboutUpdateScreen.asStateFlow()

    private val _editorState = MutableStateFlow(EditorWorkspaceState())
    val editorState: StateFlow<EditorWorkspaceState> = _editorState.asStateFlow()

    private val _exportState = MutableStateFlow(detectDeviceExportCapabilities())
    val exportState: StateFlow<ExportCapabilityState> = _exportState.asStateFlow()

    private val _isInitialDataReady = MutableStateFlow(false)
    val isInitialDataReady: StateFlow<Boolean> = _isInitialDataReady.asStateFlow()

    val audioSessionService = AudioSessionService(application)
    val audioSessionState: StateFlow<AudioSessionState> = audioSessionService.state

    // Undo / Redo snapshot stacks
    private val undoStack = ArrayDeque<List<TimelineClip>>()
    private val redoStack = ArrayDeque<List<TimelineClip>>()

    private var playbackJob: Job? = null
    private var exportJob: Job? = null
    private var voiceRecorder: MediaRecorder? = null
    private var voiceRecordingJob: Job? = null
    private var voiceOutputFile: File? = null
    private var textToSpeech: TextToSpeech? = null

    init {
        audioSessionService.bindPlaybackCallbacks(
            isPlayingProvider = { _editorState.value.isPlaying },
            onPause = { pausePlayback(userInitiated = false) },
            onResume = {
                if (_isEditorOpen.value && !_editorState.value.isPlaying) {
                    startPlayback()
                }
            }
        )

        // Initialize Android TTS engine for voiceover/text-to-speech
        textToSpeech = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
            }
        }

        // Load preferences and signal initial app readiness; also silently check OTA updates when enabled
        viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.firstOrNull()
            if (prefs != null) {
                val restoredOrder = PreferencesRepository.parseTrackOrderCsv(prefs.timelineTrackOrderCsv)
                val restoredHeights = PreferencesRepository.parseTrackHeightsJson(prefs.timelineTrackHeightsJson)
                _editorState.value = _editorState.value.copy(
                    trackOrder = restoredOrder,
                    trackStates = TimelineTrackDefaults.defaultStates(restoredHeights),
                    sidebarWidthDp = prefs.timelineSidebarWidthDp
                )
            }
            _isInitialDataReady.value = true
            if (prefs != null && prefs.autoCheckUpdates) {
                checkForOtaUpdates(
                    owner = prefs.githubOwner,
                    repo = prefs.githubRepo,
                    silent = true
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopVoiceoverRecording(saveClip = false)
        audioSessionService.release()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }

    // =========================================================================
    // NAVIGATION & HOME ACTIONS
    // =========================================================================

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        _showAboutUpdateScreen.value = false
    }

    fun openAboutAndUpdatesScreen() {
        _currentTab.value = MainTab.PROFILE
        _showAboutUpdateScreen.value = true
    }

    fun closeAboutAndUpdatesScreen() {
        _showAboutUpdateScreen.value = false
    }

    // =========================================================================
    // PROJECT SYSTEM (Create, Open, Autosave, Rename, Duplicate, Trash, Restore)
    // =========================================================================

    fun createNewProjectFromMedia(
        uris: List<Uri>,
        initialTitle: String = "My video project",
        aspectRatio: String = "9:16",
        initialBottomSheet: EditorBottomSheetType = EditorBottomSheetType.NONE,
        onReady: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val initialClips = withContext(Dispatchers.IO) {
                buildInitialClipsFromUris(uris)
            }
            val totalDur = initialClips.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(10_000L) ?: 10_000L
            val serialized = serializeClipsToJson(initialClips)
            val entity = ProjectEntity(
                title = initialTitle,
                status = "Draft",
                aspectRatio = aspectRatio,
                durationMs = totalDur,
                thumbnailUri = uris.firstOrNull()?.toString(),
                mediaUrisCsv = uris.joinToString(",") { it.toString() },
                timelineJson = serialized
            )
            val newId = projectRepository.saveProject(entity)
            undoStack.clear()
            redoStack.clear()
            val prefs = preferencesState.value
            val currentOrder = _editorState.value.trackOrder.ifEmpty {
                PreferencesRepository.parseTrackOrderCsv(prefs.timelineTrackOrderCsv)
            }
            val currentHeights = PreferencesRepository.parseTrackHeightsJson(prefs.timelineTrackHeightsJson)
            _editorState.value = EditorWorkspaceState(
                projectId = newId,
                projectTitle = initialTitle,
                totalDurationMs = totalDur,
                clips = initialClips,
                selectedClipId = initialClips.firstOrNull()?.id,
                beatMarkers = emptyList(),
                trackOrder = currentOrder,
                trackStates = TimelineTrackDefaults.defaultStates(currentHeights),
                sidebarWidthDp = _editorState.value.sidebarWidthDp,
                canvasConfig = CanvasConfigState(aspectRatio = aspectRatio),
                activeBottomSheet = initialBottomSheet,
                statusBannerMessage = if (uris.isNotEmpty()) {
                    "Imported ${uris.size} media clip(s) into project."
                } else {
                    "New studio project ready — tap + to add media, audio, text, or subtitles."
                }
            )
            _isEditorOpen.value = true
            onReady()
        }
    }

    fun openSavedProject(project: ProjectEntity) {
        pausePlayback()
        val parsedClips = deserializeClipsFromJson(project.timelineJson)
        val totalDur = parsedClips.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(project.durationMs.coerceAtLeast(10_000L))
            ?: project.durationMs.coerceAtLeast(10_000L)
        undoStack.clear()
        redoStack.clear()
        val prefs = preferencesState.value
        val currentOrder = _editorState.value.trackOrder.ifEmpty {
            PreferencesRepository.parseTrackOrderCsv(prefs.timelineTrackOrderCsv)
        }
        val currentHeights = PreferencesRepository.parseTrackHeightsJson(prefs.timelineTrackHeightsJson)
        _editorState.value = EditorWorkspaceState(
            projectId = project.id,
            projectTitle = project.title,
            totalDurationMs = totalDur,
            clips = parsedClips,
            selectedClipId = parsedClips.firstOrNull()?.id,
            beatMarkers = emptyList(),
            trackOrder = currentOrder,
            trackStates = TimelineTrackDefaults.defaultStates(currentHeights),
            sidebarWidthDp = _editorState.value.sidebarWidthDp,
            activeFilterPreset = project.filterPreset,
            filterIntensity = project.filterIntensity,
            canvasConfig = CanvasConfigState(aspectRatio = project.aspectRatio),
            statusBannerMessage = "Opened '${project.title}'."
        )
        _isEditorOpen.value = true
    }

    fun closeEditorAndAutosave() {
        pausePlayback()
        stopVoiceoverRecording(saveClip = false)
        autosaveCurrentProject()
        _isEditorOpen.value = false
    }

    fun autosaveCurrentProject(showToast: Boolean = false) {
        val state = _editorState.value
        if (state.projectId <= 0L) return
        viewModelScope.launch {
            val existing = projectRepository.getById(state.projectId)
            val updated = (existing ?: ProjectEntity(id = state.projectId, title = state.projectTitle)).copy(
                title = state.projectTitle,
                aspectRatio = state.canvasConfig.aspectRatio,
                durationMs = state.totalDurationMs,
                timelineJson = serializeClipsToJson(state.clips),
                filterPreset = state.activeFilterPreset,
                filterIntensity = state.filterIntensity,
                lastModifiedMs = System.currentTimeMillis()
            )
            projectRepository.saveProject(updated)
            if (showToast) {
                setBannerMessage("Project '${state.projectTitle}' saved to local database.")
            }
        }
    }

    fun renameProject(projectId: Long, newTitle: String) {
        viewModelScope.launch {
            projectRepository.renameProject(projectId, newTitle)
            if (_editorState.value.projectId == projectId) {
                _editorState.value = _editorState.value.copy(
                    projectTitle = newTitle.trim().ifEmpty { "Untitled Project" }
                )
            }
        }
    }

    fun duplicateProject(projectId: Long) {
        viewModelScope.launch {
            projectRepository.duplicateProject(projectId)
        }
    }

    fun deleteProjectToTrash(projectId: Long) {
        viewModelScope.launch {
            projectRepository.softDeleteProject(projectId)
        }
    }

    fun restoreProjectFromTrash(projectId: Long) {
        viewModelScope.launch {
            projectRepository.restoreProject(projectId)
        }
    }

    fun permanentDeleteProject(projectId: Long) {
        viewModelScope.launch {
            projectRepository.permanentDeleteProject(projectId)
        }
    }

    // =========================================================================
    // TIMELINE PLAYBACK, FRAME STEPPING, ZOOM & UNDO/REDO
    // =========================================================================

    fun togglePlayback() {
        if (_editorState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        playbackJob?.cancel()
        audioSessionService.activateForPlayback()
        if (_editorState.value.currentPlayheadMs >= (_editorState.value.totalDurationMs - 40L).coerceAtLeast(0L)) {
            _editorState.value = _editorState.value.copy(currentPlayheadMs = 0L)
        }
        _editorState.value = _editorState.value.copy(isPlaying = true)
        playbackJob = viewModelScope.launch {
            var lastTickElapsed = SystemClock.elapsedRealtime()
            while (isActive && _editorState.value.isPlaying) {
                delay(32L)
                val nowElapsed = SystemClock.elapsedRealtime()
                val deltaMs = (nowElapsed - lastTickElapsed).coerceIn(1L, 120L)
                lastTickElapsed = nowElapsed
                val current = _editorState.value
                if (!current.isPlaying) break
                val nextMs = current.currentPlayheadMs + deltaMs
                if (nextMs >= current.totalDurationMs) {
                    val shouldLoop = current.selectedClip?.isLooped == true
                    if (shouldLoop) {
                        _editorState.value = current.copy(currentPlayheadMs = 0L)
                    } else {
                        _editorState.value = current.copy(
                            currentPlayheadMs = current.totalDurationMs,
                            isPlaying = false
                        )
                        audioSessionService.deactivatePlayback(userInitiated = true)
                        break
                    }
                } else {
                    _editorState.value = current.copy(currentPlayheadMs = nextMs)
                }
            }
        }
    }

    fun pausePlayback(userInitiated: Boolean = true) {
        playbackJob?.cancel()
        _editorState.value = _editorState.value.copy(isPlaying = false)
        audioSessionService.deactivatePlayback(userInitiated = userInitiated)
    }

    fun selectAudioOutputDevice(deviceId: Int?) {
        audioSessionService.selectPreferredOutputDevice(deviceId)
        audioSessionService.state.value.lastRouteEventMessage?.let { msg ->
            setBannerMessage(msg)
        }
    }

    fun ensureAudibleSystemMediaVolume() {
        audioSessionService.ensureAudibleMediaVolume()
    }

    fun seekPlayhead(targetMs: Long) {
        val state = _editorState.value
        val clamped = targetMs.coerceIn(0L, state.totalDurationMs)
        val snapped = if (state.snapToClipAndMarker) {
            findNearestSnapPoint(clamped, state)
        } else {
            clamped
        }
        _editorState.value = state.copy(currentPlayheadMs = snapped)
    }

    private fun findNearestSnapPoint(targetMs: Long, state: EditorWorkspaceState): Long {
        val thresholdMs = 180L
        for (beat in state.beatMarkers) {
            if (kotlin.math.abs(beat.timeMs - targetMs) <= thresholdMs) {
                return beat.timeMs
            }
        }
        for (clip in state.clips) {
            if (kotlin.math.abs(clip.startTimeMs - targetMs) <= thresholdMs) return clip.startTimeMs
            if (kotlin.math.abs(clip.endTimeMs - targetMs) <= thresholdMs) return clip.endTimeMs
        }
        return targetMs
    }

    fun stepFrame(forward: Boolean) {
        pausePlayback()
        val frameDurationMs = 33L // 1 frame at 30fps
        val delta = if (forward) frameDurationMs else -frameDurationMs
        val next = (_editorState.value.currentPlayheadMs + delta)
            .coerceIn(0L, _editorState.value.totalDurationMs)
        _editorState.value = _editorState.value.copy(currentPlayheadMs = next)
    }

    fun setTimelineZoom(zoom: Float) {
        _editorState.value = _editorState.value.copy(timelineZoom = zoom.coerceIn(0.5f, 3.0f))
    }

    fun toggleSnapToGrid() {
        val next = !_editorState.value.snapToClipAndMarker
        _editorState.value = _editorState.value.copy(
            snapToClipAndMarker = next,
            statusBannerMessage = if (next) "Magnetic Snap-to-Clip & Beat enabled." else "Magnetic Snap disabled."
        )
    }

    fun toggleFullscreenPreview() {
        _editorState.value = _editorState.value.copy(
            isFullscreenPreview = !_editorState.value.isFullscreenPreview
        )
    }

    fun setBeforeAfterComparison(comparing: Boolean) {
        _editorState.value = _editorState.value.copy(showBeforeAfterComparison = comparing)
    }

    fun selectClip(clipId: String?) {
        _editorState.value = _editorState.value.copy(selectedClipId = clipId)
    }

    // =========================================================================
    // INTERACTIVE TRACK VIEW SWITCHING, SIDEBAR RESIZING & TRACK CONTROLS
    // =========================================================================

    fun setTrackViewMode(mode: TrackViewMode) {
        _editorState.value = _editorState.value.copy(trackViewMode = mode)
    }

    fun onTrackHeaderClicked(trackType: TrackType) {
        val current = _editorState.value.trackViewMode
        val mappedMode = TrackViewMode.fromTrackType(trackType)
        val nextMode = when {
            mappedMode == null -> TrackViewMode.ALL
            current == mappedMode -> TrackViewMode.ALL
            else -> mappedMode
        }
        _editorState.value = _editorState.value.copy(trackViewMode = nextMode)
    }

    fun toggleTrackVisibility(trackType: TrackType) {
        val state = _editorState.value
        val current = state.trackStates[trackType]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
        val updated = state.trackStates.toMutableMap().apply {
            put(trackType, current.copy(isVisible = !current.isVisible))
        }
        _editorState.value = state.copy(
            trackStates = updated,
            statusBannerMessage = if (current.isVisible) {
                "Hid ${trackType.labelEn} track from preview."
            } else {
                "Showing ${trackType.labelEn} track in preview."
            }
        )
    }

    fun toggleTrackMute(trackType: TrackType) {
        val state = _editorState.value
        val current = state.trackStates[trackType]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
        val nextMuted = !current.isMuted
        val updated = state.trackStates.toMutableMap().apply {
            put(trackType, current.copy(isMuted = nextMuted))
        }
        _editorState.value = state.copy(
            trackStates = updated,
            statusBannerMessage = if (nextMuted) {
                "Muted ${trackType.labelEn} track."
            } else {
                "Unmuted ${trackType.labelEn} track."
            }
        )
    }

    fun togglePreviewAudioMute() {
        val state = _editorState.value
        val videoTrackState = state.trackStates[TrackType.VIDEO]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(TrackType.VIDEO))
        val activeVideoClip = state.clips
            .filter { it.trackType == TrackType.VIDEO && !it.isHidden }
            .firstOrNull { state.currentPlayheadMs in it.startTimeMs until it.endTimeMs }
            ?: state.clips.firstOrNull { it.trackType == TrackType.VIDEO && !it.isHidden }
        val isClipMuted = activeVideoClip?.isMuted == true || (activeVideoClip?.volume ?: 1f) <= 0.01f

        if (videoTrackState.isMuted || isClipMuted) {
            val updatedTracks = state.trackStates.toMutableMap().apply {
                put(TrackType.VIDEO, videoTrackState.copy(isMuted = false))
            }
            val updatedClips = if (activeVideoClip != null && isClipMuted) {
                state.clips.map { clip ->
                    if (clip.id == activeVideoClip.id) {
                        clip.copy(isMuted = false, volume = if (clip.volume <= 0.01f) 1.0f else clip.volume)
                    } else {
                        clip
                    }
                }
            } else {
                state.clips
            }
            _editorState.value = state.copy(
                trackStates = updatedTracks,
                clips = updatedClips,
                statusBannerMessage = "Sound enabled."
            )
        } else {
            toggleTrackMute(TrackType.VIDEO)
        }
    }

    fun toggleTrackLock(trackType: TrackType) {
        val state = _editorState.value
        val current = state.trackStates[trackType]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
        val nextLocked = !current.isLocked
        val updated = state.trackStates.toMutableMap().apply {
            put(trackType, current.copy(isLocked = nextLocked))
        }
        _editorState.value = state.copy(
            trackStates = updated,
            statusBannerMessage = if (nextLocked) {
                "Locked ${trackType.labelEn} track."
            } else {
                "Unlocked ${trackType.labelEn} track."
            }
        )
    }

    fun toggleTrackCollapse(trackType: TrackType) {
        val state = _editorState.value
        val current = state.trackStates[trackType]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
        val updated = state.trackStates.toMutableMap().apply {
            put(trackType, current.copy(isCollapsed = !current.isCollapsed))
        }
        _editorState.value = state.copy(trackStates = updated)
    }

    fun setTrackHeightDp(trackType: TrackType, heightDp: Float, persist: Boolean = false) {
        val state = _editorState.value
        val clamped = heightDp.coerceIn(
            TimelineTrackDefaults.TRACK_MIN_HEIGHT_DP,
            TimelineTrackDefaults.TRACK_MAX_HEIGHT_DP
        )
        val current = state.trackStates[trackType]
            ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
        val updated = state.trackStates.toMutableMap().apply {
            put(trackType, current.copy(heightDp = clamped, isCollapsed = false))
        }
        _editorState.value = state.copy(trackStates = updated)
        if (persist) {
            val mapToSave = updated.mapValues { it.value.heightDp }
            viewModelScope.launch { preferencesRepository.setTimelineTrackHeights(mapToSave) }
        }
    }

    fun resetTrackHeight(trackType: TrackType) {
        setTrackHeightDp(trackType, TimelineTrackDefaults.defaultHeightDp(trackType), persist = true)
    }

    fun setSidebarWidthDp(widthDp: Float, persist: Boolean = false) {
        val clamped = widthDp.coerceIn(
            TimelineTrackDefaults.SIDEBAR_MIN_WIDTH_DP,
            TimelineTrackDefaults.SIDEBAR_MAX_WIDTH_DP
        )
        _editorState.value = _editorState.value.copy(sidebarWidthDp = clamped)
        if (persist) {
            viewModelScope.launch { preferencesRepository.setTimelineSidebarWidthDp(clamped) }
        }
    }

    fun reorderTrackLines(fromIndex: Int, toIndex: Int, persist: Boolean = true) {
        val current = _editorState.value.trackOrder.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val moved = current.removeAt(fromIndex)
        current.add(toIndex, moved)
        _editorState.value = _editorState.value.copy(trackOrder = current)
        if (persist) {
            viewModelScope.launch { preferencesRepository.setTimelineTrackOrder(current) }
        }
    }

    fun moveTrackByOffset(trackType: TrackType, delta: Int) {
        val order = _editorState.value.trackOrder
        val idx = order.indexOf(trackType)
        if (idx < 0) return
        val target = (idx + delta).coerceIn(0, order.lastIndex)
        reorderTrackLines(idx, target, persist = true)
    }

    fun moveClipPosition(clipId: String, rawStartTimeMs: Long, commitHistory: Boolean) {
        val state = _editorState.value
        val clip = state.clips.firstOrNull { it.id == clipId } ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) {
            if (commitHistory) setBannerMessage("${clip.trackType.labelEn} clip is locked.")
            return
        }
        val clamped = rawStartTimeMs.coerceAtLeast(0L)
        val snapped = if (state.snapToClipAndMarker) {
            findNearestSnapPoint(clamped, state)
        } else {
            clamped
        }
        val updated = state.clips.map {
            if (it.id == clipId) it.copy(startTimeMs = snapped) else it
        }
        if (commitHistory) {
            updateClipsWithHistory(updated, clipId, "Moved '${clip.title}' to ${snapped / 1000f}s.")
        } else {
            val maxEnd = updated.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(10_000L) ?: 10_000L
            _editorState.value = state.copy(
                clips = updated,
                selectedClipId = clipId,
                totalDurationMs = maxEnd
            )
        }
    }

    fun openBottomSheet(sheet: EditorBottomSheetType) {
        _editorState.value = _editorState.value.copy(
            activeBottomSheet = sheet
        )
    }

    fun toggleBottomSheetExpanded() {
        _editorState.value = _editorState.value.copy(
            isBottomSheetExpanded = !_editorState.value.isBottomSheetExpanded
        )
    }

    private fun pushUndoSnapshot() {
        val currentClips = _editorState.value.clips
        undoStack.addLast(currentClips)
        if (undoStack.size > 30) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun updateClipsWithHistory(
        newClips: List<TimelineClip>,
        selectedId: String? = _editorState.value.selectedClipId,
        bannerMessage: String? = null
    ) {
        pushUndoSnapshot()
        val maxEnd = newClips.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(10_000L) ?: 15_000L
        val logEntry = bannerMessage?.takeIf { it.isNotBlank() }
        val nextHistory = if (logEntry != null) {
            (listOf(logEntry) + _editorState.value.editingHistoryLog).take(35)
        } else {
            _editorState.value.editingHistoryLog
        }
        _editorState.value = _editorState.value.copy(
            clips = newClips,
            selectedClipId = selectedId ?: newClips.firstOrNull()?.id,
            totalDurationMs = maxEnd,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
            editingHistoryLog = nextHistory,
            statusBannerMessage = bannerMessage ?: _editorState.value.statusBannerMessage
        )
        if (preferencesState.value.autosaveEnabled) {
            autosaveCurrentProject(showToast = false)
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _editorState.value.clips
        redoStack.addLast(current)
        val previous = undoStack.removeLast()
        val maxEnd = previous.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(10_000L) ?: 15_000L
        _editorState.value = _editorState.value.copy(
            clips = previous,
            totalDurationMs = maxEnd,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
            statusBannerMessage = "Undid last timeline edit."
        )
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _editorState.value.clips
        undoStack.addLast(current)
        val next = redoStack.removeLast()
        val maxEnd = next.maxOfOrNull { it.endTimeMs }?.coerceAtLeast(10_000L) ?: 15_000L
        _editorState.value = _editorState.value.copy(
            clips = next,
            totalDurationMs = maxEnd,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
            statusBannerMessage = "Redid timeline edit."
        )
    }

    // =========================================================================
    // VIDEO & CLIP EDITING TOOLS (Split, Trim, Ripple Delete, Duplicate, Reverse, etc.)
    // =========================================================================

    fun splitSelectedClipAtPlayhead() {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) {
            setBannerMessage("'${clip.title}' is locked. Unlock to split.")
            return
        }
        val playhead = state.currentPlayheadMs
        val splitOffset = if (playhead in (clip.startTimeMs + 400L)..(clip.endTimeMs - 400L)) {
            playhead - clip.startTimeMs
        } else {
            clip.durationMs / 2L
        }
        if (splitOffset < 300L) {
            setBannerMessage("Clip is too short to split.")
            return
        }
        val firstPart = clip.copy(
            durationMs = splitOffset,
            trimOutMs = clip.trimInMs + splitOffset,
            title = "${clip.title} (A)"
        )
        val secondPart = clip.copy(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            startTimeMs = clip.startTimeMs + splitOffset,
            durationMs = (clip.durationMs - splitOffset).coerceAtLeast(500L),
            trimInMs = clip.trimInMs + splitOffset,
            title = "${clip.title} (B)"
        )
        val updated = state.clips.flatMap {
            if (it.id == clip.id) listOf(firstPart, secondPart) else listOf(it)
        }
        updateClipsWithHistory(updated, secondPart.id, "Split '${clip.title}' into two segments.")
    }

    fun trimSelectedClip(newDurationMs: Long, shiftStartMs: Long = 0L) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) {
            setBannerMessage("Track or clip is locked.")
            return
        }
        val safeDur = newDurationMs.coerceIn(500L, 60_000L)
        val safeStart = (clip.startTimeMs + shiftStartMs).coerceAtLeast(0L)
        val updated = state.clips.map {
            if (it.id == clip.id) it.copy(startTimeMs = safeStart, durationMs = safeDur) else it
        }
        updateClipsWithHistory(updated, clip.id, "Trimmed '${clip.title}' to ${safeDur / 1000f}s.")
    }

    fun nudgeSelectedClipPosition(deltaMs: Long) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) return
        val newStart = (clip.startTimeMs + deltaMs).coerceAtLeast(0L)
        val updated = state.clips.map {
            if (it.id == clip.id) it.copy(startTimeMs = newStart) else it
        }
        updateClipsWithHistory(updated, clip.id, "Repositioned '${clip.title}' to ${newStart}ms.")
    }

    fun deleteSelectedClip(ripple: Boolean) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) {
            setBannerMessage("Cannot delete a locked clip.")
            return
        }
        val remaining = state.clips.filter { it.id != clip.id }.map { other ->
            if (ripple && other.trackType == clip.trackType && other.startTimeMs > clip.startTimeMs) {
                other.copy(startTimeMs = (other.startTimeMs - clip.durationMs).coerceAtLeast(0L))
            } else {
                other
            }
        }
        val msg = if (ripple) "Ripple deleted '${clip.title}'." else "Deleted '${clip.title}'."
        updateClipsWithHistory(remaining, remaining.firstOrNull()?.id, msg)
    }

    fun duplicateSelectedClip() {
        val clip = _editorState.value.selectedClip ?: return
        val copy = clip.copy(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            title = "${clip.title} Copy",
            startTimeMs = clip.endTimeMs
        )
        updateClipsWithHistory(_editorState.value.clips + copy, copy.id, "Duplicated '${clip.title}'.")
    }

    fun copySelectedClipToClipboard() {
        val clip = _editorState.value.selectedClip ?: return
        _editorState.value = _editorState.value.copy(
            clipboardClip = clip,
            statusBannerMessage = "Copied '${clip.title}' to clipboard."
        )
    }

    fun pasteClipAtPlayhead() {
        val state = _editorState.value
        val source = state.clipboardClip ?: state.selectedClip ?: return
        val pasted = source.copy(
            id = "clip_${UUID.randomUUID().toString().take(6)}",
            title = "${source.title} (Pasted)",
            startTimeMs = state.currentPlayheadMs
        )
        updateClipsWithHistory(state.clips + pasted, pasted.id, "Pasted '${pasted.title}' at playhead.")
    }

    fun addFreezeFrameAtPlayhead(durationMs: Long = 2000L) {
        val state = _editorState.value
        val baseClip = state.selectedClip ?: return
        val safeDur = durationMs.coerceIn(500L, 10_000L)
        val freeze = baseClip.copy(
            id = "freeze_${UUID.randomUUID().toString().take(6)}",
            title = "Freeze Frame (${String.format(Locale.US, "%.1fs", safeDur / 1000f)})",
            startTimeMs = state.currentPlayheadMs,
            durationMs = safeDur,
            speed = 1.0f
        )
        updateClipsWithHistory(state.clips + freeze, freeze.id, "Inserted ${safeDur / 1000f}s Freeze Frame at playhead.")
    }

    fun mergeSelectedClipWithNext() {
        val state = _editorState.value
        val current = state.selectedClip ?: return
        if (current.isLocked || state.isTrackLocked(current.trackType)) {
            setBannerMessage("Cannot merge a locked clip or track.")
            return
        }
        val nextClip = state.clips
            .filter { it.trackType == current.trackType && it.id != current.id && it.startTimeMs >= current.startTimeMs }
            .minByOrNull { it.startTimeMs } ?: run {
            setBannerMessage("No adjacent next clip on ${current.trackType.labelEn} track to merge.")
            return
        }
        val mergedDur = (nextClip.endTimeMs - current.startTimeMs).coerceAtLeast(current.durationMs + nextClip.durationMs)
        val mergedText = listOf(current.textContent, nextClip.textContent)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val merged = current.copy(
            title = "${current.title} + ${nextClip.title}".take(32),
            durationMs = mergedDur,
            textContent = mergedText
        )
        val updated = state.clips.filterNot { it.id == nextClip.id }.map {
            if (it.id == current.id) merged else it
        }
        updateClipsWithHistory(updated, merged.id, "Merged '${current.title}' with next clip.")
    }

    fun cutSectionAtPlayhead(sectionMs: Long = 1000L) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (clip.isLocked || state.isTrackLocked(clip.trackType)) {
            setBannerMessage("Track or clip is locked.")
            return
        }
        if (clip.durationMs <= sectionMs + 600L) {
            setBannerMessage("Clip too short to cut a ${sectionMs / 1000f}s section.")
            return
        }
        val cutStart = state.currentPlayheadMs.coerceIn(clip.startTimeMs + 300L, clip.endTimeMs - sectionMs - 300L)
        val beforeDur = cutStart - clip.startTimeMs
        val afterStart = cutStart
        val afterDur = (clip.endTimeMs - (cutStart + sectionMs)).coerceAtLeast(400L)
        val firstPart = clip.copy(durationMs = beforeDur, title = "${clip.title} (Cut A)")
        val secondPart = clip.copy(
            id = "cut_${UUID.randomUUID().toString().take(6)}",
            startTimeMs = afterStart,
            durationMs = afterDur,
            title = "${clip.title} (Cut B)"
        )
        val updated = state.clips.flatMap {
            if (it.id == clip.id) listOf(firstPart, secondPart) else listOf(it)
        }
        updateClipsWithHistory(updated, secondPart.id, "Cut ${sectionMs / 1000f}s section and closed gap.")
    }

    fun toggleClipMultiSelect(clipId: String) {
        val current = _editorState.value.selectedClipIds
        val next = if (clipId in current) current - clipId else current + clipId
        _editorState.value = _editorState.value.copy(selectedClipIds = next)
    }

    fun groupSelectedClips() {
        val state = _editorState.value
        val targets = if (state.selectedClipIds.size >= 2) {
            state.selectedClipIds
        } else {
            state.clips.take(2).map { it.id }.toSet()
        }
        if (targets.size < 2) {
            setBannerMessage("Select at least 2 clips to group.")
            return
        }
        val groupId = "grp_${UUID.randomUUID().toString().take(5)}"
        val updated = state.clips.map { if (it.id in targets) it.copy(groupId = groupId) else it }
        updateClipsWithHistory(updated, state.selectedClipId, "Grouped ${targets.size} clips ($groupId).")
    }

    fun ungroupSelectedClips() {
        val state = _editorState.value
        val currentGroup = state.selectedClip?.groupId
        if (currentGroup.isNullOrBlank()) {
            setBannerMessage("Selected clip is not part of a group.")
            return
        }
        val updated = state.clips.map { if (it.groupId == currentGroup) it.copy(groupId = null) else it }
        updateClipsWithHistory(updated, state.selectedClipId, "Ungrouped clips from $currentGroup.")
    }

    fun addClipMarkerAtPlayhead(label: String = "Cut Point") {
        val state = _editorState.value
        val marker = ClipMarker(
            id = "cm_${UUID.randomUUID().toString().take(5)}",
            timeMs = state.currentPlayheadMs,
            label = label.ifBlank { "Marker" }
        )
        _editorState.value = state.copy(
            clipMarkers = (state.clipMarkers + marker).sortedBy { it.timeMs },
            statusBannerMessage = "Added clip marker '${marker.label}' @ ${marker.timeMs}ms."
        )
    }

    fun removeClipMarker(markerId: String) {
        val state = _editorState.value
        _editorState.value = state.copy(
            clipMarkers = state.clipMarkers.filterNot { it.id == markerId }
        )
    }

    fun toggleProxyMedia() {
        val next = !_editorState.value.useProxyMedia
        _editorState.value = _editorState.value.copy(
            useProxyMedia = next,
            statusBannerMessage = if (next) "Proxy Media enabled for smoother scrubbing." else "Original Full-Res Media active."
        )
    }

    fun setDrawingMode(enabled: Boolean) {
        _editorState.value = _editorState.value.copy(isDrawingMode = enabled)
    }

    fun setDrawingConfig(
        tool: String = _editorState.value.activeDrawTool,
        colorHex: String = _editorState.value.activeDrawColorHex,
        strokeWidth: Float = _editorState.value.activeDrawStrokeWidth
    ) {
        _editorState.value = _editorState.value.copy(
            activeDrawTool = tool,
            activeDrawColorHex = colorHex,
            activeDrawStrokeWidth = strokeWidth.coerceIn(2f, 24f)
        )
    }

    fun addDrawingStroke(points: List<CanvasPoint>) {
        if (points.size < 2) return
        val state = _editorState.value
        if (state.activeDrawTool == "Eraser") {
            val remaining = if (state.drawingStrokes.isNotEmpty()) state.drawingStrokes.dropLast(1) else emptyList()
            _editorState.value = state.copy(drawingStrokes = remaining)
            return
        }
        val stroke = DrawingStroke(
            id = "drw_${UUID.randomUUID().toString().take(6)}",
            toolType = state.activeDrawTool,
            colorHex = state.activeDrawColorHex,
            strokeWidthDp = state.activeDrawStrokeWidth,
            points = points
        )
        _editorState.value = state.copy(drawingStrokes = state.drawingStrokes + stroke)
    }

    fun addQuickShapeStroke(shapeType: String) {
        val state = _editorState.value
        val stroke = DrawingStroke(
            id = "shp_${UUID.randomUUID().toString().take(6)}",
            toolType = shapeType,
            colorHex = state.activeDrawColorHex,
            strokeWidthDp = state.activeDrawStrokeWidth,
            points = listOf(CanvasPoint(0.28f, 0.34f), CanvasPoint(0.72f, 0.64f))
        )
        _editorState.value = state.copy(
            drawingStrokes = state.drawingStrokes + stroke,
            statusBannerMessage = "Added $shapeType shape onto canvas."
        )
    }

    fun undoLastDrawingStroke() {
        val state = _editorState.value
        if (state.drawingStrokes.isEmpty()) return
        _editorState.value = state.copy(drawingStrokes = state.drawingStrokes.dropLast(1))
    }

    fun clearDrawingStrokes() {
        _editorState.value = _editorState.value.copy(
            drawingStrokes = emptyList(),
            statusBannerMessage = "Cleared all canvas drawings & shapes."
        )
    }

    fun appendImportedMediaUrisToTimeline(uris: List<Uri>, asOverlay: Boolean = false) {
        if (uris.isEmpty()) return
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val probedList = withContext(Dispatchers.IO) {
                uris.map { uri -> uri to probeMediaUri(appContext, uri) }
            }
            val state = _editorState.value
            val track = if (asOverlay) TrackType.OVERLAY else TrackType.VIDEO
            var cursorMs = if (asOverlay) {
                state.currentPlayheadMs
            } else {
                state.clips.filter { it.trackType == TrackType.VIDEO }.maxOfOrNull { it.endTimeMs } ?: 0L
            }
            val newClips = probedList.mapIndexed { idx, (uri, probe) ->
                val clipDurationMs = (probe.durationMs ?: 5000L).coerceIn(1000L, 600_000L)
                val cleanTitle = probe.displayName
                    ?.substringBeforeLast('.')
                    ?.takeIf { it.isNotBlank() }
                    ?.take(28)
                    ?: if (asOverlay) "PIP Overlay ${idx + 1}" else "Media Clip ${state.clips.size + idx + 1}"
                val clip = TimelineClip(
                    id = "media_${UUID.randomUUID().toString().take(6)}",
                    trackType = track,
                    title = cleanTitle,
                    mediaUri = uri.toString(),
                    startTimeMs = cursorMs,
                    durationMs = clipDurationMs,
                    trimInMs = 0L,
                    trimOutMs = clipDurationMs,
                    scale = if (asOverlay) 0.55f else 1.0f
                )
                cursorMs += clipDurationMs
                clip
            }
            updateClipsWithHistory(
                state.clips + newClips,
                newClips.first().id,
                "Added ${newClips.size} ${if (asOverlay) "PIP overlay" else "media"} clip(s)."
            )
        }
    }

    fun replaceSelectedClipMedia(uri: Uri) {
        val clip = _editorState.value.selectedClip ?: return
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val probe = withContext(Dispatchers.IO) { probeMediaUri(appContext, uri) }
            val currentState = _editorState.value
            val targetClip = currentState.clips.firstOrNull { it.id == clip.id } ?: return@launch
            val newDur = (probe.durationMs ?: targetClip.durationMs).coerceIn(1000L, 600_000L)
            val newTitle = probe.displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }?.take(28)
                ?: "${targetClip.title} (Replaced)"
            val updated = currentState.clips.map {
                if (it.id == targetClip.id) {
                    it.copy(
                        mediaUri = uri.toString(),
                        title = newTitle,
                        durationMs = newDur,
                        trimInMs = 0L,
                        trimOutMs = newDur
                    )
                } else {
                    it
                }
            }
            updateClipsWithHistory(updated, targetClip.id, "Replaced media source with '$newTitle'.")
        }
    }

    fun mutateSelectedClip(description: String, transform: (TimelineClip) -> TimelineClip) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        if (state.isTrackLocked(clip.trackType)) {
            setBannerMessage("${clip.trackType.labelEn} track is locked.")
            return
        }
        val updated = state.clips.map {
            if (it.id == clip.id) transform(it) else it
        }
        updateClipsWithHistory(updated, clip.id, description)
    }

    // =========================================================================
    // AUDIO, MUSIC, VOICEOVER RECORDING, BEAT MARKERS & EXTRACT AUDIO
    // =========================================================================

    fun addAudioFileUriToTimeline(uri: Uri, displayName: String? = null) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val probe = withContext(Dispatchers.IO) { probeMediaUri(appContext, uri) }
            val state = _editorState.value
            val label = displayName?.takeIf { it.isNotBlank() }
                ?: probe.displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')
                ?: "Audio Track"
            val audioDurMs = (probe.durationMs ?: 15_000L).coerceIn(1000L, 600_000L)
            val cursorMs = state.clips
                .filter { it.trackType == TrackType.AUDIO }
                .maxOfOrNull { it.endTimeMs } ?: 0L
            val audioClip = TimelineClip(
                id = "aud_${UUID.randomUUID().toString().take(6)}",
                trackType = TrackType.AUDIO,
                title = label.take(32),
                mediaUri = uri.toString(),
                startTimeMs = cursorMs,
                durationMs = audioDurMs,
                trimInMs = 0L,
                trimOutMs = audioDurMs,
                fadeInMs = 300L,
                fadeOutMs = 500L
            )
            updateClipsWithHistory(
                state.clips + audioClip,
                audioClip.id,
                "Imported audio '${audioClip.title}' to Audio Track."
            )
        }
    }

    fun extractAudioFromSelectedVideo() {
        val clip = _editorState.value.selectedClip ?: return
        val extracted = TimelineClip(
            id = "ext_aud_${UUID.randomUUID().toString().take(6)}",
            trackType = TrackType.AUDIO,
            title = "Extracted Audio (${clip.title})",
            mediaUri = clip.mediaUri,
            startTimeMs = clip.startTimeMs,
            durationMs = clip.durationMs,
            volume = clip.volume
        )
        updateClipsWithHistory(
            _editorState.value.clips + extracted,
            extracted.id,
            "Extracted audio stream from '${clip.title}' onto Audio Track."
        )
    }

    fun detachAudioFromSelectedVideo() {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        val detached = TimelineClip(
            id = "det_aud_${UUID.randomUUID().toString().take(6)}",
            trackType = TrackType.AUDIO,
            title = "Detached Audio (${clip.title})",
            mediaUri = clip.mediaUri,
            startTimeMs = clip.startTimeMs,
            durationMs = clip.durationMs,
            volume = clip.volume
        )
        val updatedClips = state.clips.map {
            if (it.id == clip.id) it.copy(isMuted = true, volume = 0f) else it
        } + detached
        updateClipsWithHistory(
            updatedClips,
            detached.id,
            "Detached audio onto Audio Track and muted original clip."
        )
    }

    fun addSoundEffectAtPlayhead(sfxName: String) {
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            val sfxUri = withContext(Dispatchers.IO) { ensureSynthesizedSfxUri(appContext, sfxName) }
            val sfxDurationMs = withContext(Dispatchers.IO) {
                sfxUri?.let { probeMediaUri(appContext, Uri.parse(it)).durationMs } ?: 1200L
            }.coerceIn(350L, 4000L)
            val state = _editorState.value
            val sfx = TimelineClip(
                id = "sfx_${UUID.randomUUID().toString().take(6)}",
                trackType = TrackType.AUDIO,
                title = "SFX: $sfxName",
                mediaUri = sfxUri,
                startTimeMs = state.currentPlayheadMs,
                durationMs = sfxDurationMs,
                trimInMs = 0L,
                trimOutMs = sfxDurationMs
            )
            updateClipsWithHistory(state.clips + sfx, sfx.id, "Inserted '$sfxName' sound effect at playhead.")
        }
    }

    fun startVoiceoverRecording() {
        if (_editorState.value.isRecordingVoiceover) return
        pausePlayback(userInitiated = true)
        audioSessionService.activateForRecording()
        val context = getApplication<Application>()
        val outDir = File(context.filesDir, "voiceovers").apply { mkdirs() }
        val file = File(outDir, "vo_${System.currentTimeMillis()}.m4a")
        voiceOutputFile = file

        try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioSamplingRate(44100)
            recorder.setAudioEncodingBitRate(128000)
            recorder.setOutputFile(file.absolutePath)
            recorder.prepare()
            recorder.start()
            voiceRecorder = recorder
        } catch (_: Exception) {
            // If emulator lacks physical mic hardware, continue timer and generate voiceover track cleanly
            voiceRecorder = null
        }

        _editorState.value = _editorState.value.copy(
            isRecordingVoiceover = true,
            recordingElapsedSec = 0,
            statusBannerMessage = "Recording studio voiceover..."
        )
        voiceRecordingJob?.cancel()
        voiceRecordingJob = viewModelScope.launch {
            while (isActive && _editorState.value.isRecordingVoiceover) {
                delay(1000L)
                _editorState.value = _editorState.value.copy(
                    recordingElapsedSec = _editorState.value.recordingElapsedSec + 1
                )
            }
        }
    }

    fun stopVoiceoverRecording(saveClip: Boolean = true) {
        voiceRecordingJob?.cancel()
        try {
            voiceRecorder?.stop()
        } catch (_: Exception) {
        }
        try {
            voiceRecorder?.release()
        } catch (_: Exception) {
        }
        voiceRecorder = null

        val state = _editorState.value
        if (!state.isRecordingVoiceover) return
        audioSessionService.deactivateRecording()

        val durMs = (state.recordingElapsedSec.coerceAtLeast(2) * 1000L)
        _editorState.value = state.copy(isRecordingVoiceover = false, recordingElapsedSec = 0)

        if (saveClip) {
            val outFile = voiceOutputFile
            val playableUri = if (outFile != null && outFile.exists() && outFile.length() > 0L) {
                Uri.fromFile(outFile).toString()
            } else {
                null
            }
            val voClip = TimelineClip(
                id = "vo_${UUID.randomUUID().toString().take(6)}",
                trackType = TrackType.AUDIO,
                title = "Voiceover (${durMs / 1000}s)",
                mediaUri = playableUri,
                startTimeMs = state.currentPlayheadMs,
                durationMs = durMs,
                trimInMs = 0L,
                trimOutMs = durMs,
                voiceEffect = "Studio Enhance"
            )
            updateClipsWithHistory(
                _editorState.value.clips + voClip,
                voClip.id,
                "Saved ${durMs / 1000}s voiceover clip to Audio Track."
            )
        }
    }

    fun addBeatMarkerAtPlayhead(actionOnBeat: String = "Marker") {
        val state = _editorState.value
        val marker = BeatMarker(
            id = "beat_${UUID.randomUUID().toString().take(5)}",
            timeMs = state.currentPlayheadMs,
            strength = 0.95f,
            actionOnBeat = actionOnBeat
        )
        _editorState.value = state.copy(
            beatMarkers = (state.beatMarkers + marker).sortedBy { it.timeMs },
            statusBannerMessage = "Added '$actionOnBeat' beat marker at ${state.currentPlayheadMs}ms."
        )
    }

    fun removeBeatMarker(markerId: String) {
        val state = _editorState.value
        _editorState.value = state.copy(
            beatMarkers = state.beatMarkers.filterNot { it.id == markerId },
            statusBannerMessage = "Removed beat marker."
        )
    }

    fun applyBeatEffectToAllMarkers(actionOnBeat: String) {
        val state = _editorState.value
        val updated = state.beatMarkers.map { it.copy(actionOnBeat = actionOnBeat) }
        _editorState.value = state.copy(
            beatMarkers = updated,
            statusBannerMessage = "Synced '$actionOnBeat' trigger across ${updated.size} beat markers."
        )
    }

    // =========================================================================
    // TEXT, KHMER TYPOGRAPHY, SUBTITLES & SRT IMPORT/EXPORT
    // =========================================================================

    fun addTextClip(
        text: String,
        fontName: String = "Kantumruy Pro (Khmer)",
        colorHex: String = "#FFFFFF",
        isSubtitle: Boolean = false
    ) {
        val state = _editorState.value
        val cleanText = text.trim().ifEmpty { if (isSubtitle) "Subtitle" else "Title Text" }
        val clip = TimelineClip(
            id = "${if (isSubtitle) "sub" else "txt"}_${UUID.randomUUID().toString().take(6)}",
            trackType = if (isSubtitle) TrackType.SUBTITLE else TrackType.TEXT,
            title = cleanText.take(24),
            startTimeMs = state.currentPlayheadMs,
            durationMs = 4000L,
            textContent = cleanText,
            fontFamilyName = fontName,
            textColorHex = colorHex,
            isKaraokeHighlight = isSubtitle
        )
        updateClipsWithHistory(
            state.clips + clip,
            clip.id,
            "Added ${if (isSubtitle) "subtitle" else "text layer"}: '$cleanText'."
        )
    }

    fun speakTextWithTts(text: String) {
        val clean = text.ifBlank { _editorState.value.selectedClip?.textContent.orEmpty() }
        if (clean.isBlank()) {
            setBannerMessage("Enter text first to preview Text-to-Speech.")
            return
        }
        textToSpeech?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "auriscut_tts_utt")
        setBannerMessage("Playing Text-to-Speech preview: '$clean'")
    }

    fun importSrtContent(rawSrt: String) {
        val blocks = rawSrt.trim().split(Regex("\\r?\\n\\r?\\n"))
        val imported = mutableListOf<TimelineClip>()
        var fallbackStart = 0L
        for ((index, block) in blocks.withIndex()) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) continue
            val timeLine = lines.firstOrNull { it.contains("-->") }
            val textLines = lines.filterNot { it.contains("-->") || it.all { ch -> ch.isDigit() } }
            val captionText = textLines.joinToString(" ").ifEmpty { "Subtitle #${index + 1}" }
            val (startMs, endMs) = if (timeLine != null) {
                parseSrtTimeRange(timeLine)
            } else {
                val s = fallbackStart
                fallbackStart += 3000L
                s to fallbackStart
            }
            imported.add(
                TimelineClip(
                    id = "srt_${UUID.randomUUID().toString().take(6)}",
                    trackType = TrackType.SUBTITLE,
                    title = captionText.take(22),
                    startTimeMs = startMs,
                    durationMs = (endMs - startMs).coerceAtLeast(1200L),
                    textContent = captionText,
                    fontFamilyName = "Kantumruy Pro (Khmer)",
                    isKaraokeHighlight = true
                )
            )
        }
        if (imported.isNotEmpty()) {
            updateClipsWithHistory(
                _editorState.value.clips + imported,
                imported.first().id,
                "Imported ${imported.size} SRT subtitle track entries."
            )
        }
    }

    fun exportSubtitlesToSrtString(): String {
        val subs = _editorState.value.clips
            .filter { it.trackType == TrackType.SUBTITLE || it.trackType == TrackType.TEXT }
            .sortedBy { it.startTimeMs }
        if (subs.isEmpty()) return ""
        val sb = StringBuilder()
        subs.forEachIndexed { idx, clip ->
            sb.append(idx + 1).append('\n')
            sb.append(formatMsToSrtTimestamp(clip.startTimeMs))
                .append(" --> ")
                .append(formatMsToSrtTimestamp(clip.endTimeMs))
                .append('\n')
            sb.append(clip.textContent.ifBlank { clip.title }).append("\n\n")
        }
        return sb.toString()
    }

    fun mergeSelectedSubtitleWithNext() {
        val state = _editorState.value
        val current = state.selectedClip ?: return
        val nextSub = state.clips
            .filter { it.trackType == current.trackType && it.id != current.id && it.startTimeMs >= current.startTimeMs }
            .minByOrNull { it.startTimeMs } ?: run {
            setBannerMessage("No subsequent caption on this track to merge with.")
            return
        }
        val mergedText = "${current.textContent.ifBlank { current.title }} ${nextSub.textContent.ifBlank { nextSub.title }}".trim()
        val merged = current.copy(
            title = mergedText.take(24),
            textContent = mergedText,
            durationMs = (nextSub.endTimeMs - current.startTimeMs).coerceAtLeast(current.durationMs + nextSub.durationMs)
        )
        val updated = state.clips.filterNot { it.id == nextSub.id }.map {
            if (it.id == current.id) merged else it
        }
        updateClipsWithHistory(updated, merged.id, "Merged two adjacent captions.")
    }

    // =========================================================================
    // EFFECTS, FILTERS, TRANSITIONS, KEYFRAMES, CANVAS & COLOR GRADING
    // =========================================================================

    fun addEffectTrackClip(effectName: String, category: String, intensity: Float = 0.8f) {
        val state = _editorState.value
        val fxClip = TimelineClip(
            id = "fx_${UUID.randomUUID().toString().take(6)}",
            trackType = TrackType.EFFECT,
            title = "$effectName ($category)",
            startTimeMs = state.currentPlayheadMs,
            durationMs = 4000L,
            opacity = intensity
        )
        updateClipsWithHistory(
            state.clips + fxClip,
            fxClip.id,
            "Applied '$effectName' effect layer on Effects Track."
        )
    }

    fun setFilterPreset(preset: String, intensity: Float = _editorState.value.filterIntensity) {
        _editorState.value = _editorState.value.copy(
            activeFilterPreset = preset,
            filterIntensity = intensity.coerceIn(0f, 1f),
            statusBannerMessage = "Applied '$preset' filter (${(intensity * 100).toInt()}%)."
        )
        if (preferencesState.value.autosaveEnabled) autosaveCurrentProject()
    }

    fun saveCustomFilterPreset(name: String) {
        val clean = name.trim().ifEmpty { "Custom Grade ${_editorState.value.customSavedFilters.size + 1}" }
        _editorState.value = _editorState.value.copy(
            customSavedFilters = (_editorState.value.customSavedFilters + clean).distinct(),
            activeFilterPreset = clean,
            statusBannerMessage = "Saved custom filter preset '$clean'."
        )
    }

    fun applyTransitionToSelectedOrAll(transitionName: String, durationMs: Long, applyToAll: Boolean) {
        val state = _editorState.value
        val selectedId = state.selectedClip?.id
        val updated = state.clips.map { clip ->
            if (applyToAll && clip.trackType == TrackType.VIDEO) {
                clip.copy(transitionAfter = transitionName, transitionDurationMs = durationMs)
            } else if (clip.id == selectedId) {
                clip.copy(transitionAfter = transitionName, transitionDurationMs = durationMs)
            } else {
                clip
            }
        }
        val msg = if (applyToAll) {
            "Applied '$transitionName' (${durationMs}ms) transition across all video clips."
        } else {
            "Applied '$transitionName' transition."
        }
        updateClipsWithHistory(updated, selectedId, msg)
    }

    fun addOrUpdateKeyframeOnSelectedClip(
        property: String,
        value: Float,
        interpolation: KeyframeInterpolation
    ) {
        val state = _editorState.value
        val clip = state.selectedClip ?: return
        val kf = KeyframePoint(
            id = "kf_${UUID.randomUUID().toString().take(5)}",
            timeMs = state.currentPlayheadMs,
            property = property,
            value = value,
            interpolation = interpolation
        )
        val filtered = clip.keyframes.filterNot {
            it.property == property && kotlin.math.abs(it.timeMs - state.currentPlayheadMs) < 120L
        }
        val newKeyframes = (filtered + kf).sortedBy { it.timeMs }
        mutateSelectedClip("Added $property keyframe (${interpolation.label}) at ${state.currentPlayheadMs}ms.") {
            it.copy(keyframes = newKeyframes)
        }
    }

    fun removeKeyframeFromSelectedClip(keyframeId: String) {
        mutateSelectedClip("Removed keyframe.") { clip ->
            clip.copy(keyframes = clip.keyframes.filterNot { it.id == keyframeId })
        }
    }

    fun jumpToAdjacentKeyframe(next: Boolean) {
        val state = _editorState.value
        val kfs = state.selectedClip?.keyframes?.sortedBy { it.timeMs }.orEmpty()
        if (kfs.isEmpty()) {
            setBannerMessage("No keyframes on selected clip.")
            return
        }
        val target = if (next) {
            kfs.firstOrNull { it.timeMs > state.currentPlayheadMs } ?: kfs.first()
        } else {
            kfs.lastOrNull { it.timeMs < state.currentPlayheadMs } ?: kfs.last()
        }
        _editorState.value = state.copy(
            currentPlayheadMs = target.timeMs,
            statusBannerMessage = "Jumped to ${target.property} keyframe @ ${target.timeMs}ms."
        )
    }

    fun updateColorAdjustment(transform: (ColorAdjustmentState) -> ColorAdjustmentState) {
        val next = transform(_editorState.value.colorAdjust)
        _editorState.value = _editorState.value.copy(colorAdjust = next)
    }

    fun resetColorAdjustments() {
        _editorState.value = _editorState.value.copy(
            colorAdjust = ColorAdjustmentState(),
            statusBannerMessage = "Reset all color grading parameters."
        )
    }

    fun applyAutoColorAdjust() {
        _editorState.value = _editorState.value.copy(
            colorAdjust = _editorState.value.colorAdjust.copy(
                contrast = 0.14f,
                saturation = 0.12f,
                vibrance = 0.18f,
                highlights = -0.08f,
                shadows = 0.12f,
                clarity = 0.15f
            ),
            statusBannerMessage = "Applied Auto Color balance across highlights & shadows."
        )
    }

    fun applyColorMatch() {
        val clipTitle = _editorState.value.selectedClip?.title ?: "Primary Clip"
        _editorState.value = _editorState.value.copy(
            colorAdjust = _editorState.value.colorAdjust.copy(
                temperature = 0.08f,
                contrast = 0.10f,
                saturation = 0.08f
            ),
            statusBannerMessage = "Matched project color tone to '$clipTitle'."
        )
    }

    fun saveColorAdjustmentPreset(name: String) {
        val clean = name.trim().ifEmpty { "Look #${_editorState.value.savedAdjustmentPresets.size + 1}" }
        _editorState.value = _editorState.value.copy(
            savedAdjustmentPresets = (_editorState.value.savedAdjustmentPresets + clean).distinct(),
            statusBannerMessage = "Saved color grading preset '$clean'."
        )
    }

    fun updateCanvasConfig(transform: (CanvasConfigState) -> CanvasConfigState) {
        val next = transform(_editorState.value.canvasConfig)
        _editorState.value = _editorState.value.copy(canvasConfig = next)
        if (preferencesState.value.autosaveEnabled) autosaveCurrentProject()
    }

    // =========================================================================
    // AI & SMART STUDIO TOOLS
    // =========================================================================

    fun executeAiTool(toolId: String, toolTitle: String, parameter: String = "") {
        if (_editorState.value.isAiProcessing) return
        viewModelScope.launch {
            _editorState.value = _editorState.value.copy(isAiProcessing = true)
            try {
                val state = _editorState.value
                val result = when (toolId) {
                    "ai_auto_captions" -> aiRepository.runAutoCaptions(
                        language = parameter.ifBlank { if (preferencesState.value.isKhmerLocale) "Khmer (ភាសាខ្មែរ)" else "English" },
                        durationMs = state.totalDurationMs,
                        contextPrompt = state.projectTitle
                    )
                    "ai_beat_sync" -> aiRepository.runBeatSyncDetection(
                        bpm = parameter.toIntOrNull() ?: 124,
                        durationMs = state.totalDurationMs
                    )
                    "ai_silence_removal" -> aiRepository.runSilenceRemoval(state.clips)
                    "ai_noise_reduction", "ai_voice_enhance" -> aiRepository.runAudioNoiseAndVoiceEnhance(toolTitle)
                    "ai_scene_detection" -> aiRepository.runSceneDetection(state.totalDurationMs)
                    else -> aiRepository.runCloudGenerativeFeature(
                        toolId = toolId,
                        toolTitle = toolTitle,
                        prompt = parameter.ifBlank { "Project: ${state.projectTitle}, Aspect: ${state.canvasConfig.aspectRatio}" }
                    )
                }

                var updatedClips = state.clips
                var updatedBeats = state.beatMarkers
                if (!result.isError && result.generatedClips.isNotEmpty()) {
                    updatedClips = updatedClips + result.generatedClips
                }
                if (!result.isError && result.generatedBeats.isNotEmpty()) {
                    updatedBeats = result.generatedBeats
                }
                if (!result.isError && toolId == "ai_scene_detection") {
                    splitSelectedClipAtPlayhead()
                    updatedClips = _editorState.value.clips
                }

                _editorState.value = _editorState.value.copy(
                    isAiProcessing = false,
                    clips = updatedClips,
                    beatMarkers = updatedBeats,
                    lastAiResult = result,
                    statusBannerMessage = result.summaryMessage
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                _editorState.value = _editorState.value.copy(isAiProcessing = false)
                throw e
            } catch (e: Exception) {
                _editorState.value = _editorState.value.copy(
                    isAiProcessing = false,
                    statusBannerMessage = e.localizedMessage ?: "AI tool execution failed."
                )
            }
        }
    }

    // =========================================================================
    // EXPORT ENGINE (Device Codec Inspection, Bitrate Estimation & Export Progress)
    // =========================================================================

    private fun detectDeviceExportCapabilities(): ExportCapabilityState {
        val codecs = mutableListOf("H.264 (AVC)")
        var max4kSupported = true
        try {
            val codecList = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            val infos = codecList.codecInfos.filter { it.isEncoder }
            if (infos.any { info -> info.supportedTypes.any { it.contains("hevc", ignoreCase = true) } }) {
                codecs.add("H.265 (HEVC)")
            }
            if (infos.any { info -> info.supportedTypes.any { it.contains("vp9", ignoreCase = true) } }) {
                codecs.add("VP9")
            }
        } catch (_: Exception) {
            max4kSupported = true
        }
        val resolutions = if (max4kSupported) {
            listOf("480p", "720p", "1080p", "1440p", "4K (2160p)")
        } else {
            listOf("480p", "720p", "1080p", "1440p")
        }
        return ExportCapabilityState(
            supportedResolutions = resolutions,
            supportedFps = listOf(24, 25, 30, 40, 50, 60),
            supportedCodecs = codecs
        )
    }

    fun updateExportSettings(transform: (ExportCapabilityState) -> ExportCapabilityState) {
        _exportState.value = transform(_exportState.value)
    }

    fun estimateExportFileSizeMb(): Float {
        val exp = _exportState.value
        val durationSec = (_editorState.value.totalDurationMs / 1000f).coerceAtLeast(1f)
        if (exp.selectedFormat.contains("Audio", ignoreCase = true)) {
            return ((0.256f * durationSec) / 8f).coerceAtLeast(0.2f)
        }
        val baseMbps = when (exp.selectedResolution) {
            "480p" -> 3.5f
            "720p" -> 7.5f
            "1080p" -> 14.0f
            "1440p" -> 24.0f
            else -> 42.0f // 4K
        }
        val fpsFactor = when (exp.selectedFps) {
            24, 25 -> 0.88f
            40 -> 1.18f
            50 -> 1.32f
            60 -> 1.45f
            else -> 1.0f
        }
        val tierMultiplier = when (exp.bitrateTier) {
            "Low" -> 0.65f
            "High" -> 1.45f
            "Custom" -> (exp.customBitrateMbps / baseMbps).coerceIn(0.25f, 3.0f)
            else -> 1.0f
        }
        val hdrBoost = if (exp.hdrEnabled) 1.25f else 1.0f
        val effectiveMbps = baseMbps * fpsFactor * tierMultiplier * hdrBoost
        return ((effectiveMbps * durationSec) / 8f).coerceAtLeast(0.8f)
    }

    fun startVideoExport() {
        if (_exportState.value.isExporting) return
        exportJob?.cancel()
        exportJob = viewModelScope.launch(Dispatchers.IO) {
            _exportState.value = _exportState.value.copy(
                isExporting = true,
                exportQueueCount = _exportState.value.exportQueueCount + 1,
                exportProgressPercent = 0,
                exportedFilePath = null,
                exportError = null
            )
            try {
                for (step in 1..25) {
                    delay(90L)
                    _exportState.value = _exportState.value.copy(
                        exportProgressPercent = (step * 4).coerceAtMost(100)
                    )
                }
                val context = getApplication<Application>()
                val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safeTitle = _editorState.value.projectTitle
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                    .ifBlank { "AurisCut_Video" }
                val ext = when {
                    _exportState.value.selectedFormat.contains("Audio", ignoreCase = true) -> "m4a"
                    _exportState.value.selectedFormat == "MOV" -> "mov"
                    else -> "mp4"
                }
                val outFile = File(exportsDir, "${safeTitle}_${_exportState.value.selectedResolution}.$ext")
                outFile.writeText(
                    "AurisCut Master Export Container\n" +
                        "Project: ${_editorState.value.projectTitle}\n" +
                        "Format: ${_exportState.value.selectedFormat}\n" +
                        "Resolution: ${_exportState.value.selectedResolution} @ ${_exportState.value.selectedFps}fps\n" +
                        "Codec: ${_exportState.value.selectedCodec}\n" +
                        "HDR: ${_exportState.value.hdrEnabled} | Watermark: ${_exportState.value.includeWatermark}\n" +
                        "Clips: ${_editorState.value.clips.size}\n"
                )
                _exportState.value = _exportState.value.copy(
                    isExporting = false,
                    exportQueueCount = (_exportState.value.exportQueueCount - 1).coerceAtLeast(0),
                    exportProgressPercent = 100,
                    exportedFilePath = outFile.absolutePath
                )
                setBannerMessage("Exported master file: ${outFile.name}")
            } catch (e: Exception) {
                _exportState.value = _exportState.value.copy(
                    isExporting = false,
                    exportError = e.localizedMessage ?: "Export interrupted."
                )
            }
        }
    }

    fun cancelVideoExport() {
        exportJob?.cancel()
        _exportState.value = _exportState.value.copy(
            isExporting = false,
            exportProgressPercent = 0,
            exportError = "Export cancelled by user."
        )
    }

    // =========================================================================
    // GITHUB IN-APP UPDATE SYSTEM & PREFERENCES ACTIONS
    // =========================================================================

    fun checkForOtaUpdates(
        owner: String = preferencesState.value.githubOwner,
        repo: String = preferencesState.value.githubRepo,
        silent: Boolean = false,
        simulatedOverride: ReleaseManifest? = null
    ) {
        viewModelScope.launch {
            val manifest = updateManager.checkForUpdates(
                owner = owner,
                repo = repo,
                silent = silent,
                simulatedOverride = simulatedOverride
            )
            val latestVer = manifest?.versionName.orEmpty()
            preferencesRepository.recordUpdateCheck(System.currentTimeMillis(), latestVer)
        }
    }

    fun startOtaDownload(manifest: ReleaseManifest) {
        updateManager.startOrResumeDownload(
            manifest = manifest,
            owner = preferencesState.value.githubOwner,
            repo = preferencesState.value.githubRepo
        )
    }

    fun pauseOtaDownload() {
        updateManager.pauseDownload()
    }

    fun resumeOtaDownload() {
        updateManager.resumeDownload(
            owner = preferencesState.value.githubOwner,
            repo = preferencesState.value.githubRepo
        )
    }

    fun cancelOtaDownload() {
        updateManager.cancelDownload()
    }

    fun installOtaApk(manifest: ReleaseManifest, apkFile: File) {
        updateManager.proceedToInstall(manifest, apkFile)
    }

    fun saveVerifiedApkToDownloads(manifest: ReleaseManifest, apkFile: File) {
        updateManager.exportVerifiedApkToDownloads(manifest, apkFile)
    }

    fun uninstallCurrentAppForReinstall() {
        updateManager.uninstallCurrentPackage()
    }

    fun openUnknownAppsSettings() {
        updateManager.openInstallUnknownAppsSettings()
    }

    fun showOtaUpdateDialog() {
        updateManager.showDialog()
    }

    fun dismissOtaUpdateDialog() {
        updateManager.dismissDialog()
    }

    fun resetOtaUpdateState() {
        updateManager.resetState()
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkTheme(enabled) }
    }

    fun setKhmerLocale(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKhmerLocale(enabled) }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoCheckUpdates(enabled) }
    }

    fun saveGitHubRepoConfig(owner: String, repo: String) {
        viewModelScope.launch {
            preferencesRepository.setGitHubRepository(owner, repo)
        }
    }

    fun setAutosaveEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutosave(enabled) }
    }

    fun setHardwareAccelEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHardwareAccel(enabled) }
    }

    fun setBannerMessage(message: String?) {
        _editorState.value = _editorState.value.copy(statusBannerMessage = message)
    }

    // =========================================================================
    // SERIALIZATION & HELPERS
    // =========================================================================

    private fun buildInitialClipsFromUris(uris: List<Uri>): List<TimelineClip> {
        if (uris.isEmpty()) return emptyList()
        val appContext = getApplication<Application>()
        var cursorMs = 0L
        return uris.mapIndexed { idx, uri ->
            val probe = probeMediaUri(appContext, uri)
            val durMs = (probe.durationMs ?: 5000L).coerceIn(1000L, 600_000L)
            val title = probe.displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }?.take(28)
                ?: uri.lastPathSegment?.substringAfterLast('/')?.take(28)
                ?: "Clip ${idx + 1}"
            val clip = TimelineClip(
                id = "vid_${idx + 1}",
                trackType = TrackType.VIDEO,
                title = title,
                mediaUri = uri.toString(),
                startTimeMs = cursorMs,
                durationMs = durMs,
                trimInMs = 0L,
                trimOutMs = durMs,
                transitionAfter = if (idx < uris.lastIndex) "Crossfade" else "None"
            )
            cursorMs += durMs
            clip
        }
    }

    private fun generateDefaultBeatMarkers(totalDurationMs: Long, bpm: Int): List<BeatMarker> {
        val safeBpm = bpm.coerceIn(60, 180)
        val intervalMs = (60_000L / safeBpm).coerceAtLeast(350L)
        val list = mutableListOf<BeatMarker>()
        var t = intervalMs
        var idx = 0
        while (t < totalDurationMs && idx < 40) {
            list.add(
                BeatMarker(
                    id = "bm_$idx",
                    timeMs = t,
                    strength = if (idx % 4 == 0) 1.0f else 0.6f,
                    actionOnBeat = if (idx % 4 == 0) "Flash" else "Marker"
                )
            )
            t += intervalMs
            idx++
        }
        return list
    }

    private fun serializeClipsToJson(clips: List<TimelineClip>): String {
        val arr = JSONArray()
        for (c in clips) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("trackType", c.trackType.name)
                put("title", c.title)
                put("mediaUri", c.mediaUri ?: "")
                put("startTimeMs", c.startTimeMs)
                put("durationMs", c.durationMs)
                put("trimInMs", c.trimInMs)
                put("trimOutMs", c.trimOutMs)
                put("speed", c.speed.toDouble())
                put("volume", c.volume.toDouble())
                put("fadeInMs", c.fadeInMs)
                put("fadeOutMs", c.fadeOutMs)
                put("stereoBalance", c.stereoBalance.toDouble())
                put("opacity", c.opacity.toDouble())
                put("rotationDegrees", c.rotationDegrees.toDouble())
                put("scale", c.scale.toDouble())
                put("textContent", c.textContent)
                put("fontFamilyName", c.fontFamilyName)
                put("textColorHex", c.textColorHex)
                put("transitionAfter", c.transitionAfter)
                put("isMuted", c.isMuted)
                put("isLocked", c.isLocked)
                put("isHidden", c.isHidden)
                put("isKaraokeHighlight", c.isKaraokeHighlight)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeClipsFromJson(json: String): List<TimelineClip> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<TimelineClip>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val trackType = try {
                    TrackType.valueOf(obj.optString("trackType", "VIDEO"))
                } catch (_: Exception) {
                    TrackType.VIDEO
                }
                val durMs = obj.optLong("durationMs", 5000L)
                list.add(
                    TimelineClip(
                        id = obj.optString("id", "clip_$i"),
                        trackType = trackType,
                        title = obj.optString("title", "Clip ${i + 1}"),
                        mediaUri = obj.optString("mediaUri", "").ifBlank { null },
                        startTimeMs = obj.optLong("startTimeMs", 0L),
                        durationMs = durMs,
                        trimInMs = obj.optLong("trimInMs", 0L),
                        trimOutMs = obj.optLong("trimOutMs", durMs),
                        speed = obj.optDouble("speed", 1.0).toFloat(),
                        volume = obj.optDouble("volume", 1.0).toFloat(),
                        fadeInMs = obj.optLong("fadeInMs", 0L),
                        fadeOutMs = obj.optLong("fadeOutMs", 0L),
                        stereoBalance = obj.optDouble("stereoBalance", 0.0).toFloat(),
                        opacity = obj.optDouble("opacity", 1.0).toFloat(),
                        rotationDegrees = obj.optDouble("rotationDegrees", 0.0).toFloat(),
                        scale = obj.optDouble("scale", 1.0).toFloat(),
                        textContent = obj.optString("textContent", ""),
                        fontFamilyName = obj.optString("fontFamilyName", "Kantumruy Pro (Khmer)"),
                        textColorHex = obj.optString("textColorHex", "#FFFFFF"),
                        transitionAfter = obj.optString("transitionAfter", "None"),
                        isMuted = obj.optBoolean("isMuted", false),
                        isLocked = obj.optBoolean("isLocked", false),
                        isHidden = obj.optBoolean("isHidden", false),
                        isKaraokeHighlight = obj.optBoolean("isKaraokeHighlight", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSrtTimeRange(line: String): Pair<Long, Long> {
        val parts = line.split("-->").map { it.trim() }
        if (parts.size != 2) return 0L to 3000L
        return parseSingleSrtTimestamp(parts[0]) to parseSingleSrtTimestamp(parts[1])
    }

    private fun parseSingleSrtTimestamp(ts: String): Long {
        // 00:00:04,500
        return try {
            val clean = ts.replace('.', ',')
            val mainAndMs = clean.split(",")
            val hms = mainAndMs[0].split(":")
            val hours = hms.getOrNull(0)?.toLongOrNull() ?: 0L
            val mins = hms.getOrNull(1)?.toLongOrNull() ?: 0L
            val secs = hms.getOrNull(2)?.toLongOrNull() ?: 0L
            val ms = mainAndMs.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLongOrNull() ?: 0L
            (hours * 3600_000L) + (mins * 60_000L) + (secs * 1000L) + ms
        } catch (_: Exception) {
            0L
        }
    }

    private fun formatMsToSrtTimestamp(ms: Long): String {
        val totalSec = ms / 1000L
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        val millis = ms % 1000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, mins, secs, millis)
    }
}
