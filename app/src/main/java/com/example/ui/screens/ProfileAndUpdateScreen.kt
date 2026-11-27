package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppPreferencesState
import com.example.ui.theme.AurisCyanAccent
import com.example.ui.theme.AurisEmeraldSuccess
import com.example.ui.theme.AurisGoldAccent
import com.example.update.InstalledBuildInfo
import com.example.update.OtaUpdateState
import com.example.update.ReleaseManifest
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileAndSettingsScreen(
    preferences: AppPreferencesState,
    installedBuild: InstalledBuildInfo,
    otaUpdateState: OtaUpdateState,
    showDedicatedAboutUpdateSubscreen: Boolean,
    onOpenAboutSubscreen: () -> Unit,
    onCloseAboutSubscreen: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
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
            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
            onDismissUpdateState = onDismissUpdateState
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .testTag("profile_settings_screen"),
        contentPadding = PaddingValues(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (preferences.isKhmerLocale) "ការកំណត់ និងព័ត៌មានកម្មវិធី • Settings" else "Settings & Studio Preferences",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Software Update Section directly in Settings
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
                onOpenPermissionSettings = onOpenUnknownSourcesSettings,
                onDismiss = onDismissUpdateState,
                onOpenFullUpdater = onOpenAboutSubscreen
            )
        }

        // Featured Card: About AurisCut & Release Configuration
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenAboutSubscreen)
                    .testTag("open_about_auriscut_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_auriscut_logo_1795814469972),
                        contentDescription = "AurisCut",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "About AurisCut & OTA Config",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "v${installedBuild.versionName} • Build ${installedBuild.versionCode} • ${installedBuild.releaseDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AurisCyanAccent
                        )
                        Text(
                            text = "Repository source, release verification & changelog history",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = AurisCyanAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = AurisCyanAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Localization & Appearance Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Appearance & Cambodian Creator Support",
                        style = MaterialTheme.typography.titleSmall,
                        color = AurisCyanAccent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = AurisGoldAccent)
                            Column {
                                Text(
                                    text = "Khmer / English UI (ភាសាខ្មែរ)",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Bilingual Khmer Unicode labels, templates & Kantumruy/Koulen typography",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = preferences.isKhmerLocale,
                            onCheckedChange = onToggleKhmerLocale,
                            modifier = Modifier.testTag("toggle_khmer_locale")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = AurisCyanAccent)
                            Column {
                                Text(
                                    text = "Studio Dark Workspace",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Charcoal & obsidian OLED surfaces optimized for color accuracy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = preferences.isDarkTheme,
                            onCheckedChange = onToggleDarkTheme,
                            modifier = Modifier.testTag("toggle_dark_theme")
                        )
                    }
                }
            }
        }

        // Performance & Project Engine Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Performance & Project Engine",
                        style = MaterialTheme.typography.titleSmall,
                        color = AurisCyanAccent
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = AurisEmeraldSuccess)
                            Column {
                                Text(
                                    text = "Real-Time Autosave & Crash Recovery",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Automatically persists timeline edits to local SQLite Room storage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = preferences.autosaveEnabled,
                            onCheckedChange = onToggleAutosave,
                            modifier = Modifier.testTag("toggle_autosave")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = AurisCyanAccent)
                            Column {
                                Text(
                                    text = "Hardware MediaCodec Acceleration",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Optimized for high-bitrate 4K timelines and hardware HEVC encoding",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = preferences.hardwareAccelEnabled,
                            onCheckedChange = onToggleHardwareAccel,
                            modifier = Modifier.testTag("toggle_hw_accel")
                        )
                    }
                }
            }
        }
    }
}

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
    onOpenUnknownSourcesSettings: () -> Unit,
    onDismissUpdateState: () -> Unit
) {
    val context = LocalContext.current
    var ownerInput by remember(preferences.githubOwner) { mutableStateOf(preferences.githubOwner) }
    var repoInput by remember(preferences.githubRepo) { mutableStateOf(preferences.githubRepo) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .testTag("about_auriscut_update_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("about_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings"
                    )
                }
                Column {
                    Text(
                        text = "Software Update & About",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Over-the-Air GitHub Releases Updater",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Installed Version Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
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
                                .size(62.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AurisCut",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "versionName: ${installedBuild.versionName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AurisCyanAccent
                            )
                            Text(
                                text = "versionCode: ${installedBuild.versionCode} • Released ${installedBuild.releaseDate}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Last Checked",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (preferences.lastCheckedTimeMs > 0L) {
                                    SimpleDateFormat("MMM d, HH:mm:ss", Locale.US)
                                        .format(Date(preferences.lastCheckedTimeMs))
                                } else {
                                    "Never"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Latest Known Release",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = preferences.lastKnownLatestVersion.ifBlank { "v${installedBuild.versionName}" },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AurisCyanAccent
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveGitHubRepo(ownerInput, repoInput)
                            onCheckForUpdates(ownerInput, repoInput, null)
                        },
                        enabled = otaUpdateState !is OtaUpdateState.Checking && otaUpdateState !is OtaUpdateState.Downloading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("check_for_updates_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AurisCyanAccent,
                            contentColor = Color(0xFF041318)
                        )
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Check for Updates",
                            style = MaterialTheme.typography.titleMedium,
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
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                BoxWrapper(modifier = Modifier.padding(16.dp)) {
                    OtaInteractiveStateBody(
                        state = otaUpdateState,
                        installed = installedBuild,
                        allowDismiss = true,
                        onStartDownload = onStartOtaDownload,
                        onPauseDownload = onPauseOtaDownload,
                        onResumeDownload = onResumeOtaDownload,
                        onCancelDownload = onCancelOtaDownload,
                        onInstallApk = onInstallOtaApk,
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
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = AurisGoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Version Comparison Verification Scenarios",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Installed: v${installedBuild.versionName} (code ${installedBuild.versionCode}). Simulate manifest comparisons:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                .testTag("scenario_a_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario A\n(Up to date)", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseManifest(
                                        versionName = "1.0.1",
                                        versionCode = installedBuild.versionCode + 1L,
                                        releaseDate = "2026-12-01",
                                        releaseTimestampMs = installedBuild.releaseTimestampMs + 3600_000L,
                                        apkUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v1.0.1/AurisCut-v1.0.1.apk",
                                        notes = listOf(
                                            "Improved multi-track timeline scrubbing performance.",
                                            "Added resumable HTTP Range OTA updates with SHA-256 verification.",
                                            "Refined Khmer Unicode subtitle rendering."
                                        ),
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases/tag/v1.0.1",
                                        apkSizeBytes = 20_552_089L
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scenario_b_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario B\n(v1.0.1 / code 2)", style = MaterialTheme.typography.labelSmall)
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
                                .testTag("scenario_c_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario C\n(Same-ver rebuild)", style = MaterialTheme.typography.labelSmall)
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
                                .testTag("scenario_d_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario D\n(Older Release)", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // GitHub Release Repository Config
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "GitHub OTA Manifest & Repository",
                        style = MaterialTheme.typography.titleSmall,
                        color = AurisCyanAccent
                    )

                    OutlinedTextField(
                        value = ownerInput,
                        onValueChange = { ownerInput = it },
                        label = { Text("GitHub Owner (USERNAME / ORG)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_owner_input")
                    )

                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub Repository Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_repo_input")
                    )

                    Text(
                        text = "Manifest: raw.githubusercontent.com/$ownerInput/$repoInput/main/version.json",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Check for updates on startup",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Silently checks version.json on launch without interrupting editing",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = preferences.autoCheckUpdates,
                            onCheckedChange = onToggleAutoCheckUpdates,
                            modifier = Modifier.testTag("auto_check_updates_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onSaveGitHubRepo(ownerInput, repoInput) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("save_github_config_button")
                        ) {
                            Text("Save Repository")
                        }

                        TextButton(
                            onClick = {
                                val url = "https://github.com/$ownerInput/$repoInput/releases"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.testTag("github_releases_link_button")
                        ) {
                            Text("GitHub Releases")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxWrapper(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        content()
    }
}
