package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EditorBottomSheetType
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.KhmerKantumruyFontFamily
import com.example.ui.theme.aurisClickable

private data class CoreToolEntry(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val descEn: String,
    val descKm: String,
    val icon: ImageVector,
    val aspectRatio: String,
    val targetSheet: EditorBottomSheetType
)

private data class CoreToolGroup(
    val groupEn: String,
    val groupKm: String,
    val items: List<CoreToolEntry>
)

private val CoreToolGroups = listOf(
    CoreToolGroup(
        groupEn = "Video",
        groupKm = "វីដេអូ",
        items = listOf(
            CoreToolEntry(
                id = "trim_split",
                titleEn = "Cut & Trim",
                titleKm = "កាត់ និងតម្រឹម",
                descEn = "Split clips, trim edges, rotate, and reorder on the timeline",
                descKm = "កាត់បំបែក បង្រួម បង្វិល និងរៀបចំឈុតវីដេអូ",
                icon = Icons.Outlined.ContentCut,
                aspectRatio = "16:9",
                targetSheet = EditorBottomSheetType.EDIT
            ),
            CoreToolEntry(
                id = "speed",
                titleEn = "Speed & Slow-Mo",
                titleKm = "ល្បឿន និង Slow-Mo",
                descEn = "Adjust playback speed from 0.25x slow-motion to 4x timelapse",
                descKm = "កែសម្រួលល្បឿនចាក់វីដេអូពី 0.25x ដល់ 4x",
                icon = Icons.Outlined.Speed,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.SPEED
            ),
            CoreToolEntry(
                id = "canvas",
                titleEn = "Canvas & Aspect",
                titleKm = "ខ្នាត និងផ្ទៃក្រោយ",
                descEn = "Format for 9:16 Reels, 16:9 YouTube, 1:1 Square, or Fit/Fill",
                descKm = "ប្តូរខ្នាត 9:16, 16:9, 1:1 និងផ្ទៃក្រោយ",
                icon = Icons.Outlined.AspectRatio,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.CANVAS
            )
        )
    ),
    CoreToolGroup(
        groupEn = "Audio",
        groupKm = "សំឡេង",
        items = listOf(
            CoreToolEntry(
                id = "music_mix",
                titleEn = "Music & Mixing",
                titleKm = "ភ្លេង និងលាយសំឡេង",
                descEn = "Import songs, fade in/out, balance stereo, and adjust volume",
                descKm = "បញ្ចូលភ្លេង កែសំឡេង និង Fade In/Out",
                icon = Icons.Outlined.MusicNote,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.AUDIO
            ),
            CoreToolEntry(
                id = "voiceover",
                titleEn = "Voiceover & SFX",
                titleKm = "ថតសំឡេង និង SFX",
                descEn = "Record microphone narration directly onto the audio track",
                descKm = "ថតសំឡេងបញ្ចូលផ្ទាល់ និងបន្ថែមបែបផែនសំឡេង",
                icon = Icons.Outlined.Mic,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.AUDIO
            )
        )
    ),
    CoreToolGroup(
        groupEn = "Text & Style",
        groupKm = "អក្សរ និងស្ទីល",
        items = listOf(
            CoreToolEntry(
                id = "text_titles",
                titleEn = "Khmer & English Text",
                titleKm = "អក្សរខ្មែរ និងអង់គ្លេស",
                descEn = "Styled titles with Kantumruy Pro, Koulen, Battambang & Inter",
                descKm = "បន្ថែមអក្សរស្អាតៗជាមួយពុម្ពអក្សរខ្មែរ និងអង់គ្លេស",
                icon = Icons.Outlined.TextFields,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.TEXT
            ),
            CoreToolEntry(
                id = "captions",
                titleEn = "Captions & SRT",
                titleKm = "ចំណងជើងរង និង SRT",
                descEn = "Create timed subtitles or import/export standard .SRT files",
                descKm = "បង្កើតចំណងជើងរង ឬនាំចូល/នាំចេញឯកសារ .SRT",
                icon = Icons.Outlined.ClosedCaption,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.CAPTIONS
            ),
            CoreToolEntry(
                id = "filters_color",
                titleEn = "Filters & Color",
                titleKm = "ពណ៌ និង Filter",
                descEn = "Apply cinematic presets, contrast, saturation, and vignette",
                descKm = "កែសម្រួលពន្លឺ ពណ៌ និង Filter សម្រាប់វីដេអូ",
                icon = Icons.Outlined.ColorLens,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.FILTERS
            ),
            CoreToolEntry(
                id = "overlay_draw",
                titleEn = "PIP Overlay & Draw",
                titleKm = "ផ្ទាំងត្រួត និងគូរ",
                descEn = "Layer picture-in-picture clips or sketch shapes on the video",
                descKm = "បន្ថែមវីដេអូត្រួតលើគ្នា ឬគូររូបលើផ្ទៃវីដេអូ",
                icon = Icons.Outlined.Layers,
                aspectRatio = "9:16",
                targetSheet = EditorBottomSheetType.OVERLAY
            )
        )
    )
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
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredGroups = remember(searchQuery, isKhmer) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            CoreToolGroups
        } else {
            CoreToolGroups.mapNotNull { group ->
                val matches = group.items.filter { item ->
                    item.titleEn.lowercase().contains(q) ||
                        item.descEn.lowercase().contains(q) ||
                        item.titleKm.contains(q) ||
                        group.groupEn.lowercase().contains(q)
                }
                if (matches.isNotEmpty()) group.copy(items = matches) else null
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
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isKhmer) "ឧបករណ៍កាត់ត" else "Tools",
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (isKhmer) {
                        "ជ្រើសរើសឧបករណ៍ដើម្បីបើកវីដេអូ និងចាប់ផ្តើមភ្លាមៗ"
                    } else {
                        "Pick a tool to choose your clip and jump straight in"
                    },
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isKhmer) "ស្វែងរកឧបករណ៍..." else "Search tools...",
                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                        color = colors.muted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = colors.muted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_search_input")
            )
        }

        items(filteredGroups, key = { it.groupEn }) { group ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isKhmer) group.groupKm else group.groupEn.uppercase(),
                    fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.muted,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(radius.card)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        group.items.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .aurisClickable {
                                        onLaunchTool(item.aspectRatio, item.targetSheet)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("tool_row_${item.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surface2),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = colors.amber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isKhmer) item.titleKm else item.titleEn,
                                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.text,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isKhmer) item.descKm else item.descEn,
                                        fontFamily = if (isKhmer) KhmerKantumruyFontFamily else null,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.muted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (idx < group.items.lastIndex) {
                                HorizontalDivider(
                                    color = colors.divider.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
                            text = if (isKhmer) "រកមិនឃើញឧបករណ៍ \"$searchQuery\" ទេ" else "No tools match \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
