package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.WifiOff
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.aurisClickable
import com.example.ui.theme.aurisPressScale
import com.example.ui.theme.rememberReducedMotion
import com.example.update.InstalledBuildInfo
import com.example.update.OtaUpdateState
import com.example.update.ReleaseManifest
import com.example.update.UpdateManager
import java.io.File

private enum class ChangelogTagType(val label: String) {
    FEATURE("Feature"),
    CHORE("Chore"),
    FIX("Fix")
}

private fun classifyReleaseNoteTag(note: String): ChangelogTagType {
    val normalized = note.trim().lowercase()
    return when {
        normalized.startsWith("fix") ||
            normalized.contains("fixed ") ||
            normalized.contains("bug") ||
            normalized.contains("crash") ||
            normalized.contains("clipping") ||
            normalized.contains("overlap") -> ChangelogTagType.FIX
        normalized.startsWith("chore") ||
            normalized.startsWith("improved") ||
            normalized.startsWith("refined") ||
            normalized.startsWith("updated") ||
            normalized.startsWith("optimized") ||
            normalized.startsWith("bumped") ||
            normalized.contains("pipeline") ||
            normalized.contains("theme") -> ChangelogTagType.CHORE
        else -> ChangelogTagType.FEATURE
    }
}

private val DefaultInstalledReleaseNotes = listOf(
    "Added unified dark-first studio design system with amber accent and Inter typography.",
    "Added quick-launch Tools directory and two-step Trash confirmation in Projects.",
    "Fixed timeline track label overlap and bottom sheet top header clipping.",
    "Improved Software Update diagnostics and release changelog viewer."
)

@Composable
fun OtaHomeBanner(
    state: OtaUpdateState,
    onBannerClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    val (title, subtitle, accentColor) = when (state) {
        is OtaUpdateState.UpdateAvailable -> Triple(
            state.headline,
            "v${state.manifest.versionName} (${state.manifest.releaseDate}) • Tap to review & install",
            colors.amber
        )
        is OtaUpdateState.Downloading -> Triple(
            "Downloading v${state.manifest.versionName} (${state.progressPercent}%)",
            "${UpdateManager.formatBytesMb(state.downloadedBytes)} / ${UpdateManager.formatBytesMb(state.totalBytes)} • ${state.speedLabel}",
            colors.amber
        )
        is OtaUpdateState.Paused -> Triple(
            "Update Download Paused (${state.progressPercent}%)",
            "Tap to resume v${state.manifest.versionName}",
            colors.amber
        )
        is OtaUpdateState.ReadyToInstall -> if (state.hasSigningCertMismatch) {
            Triple(
                "Update Ready — Reinstall Required",
                "v${state.manifest.versionName} verified (SHA-256) • Different signing key",
                colors.amber
            )
        } else {
            Triple(
                "Update Ready to Install",
                "v${state.manifest.versionName} verified (SHA-256) • Tap to install",
                colors.success
            )
        }
        is OtaUpdateState.PermissionRequired -> Triple(
            "Install Permission Needed",
            "Allow 'Install unknown apps' to finish updating to v${state.manifest.versionName}",
            colors.amber
        )
        else -> return
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .clip(RoundedCornerShape(radius.cardCompact))
            .aurisClickable(onClick = onBannerClick)
            .testTag("home_github_release_banner"),
        shape = RoundedCornerShape(radius.cardCompact),
        color = colors.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(horizontal = spacing.md, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = "Software Update",
                        tint = accentColor,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.text,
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
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(radius.chip)
                ) {
                    Text(
                        text = if (state is OtaUpdateState.ReadyToInstall) "Install" else "View",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (state is OtaUpdateState.Downloading) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(radius.pill)),
                    color = colors.amber,
                    trackColor = colors.surface2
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
    onSaveApkToDownloads: (ReleaseManifest, File) -> Unit = { _, _ -> },
    onUninstallCurrentApp: () -> Unit = {},
    onOpenPermissionSettings: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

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
                .padding(horizontal = spacing.screenPadding)
                .testTag("ota_update_dialog"),
            shape = RoundedCornerShape(radius.sheet),
            color = colors.surface,
            tonalElevation = 0.dp,
            border = BorderStroke(
                1.dp,
                if (isMandatory) colors.amber else colors.divider
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(spacing.screenPadding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(radius.chip))
                            .background(colors.amberSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = "AurisCut Update",
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMandatory) "Required AurisCut Update" else "AurisCut Software Update",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                        if (manifest != null) {
                            Text(
                                text = "v${manifest.versionName} (Build ${manifest.versionCode}) • ${manifest.releaseDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.amber
                            )
                        }
                    }
                    if (isMandatory) {
                        Surface(
                            color = colors.amberSoft,
                            shape = RoundedCornerShape(radius.pill)
                        ) {
                            Text(
                                text = "Mandatory",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amber,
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
                    onSaveApkToDownloads = onSaveApkToDownloads,
                    onUninstallCurrentApp = onUninstallCurrentApp,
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
    onSaveApkToDownloads: (ReleaseManifest, File) -> Unit = { _, _ -> },
    onUninstallCurrentApp: () -> Unit = {},
    onOpenPermissionSettings: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing

    when (state) {
        is OtaUpdateState.Idle -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.button),
                color = colors.surface2
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Info",
                        tint = colors.amber,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                    Text(
                        text = "Tap 'Check for updates' to fetch version.json and verify SHA-256 checksums.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        is OtaUpdateState.Checking -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.xs)
                    .testTag("update_state_checking"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = colors.amber,
                    strokeWidth = 2.5.dp
                )
                Column {
                    Text(
                        text = "Checking for updates...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                    Text(
                        text = "Fetching release manifest & cross-checking GitHub release checksums",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        is OtaUpdateState.UpToDate -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_up_to_date"),
                shape = RoundedCornerShape(radius.button),
                color = colors.successSoft,
                border = BorderStroke(1.dp, colors.success.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Up to date",
                        tint = colors.success,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                    Column {
                        Text(
                            text = state.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.success
                        )
                        Text(
                            text = "AurisCut v${state.installed.versionName} (build ${state.installed.versionCode}, ${state.installed.releaseDate}) is current.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.text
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
                shape = RoundedCornerShape(radius.button),
                color = colors.amberSoft,
                border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = "Newer build installed",
                        tint = colors.amber,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                    Column {
                        Text(
                            text = state.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.amber
                        )
                        Text(
                            text = "Installed build ${state.installed.versionCode} is newer than release ${state.latest.versionCode}. Downgrades disabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.text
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
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Surface(
                    color = colors.surface2,
                    shape = RoundedCornerShape(radius.button)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = state.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.amber
                        )
                        Text(
                            text = "Installed: v${installed.versionName} (build ${installed.versionCode}, ${installed.releaseDate})",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                        Text(
                            text = "New Release: v${manifest.versionName} (build ${manifest.versionCode}, ${manifest.releaseDate})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.text
                        )
                        if (state.partialBytesAvailable > 0L) {
                            Text(
                                text = "Resumable download ready (${UpdateManager.formatBytesMb(state.partialBytesAvailable)} cached)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amber
                            )
                        }
                    }
                }

                if (manifest.notes.isNotEmpty()) {
                    Text(
                        text = "What's new",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.text
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        manifest.notes.forEach { note ->
                            ChangelogNoteRow(note = note)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    if (allowDismiss && !manifest.mandatory) {
                        val laterInteraction = remember { MutableInteractionSource() }
                        OutlinedButton(
                            onClick = onDismiss,
                            interactionSource = laterInteraction,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget)
                                .aurisPressScale(laterInteraction)
                                .testTag("update_later_button"),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("Later")
                        }
                    }
                    val updateInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = { onStartDownload(manifest) },
                        interactionSource = updateInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(updateInteraction)
                            .testTag("update_now_button"),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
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
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = "Downloading AurisCut v${state.manifest.versionName}...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.text
                )
                LinearProgressIndicator(
                    progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(radius.pill)),
                    color = colors.amber,
                    trackColor = colors.surface2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${state.progressPercent}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.amber,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$downMb / $totalMb • ${state.speedLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.muted
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    val pauseInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onPauseDownload,
                        interactionSource = pauseInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(pauseInteraction)
                            .testTag("pause_apk_download_button"),
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Icon(Icons.Outlined.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pause")
                    }
                    val cancelInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onCancelDownload,
                        interactionSource = cancelInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(cancelInteraction)
                            .testTag("cancel_apk_download_button"),
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
                    ) {
                        Icon(Icons.Outlined.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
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
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = "Download Paused (${state.progressPercent}%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.amber
                )
                LinearProgressIndicator(
                    progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(radius.pill)),
                    color = colors.amber,
                    trackColor = colors.surface2
                )
                Text(
                    text = "${state.reason} (${UpdateManager.formatBytesMb(state.downloadedBytes)} saved)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    val cancelInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onCancelDownload,
                        interactionSource = cancelInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(cancelInteraction)
                            .testTag("cancel_paused_download_button"),
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
                    ) {
                        Text("Cancel")
                    }
                    val resumeInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onResumeDownload,
                        interactionSource = resumeInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(resumeInteraction)
                            .testTag("resume_apk_download_button"),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        )
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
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
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = colors.amber,
                    strokeWidth = 2.5.dp
                )
                Column {
                    Text(
                        text = "Verifying APK integrity...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                    Text(
                        text = "Checking SHA-256 digest and signing certificate",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        is OtaUpdateState.ReadyToInstall -> {
            if (state.hasSigningCertMismatch) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_state_cert_mismatch"),
                    shape = RoundedCornerShape(radius.button),
                    color = colors.amberSoft,
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Text(
                            text = "One-Time Clean Reinstall Needed",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.amber
                        )
                        Text(
                            text = "AurisCut v${state.manifest.versionName} is ready, but this older installed version needs a quick one-time swap. Future updates will install in 1 tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.text
                        )
                        Text(
                            text = "1. Tap Save APK  →  2. Tap Remove Old Version  →  3. Open Downloads and tap AurisCut-v${state.manifest.versionName}.apk",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.muted
                        )
                        if (!state.exportedPathMessage.isNullOrBlank()) {
                            Surface(
                                color = colors.successSoft,
                                shape = RoundedCornerShape(radius.chip)
                            ) {
                                Text(
                                    text = state.exportedPathMessage,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.success,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        val saveInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { onSaveApkToDownloads(state.manifest, state.apkFile) },
                            interactionSource = saveInteraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = spacing.minTouchTarget)
                                .aurisPressScale(saveInteraction)
                                .testTag("save_apk_downloads_button"),
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.amber,
                                contentColor = colors.onAmber
                            )
                        ) {
                            Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.exportedPathMessage.isNullOrBlank()) "1. Save APK to Downloads" else "Saved — Tap to Save Again",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            val uninstallInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = onUninstallCurrentApp,
                                interactionSource = uninstallInteraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = spacing.minTouchTarget)
                                    .aurisPressScale(uninstallInteraction)
                                    .testTag("uninstall_for_update_button"),
                                shape = RoundedCornerShape(radius.button),
                                border = BorderStroke(1.dp, colors.divider),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
                            ) {
                                Text("2. Remove Old", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            val installInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = { onInstallApk(state.manifest, state.apkFile) },
                                interactionSource = installInteraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = spacing.minTouchTarget)
                                    .aurisPressScale(installInteraction)
                                    .testTag("try_install_anyway_button"),
                                shape = RoundedCornerShape(radius.button),
                                border = BorderStroke(1.dp, colors.divider),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                            ) {
                                Text("Try Direct Install", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(
                        text = "Ready to Install",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.success
                    )
                    Text(
                        text = "AurisCut v${state.manifest.versionName} is downloaded and verified. Tap below to update in place.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                    val installInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = { onInstallApk(state.manifest, state.apkFile) },
                        interactionSource = installInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(installInteraction)
                            .testTag("install_now_button"),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.success,
                            contentColor = colors.onSuccess
                        )
                    ) {
                        Icon(Icons.Outlined.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Install Update", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        is OtaUpdateState.PermissionRequired -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = "Allow App Updates",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.amber
                )
                Text(
                    text = "Turn on 'Allow from this source' in Android Settings, then tap Install Update.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    val permInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onOpenPermissionSettings,
                        interactionSource = permInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(permInteraction)
                            .testTag("open_permission_settings_button"),
                        shape = RoundedCornerShape(radius.button),
                        border = BorderStroke(1.dp, colors.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Settings")
                    }
                    val installInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = { onInstallApk(state.manifest, state.apkFile) },
                        interactionSource = installInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = spacing.minTouchTarget)
                            .aurisPressScale(installInteraction)
                            .testTag("install_after_permission_button"),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        )
                    ) {
                        Text("Install Update", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        is OtaUpdateState.Installing -> {
            var showInstallHelp by rememberSaveable { mutableStateOf(false) }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(radius.button),
                color = colors.successSoft,
                border = BorderStroke(1.dp, colors.success.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Installer Opened",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.success
                    )
                    Text(
                        text = "Tap Update in the Android prompt to finish installing AurisCut v${state.manifest.versionName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text
                    )
                    if (!state.exportedPathMessage.isNullOrBlank()) {
                        Text(
                            text = state.exportedPathMessage,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.success
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showInstallHelp = !showInstallHelp },
                            modifier = Modifier.heightIn(min = spacing.minTouchTarget)
                        ) {
                            Text(
                                text = if (showInstallHelp) "Hide help" else "Install failed?",
                                color = colors.muted
                            )
                        }
                        if (allowDismiss && !state.manifest.mandatory) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.heightIn(min = spacing.minTouchTarget)
                            ) {
                                Text("Close", color = colors.text)
                            }
                        }
                    }
                    AnimatedVisibility(visible = showInstallHelp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "If Android says the package conflicts with an older build, save the APK to Downloads, remove the old version once, then tap the file in Downloads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                OutlinedButton(
                                    onClick = { onSaveApkToDownloads(state.manifest, state.apkFile) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = spacing.minTouchTarget)
                                        .testTag("installing_save_apk_button"),
                                    shape = RoundedCornerShape(radius.button),
                                    border = BorderStroke(1.dp, colors.divider),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                                ) {
                                    Text("Save APK", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onUninstallCurrentApp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = spacing.minTouchTarget)
                                        .testTag("installing_uninstall_old_button"),
                                    shape = RoundedCornerShape(radius.button),
                                    border = BorderStroke(1.dp, colors.divider),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger)
                                ) {
                                    Text("Remove Old", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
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
                shape = RoundedCornerShape(radius.button),
                color = colors.amberSoft,
                border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Outlined.HourglassTop,
                            contentDescription = "Release building",
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                        Text(
                            text = "Release Building — Retrying in ${state.secondsRemaining}s",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.amber
                        )
                    }
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("Dismiss")
                        }
                        Button(
                            onClick = onRetryCheck,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.minTouchTarget),
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.amber,
                                contentColor = colors.onAmber
                            )
                        ) {
                            Text("Retry Now", fontWeight = FontWeight.Bold)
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
                shape = RoundedCornerShape(radius.button),
                color = colors.amberSoft,
                border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Outlined.WifiOff,
                            contentDescription = "Offline",
                            tint = colors.amber,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                        Text(
                            text = "Offline — Connection Unavailable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.amber
                        )
                    }
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text
                    )
                    Button(
                        onClick = onRetryCheck,
                        modifier = Modifier.heightIn(min = spacing.minTouchTarget),
                        shape = RoundedCornerShape(radius.button),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber
                        )
                    ) {
                        Text("Retry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        is OtaUpdateState.Error -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_state_failed"),
                shape = RoundedCornerShape(radius.button),
                color = colors.dangerSoft,
                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ErrorOutline,
                            contentDescription = "Update error",
                            tint = colors.danger,
                            modifier = Modifier.size(spacing.iconSize)
                        )
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.danger
                        )
                    }
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = spacing.minTouchTarget),
                            shape = RoundedCornerShape(radius.button),
                            border = BorderStroke(1.dp, colors.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.text)
                        ) {
                            Text("Dismiss")
                        }
                        Button(
                            onClick = onRetryCheck,
                            modifier = Modifier.heightIn(min = spacing.minTouchTarget),
                            shape = RoundedCornerShape(radius.button),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.amber,
                                contentColor = colors.onAmber
                            )
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", fontWeight = FontWeight.Bold)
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
    onSaveApkToDownloads: (ReleaseManifest, File) -> Unit = { _, _ -> },
    onUninstallCurrentApp: () -> Unit = {},
    onOpenPermissionSettings: () -> Unit,
    onDismiss: () -> Unit,
    onOpenFullUpdater: () -> Unit
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val spacing = AurisTheme.spacing
    val motion = AurisTheme.motion
    val reducedMotion = rememberReducedMotion()

    var whatsNewExpanded by rememberSaveable { mutableStateOf(false) }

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

    val releaseNotes = remember(activeManifest) {
        activeManifest?.notes?.takeIf { it.isNotEmpty() } ?: DefaultInstalledReleaseNotes
    }

    val statusRingData = when (updateState) {
        is OtaUpdateState.UpToDate -> Triple(
            colors.success,
            updateState.headline,
            "AurisCut v${installed.versionName} (build ${installed.versionCode}) matches the latest release."
        )
        is OtaUpdateState.NewerInstalled -> Triple(
            colors.success,
            updateState.headline,
            "Build ${installed.versionCode} is ahead of release ${updateState.latest.versionCode}."
        )
        is OtaUpdateState.Checking -> Triple(
            colors.amber,
            "Checking for updates...",
            "Fetching release manifest and verifying release checksums."
        )
        is OtaUpdateState.Verifying -> Triple(
            colors.amber,
            "Verifying package integrity...",
            "Checking SHA-256 digest and signing certificate."
        )
        is OtaUpdateState.Downloading -> Triple(
            colors.amber,
            "Downloading v${updateState.manifest.versionName} (${updateState.progressPercent}%)",
            "${UpdateManager.formatBytesMb(updateState.downloadedBytes)} • ${updateState.speedLabel}"
        )
        is OtaUpdateState.ReadyToInstall -> if (updateState.hasSigningCertMismatch) {
            Triple(
                colors.amber,
                "Reinstall needed for v${updateState.manifest.versionName}",
                "SHA-256 verified. Save APK & uninstall the old mismatched build."
            )
        } else {
            Triple(
                colors.success,
                "Update v${updateState.manifest.versionName} ready",
                "SHA-256 verified. Tap Install Now below to update."
            )
        }
        is OtaUpdateState.UpdateAvailable -> Triple(
            colors.amber,
            updateState.headline,
            "v${updateState.manifest.versionName} (${updateState.manifest.releaseDate}) is ready to download."
        )
        is OtaUpdateState.Paused -> Triple(
            colors.amber,
            "Download paused (${updateState.progressPercent}%)",
            "Saved ${UpdateManager.formatBytesMb(updateState.downloadedBytes)} locally. Resume anytime."
        )
        is OtaUpdateState.PermissionRequired -> Triple(
            colors.amber,
            "Install permission required",
            "Allow unknown app installs in Android Settings to continue."
        )
        is OtaUpdateState.Installing -> Triple(
            colors.success,
            "Installer launched",
            "Confirm the system installation prompt to finish."
        )
        is OtaUpdateState.ReleaseBuildingCountdown -> Triple(
            colors.amber,
            "Release building (${updateState.secondsRemaining}s)",
            "Waiting for GitHub Actions build artifacts to publish."
        )
        is OtaUpdateState.Offline -> Triple(
            colors.amber,
            "Offline — check paused",
            "No internet connection. Reconnect and tap Check for updates."
        )
        is OtaUpdateState.Error -> Triple(
            colors.amber,
            updateState.title,
            updateState.message
        )
        is OtaUpdateState.Idle -> Triple(
            colors.amber,
            if (lastKnownLatestVersion.isNotBlank()) "Latest known: v$lastKnownLatestVersion" else "Ready to check for updates",
            "Tap Check for updates to compare your build with GitHub Releases."
        )
    }

    val ringColor = statusRingData.first
    val statusTitle = statusRingData.second
    val statusSubtitle = statusRingData.third

    val statusTestTag = when (updateState) {
        is OtaUpdateState.UpToDate -> "update_state_up_to_date"
        is OtaUpdateState.NewerInstalled -> "update_state_newer_installed"
        is OtaUpdateState.Checking -> "update_state_checking"
        else -> "ota_status_ring_summary"
    }

    val isBusy = updateState is OtaUpdateState.Checking ||
        updateState is OtaUpdateState.Downloading ||
        updateState is OtaUpdateState.Verifying

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("software_update_settings_section"),
        shape = RoundedCornerShape(radius.card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider)
    ) {
        Column(
            modifier = Modifier.padding(spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            // Card Header: Icon + "Software Update" + "Advanced"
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
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        tint = colors.amber,
                        modifier = Modifier.size(spacing.iconSize)
                    )
                    Text(
                        text = "Software Update",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.text
                    )
                }
                TextButton(
                    onClick = onOpenFullUpdater,
                    modifier = Modifier
                        .heightIn(min = spacing.minTouchTarget)
                        .testTag("software_update_advanced_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Advanced",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.amber,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Status Ring + 2-line message
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(statusTestTag),
                shape = RoundedCornerShape(radius.button),
                color = colors.surface2
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ringColor.copy(alpha = 0.14f))
                            .border(
                                width = 2.dp,
                                color = ringColor.copy(alpha = if (isBusy) 0.25f else 0.75f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when (updateState) {
                            is OtaUpdateState.Checking,
                            is OtaUpdateState.Downloading,
                            is OtaUpdateState.Verifying -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = colors.amber,
                                    strokeWidth = 2.5.dp
                                )
                            }
                            is OtaUpdateState.UpToDate,
                            is OtaUpdateState.NewerInstalled,
                            is OtaUpdateState.Installing -> {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Up to date",
                                    tint = colors.success,
                                    modifier = Modifier.size(spacing.iconSize)
                                )
                            }
                            is OtaUpdateState.ReadyToInstall -> {
                                Icon(
                                    imageVector = if (updateState.hasSigningCertMismatch) Icons.Outlined.Info else Icons.Outlined.CheckCircle,
                                    contentDescription = if (updateState.hasSigningCertMismatch) "Reinstall needed" else "Ready to install",
                                    tint = if (updateState.hasSigningCertMismatch) colors.amber else colors.success,
                                    modifier = Modifier.size(spacing.iconSize)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Update status",
                                    tint = colors.amber,
                                    modifier = Modifier.size(spacing.iconSize)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3 Metric Tiles: Installed, Build, Released
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                UpdateMetricTile(
                    label = "Installed",
                    value = "v${installed.versionName}",
                    modifier = Modifier.weight(1f)
                )
                UpdateMetricTile(
                    label = "Build",
                    value = "#${installed.versionCode}",
                    modifier = Modifier.weight(1f)
                )
                UpdateMetricTile(
                    label = "Released",
                    value = installed.releaseDate,
                    modifier = Modifier.weight(1f)
                )
            }

            // Full-width "Check for updates" button (18dp radius, >= 48dp touch target)
            val checkInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onCheckForUpdates,
                enabled = !isBusy,
                interactionSource = checkInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .aurisPressScale(checkInteraction, enabled = !isBusy)
                    .testTag("settings_check_updates_button"),
                shape = RoundedCornerShape(radius.button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.invertedBg,
                    contentColor = colors.invertedText,
                    disabledContainerColor = colors.surface2,
                    disabledContentColor = colors.muted
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (updateState is OtaUpdateState.Checking) "Checking..." else "Check for updates",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Show interactive actions when downloading, paused, update available, error, etc.
            val showInlineActions = updateState is OtaUpdateState.UpdateAvailable ||
                updateState is OtaUpdateState.Downloading ||
                updateState is OtaUpdateState.Paused ||
                updateState is OtaUpdateState.ReadyToInstall ||
                updateState is OtaUpdateState.PermissionRequired ||
                updateState is OtaUpdateState.Installing ||
                updateState is OtaUpdateState.ReleaseBuildingCountdown ||
                updateState is OtaUpdateState.Offline ||
                updateState is OtaUpdateState.Error

            if (showInlineActions) {
                OtaInteractiveStateBody(
                    state = updateState,
                    installed = installed,
                    allowDismiss = true,
                    onStartDownload = onStartDownload,
                    onPauseDownload = onPauseDownload,
                    onResumeDownload = onResumeDownload,
                    onCancelDownload = onCancelDownload,
                    onInstallApk = onInstallApk,
                    onSaveApkToDownloads = onSaveApkToDownloads,
                    onUninstallCurrentApp = onUninstallCurrentApp,
                    onOpenPermissionSettings = onOpenPermissionSettings,
                    onRetryCheck = onCheckForUpdates,
                    onDismiss = onDismiss
                )
            }

            HorizontalDivider(color = colors.divider)

            // Collapsible "What's new" with Feature / Chore / Fix tags
            val chevronRotation by animateFloatAsState(
                targetValue = if (whatsNewExpanded) 180f else 0f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 0 else motion.fastMs,
                    easing = motion.easeOut
                ),
                label = "whats_new_chevron"
            )
            val notesVersionLabel = activeManifest?.versionName ?: installed.versionName

            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = spacing.minTouchTarget)
                        .clip(RoundedCornerShape(radius.chip))
                        .aurisClickable { whatsNewExpanded = !whatsNewExpanded }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag("whats_new_toggle_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        Text(
                            text = "What's new",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                        Surface(
                            color = colors.surface2,
                            shape = RoundedCornerShape(radius.pill)
                        ) {
                            Text(
                                text = "v$notesVersionLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = if (whatsNewExpanded) "Collapse What's new" else "Expand What's new",
                        tint = colors.muted,
                        modifier = Modifier
                            .size(spacing.iconSize)
                            .rotate(chevronRotation)
                    )
                }

                AnimatedVisibility(
                    visible = whatsNewExpanded,
                    enter = fadeIn(tween(if (reducedMotion) 0 else motion.fastMs)) +
                        expandVertically(tween(if (reducedMotion) 0 else motion.standardMs)),
                    exit = fadeOut(tween(if (reducedMotion) 0 else motion.fastMs)) +
                        shrinkVertically(tween(if (reducedMotion) 0 else motion.fastMs))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("whats_new_notes_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        releaseNotes.forEach { line ->
                            ChangelogNoteRow(note = line)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius.button),
        color = colors.surface2
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChangelogNoteRow(note: String) {
    val colors = AurisTheme.colors
    val radius = AurisTheme.radius
    val tag = remember(note) { classifyReleaseNoteTag(note) }

    val (tagBg, tagText) = when (tag) {
        ChangelogTagType.FEATURE -> colors.amberSoft to colors.amber
        ChangelogTagType.FIX -> colors.dangerSoft to colors.danger
        ChangelogTagType.CHORE -> colors.surface2 to colors.muted
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = tagBg,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = tag.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tagText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = note,
            style = MaterialTheme.typography.bodySmall,
            color = colors.text,
            modifier = Modifier.weight(1f)
        )
    }
}
