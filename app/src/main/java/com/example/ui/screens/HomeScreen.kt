package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ProjectEntity
import com.example.model.EditorBottomSheetType
import com.example.ui.components.AurisCutLogoTile
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.KhmerKantumruyFontFamily
import com.example.ui.theme.aurisClickable
import com.example.ui.theme.aurisPressScale
import com.example.ui.theme.rememberAurisShimmerBrush
import com.example.update.OtaUpdateState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    projects: List<ProjectEntity>,
    isKhmer: Boolean,
    isLoadingProjects: Boolean = false,
    otaUpdateState: OtaUpdateState = OtaUpdateState.Idle,
    onUpdateBannerClick: () -> Unit = {},
    onNewProjectClick: () -> Unit,
    onQuickToolClick: (String, EditorBottomSheetType) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDuplicateProject: (Long) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onSettingsClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    var projectToRename by remember { mutableStateOf<ProjectEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val recentRows = remember(projects, columns) {
            projects.take(6).chunked(columns)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(
                start = spacing.screenPadding,
                end = spacing.screenPadding,
                top = spacing.md,
                bottom = spacing.sectionGap
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.lg)
        ) {
            // 1. HEADER — Logo + "AurisCut" left, Gear right
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        AurisCutLogoTile(
                            size = 40.dp,
                            contentDescription = "AurisCut Logo"
                        )
                        Column {
                            Text(
                                text = "AurisCut",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.text,
                                fontWeight = FontWeight.Bold
                            )
                            if (isKhmer) {
                                Text(
                                    text = "ស្ទូឌីយោកាត់តវីដេអូ",
                                    fontFamily = KhmerKantumruyFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.amber
                                )
                            }
                        }
                    }

                    val settingsInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    Surface(
                        color = colors.surface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.divider),
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .aurisPressScale(settingsInteraction)
                    ) {
                        IconButton(
                            onClick = onSettingsClick,
                            interactionSource = settingsInteraction,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = colors.text,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                        }
                    }
                }
            }

            // Optional OTA Update Banner when active
            if (otaUpdateState is OtaUpdateState.UpdateAvailable ||
                otaUpdateState is OtaUpdateState.Downloading ||
                otaUpdateState is OtaUpdateState.Paused ||
                otaUpdateState is OtaUpdateState.ReadyToInstall ||
                otaUpdateState is OtaUpdateState.PermissionRequired
            ) {
                item {
                    OtaHomeBanner(
                        state = otaUpdateState,
                        onBannerClick = onUpdateBannerClick
                    )
                }
            }

            // 2. HERO CARD — "Create a video" / "Start editing your next video" / inverted "+ New Project"
            item {
                val heroBtnInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_create_card"),
                    shape = RoundedCornerShape(radius.cardLarge),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.divider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        colors.surface,
                                        colors.surface2.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(radius.pill))
                                .background(colors.amberSoft)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isKhmer) "ស្ទូឌីយោ 4K • អក្សរខ្មែរ" else "STUDIO TIMELINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = if (isKhmer) "Create a video • បង្កើតវីដេអូ" else "Create a video",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.text,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (isKhmer) {
                                "ចាប់ផ្តើមកាត់តវីដេអូបន្ទាប់របស់អ្នក"
                            } else {
                                "Start editing your next video"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.muted
                        )

                        Spacer(modifier = Modifier.height(spacing.grid))

                        Button(
                            onClick = onNewProjectClick,
                            interactionSource = heroBtnInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .aurisPressScale(heroBtnInteraction)
                                .testTag("new_project_button"),
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.invertedBg,
                                contentColor = colors.invertedText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Spacer(modifier = Modifier.width(spacing.xs))
                            Text(
                                text = "+ New Project",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. QUICK TOOLS — 3 cards (Captions, Trim, Reels)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(
                        text = if (isKhmer) "Quick Tools • ឧបករណ៍រហ័ស" else "Quick Tools",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        QuickToolCard(
                            title = "Captions",
                            subtitle = if (isKhmer) "អក្សររត់" else "Auto SRT",
                            icon = Icons.Outlined.ClosedCaption,
                            testTag = "quick_tool_captions",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickToolClick("9:16", EditorBottomSheetType.CAPTIONS) }
                        )
                        QuickToolCard(
                            title = "Trim",
                            subtitle = if (isKhmer) "កាត់តរហ័ស" else "Cut & Split",
                            icon = Icons.Outlined.ContentCut,
                            testTag = "quick_tool_trim",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickToolClick("16:9", EditorBottomSheetType.EDIT) }
                        )
                        QuickToolCard(
                            title = "Reels",
                            subtitle = if (isKhmer) "វីដេអូ 9:16" else "9:16 Frame",
                            icon = Icons.Outlined.Smartphone,
                            testTag = "quick_tool_reels",
                            modifier = Modifier.weight(1f),
                            onClick = { onQuickToolClick("9:16", EditorBottomSheetType.CANVAS) }
                        )
                    }
                }
            }

            // 4. RECENT PROJECTS HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKhmer) "Recent projects • គម្រោងថ្មីៗ" else "Recent projects",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                    if (projects.isNotEmpty()) {
                        Surface(
                            color = colors.surface,
                            shape = RoundedCornerShape(radius.pill),
                            border = BorderStroke(1.dp, colors.divider)
                        ) {
                            Text(
                                text = "${projects.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 5. RECENT PROJECTS 2-COLUMN GRID / SHIMMER / EMPTY STATE
            when {
                isLoadingProjects -> {
                    item {
                        RecentProjectsShimmerGrid(columns = columns)
                    }
                }
                projects.isEmpty() -> {
                    item {
                        EmptyRecentProjectsCard(
                            isKhmer = isKhmer,
                            onStartFirstVideo = onNewProjectClick
                        )
                    }
                }
                else -> {
                    items(recentRows, key = { row -> row.joinToString("_") { it.id.toString() } }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            rowItems.forEach { project ->
                                ProjectGridCard(
                                    project = project,
                                    onClick = { onOpenProject(project) },
                                    onRenameClick = {
                                        projectToRename = project
                                        renameText = project.title
                                    },
                                    onDuplicateClick = { onDuplicateProject(project.id) },
                                    onDeleteClick = { onDeleteProject(project.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (projectToRename != null) {
        val target = projectToRename!!
        AlertDialog(
            onDismissRequest = { projectToRename = null },
            containerColor = colors.surface,
            titleContentColor = colors.text,
            textContentColor = colors.muted,
            title = { Text("Rename project", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Project title") },
                    singleLine = true,
                    shape = RoundedCornerShape(radius.button),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_project_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameProject(target.id, renameText)
                        projectToRename = null
                    },
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.amber,
                        contentColor = colors.onAmber
                    ),
                    modifier = Modifier.testTag("confirm_rename_button")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToRename = null }) {
                    Text("Cancel", color = colors.muted)
                }
            }
        )
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(radius.cardCompact))
            .aurisClickable(onClick = onClick)
            .testTag(testTag),
        color = colors.surface,
        shape = RoundedCornerShape(radius.cardCompact),
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface2),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.amber,
                    modifier = Modifier.size(spacing.iconSize)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProjectGridCard(
    project: ProjectEntity,
    onClick: () -> Unit,
    onMoreClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onDuplicateClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(radius.card))
            .aurisClickable(onClick = onClick)
            .testTag("project_item_card_${project.id}"),
        shape = RoundedCornerShape(radius.card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(radius.thumbnail))
                    .background(colors.surface2)
            ) {
                if (!project.thumbnailUri.isNullOrBlank()) {
                    AsyncImage(
                        model = project.thumbnailUri,
                        contentDescription = project.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(colors.surface2, colors.surface)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = null,
                                tint = colors.amber.copy(alpha = 0.8f),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = project.aspectRatio,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x99141414))
                            )
                        )
                )

                // Duration Pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    color = Color(0xCC141414),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formatDurationLabel(project.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF2F2F2),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Options button (>= 48dp touch target)
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    IconButton(
                        onClick = {
                            if (onMoreClick != null) onMoreClick()
                            else menuExpanded = true
                        },
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .testTag("project_more_menu_${project.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xA6141414)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "Project options",
                                tint = Color(0xFFF2F2F2),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (onMoreClick == null) {
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = colors.surface2
                        ) {
                            onRenameClick?.let { rename ->
                                DropdownMenuItem(
                                    text = { Text("Rename", color = colors.text) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = colors.text)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        rename()
                                    }
                                )
                            }
                            onDuplicateClick?.let { dup ->
                                DropdownMenuItem(
                                    text = { Text("Duplicate", color = colors.text) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.FileCopy, contentDescription = null, tint = colors.text)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        dup()
                                    }
                                )
                            }
                            onDeleteClick?.let { del ->
                                DropdownMenuItem(
                                    text = { Text("Move to Trash", color = colors.danger) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = colors.danger)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        del()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = colors.amberSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = project.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amber,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = formatRelativeDate(project.lastModifiedMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RecentProjectsShimmerGrid(
    columns: Int = 2,
    rows: Int = 2
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius
    val shimmerBrush = rememberAurisShimmerBrush()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_projects_shimmer"),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                repeat(columns) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(radius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(radius.thumbnail))
                                    .background(shimmerBrush)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(shimmerBrush)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(48.dp)
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(shimmerBrush)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(shimmerBrush)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRecentProjectsCard(
    isKhmer: Boolean,
    onStartFirstVideo: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_recent_projects_card"),
        shape = RoundedCornerShape(radius.card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.amberSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VideoLibrary,
                    contentDescription = null,
                    tint = colors.amber,
                    modifier = Modifier.size(spacing.iconSize)
                )
            }
            Text(
                text = if (isKhmer) "មិនទាន់មានគម្រោងនៅឡើយទេ" else "No recent projects",
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isKhmer) {
                    "ចុច + New Project ដើម្បីចាប់ផ្តើមកាត់តវីដេអូដំបូងរបស់អ្នក។"
                } else {
                    "Start editing your first video and your drafts will appear here."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(spacing.grid))
            OutlinedButton(
                onClick = onStartFirstVideo,
                interactionSource = interaction,
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier
                    .height(spacing.minTouchTarget)
                    .aurisPressScale(interaction)
                    .testTag("empty_state_create_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = colors.amber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Text(
                    text = "New Project",
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

fun formatDurationLabel(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatRelativeDate(timestampMs: Long): String {
    val now = System.currentTimeMillis()
    val diffMs = (now - timestampMs).coerceAtLeast(0L)
    return when {
        diffMs < 60_000L -> "Just now"
        diffMs < 3_600_000L -> "${(diffMs / 60_000L).coerceAtLeast(1L)}m ago"
        diffMs < 86_400_000L -> "${(diffMs / 3_600_000L).coerceAtLeast(1L)}h ago"
        diffMs < 172_800_000L -> "Yesterday"
        else -> SimpleDateFormat("MMM d", Locale.US).format(Date(timestampMs))
    }
}
