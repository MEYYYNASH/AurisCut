package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.TimelineClip
import com.example.model.TimelineTrackDefaults
import com.example.model.TrackHeaderState
import com.example.model.TrackType
import com.example.model.TrackViewMode
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.EditorMonoFontFamily
import com.example.ui.theme.aurisClickable
import com.example.viewmodel.EditorWorkspaceState
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun TimelineTrackSystem(
    state: EditorWorkspaceState,
    isKhmer: Boolean = false,
    onSeek: (Long) -> Unit,
    onSelectClip: (String?) -> Unit,
    onZoomChange: (Float) -> Unit,
    onToggleSnap: () -> Unit = {},
    onAddMediaClick: () -> Unit,
    onAddAudioClick: () -> Unit = {},
    onSelectTrackViewMode: (TrackViewMode) -> Unit,
    onTrackHeaderClick: (TrackType) -> Unit = {},
    onToggleTrackVisibility: (TrackType) -> Unit = {},
    onToggleTrackMute: (TrackType) -> Unit = {},
    onToggleTrackLock: (TrackType) -> Unit = {},
    onToggleTrackCollapse: (TrackType) -> Unit = {},
    onTrackHeightChange: (TrackType, Float, Boolean) -> Unit = { _, _, _ -> },
    onResetTrackHeight: (TrackType) -> Unit = {},
    onSidebarWidthChange: (Float, Boolean) -> Unit = { _, _ -> },
    onReorderTrackLines: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    onMoveTrackByOffset: (TrackType, Int) -> Unit = { _, _ -> },
    onMoveClipPosition: (String, Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val hScrollState = rememberScrollState()
    val vScrollState = rememberScrollState()

    val pxPerSecond = 56f * state.timelineZoom
    val totalTimelineWidthDp = ((state.totalDurationMs / 1000f) * pxPerSecond).coerceAtLeast(320f)
    val trackOrder = state.trackOrder.ifEmpty { TimelineTrackDefaults.defaultOrder }

    // Auto-show VIDEO + AUDIO always; only surface secondary tracks when populated or focused
    val activeTracks = remember(trackOrder, state.trackViewMode, state.clips) {
        if (state.trackViewMode != TrackViewMode.ALL) {
            trackOrder.filter { state.trackViewMode.matchesTrack(it) }.ifEmpty { listOf(TrackType.VIDEO) }
        } else {
            val base = mutableListOf<TrackType>()
            base.add(TrackType.VIDEO)
            base.add(TrackType.AUDIO)
            trackOrder.forEach { track ->
                if (track != TrackType.VIDEO && track != TrackType.AUDIO) {
                    if (state.clips.any { it.trackType == track }) {
                        base.add(track)
                    }
                }
            }
            base
        }
    }

    Column(
        modifier = modifier
            .background(colors.bg)
            .testTag("studio_timeline_root")
    ) {
        // 1. Minimal Header Bar: Filter Chip (left) | Centered Monospace Timecode | Zoom (right)
        TimelineMinimalHeaderBar(
            state = state,
            isKhmer = isKhmer,
            onSelectTrackViewMode = onSelectTrackViewMode,
            onZoomChange = onZoomChange
        )

        // 2. Full-Width Borderless Scrollable Timeline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .horizontalScroll(hScrollState)
                .padding(horizontal = 16.dp)
        ) {
            // Extra 72.dp on right for the floating circular '+' button after video clips
            val canvasWidthDp = totalTimelineWidthDp + 72f

            Box(
                modifier = Modifier
                    .width(canvasWidthDp.dp)
                    .fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Minimal Ruler with subtle timestamps + beat dots
                    TimelineCleanRuler(
                        state = state,
                        timelineWidthDp = totalTimelineWidthDp,
                        onSeek = onSeek
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Vertically scrollable auto-sized track lanes
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(vScrollState)
                            .padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeTracks.forEach { trackType ->
                            val trackState = state.trackStates[trackType]
                                ?: TrackHeaderState(heightDp = TimelineTrackDefaults.defaultHeightDp(trackType))
                            val clipsOnTrack = state.clips.filter { it.trackType == trackType }

                            when (trackType) {
                                TrackType.VIDEO -> {
                                    VideoStripLane(
                                        clips = clipsOnTrack,
                                        trackState = trackState,
                                        selectedClipId = state.selectedClipId,
                                        totalDurationMs = state.totalDurationMs,
                                        timelineWidthDp = totalTimelineWidthDp,
                                        pxPerSecond = pxPerSecond,
                                        onSelectClip = onSelectClip,
                                        onAddMediaClick = onAddMediaClick,
                                        onMoveClipPosition = onMoveClipPosition
                                    )
                                }
                                TrackType.AUDIO -> {
                                    val videoClips = state.clips.filter { it.trackType == TrackType.VIDEO }
                                    AudioWaveformLane(
                                        audioClips = clipsOnTrack,
                                        hasOriginalVideoAudio = videoClips.isNotEmpty() && !state.isTrackMuted(TrackType.VIDEO),
                                        trackState = trackState,
                                        selectedClipId = state.selectedClipId,
                                        totalDurationMs = state.totalDurationMs,
                                        timelineWidthDp = totalTimelineWidthDp,
                                        pxPerSecond = pxPerSecond,
                                        isKhmer = isKhmer,
                                        onSelectClip = onSelectClip,
                                        onAddAudioClick = onAddAudioClick,
                                        onMoveClipPosition = onMoveClipPosition
                                    )
                                }
                                else -> {
                                    FloatingPillTrackLane(
                                        trackType = trackType,
                                        clips = clipsOnTrack,
                                        trackState = trackState,
                                        selectedClipId = state.selectedClipId,
                                        totalDurationMs = state.totalDurationMs,
                                        timelineWidthDp = totalTimelineWidthDp,
                                        pxPerSecond = pxPerSecond,
                                        onSelectClip = onSelectClip,
                                        onMoveClipPosition = onMoveClipPosition
                                    )
                                }
                            }
                        }
                    }
                }

                // Crisp Vertical Playhead Indicator with top downward triangle + compact pill (Photo #1 + #2)
                val playheadFraction = (state.currentPlayheadMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L))
                    .coerceIn(0f, 1f)
                val playheadOffsetDp = (playheadFraction * totalTimelineWidthDp).dp

                // Vertical hairline
                Box(
                    modifier = Modifier
                        .offset(x = playheadOffsetDp)
                        .padding(top = 16.dp)
                        .width(1.5.dp)
                        .fillMaxHeight()
                        .background(colors.text)
                )

                // Top inverted triangle marker (inspired by Reference Photo #1)
                Canvas(
                    modifier = Modifier
                        .offset(x = (playheadOffsetDp - 5.dp).coerceAtLeast(0.dp), y = 1.dp)
                        .size(width = 11.dp, height = 7.dp)
                ) {
                    val tri = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width / 2f, size.height)
                        close()
                    }
                    drawPath(tri, color = colors.success)
                }

                // Subtle rounded playhead cap dot right on the ruler edge
                Box(
                    modifier = Modifier
                        .offset(x = (playheadOffsetDp - 3.dp).coerceAtLeast(0.dp), y = 12.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.text)
                )
            }
        }
    }
}

@Composable
private fun TimelineMinimalHeaderBar(
    state: EditorWorkspaceState,
    isKhmer: Boolean,
    onSelectTrackViewMode: (TrackViewMode) -> Unit,
    onZoomChange: (Float) -> Unit
) {
    val colors = AurisTheme.colors
    var filterExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // Left: Minimal Track Filter Pill
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            Surface(
                color = if (state.trackViewMode == TrackViewMode.ALL) colors.surface else colors.amberSoft,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable { filterExpanded = true }
                    .testTag("track_mode_filter_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FilterList,
                        contentDescription = if (isKhmer) "តម្រងគន្លង" else "Filter tracks",
                        tint = if (state.trackViewMode == TrackViewMode.ALL) colors.muted else colors.amber,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (state.trackViewMode == TrackViewMode.ALL) {
                            if (isKhmer) "ទាំងអស់" else "All"
                        } else {
                            state.trackViewMode.shortLabel
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.trackViewMode == TrackViewMode.ALL) colors.muted else colors.amber
                    )
                }
            }

            DropdownMenu(
                expanded = filterExpanded,
                onDismissRequest = { filterExpanded = false },
                containerColor = colors.surface
            ) {
                TrackViewMode.entries.forEach { mode ->
                    val selected = state.trackViewMode == mode
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = mode.shortLabel,
                                color = if (selected) colors.amber else colors.text,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            filterExpanded = false
                            onSelectTrackViewMode(mode)
                        },
                        modifier = Modifier.testTag("track_mode_${mode.name.lowercase()}")
                    )
                }
            }
        }

        // Center: Clean Monospace Timecode (Current + Total, matching Photo #2)
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = formatTimelineTimecode(state.currentPlayheadMs),
                fontFamily = EditorMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.text
            )
            Text(
                text = formatTimelineTimecode(state.totalDurationMs),
                fontFamily = EditorMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted.copy(alpha = 0.65f)
            )
        }

        // Right: Compact Zoom Out / Zoom In
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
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
                    imageVector = Icons.Outlined.ZoomOut,
                    contentDescription = "Zoom out timeline",
                    tint = colors.muted,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(
                onClick = { onZoomChange(state.timelineZoom + 0.25f) },
                modifier = Modifier
                    .size(32.dp)
                    .testTag("timeline_zoom_in")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ZoomIn,
                    contentDescription = "Zoom in timeline",
                    tint = colors.muted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun TimelineCleanRuler(
    state: EditorWorkspaceState,
    timelineWidthDp: Float,
    onSeek: (Long) -> Unit
) {
    val colors = AurisTheme.colors
    val totalSecs = (state.totalDurationMs / 1000L).toInt().coerceAtLeast(1)

    Box(
        modifier = Modifier
            .width(timelineWidthDp.dp)
            .height(24.dp)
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (sec in 0..totalSecs) {
                val x = (sec.toFloat() / totalSecs.toFloat()) * size.width
                val isMajor = sec % 2 == 0
                drawLine(
                    color = colors.muted.copy(alpha = if (isMajor) 0.45f else 0.2f),
                    start = Offset(x, if (isMajor) size.height * 0.55f else size.height * 0.72f),
                    end = Offset(x, size.height),
                    strokeWidth = if (isMajor) 1.5f else 1f
                )
            }
            for (beat in state.beatMarkers) {
                val bx = (beat.timeMs.toFloat() / state.totalDurationMs.coerceAtLeast(1L)) * size.width
                drawCircle(
                    color = if (beat.strength >= 0.9f) colors.amber else colors.success,
                    radius = if (beat.strength >= 0.9f) 3.5f else 2.5f,
                    center = Offset(bx, size.height * 0.35f)
                )
            }
        }

        // Clean spaced time labels (00:00, 00:04, etc.)
        val labelStep = when {
            totalSecs <= 10 -> 2
            totalSecs <= 30 -> 5
            else -> 10
        }
        for (sec in 0..totalSecs step labelStep) {
            val frac = sec.toFloat() / totalSecs.toFloat()
            val xDp = (frac * timelineWidthDp).dp
            Text(
                text = String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60),
                fontFamily = EditorMonoFontFamily,
                fontSize = 9.sp,
                color = colors.muted.copy(alpha = 0.65f),
                modifier = Modifier.offset(x = xDp, y = 2.dp)
            )
        }
    }
}

@Composable
private fun VideoStripLane(
    clips: List<TimelineClip>,
    trackState: TrackHeaderState,
    selectedClipId: String?,
    totalDurationMs: Long,
    timelineWidthDp: Float,
    pxPerSecond: Float,
    onSelectClip: (String?) -> Unit,
    onAddMediaClick: () -> Unit,
    onMoveClipPosition: (String, Long, Boolean) -> Unit
) {
    val colors = AurisTheme.colors
    val haptic = LocalHapticFeedback.current
    val isDimmed = !trackState.isVisible

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .alpha(if (isDimmed) 0.45f else 1f)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onSelectClip(null) })
            }
    ) {
        var furthestEndDp = 0f

        for (clip in clips) {
            val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
            val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.08f, 1f)
            val startDp = startFrac * timelineWidthDp
            val widthDp = (durFrac * timelineWidthDp).coerceAtLeast(68f)
            if (startDp + widthDp > furthestEndDp) {
                furthestEndDp = startDp + widthDp
            }

            val isSelected = clip.id == selectedClipId
            var dragStartMs by remember(clip.id) { mutableLongStateOf(clip.startTimeMs) }
            var dragAccumPx by remember(clip.id) { mutableFloatStateOf(0f) }
            var isDraggingClip by remember(clip.id) { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .offset(x = startDp.dp)
                    .width(widthDp.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface2)
                    .border(
                        width = if (isSelected || isDraggingClip) 2.dp else 0.5.dp,
                        color = when {
                            isDraggingClip -> colors.amber
                            isSelected -> colors.text
                            else -> colors.divider
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .pointerInput(clip.id, clip.startTimeMs) {
                        detectTapGestures(onTap = { onSelectClip(clip.id) })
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
                // Media thumbnail filmstrip backdrop
                if (!clip.mediaUri.isNullOrBlank()) {
                    AsyncImage(
                        model = clip.mediaUri,
                        contentDescription = clip.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle scrim for legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x22000000),
                                        Color(0x990E0E10)
                                    )
                                )
                            )
                    )
                }

                // Bottom row inside clip: title + right-aligned compact duration pill (Photo #1)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (clip.isLocked || trackState.isLocked) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Locked",
                                tint = colors.amber,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = buildString {
                                append(clip.title)
                                if (clip.speed != 1.0f) append(" ${clip.speed}x")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Compact duration badge (Photo #1 signature detail)
                    Surface(
                        color = Color(0xCC0E0E10),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = formatDurationChip(clip.durationMs),
                            fontFamily = EditorMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Tactile Circular '+' Add Media Button at the end of the video strip (Photo #2 signature!)
        val addButtonOffsetDp = (furthestEndDp + 14f).coerceAtLeast(12f)
        Box(
            modifier = Modifier
                .offset(x = addButtonOffsetDp.dp)
                .align(Alignment.CenterStart)
                .size(48.dp)
                .clip(CircleShape)
                .aurisClickable(onClick = onAddMediaClick)
                .testTag("timeline_add_media_button"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = colors.heroCardBg,
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add video or photo",
                        tint = colors.heroCardText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioWaveformLane(
    audioClips: List<TimelineClip>,
    hasOriginalVideoAudio: Boolean,
    trackState: TrackHeaderState,
    selectedClipId: String?,
    totalDurationMs: Long,
    timelineWidthDp: Float,
    pxPerSecond: Float,
    isKhmer: Boolean,
    onSelectClip: (String?) -> Unit,
    onAddAudioClick: () -> Unit,
    onMoveClipPosition: (String, Long, Boolean) -> Unit
) {
    val colors = AurisTheme.colors
    val haptic = LocalHapticFeedback.current
    val isDimmed = trackState.isMuted

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isDimmed) 0.45f else 1f)
    ) {
        // Minimalist vertical waveform strip for Original Sound (matching Photo #2)
        if (hasOriginalVideoAudio) {
            Box(
                modifier = Modifier
                    .width(timelineWidthDp.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .padding(horizontal = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 5f
                    val bars = (size.width / step).toInt().coerceAtLeast(6)
                    for (i in 0 until bars) {
                        val x = i * step + step * 0.5f
                        val wave = 0.2f + 0.72f * abs(sin(i * 0.54f + 0.4f) * sin(i * 0.19f + 1.1f))
                        val barHeight = (wave * size.height * 0.85f).coerceAtLeast(3f)
                        drawLine(
                            color = colors.muted.copy(alpha = 0.65f),
                            start = Offset(x, size.height - 3f),
                            end = Offset(x, size.height - 3f - barHeight),
                            strokeWidth = 2f
                        )
                    }
                }
                Text(
                    text = if (isKhmer) "សំឡេងដើម" else "Original sound",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = colors.muted,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 2.dp)
                )
            }
        }

        // Added Music / SFX / Voiceover clips or compact "+ Add audio" pill
        if (audioClips.isEmpty()) {
            Surface(
                color = colors.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .aurisClickable(onClick = onAddAudioClick)
                    .testTag("timeline_add_audio_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = colors.muted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isKhmer) "+ បន្ថែមសំឡេង ឬតន្ត្រី" else "+ Add audio or voiceover",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
            ) {
                for (clip in audioClips) {
                    val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
                    val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.08f, 1f)
                    val startDp = (startFrac * timelineWidthDp).dp
                    val widthDp = (durFrac * timelineWidthDp).coerceAtLeast(96f).dp
                    val isSelected = clip.id == selectedClipId

                    var dragStartMs by remember(clip.id) { mutableLongStateOf(clip.startTimeMs) }
                    var dragAccumPx by remember(clip.id) { mutableFloatStateOf(0f) }
                    var isDragging by remember(clip.id) { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .offset(x = startDp)
                            .width(widthDp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        colors.trackAudio.copy(alpha = 0.36f),
                                        colors.surface2
                                    )
                                )
                            )
                            .border(
                                width = if (isSelected || isDragging) 1.5.dp else 0.dp,
                                color = if (isDragging) colors.amber else if (isSelected) colors.text else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .pointerInput(clip.id) {
                                detectTapGestures(onTap = { onSelectClip(clip.id) })
                            }
                            .pointerInput(clip.id, clip.isLocked, trackState.isLocked, pxPerSecond) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        dragStartMs = clip.startTimeMs
                                        dragAccumPx = 0f
                                        isDragging = true
                                        onSelectClip(clip.id)
                                    },
                                    onDragEnd = {
                                        val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                                        isDragging = false
                                        dragAccumPx = 0f
                                        onMoveClipPosition(clip.id, (dragStartMs + deltaMs).coerceAtLeast(0L), true)
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        dragAccumPx = 0f
                                        onMoveClipPosition(clip.id, dragStartMs, false)
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    dragAccumPx += dragAmount.x
                                    val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                                    onMoveClipPosition(clip.id, (dragStartMs + deltaMs).coerceAtLeast(0L), false)
                                }
                            }
                            .testTag("timeline_clip_${clip.id}")
                    ) {
                        // Subtle waveform overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 6f
                            val bars = (size.width / step).toInt().coerceAtLeast(4)
                            for (i in 0 until bars) {
                                val x = i * step + step * 0.5f
                                val amp = (0.22f + 0.55f * abs(sin(i * 0.72f))) * size.height * 0.65f
                                drawLine(
                                    color = colors.trackAudio.copy(alpha = 0.28f),
                                    start = Offset(x, (size.height - amp) / 2f),
                                    end = Offset(x, (size.height + amp) / 2f),
                                    strokeWidth = 2f
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = colors.text,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = clip.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                color = colors.invertedBg,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = formatDurationChip(clip.durationMs),
                                    fontFamily = EditorMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.invertedText,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating rounded pill tracks for Text, Captions, Overlays, and Effects
 * inspired directly by Reference Photo #1's clean Gantt pill cards.
 */
@Composable
private fun FloatingPillTrackLane(
    trackType: TrackType,
    clips: List<TimelineClip>,
    trackState: TrackHeaderState,
    selectedClipId: String?,
    totalDurationMs: Long,
    timelineWidthDp: Float,
    pxPerSecond: Float,
    onSelectClip: (String?) -> Unit,
    onMoveClipPosition: (String, Long, Boolean) -> Unit
) {
    val colors = AurisTheme.colors
    val haptic = LocalHapticFeedback.current
    val isDimmed = !trackState.isVisible

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .alpha(if (isDimmed) 0.45f else 1f)
    ) {
        for (clip in clips) {
            val startFrac = (clip.startTimeMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0f, 0.98f)
            val durFrac = (clip.durationMs.toFloat() / totalDurationMs.coerceAtLeast(1L)).coerceIn(0.08f, 1f)
            val startDp = (startFrac * timelineWidthDp).dp
            val widthDp = (durFrac * timelineWidthDp).coerceAtLeast(88f).dp
            val isSelected = clip.id == selectedClipId

            var dragStartMs by remember(clip.id) { mutableLongStateOf(clip.startTimeMs) }
            var dragAccumPx by remember(clip.id) { mutableFloatStateOf(0f) }
            var isDragging by remember(clip.id) { mutableStateOf(false) }

            // Photo #1 visual contrast mapping:
            // TEXT -> crisp high-contrast light pill; SUBTITLE -> emerald gradient pill; OVERLAY/EFFECT -> matte charcoal pill
            val isLightPill = trackType == TrackType.TEXT
            val pillBrush = when (trackType) {
                TrackType.TEXT -> Brush.horizontalGradient(listOf(colors.invertedBg, colors.invertedBg))
                TrackType.SUBTITLE -> Brush.horizontalGradient(
                    listOf(colors.success.copy(alpha = 0.78f), colors.success.copy(alpha = 0.28f))
                )
                else -> Brush.horizontalGradient(listOf(colors.surface2, colors.surface))
            }
            val labelColor = if (isLightPill) colors.invertedText else colors.text
            val badgeBg = if (isLightPill) colors.bg else colors.invertedBg
            val badgeText = if (isLightPill) colors.text else colors.invertedText

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(pillBrush)
                    .border(
                        width = if (isSelected || isDragging) 1.5.dp else 0.dp,
                        color = if (isDragging) colors.amber else if (isSelected) colors.amber else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .pointerInput(clip.id) {
                        detectTapGestures(onTap = { onSelectClip(clip.id) })
                    }
                    .pointerInput(clip.id, clip.isLocked, trackState.isLocked, pxPerSecond) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                dragStartMs = clip.startTimeMs
                                dragAccumPx = 0f
                                isDragging = true
                                onSelectClip(clip.id)
                            },
                            onDragEnd = {
                                val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                                isDragging = false
                                dragAccumPx = 0f
                                onMoveClipPosition(clip.id, (dragStartMs + deltaMs).coerceAtLeast(0L), true)
                            },
                            onDragCancel = {
                                isDragging = false
                                dragAccumPx = 0f
                                onMoveClipPosition(clip.id, dragStartMs, false)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            dragAccumPx += dragAmount.x
                            val deltaMs = ((dragAccumPx / pxPerSecond.coerceAtLeast(12f)) * 1000f).roundToLong()
                            onMoveClipPosition(clip.id, (dragStartMs + deltaMs).coerceAtLeast(0L), false)
                        }
                    }
                    .testTag("timeline_clip_${clip.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = trackIconFor(trackType),
                            contentDescription = null,
                            tint = if (isLightPill) colors.invertedText else trackColorFor(trackType),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = clip.textContent.ifBlank { clip.title },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = formatDurationChip(clip.durationMs),
                            fontFamily = EditorMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimelineTimecode(ms: Long): String {
    val totalSec = ms / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val frames = ((ms % 1000L) * 30L) / 1000L
    return String.format(Locale.US, "%02d:%02d.%02d", mins, secs, frames)
}

private fun formatDurationChip(durationMs: Long): String {
    val seconds = durationMs / 1000f
    return if (seconds >= 60f) {
        val m = (durationMs / 60000L).toInt()
        val s = ((durationMs % 60000L) / 1000L).toInt()
        String.format(Locale.US, "%d:%02d", m, s)
    } else {
        String.format(Locale.US, "%.1fs", seconds)
    }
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

private fun trackIconFor(trackType: TrackType): ImageVector = when (trackType) {
    TrackType.VIDEO -> Icons.Outlined.Videocam
    TrackType.AUDIO -> Icons.Outlined.MusicNote
    TrackType.TEXT -> Icons.Outlined.TextFields
    TrackType.SUBTITLE -> Icons.Outlined.ClosedCaption
    TrackType.OVERLAY -> Icons.Outlined.Layers
    TrackType.EFFECT -> Icons.Outlined.AutoFixHigh
}
