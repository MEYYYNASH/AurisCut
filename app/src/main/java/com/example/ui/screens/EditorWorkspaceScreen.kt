package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.EditorBottomSheetType
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.ui.theme.AurisAmberTextTrack
import com.example.ui.theme.AurisBlueAudioTrack
import com.example.ui.theme.AurisBorderSubtle
import com.example.ui.theme.AurisCharcoal
import com.example.ui.theme.AurisCyanAccent
import com.example.ui.theme.AurisElevatedSurface
import com.example.ui.theme.AurisEmeraldSuccess
import com.example.ui.theme.AurisGoldAccent
import com.example.ui.theme.AurisObsidian
import com.example.ui.theme.AurisPinkEffectTrack
import com.example.ui.theme.AurisRoseDanger
import com.example.ui.theme.AurisSlateSurface
import com.example.ui.theme.AurisVioletTrack
import com.example.ui.theme.BattambangKhmerFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.KantumruyProKhmerFamily
import com.example.ui.theme.KoulenKhmerFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.EditorWorkspaceState
import com.example.viewmodel.ExportCapabilityState
import java.util.Locale
import kotlin.math.sin

@Composable
fun EditorWorkspaceScreen(
    state: EditorWorkspaceState,
    exportState: ExportCapabilityState,
    isKhmer: Boolean,
    viewModel: AurisCutViewModel,
    onRequestAddMedia: (Boolean) -> Unit,
    onRequestReplaceMedia: () -> Unit,
    onRequestVoicePermissionAndRecord: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AurisObsidian)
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
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = AurisElevatedSurface,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisCyanAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.statusBannerMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Dismiss",
                        style = MaterialTheme.typography.labelSmall,
                        color = AurisCyanAccent,
                        modifier = Modifier
                            .clickable { viewModel.setBannerMessage(null) }
                            .padding(start = 8.dp)
                    )
                }
            }
        }

        // 2. VIDEO PREVIEW VIEWPORT (Supports Fullscreen toggle, Aspect Ratio, Safe Area Guides, Before/After)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.isFullscreenPreview) 1f else 0.42f)
                .background(Color(0xFF07080B))
        ) {
            VideoPreviewCanvas(
                state = state,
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
            // 3. MULTI-TRACK TIMELINE WORKSPACE
            MultiTrackTimelineSection(
                state = state,
                onSeek = { viewModel.seekPlayhead(it) },
                onSelectClip = { viewModel.selectClip(it) },
                onZoomChange = { viewModel.setTimelineZoom(it) },
                onToggleSnap = { viewModel.toggleSnapToGrid() },
                onAddMediaClick = { onRequestAddMedia(false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.38f)
            )

            // 4. CONTEXTUAL CLIP ACTION BAR + PRIMARY CATEGORIZED TOOLBAR
            ContextualClipQuickBar(
                selectedClip = state.selectedClip,
                onSplit = { viewModel.splitSelectedClipAtPlayhead() },
                onSpeed = { viewModel.openBottomSheet(EditorBottomSheetType.SPEED) },
                onCrop = { viewModel.openBottomSheet(EditorBottomSheetType.EDIT) },
                onKeyframe = { viewModel.openBottomSheet(EditorBottomSheetType.ANIMATION) },
                onVolume = { viewModel.openBottomSheet(EditorBottomSheetType.AUDIO) },
                onReplace = onRequestReplaceMedia,
                onDelete = { viewModel.deleteSelectedClip(ripple = true) }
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
            onRequestVoicePermissionAndRecord = onRequestVoicePermissionAndRecord,
            onDismiss = { viewModel.openBottomSheet(EditorBottomSheetType.NONE) }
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
    Surface(
        color = AurisCharcoal,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = projectTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Autosaved • Studio Timeline",
                        style = MaterialTheme.typography.labelSmall,
                        color = AurisEmeraldSuccess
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
                    modifier = Modifier.testTag("editor_undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) Color.White else Color.Gray
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.testTag("editor_redo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) Color.White else Color.Gray
                    )
                }
                Button(
                    onClick = onOpenExport,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AurisCyanAccent,
                        contentColor = Color(0xFF041318)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("editor_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Export",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoPreviewCanvas(
    state: EditorWorkspaceState,
    modifier: Modifier = Modifier
) {
    val activeVideoClip = state.clips
        .filter { it.trackType == TrackType.VIDEO && !it.isHidden }
        .firstOrNull { state.currentPlayheadMs in it.startTimeMs..it.endTimeMs }
        ?: state.clips.firstOrNull { it.trackType == TrackType.VIDEO }

    val activeTextClips = state.clips.filter {
        (it.trackType == TrackType.TEXT || it.trackType == TrackType.SUBTITLE) &&
            !it.isHidden &&
            state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
    }

    val activeOverlayClip = state.clips.firstOrNull {
        it.trackType == TrackType.OVERLAY &&
            !it.isHidden &&
            state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
    }

    val activeEffectClips = state.clips.filter {
        it.trackType == TrackType.EFFECT &&
            !it.isHidden &&
            state.currentPlayheadMs in it.startTimeMs..it.endTimeMs
    }

    val aspectFloat = when (state.canvasConfig.aspectRatio) {
        "16:9" -> 16f / 9f
        "1:1" -> 1f
        "4:3" -> 4f / 3f
        "3:4" -> 3f / 4f
        "21:9" -> 21f / 9f
        else -> 9f / 16f
    }

    // Build ColorMatrix for live filter + color adjustments
    val colorFilter = if (state.showBeforeAfterComparison) {
        null
    } else {
        buildLiveColorFilter(state)
    }

    Box(
        modifier = modifier.padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(aspectFloat, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    when (state.canvasConfig.backgroundType) {
                        "Gradient" -> Brush.linearGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF042F2E))
                        )
                        else -> Brush.verticalGradient(
                            listOf(Color(0xFF12151C), Color(0xFF0A0C10))
                        )
                    }
                )
                .border(1.dp, AurisBorderSubtle, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Main Video Layer with scale, rotation, flip, opacity
            val clipScale = activeVideoClip?.scale ?: 1f
            val clipRot = activeVideoClip?.rotationDegrees ?: 0f
            val flipX = if (activeVideoClip?.flipHorizontal == true) -1f else 1f
            val flipY = if (activeVideoClip?.flipVertical == true) -1f else 1f
            val clipAlpha = activeVideoClip?.opacity ?: 1f

            val imageModifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = clipScale * flipX,
                    scaleY = clipScale * flipY,
                    rotationZ = clipRot,
                    alpha = clipAlpha
                )

            if (!activeVideoClip?.mediaUri.isNullOrBlank()) {
                AsyncImage(
                    model = activeVideoClip?.mediaUri,
                    contentDescription = activeVideoClip?.title,
                    modifier = imageModifier,
                    contentScale = if (state.canvasConfig.scaleMode == "Fill") ContentScale.Crop else ContentScale.Fit,
                    colorFilter = colorFilter
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_template_cinematic_1795814474174),
                    contentDescription = "Preview Frame",
                    modifier = imageModifier,
                    contentScale = if (state.canvasConfig.scaleMode == "Fill") ContentScale.Crop else ContentScale.Fit,
                    colorFilter = colorFilter
                )
            }

            // Picture-in-Picture / Overlay Layer
            if (activeOverlayClip != null) {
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
                        .clip(
                            if (activeOverlayClip.maskShape == "Circle") CircleShape
                            else RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.5.dp,
                            AurisCyanAccent,
                            if (activeOverlayClip.maskShape == "Circle") CircleShape else RoundedCornerShape(12.dp)
                        )
                ) {
                    if (!activeOverlayClip.mediaUri.isNullOrBlank()) {
                        AsyncImage(
                            model = activeOverlayClip.mediaUri,
                            contentDescription = activeOverlayClip.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_template_trending_1795814473383),
                            contentDescription = "PIP Overlay",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Active Visual Effects Overlay (Vignette, Film Grain, Scanlines, Flash on Beat)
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
                    // CRT Scanlines / Retro Film effect
                    if (activeEffectClips.any { it.title.contains("Scanlines", true) || it.title.contains("VHS", true) }) {
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = Color.Cyan.copy(alpha = 0.14f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.5f
                            )
                            y += 8f
                        }
                    }
                }
            }

            // Active Text & Khmer Unicode Karaoke Subtitles Layer
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (textClip in activeTextClips) {
                    val fontFamily = when {
                        textClip.fontFamilyName.contains("Koulen", true) -> KoulenKhmerFamily
                        textClip.fontFamilyName.contains("Battambang", true) -> BattambangKhmerFamily
                        textClip.fontFamilyName.contains("Space", true) -> SpaceGroteskFamily
                        textClip.fontFamilyName.contains("Mono", true) -> JetBrainsMonoFamily
                        textClip.fontFamilyName.contains("Jakarta", true) -> PlusJakartaSansFamily
                        else -> KantumruyProKhmerFamily
                    }
                    val textColor = parseHexColorSafe(textClip.textColorHex, Color.White)
                    Surface(
                        color = if (textClip.isKaraokeHighlight) Color(0xCC0A0C10) else Color(0x880A0C10),
                        shape = RoundedCornerShape(8.dp),
                        border = if (textClip.isKaraokeHighlight) {
                            androidx.compose.foundation.BorderStroke(1.dp, AurisGoldAccent.copy(alpha = 0.7f))
                        } else null
                    ) {
                        Text(
                            text = textClip.textContent.ifBlank { textClip.title },
                            fontFamily = fontFamily,
                            fontSize = textClip.fontSizeSp.coerceIn(14f, 34f).sp,
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Safe Area Guides Overlay (TikTok/Reels UI Safe Zone + Rule of Thirds Grid)
            if (state.canvasConfig.showSafeAreaGuides) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val thirdW = size.width / 3f
                    val thirdH = size.height / 3f
                    val guideColor = AurisCyanAccent.copy(alpha = 0.45f)
                    drawLine(guideColor, Offset(thirdW, 0f), Offset(thirdW, size.height), 1.dp.toPx())
                    drawLine(guideColor, Offset(thirdW * 2, 0f), Offset(thirdW * 2, size.height), 1.dp.toPx())
                    drawLine(guideColor, Offset(0f, thirdH), Offset(size.width, thirdH), 1.dp.toPx())
                    drawLine(guideColor, Offset(0f, thirdH * 2), Offset(size.width, thirdH * 2), 1.dp.toPx())
                    drawRect(
                        color = AurisGoldAccent.copy(alpha = 0.55f),
                        topLeft = Offset(size.width * 0.08f, size.height * 0.10f),
                        size = Size(size.width * 0.84f, size.height * 0.76f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        // Top-Left HUD Badge: Aspect Ratio + Active Filter + Before/After indicator
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color(0xCC12151C),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "${state.canvasConfig.aspectRatio} • ${state.canvasConfig.scaleMode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AurisCyanAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (state.activeFilterPreset != "None") {
                Surface(
                    color = Color(0xCC12151C),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (state.showBeforeAfterComparison) "BEFORE (Original)" else "LUT: ${state.activeFilterPreset}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AurisGoldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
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
    Surface(
        color = AurisCharcoal,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Precision Timecode Readout (MM:SS.FF)
            Text(
                text = "${formatTimecodeMs(state.currentPlayheadMs)} / ${formatTimecodeMs(state.totalDurationMs)}",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                color = AurisCyanAccent
            )

            // Center Play / Pause & Frame Stepping
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onStepBackward,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("editor_step_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Frame",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AurisCyanAccent)
                        .testTag("editor_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = Color(0xFF041318),
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onStepForward,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("editor_step_forward_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Frame",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Right Viewport Utilities: Safe Area Grid, Before/After Compare, Fullscreen
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleSafeArea,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_safe_area_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = "Safe Area Guides",
                        tint = if (state.canvasConfig.showSafeAreaGuides) AurisCyanAccent else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onToggleBeforeAfter,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_before_after_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Compare,
                        contentDescription = "Before / After Filter Compare",
                        tint = if (state.showBeforeAfterComparison) AurisGoldAccent else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("toggle_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (state.isFullscreenPreview) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen Preview",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiTrackTimelineSection(
    state: EditorWorkspaceState,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleSnap: () -> Unit,
    onAddMediaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hScrollState = rememberScrollState()
    val vScrollState = rememberScrollState()
    val pxPerSecond = 48f * state.timelineZoom
    val totalTimelineWidthDp = ((state.totalDurationMs / 1000f) * pxPerSecond).coerceAtLeast(360f)

    Column(
        modifier = modifier
            .background(Color(0xFF0E1117))
            .border(width = 1.dp, color = AurisBorderSubtle)
    ) {
        // Timeline Controls Header (Zoom, Snap, Track Count, Beat Markers Count)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AurisSlateSurface)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleSnap)
                        .testTag("timeline_snap_toggle"),
                    color = if (state.snapToClipAndMarker) AurisCyanAccent.copy(alpha = 0.2f) else Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (state.snapToClipAndMarker) AurisCyanAccent else Color.Gray
                    )
                ) {
                    Text(
                        text = if (state.snapToClipAndMarker) "SNAP ON" else "SNAP OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.snapToClipAndMarker) AurisCyanAccent else Color.LightGray,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = "${state.clips.size} clips • ${state.beatMarkers.size} beats",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onZoomChange(state.timelineZoom - 0.25f) },
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("timeline_zoom_out")
                ) {
                    Icon(
                        Icons.Default.ZoomOut,
                        contentDescription = "Zoom Out Timeline",
                        tint = Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1fx", state.timelineZoom),
                    style = MaterialTheme.typography.labelSmall,
                    color = AurisCyanAccent
                )
                IconButton(
                    onClick = { onZoomChange(state.timelineZoom + 0.25f) },
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("timeline_zoom_in")
                ) {
                    Icon(
                        Icons.Default.ZoomIn,
                        contentDescription = "Zoom In Timeline",
                        tint = Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onAddMediaClick,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AurisCyanAccent)
                        .testTag("timeline_add_media_button")
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Media Clip",
                        tint = Color(0xFF041318),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Multi-Track Ruler + Tracks Area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(hScrollState)
        ) {
            Column(
                modifier = Modifier
                    .width(totalTimelineWidthDp.dp)
                    .verticalScroll(vScrollState)
                    .padding(bottom = 12.dp)
            ) {
                // Time Ruler + Beat Markers Bar (Draggable to Scrub Playhead)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(Color(0xFF141821))
                        .pointerInput(state.totalDurationMs) {
                            detectHorizontalDragGestures { change, _ ->
                                val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                onSeek((fraction * state.totalDurationMs).toLong())
                            }
                        }
                        .clickable {
                            val nextMs = (state.currentPlayheadMs + 1500L) % state.totalDurationMs.coerceAtLeast(1000L)
                            onSeek(nextMs)
                        }
                ) {
                    val totalSecs = (state.totalDurationMs / 1000L).toInt().coerceAtLeast(1)
                    for (sec in 0..totalSecs) {
                        val x = (sec.toFloat() / totalSecs.toFloat()) * size.width
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.6f),
                            start = Offset(x, size.height * 0.55f),
                            end = Offset(x, size.height),
                            strokeWidth = 1.5f
                        )
                    }
                    // Beat Markers (Golden Diamond / Circle Dots on Ruler)
                    for (beat in state.beatMarkers) {
                        val bx = (beat.timeMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L)) * size.width
                        drawCircle(
                            color = if (beat.strength >= 0.9f) AurisGoldAccent else AurisCyanAccent,
                            radius = if (beat.strength >= 0.9f) 4.5f else 3f,
                            center = Offset(bx, size.height * 0.35f)
                        )
                    }
                }

                // Render each Track Type lane
                val trackOrder = listOf(
                    TrackType.VIDEO,
                    TrackType.AUDIO,
                    TrackType.TEXT,
                    TrackType.SUBTITLE,
                    TrackType.OVERLAY,
                    TrackType.EFFECT
                )

                for (trackType in trackOrder) {
                    val clipsOnTrack = state.clips.filter { it.trackType == trackType }
                    TimelineTrackLane(
                        trackType = trackType,
                        clips = clipsOnTrack,
                        selectedClipId = state.selectedClipId,
                        totalDurationMs = state.totalDurationMs,
                        totalWidthDp = totalTimelineWidthDp,
                        onSelectClip = onSelectClip
                    )
                }
            }

            // Vertical Playhead Indicator Line across all tracks
            val playheadFraction = (state.currentPlayheadMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L))
                .coerceIn(0f, 1f)
            val playheadOffsetDp = (playheadFraction * totalTimelineWidthDp).dp

            Box(
                modifier = Modifier
                    .offset(x = playheadOffsetDp)
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun TimelineTrackLane(
    trackType: TrackType,
    clips: List<TimelineClip>,
    selectedClipId: String?,
    totalDurationMs: Long,
    totalWidthDp: Float,
    onSelectClip: (String) -> Unit
) {
    val trackColor = when (trackType) {
        TrackType.VIDEO -> AurisCyanAccent
        TrackType.AUDIO -> AurisBlueAudioTrack
        TrackType.TEXT -> AurisAmberTextTrack
        TrackType.SUBTITLE -> AurisEmeraldSuccess
        TrackType.OVERLAY -> AurisVioletTrack
        TrackType.EFFECT -> AurisPinkEffectTrack
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .padding(vertical = 2.dp)
            .background(Color(0xFF11141C))
    ) {
        // Track label watermark on left
        Text(
            text = trackType.labelEn.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.25f),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 6.dp)
        )

        for (clip in clips) {
            val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
            val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.05f, 1f)
            val startDp = (startFrac * totalWidthDp).dp
            val widthDp = (durFrac * totalWidthDp).coerceAtLeast(48f).dp
            val isSelected = clip.id == selectedClipId

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (clip.isHidden) Color.DarkGray.copy(alpha = 0.35f)
                        else trackColor.copy(alpha = if (isSelected) 0.38f else 0.22f)
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color.White else trackColor.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelectClip(clip.id) }
                    .testTag("timeline_clip_${clip.id}")
            ) {
                // Audio Waveform or Keyframe diamond dots inside clip
                if (trackType == TrackType.AUDIO) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bars = (size.width / 6f).toInt().coerceAtLeast(4)
                        for (i in 0 until bars) {
                            val x = i * 6f + 3f
                            val amp = (0.25f + 0.65f * kotlin.math.abs(sin(i * 0.7f))) * size.height * clip.volume.coerceIn(0f, 1.2f)
                            drawLine(
                                color = trackColor.copy(alpha = 0.55f),
                                start = Offset(x, (size.height - amp) / 2f),
                                end = Offset(x, (size.height + amp) / 2f),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            if (clip.isLocked) append("🔒 ")
                            append(clip.textContent.ifBlank { clip.title })
                            if (clip.speed != 1.0f) append(" (${clip.speed}x)")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (clip.keyframes.isNotEmpty()) {
                        Text(
                            text = "◆${clip.keyframes.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AurisGoldAccent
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
    onDelete: () -> Unit
) {
    if (selectedClip == null) return
    Surface(
        color = AurisSlateSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = AurisCyanAccent.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = selectedClip.title.take(16),
                    style = MaterialTheme.typography.labelSmall,
                    color = AurisCyanAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            ContextActionChip("Split", Icons.Default.ContentCut, "ctx_split_btn", onSplit)
            ContextActionChip("Speed (${selectedClip.speed}x)", Icons.Default.Speed, "ctx_speed_btn", onSpeed)
            ContextActionChip("Crop/Transform", Icons.Default.Crop, "ctx_crop_btn", onCrop)
            ContextActionChip("Keyframe ◆", Icons.Default.Animation, "ctx_keyframe_btn", onKeyframe)
            ContextActionChip("Volume", Icons.Default.VolumeUp, "ctx_volume_btn", onVolume)
            ContextActionChip("Replace", Icons.Default.SwapHoriz, "ctx_replace_btn", onReplace)
            ContextActionChip("Delete", Icons.Default.DeleteOutline, "ctx_delete_btn", onDelete, isDanger = true)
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
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = AurisElevatedSurface,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDanger) AurisRoseDanger else Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isDanger) AurisRoseDanger else Color.White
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
    val tools = listOf(
        PrimaryToolItem(EditorBottomSheetType.EDIT, "Edit", "កែសម្រួល", Icons.Default.ContentCut, "tool_edit"),
        PrimaryToolItem(EditorBottomSheetType.AUDIO, "Audio", "សំឡេង", Icons.Default.MusicNote, "tool_audio"),
        PrimaryToolItem(EditorBottomSheetType.TEXT, "Text", "អក្សរខ្មែរ", Icons.Default.TextFields, "tool_text"),
        PrimaryToolItem(EditorBottomSheetType.CAPTIONS, "Captions", "ចំណងជើងរង", Icons.Default.ClosedCaption, "tool_captions"),
        PrimaryToolItem(EditorBottomSheetType.OVERLAY, "Overlay", "ផ្ទាំងលើ", Icons.Default.Layers, "tool_overlay"),
        PrimaryToolItem(EditorBottomSheetType.EFFECTS, "Effects", "បែបផែន", Icons.Default.AutoFixHigh, "tool_effects"),
        PrimaryToolItem(EditorBottomSheetType.FILTERS, "Filters", "តម្រងពណ៌", Icons.Default.FilterVintage, "tool_filters"),
        PrimaryToolItem(EditorBottomSheetType.TRANSITION, "Transition", "ចលនាប្តូរ", Icons.Default.SwapHoriz, "tool_transition"),
        PrimaryToolItem(EditorBottomSheetType.ANIMATION, "Keyframe", "ចលនា", Icons.Default.Animation, "tool_animation"),
        PrimaryToolItem(EditorBottomSheetType.SPEED, "Speed", "ល្បឿន", Icons.Default.Speed, "tool_speed"),
        PrimaryToolItem(EditorBottomSheetType.CANVAS, "Canvas", "ទំហំផ្ទាំង", Icons.Default.AspectRatio, "tool_canvas"),
        PrimaryToolItem(EditorBottomSheetType.ADJUST, "Adjust", "កែពណ៌", Icons.Default.Tune, "tool_adjust"),
        PrimaryToolItem(EditorBottomSheetType.STICKERS, "Stickers", "ស្ទីគ័រ", Icons.Default.EmojiEmotions, "tool_stickers"),
        PrimaryToolItem(EditorBottomSheetType.AI_TOOLS, "AI Tools", "ឧបករណ៍ AI", Icons.Default.AutoAwesome, "tool_ai")
    )

    Surface(
        color = AurisCharcoal,
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(tools, key = { it.tag }) { item ->
                val selected = activeSheet == item.sheet
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) AurisCyanAccent.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { onSelectToolSheet(item.sheet) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.labelEn,
                        tint = if (selected) AurisCyanAccent else Color(0xFFD1D5DB),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isKhmer) item.labelKm else item.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) AurisCyanAccent else Color(0xFFD1D5DB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
