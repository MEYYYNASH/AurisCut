package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TimelineClip
import com.example.model.TimelineTrackDefaults
import com.example.model.TrackHeaderState
import com.example.model.TrackType
import com.example.model.TrackViewMode
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.EditorMonoFontFamily
import com.example.ui.theme.aurisClickable
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.EditorWorkspaceState
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun TimelineTrackSystem(
    state: EditorWorkspaceState,
    onSeek: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleSnap: () -> Unit,
    onAddMediaClick: () -> Unit,
    onSelectTrackViewMode: (TrackViewMode) -> Unit,
    onTrackHeaderClick: (TrackType) -> Unit,
    onToggleTrackVisibility: (TrackType) -> Unit,
    onToggleTrackMute: (TrackType) -> Unit,
    onToggleTrackLock: (TrackType) -> Unit,
    onToggleTrackCollapse: (TrackType) -> Unit,
    onTrackHeightChange: (TrackType, Float, Boolean) -> Unit,
    onResetTrackHeight: (TrackType) -> Unit,
    onSidebarWidthChange: (Float, Boolean) -> Unit,
    onReorderTrackLines: (Int, Int, Boolean) -> Unit,
    onMoveTrackByOffset: (TrackType, Int) -> Unit,
    onMoveClipPosition: (String, Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val reducedMotion = rememberReducedMotion()
    val density = LocalDensity.current
    val hScrollState = rememberScrollState()
    val vScrollState = rememberScrollState()

    val pxPerSecond = 52f * state.timelineZoom
    val totalTimelineWidthDp = ((state.totalDurationMs / 1000f) * pxPerSecond).coerceAtLeast(320f)
    val trackOrder = state.trackOrder.ifEmpty { TimelineTrackDefaults.defaultOrder }
    val visibleTracks = remember(trackOrder, state.trackViewMode) {
        if (state.trackViewMode == TrackViewMode.ALL) {
            trackOrder
        } else {
            trackOrder.filter { state.trackViewMode.matchesTrack(it) }
                .ifEmpty { trackOrder }
        }
    }

    var liveSidebarWidthDp by remember(state.sidebarWidthDp) {
        mutableFloatStateOf(state.sidebarWidthDp)
    }

    Column(
        modifier = modifier
            .background(colors.bg)
            .border(width = 1.dp, color = colors.divider)
    ) {
        // 1. Top Timeline Toolbar: Track Mode Switcher + Snap + Counts + Zoom + Add
        TimelineTopControlBar(
            state = state,
            onSelectTrackViewMode = onSelectTrackViewMode,
            onToggleSnap = onToggleSnap,
            onZoomChange = onZoomChange,
            onAddMediaClick = onAddMediaClick
        )

        HorizontalDivider(color = colors.divider)

        // 2. Main Split Timeline: Left Sticky Resizable Sidebar + Vertical Resizer + Right Scrollable Lanes
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Sticky Track Header Sidebar
            Column(
                modifier = Modifier
                    .width(liveSidebarWidthDp.dp)
                    .fillMaxHeight()
                    .background(colors.surface)
            ) {
                // Top-left TRACKS / ALL reset header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(colors.surface2)
                        .aurisClickable { onSelectTrackViewMode(TrackViewMode.ALL) }
                        .padding(horizontal = 4.dp)
                        .testTag("track_mode_all_header"),
                    contentAlignment = Alignment.Center
                ) {
                    val isFocused = state.trackViewMode != TrackViewMode.ALL
                    Surface(
                        color = if (isFocused) colors.amberSoft else Color.Transparent,
                        shape = RoundedCornerShape(6.dp),
                        border = if (isFocused) BorderStroke(1.dp, colors.amber.copy(alpha = 0.6f)) else null
                    ) {
                        Text(
                            text = if (isFocused) "ALL ↺" else "TRACKS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFocused) colors.amber else colors.muted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                // Synced Scrollable Track Headers
                AnimatedContent(
                    targetState = state.trackViewMode,
                    transitionSpec = {
                        fadeIn(tween(if (reducedMotion) 0 else 200)) togetherWith
                            fadeOut(tween(if (reducedMotion) 0 else 160))
                    },
                    label = "track_sidebar_mode_anim",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { activeMode ->
                    val tracksForMode = if (activeMode == TrackViewMode.ALL) {
                        trackOrder
                    } else {
                        trackOrder.filter { activeMode.matchesTrack(it) }.ifEmpty { trackOrder }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(vScrollState)
                            .padding(bottom = 14.dp)
                    ) {
                        tracksForMode.forEach { trackType ->
                            val trackState = state.trackStates[trackType]
                                ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
                            val effectiveHeightDp = resolveEffectiveTrackHeightDp(
                                trackType = trackType,
                                trackState = trackState,
                                viewMode = activeMode
                            )
                            val globalIndex = trackOrder.indexOf(trackType)
                            val rowHeightPx = with(density) { effectiveHeightDp.dp.toPx() }

                            TrackHeaderSidebarItem(
                                trackType = trackType,
                                trackState = trackState,
                                sidebarWidthDp = liveSidebarWidthDp,
                                rowHeightDp = effectiveHeightDp,
                                rowHeightPx = rowHeightPx,
                                isFocused = activeMode != TrackViewMode.ALL && activeMode.matchesTrack(trackType),
                                canMoveUp = globalIndex > 0,
                                canMoveDown = globalIndex in 0 until trackOrder.lastIndex,
                                canFocus = TrackViewMode.fromTrackType(trackType) != null,
                                onHeaderClick = { onTrackHeaderClick(trackType) },
                                onToggleVisibility = { onToggleTrackVisibility(trackType) },
                                onToggleMute = { onToggleTrackMute(trackType) },
                                onToggleLock = { onToggleTrackLock(trackType) },
                                onToggleCollapse = { onToggleTrackCollapse(trackType) },
                                onResetHeight = { onResetTrackHeight(trackType) },
                                onShowAllTracks = { onSelectTrackViewMode(TrackViewMode.ALL) },
                                onMoveUp = { onMoveTrackByOffset(trackType, -1) },
                                onMoveDown = { onMoveTrackByOffset(trackType, 1) },
                                onDragReorderStep = { stepDelta ->
                                    val idx = trackOrder.indexOf(trackType)
                                    val target = (idx + stepDelta).coerceIn(0, trackOrder.lastIndex)
                                    if (idx >= 0 && target != idx) {
                                        onReorderTrackLines(idx, target, true)
                                    }
                                }
                            )

                            TrackRowHeightDivider(
                                trackType = trackType,
                                currentHeightDp = trackState.heightDp,
                                onHeightDeltaDp = { deltaDp, persist ->
                                    onTrackHeightChange(trackType, trackState.heightDp + deltaDp, persist)
                                },
                                onDoubleTapReset = { onResetTrackHeight(trackType) }
                            )
                        }
                    }
                }
            }

            // Draggable Vertical Divider to Resize Sidebar Width
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(colors.bg)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                onSidebarWidthChange(liveSidebarWidthDp, true)
                            },
                            onDragCancel = {
                                onSidebarWidthChange(liveSidebarWidthDp, true)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val deltaDp = with(density) { dragAmount.x.toDp().value }
                            liveSidebarWidthDp = (liveSidebarWidthDp + deltaDp).coerceIn(
                                TimelineTrackDefaults.SIDEBAR_MIN_WIDTH_DP,
                                TimelineTrackDefaults.SIDEBAR_MAX_WIDTH_DP
                            )
                            onSidebarWidthChange(liveSidebarWidthDp, false)
                        }
                    }
                    .testTag("timeline_sidebar_resizer"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(colors.divider)
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.muted.copy(alpha = 0.45f))
                )
            }

            // Right Horizontally Scrollable Time Ruler + Track Lanes + Playhead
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
                        TimelineRulerBar(
                            state = state,
                            onSeek = onSeek
                        )

                        // Track Lanes synced vertically with Sidebar
                        AnimatedContent(
                            targetState = state.trackViewMode,
                            transitionSpec = {
                                fadeIn(tween(if (reducedMotion) 0 else 200)) togetherWith
                                    fadeOut(tween(if (reducedMotion) 0 else 160))
                            },
                            label = "track_lanes_mode_anim",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) { activeMode ->
                            val lanesForMode = if (activeMode == TrackViewMode.ALL) {
                                visibleTracks
                            } else {
                                trackOrder.filter { activeMode.matchesTrack(it) }.ifEmpty { trackOrder }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(vScrollState)
                                    .padding(bottom = 14.dp)
                            ) {
                                lanesForMode.forEach { trackType ->
                                    val trackState = state.trackStates[trackType]
                                        ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
                                    val effectiveHeightDp = resolveEffectiveTrackHeightDp(
                                        trackType = trackType,
                                        trackState = trackState,
                                        viewMode = activeMode
                                    )
                                    val clipsOnTrack = state.clips.filter { it.trackType == trackType }

                                    TimelineTrackLaneRow(
                                        trackType = trackType,
                                        trackState = trackState,
                                        isFocusedMode = activeMode != TrackViewMode.ALL,
                                        rowHeightDp = effectiveHeightDp,
                                        clips = clipsOnTrack,
                                        selectedClipId = state.selectedClipId,
                                        totalDurationMs = state.totalDurationMs,
                                        totalWidthDp = totalTimelineWidthDp,
                                        pxPerSecond = pxPerSecond,
                                        onSelectClip = onSelectClip,
                                        onMoveClipPosition = onMoveClipPosition
                                    )

                                    TrackRowHeightDivider(
                                        trackType = trackType,
                                        currentHeightDp = trackState.heightDp,
                                        onHeightDeltaDp = { deltaDp, persist ->
                                            onTrackHeightChange(trackType, trackState.heightDp + deltaDp, persist)
                                        },
                                        onDoubleTapReset = { onResetTrackHeight(trackType) }
                                    )
                                }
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
                    Box(
                        modifier = Modifier
                            .offset(x = (playheadOffsetDp - 4.dp).coerceAtLeast(0.dp), y = 2.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.amber)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineTopControlBar(
    state: EditorWorkspaceState,
    onSelectTrackViewMode: (TrackViewMode) -> Unit,
    onToggleSnap: () -> Unit,
    onZoomChange: (Float) -> Unit,
    onAddMediaClick: () -> Unit
) {
    val colors = AurisTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface2)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Track Category Quick Switcher (ALL / VIDEO / AUDIO / TEXT / SUBS)
        TrackViewMode.entries.forEach { mode ->
            val selected = state.trackViewMode == mode
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .aurisClickable { onSelectTrackViewMode(mode) }
                    .testTag("track_mode_${mode.name.lowercase()}"),
                color = if (selected) colors.amber else colors.surface,
                border = BorderStroke(1.dp, if (selected) colors.amber else colors.divider)
            ) {
                Text(
                    text = mode.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) colors.onAmber else colors.muted,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(18.dp)
                .background(colors.divider)
        )

        // Snap Toggle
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
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }

        Text(
            text = "${state.clips.size} clips • ${state.beatMarkers.size} beats",
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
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
}

@Composable
private fun TimelineRulerBar(
    state: EditorWorkspaceState,
    onSeek: (Long) -> Unit
) {
    val colors = AurisTheme.colors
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
            .pointerInput(state.totalDurationMs) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeek((fraction * state.totalDurationMs).toLong())
                }
            }
    ) {
        val totalSecs = (state.totalDurationMs / 1000L).toInt().coerceAtLeast(1)
        for (sec in 0..totalSecs) {
            val x = (sec.toFloat() / totalSecs.toFloat()) * size.width
            val isMajor = sec % 2 == 0
            drawLine(
                color = colors.muted.copy(alpha = if (isMajor) 0.65f else 0.35f),
                start = Offset(x, if (isMajor) size.height * 0.42f else size.height * 0.65f),
                end = Offset(x, size.height),
                strokeWidth = if (isMajor) 1.8f else 1.2f
            )
        }
        for (beat in state.beatMarkers) {
            val bx = (beat.timeMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L)) * size.width
            drawCircle(
                color = if (beat.strength >= 0.9f) colors.amber else colors.text,
                radius = if (beat.strength >= 0.9f) 4.5f else 3f,
                center = Offset(bx, size.height * 0.30f)
            )
        }
    }
}

@Composable
private fun TrackHeaderSidebarItem(
    trackType: TrackType,
    trackState: TrackHeaderState,
    sidebarWidthDp: Float,
    rowHeightDp: Float,
    rowHeightPx: Float,
    isFocused: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canFocus: Boolean,
    onHeaderClick: () -> Unit,
    onToggleVisibility: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleCollapse: () -> Unit,
    onResetHeight: () -> Unit,
    onShowAllTracks: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragReorderStep: (Int) -> Unit
) {
    val colors = AurisTheme.colors
    val haptic = LocalHapticFeedback.current
    val trackColor = trackColorFor(trackType)
    val shortLabel = trackShortLabel(trackType)
    val isCompact = sidebarWidthDp < TimelineTrackDefaults.SIDEBAR_NORMAL_THRESHOLD_DP
    val isExpanded = sidebarWidthDp >= TimelineTrackDefaults.SIDEBAR_EXPANDED_THRESHOLD_DP
    val supportsMute = trackType == TrackType.AUDIO || trackType == TrackType.VIDEO
    val supportsVisibility = trackType != TrackType.AUDIO

    var menuExpanded by remember { mutableStateOf(false) }
    var isHoldingDrag by remember { mutableStateOf(false) }
    var dragAccumPx by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeightDp.dp)
            .background(
                when {
                    isHoldingDrag -> colors.amberSoft
                    isFocused -> trackColor.copy(alpha = 0.14f)
                    else -> colors.surface
                }
            )
            .pointerInput(trackType, rowHeightPx) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isHoldingDrag = true
                        dragAccumPx = 0f
                    },
                    onDragEnd = {
                        isHoldingDrag = false
                        dragAccumPx = 0f
                    },
                    onDragCancel = {
                        isHoldingDrag = false
                        dragAccumPx = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    dragAccumPx += dragAmount.y
                    val stepThreshold = (rowHeightPx * 0.65f).coerceAtLeast(24f)
                    if (abs(dragAccumPx) >= stepThreshold) {
                        val delta = if (dragAccumPx > 0f) 1 else -1
                        onDragReorderStep(delta)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        dragAccumPx -= delta * stepThreshold
                    }
                }
            }
            .aurisClickable(onClick = onHeaderClick)
            .padding(horizontal = if (isCompact) 3.dp else 5.dp, vertical = 2.dp)
            .testTag("track_header_${trackType.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Track Semantic Accent Bar
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (trackState.isVisible) trackColor else colors.muted.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 6.dp))

                if (isCompact) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = trackIconFor(trackType),
                            contentDescription = trackType.labelEn,
                            tint = if (isFocused) colors.amber else trackColor,
                            modifier = Modifier.size(15.dp)
                        )
                        if (trackState.isLocked || trackState.isMuted || !trackState.isVisible) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(if (trackState.isLocked) colors.amber else colors.danger)
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isFocused) colors.amber else colors.text,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isExpanded && (trackState.isLocked || trackState.isMuted || !trackState.isVisible)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                if (trackState.isLocked) {
                                    Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = colors.amber, modifier = Modifier.size(10.dp))
                                }
                                if (trackState.isMuted) {
                                    Icon(Icons.Outlined.VolumeOff, contentDescription = "Muted", tint = colors.danger, modifier = Modifier.size(10.dp))
                                }
                                if (!trackState.isVisible) {
                                    Icon(Icons.Outlined.VisibilityOff, contentDescription = "Hidden", tint = colors.muted, modifier = Modifier.size(10.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (isExpanded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (supportsMute) {
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = if (trackState.isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                                contentDescription = "Toggle Mute ${trackType.labelEn}",
                                tint = if (trackState.isMuted) colors.danger else colors.muted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else if (supportsVisibility) {
                        IconButton(
                            onClick = onToggleVisibility,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = if (trackState.isVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "Toggle Visibility ${trackType.labelEn}",
                                tint = if (trackState.isVisible) colors.muted else colors.danger,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleLock,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            imageVector = if (trackState.isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = "Toggle Lock ${trackType.labelEn}",
                            tint = if (trackState.isLocked) colors.amber else colors.muted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // More Menu (accessible at Normal & Expanded; compact uses tiny trigger)
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(if (isCompact) 20.dp else 26.dp)
                        .testTag("track_more_${trackType.name}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Track Options for ${trackType.labelEn}",
                        tint = colors.muted,
                        modifier = Modifier.size(if (isCompact) 13.dp else 15.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surface
                ) {
                    if (canFocus) {
                        DropdownMenuItem(
                            text = { Text(if (isFocused) "Show All Tracks" else "Focus $shortLabel", color = colors.text) },
                            leadingIcon = { Icon(trackIconFor(trackType), null, tint = colors.amber) },
                            onClick = {
                                menuExpanded = false
                                if (isFocused) onShowAllTracks() else onHeaderClick()
                            }
                        )
                    }
                    if (supportsVisibility) {
                        DropdownMenuItem(
                            text = { Text(if (trackState.isVisible) "Hide Track" else "Show Track", color = colors.text) },
                            leadingIcon = {
                                Icon(
                                    if (trackState.isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    null,
                                    tint = colors.text
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleVisibility()
                            }
                        )
                    }
                    if (supportsMute) {
                        DropdownMenuItem(
                            text = { Text(if (trackState.isMuted) "Unmute Audio" else "Mute Audio", color = colors.text) },
                            leadingIcon = {
                                Icon(
                                    if (trackState.isMuted) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                    null,
                                    tint = if (trackState.isMuted) colors.success else colors.danger
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleMute()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(if (trackState.isLocked) "Unlock Track" else "Lock Track", color = colors.text) },
                        leadingIcon = {
                            Icon(
                                if (trackState.isLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                null,
                                tint = colors.amber
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleLock()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (trackState.isCollapsed) "Expand Track" else "Collapse Track", color = colors.text) },
                        leadingIcon = {
                            Icon(
                                if (trackState.isCollapsed) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
                                null,
                                tint = colors.text
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleCollapse()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Reset Track Height", color = colors.text) },
                        leadingIcon = { Icon(Icons.Outlined.Height, null, tint = colors.muted) },
                        onClick = {
                            menuExpanded = false
                            onResetHeight()
                        }
                    )
                    if (canMoveUp) {
                        DropdownMenuItem(
                            text = { Text("Move Line Up", color = colors.text) },
                            leadingIcon = { Icon(Icons.Outlined.ArrowUpward, null, tint = colors.text) },
                            onClick = {
                                menuExpanded = false
                                onMoveUp()
                            }
                        )
                    }
                    if (canMoveDown) {
                        DropdownMenuItem(
                            text = { Text("Move Line Down", color = colors.text) },
                            leadingIcon = { Icon(Icons.Outlined.ArrowDownward, null, tint = colors.text) },
                            onClick = {
                                menuExpanded = false
                                onMoveDown()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRowHeightDivider(
    trackType: TrackType,
    currentHeightDp: Float,
    onHeightDeltaDp: (Float, Boolean) -> Unit,
    onDoubleTapReset: () -> Unit
) {
    val colors = AurisTheme.colors
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .pointerInput(trackType, currentHeightDp) {
                detectVerticalDragGestures(
                    onDragEnd = { onHeightDeltaDp(0f, true) },
                    onDragCancel = { onHeightDeltaDp(0f, true) }
                ) { change, dragAmount ->
                    change.consume()
                    val deltaDp = with(density) { dragAmount.toDp().value }
                    onHeightDeltaDp(deltaDp, false)
                }
            }
            .pointerInput(trackType) {
                detectTapGestures(onDoubleTap = { onDoubleTapReset() })
            }
            .testTag("track_height_resizer_${trackType.name}"),
        contentAlignment = Alignment.Center
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}

@Composable
private fun TimelineTrackLaneRow(
    trackType: TrackType,
    trackState: TrackHeaderState,
    isFocusedMode: Boolean,
    rowHeightDp: Float,
    clips: List<TimelineClip>,
    selectedClipId: String?,
    totalDurationMs: Long,
    totalWidthDp: Float,
    pxPerSecond: Float,
    onSelectClip: (String) -> Unit,
    onMoveClipPosition: (String, Long, Boolean) -> Unit
) {
    val colors = AurisTheme.colors
    val haptic = LocalHapticFeedback.current
    val trackColor = trackColorFor(trackType)
    val isDimmed = !trackState.isVisible || trackState.isMuted

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeightDp.dp)
            .background(
                if (isFocusedMode) colors.surface.copy(alpha = 0.85f)
                else colors.surface.copy(alpha = 0.55f)
            )
            .alpha(if (isDimmed) 0.52f else 1f)
    ) {
        if (clips.isEmpty() && isFocusedMode) {
            Text(
                text = "No ${trackType.labelEn.lowercase()} clips yet",
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 12.dp)
            )
        }

        for (clip in clips) {
            val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
            val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.05f, 1f)
            val startDp = (startFrac * totalWidthDp).dp
            val widthDp = (durFrac * totalWidthDp).coerceAtLeast(56f).dp
            val isSelected = clip.id == selectedClipId
            var dragStartMs by remember(clip.id) { mutableLongStateOf(clip.startTimeMs) }
            var dragAccumPx by remember(clip.id) { mutableFloatStateOf(0f) }
            var isDraggingClip by remember(clip.id) { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isDraggingClip -> colors.amberSoft
                            clip.isHidden -> colors.surface2.copy(alpha = 0.55f)
                            else -> trackColor.copy(alpha = if (isSelected) 0.34f else 0.20f)
                        }
                    )
                    .border(
                        width = if (isSelected || isDraggingClip) 2.dp else 1.dp,
                        color = when {
                            isDraggingClip -> colors.amber
                            isSelected -> colors.text
                            else -> trackColor.copy(alpha = 0.75f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .pointerInput(clip.id, clip.startTimeMs, pxPerSecond) {
                        detectTapGestures(
                            onTap = { onSelectClip(clip.id) }
                        )
                    }
                    .pointerInput(clip.id, clip.isLocked, trackState.isLocked, pxPerSecond) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                dragStartMs = clip.startTimeMs
                                dragAccumPx = 0f
                                isDraggingClip = true
                                onSelectClip(clip.id)
                            },
                            onDragEnd = {
                                val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                                val target = (dragStartMs + deltaMs).coerceAtLeast(0L)
                                isDraggingClip = false
                                dragAccumPx = 0f
                                onMoveClipPosition(clip.id, target, true)
                            },
                            onDragCancel = {
                                isDraggingClip = false
                                dragAccumPx = 0f
                                onMoveClipPosition(clip.id, dragStartMs, false)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            dragAccumPx += dragAmount.x
                            val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                            val target = (dragStartMs + deltaMs).coerceAtLeast(0L)
                            onMoveClipPosition(clip.id, target, false)
                        }
                    }
                    .testTag("timeline_clip_${clip.id}")
            ) {
                // Track-specific rich visualization
                when (trackType) {
                    TrackType.AUDIO -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = if (isFocusedMode) 5f else 6f
                            val bars = (size.width / step).toInt().coerceAtLeast(4)
                            for (i in 0 until bars) {
                                val x = i * step + step * 0.5f
                                val envelope = 0.25f + 0.68f * abs(sin(i * 0.68f))
                                val gain = if (trackState.isMuted || clip.isMuted) 0.15f else clip.volume.coerceIn(0f, 1.3f)
                                val amp = (envelope * size.height * gain).coerceAtMost(size.height * 0.88f)
                                drawLine(
                                    color = trackColor.copy(alpha = if (isFocusedMode) 0.72f else 0.52f),
                                    start = Offset(x, (size.height - amp) / 2f),
                                    end = Offset(x, (size.height + amp) / 2f),
                                    strokeWidth = if (isFocusedMode) 2.6f else 2.2f
                                )
                            }
                        }
                    }
                    TrackType.VIDEO -> {
                        if (isFocusedMode || rowHeightDp >= 64f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val frameSpacing = 28.dp.toPx()
                                var fx = frameSpacing
                                while (fx < size.width) {
                                    drawLine(
                                        color = trackColor.copy(alpha = 0.30f),
                                        start = Offset(fx, 4f),
                                        end = Offset(fx, size.height - 4f),
                                        strokeWidth = 1f
                                    )
                                    fx += frameSpacing
                                }
                            }
                        }
                    }
                    else -> Unit
                }

                // Clip Labels & Focused Mode Details
                if (!trackState.isCollapsed) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (clip.isLocked || trackState.isLocked) {
                                    Icon(
                                        Icons.Outlined.Lock,
                                        contentDescription = "Locked",
                                        tint = colors.amber,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(clip.textContent.ifBlank { clip.title })
                                        if (clip.speed != 1.0f) append(" (${clip.speed}x)")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (clip.keyframes.isNotEmpty()) {
                                Text(
                                    text = "◆${clip.keyframes.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amber
                                )
                            }
                        }

                        if (isFocusedMode && rowHeightDp >= 68f) {
                            val detailLine = when (trackType) {
                                TrackType.AUDIO -> "Vol ${(clip.volume * 100).toInt()}% • ${formatShortRange(clip.startTimeMs, clip.endTimeMs)}"
                                TrackType.TEXT -> "${clip.fontFamilyName.substringBefore(" (")} • ${formatShortRange(clip.startTimeMs, clip.endTimeMs)}"
                                TrackType.SUBTITLE -> "Caption • ${formatShortRange(clip.startTimeMs, clip.endTimeMs)}"
                                TrackType.VIDEO -> "Dur ${(clip.durationMs / 1000f)}s • ${clip.transitionAfter}"
                                else -> formatShortRange(clip.startTimeMs, clip.endTimeMs)
                            }
                            Text(
                                text = detailLine,
                                fontFamily = EditorMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveEffectiveTrackHeightDp(
    trackType: TrackType,
    trackState: TrackHeaderState,
    viewMode: TrackViewMode
): Float {
    if (trackState.isCollapsed) return TimelineTrackDefaults.TRACK_COLLAPSED_HEIGHT_DP
    val base = trackState.heightDp.coerceIn(
        TimelineTrackDefaults.TRACK_MIN_HEIGHT_DP,
        TimelineTrackDefaults.TRACK_MAX_HEIGHT_DP
    )
    return if (viewMode != TrackViewMode.ALL && viewMode.matchesTrack(trackType)) {
        maxOf(base, TimelineTrackDefaults.focusedMinHeightDp(trackType))
    } else {
        base
    }
}

private fun formatShortRange(startMs: Long, endMs: Long): String {
    val s1 = startMs / 1000f
    val s2 = endMs / 1000f
    return String.format(Locale.US, "%.1fs–%.1fs", s1, s2)
}

@Composable
fun trackColorFor(trackType: TrackType): Color {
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

private fun trackShortLabel(trackType: TrackType): String = when (trackType) {
    TrackType.VIDEO -> "VIDEO"
    TrackType.AUDIO -> "AUDIO"
    TrackType.TEXT -> "TEXT"
    TrackType.SUBTITLE -> "SUBS"
    TrackType.OVERLAY -> "PIP"
    TrackType.EFFECT -> "FX"
}

private fun trackIconFor(trackType: TrackType): ImageVector = when (trackType) {
    TrackType.VIDEO -> Icons.Outlined.Videocam
    TrackType.AUDIO -> Icons.Outlined.MusicNote
    TrackType.TEXT -> Icons.Outlined.TextFields
    TrackType.SUBTITLE -> Icons.Outlined.ClosedCaption
    TrackType.OVERLAY -> Icons.Outlined.Layers
    TrackType.EFFECT -> Icons.Outlined.AutoFixHigh
}

// Keep unused Path import clean? Removing Path if unused.
