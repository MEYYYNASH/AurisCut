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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AurisCutCatalog
import com.example.model.CatalogCategoryGroup
import com.example.model.CatalogToolItem
import com.example.model.EditorBottomSheetType
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisClickable

@Composable
fun ToolsScreen(
    isKhmer: Boolean,
    onLaunchTool: (aspectRatio: String, sheet: EditorBottomSheetType) -> Unit,
    onImportMediaClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredGroups: List<CatalogCategoryGroup> = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            AurisCutCatalog.referenceCategories
        } else {
            AurisCutCatalog.referenceCategories.mapNotNull { group ->
                val catMatches = group.categoryName.lowercase().contains(q) ||
                    group.summary.lowercase().contains(q)
                val matchingTools = if (catMatches) {
                    group.tools
                } else {
                    group.tools.filter {
                        it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
                    }
                }
                if (matchingTools.isNotEmpty()) group.copy(tools = matchingTools) else null
            }
        }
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
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isKhmer) "ឧបករណ៍ • Tools" else "Studio Tools",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isKhmer) {
                            "ប្រព័ន្ធឧបករណ៍កាត់តវីដេអូ សំឡេង រូបភាព និង AI ទាំង ១៨ ប្រភេទ"
                        } else {
                            "All 18 editing suites ready to launch directly in the timeline"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted
                    )
                }
                Surface(
                    color = colors.amberSoft,
                    shape = RoundedCornerShape(radius.chip)
                ) {
                    Text(
                        text = "${AurisCutCatalog.referenceCategories.size} Suites",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.amber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search tools (e.g. Trim, Curves, Draw, Stabilize, Export)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search Tools",
                        tint = colors.muted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear Search",
                                tint = colors.muted
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(radius.button),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.amber,
                    unfocusedBorderColor = colors.divider,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    cursorColor = colors.amber
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_search_input")
            )
        }

        items(filteredGroups, key = { it.categoryName }) { group ->
            val catIcon = categoryIconFor(group.categoryName)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = catIcon,
                        contentDescription = null,
                        tint = colors.amber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = group.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = group.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radius.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.divider)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        group.tools.forEachIndexed { index, tool ->
                            CatalogToolListRow(
                                tool = tool,
                                icon = catIcon,
                                onClick = {
                                    when {
                                        tool.opensMediaPicker -> onImportMediaClick()
                                        tool.opensAudioPicker -> onLaunchTool("9:16", EditorBottomSheetType.AUDIO)
                                        else -> onLaunchTool("9:16", tool.targetSheet)
                                    }
                                }
                            )
                            if (index < group.tools.lastIndex) {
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

        if (filteredGroups.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radius.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.divider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No matching studio tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Try searching for Trim, Speed, Mask, Color, Audio, Captions, Draw, or Export.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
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
private fun CatalogToolListRow(
    tool: CatalogToolItem,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .aurisClickable(onClick = onClick)
            .padding(horizontal = spacing.md, vertical = 12.dp)
            .testTag(tool.id),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.amberSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tool.name,
                tint = colors.amber,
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
                color = colors.text,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = "Open ${tool.name}",
            tint = colors.muted,
            modifier = Modifier.size(spacing.iconSize)
        )
    }
}

private fun categoryIconFor(categoryName: String): ImageVector = when {
    categoryName.contains("Timeline", true) -> Icons.Outlined.ContentCut
    categoryName.contains("Speed", true) -> Icons.Outlined.Speed
    categoryName.contains("Transform", true) -> Icons.Outlined.AspectRatio
    categoryName.contains("Keyframe", true) -> Icons.Outlined.Animation
    categoryName.contains("Mask", true) -> Icons.Outlined.Layers
    categoryName.contains("Effect", true) -> Icons.Outlined.AutoFixHigh
    categoryName.contains("Transition", true) -> Icons.Outlined.SwapHoriz
    categoryName.contains("Color", true) -> Icons.Outlined.ColorLens
    categoryName.contains("Audio", true) -> Icons.Outlined.MusicNote
    categoryName.contains("Text", true) -> Icons.Outlined.TextFields
    categoryName.contains("Caption", true) -> Icons.Outlined.ClosedCaption
    categoryName.contains("Sticker", true) || categoryName.contains("Draw", true) -> Icons.Outlined.Brush
    categoryName.contains("Photo", true) -> Icons.Outlined.Image
    categoryName.contains("AI", true) -> Icons.Outlined.AutoAwesome
    categoryName.contains("Tracking", true) -> Icons.Outlined.CenterFocusStrong
    categoryName.contains("Export", true) -> Icons.Outlined.FileUpload
    categoryName.contains("Preset", true) -> Icons.Outlined.Style
    else -> Icons.Outlined.FolderOpen
}
