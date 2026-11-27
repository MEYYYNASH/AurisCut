package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.AurisCharcoal
import com.example.ui.theme.AurisCyanAccent
import com.example.ui.theme.AurisElevatedSurface
import com.example.ui.theme.AurisEmeraldSuccess
import com.example.ui.theme.AurisGoldAccent
import com.example.ui.theme.AurisRoseDanger
import com.example.ui.theme.AurisSlateSurface
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.EditorWorkspaceState
import com.example.viewmodel.ExportCapabilityState
import java.io.File
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorToolBottomSheetHost(
    state: EditorWorkspaceState,
    exportState: ExportCapabilityState,
    isKhmer: Boolean,
    viewModel: AurisCutViewModel,
    onRequestAddOverlayMedia: () -> Unit,
    onRequestReplaceMedia: () -> Unit,
    onRequestVoicePermissionAndRecord: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = state.isBottomSheetExpanded)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AurisCharcoal,
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = 280.dp,
                    max = if (state.isBottomSheetExpanded) 640.dp else 440.dp
                )
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
                .testTag("editor_active_bottom_sheet")
        ) {
            // Sheet Header with Title, Compact/Expand toggle, Undo/Redo, and Close/Apply button
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        color = Color.White
                    )
                    Text(
                        text = "Selected: ${state.selectedClip?.title ?: "Master Timeline"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AurisCyanAccent
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.toggleBottomSheetExpanded() }) {
                        Icon(
                            imageVector = if (state.isBottomSheetExpanded) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                            contentDescription = "Toggle Compact/Expanded Sheet",
                            tint = Color.LightGray
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("bottom_sheet_apply_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Apply and Close",
                            tint = AurisCyanAccent
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.White.copy(alpha = 0.1f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                when (state.activeBottomSheet) {
                    EditorBottomSheetType.EDIT -> ClipEditToolSheet(state, viewModel, onRequestReplaceMedia)
                    EditorBottomSheetType.AUDIO -> AudioStudioToolSheet(state, viewModel, onRequestVoicePermissionAndRecord)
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
                    EditorBottomSheetType.STICKERS -> StickersAndKhmerBadgesToolSheet(viewModel)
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
    val clip = state.selectedClip
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cutting & Clip Arrangement", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { viewModel.splitSelectedClipAtPlayhead() }) {
                Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Split")
            }
            OutlinedButton(onClick = { viewModel.duplicateSelectedClip() }) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Duplicate")
            }
            OutlinedButton(onClick = { viewModel.copySelectedClipToClipboard() }) {
                Text("Copy")
            }
            OutlinedButton(onClick = { viewModel.pasteClipAtPlayhead() }) {
                Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Paste")
            }
            OutlinedButton(onClick = onRequestReplaceMedia) {
                Text("Replace")
            }
            OutlinedButton(onClick = { viewModel.addFreezeFrameAtPlayhead() }) {
                Text("Freeze Frame")
            }
            OutlinedButton(onClick = { viewModel.deleteSelectedClip(ripple = true) }) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = AurisRoseDanger, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ripple Delete", color = AurisRoseDanger)
            }
        }

        if (clip != null) {
            // Trim Duration & Start Position Sliders
            Text(
                text = "Clip Duration: ${String.format(Locale.US, "%.1fs", clip.durationMs / 1000f)} • Start: ${clip.startTimeMs}ms",
                style = MaterialTheme.typography.bodySmall
            )
            Slider(
                value = clip.durationMs.toFloat(),
                onValueChange = { viewModel.trimSelectedClip(it.toLong()) },
                valueRange = 1000f..25000f
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.nudgeSelectedClipPosition(-500L) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("◀ Nudge -0.5s")
                }
                OutlinedButton(
                    onClick = { viewModel.nudgeSelectedClipPosition(500L) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Nudge +0.5s ▶")
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Text("Transform, Opacity & Stabilization", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)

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
                    leadingIcon = { Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = clip.flipHorizontal,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Horizontal Flip") {
                            it.copy(flipHorizontal = !it.flipHorizontal)
                        }
                    },
                    label = { Text("Flip H") },
                    leadingIcon = { Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = clip.flipVertical,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Vertical Flip") {
                            it.copy(flipVertical = !it.flipVertical)
                        }
                    },
                    label = { Text("Flip V") }
                )
                FilterChip(
                    selected = clip.isReversed,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Reverse Playback") {
                            it.copy(isReversed = !it.isReversed)
                        }
                    },
                    label = { Text("Reverse") }
                )
                FilterChip(
                    selected = clip.isStabilized,
                    onClick = {
                        viewModel.mutateSelectedClip("Applied Optical Video Stabilization") {
                            it.copy(isStabilized = !it.isStabilized)
                        }
                    },
                    label = { Text("Stabilize") }
                )
                FilterChip(
                    selected = clip.isLooped,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Clip Loop") {
                            it.copy(isLooped = !it.isLooped)
                        }
                    },
                    label = { Text("Loop") }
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
                            if (clip.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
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
                            if (clip.isHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            // Zoom / Scale & Opacity Sliders
            Text("Scale / Zoom: ${String.format(Locale.US, "%.2fx", clip.scale)}", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = clip.scale,
                onValueChange = { s ->
                    viewModel.mutateSelectedClip("Adjusted scale") { it.copy(scale = s) }
                },
                valueRange = 0.3f..2.5f
            )

            Text("Clip Opacity: ${(clip.opacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = clip.opacity,
                onValueChange = { op ->
                    viewModel.mutateSelectedClip("Adjusted opacity") { it.copy(opacity = op) }
                },
                valueRange = 0.05f..1.0f
            )
        }
    }
}

// ============================================================================
// 2. DEDICATED AUDIO BOTTOM SHEET (Tabs: Basic | Beats | Adjust | Voice | Effects)
// ============================================================================
@Composable
private fun AudioStudioToolSheet(
    state: EditorWorkspaceState,
    viewModel: AurisCutViewModel,
    onRequestVoicePermissionAndRecord: () -> Unit
) {
    val tabs = listOf("Basic", "Beats", "Adjust", "Voice", "Effects")
    var selectedTab by remember { mutableIntStateOf(0) }
    val clip = state.selectedClip

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AurisSlateSurface,
            contentColor = AurisCyanAccent,
            modifier = Modifier.clip(RoundedCornerShape(10.dp))
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("audio_tab_$title")
                )
            }
        }

        // Real-time Audio Spectrum & Waveform Visualizer
        Surface(
            color = AurisSlateSurface,
            shape = RoundedCornerShape(12.dp),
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
                        color = if (i % 4 == 0) AurisGoldAccent else AurisCyanAccent,
                        start = Offset(i * step + 4f, (size.height - barH) / 2f),
                        end = Offset(i * step + 4f, (size.height + barH) / 2f),
                        strokeWidth = 4f
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // BASIC: Import Music Library, Extract Audio, Volume, Fade In/Out, Mute, Ducking, Normalize
                Text("Built-In Studio Music Library", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AurisCutCatalog.builtInMusicTracks) { (title, bpm, dur) ->
                        OutlinedButton(
                            onClick = { viewModel.addMusicTrackFromLibrary(title, bpm, dur) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("$title ($bpm BPM)", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.extractAudioFromSelectedVideo() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Extract Audio")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.mutateSelectedClip("Toggled Mute") { it.copy(isMuted = !it.isMuted, volume = if (!it.isMuted) 0f else 1f) }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (clip?.isMuted == true) "Unmute" else "Mute")
                    }
                }

                if (clip != null) {
                    Text("Volume: ${(clip.volume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = clip.volume,
                        onValueChange = { v -> viewModel.mutateSelectedClip("Adjusted Volume") { it.copy(volume = v) } },
                        valueRange = 0f..1.5f
                    )

                    Text("Fade In: ${clip.fadeInMs}ms • Fade Out: ${clip.fadeOutMs}ms", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Slider(
                            value = clip.fadeInMs.toFloat(),
                            onValueChange = { f -> viewModel.mutateSelectedClip("Fade In") { it.copy(fadeInMs = f.toLong()) } },
                            valueRange = 0f..3000f,
                            modifier = Modifier.weight(1f)
                        )
                        Slider(
                            value = clip.fadeOutMs.toFloat(),
                            onValueChange = { f -> viewModel.mutateSelectedClip("Fade Out") { it.copy(fadeOutMs = f.toLong()) } },
                            valueRange = 0f..3000f,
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
                            label = { Text("Audio Ducking") }
                        )
                        FilterChip(
                            selected = clip.audioNormalized,
                            onClick = {
                                viewModel.mutateSelectedClip("Normalized Loudness to -14 LUFS") {
                                    it.copy(audioNormalized = !it.audioNormalized)
                                }
                            },
                            label = { Text("Normalize (-14 LUFS)") }
                        )
                    }
                }
            }

            1 -> {
                // BEATS: Beat Detection, Beat Markers, Auto Cut Suggestions, Flash/Shake/Zoom/Speed Ramp on Beat
                Text("Beat Detection & Beat-Synced Actions", style = MaterialTheme.typography.labelLarge, color = AurisGoldAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.executeAiTool("ai_beat_sync", "Auto Beat Detection", "124") },
                        colors = ButtonDefaults.buttonColors(containerColor = AurisCyanAccent, contentColor = Color(0xFF041318))
                    ) {
                        Text("Auto Detect Beats")
                    }
                    OutlinedButton(onClick = { viewModel.addBeatMarkerAtPlayhead("Marker") }) {
                        Text("+ Beat @ Playhead")
                    }
                }

                Text("Trigger Action on Every Beat Marker (${state.beatMarkers.size} active):", style = MaterialTheme.typography.bodySmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val beatTriggers = listOf("Auto Cut", "Flash on Beat", "Shake on Beat", "Zoom on Beat", "Speed Ramp on Beat")
                    items(beatTriggers) { trigger ->
                        FilterChip(
                            selected = state.beatMarkers.firstOrNull()?.actionOnBeat == trigger,
                            onClick = { viewModel.applyBeatEffectToAllMarkers(trigger) },
                            label = { Text(trigger) }
                        )
                    }
                }

                if (state.beatMarkers.isNotEmpty()) {
                    Text("Tap a beat marker pill to remove it:", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.beatMarkers, key = { it.id }) { bm ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.removeBeatMarker(bm.id) },
                                color = AurisElevatedSurface
                            ) {
                                Text(
                                    text = "◆ ${bm.timeMs}ms (${bm.actionOnBeat}) ✕",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AurisGoldAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                // ADJUST: Audio EQ, Bass, Treble, Pitch, Stereo Balance
                if (clip != null) {
                    Text("Parametric EQ Presets", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
                    val eqPresets = listOf("Flat", "Bass Boost", "Vocal Clarity", "Cinema Surround", "Lo-Fi Radio", "Podcast")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(eqPresets) { eq ->
                            FilterChip(
                                selected = clip.eqPreset == eq,
                                onClick = { viewModel.mutateSelectedClip("Applied '$eq' EQ") { it.copy(eqPreset = eq) } },
                                label = { Text(eq) }
                            )
                        }
                    }

                    Text("Bass Gain: ${String.format(Locale.US, "%+.1f dB", clip.bassBoostDb)}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = clip.bassBoostDb,
                        onValueChange = { b -> viewModel.mutateSelectedClip("Bass EQ") { it.copy(bassBoostDb = b) } },
                        valueRange = -12f..12f
                    )

                    Text("Treble Gain: ${String.format(Locale.US, "%+.1f dB", clip.trebleBoostDb)}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = clip.trebleBoostDb,
                        onValueChange = { t -> viewModel.mutateSelectedClip("Treble EQ") { it.copy(trebleBoostDb = t) } },
                        valueRange = -12f..12f
                    )

                    Text("Pitch Shift: ${String.format(Locale.US, "%+.1f semitones", clip.pitchSemitones)}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = clip.pitchSemitones,
                        onValueChange = { p -> viewModel.mutateSelectedClip("Pitch Shift") { it.copy(pitchSemitones = p) } },
                        valueRange = -12f..12f
                    )

                    Text("Stereo Pan Balance (L / R): ${String.format(Locale.US, "%+.2f", clip.stereoBalance)}", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = clip.stereoBalance,
                        onValueChange = { pan -> viewModel.mutateSelectedClip("Stereo Balance") { it.copy(stereoBalance = pan) } },
                        valueRange = -1f..1f
                    )
                }
            }

            3 -> {
                // VOICE: Record Voiceover, Noise Reduction, Voice Enhancement, Vocal Isolation/Removal
                Text("Studio Microphone Voiceover Recorder", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.isRecordingVoiceover) {
                        Button(
                            onClick = onRequestVoicePermissionAndRecord,
                            colors = ButtonDefaults.buttonColors(containerColor = AurisRoseDanger, contentColor = Color.White),
                            modifier = Modifier.testTag("start_voiceover_record_btn")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Record Voiceover")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.stopVoiceoverRecording(saveClip = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = AurisGoldAccent, contentColor = Color.Black),
                            modifier = Modifier.testTag("stop_voiceover_record_btn")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Stop & Save (${state.recordingElapsedSec}s)")
                        }
                    }
                }

                Text("Voice Processing & Isolation DSP", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
                val voiceModes = listOf("Natural", "Studio Enhance", "Noise Reduction", "Vocal Isolation", "Vocal Removal (Karaoke)", "Echo Hall", "Deep Reverb")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(voiceModes) { vm ->
                        FilterChip(
                            selected = clip?.voiceEffect == vm,
                            onClick = {
                                viewModel.mutateSelectedClip("Applied '$vm' DSP filter") { it.copy(voiceEffect = vm) }
                            },
                            label = { Text(vm) }
                        )
                    }
                }
            }

            4 -> {
                // EFFECTS: Sound Effects Vault & Reverb/Echo
                Text("Insert Studio Sound Effects (SFX) at Playhead", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
                val sfxItems = listOf(
                    "Cinematic Whoosh", "Bass Sub Drop", "Camera Shutter",
                    "Vinyl Riser", "Glitch Stutter", "Khmer Gong Chime", "Applause"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sfxItems) { sfx ->
                        OutlinedButton(onClick = { viewModel.addSoundEffectAtPlayhead(sfx) }) {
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
    var textInput by remember(state.selectedClipId) {
        mutableStateOf(state.selectedClip?.textContent?.ifBlank { "សួស្តីកម្ពុជា • AurisCut" } ?: "សួស្តីកម្ពុជា • AurisCut")
    }
    val fonts = listOf(
        "Kantumruy Pro (Khmer)",
        "Battambang (Khmer)",
        "Koulen (Khmer)",
        "Space Grotesk",
        "Plus Jakarta Sans",
        "JetBrains Mono"
    )
    val colors = listOf("#FFFFFF", "#22D3EE", "#F59E0B", "#10B981", "#F43F5E", "#A855F7")
    var selectedFont by remember { mutableStateOf(fonts.first()) }
    var selectedColor by remember { mutableStateOf(colors.first()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = textInput,
            onValueChange = {
                textInput = it
                viewModel.mutateSelectedClip("Updated text content") { c -> c.copy(textContent = it, title = it.take(20)) }
            },
            label = { Text("Khmer Unicode / English Text Layer") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_layer_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.addTextClip(textInput, selectedFont, selectedColor, isSubtitle = false) },
                colors = ButtonDefaults.buttonColors(containerColor = AurisCyanAccent, contentColor = Color(0xFF041318)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_text_layer_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Text Layer")
            }
            OutlinedButton(
                onClick = { viewModel.speakTextWithTts(textInput) },
                modifier = Modifier.testTag("tts_speak_btn")
            ) {
                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("TTS")
            }
        }

        Text("Khmer & Latin Bundled Font Families (.TTF):", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(fonts) { font ->
                FilterChip(
                    selected = selectedFont == font,
                    onClick = {
                        selectedFont = font
                        viewModel.mutateSelectedClip("Applied font $font") { it.copy(fontFamilyName = font) }
                    },
                    label = { Text(font) }
                )
            }
        }

        Text("Cambodian Creator Khmer Title Templates:", style = MaterialTheme.typography.labelLarge, color = AurisGoldAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AurisCutCatalog.khmerTitlePresets) { (khmerTitle, khmerFont) ->
                OutlinedButton(
                    onClick = {
                        textInput = khmerTitle
                        selectedFont = khmerFont
                        viewModel.addTextClip(khmerTitle, khmerFont, "#F59E0B", isSubtitle = false)
                    }
                ) {
                    Text(khmerTitle)
                }
            }
        }

        Text("Text Color & Stroke / Glow Styling:", style = MaterialTheme.typography.bodySmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(colors) { hex ->
                val c = try {
                    Color(android.graphics.Color.parseColor(hex))
                } catch (_: Exception) {
                    Color.White
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (selectedColor == hex) 3.dp else 1.dp,
                            color = if (selectedColor == hex) AurisCyanAccent else Color.Gray,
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
        Text("Font Size: ${currentSize.toInt()} sp", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = currentSize,
            onValueChange = { sz ->
                viewModel.mutateSelectedClip("Font Size") { it.copy(fontSizeSp = sz) }
            },
            valueRange = 14f..42f
        )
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
    var srtEditorText by remember {
        mutableStateOf(
            "1\n00:00:00,500 --> 00:00:04,000\nសូមស្វាគមន៍មកកាន់ AurisCut Studio\n\n" +
                "2\n00:00:04,200 --> 00:00:08,500\nគាំទ្រអក្សរខ្មែរ Unicode និង Karaoke Captions"
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Auto Captions & Karaoke Word Highlighting", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.executeAiTool("ai_auto_captions", "Auto Captions (Khmer)", "Khmer (ភាសាខ្មែរ)") },
                colors = ButtonDefaults.buttonColors(containerColor = AurisCyanAccent, contentColor = Color(0xFF041318)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Generate Khmer Captions")
            }
            Button(
                onClick = { viewModel.executeAiTool("ai_auto_captions", "Auto Captions (English)", "English") },
                colors = ButtonDefaults.buttonColors(containerColor = AurisGoldAccent, contentColor = Color(0xFF1A1102)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Generate English Captions")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.splitSelectedClipAtPlayhead() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Split Caption")
            }
            OutlinedButton(
                onClick = { viewModel.mergeSelectedSubtitleWithNext() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Merge with Next")
            }
            FilterChip(
                selected = state.selectedClip?.isKaraokeHighlight == true,
                onClick = {
                    viewModel.mutateSelectedClip("Toggled Karaoke Highlight") {
                        it.copy(isKaraokeHighlight = !it.isKaraokeHighlight)
                    }
                },
                label = { Text("Karaoke Glow") }
            )
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
        Text("SRT Subtitle Import & Export", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)

        OutlinedTextField(
            value = srtEditorText,
            onValueChange = { srtEditorText = it },
            label = { Text("SRT Timecode & Subtitle Content") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.importSrtContent(srtEditorText) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Import SRT to Timeline")
            }
            OutlinedButton(
                onClick = {
                    srtEditorText = viewModel.exportSubtitlesToSrtString()
                    viewModel.setBannerMessage("Exported current timeline captions into SRT format.")
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Export Timeline to SRT")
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
    val clip = state.selectedClip
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onRequestAddOverlayMedia,
            colors = ButtonDefaults.buttonColors(containerColor = AurisCyanAccent, contentColor = Color(0xFF041318)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("+ Add Picture-in-Picture (PIP) Video / Image Overlay")
        }

        if (clip != null) {
            Text("Blend Mode:", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
            val blendModes = listOf("Normal", "Screen", "Multiply", "Overlay", "Lighten", "Darken")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(blendModes) { mode ->
                    FilterChip(
                        selected = clip.blendMode == mode,
                        onClick = { viewModel.mutateSelectedClip("Applied $mode Blend Mode") { it.copy(blendMode = mode) } },
                        label = { Text(mode) }
                    )
                }
            }

            Text("Geometric Masking Shape:", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
            val masks = listOf("None", "Circle", "Rectangle", "Linear", "Mirror", "Split")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(masks) { mask ->
                    FilterChip(
                        selected = clip.maskShape == mask,
                        onClick = { viewModel.mutateSelectedClip("Applied $mask Mask") { it.copy(maskShape = mask) } },
                        label = { Text(mask) }
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Chroma Key (Green / Blue Screen Removal)", style = MaterialTheme.typography.labelLarge, color = AurisEmeraldSuccess)
                Switch(
                    checked = clip.chromaKeyEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.mutateSelectedClip(if (enabled) "Enabled Chroma Key" else "Disabled Chroma Key") {
                            it.copy(chromaKeyEnabled = enabled)
                        }
                    }
                )
            }
            if (clip.chromaKeyEnabled) {
                Text(
                    text = "Color Tolerance: ${(clip.chromaTolerance * 100).toInt()}% • Spill Removal: ${(clip.chromaSpillRemoval * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = clip.chromaTolerance,
                    onValueChange = { t -> viewModel.mutateSelectedClip("Chroma Tolerance") { it.copy(chromaTolerance = t) } },
                    valueRange = 0.05f..1.0f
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
    val categories = AurisCutCatalog.effectCategories.keys.toList()
    var activeCat by remember { mutableStateOf(categories.first()) }
    var intensity by remember { mutableStateOf(0.8f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = activeCat == cat,
                    onClick = { activeCat = cat },
                    label = { Text(cat) }
                )
            }
        }

        Text("Effect Intensity: ${(intensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = intensity,
            onValueChange = { intensity = it },
            valueRange = 0.1f..1.0f
        )

        val effects = AurisCutCatalog.effectCategories[activeCat].orEmpty()
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(effects) { fx ->
                Button(
                    onClick = { viewModel.addEffectTrackClip(fx, activeCat, intensity) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AurisElevatedSurface, contentColor = Color.White)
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
    var customFilterName by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active LUT Filter: ${state.activeFilterPreset} (${(state.filterIntensity * 100).toInt()}%)",
                style = MaterialTheme.typography.labelLarge,
                color = AurisCyanAccent
            )
            TextButton(onClick = { viewModel.setBeforeAfterComparison(!state.showBeforeAfterComparison) }) {
                Text(if (state.showBeforeAfterComparison) "Showing Before" else "Compare Before/After")
            }
        }

        Slider(
            value = state.filterIntensity,
            onValueChange = { viewModel.setFilterPreset(state.activeFilterPreset, it) },
            valueRange = 0f..1f
        )

        val allFilters = AurisCutCatalog.filterPresets + state.customSavedFilters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(allFilters) { preset ->
                FilterChip(
                    selected = state.activeFilterPreset == preset,
                    onClick = { viewModel.setFilterPreset(preset, state.filterIntensity) },
                    label = { Text(preset) }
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
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    viewModel.saveCustomFilterPreset(customFilterName)
                    customFilterName = ""
                }
            ) {
                Text("Save Preset")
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
    var durationMs by remember { mutableStateOf((state.selectedClip?.transitionDurationMs ?: 500L).toFloat()) }
    var selectedTransition by remember { mutableStateOf(state.selectedClip?.transitionAfter ?: "Crossfade") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Transition: $selectedTransition (${durationMs.toInt()} ms)",
            style = MaterialTheme.typography.labelLarge,
            color = AurisCyanAccent
        )
        Slider(
            value = durationMs,
            onValueChange = { durationMs = it },
            valueRange = 200f..2000f
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AurisCutCatalog.transitionPresets) { tr ->
                FilterChip(
                    selected = selectedTransition == tr,
                    onClick = {
                        selectedTransition = tr
                        viewModel.applyTransitionToSelectedOrAll(tr, durationMs.toLong(), applyToAll = false)
                    },
                    label = { Text(tr) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { viewModel.applyTransitionToSelectedOrAll(selectedTransition, durationMs.toLong(), applyToAll = false) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Apply to Clip")
            }
            OutlinedButton(
                onClick = { viewModel.applyTransitionToSelectedOrAll(selectedTransition, durationMs.toLong(), applyToAll = true) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Apply to All Clips")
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
    val properties = listOf("Position", "Scale", "Rotation", "Opacity", "Volume", "Crop", "Color", "Effects")
    var selectedProp by remember { mutableStateOf(properties.first()) }
    var selectedCurve by remember { mutableStateOf(KeyframeInterpolation.EASE_IN_OUT) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Keyframe Property & Easing Curve:", style = MaterialTheme.typography.labelLarge, color = AurisGoldAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(properties) { prop ->
                FilterChip(
                    selected = selectedProp == prop,
                    onClick = { selectedProp = prop },
                    label = { Text(prop) }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(KeyframeInterpolation.entries) { interp ->
                FilterChip(
                    selected = selectedCurve == interp,
                    onClick = { selectedCurve = interp },
                    label = { Text(interp.label) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.addOrUpdateKeyframeOnSelectedClip(selectedProp, 1.0f, selectedCurve)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AurisGoldAccent, contentColor = Color.Black),
                modifier = Modifier.weight(1f)
            ) {
                Text("◆ + Add Keyframe")
            }
            OutlinedButton(onClick = { viewModel.jumpToAdjacentKeyframe(next = false) }) {
                Text("◀ Prev")
            }
            OutlinedButton(onClick = { viewModel.jumpToAdjacentKeyframe(next = true) }) {
                Text("Next ▶")
            }
        }

        val kfs = state.selectedClip?.keyframes.orEmpty()
        if (kfs.isNotEmpty()) {
            Text("Active Keyframes on Clip (Tap to delete):", style = MaterialTheme.typography.labelSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(kfs, key = { it.id }) { kf ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.removeKeyframeFromSelectedClip(kf.id) },
                        color = AurisElevatedSurface
                    ) {
                        Text(
                            text = "◆ ${kf.property} @ ${kf.timeMs}ms (${kf.interpolation.label}) ✕",
                            style = MaterialTheme.typography.labelSmall,
                            color = AurisGoldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
    val clip = state.selectedClip
    val speedPresets = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f)
    val rampCurves = listOf("None", "Montage", "Hero", "Bullet", "Jump Cut", "Flash In", "Custom Curve")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Clip Playback Speed: ${String.format(Locale.US, "%.2fx", clip?.speed ?: 1f)}",
            style = MaterialTheme.typography.labelLarge,
            color = AurisCyanAccent
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(speedPresets) { spd ->
                FilterChip(
                    selected = clip?.speed == spd,
                    onClick = {
                        viewModel.mutateSelectedClip("Set clip speed to ${spd}x") { it.copy(speed = spd) }
                    },
                    label = { Text("${spd}x") }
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
                valueRange = 0.25f..4.0f
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = clip.preservePitch,
                    onClick = {
                        viewModel.mutateSelectedClip("Toggled Preserve Audio Pitch") {
                            it.copy(preservePitch = !it.preservePitch)
                        }
                    },
                    label = { Text("Preserve Pitch") }
                )
                FilterChip(
                    selected = clip.smoothSlowMo,
                    onClick = {
                        viewModel.mutateSelectedClip("Enabled Frame-Interpolated Smooth Slow Motion") {
                            it.copy(smoothSlowMo = !it.smoothSlowMo)
                        }
                    },
                    label = { Text("Smooth Slow-Mo (Optical Flow)") }
                )
            }

            Text("Velocity Speed Ramp Curve Presets:", style = MaterialTheme.typography.labelLarge, color = AurisGoldAccent)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rampCurves) { curve ->
                    FilterChip(
                        selected = clip.speedRampPreset == curve,
                        onClick = {
                            viewModel.mutateSelectedClip("Applied '$curve' Speed Ramp Curve") {
                                it.copy(speedRampPreset = curve)
                            }
                        },
                        label = { Text(curve) }
                    )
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
    val ratios = listOf("9:16", "16:9", "1:1", "4:3", "3:4", "21:9")
    val socialPresets = listOf(
        "TikTok (9:16)" to "9:16",
        "Facebook Reels (9:16)" to "9:16",
        "Instagram Reels (9:16)" to "9:16",
        "YouTube Shorts (9:16)" to "9:16",
        "YouTube Widescreen (16:9)" to "16:9",
        "Facebook Feed (4:3)" to "4:3",
        "Telegram Square (1:1)" to "1:1",
        "Cinema Anamorphic (21:9)" to "21:9"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Aspect Ratio:", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ratios) { ratio ->
                FilterChip(
                    selected = state.canvasConfig.aspectRatio == ratio,
                    onClick = {
                        viewModel.updateCanvasConfig { it.copy(aspectRatio = ratio) }
                        viewModel.setBannerMessage("Changed canvas aspect ratio to $ratio.")
                    },
                    label = { Text(ratio) }
                )
            }
        }

        Text("Social Media Export & Canvas Presets:", style = MaterialTheme.typography.labelLarge, color = AurisGoldAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(socialPresets) { (presetLabel, ratio) ->
                FilterChip(
                    selected = state.canvasConfig.socialPreset == presetLabel,
                    onClick = {
                        viewModel.updateCanvasConfig {
                            it.copy(aspectRatio = ratio, socialPreset = presetLabel)
                        }
                        viewModel.setBannerMessage("Applied $presetLabel canvas preset.")
                    },
                    label = { Text(presetLabel) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.canvasConfig.scaleMode == "Fit",
                onClick = { viewModel.updateCanvasConfig { it.copy(scaleMode = "Fit") } },
                label = { Text("Fit Canvas") }
            )
            FilterChip(
                selected = state.canvasConfig.scaleMode == "Fill",
                onClick = { viewModel.updateCanvasConfig { it.copy(scaleMode = "Fill") } },
                label = { Text("Fill / Crop") }
            )
            FilterChip(
                selected = state.canvasConfig.backgroundType == "Blur",
                onClick = { viewModel.updateCanvasConfig { it.copy(backgroundType = "Blur") } },
                label = { Text("Blur BG") }
            )
            FilterChip(
                selected = state.canvasConfig.backgroundType == "Gradient",
                onClick = { viewModel.updateCanvasConfig { it.copy(backgroundType = "Gradient") } },
                label = { Text("Gradient BG") }
            )
            FilterChip(
                selected = state.canvasConfig.showSafeAreaGuides,
                onClick = {
                    viewModel.updateCanvasConfig { it.copy(showSafeAreaGuides = !it.showSafeAreaGuides) }
                },
                label = { Text("Safe Guides") }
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
    val adj = state.colorAdjust
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Primary Color Grading & Tone Wheels", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
            Row {
                TextButton(onClick = { viewModel.resetColorAdjustments() }) {
                    Text("Reset")
                }
                TextButton(onClick = { viewModel.saveColorAdjustmentPreset("Studio Grade") }) {
                    Text("Save Look")
                }
            }
        }

        // Interactive RGB Tone Curve Visualizer
        Surface(
            color = AurisSlateSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(10.dp)
            ) {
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
                drawPath(path, color = AurisCyanAccent, style = Stroke(width = 3f))
            }
        }

        GradingSliderRow("Brightness", adj.brightness) { v ->
            viewModel.updateColorAdjustment { it.copy(brightness = v) }
        }
        GradingSliderRow("Exposure", adj.exposure) { v ->
            viewModel.updateColorAdjustment { it.copy(exposure = v) }
        }
        GradingSliderRow("Contrast", adj.contrast) { v ->
            viewModel.updateColorAdjustment { it.copy(contrast = v) }
        }
        GradingSliderRow("Saturation", adj.saturation) { v ->
            viewModel.updateColorAdjustment { it.copy(saturation = v) }
        }
        GradingSliderRow("Temperature (Cool / Warm)", adj.temperature) { v ->
            viewModel.updateColorAdjustment { it.copy(temperature = v) }
        }
        GradingSliderRow("Tint", adj.tint) { v ->
            viewModel.updateColorAdjustment { it.copy(tint = v) }
        }
        GradingSliderRow("Highlights", adj.highlights) { v ->
            viewModel.updateColorAdjustment { it.copy(highlights = v) }
        }
        GradingSliderRow("Shadows", adj.shadows) { v ->
            viewModel.updateColorAdjustment { it.copy(shadows = v) }
        }
        GradingSliderRow("Vignette", adj.vignette, valueRange = 0f..1f) { v ->
            viewModel.updateColorAdjustment { it.copy(vignette = v) }
        }
        GradingSliderRow("Film Grain", adj.grain, valueRange = 0f..1f) { v ->
            viewModel.updateColorAdjustment { it.copy(grain = v) }
        }
    }
}

@Composable
private fun GradingSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = -1f..1f,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(String.format(Locale.US, "%+.2f", value), style = MaterialTheme.typography.labelSmall, color = AurisCyanAccent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(thumbColor = AurisCyanAccent, activeTrackColor = AurisCyanAccent)
        )
    }
}

// ============================================================================
// 13. STICKERS & KHMER BADGES SHEET
// ============================================================================
@Composable
private fun StickersAndKhmerBadgesToolSheet(viewModel: AurisCutViewModel) {
    val stickers = listOf(
        "🔥 Trending Fire",
        "⚡ Flash Bolt",
        "🎬 Cinema Clapper",
        "🇰🇭 Cambodia Pride",
        "🛶 Water Festival Boat",
        "✨ Golden Sparkle",
        "🎵 Music Wave",
        "💎 Pro Badge",
        "➡️ Neon Arrow"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tap a Sticker or Khmer Cultural Badge to place on Timeline:", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(stickers) { sticker ->
                OutlinedButton(
                    onClick = {
                        viewModel.addTextClip(sticker, "Plus Jakarta Sans", "#FFFFFF", isSubtitle = false)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(sticker)
                }
            }
        }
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
    var aiPrompt by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = AurisElevatedSurface,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AurisCyanAccent.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Gemini 3.8 Flash (Firebase AI Logic) + On-Device DSP",
                    style = MaterialTheme.typography.labelLarge,
                    color = AurisCyanAccent
                )
                Text(
                    text = "Cloud Gemini tools use Firebase AI Logic with App Check attestation (requires internet). Beat Sync, Silence Removal, Scene Cut Detection, and Audio DSP run locally on-device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
        }

        OutlinedTextField(
            value = aiPrompt,
            onValueChange = { aiPrompt = it },
            label = { Text("Optional Video Topic / Editing Goal for Gemini") },
            placeholder = { Text("e.g. Phnom Penh street food vlog or Angkor travel reel") },
            singleLine = true,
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
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AurisCyanAccent)
                Text("Running studio AI pipeline...", style = MaterialTheme.typography.bodyMedium)
            }
        }

        state.lastAiResult?.let { result ->
            Surface(
                color = if (result.isError) AurisRoseDanger.copy(alpha = 0.14f) else AurisSlateSurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (result.isError) AurisRoseDanger.copy(alpha = 0.7f) else AurisEmeraldSuccess.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${result.title} • ${result.executionMode.badgeLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.isError) AurisRoseDanger else AurisEmeraldSuccess,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = result.summaryMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        Text("On-Device Algorithmic & Audio DSP Tools:", style = MaterialTheme.typography.labelLarge, color = AurisEmeraldSuccess)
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
                    colors = ButtonDefaults.buttonColors(containerColor = AurisEmeraldSuccess.copy(alpha = 0.22f), contentColor = Color.White)
                ) {
                    Text(label)
                }
            }
        }

        Text("Cloud Gemini AI Tools (Requires Internet):", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val cloudTools = listOf(
                "ai_auto_captions" to "AI Auto Captions (Khmer/EN)",
                "ai_bg_removal" to "AI Background Removal Plan",
                "ai_upscale" to "AI Enhancement & Upscale Plan",
                "ai_reframe" to "AI Auto Reframe 9:16 Plan",
                "ai_face_blur" to "AI Privacy & Motion Guide",
                "ai_title_ideas" to "AI Viral Hook & Title Ideas"
            )
            items(cloudTools) { (id, label) ->
                OutlinedButton(
                    onClick = { viewModel.executeAiTool(id, label, aiPrompt) },
                    enabled = !state.isAiProcessing
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AurisCyanAccent, modifier = Modifier.size(16.dp))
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
        Text("Resolution (Hardware Encoder Validated):", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedResolutions) { res ->
                FilterChip(
                    selected = exportState.selectedResolution == res,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedResolution = res) } },
                    label = { Text(res) }
                )
            }
        }

        Text("Frame Rate (FPS):", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedFps) { fps ->
                FilterChip(
                    selected = exportState.selectedFps == fps,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedFps = fps) } },
                    label = { Text("$fps FPS") }
                )
            }
        }

        Text("Codec & Bitrate Profile:", style = MaterialTheme.typography.labelLarge, color = AurisCyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exportState.supportedCodecs) { codec ->
                FilterChip(
                    selected = exportState.selectedCodec == codec,
                    onClick = { viewModel.updateExportSettings { it.copy(selectedCodec = codec) } },
                    label = { Text(codec) }
                )
            }
            val tiers = listOf("Low", "Recommended", "High")
            items(tiers) { tier ->
                FilterChip(
                    selected = exportState.bitrateTier == tier,
                    onClick = { viewModel.updateExportSettings { it.copy(bitrateTier = tier) } },
                    label = { Text("$tier Bitrate") }
                )
            }
        }

        Surface(
            color = AurisSlateSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Format: MP4 (${exportState.selectedCodec})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Aspect: ${state.canvasConfig.aspectRatio} • Duration: ${state.totalDurationMs / 1000}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray
                    )
                }
                Text(
                    text = String.format(Locale.US, "Est. %.1f MB", estimatedMb),
                    style = MaterialTheme.typography.titleMedium,
                    color = AurisCyanAccent,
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
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = AurisCyanAccent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rendering Master MP4... ${exportState.exportProgressPercent}%", style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { viewModel.cancelVideoExport() }) {
                        Text("Cancel Export", color = AurisRoseDanger)
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { viewModel.startVideoExport() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_master_export_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AurisCyanAccent,
                        contentColor = Color(0xFF041318)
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
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}
