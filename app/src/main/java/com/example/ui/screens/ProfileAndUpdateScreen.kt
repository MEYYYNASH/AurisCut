package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppPreferencesState
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisClickable
import com.example.ui.theme.aurisPressScale
import com.example.update.InstalledBuildInfo
import com.example.update.OtaUpdateState
import com.example.update.ReleaseManifest
import com.example.viewmodel.ExportCapabilityState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndSettingsScreen(
    preferences: AppPreferencesState,
    installedBuild: InstalledBuildInfo,
    otaUpdateState: OtaUpdateState,
    showDedicatedAboutUpdateSubscreen: Boolean,
    appearanceMode: String = if (preferences.isDarkTheme) "Dark" else "Light",
    activeProjectCount: Int = 0,
    exportState: ExportCapabilityState = ExportCapabilityState(),
    onUpdateExportSettings: ((ExportCapabilityState) -> ExportCapabilityState) -> Unit = {},
    onOpenAboutSubscreen: () -> Unit,
    onCloseAboutSubscreen: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onAppearanceModeChange: (String) -> Unit = { mode ->
        onToggleDarkTheme(mode != "Light")
    },
    onToggleKhmerLocale: (Boolean) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutosave: (Boolean) -> Unit,
    onToggleHardwareAccel: (Boolean) -> Unit,
    onSaveGitHubRepo: (String, String) -> Unit,
    onCheckForUpdates: (String, String, ReleaseManifest?) -> Unit,
    onStartOtaDownload: (ReleaseManifest) -> Unit,
    onPauseOtaDownload: () -> Unit,
    onResumeOtaDownload: () -> Unit,
    onCancelOtaDownload: () -> Unit,
    onInstallOtaApk: (ReleaseManifest, File) -> Unit,
    onSaveApkToDownloads: (ReleaseManifest, File) -> Unit = { _, _ -> },
    onUninstallCurrentApp: () -> Unit = {},
    onOpenUnknownSourcesSettings: () -> Unit,
    onDismissUpdateState: () -> Unit
) {
    if (showDedicatedAboutUpdateSubscreen) {
        AboutAurisCutUpdateScreen(
            preferences = preferences,
            installedBuild = installedBuild,
            otaUpdateState = otaUpdateState,
            onBack = onCloseAboutSubscreen,
            onToggleAutoCheckUpdates = onToggleAutoCheckUpdates,
            onSaveGitHubRepo = onSaveGitHubRepo,
            onCheckForUpdates = onCheckForUpdates,
            onStartOtaDownload = onStartOtaDownload,
            onPauseOtaDownload = onPauseOtaDownload,
            onResumeOtaDownload = onResumeOtaDownload,
            onCancelOtaDownload = onCancelOtaDownload,
            onInstallOtaApk = onInstallOtaApk,
            onSaveApkToDownloads = onSaveApkToDownloads,
            onUninstallCurrentApp = onUninstallCurrentApp,
            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
            onDismissUpdateState = onDismissUpdateState
        )
        return
    }

    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = spacing.screenPadding)
            .testTag("profile_settings_screen"),
        contentPadding = PaddingValues(vertical = spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        // Heading
        item {
            Text(
                text = if (preferences.isKhmerLocale) {
                    "ការកំណត់ និងស្ទូឌីយោ • Settings & Studio Preferences"
                } else {
                    "Settings & Studio Preferences"
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.text
            )
        }

        // 1. Software Update Card
        item {
            SoftwareUpdateSettingsSection(
                installed = installedBuild,
                updateState = otaUpdateState,
                lastKnownLatestVersion = preferences.lastKnownLatestVersion,
                onCheckForUpdates = {
                    onCheckForUpdates(preferences.githubOwner, preferences.githubRepo, null)
                },
                onStartDownload = onStartOtaDownload,
                onPauseDownload = onPauseOtaDownload,
                onResumeDownload = onResumeOtaDownload,
                onCancelDownload = onCancelOtaDownload,
                onInstallApk = onInstallOtaApk,
                onSaveApkToDownloads = onSaveApkToDownloads,
                onUninstallCurrentApp = onUninstallCurrentApp,
                onOpenPermissionSettings = onOpenUnknownSourcesSettings,
                onDismiss = onDismissUpdateState,
                onOpenFullUpdater = onOpenAboutSubscreen
            )
        }

        // 2. Appearance (System / Light / Dark + Khmer UI)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DarkMode,
                            contentDescription = null,
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                    }

                    // Segmented 3-way selector: System / Light / Dark
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radius.button),
                        color = colors.surface2
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("System", "Light", "Dark").forEach { mode ->
                                val selected = appearanceMode == mode
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = spacing.minTouchTarget)
                                        .clip(RoundedCornerShape(14.dp))
                                        .aurisClickable { onAppearanceModeChange(mode) }
                                        .testTag("appearance_mode_$mode"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) colors.amber else colors.surface2
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = mode,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) colors.onAmber else colors.muted,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Column {
                                Text(
                                    text = "Khmer / English UI (ភាសាខ្មែរ)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text
                                )
                                Text(
                                    text = "Bilingual creator labels and Khmer typography",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = preferences.isKhmerLocale,
                            onCheckedChange = onToggleKhmerLocale,
                            colors = aurisSwitchColors(),
                            modifier = Modifier.testTag("toggle_khmer_locale")
                        )
                    }
                }
            }
        }

        // 3. Export Quality
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HighQuality,
                                contentDescription = null,
                                tint = colors.amber,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Text(
                                text = "Export quality",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.text
                            )
                        }
                        Text(
                            text = "${exportState.selectedResolution} • ${exportState.selectedFps}fps",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.amber
                        )
                    }

                    Text(
                        text = "Default studio output (${exportState.selectedCodec})",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exportState.supportedResolutions.forEach { res ->
                            val selected = exportState.selectedResolution == res
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(radius.chip))
                                    .aurisClickable {
                                        onUpdateExportSettings { it.copy(selectedResolution = res) }
                                    }
                                    .testTag("settings_export_res_$res"),
                                shape = RoundedCornerShape(radius.chip),
                                color = if (selected) colors.amber else colors.surface2
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = res,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.onAmber else colors.text
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exportState.supportedFps.forEach { fps ->
                            val selected = exportState.selectedFps == fps
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(radius.chip))
                                    .aurisClickable {
                                        onUpdateExportSettings { it.copy(selectedFps = fps) }
                                    }
                                    .testTag("settings_export_fps_$fps"),
                                shape = RoundedCornerShape(radius.chip),
                                color = if (selected) colors.amberSoft else colors.surface2,
                                border = if (selected) BorderStroke(1.dp, colors.amber) else null
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "$fps FPS",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.amber else colors.muted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Storage & Engine
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storage,
                                contentDescription = null,
                                tint = colors.amber,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Text(
                                text = "Storage",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.text
                            )
                        }
                        Surface(
                            color = colors.surface2,
                            shape = RoundedCornerShape(radius.pill)
                        ) {
                            Text(
                                text = "$activeProjectCount drafts",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Save,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Column {
                                Text(
                                    text = "Real-time autosave",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text
                                )
                                Text(
                                    text = "Saves timeline edits automatically to local Room storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = preferences.autosaveEnabled,
                            onCheckedChange = onToggleAutosave,
                            colors = aurisSwitchColors(),
                            modifier = Modifier.testTag("toggle_autosave")
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Memory,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(spacing.iconSize)
                            )
                            Column {
                                Text(
                                    text = "Hardware MediaCodec acceleration",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text
                                )
                                Text(
                                    text = "Optimized for smooth 4K timeline playback and HEVC export",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = preferences.hardwareAccelEnabled,
                            onCheckedChange = onToggleHardwareAccel,
                            colors = aurisSwitchColors(),
                            modifier = Modifier.testTag("toggle_hw_accel")
                        )
                    }
                }
            }
        }

        // 5. About Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(radius.card))
                    .aurisClickable(onClick = onOpenAboutSubscreen)
                    .testTag("open_about_auriscut_card"),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.screenPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_auriscut_logo_1795814469972),
                        contentDescription = "AurisCut",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "About AurisCut",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                        Text(
                            text = "v${installedBuild.versionName} • Build ${installedBuild.versionCode} • ${installedBuild.releaseDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.amber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Repository config, OTA diagnostics & version testing",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Open About",
                        tint = colors.muted,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                }
            }
        }
    }
}

@Composable
private fun aurisSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AurisTheme.colors.onAmber,
    checkedTrackColor = AurisTheme.colors.amber,
    uncheckedThumbColor = AurisTheme.colors.muted,
    uncheckedTrackColor = AurisTheme.colors.surface2,
    uncheckedBorderColor = AurisTheme.colors.divider
)

@Composable
fun AboutAurisCutUpdateScreen(
    preferences: AppPreferencesState,
    installedBuild: InstalledBuildInfo,
    otaUpdateState: OtaUpdateState,
    onBack: () -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onSaveGitHubRepo: (String, String) -> Unit,
    onCheckForUpdates: (String, String, ReleaseManifest?) -> Unit,
    onStartOtaDownload: (ReleaseManifest) -> Unit,
    onPauseOtaDownload: () -> Unit,
    onResumeOtaDownload: () -> Unit,
    onCancelOtaDownload: () -> Unit,
    onInstallOtaApk: (ReleaseManifest, File) -> Unit,
    onSaveApkToDownloads: (ReleaseManifest, File) -> Unit = { _, _ -> },
    onUninstallCurrentApp: () -> Unit = {},
    onOpenUnknownSourcesSettings: () -> Unit,
    onDismissUpdateState: () -> Unit
) {
    val context = LocalContext.current
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    var ownerInput by remember(preferences.githubOwner) { mutableStateOf(preferences.githubOwner) }
    var repoInput by remember(preferences.githubRepo) { mutableStateOf(preferences.githubRepo) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(horizontal = spacing.screenPadding)
            .testTag("about_auriscut_update_screen"),
        contentPadding = PaddingValues(vertical = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(spacing.minTouchTarget)
                        .testTag("about_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = colors.text,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                }
                Column {
                    Text(
                        text = "Software Update & About",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.text
                    )
                    Text(
                        text = "Over-the-Air GitHub Releases Updater",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        // Installed Version Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_auriscut_logo_1795814469972),
                            contentDescription = "AurisCut Icon",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AurisCut",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.text
                            )
                            Text(
                                text = "versionName: ${installedBuild.versionName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.amber
                            )
                            Text(
                                text = "versionCode: ${installedBuild.versionCode} • Released ${installedBuild.releaseDate}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Last Checked",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted
                            )
                            Text(
                                text = if (preferences.lastCheckedTimeMs > 0L) {
                                    SimpleDateFormat("MMM d, HH:mm:ss", Locale.US)
                                        .format(Date(preferences.lastCheckedTimeMs))
                                } else {
                                    "Never"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.text
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Latest Known Release",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted
                            )
                            Text(
                                text = preferences.lastKnownLatestVersion.ifBlank { "v${installedBuild.versionName}" },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.amber
                            )
                        }
                    }

                    val checkInteraction = remember { MutableInteractionSource() }
                    val isBusy = otaUpdateState is OtaUpdateState.Checking || otaUpdateState is OtaUpdateState.Downloading
                    Button(
                        onClick = {
                            onSaveGitHubRepo(ownerInput, repoInput)
                            onCheckForUpdates(ownerInput, repoInput, null)
                        },
                        enabled = !isBusy,
                        interactionSource = checkInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .aurisPressScale(checkInteraction, enabled = !isBusy)
                            .testTag("check_for_updates_button"),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        )
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Check for Updates",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Dynamic OTA Status Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(modifier = Modifier.padding(spacing.md)) {
                    OtaInteractiveStateBody(
                        state = otaUpdateState,
                        installed = installedBuild,
                        allowDismiss = true,
                        onStartDownload = onStartOtaDownload,
                        onPauseDownload = onPauseOtaDownload,
                        onResumeDownload = onResumeOtaDownload,
                        onCancelDownload = onCancelOtaDownload,
                        onInstallApk = onInstallOtaApk,
                        onSaveApkToDownloads = onSaveApkToDownloads,
                        onUninstallCurrentApp = onUninstallCurrentApp,
                        onOpenPermissionSettings = onOpenUnknownSourcesSettings,
                        onRetryCheck = { onCheckForUpdates(ownerInput, repoInput, null) },
                        onDismiss = onDismissUpdateState
                    )
                }
            }
        }

        // Version Comparison Scenarios Bench
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Security,
                            contentDescription = null,
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                        Text(
                            text = "Version Comparison Verification",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                    }
                    Text(
                        text = "Installed: v${installedBuild.versionName} (code ${installedBuild.versionCode}). Simulate manifest comparisons:",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseManifest(
                                        versionName = installedBuild.versionName,
                                        versionCode = installedBuild.versionCode,
                                        releaseDate = installedBuild.releaseDate,
                                        releaseTimestampMs = installedBuild.releaseTimestampMs,
                                        apkUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v${installedBuild.versionName}/AurisCut-v${installedBuild.versionName}.apk",
                                        notes = listOf("Baseline installed release."),
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases"
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("scenario_a_button"),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario A\n(Up to date)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseManifest(
                                        versionName = "1.0.2",
                                        versionCode = installedBuild.versionCode + 1L,
                                        releaseDate = "2026-12-01",
                                        releaseTimestampMs = installedBuild.releaseTimestampMs + 3600_000L,
                                        apkUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v1.0.2/AurisCut-v1.0.2.apk",
                                        notes = listOf(
                                            "Improved multi-track timeline scrubbing performance.",
                                            "Added resumable HTTP Range OTA updates with SHA-256 verification.",
                                            "Refined Khmer Unicode subtitle rendering."
                                        ),
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases/tag/v1.0.2",
                                        apkSizeBytes = 20_552_089L
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("scenario_b_button"),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario B\n(Next release)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseManifest(
                                        versionName = installedBuild.versionName,
                                        versionCode = installedBuild.versionCode,
                                        releaseDate = installedBuild.releaseDate,
                                        releaseTimestampMs = installedBuild.releaseTimestampMs + 86_400_000L,
                                        apkUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v${installedBuild.versionName}/AurisCut-v${installedBuild.versionName}.apk",
                                        notes = listOf(
                                            "Same-version CI hotfix build detected via releaseTimestampMs.",
                                            "Optimized HEVC hardware export stability."
                                        ),
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases",
                                        apkSizeBytes = 19_820_000L
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("scenario_c_button"),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario C\n(Same-ver rebuild)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }

                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseManifest(
                                        versionName = "0.9.5",
                                        versionCode = (installedBuild.versionCode - 1L).coerceAtLeast(0L),
                                        releaseDate = "2026-10-15",
                                        releaseTimestampMs = installedBuild.releaseTimestampMs - 86_400_000L,
                                        apkUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v0.9.5/AurisCut-v0.9.5.apk",
                                        notes = listOf("Older build blocked from downgrade."),
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases"
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("scenario_d_button"),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario D\n(Older Release)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // GitHub Release Repository Config
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "GitHub OTA Manifest & Repository",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.amber
                    )

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.amber,
                        unfocusedBorderColor = colors.divider,
                        focusedLabelColor = colors.amber,
                        unfocusedLabelColor = colors.muted,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                        cursorColor = colors.amber
                    )

                    OutlinedTextField(
                        value = ownerInput,
                        onValueChange = { ownerInput = it },
                        label = { Text("GitHub Owner (USERNAME / ORG)") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(radius.button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_owner_input")
                    )

                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub Repository Name") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(radius.button),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_repo_input")
                    )

                    Text(
                        text = "Manifest: raw.githubusercontent.com/$ownerInput/$repoInput/main/version.json",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Check for updates on startup",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.text
                            )
                            Text(
                                text = "Silently checks version.json on launch without interrupting editing",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = preferences.autoCheckUpdates,
                            onCheckedChange = onToggleAutoCheckUpdates,
                            colors = aurisSwitchColors(),
                            modifier = Modifier.testTag("auto_check_updates_switch")
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onSaveGitHubRepo(ownerInput, repoInput) },
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text),
                            modifier = Modifier
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("save_github_config_button")
                        ) {
                            Text("Save Repository")
                        }

                        TextButton(
                            onClick = {
                                val url = "https://github.com/$ownerInput/$repoInput/releases"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .heightIn(min = spacing.minTouchTarget)
                                .testTag("github_releases_link_button")
                        ) {
                            Text("GitHub Releases", color = colors.amber)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = null,
                                tint = colors.amber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
