package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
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
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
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
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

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

            // 4. CONTEXTUAL CLIP ACTION BAR + PRIMARY TOOLBAR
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
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors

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

    val colorFilter = if (state.showBeforeAfterComparison) {
        null
    } else {
        buildLiveColorFilter(state)
    }

    Box(
        modifier = modifier.padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(aspectFloat, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when (state.canvasConfig.backgroundType) {
                        "Gradient" -> Brush.linearGradient(
                            listOf(Color(0xFF1F1D2B), Color(0xFF2B2214), Color(0xFF141414))
                        )
                        else -> Brush.verticalGradient(
                            listOf(colors.surface, colors.bg)
                        )
                    }
                )
                .border(1.dp, colors.divider, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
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
                            colors.amber,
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
                    Surface(
                        color = if (textClip.isKaraokeHighlight) Color(0xCC141414) else Color(0x88141414),
                        shape = RoundedCornerShape(10.dp),
                        border = if (textClip.isKaraokeHighlight) {
                            BorderStroke(1.dp, colors.amber.copy(alpha = 0.7f))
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
private fun MultiTrackTimelineSection(
    state: EditorWorkspaceState,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleSnap: () -> Unit,
    onAddMediaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val hScrollState = rememberScrollState()
    val vScrollState = rememberScrollState()
    val pxPerSecond = 48f * state.timelineZoom
    val totalTimelineWidthDp = ((state.totalDurationMs / 1000f) * pxPerSecond).coerceAtLeast(320f)

    val trackOrder = listOf(
        TrackType.VIDEO,
        TrackType.AUDIO,
        TrackType.TEXT,
        TrackType.SUBTITLE,
        TrackType.OVERLAY,
        TrackType.EFFECT
    )

    Column(
        modifier = modifier
            .background(colors.bg)
            .border(width = 1.dp, color = colors.divider)
    ) {
        // Timeline Controls Header (Zoom, Snap, Track Count, Add Media)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface2)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .aurisClickable(onClick = onToggleSnap)
                        .testTag("timeline_snap_toggle"),
                    color = if (state.snapToClipAndMarker) colors.amberSoft else colors.surface,
                    border = BorderStroke(
                        1.dp,
                        if (state.snapToClipAndMarker) colors.amber else colors.divider
                    )
                ) {
                    Text(
                        text = if (state.snapToClipAndMarker) "SNAP ON" else "SNAP OFF",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (state.snapToClipAndMarker) colors.amber else colors.muted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "${state.clips.size} clips • ${state.beatMarkers.size} beats",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onZoomChange(state.timelineZoom - 0.25f) },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("timeline_zoom_out")
                ) {
                    Icon(
                        Icons.Outlined.ZoomOut,
                        contentDescription = "Zoom Out Timeline",
                        tint = colors.text,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1fx", state.timelineZoom),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.amber
                )
                IconButton(
                    onClick = { onZoomChange(state.timelineZoom + 0.25f) },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("timeline_zoom_in")
                ) {
                    Icon(
                        Icons.Outlined.ZoomIn,
                        contentDescription = "Zoom In Timeline",
                        tint = colors.text,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.amber)
                        .aurisClickable(onClick = onAddMediaClick)
                        .testTag("timeline_add_media_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = "Add Media Clip",
                        tint = colors.onAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider)

        // Sticky Left Track Header Column + Horizontally Scrollable Ruler & Lanes
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Sticky Track Headers Column (prevents overlap with clips)
            Column(
                modifier = Modifier
                    .width(64.dp)
                    .fillMaxHeight()
                    .background(colors.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(colors.surface2),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TRACKS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(vScrollState)
                        .padding(bottom = 12.dp)
                ) {
                    for (trackType in trackOrder) {
                        val trackColor = trackColorFor(trackType)
                        val shortLabel = when (trackType) {
                            TrackType.VIDEO -> "VIDEO"
                            TrackType.AUDIO -> "AUDIO"
                            TrackType.TEXT -> "TEXT"
                            TrackType.SUBTITLE -> "SUBS"
                            TrackType.OVERLAY -> "PIP"
                            TrackType.EFFECT -> "FX"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(trackColor)
                            )
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 6.dp, end = 4.dp)
                            )
                        }
                    }
                }
            }

            VerticalDivider(color = colors.divider)

            // Right Horizontally Scrollable Ruler + Clip Lanes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(hScrollState)
            ) {
                Box(
                    modifier = Modifier
                        .width(totalTimelineWidthDp.dp)
                        .fillMaxHeight()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Time Ruler + Beat Markers Bar
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(colors.surface2)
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
                                    color = colors.muted.copy(alpha = 0.5f),
                                    start = Offset(x, size.height * 0.55f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1.5f
                                )
                            }
                            for (beat in state.beatMarkers) {
                                val bx = (beat.timeMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L)) * size.width
                                drawCircle(
                                    color = if (beat.strength >= 0.9f) colors.amber else colors.text,
                                    radius = if (beat.strength >= 0.9f) 4.5f else 3f,
                                    center = Offset(bx, size.height * 0.35f)
                                )
                            }
                        }

                        // Track Lanes vertically synced via same vScrollState
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(vScrollState)
                                .padding(bottom = 12.dp)
                        ) {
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
                    }

                    // Vertical Playhead Indicator Line
                    val playheadFraction = (state.currentPlayheadMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L))
                        .coerceIn(0f, 1f)
                    val playheadOffsetDp = (playheadFraction * totalTimelineWidthDp).dp

                    Box(
                        modifier = Modifier
                            .offset(x = playheadOffsetDp)
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(colors.amber)
                    )
                }
            }
        }
    }
}

@Composable
private fun trackColorFor(trackType: TrackType): Color {
    val colors = AurisTheme.colors
    return when (trackType) {
        TrackType.VIDEO -> colors.trackVideo
        TrackType.AUDIO -> colors.trackAudio
        TrackType.TEXT -> colors.trackText
        TrackType.SUBTITLE -> colors.trackSubtitle
        TrackType.OVERLAY -> colors.trackOverlay
        TrackType.EFFECT -> colors.trackEffect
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
    val colors = AurisTheme.colors
    val trackColor = trackColorFor(trackType)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(vertical = 2.dp)
            .background(colors.surface.copy(alpha = 0.55f))
    ) {
        for (clip in clips) {
            val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
            val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.05f, 1f)
            val startDp = (startFrac * totalWidthDp).dp
            val widthDp = (durFrac * totalWidthDp).coerceAtLeast(52f).dp
            val isSelected = clip.id == selectedClipId

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (clip.isHidden) colors.surface2.copy(alpha = 0.55f)
                        else trackColor.copy(alpha = if (isSelected) 0.34f else 0.20f)
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) colors.text else trackColor.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectClip(clip.id) }
                    .testTag("timeline_clip_${clip.id}")
            ) {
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
                        .padding(horizontal = 8.dp),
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
                        fontWeight = FontWeight.Medium,
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (clip.keyframes.isNotEmpty()) {
                        Text(
                            text = "◆${clip.keyframes.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amber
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
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = colors.amberSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = selectedClip.title.take(16),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.amber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
            .clip(RoundedCornerShape(10.dp))
            .aurisClickable(onClick = onClick)
            .testTag(testTag),
        color = if (isDanger) colors.dangerSoft else colors.surface2,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDanger) colors.danger else colors.text,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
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
        PrimaryToolItem(EditorBottomSheetType.STICKERS, "Stickers", "ស្ទីគ័រ", Icons.Outlined.EmojiEmotions, "tool_stickers"),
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
