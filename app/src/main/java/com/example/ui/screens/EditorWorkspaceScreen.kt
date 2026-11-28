package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FilterVintage
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.BluetoothAudio
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.media.AudioOutputRouteType
import com.example.media.AudioSessionService
import com.example.media.AudioSessionState
import com.example.media.StudioMultiTrackAudioEffect
import com.example.media.StudioVideoPlayerSurface
import com.example.media.isVideoMediaUri
import com.example.model.CanvasPoint
import com.example.model.DrawingStroke
import com.example.model.EditorBottomSheetType
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.EditorJakartaFontFamily
import com.example.ui.theme.EditorMonoFontFamily
import com.example.ui.theme.EditorSpaceFontFamily
import com.example.ui.theme.KhmerBattambangFontFamily
import com.example.ui.theme.KhmerKantumruyFontFamily
import com.example.ui.theme.KhmerKoulenFontFamily
import com.example.ui.theme.aurisClickable
import com.example.ui.theme.aurisPressScale
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.EditorWorkspaceState
import com.example.viewmodel.ExportCapabilityState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun EditorWorkspaceScreen(
    state: EditorWorkspaceState,
    exportState: ExportCapabilityState,
    isKhmer: Boolean,
    viewModel: AurisCutViewModel,
    onRequestAddMedia: (Boolean) -> Unit,
    onRequestReplaceMedia: () -> Unit,
    onRequestImportAudio: () -> Unit = {},
    onRequestVoicePermissionAndRecord: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing
    val audioSessionState by viewModel.audioSessionState.collectAsStateWithLifecycle()
    var showAudioRouteDialog by remember { mutableStateOf(false) }

    // Real multi-track audio playback routed through dedicated AudioSessionService
    StudioMultiTrackAudioEffect(
        state = state,
        audioSessionService = viewModel.audioSessionService,
        audioSessionState = audioSessionState,
        onRequestPause = { viewModel.pausePlayback() }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .testTag("editor_workspace_screen")
    ) {
        // 1. TOP BAR: Back button, Project title, Undo, Redo, Export
        EditorTopBar(
            projectTitle = state.projectTitle,
            canUndo = state.canUndo,
            canRedo = state.canRedo,
            onBack = { viewModel.closeEditorAndAutosave() },
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() },
            onOpenExport = { viewModel.openBottomSheet(EditorBottomSheetType.EXPORT) }
        )

        // Status Feedback Banner
        AnimatedVisibility(visible = !state.statusBannerMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.sm, vertical = 4.dp),
                color = colors.surface,
                shape = RoundedCornerShape(radius.chip),
                border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.sm, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.statusBannerMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Dismiss",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.amber,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .aurisClickable { viewModel.setBannerMessage(null) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 2. VIDEO PREVIEW VIEWPORT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.isFullscreenPreview) 1f else 0.42f)
                .background(colors.bg)
        ) {
            VideoPreviewCanvas(
                state = state,
                audioSessionService = viewModel.audioSessionService,
                audioSessionState = audioSessionState,
                onAddDrawingStroke = { points -> viewModel.addDrawingStroke(points) },
                onDisableDrawingMode = { viewModel.setDrawingMode(false) },
                onToggleVideoMute = { viewModel.togglePreviewAudioMute() },
                onOpenAudioRoutePicker = { showAudioRouteDialog = true },
                onFixMutedSystemVolume = { viewModel.ensureAudibleSystemMediaVolume() },
                onTogglePlay = { viewModel.togglePlayback() },
                onPlaybackError = { err -> viewModel.setBannerMessage(err) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Playback Transport Controls Bar
        PlaybackTransportBar(
            state = state,
            onTogglePlay = { viewModel.togglePlayback() },
            onStepBackward = { viewModel.stepFrame(forward = false) },
            onStepForward = { viewModel.stepFrame(forward = true) },
            onToggleSafeArea = {
                viewModel.updateCanvasConfig { it.copy(showSafeAreaGuides = !it.showSafeAreaGuides) }
            },
            onToggleBeforeAfter = {
                viewModel.setBeforeAfterComparison(!state.showBeforeAfterComparison)
            },
            onToggleFullscreen = { viewModel.toggleFullscreenPreview() }
        )

        if (!state.isFullscreenPreview) {
            // 3. INTERACTIVE MULTI-TRACK TIMELINE WORKSPACE
            TimelineTrackSystem(
                state = state,
                onSeek = { viewModel.seekPlayhead(it) },
                onSelectClip = { viewModel.selectClip(it) },
                onZoomChange = { viewModel.setTimelineZoom(it) },
                onToggleSnap = { viewModel.toggleSnapToGrid() },
                onAddMediaClick = { onRequestAddMedia(false) },
                onSelectTrackViewMode = { viewModel.setTrackViewMode(it) },
                onTrackHeaderClick = { viewModel.onTrackHeaderClicked(it) },
                onToggleTrackVisibility = { viewModel.toggleTrackVisibility(it) },
                onToggleTrackMute = { viewModel.toggleTrackMute(it) },
                onToggleTrackLock = { viewModel.toggleTrackLock(it) },
                onToggleTrackCollapse = { viewModel.toggleTrackCollapse(it) },
                onTrackHeightChange = { track, heightDp, persist ->
                    viewModel.setTrackHeightDp(track, heightDp, persist)
                },
                onResetTrackHeight = { viewModel.resetTrackHeight(it) },
                onSidebarWidthChange = { widthDp, persist ->
                    viewModel.setSidebarWidthDp(widthDp, persist)
                },
                onReorderTrackLines = { from, to, persist ->
                    viewModel.reorderTrackLines(from, to, persist)
                },
                onMoveTrackByOffset = { track, delta ->
                    viewModel.moveTrackByOffset(track, delta)
                },
                onMoveClipPosition = { clipId, rawStartMs, commitHistory ->
                    viewModel.moveClipPosition(clipId, rawStartMs, commitHistory)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.40f)
            )

            // 4. CONTEXTUAL CLIP ACTION BAR + PRIMARY TOOLBAR
            ContextualClipQuickBar(
                selectedClip = state.selectedClip,
                onSplit = { viewModel.splitSelectedClipAtPlayhead() },
                onSpeed = { viewModel.openBottomSheet(EditorBottomSheetType.SPEED) },
                onCrop = { viewModel.openBottomSheet(EditorBottomSheetType.EDIT) },
                onKeyframe = { viewModel.openBottomSheet(EditorBottomSheetType.ANIMATION) },
                onVolume = { viewModel.openBottomSheet(EditorBottomSheetType.AUDIO) },
                onReplace = onRequestReplaceMedia,
                onDelete = { viewModel.deleteSelectedClip(ripple = true) },
                onQuickAddMedia = { onRequestAddMedia(false) },
                onQuickAddAudio = onRequestImportAudio,
                onQuickAddText = { viewModel.openBottomSheet(EditorBottomSheetType.TEXT) },
                onQuickAddSubtitles = { viewModel.openBottomSheet(EditorBottomSheetType.CAPTIONS) }
            )

            PrimaryEditorToolbar(
                activeSheet = state.activeBottomSheet,
                isKhmer = isKhmer,
                onSelectToolSheet = { sheet -> viewModel.openBottomSheet(sheet) }
            )
        }
    }

    // 5. BOTTOM SHEET SYSTEM FOR ALL EDITING TOOLS
    if (state.activeBottomSheet != EditorBottomSheetType.NONE) {
        EditorToolBottomSheetHost(
            state = state,
            exportState = exportState,
            isKhmer = isKhmer,
            viewModel = viewModel,
            onRequestAddOverlayMedia = { onRequestAddMedia(true) },
            onRequestReplaceMedia = onRequestReplaceMedia,
            onRequestImportAudio = onRequestImportAudio,
            onRequestVoicePermissionAndRecord = onRequestVoicePermissionAndRecord,
            onDismiss = { viewModel.openBottomSheet(EditorBottomSheetType.NONE) }
        )
    }

    if (showAudioRouteDialog) {
        AudioOutputRoutingDialog(
            sessionState = audioSessionState,
            onSelectOutputDevice = { deviceId ->
                viewModel.selectAudioOutputDevice(deviceId)
                showAudioRouteDialog = false
            },
            onRaiseSystemVolume = {
                viewModel.ensureAudibleSystemMediaVolume()
            },
            onDismiss = { showAudioRouteDialog = false }
        )
    }
}

@Composable
private fun EditorTopBar(
    projectTitle: String,
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenExport: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = colors.text,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                    }
                    Column(modifier = Modifier.padding(end = 8.dp)) {
                        Text(
                            text = projectTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.text,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Autosaved • Studio Timeline",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.success,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onUndo,
                        enabled = canUndo,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("editor_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) colors.text else colors.muted.copy(alpha = 0.4f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onRedo,
                        enabled = canRedo,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("editor_redo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = "Redo",
                            tint = if (canRedo) colors.text else colors.muted.copy(alpha = 0.4f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    val exportInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onOpenExport,
                        interactionSource = exportInteraction,
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .padding(end = 4.dp)
                            .aurisPressScale(exportInteraction)
                            .testTag("editor_export_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Export",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.divider)
        }
    }
}

@Composable
private fun VideoPreviewCanvas(
    state: EditorWorkspaceState,
    audioSessionService: AudioSessionService,
    audioSessionState: AudioSessionState,
    onAddDrawingStroke: (List<CanvasPoint>) -> Unit = {},
    onDisableDrawingMode: () -> Unit = {},
    onToggleVideoMute: () -> Unit = {},
    onOpenAudioRoutePicker: () -> Unit = {},
    onFixMutedSystemVolume: () -> Unit = {},
    onTogglePlay: () -> Unit = {},
    onPlaybackError: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val context = LocalContext.current

    val activeVideoClip = if (state.isTrackVisible(TrackType.VIDEO)) {
        val visibleVideos = state.clips.filter { it.trackType == TrackType.VIDEO && !it.isHidden }
        visibleVideos.firstOrNull { state.currentPlayheadMs in it.startTimeMs until it.endTimeMs }
            ?: visibleVideos.firstOrNull { state.currentPlayheadMs == it.endTimeMs }
            ?: visibleVideos.firstOrNull()
    } else {
        null
    }

    val activeTextClips = state.clips.filter {
        ((it.trackType == TrackType.TEXT && state.isTrackVisible(TrackType.TEXT)) ||
            (it.trackType == TrackType.SUBTITLE && state.isTrackVisible(TrackType.SUBTITLE))) &&
            !it.isHidden &&
            state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
    }

    val activeOverlayClip = if (state.isTrackVisible(TrackType.OVERLAY)) {
        state.clips.firstOrNull {
            it.trackType == TrackType.OVERLAY &&
                !it.isHidden &&
                state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
        }
    } else {
        null
    }

    val activeEffectClips = if (state.isTrackVisible(TrackType.EFFECT)) {
        state.clips.filter {
            it.trackType == TrackType.EFFECT &&
                !it.isHidden &&
                state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
        }
    } else {
        emptyList()
    }

    val aspectFloat = when (state.canvasConfig.aspectRatio) {
        "16:9" -> 16f / 9f
        "1:1" -> 1f
        "4:3" -> 4f / 3f
        "3:4" -> 3f / 4f
        "2:1" -> 2f
        "21:9" -> 21f / 9f
        else -> 9f / 16f
    }

    val colorFilter = if (state.showBeforeAfterComparison) {
        null
    } else {
        buildLiveColorFilter(state)
    }

    val livePoints = remember { mutableStateListOf<CanvasPoint>() }

    Box(
        modifier = modifier.padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        val solidColor = parseHexColorSafe(state.canvasConfig.backgroundColorHex, colors.bg)
        val viewportModifier = Modifier
            .fillMaxHeight()
            .aspectRatio(aspectFloat, matchHeightConstraintsFirst = true)
            .clip(RoundedCornerShape(16.dp))
            .background(
                when (state.canvasConfig.backgroundType) {
                    "Gradient" -> Brush.linearGradient(
                        listOf(Color(0xFF1F1D2B), Color(0xFF2B2214), Color(0xFF141414))
                    )
                    "Solid" -> Brush.verticalGradient(listOf(solidColor, solidColor))
                    else -> Brush.verticalGradient(listOf(colors.surface, colors.bg))
                }
            )
            .border(
                width = if (state.isDrawingMode) 2.dp else 1.dp,
                color = if (state.isDrawingMode) colors.amber else colors.divider,
                shape = RoundedCornerShape(16.dp)
            )
            .let { base ->
                if (state.isDrawingMode) {
                    base.pointerInput(
                        state.isDrawingMode,
                        state.activeDrawTool,
                        state.activeDrawColorHex,
                        state.activeDrawStrokeWidth
                    ) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                livePoints.clear()
                                livePoints.add(
                                    CanvasPoint(
                                        x = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        y = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    )
                                )
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                livePoints.add(
                                    CanvasPoint(
                                        x = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                        y = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    )
                                )
                            },
                            onDragEnd = {
                                if (livePoints.size >= 2) {
                                    onAddDrawingStroke(livePoints.toList())
                                }
                                livePoints.clear()
                            },
                            onDragCancel = {
                                livePoints.clear()
                            }
                        )
                    }
                } else {
                    base.aurisClickable(onClick = onTogglePlay)
                }
            }

        Box(
            modifier = viewportModifier,
            contentAlignment = Alignment.Center
        ) {
            val motionZoom = when (activeVideoClip?.photoMotionPreset) {
                "Zoom In", "Ken Burns Subtle" -> 1.08f
                "Zoom Out" -> 0.94f
                else -> 1f
            }
            val clipScale = (activeVideoClip?.scale ?: 1f) * motionZoom
            val clipRot = activeVideoClip?.rotationDegrees ?: 0f
            val flipX = if (activeVideoClip?.flipHorizontal == true) -1f else 1f
            val flipY = if (activeVideoClip?.flipVertical == true) -1f else 1f
            val clipAlpha = activeVideoClip?.opacity ?: 1f
            val clipTransX = (activeVideoClip?.posX ?: 0f) * 80f
            val clipTransY = (activeVideoClip?.posY ?: 0f) * 80f
            val clipPerspTilt = activeVideoClip?.perspectiveTilt ?: 0f

            val imageModifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = clipScale * flipX,
                    scaleY = clipScale * flipY,
                    rotationZ = clipRot,
                    rotationX = clipPerspTilt,
                    translationX = clipTransX,
                    translationY = clipTransY,
                    alpha = clipAlpha
                )

            val resolvedScale = when (state.canvasConfig.scaleMode) {
                "Fill" -> ContentScale.Crop
                "Stretch" -> ContentScale.FillBounds
                else -> ContentScale.Fit
            }

            if (activeVideoClip != null && !activeVideoClip.mediaUri.isNullOrBlank()) {
                val isVideoSource = remember(activeVideoClip.mediaUri) {
                    isVideoMediaUri(context, activeVideoClip.mediaUri)
                }
                if (isVideoSource) {
                    StudioVideoPlayerSurface(
                        clip = activeVideoClip,
                        isPlaying = state.isPlaying,
                        playheadMs = state.currentPlayheadMs,
                        isTrackMuted = state.isTrackMuted(TrackType.VIDEO),
                        scaleMode = state.canvasConfig.scaleMode,
                        audioSessionService = audioSessionService,
                        sessionDuckingMultiplier = audioSessionState.duckingGainMultiplier,
                        modifier = imageModifier,
                        onPlaybackError = onPlaybackError
                    )
                } else {
                    AsyncImage(
                        model = activeVideoClip.mediaUri,
                        contentDescription = activeVideoClip.title,
                        modifier = imageModifier,
                        contentScale = resolvedScale,
                        colorFilter = colorFilter
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = colors.amberSoft,
                        shape = CircleShape,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = "Empty Video Viewport",
                                tint = colors.amber,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (!state.isTrackVisible(TrackType.VIDEO)) {
                            "Video Track Hidden"
                        } else {
                            "No Media on Video Track"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (!state.isTrackVisible(TrackType.VIDEO)) {
                            "Unhide VIDEO track in sidebar to preview"
                        } else {
                            "Tap + in timeline to import video or photos"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (activeOverlayClip != null) {
                val overlayShape = if (activeOverlayClip.maskShape == "Circle" || activeOverlayClip.maskShape == "Oval") {
                    CircleShape
                } else {
                    RoundedCornerShape(12.dp)
                }
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .offset(x = (activeOverlayClip.posX * 40).dp, y = (activeOverlayClip.posY * 40).dp)
                        .graphicsLayer(
                            scaleX = activeOverlayClip.scale.coerceAtLeast(0.3f),
                            scaleY = activeOverlayClip.scale.coerceAtLeast(0.3f),
                            rotationZ = activeOverlayClip.rotationDegrees,
                            alpha = activeOverlayClip.opacity
                        )
                        .clip(overlayShape)
                        .background(colors.surface2)
                        .border(1.5.dp, colors.amber, overlayShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!activeOverlayClip.mediaUri.isNullOrBlank()) {
                        val overlayIsVideo = remember(activeOverlayClip.mediaUri) {
                            isVideoMediaUri(context, activeOverlayClip.mediaUri)
                        }
                        if (overlayIsVideo) {
                            StudioVideoPlayerSurface(
                                clip = activeOverlayClip,
                                isPlaying = state.isPlaying,
                                playheadMs = state.currentPlayheadMs,
                                isTrackMuted = state.isTrackMuted(TrackType.OVERLAY),
                                scaleMode = "Fill",
                                audioSessionService = audioSessionService,
                                sessionDuckingMultiplier = audioSessionState.duckingGainMultiplier,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = activeOverlayClip.mediaUri,
                                contentDescription = activeOverlayClip.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Layers,
                                contentDescription = activeOverlayClip.title,
                                tint = colors.amber,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = activeOverlayClip.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.text,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (activeEffectClips.isNotEmpty() || state.colorAdjust.vignette > 0.05f || state.colorAdjust.grain > 0.05f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (state.colorAdjust.vignette > 0.05f) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = (state.colorAdjust.vignette * 0.75f).coerceIn(0f, 0.85f))
                                ),
                                center = center,
                                radius = size.minDimension * 0.75f
                            )
                        )
                    }
                    if (activeEffectClips.any { it.title.contains("Scanlines", true) || it.title.contains("VHS", true) }) {
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = colors.amber.copy(alpha = 0.14f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.5f
                            )
                            y += 8f
                        }
                    }
                }
            }

            // Freehand Drawing Strokes & Geometric Shapes Overlay
            if (state.drawingStrokes.isNotEmpty() || livePoints.size >= 2) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    state.drawingStrokes.forEach { stroke ->
                        drawCanvasStroke(stroke)
                    }
                    if (livePoints.size >= 2) {
                        drawCanvasStroke(
                            DrawingStroke(
                                id = "live",
                                toolType = state.activeDrawTool,
                                colorHex = state.activeDrawColorHex,
                                strokeWidthDp = state.activeDrawStrokeWidth,
                                points = livePoints
                            )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (textClip in activeTextClips) {
                    val fontFamily = when {
                        textClip.fontFamilyName.contains("Koulen", true) -> KhmerKoulenFontFamily
                        textClip.fontFamilyName.contains("Battambang", true) -> KhmerBattambangFontFamily
                        textClip.fontFamilyName.contains("Space", true) -> EditorSpaceFontFamily
                        textClip.fontFamilyName.contains("Mono", true) -> EditorMonoFontFamily
                        textClip.fontFamilyName.contains("Jakarta", true) -> EditorJakartaFontFamily
                        else -> KhmerKantumruyFontFamily
                    }
                    val textColor = parseHexColorSafe(textClip.textColorHex, Color.White)
                        .copy(alpha = textClip.textOpacity.coerceIn(0.15f, 1f))
                    val textAlign = when (textClip.textAlignment) {
                        "Start" -> TextAlign.Start
                        "End" -> TextAlign.End
                        else -> TextAlign.Center
                    }
                    val speakerPrefix = textClip.speakerLabel.takeIf { it.isNotBlank() }?.let { "$it: " }.orEmpty()
                    val displayText = speakerPrefix + textClip.textContent.ifBlank { textClip.title }
                    Surface(
                        color = if (textClip.isKaraokeHighlight) Color(0xCC141414) else Color(0x88141414),
                        shape = RoundedCornerShape(10.dp),
                        border = when {
                            textClip.isKaraokeHighlight -> BorderStroke(1.dp, colors.amber.copy(alpha = 0.7f))
                            textClip.glowIntensity > 0.2f -> BorderStroke(1.dp, textColor.copy(alpha = 0.55f))
                            else -> null
                        }
                    ) {
                        Text(
                            text = displayText,
                            fontFamily = fontFamily,
                            fontSize = textClip.fontSizeSp.coerceIn(14f, 34f).sp,
                            letterSpacing = textClip.letterSpacingSp.sp,
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = textAlign,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (state.canvasConfig.showSafeAreaGuides) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val thirdW = size.width / 3f
                    val thirdH = size.height / 3f
                    val guideColor = colors.text.copy(alpha = 0.35f)
                    drawLine(guideColor, Offset(thirdW, 0f), Offset(thirdW, size.height), 1.dp.toPx())
                    drawLine(guideColor, Offset(thirdW * 2, 0f), Offset(thirdW * 2, size.height), 1.dp.toPx())
                    drawLine(guideColor, Offset(0f, thirdH), Offset(size.width, thirdH), 1.dp.toPx())
                    drawLine(guideColor, Offset(0f, thirdH * 2), Offset(size.width, thirdH * 2), 1.dp.toPx())
                    drawRect(
                        color = colors.amber.copy(alpha = 0.65f),
                        topLeft = Offset(size.width * 0.08f, size.height * 0.10f),
                        size = Size(size.width * 0.84f, size.height * 0.76f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        // Top-Left HUD Badge
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = colors.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Text(
                    text = "${state.canvasConfig.aspectRatio} • ${state.canvasConfig.scaleMode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.text,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            val videoTrackMuted = state.isTrackMuted(TrackType.VIDEO)
            val activeClipMuted = activeVideoClip?.isMuted == true || (activeVideoClip?.volume ?: 1f) <= 0.01f
            val soundMuted = videoTrackMuted || activeClipMuted
            Surface(
                color = if (soundMuted) colors.danger.copy(alpha = 0.22f) else colors.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (soundMuted) colors.danger.copy(alpha = 0.6f) else colors.divider
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .aurisClickable(onClick = onToggleVideoMute)
                    .testTag("preview_audio_mute_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (soundMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                        contentDescription = if (soundMuted) "Sound Muted" else "Sound On",
                        tint = if (soundMuted) colors.danger else colors.success,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (soundMuted) "Muted" else "Sound On",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (soundMuted) colors.danger else colors.text
                    )
                }
            }
            val routeIcon = when (audioSessionState.activeRoute.routeType) {
                AudioOutputRouteType.BLUETOOTH -> Icons.Outlined.BluetoothAudio
                AudioOutputRouteType.WIRED_HEADSET -> Icons.Outlined.Headphones
                AudioOutputRouteType.USB_AUDIO -> Icons.Outlined.Usb
                else -> Icons.Outlined.Speaker
            }
            val sysMuted = audioSessionState.isSystemMediaMuted
            Surface(
                color = if (sysMuted) colors.amberSoft else colors.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (sysMuted) colors.amber else colors.divider
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .aurisClickable(
                        onClick = if (sysMuted) onFixMutedSystemVolume else onOpenAudioRoutePicker
                    )
                    .testTag("preview_audio_route_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = routeIcon,
                        contentDescription = "Audio output route",
                        tint = if (sysMuted) colors.amber else colors.text,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (sysMuted) {
                            "Phone Vol 0%"
                        } else {
                            audioSessionState.activeRoute.routeType.defaultLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sysMuted) colors.amber else colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (state.activeFilterPreset != "None") {
                Surface(
                    color = colors.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = if (state.showBeforeAfterComparison) "BEFORE" else "LUT: ${state.activeFilterPreset}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (state.isDrawingMode) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .aurisClickable(onClick = onDisableDrawingMode)
                    .testTag("preview_draw_done_button"),
                color = colors.amber,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${state.activeDrawTool} • Done",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onAmber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawCanvasStroke(stroke: DrawingStroke) {
    if (stroke.points.isEmpty()) return
    val color = parseHexColorSafe(stroke.colorHex, Color(0xFFFFB020))
    val widthPx = stroke.strokeWidthDp.dp.toPx()

    when (stroke.toolType) {
        "Rectangle" -> {
            val p1 = stroke.points.first()
            val p2 = stroke.points.last()
            val left = min(p1.x, p2.x) * size.width
            val top = min(p1.y, p2.y) * size.height
            val w = kotlin.math.abs(p2.x - p1.x) * size.width
            val h = kotlin.math.abs(p2.y - p1.y) * size.height
            drawRect(color = color, topLeft = Offset(left, top), size = Size(w, h), style = Stroke(width = widthPx))
        }
        "Circle" -> {
            val p1 = stroke.points.first()
            val p2 = stroke.points.last()
            val left = min(p1.x, p2.x) * size.width
            val top = min(p1.y, p2.y) * size.height
            val w = kotlin.math.abs(p2.x - p1.x) * size.width
            val h = kotlin.math.abs(p2.y - p1.y) * size.height
            drawOval(color = color, topLeft = Offset(left, top), size = Size(w, h), style = Stroke(width = widthPx))
        }
        "Line" -> {
            val p1 = stroke.points.first()
            val p2 = stroke.points.last()
            drawLine(
                color = color,
                start = Offset(p1.x * size.width, p1.y * size.height),
                end = Offset(p2.x * size.width, p2.y * size.height),
                strokeWidth = widthPx,
                cap = StrokeCap.Round
            )
        }
        "Arrow" -> {
            val p1 = stroke.points.first()
            val p2 = stroke.points.last()
            val start = Offset(p1.x * size.width, p1.y * size.height)
            val end = Offset(p2.x * size.width, p2.y * size.height)
            drawLine(color = color, start = start, end = end, strokeWidth = widthPx, cap = StrokeCap.Round)
            val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
            val headLen = (widthPx * 3.5f).coerceAtLeast(18f)
            val a1 = angle - Math.toRadians(32.0)
            val a2 = angle + Math.toRadians(32.0)
            drawLine(
                color = color,
                start = end,
                end = Offset(end.x - (headLen * cos(a1)).toFloat(), end.y - (headLen * sin(a1)).toFloat()),
                strokeWidth = widthPx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = end,
                end = Offset(end.x - (headLen * cos(a2)).toFloat(), end.y - (headLen * sin(a2)).toFloat()),
                strokeWidth = widthPx,
                cap = StrokeCap.Round
            )
        }
        "Star" -> {
            val p1 = stroke.points.first()
            val p2 = stroke.points.last()
            val cx = ((p1.x + p2.x) * 0.5f) * size.width
            val cy = ((p1.y + p2.y) * 0.5f) * size.height
            val outerR = (kotlin.math.abs(p2.x - p1.x) * size.width * 0.5f).coerceAtLeast(28f)
            val innerR = outerR * 0.44f
            val path = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outerR else innerR
                val theta = (i * PI / 5.0) - PI / 2.0
                val x = cx + (r * cos(theta)).toFloat()
                val y = cy + (r * sin(theta)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = color, style = Stroke(width = widthPx, join = StrokeJoin.Round))
        }
        else -> {
            if (stroke.points.size >= 2) {
                val path = Path().apply {
                    val first = stroke.points.first()
                    moveTo(first.x * size.width, first.y * size.height)
                    for (i in 1 until stroke.points.size) {
                        val pt = stroke.points[i]
                        lineTo(pt.x * size.width, pt.y * size.height)
                    }
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
private fun PlaybackTransportBar(
    state: EditorWorkspaceState,
    onTogglePlay: () -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onToggleSafeArea: () -> Unit,
    onToggleBeforeAfter: () -> Unit,
    onToggleFullscreen: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing

    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = colors.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Precision Timecode Readout (MM:SS.FF)
                Text(
                    text = "${formatTimecodeMs(state.currentPlayheadMs)} / ${formatTimecodeMs(state.totalDurationMs)}",
                    fontFamily = EditorMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.amber
                )

                // Center Play / Pause & Frame Stepping
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onStepBackward,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("editor_step_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SkipPrevious,
                            contentDescription = "Previous Frame",
                            tint = colors.text,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.amber)
                            .aurisClickable(onClick = onTogglePlay)
                            .testTag("editor_play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = colors.onAmber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                    }
                    IconButton(
                        onClick = onStepForward,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("editor_step_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SkipNext,
                            contentDescription = "Next Frame",
                            tint = colors.text,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Right Viewport Utilities
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleSafeArea,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("toggle_safe_area_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridOn,
                            contentDescription = "Safe Area Guides",
                            tint = if (state.canvasConfig.showSafeAreaGuides) colors.amber else colors.muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBeforeAfter,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("toggle_before_after_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Compare,
                            contentDescription = "Before / After Filter Compare",
                            tint = if (state.showBeforeAfterComparison) colors.amber else colors.muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("toggle_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (state.isFullscreenPreview) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                            contentDescription = "Fullscreen Preview",
                            tint = colors.text,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextualClipQuickBar(
    selectedClip: TimelineClip?,
    onSplit: () -> Unit,
    onSpeed: () -> Unit,
    onCrop: () -> Unit,
    onKeyframe: () -> Unit,
    onVolume: () -> Unit,
    onReplace: () -> Unit,
    onDelete: () -> Unit,
    onQuickAddMedia: () -> Unit,
    onQuickAddAudio: () -> Unit,
    onQuickAddText: () -> Unit,
    onQuickAddSubtitles: () -> Unit
) {
    val colors = AurisTheme.colors

    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = colors.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedClip == null) {
                    ContextActionChip("Add Media", Icons.Outlined.Add, "ctx_quick_add_media", onQuickAddMedia)
                    ContextActionChip("Audio File", Icons.Outlined.MusicNote, "ctx_quick_add_audio", onQuickAddAudio)
                    ContextActionChip("Text", Icons.Outlined.TextFields, "ctx_quick_add_text", onQuickAddText)
                    ContextActionChip("Captions", Icons.Outlined.ClosedCaption, "ctx_quick_add_subs", onQuickAddSubtitles)
                } else {
                    val accent = trackColorFor(selectedClip.trackType)
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = selectedClip.title.take(18),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    ContextActionChip("Split", Icons.Outlined.ContentCut, "ctx_split_btn", onSplit)
                    ContextActionChip("Speed (${selectedClip.speed}x)", Icons.Outlined.Speed, "ctx_speed_btn", onSpeed)
                    ContextActionChip("Crop", Icons.Outlined.Crop, "ctx_crop_btn", onCrop)
                    ContextActionChip("Keyframe", Icons.Outlined.Animation, "ctx_keyframe_btn", onKeyframe)
                    ContextActionChip("Volume", Icons.Outlined.VolumeUp, "ctx_volume_btn", onVolume)
                    ContextActionChip("Replace", Icons.Outlined.SwapHoriz, "ctx_replace_btn", onReplace)
                    ContextActionChip("Delete", Icons.Outlined.DeleteOutline, "ctx_delete_btn", onDelete, isDanger = true)
                }
            }
        }
    }
}

@Composable
private fun ContextActionChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    isDanger: Boolean = false
) {
    val colors = AurisTheme.colors
    Surface(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(12.dp))
            .aurisClickable(onClick = onClick)
            .testTag(testTag),
        color = if (isDanger) colors.dangerSoft else colors.surface2,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isDanger) colors.danger.copy(alpha = 0.35f) else colors.divider)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDanger) colors.danger else colors.text,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isDanger) colors.danger else colors.text
            )
        }
    }
}

private data class PrimaryToolItem(
    val sheet: EditorBottomSheetType,
    val labelEn: String,
    val labelKm: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun PrimaryEditorToolbar(
    activeSheet: EditorBottomSheetType,
    isKhmer: Boolean,
    onSelectToolSheet: (EditorBottomSheetType) -> Unit
) {
    val colors = AurisTheme.colors
    val tools = listOf(
        PrimaryToolItem(EditorBottomSheetType.EDIT, "Edit", "កែសម្រួល", Icons.Outlined.ContentCut, "tool_edit"),
        PrimaryToolItem(EditorBottomSheetType.AUDIO, "Audio", "សំឡេង", Icons.Outlined.MusicNote, "tool_audio"),
        PrimaryToolItem(EditorBottomSheetType.TEXT, "Text", "អក្សរខ្មែរ", Icons.Outlined.TextFields, "tool_text"),
        PrimaryToolItem(EditorBottomSheetType.CAPTIONS, "Captions", "ចំណងជើងរង", Icons.Outlined.ClosedCaption, "tool_captions"),
        PrimaryToolItem(EditorBottomSheetType.OVERLAY, "Overlay", "ផ្ទាំងលើ", Icons.Outlined.Layers, "tool_overlay"),
        PrimaryToolItem(EditorBottomSheetType.EFFECTS, "Effects", "បែបផែន", Icons.Outlined.AutoFixHigh, "tool_effects"),
        PrimaryToolItem(EditorBottomSheetType.FILTERS, "Filters", "តម្រងពណ៌", Icons.Outlined.FilterVintage, "tool_filters"),
        PrimaryToolItem(EditorBottomSheetType.TRANSITION, "Transition", "ចលនាប្តូរ", Icons.Outlined.SwapHoriz, "tool_transition"),
        PrimaryToolItem(EditorBottomSheetType.ANIMATION, "Keyframe", "ចលនា", Icons.Outlined.Animation, "tool_animation"),
        PrimaryToolItem(EditorBottomSheetType.SPEED, "Speed", "ល្បឿន", Icons.Outlined.Speed, "tool_speed"),
        PrimaryToolItem(EditorBottomSheetType.CANVAS, "Canvas", "ទំហំផ្ទាំង", Icons.Outlined.AspectRatio, "tool_canvas"),
        PrimaryToolItem(EditorBottomSheetType.ADJUST, "Adjust", "កែពណ៌", Icons.Outlined.Tune, "tool_adjust"),
        PrimaryToolItem(EditorBottomSheetType.STICKERS, "Shapes/Draw", "រូបរាង", Icons.Outlined.EmojiEmotions, "tool_stickers"),
        PrimaryToolItem(EditorBottomSheetType.TRACKING, "Tracking", "តាមដាន", Icons.Outlined.CenterFocusStrong, "tool_tracking"),
        PrimaryToolItem(EditorBottomSheetType.AI_TOOLS, "AI Tools", "ឧបករណ៍ AI", Icons.Outlined.AutoAwesome, "tool_ai")
    )

    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = colors.divider)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(tools, key = { it.tag }) { item ->
                    val selected = activeSheet == item.sheet
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) colors.amberSoft else Color.Transparent)
                            .aurisClickable { onSelectToolSheet(item.sheet) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.labelEn,
                            tint = if (selected) colors.amber else colors.text,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (isKhmer) item.labelKm else item.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.amber else colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimecodeMs(ms: Long): String {
    val totalSec = ms / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val frames = ((ms % 1000L) * 30L) / 1000L
    return String.format(Locale.US, "%02d:%02d.%02d", mins, secs, frames)
}

private fun parseHexColorSafe(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

private fun buildLiveColorFilter(state: EditorWorkspaceState): ColorFilter? {
    val adj = state.colorAdjust
    val preset = state.activeFilterPreset
    val intensity = state.filterIntensity

    var sat = (1f + adj.saturation + adj.vibrance * 0.5f).coerceIn(0f, 2.5f)
    var contrast = (1f + adj.contrast * 0.6f).coerceIn(0.4f, 2.2f)
    var brightnessOffset = (adj.brightness + adj.exposure * 0.7f) * 60f

    when (preset) {
        "Black & White" -> sat = 1f - intensity
        "Cinematic", "Urban", "Moody" -> {
            contrast *= (1f + 0.22f * intensity)
            sat *= (1f - 0.12f * intensity)
        }
        "Warm", "Vintage" -> {
            sat *= (1f + 0.15f * intensity)
            brightnessOffset += 10f * intensity
        }
        "Cool", "Night" -> {
            sat *= (1f - 0.1f * intensity)
            brightnessOffset -= 8f * intensity
        }
    }

    if (preset == "None" && sat == 1f && contrast == 1f && brightnessOffset == 0f && adj.temperature == 0f) {
        return null
    }

    val matrix = ColorMatrix().apply {
        setToSaturation(sat)
    }
    val warmShift = adj.temperature * 25f
    val tintShift = adj.tint * 20f
    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, brightnessOffset + warmShift,
            0f, contrast, 0f, 0f, brightnessOffset + tintShift,
            0f, 0f, contrast, 0f, brightnessOffset - warmShift,
            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.timesAssign(contrastMatrix)
    return ColorFilter.colorMatrix(matrix)
}

@Composable
private fun AudioOutputRoutingDialog(
    sessionState: AudioSessionState,
    onSelectOutputDevice: (Int?) -> Unit,
    onRaiseSystemVolume: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.text,
        textContentColor = colors.text,
        shape = RoundedCornerShape(radius.sheet),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Audio Output & Routing",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Media volume: ${sessionState.mediaVolumePercent}% • Active: ${sessionState.activeRoute.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (sessionState.isSystemMediaMuted) {
                    Button(
                        onClick = onRaiseSystemVolume,
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("audio_route_unmute_device_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Turn Up Phone Media Volume", fontWeight = FontWeight.Bold)
                    }
                }

                // Automatic system best-route option
                val autoSelected = sessionState.preferredOutputDeviceId == null
                Surface(
                    color = if (autoSelected) colors.amberSoft else colors.surface2,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (autoSelected) colors.amber else colors.divider
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .aurisClickable { onSelectOutputDevice(null) }
                        .testTag("audio_route_option_auto")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Automatic (Best Route)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.text
                            )
                            Text(
                                text = "Follows Bluetooth, Headphones, USB, or Speaker",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted
                            )
                        }
                        if (autoSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = colors.amber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                sessionState.availableOutputs.forEach { device ->
                    val isSelected = sessionState.preferredOutputDeviceId == device.id
                    val icon = when (device.routeType) {
                        AudioOutputRouteType.BLUETOOTH -> Icons.Outlined.BluetoothAudio
                        AudioOutputRouteType.WIRED_HEADSET -> Icons.Outlined.Headphones
                        AudioOutputRouteType.USB_AUDIO -> Icons.Outlined.Usb
                        else -> Icons.Outlined.Speaker
                    }
                    Surface(
                        color = if (isSelected) colors.amberSoft else colors.surface2,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.amber else colors.divider
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .aurisClickable { onSelectOutputDevice(device.id) }
                            .testTag("audio_route_option_${device.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) colors.amber else colors.text,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = device.routeType.defaultLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = colors.amber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("audio_route_dialog_close")
            ) {
                Text("Done", color = colors.amber, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

