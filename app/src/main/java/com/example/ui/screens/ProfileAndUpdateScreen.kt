package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.ui.theme.AurisRoseDanger
import com.example.update.ReleaseMetadata
import com.example.update.UpdateUiState
import com.example.update.VersionComparisonOutcome
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileAndSettingsScreen(
    preferences: AppPreferencesState,
    installedVersionName: String,
    installedVersionCode: Long,
    updateState: UpdateUiState,
    showDedicatedAboutUpdateSubscreen: Boolean,
    onOpenAboutSubscreen: () -> Unit,
    onCloseAboutSubscreen: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleKhmerLocale: (Boolean) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutosave: (Boolean) -> Unit,
    onToggleHardwareAccel: (Boolean) -> Unit,
    onSaveGitHubRepo: (String, String) -> Unit,
    onCheckForUpdates: (String, String, ReleaseMetadata?) -> Unit,
    onStartApkDownload: (ReleaseMetadata) -> Unit,
    onCancelApkDownload: (ReleaseMetadata?) -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onRetryPackageInstaller: (ReleaseMetadata, java.io.File) -> Unit,
    onDismissUpdateState: () -> Unit
) {
    if (showDedicatedAboutUpdateSubscreen) {
        AboutAurisCutUpdateScreen(
            preferences = preferences,
            installedVersionName = installedVersionName,
            installedVersionCode = installedVersionCode,
            updateState = updateState,
            onBack = onCloseAboutSubscreen,
            onToggleAutoCheckUpdates = onToggleAutoCheckUpdates,
            onSaveGitHubRepo = onSaveGitHubRepo,
            onCheckForUpdates = onCheckForUpdates,
            onStartApkDownload = onStartApkDownload,
            onCancelApkDownload = onCancelApkDownload,
            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
            onRetryPackageInstaller = onRetryPackageInstaller,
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

        // Featured Card: Settings > About AurisCut & In-App Update System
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
                            text = "About AurisCut & Updates",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Installed: v$installedVersionName (versionCode $installedVersionCode)",
                            style = MaterialTheme.typography.bodySmall,
                            color = AurisCyanAccent
                        )
                        Text(
                            text = "Tap to Check for Updates via GitHub Releases API",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = AurisCyanAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Check",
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

        // Performance & Project Safety Section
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
                                    text = "Optimized for Samsung Galaxy S22 Ultra & multi-track 4K timelines",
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
    installedVersionName: String,
    installedVersionCode: Long,
    updateState: UpdateUiState,
    onBack: () -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onSaveGitHubRepo: (String, String) -> Unit,
    onCheckForUpdates: (String, String, ReleaseMetadata?) -> Unit,
    onStartApkDownload: (ReleaseMetadata) -> Unit,
    onCancelApkDownload: (ReleaseMetadata?) -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onRetryPackageInstaller: (ReleaseMetadata, java.io.File) -> Unit,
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
        // Header with Back button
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
                        text = "About AurisCut",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Settings > About AurisCut > In-App Update System",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // App Identity & Installed Version Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                )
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
                                text = "Installed versionName: $installedVersionName",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AurisCyanAccent
                            )
                            Text(
                                text = "Installed versionCode: $installedVersionCode",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    // Last Checked & Latest Version Info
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
                                text = preferences.lastKnownLatestVersion.ifBlank { "v$installedVersionName" },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AurisCyanAccent
                            )
                        }
                    }

                    // Primary Check for Updates Button
                    Button(
                        onClick = {
                            onSaveGitHubRepo(ownerInput, repoInput)
                            onCheckForUpdates(ownerInput, repoInput, null)
                        },
                        enabled = updateState !is UpdateUiState.Checking && updateState !is UpdateUiState.Downloading,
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

        // Dynamic Update Status & In-App Download/Installer Card
        item {
            AnimatedContent(
                targetState = updateState,
                label = "update_state_transition"
            ) { state ->
                UpdateStatusInteractiveCard(
                    state = state,
                    onStartDownload = onStartApkDownload,
                    onCancelDownload = onCancelApkDownload,
                    onRetryCheck = { onCheckForUpdates(ownerInput, repoInput, null) },
                    onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
                    onRetryPackageInstaller = onRetryPackageInstaller,
                    onDismiss = onDismissUpdateState
                )
            }
        }

        // Version Comparison Verification Bench (Scenarios A, B, C, D)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                )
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
                            text = "Accurate Version Comparison Scenarios (versionCode Engine)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Installed build is versionName=$installedVersionName, versionCode=$installedVersionCode. Tap any release scenario below to verify the versionCode comparator and Update UI:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Scenario A: Same versionName 1.0.0, versionCode 1 -> "You're up to date."
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseMetadata(
                                        versionName = installedVersionName,
                                        versionCode = installedVersionCode,
                                        releaseTitle = "AurisCut $installedVersionName",
                                        releaseNotes = "• Current baseline release.",
                                        publishedAt = "2026-11-27",
                                        apkDownloadUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v1.0.0/AurisCut.apk",
                                        apkFileSizeBytes = 19_600_000L,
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
                            Text("Scenario A\n(v1.0.0 / code 1)", style = MaterialTheme.typography.labelSmall)
                        }

                        // Scenario B: Newer versionName 1.0.1, versionCode 2 -> "Update available — Version 1.0.1"
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseMetadata(
                                        versionName = "1.0.1",
                                        versionCode = installedVersionCode + 1L,
                                        releaseTitle = "AurisCut 1.0.1 Studio Update",
                                        releaseNotes = "- Improved editing performance.\n- Fixed video import bugs.\n- Updated interface.\n- Stability improvements.",
                                        publishedAt = "2026-11-27",
                                        apkDownloadUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v1.0.1/AurisCut.apk",
                                        apkFileSizeBytes = 20_552_089L,
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases/tag/v1.0.1"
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
                        // Scenario C: Same versionName 1.0.0, higher versionCode 2 -> "Update available — New build available."
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseMetadata(
                                        versionName = installedVersionName,
                                        versionCode = installedVersionCode + 1L,
                                        releaseTitle = "AurisCut $installedVersionName (Hotfix Build #${installedVersionCode + 1})",
                                        releaseNotes = "- Rebuilt APK with higher versionCode (${installedVersionCode + 1}).\n- Optimised Samsung Galaxy S22 Ultra hardware HEVC encoder.",
                                        publishedAt = "2026-11-27",
                                        apkDownloadUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v1.0.0-b2/AurisCut.apk",
                                        apkFileSizeBytes = 19_820_000L,
                                        releasePageUrl = "https://github.com/$ownerInput/$repoInput/releases"
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scenario_c_button"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Text("Scenario C\n(v1.0.0 / code 2)", style = MaterialTheme.typography.labelSmall)
                        }

                        // Scenario D: Installed versionCode > GitHub release versionCode -> "You're using a newer version."
                        OutlinedButton(
                            onClick = {
                                onCheckForUpdates(
                                    ownerInput,
                                    repoInput,
                                    ReleaseMetadata(
                                        versionName = "0.9.5",
                                        versionCode = (installedVersionCode - 1L).coerceAtLeast(0L),
                                        releaseTitle = "AurisCut Legacy Release",
                                        releaseNotes = "- Older release that must never be offered as a downgrade.",
                                        publishedAt = "2026-10-15",
                                        apkDownloadUrl = "https://github.com/$ownerInput/$repoInput/releases/download/v0.9.5/AurisCut.apk",
                                        apkFileSizeBytes = 18_100_000L,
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

        // Centralized GitHub Repository Configuration & Preferences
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
                        text = "GitHub Release Connection & Preferences",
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
                        text = "Endpoint: https://api.github.com/repos/$ownerInput/$repoInput/releases/latest",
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
                                text = "Automatically check for updates",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Quietly checks GitHub Releases on app launch without interrupting editing",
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
                            Text("GitHub Releases Page")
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
private fun UpdateStatusInteractiveCard(
    state: UpdateUiState,
    onStartDownload: (ReleaseMetadata) -> Unit,
    onCancelDownload: (ReleaseMetadata?) -> Unit,
    onRetryCheck: () -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onRetryPackageInstaller: (ReleaseMetadata, java.io.File) -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is UpdateUiState.Idle -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AurisCyanAccent)
                    Text(
                        text = "Tap 'Check for Updates' above to query the latest published GitHub Release and compare versionCode values.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        is UpdateUiState.Checking -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_checking"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = AurisCyanAccent,
                        strokeWidth = 3.dp
                    )
                    Column {
                        Text(
                            text = "Checking for updates...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Connecting to GitHub Releases API & inspecting release versionCode metadata",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        is UpdateUiState.UpToDate -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_up_to_date"),
                shape = RoundedCornerShape(18.dp),
                color = AurisEmeraldSuccess.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisEmeraldSuccess.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AurisEmeraldSuccess,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "You're up to date.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisEmeraldSuccess
                        )
                        Text(
                            text = "Installed: v${state.comparison.installedVersionName} (versionCode ${state.comparison.installedVersionCode}) matches latest published release.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        is UpdateUiState.NewerVersionInstalled -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_newer_installed"),
                shape = RoundedCornerShape(18.dp),
                color = AurisCyanAccent.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisCyanAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = null,
                        tint = AurisCyanAccent,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "You're using a newer version.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisCyanAccent
                        )
                        Text(
                            text = "Installed versionCode (${state.comparison.installedVersionCode}) is ahead of published GitHub release (${state.comparison.latestRelease.versionCode}). Downgrades are blocked for security.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        is UpdateUiState.UpdateAvailable -> {
            val comp = state.comparison
            val rel = comp.latestRelease
            val sizeMb = String.format(Locale.US, "%.1f MB", rel.apkFileSizeBytes / (1024.0 * 1024.0))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_available"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, AurisCyanAccent)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = AurisCyanAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "AurisCut Update",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = comp.statusHeadline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AurisCyanAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Current version: ${comp.installedVersionName} (code ${comp.installedVersionCode})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Latest version: ${rel.versionName} (code ${rel.versionCode}) • APK Size: $sizeMb",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AurisCyanAccent
                            )
                            if (comp.outcome == VersionComparisonOutcome.UPDATE_AVAILABLE_REBUILD) {
                                Text(
                                    text = "Note: Same visible versionName (${rel.versionName}) with a newer APK build versionCode (${rel.versionCode}).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AurisGoldAccent
                                )
                            }
                        }
                    }

                    Text(
                        text = "What's New:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = rel.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_later_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Later")
                        }
                        Button(
                            onClick = { onStartDownload(rel) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_now_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AurisCyanAccent,
                                contentColor = Color(0xFF041318)
                            )
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Update Now", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        is UpdateUiState.Downloading -> {
            val downMb = String.format(Locale.US, "%.1f MB", state.downloadedBytes / (1024.0 * 1024.0))
            val totalMb = String.format(Locale.US, "%.1f MB", state.totalBytes.coerceAtLeast(1L) / (1024.0 * 1024.0))
            val speedKb = String.format(Locale.US, "%.1f MB/s", state.speedBytesPerSec / (1024.0 * 1024.0))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_downloading"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisCyanAccent)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Downloading AurisCut ${state.release.versionName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = AurisCyanAccent
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.progressPercent}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = AurisCyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$downMb / $totalMb ($speedKb)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Text(
                        text = "Downloading update directly inside AurisCut...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { onCancelDownload(state.release) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cancel_apk_download_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel Download")
                    }
                }
            }
        }

        is UpdateUiState.DownloadPausedOrInterrupted -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisGoldAccent)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Download Paused or Interrupted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AurisGoldAccent
                    )
                    Text(
                        text = state.reason,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("Dismiss")
                        }
                        Button(
                            onClick = { onStartDownload(state.release) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AurisCyanAccent,
                                contentColor = Color(0xFF041318)
                            )
                        ) {
                            Text("Retry Download")
                        }
                    }
                }
            }
        }

        is UpdateUiState.DownloadCompleted,
        is UpdateUiState.PreparingInstallation -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AurisCyanAccent)
                    Column {
                        Text(
                            text = "Preparing installation...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Verifying APK package name, signing certificate compatibility & versionCode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        is UpdateUiState.PermissionRequiredForInstall -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisGoldAccent)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Allow Install Unknown Apps Permission",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AurisGoldAccent
                    )
                    Text(
                        text = "Android requires your permission to install APK updates downloaded directly inside AurisCut. Tap below to open Android Settings, enable 'Allow from this source', and return to complete installation.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onOpenUnknownSourcesSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Open Settings")
                        }
                        Button(
                            onClick = { onRetryPackageInstaller(state.release, state.apkFile) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Install Now")
                        }
                    }
                }
            }
        }

        is UpdateUiState.InstallationLaunched -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = AurisEmeraldSuccess.copy(alpha = 0.14f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisEmeraldSuccess)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Android Package Installer Launched",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AurisEmeraldSuccess
                    )
                    Text(
                        text = "Verified AurisCut v${state.release.versionName} (code ${state.release.versionCode}) and handed off to Android Package Installer.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        is UpdateUiState.InstallationCancelled -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Installation Cancelled", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "You can resume installing AurisCut ${state.release.versionName} anytime.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        is UpdateUiState.NetworkUnavailable -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_network_error"),
                shape = RoundedCornerShape(18.dp),
                color = AurisRoseDanger.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisRoseDanger.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WifiOff, contentDescription = null, tint = AurisRoseDanger)
                        Text(
                            text = "Network connection unavailable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisRoseDanger
                        )
                    }
                    Text(text = state.message, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onRetryCheck,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        is UpdateUiState.UpdateFailed -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_failed"),
                shape = RoundedCornerShape(18.dp),
                color = AurisRoseDanger.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AurisRoseDanger.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AurisRoseDanger)
                        Text(
                            text = state.errorTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisRoseDanger
                        )
                    }
                    Text(text = state.errorMessage, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDismiss) {
                            Text("Dismiss")
                        }
                        Button(onClick = onRetryCheck) {
                            Text("Retry Check")
                        }
                    }
                }
            }
        }
    }
}
