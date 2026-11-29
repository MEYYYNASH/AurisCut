package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StudioToolCatalog200
import com.example.model.StudioToolCategory
import com.example.model.StudioToolDefinition
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.KhmerKantumruyFontFamily
import com.example.ui.theme.aurisClickable

private fun iconForStudioCategory(category: StudioToolCategory): ImageVector = when (category) {
    StudioToolCategory.EDITING -> Icons.Outlined.ContentCut
    StudioToolCategory.TIMELINE -> Icons.Outlined.ViewTimeline
    StudioToolCategory.VIDEO -> Icons.Outlined.Speed
    StudioToolCategory.AUDIO -> Icons.Outlined.MusicNote
    StudioToolCategory.TEXT -> Icons.Outlined.TextFields
    StudioToolCategory.CAPTIONS -> Icons.Outlined.ClosedCaption
    StudioToolCategory.EFFECTS -> Icons.Outlined.AutoFixHigh
    StudioToolCategory.COLOR -> Icons.Outlined.ColorLens
    StudioToolCategory.TRANSITIONS -> Icons.Outlined.MovieFilter
    StudioToolCategory.KEYFRAMES -> Icons.Outlined.Animation
    StudioToolCategory.OVERLAY -> Icons.Outlined.Layers
}

@Composable
fun ToolsScreen(
    isKhmer: Boolean,
    hasActiveProject: Boolean,
    onExecuteTool: (StudioToolDefinition) -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedCategory = remember(selectedCategoryName) {
        StudioToolCategory.entries.firstOrNull { it.name == selectedCategoryName }
    }

    val categoryCounts = remember {
        StudioToolCategory.entries.associateWith { cat ->
            StudioToolCatalog200.toolsForCategory(cat).size
        }
    }

    val filteredTools = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        StudioToolCatalog200.allTools.filter { tool ->
            val categoryMatch = selectedCategory == null || tool.category == selectedCategory
            if (!categoryMatch) return@filter false
            if (q.isEmpty()) return@filter true
            tool.titleEn.lowercase().contains(q) ||
                tool.descEn.lowercase().contains(q) ||
                tool.titleKm.contains(q) ||
                tool.descKm.contains(q) ||
                tool.category.labelEn.lowercase().contains(q) ||
                tool.category.labelKm.contains(q) ||
                tool.id.lowercase().contains(q)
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "tools_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isKhmer) "ឧបករណ៍កាត់ត" else "Tools",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.text,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Surface(
                        color = colors.amberSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("tools_count_badge")
                    ) {
                        Text(
                            text = if (isKhmer) {
                                "${StudioToolCatalog200.allTools.size} ដំណើរការផ្ទាល់"
                            } else {
                                "${StudioToolCatalog200.allTools.size} Active"
                            },
                            fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.amber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    text = if (isKhmer) {
                        if (hasActiveProject) {
                            "ចុចឧបករណ៍ណាមួយដើម្បីអនុវត្តភ្លាមៗលើគម្រោងថ្មីបំផុតរបស់អ្នក"
                        } else {
                            "ជ្រើសរើសឧបករណ៍ណាមួយ ដើម្បីនាំចូលវីដេអូ និងអនុវត្តភ្លាមៗ"
                        }
                    } else {
                        if (hasActiveProject) {
                            "Tap any of the 200 real tools to run directly on your active project"
                        } else {
                            "Tap any of the 200 real tools to pick a clip and execute immediately"
                        }
                    },
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        }

        item(key = "tools_search_bar") {
            StudioToolsSearchField(
                query = searchQuery,
                isKhmer = isKhmer,
                onQueryChange = { searchQuery = it },
                modifier = Modifier.testTag("tools_search_input")
            )
        }

        item(key = "tools_category_chips") {
            StudioCategoryFilterRow(
                selectedCategory = selectedCategory,
                categoryCounts = categoryCounts,
                totalCount = StudioToolCatalog200.allTools.size,
                isKhmer = isKhmer,
                onSelectCategory = { selectedCategoryName = it?.name }
            )
        }

        item(key = "tools_result_summary") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        selectedCategory != null -> if (isKhmer) selectedCategory.labelKm else selectedCategory.labelEn.uppercase()
                        searchQuery.isNotBlank() -> if (isKhmer) "លទ្ធផលស្វែងរក" else "MATCHING TOOLS"
                        else -> if (isKhmer) "ឧបករណ៍ទាំងអស់" else "ALL STUDIO TOOLS"
                    },
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.muted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filteredTools.size} / ${StudioToolCatalog200.allTools.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.amber,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("tools_filtered_count")
                )
            }
        }

        if (filteredTools.isEmpty()) {
            item(key = "tools_empty") {
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(radius.card),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Brush,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (isKhmer) {
                                "រកមិនឃើញឧបករណ៍ \"$searchQuery\" ទេ"
                            } else {
                                "No tools match \"$searchQuery\""
                            },
                            fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = filteredTools,
                key = { _, tool -> tool.id }
            ) { index, tool ->
                StudioToolActionRow(
                    tool = tool,
                    indexNumber = index + 1,
                    isKhmer = isKhmer,
                    onClick = { onExecuteTool(tool) }
                )
            }
        }

        item(key = "tools_bottom_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Editor200ToolsBottomSheet(
    isKhmer: Boolean,
    onExecuteTool: (StudioToolDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AurisTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<StudioToolCategory?>(null) }

    val categoryCounts = remember {
        StudioToolCategory.entries.associateWith { cat ->
            StudioToolCatalog200.toolsForCategory(cat).size
        }
    }

    val filteredTools = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        StudioToolCatalog200.allTools.filter { tool ->
            val categoryMatch = selectedCategory == null || tool.category == selectedCategory
            if (!categoryMatch) return@filter false
            if (q.isEmpty()) return@filter true
            tool.titleEn.lowercase().contains(q) ||
                tool.descEn.lowercase().contains(q) ||
                tool.titleKm.contains(q) ||
                tool.descKm.contains(q) ||
                tool.category.labelEn.lowercase().contains(q) ||
                tool.category.labelKm.contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bg,
        contentColor = colors.text,
        dragHandle = null,
        modifier = Modifier.testTag("editor_200_tools_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isKhmer) "ឧបករណ៍កាត់តទាំង 200" else "All 200 Studio Tools",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = colors.amberSoft,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${filteredTools.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("editor_200_tools_close")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = if (isKhmer) "បិទ" else "Close",
                        tint = colors.muted
                    )
                }
            }

            StudioToolsSearchField(
                query = searchQuery,
                isKhmer = isKhmer,
                onQueryChange = { searchQuery = it },
                modifier = Modifier.testTag("editor_200_tools_search")
            )

            StudioCategoryFilterRow(
                selectedCategory = selectedCategory,
                categoryCounts = categoryCounts,
                totalCount = StudioToolCatalog200.allTools.size,
                isKhmer = isKhmer,
                onSelectCategory = { selectedCategory = it }
            )

            HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(
                    items = filteredTools,
                    key = { _, tool -> tool.id }
                ) { index, tool ->
                    StudioToolActionRow(
                        tool = tool,
                        indexNumber = index + 1,
                        isKhmer = isKhmer,
                        onClick = { onExecuteTool(tool) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioToolsSearchField(
    query: String,
    isKhmer: Boolean,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = if (isKhmer) {
                    "ស្វែងរកក្នុង 200 ឧបករណ៍ (ឧ. Split, Glitch, Khmer, 4K)..."
                } else {
                    "Search 200 real tools (Split, Glitch, Khmer, Bass, SRT)..."
                },
                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = if (isKhmer) "ស្វែងរក" else "Search",
                tint = colors.muted
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = if (isKhmer) "សម្អាត" else "Clear",
                        tint = colors.muted
                    )
                }
            }
        },
        shape = RoundedCornerShape(radius.button),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.amber,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedTextColor = colors.text,
            unfocusedTextColor = colors.text,
            cursorColor = colors.amber
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun StudioCategoryFilterRow(
    selectedCategory: StudioToolCategory?,
    categoryCounts: Map<StudioToolCategory, Int>,
    totalCount: Int,
    isKhmer: Boolean,
    onSelectCategory: (StudioToolCategory?) -> Unit
) {
    val colors = AurisTheme.colors

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "cat_all") {
            val selected = selectedCategory == null
            Surface(
                color = if (selected) colors.amber else colors.surface,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable { onSelectCategory(null) }
                    .testTag("tools_cat_chip_all")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isKhmer) "ទាំងអស់ · $totalCount" else "All · $totalCount",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) colors.onAmber else colors.text
                    )
                }
            }
        }

        items(StudioToolCategory.entries, key = { it.name }) { category ->
            val selected = selectedCategory == category
            val count = categoryCounts[category] ?: 0
            Surface(
                color = if (selected) colors.amber else colors.surface,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .aurisClickable { onSelectCategory(if (selected) null else category) }
                    .testTag("tools_cat_chip_${category.name}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = iconForStudioCategory(category),
                        contentDescription = null,
                        tint = if (selected) colors.onAmber else colors.amber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${if (isKhmer) category.labelKm else category.labelEn} · $count",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) colors.onAmber else colors.text
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioToolActionRow(
    tool: StudioToolDefinition,
    indexNumber: Int,
    isKhmer: Boolean,
    onClick: () -> Unit
) {
    val colors = AurisTheme.colors

    Surface(
        color = colors.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .clip(RoundedCornerShape(16.dp))
            .aurisClickable(onClick = onClick)
            .testTag("tool_row_${tool.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface2),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForStudioCategory(tool.category),
                    contentDescription = null,
                    tint = colors.amber,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#$indexNumber",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isKhmer) tool.titleKm else tool.titleEn,
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.text,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Text(
                    text = if (isKhmer) tool.descKm else tool.descEn,
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = if (isKhmer) "ដំណើរការឧបករណ៍" else "Run tool",
                tint = colors.muted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
