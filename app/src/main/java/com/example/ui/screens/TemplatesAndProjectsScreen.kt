package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProjectEntity
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisPressScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    activeProjects: List<ProjectEntity>,
    trashProjects: List<ProjectEntity>,
    isKhmer: Boolean,
    onNewProjectClick: () -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDuplicateProject: (Long) -> Unit,
    onDeleteToTrash: (Long) -> Unit,
    onRestoreFromTrash: (Long) -> Unit,
    onPermanentDelete: (Long) -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius

    var showTrashTab by remember { mutableStateOf(false) }
    var selectedDetailProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var confirmPermanentDeleteId by remember { mutableStateOf<Long?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .testTag("projects_screen")
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.screenPadding)
        ) {
            Spacer(modifier = Modifier.height(spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(
                        text = if (isKhmer) "គម្រោង • Projects" else "Projects",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.text,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = colors.surface,
                        shape = RoundedCornerShape(radius.pill),
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Text(
                            text = "${activeProjects.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.amber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                val newBtnInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                Button(
                    onClick = onNewProjectClick,
                    interactionSource = newBtnInteraction,
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.invertedBg,
                        contentColor = colors.invertedText
                    ),
                    modifier = Modifier
                        .height(spacing.minTouchTarget)
                        .aurisPressScale(newBtnInteraction)
                        .testTag("projects_tab_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                FilterChip(
                    selected = !showTrashTab,
                    onClick = { showTrashTab = false },
                    label = { Text("Active (${activeProjects.size})") },
                    shape = RoundedCornerShape(radius.chip),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.amber,
                        selectedLabelColor = colors.onAmber,
                        containerColor = colors.surface,
                        labelColor = colors.muted
                    ),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("projects_active_chip")
                )
                FilterChip(
                    selected = showTrashTab,
                    onClick = { showTrashTab = true },
                    label = { Text("Trash (${trashProjects.size})") },
                    shape = RoundedCornerShape(radius.chip),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.amber,
                        selectedLabelColor = colors.onAmber,
                        containerColor = colors.surface,
                        labelColor = colors.muted
                    ),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("projects_trash_chip")
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            if (!showTrashTab) {
                if (activeProjects.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            Text(
                                text = "No projects yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tap New above to start editing your first video project.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        contentPadding = PaddingValues(bottom = spacing.sectionGap),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(activeProjects, key = { it.id }) { project ->
                            ProjectGridCard(
                                project = project,
                                onClick = { onOpenProject(project) },
                                onMoreClick = { selectedDetailProject = project }
                            )
                        }
                    }
                }
            } else {
                if (trashProjects.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.divider)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            Text(
                                text = "Trash is empty",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Deleted drafts stay here until you restore or permanently remove them.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        contentPadding = PaddingValues(bottom = spacing.sectionGap),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(trashProjects, key = { it.id }) { trashed ->
                            val awaitingConfirm = confirmPermanentDeleteId == trashed.id
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(radius.cardCompact),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.divider)
                            ) {
                                Column(
                                    modifier = Modifier.padding(spacing.md),
                                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = trashed.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.text,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${trashed.aspectRatio} • ${formatDurationLabel(trashed.durationMs)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.muted
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(
                                                onClick = { onRestoreFromTrash(trashed.id) },
                                                modifier = Modifier
                                                    .size(spacing.minTouchTarget)
                                                    .testTag("restore_project_${trashed.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.RestoreFromTrash,
                                                    contentDescription = "Restore Project",
                                                    tint = colors.amber,
                                                    modifier = Modifier.size(spacing.iconSize)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    confirmPermanentDeleteId = if (awaitingConfirm) null else trashed.id
                                                },
                                                modifier = Modifier
                                                    .size(spacing.minTouchTarget)
                                                    .testTag("perm_delete_project_${trashed.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteForever,
                                                    contentDescription = "Delete Forever",
                                                    tint = colors.danger,
                                                    modifier = Modifier.size(spacing.iconSize)
                                                )
                                            }
                                        }
                                    }

                                    if (awaitingConfirm) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                                        ) {
                                            OutlinedButton(
                                                onClick = { confirmPermanentDeleteId = null },
                                                shape = RoundedCornerShape(radius.button),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(spacing.minTouchTarget)
                                            ) {
                                                Text("Cancel", color = colors.text)
                                            }
                                            Button(
                                                onClick = {
                                                    onPermanentDelete(trashed.id)
                                                    confirmPermanentDeleteId = null
                                                },
                                                shape = RoundedCornerShape(radius.button),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.danger,
                                                    contentColor = colors.onDanger
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(spacing.minTouchTarget)
                                            ) {
                                                Text("Delete Forever", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDetailProject?.let { target ->
        ProjectDetailBottomSheet(
            project = target,
            onDismiss = { selectedDetailProject = null },
            onOpenInEditor = {
                selectedDetailProject = null
                onOpenProject(target)
            },
            onSaveTitle = { newTitle ->
                onRenameProject(target.id, newTitle)
                selectedDetailProject = target.copy(title = newTitle.trim().ifEmpty { target.title })
            },
            onDuplicate = {
                onDuplicateProject(target.id)
                selectedDetailProject = null
            },
            onConfirmDelete = {
                onDeleteToTrash(target.id)
                selectedDetailProject = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectDetailBottomSheet(
    project: ProjectEntity,
    onDismiss: () -> Unit,
    onOpenInEditor: () -> Unit,
    onSaveTitle: (String) -> Unit,
    onDuplicate: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val radius = AurisTheme.radius
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var titleText by remember(project.id) { mutableStateOf(project.title) }
    var deleteConfirmStep by remember(project.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
        shape = RoundedCornerShape(topStart = radius.sheet, topEnd = radius.sheet)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenPadding)
                .padding(bottom = spacing.sectionGap)
                .testTag("project_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.amberSoft,
                    shape = RoundedCornerShape(radius.chip)
                ) {
                    Text(
                        text = project.status,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.amber,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "${project.aspectRatio} • ${formatDurationLabel(project.durationMs)} • ${formatRelativeDate(project.lastModifiedMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Project title") },
                singleLine = true,
                shape = RoundedCornerShape(radius.button),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_detail_title_input")
            )

            if (titleText.trim() != project.title && titleText.isNotBlank()) {
                Button(
                    onClick = { onSaveTitle(titleText.trim()) },
                    shape = RoundedCornerShape(radius.button),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.amber,
                        contentColor = colors.onAmber
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spacing.minTouchTarget)
                        .testTag("project_detail_save_title_button")
                ) {
                    Text("Save Title", fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    if (titleText.trim().isNotBlank() && titleText.trim() != project.title) {
                        onSaveTitle(titleText.trim())
                    }
                    onOpenInEditor()
                },
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.invertedBg,
                    contentColor = colors.invertedText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("project_detail_open_editor_button")
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open in Editor", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onDuplicate,
                shape = RoundedCornerShape(radius.button),
                border = BorderStroke(1.dp, colors.divider),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.minTouchTarget)
                    .testTag("project_detail_duplicate_button")
            ) {
                Text("Duplicate", color = colors.text, fontWeight = FontWeight.SemiBold)
            }

            if (!deleteConfirmStep) {
                OutlinedButton(
                    onClick = { deleteConfirmStep = true },
                    shape = RoundedCornerShape(radius.button),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(spacing.minTouchTarget)
                        .testTag("project_detail_delete_step1")
                ) {
                    Text("Delete", color = colors.danger, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    color = colors.dangerSoft,
                    shape = RoundedCornerShape(radius.cardCompact),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Text(
                            text = "Move \"${project.title}\" to Trash?",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.text,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            OutlinedButton(
                                onClick = { deleteConfirmStep = false },
                                shape = RoundedCornerShape(radius.button),
                                border = BorderStroke(1.dp, colors.divider),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(spacing.minTouchTarget)
                            ) {
                                Text("Cancel", color = colors.text)
                            }
                            Button(
                                onClick = onConfirmDelete,
                                shape = RoundedCornerShape(radius.button),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.danger,
                                    contentColor = colors.onDanger
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(spacing.minTouchTarget)
                                    .testTag("project_detail_delete_confirm")
                            ) {
                                Text("Confirm Delete", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
