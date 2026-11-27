package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EditorBottomSheetType
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisClickable

private data class StudioToolEntry(
    val id: String,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val isSoon: Boolean = false,
    val aspectRatio: String = "9:16",
    val targetSheet: EditorBottomSheetType = EditorBottomSheetType.NONE,
    val opensMediaPicker: Boolean = false
)

private data class ToolCategoryGroup(
    val title: String,
    val items: List<StudioToolEntry>
)

@Composable
fun ToolsScreen(
    isKhmer: Boolean,
    onLaunchTool: (aspectRatio: String, sheet: EditorBottomSheetType) -> Unit,
    onImportMediaClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    val groups = remember {
        listOf(
            ToolCategoryGroup(
                title = "Video",
                items = listOf(
                    StudioToolEntry(
                        id = "tool_item_trim",
                        name = "Smart Trim & Cut",
                        description = "Split clips, trim frames, and ripple delete",
                        icon = Icons.Outlined.ContentCut,
                        aspectRatio = "16:9",
                        targetSheet = EditorBottomSheetType.EDIT
                    ),
                    StudioToolEntry(
                        id = "tool_item_captions",
                        name = "Auto Captions",
                        description = "Khmer Unicode and English subtitle generator",
                        icon = Icons.Outlined.ClosedCaption,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.CAPTIONS
                    ),
                    StudioToolEntry(
                        id = "tool_item_reels",
                        name = "Reels 9:16 Reframe",
                        description = "Fit and reframe clips for vertical social feeds",
                        icon = Icons.Outlined.Smartphone,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.CANVAS
                    ),
                    StudioToolEntry(
                        id = "tool_item_adjust",
                        name = "Color & LUTs",
                        description = "Grade highlights, shadows, and film presets",
                        icon = Icons.Outlined.Tune,
                        aspectRatio = "16:9",
                        targetSheet = EditorBottomSheetType.ADJUST
                    ),
                    StudioToolEntry(
                        id = "tool_item_speed",
                        name = "Speed & Ramp",
                        description = "Velocity curves and smooth slow-motion",
                        icon = Icons.Outlined.Speed,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.SPEED
                    ),
                    StudioToolEntry(
                        id = "tool_item_tracking",
                        name = "Motion Tracking",
                        description = "Pin text and overlays to moving subjects",
                        icon = Icons.Outlined.TrackChanges,
                        isSoon = true
                    )
                )
            ),
            ToolCategoryGroup(
                title = "Audio",
                items = listOf(
                    StudioToolEntry(
                        id = "tool_item_voiceover",
                        name = "Voiceover Studio",
                        description = "Record narration directly onto the audio track",
                        icon = Icons.Outlined.Mic,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.AUDIO
                    ),
                    StudioToolEntry(
                        id = "tool_item_beatsync",
                        name = "Beat Sync",
                        description = "Align cuts and flashes to music beat markers",
                        icon = Icons.Outlined.GraphicEq,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.AUDIO
                    ),
                    StudioToolEntry(
                        id = "tool_item_vocal_iso",
                        name = "Vocal Isolation",
                        description = "Separate dialogue cleanly from ambient noise",
                        icon = Icons.Outlined.RecordVoiceOver,
                        isSoon = true
                    )
                )
            ),
            ToolCategoryGroup(
                title = "Media",
                items = listOf(
                    StudioToolEntry(
                        id = "tool_item_import",
                        name = "Import Media",
                        description = "Pick videos and photos from device gallery",
                        icon = Icons.Outlined.VideoLibrary,
                        opensMediaPicker = true
                    ),
                    StudioToolEntry(
                        id = "tool_item_overlay",
                        name = "PIP & Chroma Key",
                        description = "Layer overlays, geometric masks, and green screen",
                        icon = Icons.Outlined.Layers,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.OVERLAY
                    ),
                    StudioToolEntry(
                        id = "tool_item_ai_tools",
                        name = "Smart AI Studio",
                        description = "Scene cut detection, silence cut, and hooks",
                        icon = Icons.Outlined.AutoAwesome,
                        aspectRatio = "9:16",
                        targetSheet = EditorBottomSheetType.AI_TOOLS
                    ),
                    StudioToolEntry(
                        id = "tool_item_stock",
                        name = "Stock Media Vault",
                        description = "Royalty-free B-roll, LUTs, and SFX packs",
                        icon = Icons.Outlined.CloudDownload,
                        isSoon = true
                    )
                )
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .testTag("tools_screen"),
        contentPadding = PaddingValues(
            start = spacing.screenPadding,
            end = spacing.screenPadding,
            top = spacing.md,
            bottom = spacing.sectionGap
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isKhmer) "ឧបករណ៍ • Tools" else "Tools",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isKhmer) {
                        "ជ្រើសរើសឧបករណ៍កាត់តវីដេអូ សំឡេង និងមេឌៀ"
                    } else {
                        "Studio utilities grouped by video, audio, and media"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        }

        groups.forEach { group ->
            item(key = group.title) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            group.items.forEachIndexed { index, tool ->
                                ToolListRow(
                                    tool = tool,
                                    onClick = {
                                        if (tool.opensMediaPicker) {
                                            onImportMediaClick()
                                        } else {
                                            onLaunchTool(tool.aspectRatio, tool.targetSheet)
                                        }
                                    }
                                )
                                if (index < group.items.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = spacing.md),
                                        thickness = 1.dp,
                                        color = colors.divider
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(spacing.xs))
        }
    }
}

@Composable
private fun ToolListRow(
    tool: StudioToolEntry,
    onClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    val rowModifier = if (!tool.isSoon) {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .aurisClickable(onClick = onClick)
            .padding(horizontal = spacing.md, vertical = 12.dp)
            .testTag(tool.id)
    } else {
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = spacing.md, vertical = 12.dp)
            .testTag(tool.id)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (tool.isSoon) colors.surface2 else colors.amberSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = tool.name,
                tint = if (tool.isSoon) colors.muted else colors.amber,
                modifier = Modifier.size(spacing.iconSize)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = tool.name,
                style = MaterialTheme.typography.titleMedium,
                color = if (tool.isSoon) colors.muted else colors.text,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (tool.isSoon) {
            Surface(
                color = colors.surface2,
                shape = RoundedCornerShape(radius.chip)
            ) {
                Text(
                    text = "Soon",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Open ${tool.name}",
                tint = colors.muted,
                modifier = Modifier.size(spacing.iconSize)
            )
        }
    }
}
