package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ProjectEntity
import com.example.model.EditorBottomSheetType
import com.example.ui.components.AurisCutLogoTile
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.EditorMonoFontFamily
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
    versionLabel: String = "v1.2.6",
    isLoadingProjects: Boolean = false,
    otaUpdateState: OtaUpdateState = OtaUpdateState.Idle,
    onUpdateBannerClick: () -> Unit = {},
    onNewProjectClick: () -> Unit,
    onQuickToolClick: (String, EditorBottomSheetType) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDuplicateProject: (Long) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onViewAllProjectsClick: () -> Unit = {},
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
        val recentProjects = remember(projects) { projects.take(6) }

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. MINIMAL TOP HEADER — Bold Wordmark Left, Settings Pill Right
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AurisCutLogoTile(
                            size = 34.dp,
                            contentDescription = "AurisCut Logo"
                        )
                        Text(
                            text = "AurisCut",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.text,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    val settingsInteraction = remember { MutableInteractionSource() }
                    Surface(
                        color = colors.surface,
                        shape = RoundedCornerShape(radius.pill),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(radius.pill))
                            .aurisPressScale(settingsInteraction)
                            .aurisClickable(onClick = onSettingsClick)
                            .testTag("home_settings_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = if (isKhmer) "ការកំណត់" else "Settings",
                                tint = colors.text,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isKhmer) "ការកំណត់" else "Settings",
                                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.text,
                                fontWeight = FontWeight.SemiBold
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

            // 2. FOUR COMPACT QUICK ACTION TILES (Reference-inspired minimal square row)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompactQuickTile(
                        label = if (isKhmer) "កាត់ត" else "Trim",
                        icon = Icons.Outlined.ContentCut,
                        isKhmer = isKhmer,
                        testTag = "quick_tool_trim",
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickToolClick("16:9", EditorBottomSheetType.EDIT) }
                    )
                    CompactQuickTile(
                        label = if (isKhmer) "ចំណងជើង" else "Captions",
                        icon = Icons.Outlined.ClosedCaption,
                        isKhmer = isKhmer,
                        testTag = "quick_tool_captions",
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickToolClick("9:16", EditorBottomSheetType.CAPTIONS) }
                    )
                    CompactQuickTile(
                        label = if (isKhmer) "សំឡេង" else "Audio",
                        icon = Icons.Outlined.MusicNote,
                        isKhmer = isKhmer,
                        testTag = "quick_tool_audio",
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickToolClick("9:16", EditorBottomSheetType.AUDIO) }
                    )
                    CompactQuickTile(
                        label = if (isKhmer) "រីល 9:16" else "Reels",
                        icon = Icons.Outlined.Smartphone,
                        isKhmer = isKhmer,
                        testTag = "quick_tool_reels",
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickToolClick("9:16", EditorBottomSheetType.CANVAS) }
                    )
                }
            }

            // 3. HIGH-CONTRAST HERO "NEW PROJECT" CARD (Dashed circular + button on right)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(radius.cardLarge))
                        .aurisClickable(onClick = onNewProjectClick)
                        .testTag("new_project_button"),
                    shape = RoundedCornerShape(radius.cardLarge),
                    color = colors.heroCardBg
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 22.dp)
                            .testTag("hero_create_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isKhmer) "គម្រោងថ្មី" else "NEW PROJECT",
                                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.heroCardText,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = if (isKhmer) 0.sp else (-0.4).sp
                            )
                            Text(
                                text = if (isKhmer) {
                                    "ជ្រើសរើសវីដេអូ ឬរូបភាពដើម្បីចាប់ផ្តើម"
                                } else if (projects.isEmpty()) {
                                    "Tap to pick clips and start editing"
                                } else {
                                    "${projects.size} studio drafts saved locally"
                                },
                                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.heroCardMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = colors.amber,
                                shape = RoundedCornerShape(radius.pill)
                            ) {
                                Text(
                                    text = versionLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onAmber,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Tactile dashed circle with centered + icon
                        Box(
                            modifier = Modifier.size(84.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val dashColor = colors.heroCardMuted.copy(alpha = 0.55f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = dashColor,
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(10f, 8f),
                                            0f
                                        )
                                    )
                                )
                            }
                            Surface(
                                color = colors.heroCardText,
                                shape = CircleShape,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = if (isKhmer) "បង្កើតគម្រោងថ្មី" else "New Project",
                                        tint = colors.heroCardBg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. PROJECTS SECTION HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKhmer) "គម្រោងរបស់អ្នក" else "PROJECTS",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = if (isKhmer) 0.sp else 0.4.sp
                    )
                    if (projects.isNotEmpty()) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(radius.pill),
                            border = BorderStroke(1.dp, colors.divider),
                            modifier = Modifier
                                .clip(RoundedCornerShape(radius.pill))
                                .aurisClickable(onClick = onViewAllProjectsClick)
                                .testTag("home_view_all_projects_btn")
                        ) {
                            Text(
                                text = if (isKhmer) "មើលទាំងអស់ (${projects.size})" else "View all (${projects.size})",
                                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.text,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 5. CLEAN HORIZONTAL PROJECT LIST / SHIMMER / EMPTY STATE
            when {
                isLoadingProjects -> {
                    item {
                        RecentProjectsShimmerGrid(columns = 1, rows = 3)
                    }
                }
                recentProjects.isEmpty() -> {
                    item {
                        EmptyRecentProjectsCard(
                            isKhmer = isKhmer,
                            onStartFirstVideo = onNewProjectClick
                        )
                    }
                }
                else -> {
                    items(recentProjects, key = { it.id }) { project ->
                        HomeProjectRowCard(
                            project = project,
                            onClick = { onOpenProject(project) },
                            onRenameClick = {
                                projectToRename = project
                                renameText = project.title
                            },
                            onDuplicateClick = { onDuplicateProject(project.id) },
                            onDeleteClick = { onDeleteProject(project.id) }
                        )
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
            shape = RoundedCornerShape(radius.sheet),
            title = {
                Text(
                    text = if (isKhmer) "ប្តូរឈ្មោះគម្រោង" else "Rename project",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(if (isKhmer) "ឈ្មោះគម្រោង" else "Project title") },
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
                    Text(if (isKhmer) "រក្សាទុក" else "Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { projectToRename = null }) {
                    Text(if (isKhmer) "បោះបង់" else "Cancel", color = colors.muted)
                }
            }
        )
    }
}

@Composable
private fun CompactQuickTile(
    label: String,
    icon: ImageVector,
    isKhmer: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AurisTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .aurisClickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = colors.surface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = colors.text,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = label,
            fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeProjectRowCard(
    project: ProjectEntity,
    onClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDuplicateClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = AurisTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .aurisClickable(onClick = onClick)
            .testTag("project_item_card_${project.id}"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left rounded square thumbnail
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface2),
                contentAlignment = Alignment.Center
            ) {
                if (!project.thumbnailUri.isNullOrBlank()) {
                    AsyncImage(
                        model = project.thumbnailUri,
                        contentDescription = project.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.VideoLibrary,
                        contentDescription = null,
                        tint = colors.amber.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Center title + metadata
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${project.aspectRatio} • ${project.status}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRelativeDate(project.lastModifiedMs),
                        fontFamily = EditorMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted.copy(alpha = 0.8f)
                    )
                    Text(
                        text = formatDurationLabel(project.durationMs),
                        fontFamily = EditorMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted.copy(alpha = 0.8f)
                    )
                }
            }

            // Right overflow menu (>= 48dp touch target)
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("project_more_menu_${project.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "Project options",
                        tint = colors.muted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surface2
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", color = colors.text) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Edit, contentDescription = null, tint = colors.text)
                        },
                        onClick = {
                            menuExpanded = false
                            onRenameClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate", color = colors.text) },
                        leadingIcon = {
                            Icon(Icons.Outlined.FileCopy, contentDescription = null, tint = colors.text)
                        },
                        onClick = {
                            menuExpanded = false
                            onDuplicateClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Move to Trash", color = colors.danger) },
                        leadingIcon = {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = colors.danger)
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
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
            .clip(RoundedCornerShape(radius.cardCompact))
            .aurisClickable(onClick = onClick)
            .testTag("project_item_card_${project.id}"),
        shape = RoundedCornerShape(radius.cardCompact),
        color = colors.surface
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
                        Icon(
                            imageVector = Icons.Outlined.VideoLibrary,
                            contentDescription = null,
                            tint = colors.amber.copy(alpha = 0.8f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x990E0E10))
                            )
                        )
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    color = Color(0xCC0E0E10),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formatDurationLabel(project.durationMs),
                        fontFamily = EditorMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF4F4F6),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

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
                                .background(Color(0xA60E0E10)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreHoriz,
                                contentDescription = "Project options",
                                tint = Color(0xFFF4F4F6),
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
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Text(
                        text = project.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amber,
                        fontWeight = FontWeight.SemiBold
                    )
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
    columns: Int = 1,
    rows: Int = 3
) {
    val colors = AurisTheme.colors
    val shimmerBrush = rememberAurisShimmerBrush()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_projects_shimmer"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rows) {
            if (columns <= 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surface
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(shimmerBrush)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(shimmerBrush)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.4f)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(shimmerBrush)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(columns) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            color = colors.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(shimmerBrush)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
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
    val radius = AurisTheme.radius

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius.card))
            .aurisClickable(onClick = onStartFirstVideo)
            .testTag("empty_recent_projects_card"),
        shape = RoundedCornerShape(radius.card),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.amberSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VideoLibrary,
                    contentDescription = null,
                    tint = colors.amber,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = if (isKhmer) "មិនទាន់មានគម្រោងនៅឡើយទេ" else "No projects yet",
                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                style = MaterialTheme.typography.titleMedium,
                color = colors.text,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isKhmer) {
                    "ចុចកាត គម្រោងថ្មី ខាងលើដើម្បីចាប់ផ្តើមកាត់ត។"
                } else {
                    "Tap NEW PROJECT above to pick your clips and start editing."
                },
                fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
                textAlign = TextAlign.Center
            )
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
        else -> SimpleDateFormat("dd MMM yy", Locale.US).format(Date(timestampMs))
    }
}
