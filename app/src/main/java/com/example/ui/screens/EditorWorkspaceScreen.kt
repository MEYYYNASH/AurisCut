package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BluetoothAudio
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.FilterVintage
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.viewmodel.executeStudioTool
import kotlinx.coroutines.delay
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
    val audioSessionState by viewModel.audioSessionState.collectAsStateWithLifecycle()
    var showAudioRouteDialog by remember { mutableStateOf(false) }
    var showAll200ToolsSheet by remember { mutableStateOf(false) }

    // Auto-dismiss floating status pill after 2.2s so layout never jumps
    LaunchedEffect(state.statusBannerMessage) {
        if (!state.statusBannerMessage.isNullOrBlank()) {
            delay(2200L)
            viewModel.setBannerMessage(null)
        }
    }

    // Real multi-track audio playback routed through dedicated AudioSessionService
    StudioMultiTrackAudioEffect(
        state = state,
        audioSessionService = viewModel.audioSessionService,
        audioSessionState = audioSessionState,
        onRequestPause = { viewModel.pausePlayback() }
    )

    val activeVideoClip = if (state.isTrackVisible(TrackType.VIDEO)) {
        val visibleVideos = state.clips.filter { it.trackType == TrackType.VIDEO && !it.isHidden }
        visibleVideos.firstOrNull { state.currentPlayheadMs in it.startTimeMs until it.endTimeMs }
            ?: visibleVideos.firstOrNull { state.currentPlayheadMs == it.endTimeMs }
            ?: visibleVideos.firstOrNull()
    } else {
        null
    }
    val isPreviewSoundMuted = state.isTrackMuted(TrackType.VIDEO) ||
        activeVideoClip?.isMuted == true ||
        (activeVideoClip?.volume ?: 1f) <= 0.01f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .testTag("editor_workspace_screen")
    ) {
        // 1. MINIMAL TOP BAR: Back circle | Title | Ratio | More (...) | Export Pill
        EditorMinimalTopBar(
            projectTitle = state.projectTitle,
            aspectRatio = state.canvasConfig.aspectRatio,
            isKhmer = isKhmer,
            showSafeAreaGuides = state.canvasConfig.showSafeAreaGuides,
            showBeforeAfter = state.showBeforeAfterComparison,
            snapEnabled = state.snapToClipAndMarker,
            activeAudioRouteName = audioSessionState.activeRoute.routeType.defaultLabel,
            onBack = { viewModel.closeEditorAndAutosave() },
            onRatioClick = { viewModel.openBottomSheet(EditorBottomSheetType.CANVAS) },
            onOpenAudioRoute = { showAudioRouteDialog = true },
            onToggleSafeArea = {
                viewModel.updateCanvasConfig { it.copy(showSafeAreaGuides = !it.showSafeAreaGuides) }
            },
            onToggleBeforeAfter = {
                viewModel.setBeforeAfterComparison(!state.showBeforeAfterComparison)
            },
            onToggleSnap = { viewModel.toggleSnapToGrid() },
            onStepBackward = { viewModel.stepFrame(forward = false) },
            onStepForward = { viewModel.stepFrame(forward = true) },
            onOpenExport = { viewModel.openBottomSheet(EditorBottomSheetType.EXPORT) }
        )

        // 2. CLEAN LARGE VIDEO PREVIEW (~50% height) WITH FLOATING FROSTED TOAST PILL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.isFullscreenPreview) 1f else 0.49f)
                .background(colors.bg)
        ) {
            VideoPreviewCanvas(
                state = state,
                activeVideoClip = activeVideoClip,
                audioSessionService = viewModel.audioSessionService,
                audioSessionState = audioSessionState,
                isKhmer = isKhmer,
                onAddDrawingStroke = { points -> viewModel.addDrawingStroke(points) },
                onDisableDrawingMode = { viewModel.setDrawingMode(false) },
                onFixMutedSystemVolume = { viewModel.ensureAudibleSystemMediaVolume() },
                onTogglePlay = { viewModel.togglePlayback() },
                onDismissStatus = { viewModel.setBannerMessage(null) },
                onPlaybackError = { err -> viewModel.setBannerMessage(err) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // 3. SINGLE SLEEK TRANSPORT PILL DOCK (Fullscreen + Mute | Play/Pause | Undo + Redo)
        CompactTransportPillDock(
            isPlaying = state.isPlaying,
            isFullscreen = state.isFullscreenPreview,
            isMuted = isPreviewSoundMuted,
            canUndo = state.canUndo,
            canRedo = state.canRedo,
            onToggleFullscreen = { viewModel.toggleFullscreenPreview() },
            onToggleMute = { viewModel.togglePreviewAudioMute() },
            onTogglePlay = { viewModel.togglePlayback() },
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() }
        )

        if (!state.isFullscreenPreview) {
            Spacer(modifier = Modifier.height(6.dp))

            // 4. CLEAN BORDERLESS TIMELINE (~36% height)
            TimelineTrackSystem(
                state = state,
                isKhmer = isKhmer,
                onSeek = { viewModel.seekPlayhead(it) },
                onSelectClip = { viewModel.selectClip(it) },
                onZoomChange = { viewModel.setTimelineZoom(it) },
                onToggleSnap = { viewModel.toggleSnapToGrid() },
                onAddMediaClick = { onRequestAddMedia(false) },
                onAddAudioClick = { viewModel.openBottomSheet(EditorBottomSheetType.AUDIO) },
                onSelectTrackViewMode = { viewModel.setTrackViewMode(it) },
                onMoveClipPosition = { clipId, rawStartMs, commitHistory ->
                    viewModel.moveClipPosition(clipId, rawStartMs, commitHistory)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.36f)
            )

            // 5. ONE SINGLE CONTEXT-AWARE BOTTOM BAR (Tools <-> Selected Clip Actions)
            ContextAwareEditorBottomBar(
                selectedClip = state.selectedClip,
                activeSheet = state.activeBottomSheet,
                isKhmer = isKhmer,
                onDeselectClip = { viewModel.selectClip(null) },
                onSelectToolSheet = { sheet -> viewModel.openBottomSheet(sheet) },
                onOpenAll200Tools = { showAll200ToolsSheet = true },
                onSplit = { viewModel.splitSelectedClipAtPlayhead() },
                onSpeed = { viewModel.openBottomSheet(EditorBottomSheetType.SPEED) },
                onCrop = { viewModel.openBottomSheet(EditorBottomSheetType.EDIT) },
                onVolumeOrStyle = {
                    val clip = state.selectedClip
                    if (clip?.trackType == TrackType.TEXT) {
                        viewModel.openBottomSheet(EditorBottomSheetType.TEXT)
                    } else if (clip?.trackType == TrackType.SUBTITLE) {
                        viewModel.openBottomSheet(EditorBottomSheetType.CAPTIONS)
                    } else {
                        viewModel.openBottomSheet(EditorBottomSheetType.AUDIO)
                    }
                },
                onKeyframe = { viewModel.openBottomSheet(EditorBottomSheetType.ANIMATION) },
                onReplace = onRequestReplaceMedia,
                onDelete = { viewModel.deleteSelectedClip(ripple = true) }
            )
        }
    }

    // 6. BOTTOM SHEET SYSTEM FOR ALL EDITING TOOLS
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

    if (showAll200ToolsSheet) {
        Editor200ToolsBottomSheet(
            isKhmer = isKhmer,
            onExecuteTool = { tool ->
                showAll200ToolsSheet = false
                when {
                    tool.requiresOverlayPick -> onRequestAddMedia(true)
                    tool.requiresReplacePick -> onRequestReplaceMedia()
                    tool.requiresAudioPick -> onRequestImportAudio()
                    else -> viewModel.executeStudioTool(tool)
                }
            },
            onDismiss = { showAll200ToolsSheet = false }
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
private fun EditorMinimalTopBar(
    projectTitle: String,
    aspectRatio: String,
    isKhmer: Boolean,
    showSafeAreaGuides: Boolean,
    showBeforeAfter: Boolean,
    snapEnabled: Boolean,
    activeAudioRouteName: String,
    onBack: () -> Unit,
    onRatioClick: () -> Unit,
    onOpenAudioRoute: () -> Unit,
    onToggleSafeArea: () -> Unit,
    onToggleBeforeAfter: () -> Unit,
    onToggleSnap: () -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onOpenExport: () -> Unit
) {
    val colors = AurisTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Circular matte back button + Inline Title | Ratio
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .aurisClickable(onClick = onBack)
                    .testTag("editor_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = colors.surface,
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = if (isKhmer) "ត្រឡប់ក្រោយ" else "Back",
                            tint = colors.text,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = projectTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = "  |  ",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted.copy(alpha = 0.5f)
                )
                Text(
                    text = aspectRatio,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.muted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .aurisClickable(onClick = onRatioClick)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("editor_ratio_chip")
                )
            }
        }

        // Right: Circular matte '...' menu + Warm Amber Export Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .aurisClickable { menuExpanded = true }
                        .testTag("editor_more_menu_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = colors.surface,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MoreHoriz,
                                contentDescription = if (isKhmer) "ជម្រើសបន្ថែម" else "Studio options",
                                tint = colors.text,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surface
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isKhmer) "ច្រកសំឡេង ($activeAudioRouteName)" else "Audio Output ($activeAudioRouteName)",
                                color = colors.text
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Speaker, null, tint = colors.amber) },
                        onClick = {
                            menuExpanded = false
                            onOpenAudioRoute()
                        },
                        modifier = Modifier.testTag("preview_audio_route_badge")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isKhmer) "ខ្សែជំនួយស៊ុម" else "Safe Area Guides",
                                color = if (showSafeAreaGuides) colors.amber else colors.text
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.GridOn,
                                null,
                                tint = if (showSafeAreaGuides) colors.amber else colors.muted
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleSafeArea()
                        },
                        modifier = Modifier.testTag("toggle_safe_area_button")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isKhmer) "ប្រៀបធៀបពណ៌ដើម" else "Before / After Filter",
                                color = if (showBeforeAfter) colors.amber else colors.text
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Compare,
                                null,
                                tint = if (showBeforeAfter) colors.amber else colors.muted
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleBeforeAfter()
                        },
                        modifier = Modifier.testTag("toggle_before_after_button")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isKhmer) "ភ្ជាប់ស្វ័យប្រវត្តិ (Snap)" else "Snap to Clips",
                                color = if (snapEnabled) colors.amber else colors.text
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Straighten,
                                null,
                                tint = if (snapEnabled) colors.amber else colors.muted
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleSnap()
                        },
                        modifier = Modifier.testTag("timeline_snap_toggle")
                    )
                    HorizontalDivider(color = colors.divider)
                    DropdownMenuItem(
                        text = { Text(if (isKhmer) "ថយ ១ ស៊ុម" else "Previous Frame", color = colors.text) },
                        leadingIcon = { Icon(Icons.Outlined.SkipPrevious, null, tint = colors.muted) },
                        onClick = {
                            menuExpanded = false
                            onStepBackward()
                        },
                        modifier = Modifier.testTag("editor_step_back_button")
                    )
                    DropdownMenuItem(
                        text = { Text(if (isKhmer) "ទៅមុខ ១ ស៊ុម" else "Next Frame", color = colors.text) },
                        leadingIcon = { Icon(Icons.Outlined.SkipNext, null, tint = colors.muted) },
                        onClick = {
                            menuExpanded = false
                            onStepForward()
                        },
                        modifier = Modifier.testTag("editor_step_forward_button")
                    )
                }
            }

            val exportInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onOpenExport,
                interactionSource = exportInteraction,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.amber,
                    contentColor = colors.onAmber
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(38.dp)
                    .aurisPressScale(exportInteraction)
                    .testTag("editor_export_button")
            ) {
                Text(
                    text = if (isKhmer) "នាំចេញ" else "Export",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VideoPreviewCanvas(
    state: EditorWorkspaceState,
    activeVideoClip: TimelineClip?,
    audioSessionService: AudioSessionService,
    audioSessionState: AudioSessionState,
    isKhmer: Boolean,
    onAddDrawingStroke: (List<CanvasPoint>) -> Unit,
    onDisableDrawingMode: () -> Unit,
    onFixMutedSystemVolume: () -> Unit,
    onTogglePlay: () -> Unit,
    onDismissStatus: () -> Unit,
    onPlaybackError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val context = LocalContext.current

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

    val colorFilter = if (state.showBeforeAfterComparison) null else buildLiveColorFilter(state)
    val livePoints = remember { mutableStateListOf<CanvasPoint>() }

    Box(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        val solidColor = parseHexColorSafe(state.canvasConfig.backgroundColorHex, colors.bg)
        val viewportModifier = Modifier
            .fillMaxHeight()
            .aspectRatio(aspectFloat, matchHeightConstraintsFirst = true)
            .clip(RoundedCornerShape(20.dp))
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
                width = if (state.isDrawingMode) 2.dp else 0.5.dp,
                color = if (state.isDrawingMode) colors.amber else colors.divider,
                shape = RoundedCornerShape(20.dp)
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
                            onDragCancel = { livePoints.clear() }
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
                        color = colors.surface2,
                        shape = CircleShape,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = "Empty viewport",
                                tint = colors.muted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isKhmer) "ចុច + ខាងក្រោមដើម្បីបន្ថែមវីដេអូ" else "Tap + below to add media",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.muted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Picture-in-Picture Overlay Clip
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

            // Vignette & Effect overlays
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

            // Freehand Drawing Strokes Overlay
            if (state.drawingStrokes.isNotEmpty() || livePoints.size >= 2) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    state.drawingStrokes.forEach { stroke -> drawCanvasStroke(stroke) }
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

            // Active Text & Subtitles Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 16.dp),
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

            // Safe Area Guides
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

        // Minimal contextual pills only when needed:
        if (state.showBeforeAfterComparison) {
            Surface(
                color = Color(0xCC18181C),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = if (isKhmer) "ពណ៌ដើម" else "ORIGINAL",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.amber,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (audioSessionState.isSystemMediaMuted) {
            Surface(
                color = colors.amber,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable(onClick = onFixMutedSystemVolume)
                    .testTag("preview_muted_phone_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeOff,
                        contentDescription = null,
                        tint = colors.onAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isKhmer) "សំឡេងទូរសព្ទ 0%" else "Phone Vol 0%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onAmber
                    )
                }
            }
        } else if (state.isDrawingMode) {
            Surface(
                color = colors.amber,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable(onClick = onDisableDrawingMode)
                    .testTag("preview_draw_done_button")
            ) {
                Text(
                    text = if (isKhmer) "រួចរាល់" else "${state.activeDrawTool} · Done",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onAmber,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // Bottom-Left Floating Frosted Auto-Dismissing Status Pill (Photo #2 signature!)
        AnimatedVisibility(
            visible = !state.statusBannerMessage.isNullOrBlank(),
            enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 2 },
            exit = fadeOut(tween(220)) + slideOutVertically(tween(180)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 6.dp)
        ) {
            Surface(
                color = Color(0xC81C1C22),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.5.dp, Color(0x33FFFFFF)),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable(onClick = onDismissStatus)
                    .testTag("editor_floating_status_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = state.statusBannerMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Single rounded pill transport dock matching Reference Photo #2:
 * Left: Fullscreen + Sound Mute | Center: Play/Pause | Right: Undo + Redo
 */
@Composable
private fun CompactTransportPillDock(
    isPlaying: Boolean,
    isFullscreen: Boolean,
    isMuted: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onToggleFullscreen: () -> Unit,
    onToggleMute: () -> Unit,
    onTogglePlay: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit
) {
    val colors = AurisTheme.colors

    Surface(
        color = colors.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("editor_transport_dock")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            // Left: Fullscreen + Mute
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                        contentDescription = "Toggle fullscreen preview",
                        tint = colors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_audio_mute_badge")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                        contentDescription = if (isMuted) "Unmute preview" else "Mute preview",
                        tint = if (isMuted) colors.danger else colors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Center: Play / Pause
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .testTag("editor_play_pause_button")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = colors.text,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Right: Undo + Redo
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("editor_undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) colors.text else colors.muted.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("editor_redo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) colors.text else colors.muted.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private data class EditorDockAction(
    val id: String,
    val labelEn: String,
    val labelKm: String,
    val icon: ImageVector,
    val isSelected: Boolean = false,
    val isDanger: Boolean = false,
    val onClick: () -> Unit
)

/**
 * ONE single clean context-aware bottom bar:
 * - Unselected: 6 primary studio tools visible cleanly (`Edit · Audio · Text · Captions · Effects · Overlay` + scroll for Filters/Adjust/Canvas/Draw)
 * - Selected Clip: `<` Back button + direct clip operations (`Split · Speed · Volume/Style · Crop · Keyframe · Replace · Delete`)
 */
@Composable
private fun ContextAwareEditorBottomBar(
    selectedClip: TimelineClip?,
    activeSheet: EditorBottomSheetType,
    isKhmer: Boolean,
    onDeselectClip: () -> Unit,
    onSelectToolSheet: (EditorBottomSheetType) -> Unit,
    onOpenAll200Tools: () -> Unit,
    onSplit: () -> Unit,
    onSpeed: () -> Unit,
    onCrop: () -> Unit,
    onVolumeOrStyle: () -> Unit,
    onKeyframe: () -> Unit,
    onReplace: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = AurisTheme.colors

    Surface(
        color = colors.bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
            AnimatedContent(
                targetState = selectedClip != null,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                },
                label = "editor_context_bottom_bar"
            ) { hasSelection ->
                if (!hasSelection) {
                    val primaryActions = listOf(
                        EditorDockAction(
                            "tool_all_200", "200 Tools", "២០០ ឧបករណ៍", Icons.Outlined.Apps,
                            false
                        ) { onOpenAll200Tools() },
                        EditorDockAction(
                            "tool_edit", "Edit", "កែសម្រួល", Icons.Outlined.ContentCut,
                            activeSheet == EditorBottomSheetType.EDIT
                        ) { onSelectToolSheet(EditorBottomSheetType.EDIT) },
                        EditorDockAction(
                            "tool_audio", "Audio", "សំឡេង", Icons.Outlined.MusicNote,
                            activeSheet == EditorBottomSheetType.AUDIO
                        ) { onSelectToolSheet(EditorBottomSheetType.AUDIO) },
                        EditorDockAction(
                            "tool_text", "Text", "អក្សរ", Icons.Outlined.TextFields,
                            activeSheet == EditorBottomSheetType.TEXT
                        ) { onSelectToolSheet(EditorBottomSheetType.TEXT) },
                        EditorDockAction(
                            "tool_captions", "Captions", "ចំណងជើង", Icons.Outlined.ClosedCaption,
                            activeSheet == EditorBottomSheetType.CAPTIONS
                        ) { onSelectToolSheet(EditorBottomSheetType.CAPTIONS) },
                        EditorDockAction(
                            "tool_effects", "Effects", "បែបផែន", Icons.Outlined.AutoFixHigh,
                            activeSheet == EditorBottomSheetType.EFFECTS
                        ) { onSelectToolSheet(EditorBottomSheetType.EFFECTS) },
                        EditorDockAction(
                            "tool_overlay", "Overlay", "ផ្ទាំងលើ", Icons.Outlined.Layers,
                            activeSheet == EditorBottomSheetType.OVERLAY
                        ) { onSelectToolSheet(EditorBottomSheetType.OVERLAY) },
                        EditorDockAction(
                            "tool_filters", "Filters", "ពណ៌", Icons.Outlined.FilterVintage,
                            activeSheet == EditorBottomSheetType.FILTERS
                        ) { onSelectToolSheet(EditorBottomSheetType.FILTERS) },
                        EditorDockAction(
                            "tool_adjust", "Adjust", "កែពណ៌", Icons.Outlined.Tune,
                            activeSheet == EditorBottomSheetType.ADJUST
                        ) { onSelectToolSheet(EditorBottomSheetType.ADJUST) },
                        EditorDockAction(
                            "tool_canvas", "Canvas", "ស៊ុម", Icons.Outlined.AspectRatio,
                            activeSheet == EditorBottomSheetType.CANVAS
                        ) { onSelectToolSheet(EditorBottomSheetType.CANVAS) },
                        EditorDockAction(
                            "tool_stickers", "Draw", "គូរ", Icons.Outlined.Draw,
                            activeSheet == EditorBottomSheetType.STICKERS
                        ) { onSelectToolSheet(EditorBottomSheetType.STICKERS) }
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(primaryActions, key = { it.id }) { item ->
                            BottomBarToolCell(item = item, isKhmer = isKhmer)
                        }
                    }
                } else {
                    val isTextClip = selectedClip?.trackType == TrackType.TEXT || selectedClip?.trackType == TrackType.SUBTITLE
                    val clipActions = listOf(
                        EditorDockAction("ctx_split_btn", "Split", "បំបែក", Icons.Outlined.ContentCut, onClick = onSplit),
                        EditorDockAction(
                            "ctx_speed_btn",
                            if ((selectedClip?.speed ?: 1f) != 1f) "${selectedClip?.speed}x" else "Speed",
                            "ល្បឿន",
                            Icons.Outlined.Speed,
                            onClick = onSpeed
                        ),
                        EditorDockAction(
                            "ctx_volume_btn",
                            if (isTextClip) "Style" else "Volume",
                            if (isTextClip) "រចនា" else "សំឡេង",
                            if (isTextClip) Icons.Outlined.TextFields else Icons.Outlined.VolumeUp,
                            onClick = onVolumeOrStyle
                        ),
                        EditorDockAction("ctx_crop_btn", "Crop", "កាត់ស៊ុម", Icons.Outlined.Crop, onClick = onCrop),
                        EditorDockAction("ctx_keyframe_btn", "Animate", "ចលនា", Icons.Outlined.Animation, onClick = onKeyframe),
                        EditorDockAction("ctx_all_200_btn", "200 Tools", "២០០ ឧបករណ៍", Icons.Outlined.Apps, onClick = onOpenAll200Tools),
                        EditorDockAction("ctx_replace_btn", "Replace", "ជំនួស", Icons.Outlined.SwapHoriz, onClick = onReplace),
                        EditorDockAction("ctx_delete_btn", "Delete", "លុប", Icons.Outlined.DeleteOutline, isDanger = true, onClick = onDelete)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular '<' Back button to deselect clip cleanly
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .aurisClickable(onClick = onDeselectClip)
                                .testTag("ctx_deselect_clip_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = colors.surface,
                                shape = CircleShape,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                        contentDescription = if (isKhmer) "ត្រឡប់ទៅឧបករណ៍" else "Back to tools",
                                        tint = colors.text,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(clipActions, key = { it.id }) { item ->
                                BottomBarToolCell(item = item, isKhmer = isKhmer)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBarToolCell(
    item: EditorDockAction,
    isKhmer: Boolean
) {
    val colors = AurisTheme.colors
    val tint = when {
        item.isDanger -> colors.danger
        item.isSelected -> colors.amber
        else -> colors.text
    }
    val textColor = when {
        item.isDanger -> colors.danger
        item.isSelected -> colors.amber
        else -> colors.muted
    }

    Column(
        modifier = Modifier
            .width(62.dp)
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (item.isSelected) colors.amberSoft else Color.Transparent)
            .aurisClickable(onClick = item.onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(item.id),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.labelEn,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = if (isKhmer) item.labelKm else item.labelEn,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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

    val matrix = ColorMatrix().apply { setToSaturation(sat) }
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
