package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GroupWork
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MergeType
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EditorBottomSheetType
import com.example.ui.theme.AurisTheme
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.EditorWorkspaceState

@Composable
private fun advSliderColors() = SliderDefaults.colors(
    thumbColor = AurisTheme.colors.amber,
    activeTrackColor = AurisTheme.colors.amber,
    inactiveTrackColor = AurisTheme.colors.surface2
)

@Composable
private fun advChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = AurisTheme.colors.amberSoft,
    selectedLabelColor = AurisTheme.colors.amber,
    selectedLeadingIconColor = AurisTheme.colors.amber,
    containerColor = AurisTheme.colors.surface2,
    labelColor = AurisTheme.colors.text,
    iconColor = AurisTheme.colors.muted
)

@Composable
private fun advChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = AurisTheme.colors.divider,
    selectedBorderColor = AurisTheme.colors.amber,
    borderWidth = 1.dp,
    selectedBorderWidth = 1.dp
)

// ============================================================================
// CAMERA, STABILIZATION, SUBJECT TRACKING & PHOTO MOTION SHEET
// ============================================================================
@Composable
fun CameraTrackingToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Camera Stabilization & Lens Correction",
            style = MaterialTheme.typography.labelLarge,
            color = colors.amber
        )

        if (clip == null) {
            Text(
                text = "Select a video or photo clip on the timeline to configure stabilization, tracking, and lens correction.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Video Stabilization", style = MaterialTheme.typography.bodyMedium, color = colors.text)
            Switch(
                checked = clip.isStabilized,
                onCheckedChange = { enabled ->
                    viewModel.mutateSelectedClip(if (enabled) "Enabled Stabilization" else "Disabled Stabilization") {
                        it.copy(isStabilized = enabled)
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAmber,
                    checkedTrackColor = colors.amber,
                    uncheckedThumbColor = colors.muted,
                    uncheckedTrackColor = colors.surface2
                )
            )
        }

        if (clip.isStabilized) {
            Text(
                text = "Stabilization Strength: ${(clip.stabilizationStrength * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            Slider(
                value = clip.stabilizationStrength,
                onValueChange = { s ->
                    viewModel.mutateSelectedClip("Stabilizer strength ${(s * 100).toInt()}%") {
                        it.copy(stabilizationStrength = s)
                    }
                },
                valueRange = 0.1f..1.0f,
                colors = advSliderColors()
            )
        }

        Text("Motion, Subject & Face Tracking:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        val trackingTargets = listOf("None", "Motion", "Object", "Face", "Zoom Tracking", "Auto Reframe")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(trackingTargets) { target ->
                val selected = clip.trackingTarget == target
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.mutateSelectedClip("Set tracking mode: $target") {
                            it.copy(trackingTarget = target)
                        }
                    },
                    label = { Text(target) },
                    leadingIcon = { Icon(Icons.Outlined.CenterFocusStrong, null, modifier = Modifier.size(16.dp)) },
                    colors = advChipColors(),
                    border = advChipBorder(selected)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = clip.lensCorrection,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Lens / Fisheye Correction") {
                        it.copy(lensCorrection = !it.lensCorrection)
                    }
                },
                label = { Text("Lens / Fisheye Fix") },
                colors = advChipColors(),
                border = advChipBorder(clip.lensCorrection)
            )
            FilterChip(
                selected = clip.flickerRemoval,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Flicker Removal") {
                        it.copy(flickerRemoval = !it.flickerRemoval)
                    }
                },
                label = { Text("Flicker Removal") },
                colors = advChipColors(),
                border = advChipBorder(clip.flickerRemoval)
            )
            FilterChip(
                selected = clip.rollingShutterFix,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Rolling-Shutter Fix") {
                        it.copy(rollingShutterFix = !it.rollingShutterFix)
                    }
                },
                label = { Text("Rolling-Shutter") },
                colors = advChipColors(),
                border = advChipBorder(clip.rollingShutterFix)
            )
        }

        HorizontalDivider(color = colors.divider)
        Text("Photo Motion & Ken Burns Pan/Zoom:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        val photoMotions = listOf("None", "Zoom In", "Zoom Out", "Pan Left", "Pan Right", "Collage")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(photoMotions) { motion ->
                val selected = clip.photoMotionPreset == motion
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.mutateSelectedClip("Applied photo motion '$motion'") {
                            it.copy(photoMotionPreset = motion)
                        }
                    },
                    label = { Text(motion) },
                    colors = advChipColors(),
                    border = advChipBorder(selected)
                )
            }
        }

        Button(
            onClick = { viewModel.openBottomSheet(EditorBottomSheetType.ANIMATION) },
            shape = RoundedCornerShape(radius.button),
            colors = ButtonDefaults.buttonColors(containerColor = colors.surface2, contentColor = colors.text),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fine-Tune Tracked Keyframes")
        }
    }
}

// ============================================================================
// STICKERS, GEOMETRIC SHAPES & FREEHAND CANVAS DRAWING SHEET
// ============================================================================
@Composable
fun ShapesAndDrawingToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onDismissForCanvasDraw: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val drawTools = listOf("Brush", "Pen", "Eraser")
    val shapes = listOf("Rectangle", "Circle", "Line", "Arrow", "Star")
    val drawColors = listOf("#FFB020", "#FFFFFF", "#D23B2E", "#22B573", "#4C8DF6", "#8B5CF6")
    val stickers = listOf(
        "🔥 Trending Fire",
        "⚡ Flash Bolt",
        "🎬 Cinema Clapper",
        "🇰🇭 Cambodia Pride",
        "✨ Golden Sparkle",
        "🎵 Music Wave",
        "💎 Pro Badge",
        "➡️ Neon Arrow"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Freehand Drawing (Pen, Brush & Eraser)", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.isDrawingMode) "Canvas Draw Mode ACTIVE" else "Enable Draw on Video Canvas",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.isDrawingMode) colors.amber else colors.text
                )
                Text(
                    text = "Strokes on preview: ${state.drawingStrokes.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
            }
            Switch(
                checked = state.isDrawingMode,
                onCheckedChange = { enabled ->
                    viewModel.setDrawingMode(enabled)
                    if (enabled) onDismissForCanvasDraw()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAmber,
                    checkedTrackColor = colors.amber,
                    uncheckedThumbColor = colors.muted,
                    uncheckedTrackColor = colors.surface2
                ),
                modifier = Modifier.testTag("toggle_canvas_draw_mode")
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(drawTools) { tool ->
                val selected = state.activeDrawTool == tool
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setDrawingConfig(tool = tool) },
                    label = { Text(tool) },
                    leadingIcon = {
                        Icon(
                            if (tool == "Pen") Icons.Outlined.Create else Icons.Outlined.Brush,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = advChipColors(),
                    border = advChipBorder(selected)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(drawColors) { hex ->
                val swatch = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.White)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (state.activeDrawColorHex == hex) 3.dp else 1.dp,
                            color = if (state.activeDrawColorHex == hex) colors.text else colors.divider,
                            shape = CircleShape
                        )
                        .clickable { viewModel.setDrawingConfig(colorHex = hex) }
                )
            }
        }

        Text(
            text = "Brush / Stroke Size: ${state.activeDrawStrokeWidth.toInt()}dp",
            style = MaterialTheme.typography.bodySmall,
            color = colors.text
        )
        Slider(
            value = state.activeDrawStrokeWidth,
            onValueChange = { viewModel.setDrawingConfig(strokeWidth = it) },
            valueRange = 2f..22f,
            colors = advSliderColors()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.undoLastDrawingStroke() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Outlined.Undo, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Undo Stroke")
            }
            OutlinedButton(
                onClick = { viewModel.clearDrawingStrokes() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.ClearAll, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Clear All")
            }
        }

        HorizontalDivider(color = colors.divider)
        Text("Add Geometric Shape Overlay:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shapes) { shape ->
                OutlinedButton(
                    onClick = { viewModel.addQuickShapeStroke(shape) },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                ) {
                    Text("+ $shape")
                }
            }
        }

        HorizontalDivider(color = colors.divider)
        Text("Stickers & Cultural Badges:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(stickers) { sticker ->
                OutlinedButton(
                    onClick = {
                        viewModel.addTextClip(sticker, "Plus Jakarta Sans", "#FFFFFF", isSubtitle = false)
                    },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                ) {
                    Text(sticker)
                }
            }
        }
    }
}

// ============================================================================
// ADVANCED TIMELINE MANAGEMENT (Merge, Detach, Group, Markers, Proxy, History)
// ============================================================================
@Composable
fun TimelineAdvancedManagementBlock(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onRequestReplaceMedia: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var showHistory by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = colors.divider)
        Text("Clip & Project Management", style = MaterialTheme.typography.labelLarge, color = colors.amber)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.mergeSelectedClipWithNext() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.MergeType, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Merge Next")
            }
            OutlinedButton(
                onClick = { viewModel.cutSectionAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Cut Section")
            }
            OutlinedButton(
                onClick = { viewModel.detachAudioFromSelectedVideo() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.MusicNote, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Detach Audio")
            }
            OutlinedButton(
                onClick = { viewModel.addClipMarkerAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.PinDrop, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("+ Clip Marker")
            }
            OutlinedButton(
                onClick = onRequestReplaceMedia,
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Relink Media")
            }
        }

        // Multi-Select & Group / Ungroup + Proxy Media + History
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val selectedId = state.selectedClip?.id
            FilterChip(
                selected = selectedId != null && selectedId in state.selectedClipIds,
                onClick = { selectedId?.let { viewModel.toggleClipMultiSelect(it) } },
                label = { Text("Multi-Select (${state.selectedClipIds.size})") },
                colors = advChipColors(),
                border = advChipBorder(selectedId != null && selectedId in state.selectedClipIds)
            )
            OutlinedButton(
                onClick = {
                    if (state.selectedClip?.groupId != null) viewModel.ungroupSelectedClips()
                    else viewModel.groupSelectedClips()
                },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.GroupWork, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (state.selectedClip?.groupId != null) "Ungroup" else "Group Clips")
            }
            FilterChip(
                selected = state.useProxyMedia,
                onClick = { viewModel.toggleProxyMedia() },
                label = { Text("Proxy Media") },
                leadingIcon = { Icon(Icons.Outlined.Speed, null, modifier = Modifier.size(16.dp)) },
                colors = advChipColors(),
                border = advChipBorder(state.useProxyMedia)
            )
            FilterChip(
                selected = showHistory,
                onClick = { showHistory = !showHistory },
                label = { Text("History (${state.editingHistoryLog.size})") },
                leadingIcon = { Icon(Icons.Outlined.History, null, modifier = Modifier.size(16.dp)) },
                colors = advChipColors(),
                border = advChipBorder(showHistory)
            )
        }

        if (state.clipMarkers.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.clipMarkers, key = { it.id }) { marker ->
                    Surface(
                        color = colors.surface2,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.seekPlayhead(marker.timeMs) }
                    ) {
                        Text(
                            text = "⚑ ${marker.label} @ ${marker.timeMs / 1000f}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        if (showHistory) {
            Surface(
                color = colors.surface2,
                shape = RoundedCornerShape(radius.chip),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (state.editingHistoryLog.isEmpty()) {
                        Text("No timeline edits recorded yet.", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                    } else {
                        state.editingHistoryLog.take(8).forEachIndexed { idx, entry ->
                            Text(
                                text = "${idx + 1}. $entry",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.text
                            )
                        }
                    }
                }
            }
        }
    }
}
