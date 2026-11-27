package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AurisCyanAccent
import com.example.ui.theme.AurisEmeraldSuccess
import com.example.ui.theme.AurisGoldAccent
import com.example.ui.theme.AurisRoseDanger
import com.example.update.InstalledBuildInfo
import com.example.update.OtaUpdateState
import com.example.update.ReleaseManifest
import com.example.update.UpdateManager
import java.io.File

@Composable
fun OtaHomeBanner(
    state: OtaUpdateState,
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (title, subtitle, accentColor) = when (state) {
        is OtaUpdateState.UpdateAvailable -> Triple(
            state.headline,
            "v${state.manifest.versionName} (${state.manifest.releaseDate}) • Tap to review & install",
            if (state.manifest.mandatory) AurisGoldAccent else AurisCyanAccent
        )
        is OtaUpdateState.Downloading -> Triple(
            "Downloading v${state.manifest.versionName} (${state.progressPercent}%)",
            "${UpdateManager.formatBytesMb(state.downloadedBytes)} / ${UpdateManager.formatBytesMb(state.totalBytes)} • ${state.speedLabel}",
            AurisCyanAccent
        )
        is OtaUpdateState.Paused -> Triple(
            "Update Download Paused (${state.progressPercent}%)",
            "Tap to resume v${state.manifest.versionName}",
            AurisGoldAccent
        )
        is OtaUpdateState.ReadyToInstall -> Triple(
            "Update Ready to Install",
            "v${state.manifest.versionName} verified (SHA-256) • Tap to install",
            AurisEmeraldSuccess
        )
        is OtaUpdateState.PermissionRequired -> Triple(
            "Install Permission Needed",
            "Allow 'Install unknown apps' to finish updating to v${state.manifest.versionName}",
            AurisGoldAccent
        )
        else -> return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onBannerClick)
            .testTag("home_github_release_banner"),
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = "Software Update",
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (state is OtaUpdateState.ReadyToInstall) "Install" else "View",
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state is OtaUpdateState.Downloading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = AurisCyanAccent
                )
            }
        }
    }
}

@Composable
fun OtaUpdateDialog(
    visible: Boolean,
    state: OtaUpdateState,
    installed: InstalledBuildInfo,
    onStartDownload: (ReleaseManifest) -> Unit,
    onPauseDownload: () -> Unit,
    onResumeDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: (ReleaseManifest, File) -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val manifest = when (state) {
        is OtaUpdateState.UpdateAvailable -> state.manifest
        is OtaUpdateState.Downloading -> state.manifest
        is OtaUpdateState.Paused -> state.manifest
        is OtaUpdateState.Verifying -> state.manifest
        is OtaUpdateState.ReadyToInstall -> state.manifest
        is OtaUpdateState.PermissionRequired -> state.manifest
        is OtaUpdateState.Installing -> state.manifest
        is OtaUpdateState.Error -> state.manifest
        else -> null
    }
    val isMandatory = manifest?.mandatory == true
    val shouldShowDialog = when (state) {
        is OtaUpdateState.UpdateAvailable,
        is OtaUpdateState.Downloading,
        is OtaUpdateState.Paused,
        is OtaUpdateState.Verifying,
        is OtaUpdateState.ReadyToInstall,
        is OtaUpdateState.PermissionRequired,
        is OtaUpdateState.Installing,
        is OtaUpdateState.ReleaseBuildingCountdown -> true
        else -> false
    }
    if (!shouldShowDialog) return

    Dialog(
        onDismissRequest = {
            if (!isMandatory) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("ota_update_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(
                1.dp,
                if (isMandatory) AurisGoldAccent else AurisCyanAccent.copy(alpha = 0.6f)
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background((if (isMandatory) AurisGoldAccent else AurisCyanAccent).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = "AurisCut Update",
                            tint = if (isMandatory) AurisGoldAccent else AurisCyanAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMandatory) "Required AurisCut Update" else "AurisCut Software Update",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (manifest != null) {
                            Text(
                                text = "v${manifest.versionName} (Build ${manifest.versionCode}) • ${manifest.releaseDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AurisCyanAccent
                            )
                        }
                    }
                    if (isMandatory) {
                        Surface(
                            color = AurisGoldAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Mandatory",
                                style = MaterialTheme.typography.labelSmall,
                                color = AurisGoldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                OtaInteractiveStateBody(
                    state = state,
                    installed = installed,
                    allowDismiss = !isMandatory,
                    onStartDownload = onStartDownload,
                    onPauseDownload = onPauseDownload,
                    onResumeDownload = onResumeDownload,
                    onCancelDownload = onCancelDownload,
                    onInstallApk = onInstallApk,
                    onOpenPermissionSettings = onOpenPermissionSettings,
                    onRetryCheck = onRetryCheck,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
fun OtaInteractiveStateBody(
    state: OtaUpdateState,
    installed: InstalledBuildInfo,
    allowDismiss: Boolean = true,
    onStartDownload: (ReleaseManifest) -> Unit,
    onPauseDownload: () -> Unit,
    onResumeDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: (ReleaseManifest, File) -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is OtaUpdateState.Idle -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AurisCyanAccent)
                    Text(
                        text = "Tap 'Check for Updates' to fetch version.json from GitHub Releases and verify SHA-256 signatures.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        is OtaUpdateState.Checking -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("update_state_checking"),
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
                        text = "Fetching release manifest & cross-checking GitHub release checksums",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is OtaUpdateState.UpToDate -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_up_to_date"),
                shape = RoundedCornerShape(16.dp),
                color = AurisEmeraldSuccess.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AurisEmeraldSuccess.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AurisEmeraldSuccess,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = state.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisEmeraldSuccess
                        )
                        Text(
                            text = "AurisCut v${state.installed.versionName} (build ${state.installed.versionCode}, ${state.installed.releaseDate}) is the latest release.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        is OtaUpdateState.NewerInstalled -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_newer_installed"),
                shape = RoundedCornerShape(16.dp),
                color = AurisCyanAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AurisCyanAccent.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = null,
                        tint = AurisCyanAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = state.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisCyanAccent
                        )
                        Text(
                            text = "Installed build ${state.installed.versionCode} is newer than GitHub release ${state.latest.versionCode}. Downgrades are disabled.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        is OtaUpdateState.UpdateAvailable -> {
            val manifest = state.manifest
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_available"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                            text = state.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AurisCyanAccent
                        )
                        Text(
                            text = "Installed: v${installed.versionName} (code ${installed.versionCode}, ${installed.releaseDate})",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "New Release: v${manifest.versionName} (code ${manifest.versionCode}, ${manifest.releaseDate})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (state.partialBytesAvailable > 0L) {
                            Text(
                                text = "Resumable download ready (${UpdateManager.formatBytesMb(state.partialBytesAvailable)} already cached)",
                                style = MaterialTheme.typography.labelSmall,
                                color = AurisGoldAccent
                            )
                        }
                    }
                }

                if (manifest.notes.isNotEmpty()) {
                    Text(
                        text = "What's New",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        manifest.notes.forEach { note ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AurisCyanAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (allowDismiss && !manifest.mandatory) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("update_later_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Later")
                        }
                    }
                    Button(
                        onClick = { onStartDownload(manifest) },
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
                        Text(
                            text = if (state.partialBytesAvailable > 0L) "Resume Update" else "Update Now",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        is OtaUpdateState.Downloading -> {
            val downMb = UpdateManager.formatBytesMb(state.downloadedBytes)
            val totalMb = if (state.totalBytes > 0L) UpdateManager.formatBytesMb(state.totalBytes) else "—"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_downloading"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Downloading AurisCut v${state.manifest.versionName}...",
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
                        text = "$downMb / $totalMb • ${state.speedLabel}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPauseDownload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pause_apk_download_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pause")
                    }
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_apk_download_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel")
                    }
                }
            }
        }

        is OtaUpdateState.Paused -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_paused"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Download Paused (${state.progressPercent}%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AurisGoldAccent
                )
                LinearProgressIndicator(
                    progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AurisGoldAccent
                )
                Text(
                    text = "${state.reason} (${UpdateManager.formatBytesMb(state.downloadedBytes)} saved)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_paused_download_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onResumeDownload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("resume_apk_download_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AurisCyanAccent,
                            contentColor = Color(0xFF041318)
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resume", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        is OtaUpdateState.Verifying -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(26.dp), color = AurisCyanAccent)
                Column {
                    Text(
                        text = "Verifying APK integrity...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Checking SHA-256 digest and signing certificate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is OtaUpdateState.ReadyToInstall -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Verified & Ready to Install",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AurisEmeraldSuccess
                )
                Text(
                    text = "AurisCut v${state.manifest.versionName} passed SHA-256 checksum and signature verification.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = { onInstallApk(state.manifest, state.apkFile) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("install_now_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AurisEmeraldSuccess,
                        contentColor = Color(0xFF03150E)
                    )
                ) {
                    Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Install Now", fontWeight = FontWeight.Bold)
                }
            }
        }

        is OtaUpdateState.PermissionRequired -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Allow Install Unknown Apps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AurisGoldAccent
                )
                Text(
                    text = "Android requires permission for AurisCut to install APK updates. Open Permission Settings, enable 'Allow from this source', then tap Install Now.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenPermissionSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_permission_settings_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Settings")
                    }
                    Button(
                        onClick = { onInstallApk(state.manifest, state.apkFile) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("install_after_permission_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Install Now")
                    }
                }
            }
        }

        is OtaUpdateState.Installing -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AurisEmeraldSuccess.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AurisEmeraldSuccess)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Android Installer Launched",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AurisEmeraldSuccess
                    )
                    Text(
                        text = "Follow the system prompt to install AurisCut v${state.manifest.versionName}.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (allowDismiss && !state.manifest.mandatory) {
                        TextButton(onClick = onDismiss) {
                            Text("Close")
                        }
                    }
                }
            }
        }

        is OtaUpdateState.ReleaseBuildingCountdown -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_building_countdown"),
                shape = RoundedCornerShape(16.dp),
                color = AurisGoldAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AurisGoldAccent.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.HourglassTop, contentDescription = null, tint = AurisGoldAccent)
                        Text(
                            text = "Release Building — Retrying in ${state.secondsRemaining}s",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AurisGoldAccent
                        )
                    }
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("Dismiss")
                        }
                        Button(onClick = onRetryCheck, modifier = Modifier.weight(1f)) {
                            Text("Retry Now")
                        }
                    }
                }
            }
        }

        is OtaUpdateState.Offline -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_network_error"),
                shape = RoundedCornerShape(16.dp),
                color = AurisRoseDanger.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AurisRoseDanger.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.WifiOff, contentDescription = null, tint = AurisRoseDanger)
                        Text(
                            text = "Offline — Connection Unavailable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisRoseDanger
                        )
                    }
                    Text(text = state.message, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onRetryCheck, shape = RoundedCornerShape(10.dp)) {
                        Text("Retry")
                    }
                }
            }
        }

        is OtaUpdateState.Error -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_failed"),
                shape = RoundedCornerShape(16.dp),
                color = AurisRoseDanger.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AurisRoseDanger.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AurisRoseDanger)
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AurisRoseDanger
                        )
                    }
                    Text(text = state.message, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onDismiss) {
                            Text("Dismiss")
                        }
                        Button(onClick = onRetryCheck) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SoftwareUpdateSettingsSection(
    installed: InstalledBuildInfo,
    updateState: OtaUpdateState,
    lastKnownLatestVersion: String,
    onCheckForUpdates: () -> Unit,
    onStartDownload: (ReleaseManifest) -> Unit,
    onPauseDownload: () -> Unit,
    onResumeDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: (ReleaseManifest, File) -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDismiss: () -> Unit,
    onOpenFullUpdater: () -> Unit
) {
    val activeManifest = when (updateState) {
        is OtaUpdateState.UpdateAvailable -> updateState.manifest
        is OtaUpdateState.Downloading -> updateState.manifest
        is OtaUpdateState.Paused -> updateState.manifest
        is OtaUpdateState.Verifying -> updateState.manifest
        is OtaUpdateState.ReadyToInstall -> updateState.manifest
        is OtaUpdateState.PermissionRequired -> updateState.manifest
        is OtaUpdateState.Installing -> updateState.manifest
        is OtaUpdateState.UpToDate -> updateState.latest
        is OtaUpdateState.NewerInstalled -> updateState.latest
        else -> null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("software_update_settings_section"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = AurisCyanAccent)
                    Text(
                        text = "Software Update",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onOpenFullUpdater) {
                    Text("Advanced")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Installed Version",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "v${installed.versionName} (code ${installed.versionCode})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AurisCyanAccent
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Build Date",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = installed.releaseDate,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (lastKnownLatestVersion.isNotBlank()) {
                Text(
                    text = "Latest Checked Release: v$lastKnownLatestVersion",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onCheckForUpdates,
                enabled = updateState !is OtaUpdateState.Checking && updateState !is OtaUpdateState.Downloading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_check_updates_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AurisCyanAccent,
                    contentColor = Color(0xFF041318)
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check for Updates", fontWeight = FontWeight.Bold)
            }

            OtaInteractiveStateBody(
                state = updateState,
                installed = installed,
                allowDismiss = true,
                onStartDownload = onStartDownload,
                onPauseDownload = onPauseDownload,
                onResumeDownload = onResumeDownload,
                onCancelDownload = onCancelDownload,
                onInstallApk = onInstallApk,
                onOpenPermissionSettings = onOpenPermissionSettings,
                onRetryCheck = onCheckForUpdates,
                onDismiss = onDismiss
            )

            // Changelog viewer when a manifest is available and not already shown in UpdateAvailable
            if (activeManifest != null &&
                updateState !is OtaUpdateState.UpdateAvailable &&
                activeManifest.notes.isNotEmpty()
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Text(
                    text = "Release Notes (v${activeManifest.versionName})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    activeManifest.notes.forEach { line ->
                        Text(
                            text = "• $line",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
