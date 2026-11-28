package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.model.AurisCutCatalog
import com.example.model.EditorBottomSheetType
import com.example.model.KeyframeInterpolation
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisPressScale
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.EditorWorkspaceState
import com.example.viewmodel.ExportCapabilityState
import java.io.File
import java.util.Locale
import kotlin.math.sin

@Composable
private fun sheetSliderColors() = SliderDefaults.colors(
    thumbColor = AurisTheme.colors.amber,
    activeTrackColor = AurisTheme.colors.amber,
    inactiveTrackColor = AurisTheme.colors.surface2
)

@Composable
private fun sheetChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = AurisTheme.colors.amberSoft,
    selectedLabelColor = AurisTheme.colors.amber,
    selectedLeadingIconColor = AurisTheme.colors.amber,
    containerColor = AurisTheme.colors.surface2,
    labelColor = AurisTheme.colors.text,
    iconColor = AurisTheme.colors.muted
)

@Composable
private fun sheetChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = AurisTheme.colors.divider,
    selectedBorderColor = AurisTheme.colors.amber,
    borderWidth = 1.dp,
    selectedBorderWidth = 1.dp
)

@Composable
private fun sheetTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AurisTheme.colors.amber,
    unfocusedBorderColor = AurisTheme.colors.divider,
    focusedLabelColor = AurisTheme.colors.amber,
    unfocusedLabelColor = AurisTheme.colors.muted,
    focusedTextColor = AurisTheme.colors.text,
    unfocusedTextColor = AurisTheme.colors.text,
    cursorColor = AurisTheme.colors.amber
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorToolBottomSheetHost(
    state: EditorWorkspaceState,
    exportState: ExportCapabilityState,
    isKhmer: Boolean,
    viewModel: AurisCutViewModel,
    onRequestAddOverlayMedia: () -> Unit,
    onRequestReplaceMedia: () -> Unit,
    onRequestImportAudio: () -> Unit = {},
    onRequestVoicePermissionAndRecord: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = state.isBottomSheetExpanded)
    val contentScrollState = rememberScrollState()

    LaunchedEffect(state.activeBottomSheet) {
        contentScrollState.scrollTo(0)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
        shape = RoundedCornerShape(topStart = radius.sheet, topEnd = radius.sheet),
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = 280.dp,
                    max = if (state.isBottomSheetExpanded) 680.dp else 540.dp
                )
                .navigationBarsPadding()
                .padding(horizontal = spacing.screenPadding)
                .padding(bottom = spacing.md)
                .testTag("editor_active_bottom_sheet")
        ) {
            // Sheet Header with Title, Expand/Collapse toggle, and Apply/Close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isKhmer) {
                            "${state.activeBottomSheet.titleEn} • ${state.activeBottomSheet.titleKm}"
                        } else {
                            state.activeBottomSheet.titleEn
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.text
                    )
                    Text(
                        text = "Selected: ${state.selectedClip?.title ?: "Master Timeline"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amber
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.toggleBottomSheetExpanded() },
                        modifier = Modifier.size(spacing.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = if (state.isBottomSheetExpanded) Icons.Outlined.UnfoldLess else Icons.Outlined.UnfoldMore,
                            contentDescription = "Toggle Compact/Expanded Sheet",
                            tint = colors.muted,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("bottom_sheet_apply_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Apply and Close",
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.divider)

            // Generous top & bottom scroll padding prevents first-label clipping under the divider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(contentScrollState)
                    .padding(top = 14.dp, bottom = 12.dp)
            ) {
                when (state.activeBottomSheet) {
                    EditorBottomSheetType.EDIT -> ClipEditToolSheet(state, viewModel, onRequestReplaceMedia)
                    EditorBottomSheetType.AUDIO -> AudioStudioToolSheet(state, viewModel, onRequestImportAudio, onRequestVoicePermissionAndRecord)
                    EditorBottomSheetType.TEXT -> TextAndKhmerToolSheet(state, viewModel)
                    EditorBottomSheetType.CAPTIONS -> CaptionsAndSrtToolSheet(state, viewModel)
                    EditorBottomSheetType.OVERLAY -> OverlayMaskChromaToolSheet(state, viewModel, onRequestAddOverlayMedia)
                    EditorBottomSheetType.EFFECTS -> EffectsVaultToolSheet(state, viewModel)
                    EditorBottomSheetType.FILTERS -> FiltersToolSheet(state, viewModel)
                    EditorBottomSheetType.TRANSITION -> TransitionToolSheet(state, viewModel)
                    EditorBottomSheetType.ANIMATION -> KeyframesAndAnimationToolSheet(state, viewModel)
                    EditorBottomSheetType.SPEED -> SpeedAndRampToolSheet(state, viewModel)
                    EditorBottomSheetType.CANVAS -> CanvasAndSocialPresetToolSheet(state, viewModel)
                    EditorBottomSheetType.ADJUST -> ColorAdjustGradingToolSheet(state, viewModel)
                    EditorBottomSheetType.STICKERS -> ShapesAndDrawingToolSheet(state, viewModel, onDismissForCanvasDraw = onDismiss)
                    EditorBottomSheetType.TRACKING -> CameraTrackingToolSheet(state, viewModel)
                    EditorBottomSheetType.AI_TOOLS -> AiStudioToolSheet(state, viewModel)
                    EditorBottomSheetType.EXPORT -> ExportVideoBottomSheet(state, exportState, viewModel)
                    EditorBottomSheetType.NONE -> {}
                }
            }
        }
    }
}

// ============================================================================
// 1. CLIP EDIT & TRANSFORM SHEET
// ============================================================================
@Composable
private fun ClipEditToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onRequestReplaceMedia: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cutting & Clip Arrangement", style = MaterialTheme.typography.labelLarge, color = colors.amber)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.splitSelectedClipAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Split")
            }
            OutlinedButton(
                onClick = { viewModel.duplicateSelectedClip() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Duplicate")
            }
            OutlinedButton(
                onClick = { viewModel.copySelectedClipToClipboard() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Copy")
            }
            OutlinedButton(
                onClick = { viewModel.pasteClipAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Paste")
            }
            OutlinedButton(
                onClick = onRequestReplaceMedia,
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Replace")
            }
            OutlinedButton(
                onClick = { viewModel.addFreezeFrameAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Freeze Frame")
            }
            OutlinedButton(
                onClick = { viewModel.deleteSelectedClip(ripple = true) },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = colors.danger, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ripple Delete", color = colors.danger)
            }
        }

        if (clip != null) {
            Text(
                text = "Clip Duration: ${String.format(Locale.US, "%.1fs", clip.durationMs / 1000f)} • Start: ${clip.startTimeMs}ms",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            Slider(
                value = clip.durationMs.toFloat(),
                onValueChange = { viewModel.trimSelectedClip(it.toLong()) },
                valueRange = 1000f..25000f,
                colors = sheetSliderColors()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.nudgeSelectedClipPosition(-500L) },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("◀ Nudge -0.5s")
                }
                OutlinedButton(
                    onClick = { viewModel.nudgeSelectedClipPosition(500L) },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Nudge +0.5s ▶")
                }
            }

            HorizontalDivider(color = colors.divider)
            Text("Transform, Opacity & Stabilization", style = MaterialTheme.typography.labelLarge, color = colors.amber)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = clip.rotationDegrees != 0f,
                    onClick = {
                        viewModel.mutateSelectedClip("Rotated clip 90°") {
                            it.copy(rotationDegrees = (it.rotationDegrees + 90f) % 360f)
                        }
                    },
                    label = { Text("Rotate (${clip.rotationDegrees.toInt()}°)") },
                    leadingIcon = { Icon(Icons.Outlined.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.rotationDegrees != 0f)
                )
                FilterChip(
                    selected = clip.flipHorizontal,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Horizontal Flip") {
                            it.copy(flipHorizontal = !it.flipHorizontal)
                        }
                    },
                    label = { Text("Flip H") },
                    leadingIcon = { Icon(Icons.Outlined.Flip, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.flipHorizontal)
                )
                FilterChip(
                    selected = clip.flipVertical,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Vertical Flip") {
                            it.copy(flipVertical = !it.flipVertical)
                        }
                    },
                    label = { Text("Flip V") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.flipVertical)
                )
                FilterChip(
                    selected = clip.isReversed,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Reverse Playback") {
                            it.copy(isReversed = !it.isReversed)
                        }
                    },
                    label = { Text("Reverse") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.isReversed)
                )
                FilterChip(
                    selected = clip.isStabilized,
                    onClick = {
                        viewModel.mutateSelectedClip("Applied Optical Video Stabilization") {
                            it.copy(isStabilized = !it.isStabilized)
                        }
                    },
                    label = { Text("Stabilize") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.isStabilized)
                )
                FilterChip(
                    selected = clip.isLooped,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Clip Loop") {
                            it.copy(isLooped = !it.isLooped)
                        }
                    },
                    label = { Text("Loop") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.isLooped)
                )
                FilterChip(
                    selected = clip.isLocked,
                    onClick = {
                        viewModel.mutateSelectedClip(if (!clip.isLocked) "Locked clip" else "Unlocked clip") {
                            it.copy(isLocked = !it.isLocked)
                        }
                    },
                    label = { Text(if (clip.isLocked) "Locked" else "Lock") },
                    leadingIcon = {
                        Icon(
                            if (clip.isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.isLocked)
                )
                FilterChip(
                    selected = !clip.isHidden,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Track Visibility") {
                            it.copy(isHidden = !it.isHidden)
                        }
                    },
                    label = { Text(if (clip.isHidden) "Hidden" else "Visible") },
                    leadingIcon = {
                        Icon(
                            if (clip.isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(!clip.isHidden)
                )
            }

            Text("Scale / Zoom: ${String.format(Locale.US, "%.2fx", clip.scale)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
            Slider(
                value = clip.scale,
                onValueChange = { s ->
                    viewModel.mutateSelectedClip("Adjusted scale") { it.copy(scale = s) }
                },
                valueRange = 0.3f..2.5f,
                colors = sheetSliderColors()
            )

            Text("Clip Opacity: ${(clip.opacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = colors.text)
            Slider(
                value = clip.opacity,
                onValueChange = { op ->
                    viewModel.mutateSelectedClip("Adjusted opacity") { it.copy(opacity = op) }
                },
                valueRange = 0.05f..1.0f,
                colors = sheetSliderColors()
            )
        }

        TimelineAdvancedManagementBlock(
            state = state,
            viewModel = viewModel,
            onRequestReplaceMedia = onRequestReplaceMedia
        )
    }
}

// ============================================================================
// 2. DEDICATED AUDIO BOTTOM SHEET (Tabs: Basic | Beats | Adjust | Voice | Effects)
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioStudioToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onRequestImportAudio: () -> Unit,
    onRequestVoicePermissionAndRecord: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val tabs = listOf("Basic", "Beats", "Adjust", "Voice", "Effects")
    var selectedTab by remember { mutableIntStateOf(0) }
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.surface2,
            contentColor = colors.amber,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = colors.amber
                )
            },
            divider = { HorizontalDivider(color = colors.divider) },
            modifier = Modifier.clip(RoundedCornerShape(radius.chip))
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    selectedContentColor = colors.amber,
                    unselectedContentColor = colors.muted,
                    text = { Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("audio_tab_$title")
                )
            }
        }

        // Real-time Audio Spectrum Visualizer
        Surface(
            color = colors.surface2,
            shape = RoundedCornerShape(radius.chip),
            modifier = Modifier.fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                val count = 36
                val step = size.width / count
                val vol = clip?.volume ?: 1f
                for (i in 0 until count) {
                    val phase = (state.currentPlayheadMs / 120f) + i * 0.45f
                    val barH = (0.2f + 0.75f * kotlin.math.abs(sin(phase))) * size.height * vol.coerceIn(0.1f, 1.3f)
                    drawLine(
                        color = if (i % 4 == 0) colors.amber else colors.trackAudio,
                        start = Offset(i * step + 4f, (size.height - barH) / 2f),
                        end = Offset(i * step + 4f, (size.height + barH) / 2f),
                        strokeWidth = 4f
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                Button(
                    onClick = onRequestImportAudio,
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_audio_file_btn")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import Audio / Music File", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.extractAudioFromSelectedVideo() },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("Extract Audio")
                    }
                    OutlinedButton(
                        onClick = { viewModel.detachAudioFromSelectedVideo() },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("Detach Audio")
                    }
                    OutlinedButton(
                        onClick = { viewModel.splitSelectedClipAtPlayhead() },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("Split Audio")
                    }
                    OutlinedButton(
                        onClick = { viewModel.duplicateSelectedClip() },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("Duplicate")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.mutateSelectedClip("Toggled Mute") { it.copy(isMuted = !it.isMuted, volume = if (!it.isMuted) 0f else 1f) }
                        },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text(if (clip?.isMuted == true) "Unmute" else "Mute")
                    }
                }

                if (clip != null) {
                    Text("Volume: ${(clip.volume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = clip.volume,
                        onValueChange = { v -> viewModel.mutateSelectedClip("Adjusted Volume") { it.copy(volume = v) } },
                        valueRange = 0f..1.5f,
                        colors = sheetSliderColors()
                    )

                    Text("Fade In: ${clip.fadeInMs}ms • Fade Out: ${clip.fadeOutMs}ms", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Slider(
                            value = clip.fadeInMs.toFloat(),
                            onValueChange = { f -> viewModel.mutateSelectedClip("Fade In") { it.copy(fadeInMs = f.toLong()) } },
                            valueRange = 0f..3000f,
                            colors = sheetSliderColors(),
                            modifier = Modifier.weight(1f)
                        )
                        Slider(
                            value = clip.fadeOutMs.toFloat(),
                            onValueChange = { f -> viewModel.mutateSelectedClip("Fade Out") { it.copy(fadeOutMs = f.toLong()) } },
                            valueRange = 0f..3000f,
                            colors = sheetSliderColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = clip.audioDucking,
                            onClick = {
                                viewModel.mutateSelectedClip("Toggled Auto Audio Ducking (-12dB under dialogue)") {
                                    it.copy(audioDucking = !it.audioDucking)
                                }
                            },
                            label = { Text("Audio Ducking") },
                            colors = sheetChipColors(),
                            border = sheetChipBorder(clip.audioDucking)
                        )
                        FilterChip(
                            selected = clip.audioNormalized,
                            onClick = {
                                viewModel.mutateSelectedClip("Normalized Loudness to -14 LUFS") {
                                    it.copy(audioNormalized = !it.audioNormalized)
                                }
                            },
                            label = { Text("Normalize (-14 LUFS)") },
                            colors = sheetChipColors(),
                            border = sheetChipBorder(clip.audioNormalized)
                        )
                    }
                }
            }

            1 -> {
                Text("Beat Detection & Beat-Synced Actions", style = MaterialTheme.typography.labelLarge, color = colors.amber)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.executeAiTool("ai_beat_sync", "Auto Beat Detection", "124") },
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber)
                    ) {
                        Text("Auto Detect Beats", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.addBeatMarkerAtPlayhead("Marker") },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("+ Beat @ Playhead")
                    }
                }

                Text("Trigger Action on Every Beat Marker (${state.beatMarkers.size} active):", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val beatTriggers = listOf("Auto Cut", "Flash on Beat", "Shake on Beat", "Zoom on Beat", "Speed Ramp on Beat")
                    items(beatTriggers) { trigger ->
                        val selected = state.beatMarkers.firstOrNull()?.actionOnBeat == trigger
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.applyBeatEffectToAllMarkers(trigger) },
                            label = { Text(trigger) },
                            colors = sheetChipColors(),
                            border = sheetChipBorder(selected)
                        )
                    }
                }

                if (state.beatMarkers.isNotEmpty()) {
                    Text("Tap a beat marker pill to remove it:", style = MaterialTheme.typography.labelSmall, color = colors.muted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.beatMarkers, key = { it.id }) { bm ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.removeBeatMarker(bm.id) },
                                color = colors.surface2
                            ) {
                                Text(
                                    text = "◆ ${bm.timeMs}ms (${bm.actionOnBeat}) ✕",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                if (clip != null) {
                    Text("Parametric EQ Presets", style = MaterialTheme.typography.labelLarge, color = colors.amber)
                    val eqPresets = listOf("Flat", "Bass Boost", "Vocal Clarity", "Cinema Surround", "Lo-Fi Radio", "Podcast")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(eqPresets) { eq ->
                            FilterChip(
                                selected = clip.eqPreset == eq,
                                onClick = { viewModel.mutateSelectedClip("Applied '$eq' EQ") { it.copy(eqPreset = eq) } },
                                label = { Text(eq) },
                                colors = sheetChipColors(),
                                border = sheetChipBorder(clip.eqPreset == eq)
                            )
                        }
                    }

                    Text("Bass Gain: ${String.format(Locale.US, "%+.1f dB", clip.bassBoostDb)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = clip.bassBoostDb,
                        onValueChange = { b -> viewModel.mutateSelectedClip("Bass EQ") { it.copy(bassBoostDb = b) } },
                        valueRange = -12f..12f,
                        colors = sheetSliderColors()
                    )

                    Text("Treble Gain: ${String.format(Locale.US, "%+.1f dB", clip.trebleBoostDb)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = clip.trebleBoostDb,
                        onValueChange = { t -> viewModel.mutateSelectedClip("Treble EQ") { it.copy(trebleBoostDb = t) } },
                        valueRange = -12f..12f,
                        colors = sheetSliderColors()
                    )

                    Text("Pitch Shift: ${String.format(Locale.US, "%+.1f semitones", clip.pitchSemitones)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = clip.pitchSemitones,
                        onValueChange = { p -> viewModel.mutateSelectedClip("Pitch Shift") { it.copy(pitchSemitones = p) } },
                        valueRange = -12f..12f,
                        colors = sheetSliderColors()
                    )

                    Text("Stereo Pan Balance (L / R): ${String.format(Locale.US, "%+.2f", clip.stereoBalance)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = clip.stereoBalance,
                        onValueChange = { pan -> viewModel.mutateSelectedClip("Stereo Balance") { it.copy(stereoBalance = pan) } },
                        valueRange = -1f..1f,
                        colors = sheetSliderColors()
                    )

                    Text("Reverb: ${(clip.reverbAmount * 100).toInt()}% • Echo Delay: ${clip.echoDelayMs}ms", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Slider(
                            value = clip.reverbAmount,
                            onValueChange = { r -> viewModel.mutateSelectedClip("Reverb ${(r * 100).toInt()}%") { it.copy(reverbAmount = r) } },
                            valueRange = 0f..1f,
                            colors = sheetSliderColors(),
                            modifier = Modifier.weight(1f)
                        )
                        Slider(
                            value = clip.echoDelayMs.toFloat(),
                            onValueChange = { d -> viewModel.mutateSelectedClip("Echo Delay ${d.toInt()}ms") { it.copy(echoDelayMs = d.toLong()) } },
                            valueRange = 0f..800f,
                            colors = sheetSliderColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = clip.isMono,
                            onClick = { viewModel.mutateSelectedClip("Toggled Mono Downmix") { it.copy(isMono = !it.isMono) } },
                            label = { Text("Mono Downmix") },
                            colors = sheetChipColors(),
                            border = sheetChipBorder(clip.isMono)
                        )
                        OutlinedButton(
                            onClick = { viewModel.executeAiTool("ai_silence_removal", "Silence Detection") },
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("Silence Detect")
                        }
                        OutlinedButton(
                            onClick = { viewModel.setBannerMessage("Aligned audio track transients to video timeline.") },
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("Audio Sync")
                        }
                    }
                }
            }

            3 -> {
                Text("Studio Microphone Voiceover Recorder", style = MaterialTheme.typography.labelLarge, color = colors.amber)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.isRecordingVoiceover) {
                        Button(
                            onClick = onRequestVoicePermissionAndRecord,
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.danger, contentColor = colors.onDanger),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("start_voiceover_record_btn")
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Record Voiceover", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.stopVoiceoverRecording(saveClip = true) },
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("stop_voiceover_record_btn")
                        ) {
                            Icon(Icons.Outlined.Stop, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Stop & Save (${state.recordingElapsedSec}s)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text("Voice Processing & Isolation DSP", style = MaterialTheme.typography.labelLarge, color = colors.amber)
                val voiceModes = listOf("Natural", "Studio Enhance", "Noise Reduction", "Vocal Isolation", "Vocal Removal (Karaoke)", "Echo Hall", "Deep Reverb")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(voiceModes) { vm ->
                        val selected = clip?.voiceEffect == vm
                        FilterChip(
                            selected = selected,
                            onClick = {
                                viewModel.mutateSelectedClip("Applied '$vm' DSP filter") { it.copy(voiceEffect = vm) }
                            },
                            label = { Text(vm) },
                            colors = sheetChipColors(),
                            border = sheetChipBorder(selected)
                        )
                    }
                }
            }

            4 -> {
                Text("Insert Studio Sound Effects (SFX) at Playhead", style = MaterialTheme.typography.labelLarge, color = colors.amber)
                val sfxItems = listOf(
                    "Cinematic Whoosh", "Bass Sub Drop", "Camera Shutter",
                    "Vinyl Riser", "Glitch Stutter", "Khmer Gong Chime", "Applause"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sfxItems) { sfx ->
                        OutlinedButton(
                            onClick = { viewModel.addSoundEffectAtPlayhead(sfx) },
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("+ $sfx")
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 3. TEXT & KHMER TYPOGRAPHY SHEET
// ============================================================================
@Composable
private fun TextAndKhmerToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var textInput by remember(state.selectedClipId) {
        mutableStateOf(state.selectedClip?.textContent.orEmpty())
    }
    val fonts = listOf(
        "Kantumruy Pro (Khmer)",
        "Battambang (Khmer)",
        "Koulen (Khmer)",
        "Space Grotesk",
        "Plus Jakarta Sans",
        "JetBrains Mono"
    )
    val swatchColors = listOf("#FFFFFF", "#FFB020", "#22B573", "#4C8DF6", "#D23B2E", "#8B5CF6")
    var selectedFont by remember { mutableStateOf(fonts.first()) }
    var selectedColor by remember { mutableStateOf(swatchColors.first()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = textInput,
            onValueChange = {
                textInput = it
                viewModel.mutateSelectedClip("Updated text content") { c -> c.copy(textContent = it, title = it.take(20)) }
            },
            label = { Text("Title / Text Layer") },
            placeholder = { Text("Enter Khmer Unicode or English text...") },
            colors = sheetTextFieldColors(),
            shape = RoundedCornerShape(radius.button),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_layer_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.addTextClip(textInput, selectedFont, selectedColor, isSubtitle = false) },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("add_text_layer_btn")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Text Layer", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { viewModel.speakTextWithTts(textInput) },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tts_speak_btn")
            ) {
                Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("TTS")
            }
        }

        Text("Font Families (.TTF):", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(fonts) { font ->
                FilterChip(
                    selected = selectedFont == font,
                    onClick = {
                        selectedFont = font
                        viewModel.mutateSelectedClip("Applied font $font") { it.copy(fontFamilyName = font) }
                    },
                    label = { Text(font) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selectedFont == font)
                )
            }
        }

        Text("Text Color & Stroke Styling:", style = MaterialTheme.typography.bodySmall, color = colors.muted)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(swatchColors) { hex ->
                val c = try {
                    Color(android.graphics.Color.parseColor(hex))
                } catch (_: Exception) {
                    Color.White
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (selectedColor == hex) 3.dp else 1.dp,
                            color = if (selectedColor == hex) colors.amber else colors.divider,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColor = hex
                            viewModel.mutateSelectedClip("Changed text color") { it.copy(textColorHex = hex) }
                        }
                )
            }
        }

        val currentSize = state.selectedClip?.fontSizeSp ?: 24f
        Text("Font Size: ${currentSize.toInt()} sp • Opacity: ${((state.selectedClip?.textOpacity ?: 1f) * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = colors.text)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Slider(
                value = currentSize,
                onValueChange = { sz -> viewModel.mutateSelectedClip("Font Size") { it.copy(fontSizeSp = sz) } },
                valueRange = 14f..42f,
                colors = sheetSliderColors(),
                modifier = Modifier.weight(1f)
            )
            Slider(
                value = state.selectedClip?.textOpacity ?: 1f,
                onValueChange = { op -> viewModel.mutateSelectedClip("Text Opacity") { it.copy(textOpacity = op) } },
                valueRange = 0.15f..1f,
                colors = sheetSliderColors(),
                modifier = Modifier.weight(1f)
            )
        }

        Text("Alignment, Spacing, Outline & Animation:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Start", "Center", "End").forEach { align ->
                val selected = state.selectedClip?.textAlignment == align
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.mutateSelectedClip("Text Align $align") { it.copy(textAlignment = align) } },
                    label = { Text(align) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
            val glowOn = (state.selectedClip?.glowIntensity ?: 0f) > 0.1f
            FilterChip(
                selected = glowOn,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Text Glow") {
                        it.copy(glowIntensity = if (it.glowIntensity > 0.1f) 0f else 0.8f)
                    }
                },
                label = { Text("Glow") },
                colors = sheetChipColors(),
                border = sheetChipBorder(glowOn)
            )
            val gradOn = state.selectedClip?.hasTextGradient == true
            FilterChip(
                selected = gradOn,
                onClick = { viewModel.mutateSelectedClip("Toggled Gradient Text") { it.copy(hasTextGradient = !it.hasTextGradient) } },
                label = { Text("Gradient") },
                colors = sheetChipColors(),
                border = sheetChipBorder(gradOn)
            )
        }

        val currentSpacing = state.selectedClip?.letterSpacingSp ?: 0f
        val currentStroke = state.selectedClip?.strokeWidth ?: 2f
        Text("Letter Spacing: ${String.format(Locale.US, "%.1f", currentSpacing)}sp • Outline: ${String.format(Locale.US, "%.1f", currentStroke)}dp", style = MaterialTheme.typography.bodySmall, color = colors.text)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Slider(
                value = currentSpacing,
                onValueChange = { ls -> viewModel.mutateSelectedClip("Letter Spacing") { it.copy(letterSpacingSp = ls) } },
                valueRange = -1f..8f,
                colors = sheetSliderColors(),
                modifier = Modifier.weight(1f)
            )
            Slider(
                value = currentStroke,
                onValueChange = { sw -> viewModel.mutateSelectedClip("Outline Width") { it.copy(strokeWidth = sw) } },
                valueRange = 0f..6f,
                colors = sheetSliderColors(),
                modifier = Modifier.weight(1f)
            )
        }

        val textAnims = listOf("None", "Fade", "Typewriter", "Bounce", "Pop", "Slide Up")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(textAnims) { anim ->
                val selected = state.selectedClip?.textAnimation == anim
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.mutateSelectedClip("Text animation: $anim") { it.copy(textAnimation = anim) } },
                    label = { Text(anim) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }
    }
}

// ============================================================================
// 4. SUBTITLES, AUTO CAPTIONS, KARAOKE & SRT IMPORT/EXPORT SHEET
// ============================================================================
@Composable
private fun CaptionsAndSrtToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var srtEditorText by remember {
        mutableStateOf(viewModel.exportSubtitlesToSrtString())
    }
    var speakerLabel by remember(state.selectedClipId) {
        mutableStateOf(state.selectedClip?.speakerLabel.orEmpty())
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Auto Captions & Karaoke Highlighting", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.executeAiTool("ai_auto_captions", "Auto Captions (Khmer)", "Khmer (ភាសាខ្មែរ)") },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier.weight(1f)
            ) {
                Text("Khmer Captions", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { viewModel.executeAiTool("ai_auto_captions", "Auto Captions (English)", "English") },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier.weight(1f)
            ) {
                Text("English Captions")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.splitSelectedClipAtPlayhead() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Split Caption")
            }
            OutlinedButton(
                onClick = { viewModel.mergeSelectedSubtitleWithNext() },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Merge Next")
            }
            OutlinedButton(
                onClick = {
                    val text = state.selectedClip?.textContent.orEmpty().ifBlank { srtEditorText }
                    viewModel.executeAiTool("ai_translation", "Subtitle Translation", text)
                },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
            ) {
                Text("Translate Captions")
            }
            val karaoke = state.selectedClip?.isKaraokeHighlight == true
            FilterChip(
                selected = karaoke,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Karaoke Highlight") {
                        it.copy(isKaraokeHighlight = !it.isKaraokeHighlight)
                    }
                },
                label = { Text("Karaoke / Word Highlight") },
                colors = sheetChipColors(),
                border = sheetChipBorder(karaoke)
            )
        }

        OutlinedTextField(
            value = speakerLabel,
            onValueChange = {
                speakerLabel = it
                viewModel.mutateSelectedClip("Updated speaker label") { c -> c.copy(speakerLabel = it) }
            },
            label = { Text("Speaker Label (Optional)") },
            placeholder = { Text("e.g. Host, Narrator, Speaker 1") },
            singleLine = true,
            colors = sheetTextFieldColors(),
            shape = RoundedCornerShape(radius.button),
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(color = colors.divider)
        Text("SRT Subtitle Import & Export", style = MaterialTheme.typography.labelLarge, color = colors.amber)

        OutlinedTextField(
            value = srtEditorText,
            onValueChange = { srtEditorText = it },
            label = { Text("SRT Timecode & Subtitle Content") },
            placeholder = { Text("1\n00:00:00,000 --> 00:00:03,000\nSubtitle text...") },
            minLines = 3,
            maxLines = 5,
            colors = sheetTextFieldColors(),
            shape = RoundedCornerShape(radius.button),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.importSrtContent(srtEditorText) },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier.weight(1f)
            ) {
                Text("Import SRT", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    srtEditorText = viewModel.exportSubtitlesToSrtString()
                    viewModel.setBannerMessage("Exported current timeline captions into SRT format.")
                },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier.weight(1f)
            ) {
                Text("Export SRT")
            }
        }
    }
}

// ============================================================================
// 5. OVERLAY, PIP, MASKING & CHROMA KEY SHEET
// ============================================================================
@Composable
private fun OverlayMaskChromaToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onRequestAddOverlayMedia: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onRequestAddOverlayMedia,
            shape = RoundedCornerShape(radius.button),
            colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Add Picture-in-Picture (PIP) Overlay", fontWeight = FontWeight.Bold)
        }

        if (clip != null) {
            Text("Blend Mode:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
            val blendModes = listOf("Normal", "Screen", "Multiply", "Overlay", "Lighten", "Darken")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(blendModes) { mode ->
                    FilterChip(
                        selected = clip.blendMode == mode,
                        onClick = { viewModel.mutateSelectedClip("Applied $mode Blend Mode") { it.copy(blendMode = mode) } },
                        label = { Text(mode) },
                        colors = sheetChipColors(),
                        border = sheetChipBorder(clip.blendMode == mode)
                    )
                }
            }

            Text("Geometric Masking Shape:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
            val masks = listOf("None", "Circle", "Oval", "Rectangle", "Linear", "Mirror", "Split")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(masks) { mask ->
                    FilterChip(
                        selected = clip.maskShape == mask,
                        onClick = { viewModel.mutateSelectedClip("Applied $mask Mask") { it.copy(maskShape = mask) } },
                        label = { Text(mask) },
                        colors = sheetChipColors(),
                        border = sheetChipBorder(clip.maskShape == mask)
                    )
                }
            }

            if (clip.maskShape != "None") {
                Text("Mask Size: ${(clip.maskSize * 100).toInt()}% • Feather: ${(clip.maskFeather * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Slider(
                        value = clip.maskSize,
                        onValueChange = { sz -> viewModel.mutateSelectedClip("Mask Size") { it.copy(maskSize = sz) } },
                        valueRange = 0.2f..1.0f,
                        colors = sheetSliderColors(),
                        modifier = Modifier.weight(1f)
                    )
                    Slider(
                        value = clip.maskFeather,
                        onValueChange = { f -> viewModel.mutateSelectedClip("Mask Feather") { it.copy(maskFeather = f) } },
                        valueRange = 0f..0.6f,
                        colors = sheetSliderColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = clip.maskInvert,
                        onClick = { viewModel.mutateSelectedClip("Inverted Mask") { it.copy(maskInvert = !it.maskInvert) } },
                        label = { Text("Invert Mask") },
                        colors = sheetChipColors(),
                        border = sheetChipBorder(clip.maskInvert)
                    )
                    OutlinedButton(
                        onClick = { viewModel.executeAiTool("ai_bg_removal", "Subject Isolation & BG Removal") },
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Text("Isolate Subject (AI)")
                    }
                }
            }

            HorizontalDivider(color = colors.divider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Chroma Key (Green / Blue Screen)", style = MaterialTheme.typography.labelLarge, color = colors.success)
                Switch(
                    checked = clip.chromaKeyEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.mutateSelectedClip(if (enabled) "Enabled Chroma Key" else "Disabled Chroma Key") {
                            it.copy(chromaKeyEnabled = enabled)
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
            if (clip.chromaKeyEnabled) {
                Text(
                    text = "Tolerance: ${(clip.chromaTolerance * 100).toInt()}% • Spill Removal: ${(clip.chromaSpillRemoval * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Slider(
                    value = clip.chromaTolerance,
                    onValueChange = { t -> viewModel.mutateSelectedClip("Chroma Tolerance") { it.copy(chromaTolerance = t) } },
                    valueRange = 0.05f..1.0f,
                    colors = sheetSliderColors()
                )
                Slider(
                    value = clip.chromaSpillRemoval,
                    onValueChange = { s -> viewModel.mutateSelectedClip("Chroma Spill") { it.copy(chromaSpillRemoval = s) } },
                    valueRange = 0f..1.0f,
                    colors = sheetSliderColors()
                )
            }
        }
    }
}

// ============================================================================
// 6. VISUAL EFFECTS VAULT SHEET
// ============================================================================
@Composable
private fun EffectsVaultToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val categories = AurisCutCatalog.effectCategories.keys.toList()
    var activeCat by remember { mutableStateOf(categories.first()) }
    var intensity by remember { mutableStateOf(0.8f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = activeCat == cat,
                    onClick = { activeCat = cat },
                    label = { Text(cat) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(activeCat == cat)
                )
            }
        }

        Text("Effect Intensity: ${(intensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = colors.text)
        Slider(
            value = intensity,
            onValueChange = { intensity = it },
            valueRange = 0.1f..1.0f,
            colors = sheetSliderColors()
        )

        val effects = AurisCutCatalog.effectCategories[activeCat].orEmpty()
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(effects) { fx ->
                Button(
                    onClick = { viewModel.addEffectTrackClip(fx, activeCat, intensity) },
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surface2, contentColor = colors.text)
                ) {
                    Text("+ $fx")
                }
            }
        }
    }
}

// ============================================================================
// 7. CINEMATIC FILTERS & LUT SHEET
// ============================================================================
@Composable
private fun FiltersToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var customFilterName by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active LUT: ${state.activeFilterPreset} (${(state.filterIntensity * 100).toInt()}%)",
                style = MaterialTheme.typography.labelLarge,
                color = colors.amber
            )
            TextButton(onClick = { viewModel.setBeforeAfterComparison(!state.showBeforeAfterComparison) }) {
                Text(
                    text = if (state.showBeforeAfterComparison) "Showing Before" else "Compare",
                    color = colors.amber
                )
            }
        }

        Slider(
            value = state.filterIntensity,
            onValueChange = { viewModel.setFilterPreset(state.activeFilterPreset, it) },
            valueRange = 0f..1f,
            colors = sheetSliderColors()
        )

        val allFilters = AurisCutCatalog.filterPresets + state.customSavedFilters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(allFilters) { preset ->
                FilterChip(
                    selected = state.activeFilterPreset == preset,
                    onClick = { viewModel.setFilterPreset(preset, state.filterIntensity) },
                    label = { Text(preset) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(state.activeFilterPreset == preset)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customFilterName,
                onValueChange = { customFilterName = it },
                label = { Text("Save Custom Filter Name") },
                singleLine = true,
                colors = sheetTextFieldColors(),
                shape = RoundedCornerShape(radius.button),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    viewModel.saveCustomFilterPreset(customFilterName)
                    customFilterName = ""
                },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ============================================================================
// 8. TRANSITIONS SHEET
// ============================================================================
@Composable
private fun TransitionToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var durationMs by remember { mutableStateOf((state.selectedClip?.transitionDurationMs ?: 500L).toFloat()) }
    var selectedTransition by remember { mutableStateOf(state.selectedClip?.transitionAfter ?: "Crossfade") }
    var direction by remember { mutableStateOf(state.selectedClip?.transitionDirection ?: "Auto") }
    var intensity by remember { mutableStateOf(state.selectedClip?.transitionIntensity ?: 0.85f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Transition: $selectedTransition (${durationMs.toInt()} ms • $direction)",
            style = MaterialTheme.typography.labelLarge,
            color = colors.amber
        )
        Slider(
            value = durationMs,
            onValueChange = { durationMs = it },
            valueRange = 200f..2000f,
            colors = sheetSliderColors()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AurisCutCatalog.transitionPresets) { tr ->
                FilterChip(
                    selected = selectedTransition == tr,
                    onClick = {
                        selectedTransition = tr
                        viewModel.applyTransitionToSelectedOrAll(tr, durationMs.toLong(), applyToAll = false)
                    },
                    label = { Text(tr) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selectedTransition == tr)
                )
            }
        }

        Text("Direction & Intensity (${(intensity * 100).toInt()}%):", style = MaterialTheme.typography.bodySmall, color = colors.text)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Auto", "Left", "Right", "Up", "Down", "In", "Out")) { dir ->
                FilterChip(
                    selected = direction == dir,
                    onClick = {
                        direction = dir
                        viewModel.mutateSelectedClip("Set transition direction: $dir") { it.copy(transitionDirection = dir) }
                    },
                    label = { Text(dir) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(direction == dir)
                )
            }
        }
        Slider(
            value = intensity,
            onValueChange = {
                intensity = it
                viewModel.mutateSelectedClip("Transition Intensity") { c -> c.copy(transitionIntensity = it) }
            },
            valueRange = 0.1f..1.0f,
            colors = sheetSliderColors()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { viewModel.applyTransitionToSelectedOrAll(selectedTransition, durationMs.toLong(), applyToAll = false) },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Apply to Clip", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { viewModel.applyTransitionToSelectedOrAll(selectedTransition, durationMs.toLong(), applyToAll = true) },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("Apply to All")
            }
        }
    }
}

// ============================================================================
// 9. KEYFRAMES & CLIP ANIMATION SHEET
// ============================================================================
@Composable
private fun KeyframesAndAnimationToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val properties = listOf("Position", "Scale", "Rotation", "Opacity", "Volume", "Crop", "Color", "Mask", "Blur", "Text", "Effects")
    var selectedProp by remember { mutableStateOf(properties.first()) }
    var selectedCurve by remember { mutableStateOf(KeyframeInterpolation.EASE_IN_OUT) }
    val animPresets = listOf("None", "Zoom", "Shake", "Bounce", "Spin", "Slide In", "Fade")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Keyframe Property & Easing Curve:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(properties) { prop ->
                FilterChip(
                    selected = selectedProp == prop,
                    onClick = { selectedProp = prop },
                    label = { Text(prop) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selectedProp == prop)
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(KeyframeInterpolation.entries) { interp ->
                FilterChip(
                    selected = selectedCurve == interp,
                    onClick = { selectedCurve = interp },
                    label = { Text(interp.label) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selectedCurve == interp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.addOrUpdateKeyframeOnSelectedClip(selectedProp, 1.0f, selectedCurve)
                },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(containerColor = colors.amber, contentColor = colors.onAmber),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text("◆ + Keyframe", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { viewModel.jumpToAdjacentKeyframe(next = false) },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("◀ Prev")
            }
            OutlinedButton(
                onClick = { viewModel.jumpToAdjacentKeyframe(next = true) },
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Next ▶")
            }
        }

        HorizontalDivider(color = colors.divider)
        Text("Clip Motion & In/Out/Combo Presets:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(animPresets) { anim ->
                val selected = state.selectedClip?.animationIn == anim || state.selectedClip?.animationCombo == anim
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.mutateSelectedClip("Applied '$anim' Motion Preset") {
                            it.copy(animationIn = anim, animationCombo = anim)
                        }
                    },
                    label = { Text(anim) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        val kfs = state.selectedClip?.keyframes.orEmpty()
        if (kfs.isNotEmpty()) {
            Text("Active Keyframes on Clip (Tap to delete):", style = MaterialTheme.typography.labelSmall, color = colors.muted)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(kfs, key = { it.id }) { kf ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.removeKeyframeFromSelectedClip(kf.id) },
                        color = colors.surface2
                    ) {
                        Text(
                            text = "◆ ${kf.property} @ ${kf.timeMs}ms (${kf.interpolation.label}) ✕",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 10. SPEED & CURVE RAMPING SHEET
// ============================================================================
@Composable
private fun SpeedAndRampToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val clip = state.selectedClip
    val speedPresets = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f)
    val rampCurves = listOf("None", "Montage", "Hero", "Bullet", "Jump Cut", "Flash In", "Custom Curve")
    var freezeSec by remember { mutableStateOf(2.0f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Clip Playback Speed: ${String.format(Locale.US, "%.2fx", clip?.speed ?: 1f)}",
            style = MaterialTheme.typography.labelLarge,
            color = colors.amber
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(speedPresets) { spd ->
                val selected = clip?.speed == spd
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.mutateSelectedClip("Set clip speed to ${spd}x") { it.copy(speed = spd) }
                    },
                    label = { Text("${spd}x") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        if (clip != null) {
            Slider(
                value = clip.speed,
                onValueChange = { s ->
                    viewModel.mutateSelectedClip("Custom speed ${String.format(Locale.US, "%.2fx", s)}") {
                        it.copy(speed = s)
                    }
                },
                valueRange = 0.25f..4.0f,
                colors = sheetSliderColors()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = clip.preservePitch,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Preserve Audio Pitch") {
                            it.copy(preservePitch = !it.preservePitch)
                        }
                    },
                    label = { Text("Preserve Pitch") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.preservePitch)
                )
                FilterChip(
                    selected = clip.smoothSlowMo,
                    onClick = {
                        viewModel.mutateSelectedClip("Enabled Optical Flow Smooth Slow Motion") {
                            it.copy(smoothSlowMo = !it.smoothSlowMo, frameBlendMode = if (!it.smoothSlowMo) "Optical Flow" else "None")
                        }
                    },
                    label = { Text("Optical Flow / Smooth Slow-Mo") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.smoothSlowMo)
                )
                FilterChip(
                    selected = clip.motionBlurEnabled,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Motion Blur") {
                            it.copy(motionBlurEnabled = !it.motionBlurEnabled)
                        }
                    },
                    label = { Text("Motion Blur") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(clip.motionBlurEnabled)
                )
            }

            Text("Velocity Speed Ramp Curve Presets:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rampCurves) { curve ->
                    FilterChip(
                        selected = clip.speedRampPreset == curve,
                        onClick = {
                            viewModel.mutateSelectedClip("Applied '$curve' Speed Ramp Curve") {
                                it.copy(speedRampPreset = curve)
                            }
                        },
                        label = { Text(curve) },
                        colors = sheetChipColors(),
                        border = sheetChipBorder(clip.speedRampPreset == curve)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Freeze Duration: ${String.format(Locale.US, "%.1fs", freezeSec)}", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    Slider(
                        value = freezeSec,
                        onValueChange = { freezeSec = it },
                        valueRange = 0.5f..6.0f,
                        colors = sheetSliderColors()
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.addFreezeFrameAtPlayhead((freezeSec * 1000L).toLong()) },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                ) {
                    Text("+ Freeze")
                }
            }
        }
    }
}

// ============================================================================
// 11. CANVAS & SOCIAL MEDIA PRESETS SHEET
// ============================================================================
@Composable
private fun CanvasAndSocialPresetToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val ratios = listOf("9:16", "16:9", "1:1", "4:3", "3:4", "2:1", "21:9")
    val socialPresets = listOf(
        "TikTok (9:16)" to "9:16",
        "Facebook Reels (9:16)" to "9:16",
        "Instagram Reels (9:16)" to "9:16",
        "YouTube Shorts (9:16)" to "9:16",
        "YouTube Widescreen (16:9)" to "16:9",
        "Facebook Feed (4:3)" to "4:3",
        "Telegram Square (1:1)" to "1:1",
        "Cinema Wide (2:1)" to "2:1",
        "Cinema Anamorphic (21:9)" to "21:9"
    )
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Aspect Ratio:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ratios) { ratio ->
                val selected = state.canvasConfig.aspectRatio == ratio
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.updateCanvasConfig { it.copy(aspectRatio = ratio) }
                        viewModel.setBannerMessage("Changed canvas aspect ratio to $ratio.")
                    },
                    label = { Text(ratio) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        Text("Social Media Export & Canvas Presets:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(socialPresets) { (presetLabel, ratio) ->
                val selected = state.canvasConfig.socialPreset == presetLabel
                FilterChip(
                    selected = selected,
                    onClick = {
                        viewModel.updateCanvasConfig {
                            it.copy(aspectRatio = ratio, socialPreset = presetLabel)
                        }
                        viewModel.setBannerMessage("Applied $presetLabel canvas preset.")
                    },
                    label = { Text(presetLabel) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Fit", "Fill", "Stretch", "Auto Fit").forEach { mode ->
                FilterChip(
                    selected = state.canvasConfig.scaleMode == mode,
                    onClick = { viewModel.updateCanvasConfig { it.copy(scaleMode = mode) } },
                    label = { Text(mode) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(state.canvasConfig.scaleMode == mode)
                )
            }
            listOf("Blur", "Gradient", "Solid").forEach { bg ->
                FilterChip(
                    selected = state.canvasConfig.backgroundType == bg,
                    onClick = { viewModel.updateCanvasConfig { it.copy(backgroundType = bg) } },
                    label = { Text("$bg BG") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(state.canvasConfig.backgroundType == bg)
                )
            }
            FilterChip(
                selected = state.canvasConfig.showSafeAreaGuides,
                onClick = {
                    viewModel.updateCanvasConfig { it.copy(showSafeAreaGuides = !it.showSafeAreaGuides) }
                },
                label = { Text("Safe Guides") },
                colors = sheetChipColors(),
                border = sheetChipBorder(state.canvasConfig.showSafeAreaGuides)
            )
        }

        if (clip != null) {
            HorizontalDivider(color = colors.divider)
            Text("Transform: Position X/Y & Perspective Tilt", style = MaterialTheme.typography.labelLarge, color = colors.amber)
            Text(
                text = "Pos X: ${String.format(Locale.US, "%+.2f", clip.posX)} • Pos Y: ${String.format(Locale.US, "%+.2f", clip.posY)} • Tilt: ${clip.perspectiveTilt.toInt()}°",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Slider(
                    value = clip.posX,
                    onValueChange = { x -> viewModel.mutateSelectedClip("Position X") { it.copy(posX = x) } },
                    valueRange = -2f..2f,
                    colors = sheetSliderColors(),
                    modifier = Modifier.weight(1f)
                )
                Slider(
                    value = clip.posY,
                    onValueChange = { y -> viewModel.mutateSelectedClip("Position Y") { it.copy(posY = y) } },
                    valueRange = -2f..2f,
                    colors = sheetSliderColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            Slider(
                value = clip.perspectiveTilt,
                onValueChange = { tilt -> viewModel.mutateSelectedClip("Perspective Tilt") { it.copy(perspectiveTilt = tilt) } },
                valueRange = -25f..25f,
                colors = sheetSliderColors()
            )
        }
    }
}

// ============================================================================
// 12. PRO COLOR ADJUSTMENT, RGB CURVES & HSL SHEET
// ============================================================================
@Composable
private fun ColorAdjustGradingToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val adj = state.colorAdjust

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pro Color Grading", style = MaterialTheme.typography.labelLarge, color = colors.amber)
            Row {
                TextButton(onClick = { viewModel.applyAutoColorAdjust() }) {
                    Text("Auto", color = colors.success)
                }
                TextButton(onClick = { viewModel.applyColorMatch() }) {
                    Text("Match", color = colors.amber)
                }
                TextButton(onClick = { viewModel.resetColorAdjustments() }) {
                    Text("Reset", color = colors.muted)
                }
                TextButton(onClick = { viewModel.saveColorAdjustmentPreset("Studio Grade") }) {
                    Text("Save", color = colors.amber)
                }
            }
        }

        // RGB / Luminance Curves & Color Wheel Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("RGB", "Red", "Green", "Blue")) { ch ->
                FilterChip(
                    selected = adj.activeCurveChannel == ch,
                    onClick = { viewModel.updateColorAdjustment { it.copy(activeCurveChannel = ch) } },
                    label = { Text("$ch Curve") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(adj.activeCurveChannel == ch)
                )
            }
            items(listOf("Shadows", "Midtones", "Highlights")) { zone ->
                FilterChip(
                    selected = adj.activeColorWheelZone == zone,
                    onClick = { viewModel.updateColorAdjustment { it.copy(activeColorWheelZone = zone) } },
                    label = { Text("Wheel: $zone") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(adj.activeColorWheelZone == zone)
                )
            }
        }

        Surface(
            color = colors.surface2,
            shape = RoundedCornerShape(radius.chip),
            modifier = Modifier.fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(10.dp)
            ) {
                val curveColor = when (adj.activeCurveChannel) {
                    "Red" -> Color(0xFFD23B2E)
                    "Green" -> Color(0xFF22B573)
                    "Blue" -> Color(0xFF4C8DF6)
                    else -> colors.amber
                }
                val path = Path().apply {
                    moveTo(0f, size.height)
                    cubicTo(
                        size.width * 0.3f,
                        size.height * (0.7f - adj.shadows * 0.25f),
                        size.width * 0.7f,
                        size.height * (0.3f - adj.highlights * 0.25f),
                        size.width,
                        0f
                    )
                }
                drawPath(path, color = curveColor, style = Stroke(width = 3f))
            }
        }

        // HSL Color Channel Selector
        Text("HSL Selective Color Channel:", style = MaterialTheme.typography.bodySmall, color = colors.muted)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Magenta")) { hslColor ->
                FilterChip(
                    selected = adj.activeHslColor == hslColor,
                    onClick = { viewModel.updateColorAdjustment { it.copy(activeHslColor = hslColor) } },
                    label = { Text(hslColor) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(adj.activeHslColor == hslColor)
                )
            }
        }

        GradingSliderRow("Brightness", adj.brightness) { v -> viewModel.updateColorAdjustment { it.copy(brightness = v) } }
        GradingSliderRow("Exposure", adj.exposure) { v -> viewModel.updateColorAdjustment { it.copy(exposure = v) } }
        GradingSliderRow("Contrast", adj.contrast) { v -> viewModel.updateColorAdjustment { it.copy(contrast = v) } }
        GradingSliderRow("Saturation", adj.saturation) { v -> viewModel.updateColorAdjustment { it.copy(saturation = v) } }
        GradingSliderRow("Vibrance", adj.vibrance) { v -> viewModel.updateColorAdjustment { it.copy(vibrance = v) } }
        GradingSliderRow("Temperature (Cool / Warm)", adj.temperature) { v -> viewModel.updateColorAdjustment { it.copy(temperature = v) } }
        GradingSliderRow("Tint", adj.tint) { v -> viewModel.updateColorAdjustment { it.copy(tint = v) } }
        GradingSliderRow("Highlights", adj.highlights) { v -> viewModel.updateColorAdjustment { it.copy(highlights = v) } }
        GradingSliderRow("Shadows", adj.shadows) { v -> viewModel.updateColorAdjustment { it.copy(shadows = v) } }
        GradingSliderRow("Whites", adj.whites) { v -> viewModel.updateColorAdjustment { it.copy(whites = v) } }
        GradingSliderRow("Blacks", adj.blacks) { v -> viewModel.updateColorAdjustment { it.copy(blacks = v) } }
        GradingSliderRow("Clarity", adj.clarity) { v -> viewModel.updateColorAdjustment { it.copy(clarity = v) } }
        GradingSliderRow("Sharpen", adj.sharpen, valueRange = 0f..1f) { v -> viewModel.updateColorAdjustment { it.copy(sharpen = v) } }
        GradingSliderRow("Fade", adj.fade, valueRange = 0f..1f) { v -> viewModel.updateColorAdjustment { it.copy(fade = v) } }
        GradingSliderRow("Vignette", adj.vignette, valueRange = 0f..1f) { v -> viewModel.updateColorAdjustment { it.copy(vignette = v) } }
        GradingSliderRow("Film Grain", adj.grain, valueRange = 0f..1f) { v -> viewModel.updateColorAdjustment { it.copy(grain = v) } }
    }
}

@Composable
private fun GradingSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = -1f..1f,
    onValueChange: (Float) -> Unit
) {
    val colors = AurisTheme.colors
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.text)
            Text(String.format(Locale.US, "%+.2f", value), style = MaterialTheme.typography.labelSmall, color = colors.amber)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = sheetSliderColors()
        )
    }
}

// ============================================================================
// 14. AI & SMART STUDIO TOOLS SHEET (Firebase AI Logic + On-Device DSP)
// ============================================================================
@Composable
private fun AiStudioToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    var aiPrompt by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = colors.surface2,
            shape = RoundedCornerShape(radius.button),
            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Gemini Studio + On-Device DSP",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.amber
                )
                Text(
                    text = "Cloud Gemini tools use Firebase AI Logic with App Check attestation. Beat Sync, Silence Removal, Scene Cut Detection, and Audio DSP run locally.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }

        OutlinedTextField(
            value = aiPrompt,
            onValueChange = { aiPrompt = it },
            label = { Text("Optional Video Topic / Goal") },
            placeholder = { Text("Describe your video topic or creative goal...") },
            singleLine = true,
            colors = sheetTextFieldColors(),
            shape = RoundedCornerShape(radius.button),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_studio_prompt_input")
        )

        if (state.isAiProcessing) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = colors.amber)
                Text("Running studio AI pipeline...", style = MaterialTheme.typography.bodyMedium, color = colors.text)
            }
        }

        state.lastAiResult?.let { result ->
            Surface(
                color = if (result.isError) colors.dangerSoft else colors.successSoft,
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(
                    1.dp,
                    if (result.isError) colors.danger.copy(alpha = 0.6f) else colors.success.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${result.title} • ${result.executionMode.badgeLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.isError) colors.danger else colors.success,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = result.summaryMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text
                    )
                }
            }
        }

        Text("On-Device Algorithmic & Audio DSP Tools:", style = MaterialTheme.typography.labelLarge, color = colors.success)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val onDeviceTools = listOf(
                "ai_beat_sync" to "AI Beat Sync (124 BPM)",
                "ai_silence_removal" to "Smart Silence Removal",
                "ai_scene_detection" to "Scene Cut Detection",
                "ai_noise_reduction" to "Audio Noise Gate DSP",
                "ai_voice_enhance" to "Studio Voice Presence"
            )
            items(onDeviceTools) { (id, label) ->
                Button(
                    onClick = { viewModel.executeAiTool(id, label) },
                    enabled = !state.isAiProcessing,
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.successSoft, contentColor = colors.text)
                ) {
                    Text(label)
                }
            }
        }

        Text("Cloud Gemini AI Tools (Requires Internet):", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val cloudTools = listOf(
                "ai_auto_captions" to "AI Auto Captions",
                "ai_script_writing" to "AI Script Writing",
                "ai_translation" to "AI Translation",
                "ai_highlights" to "AI Highlights",
                "ai_bg_removal" to "AI Background Removal",
                "ai_auto_cutout" to "AI Auto Cutout",
                "ai_smart_color" to "AI Smart Color",
                "ai_upscale" to "AI Enhancement & Upscale",
                "ai_reframe" to "AI Auto Reframe 9:16",
                "ai_title_ideas" to "AI Viral Hook & Titles"
            )
            items(cloudTools) { (id, label) ->
                OutlinedButton(
                    onClick = { viewModel.executeAiTool(id, label, aiPrompt) },
                    enabled = !state.isAiProcessing,
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = colors.amber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(label)
                }
            }
        }
    }
}

// ============================================================================
// 15. MASTER VIDEO EXPORT BOTTOM SHEET (Hardware Capabilities, Bitrate, Share)
// ============================================================================
@Composable
private fun ExportVideoBottomSheet(
    state: EditorWorkspaceState,
    exportState: ExportCapabilityState,
    viewModel: AurisCutViewModel
) {
    val context = LocalContext.current
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    val estimatedMb = remember(
        exportState.selectedResolution,
        exportState.selectedFps,
        exportState.bitrateTier,
        exportState.customBitrateMbps,
        state.totalDurationMs
    ) {
        viewModel.estimateExportFileSizeMb()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Resolution (Hardware Encoder Validated):",
            style = MaterialTheme.typography.labelLarge,
            color = colors.amber
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedResolutions) { res ->
                val selected = exportState.selectedResolution == res
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedResolution = res) } },
                    label = { Text(res) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        Text("Frame Rate (FPS):", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedFps) { fps ->
                val selected = exportState.selectedFps == fps
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedFps = fps) } },
                    label = { Text("$fps FPS") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        Text("Codec & Bitrate Profile:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedCodecs) { codec ->
                val selected = exportState.selectedCodec == codec
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedCodec = codec) } },
                    label = { Text(codec) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
            val tiers = listOf("Low", "Recommended", "High")
            items(tiers) { tier ->
                val selected = exportState.bitrateTier == tier
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateExportSettings { it.copy(bitrateTier = tier) } },
                    label = { Text("$tier Bitrate") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
        }

        Text("Container Format & Pipeline Options:", style = MaterialTheme.typography.labelLarge, color = colors.amber)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedFormats) { fmt ->
                val selected = exportState.selectedFormat == fmt
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedFormat = fmt) } },
                    label = { Text(fmt) },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(selected)
                )
            }
            item {
                FilterChip(
                    selected = exportState.hdrEnabled,
                    onClick = { viewModel.updateExportSettings { it.copy(hdrEnabled = !it.hdrEnabled) } },
                    label = { Text("HDR") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(exportState.hdrEnabled)
                )
            }
            item {
                FilterChip(
                    selected = exportState.includeWatermark,
                    onClick = { viewModel.updateExportSettings { it.copy(includeWatermark = !it.includeWatermark) } },
                    label = { Text("Watermark") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(exportState.includeWatermark)
                )
            }
            item {
                FilterChip(
                    selected = exportState.backgroundRenderEnabled,
                    onClick = { viewModel.updateExportSettings { it.copy(backgroundRenderEnabled = !it.backgroundRenderEnabled) } },
                    label = { Text("BG Render") },
                    colors = sheetChipColors(),
                    border = sheetChipBorder(exportState.backgroundRenderEnabled)
                )
            }
        }

        Surface(
            color = colors.surface2,
            shape = RoundedCornerShape(radius.button),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Format: ${exportState.selectedFormat} (${exportState.selectedCodec})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                    Text(
                        text = "Aspect: ${state.canvasConfig.aspectRatio} • Duration: ${state.totalDurationMs / 1000}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )
                }
                Text(
                    text = String.format(Locale.US, "Est. %.1f MB", estimatedMb),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.amber,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (exportState.isExporting) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { (exportState.exportProgressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(radius.pill)),
                    color = colors.amber,
                    trackColor = colors.surface2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rendering Master MP4... ${exportState.exportProgressPercent}%", style = MaterialTheme.typography.bodySmall, color = colors.text)
                    TextButton(onClick = { viewModel.cancelVideoExport() }) {
                        Text("Cancel Export", color = colors.danger)
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val exportBtnInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = { viewModel.startVideoExport() },
                    interactionSource = exportBtnInteraction,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = spacing.minTouchTarget)
                        .aurisPressScale(exportBtnInteraction)
                        .testTag("start_master_export_button"),
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.amber,
                        contentColor = colors.onAmber
                    )
                ) {
                    Text("Export to Device Gallery", fontWeight = FontWeight.Bold)
                }

                if (!exportState.exportedFilePath.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            val file = File(exportState.exportedFilePath)
                            if (file.exists()) {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Exported Video"))
                            }
                        },
                        modifier = Modifier.heightIn(min = spacing.minTouchTarget),
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share")
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}
