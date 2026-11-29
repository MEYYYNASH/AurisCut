package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.model.EditorBottomSheetType
import com.example.model.StudioToolDefinition
import com.example.ui.screens.EditorWorkspaceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OtaUpdateDialog
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.configureAurisCutSplashScreen
import com.example.ui.theme.AurisCutTheme
import com.example.ui.theme.AurisTheme
import com.example.ui.theme.rememberReducedMotion
import com.example.viewmodel.AurisCutViewModel
import com.example.viewmodel.MainTab
import com.example.viewmodel.executeStudioTool

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called BEFORE super.onCreate() so AndroidX SplashScreen swaps the window theme cleanly
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Obtain ViewModel early so the system splash holds strictly until initial preferences are ready
        val viewModel = ViewModelProvider(this)[AurisCutViewModel::class.java]
        configureAurisCutSplashScreen(
            splashScreen = splashScreen,
            context = this,
            isInitialDataReady = { viewModel.isInitialDataReady.value }
        )

        // Route hardware volume keys directly to STREAM_MUSIC for consistent editor playback volume
        volumeControlStream = AudioManager.STREAM_MUSIC

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
            val initialDataReady by viewModel.isInitialDataReady.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            var appearanceMode by rememberSaveable {
                mutableStateOf(if (preferences.isDarkTheme) "Dark" else "Light")
            }
            val effectiveDark = when (appearanceMode) {
                "System" -> systemDark
                "Light" -> false
                else -> true
            }

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { effectiveDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        AndroidColor.TRANSPARENT,
                        AndroidColor.TRANSPARENT
                    ) { effectiveDark }
                )
            }

            AurisCutTheme(darkTheme = effectiveDark) {
                AurisCutRootApp(
                    viewModel = viewModel,
                    appearanceMode = appearanceMode,
                    suppressOtaModal = !initialDataReady,
                    onAppearanceModeChange = { mode ->
                        appearanceMode = mode
                        when (mode) {
                            "System" -> viewModel.setDarkTheme(systemDark)
                            "Light" -> viewModel.setDarkTheme(false)
                            "Dark" -> viewModel.setDarkTheme(true)
                        }
                    }
                )
            }
        }
    }
}

private enum class MediaPickIntentMode {
    NEW_PROJECT,
    QUICK_TOOL_PROJECT,
    APPEND_TO_TIMELINE,
    ADD_PIP_OVERLAY,
    REPLACE_SELECTED_CLIP
}

private data class NavDestination(
    val tab: MainTab,
    val labelEn: String,
    val labelKm: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun AurisCutRootApp(
    viewModel: AurisCutViewModel,
    appearanceMode: String = "Dark",
    suppressOtaModal: Boolean = false,
    onAppearanceModeChange: (String) -> Unit = {}
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isEditorOpen by viewModel.isEditorOpen.collectAsStateWithLifecycle()
    val showAboutUpdateScreen by viewModel.showAboutUpdateScreen.collectAsStateWithLifecycle()
    val activeProjects by viewModel.activeProjects.collectAsStateWithLifecycle()
    val trashProjects by viewModel.trashProjects.collectAsStateWithLifecycle()
    val preferences by viewModel.preferencesState.collectAsStateWithLifecycle()
    val otaUpdateState by viewModel.otaUpdateState.collectAsStateWithLifecycle()
    val otaDialogVisible by viewModel.otaDialogVisible.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    val installedBuild = remember {
        viewModel.updateManager.getInstalledBuildInfo()
    }

    var pickMode by remember { mutableStateOf(MediaPickIntentMode.NEW_PROJECT) }
    var pendingQuickToolAspect by remember { mutableStateOf("9:16") }
    var pendingQuickToolSheet by remember { mutableStateOf(EditorBottomSheetType.NONE) }
    var pendingStudioTool by remember { mutableStateOf<StudioToolDefinition?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    fun persistReadPermissionSafely(uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
    }

    // Zero-permission Android Photo Picker for multiple videos/images
    val multiMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        uris.forEach { persistReadPermissionSafely(it) }
        when (pickMode) {
            MediaPickIntentMode.NEW_PROJECT -> {
                viewModel.createNewProjectFromMedia(
                    uris = uris,
                    initialTitle = "My video project",
                    aspectRatio = "9:16",
                    initialBottomSheet = EditorBottomSheetType.NONE
                )
            }
            MediaPickIntentMode.QUICK_TOOL_PROJECT -> {
                val toolToExecute = pendingStudioTool
                pendingStudioTool = null
                viewModel.createNewProjectFromMedia(
                    uris = uris,
                    initialTitle = toolToExecute?.titleEn ?: "My video project",
                    aspectRatio = pendingQuickToolAspect,
                    initialBottomSheet = pendingQuickToolSheet,
                    onReady = {
                        toolToExecute?.let { viewModel.executeStudioTool(it) }
                    }
                )
            }
            MediaPickIntentMode.APPEND_TO_TIMELINE -> {
                if (uris.isNotEmpty()) {
                    viewModel.appendImportedMediaUrisToTimeline(uris, asOverlay = false)
                }
            }
            MediaPickIntentMode.ADD_PIP_OVERLAY -> {
                if (uris.isNotEmpty()) {
                    viewModel.appendImportedMediaUrisToTimeline(uris, asOverlay = true)
                }
            }
            MediaPickIntentMode.REPLACE_SELECTED_CLIP -> {
                uris.firstOrNull()?.let { viewModel.replaceSelectedClipMedia(it) }
            }
        }
    }

    val singleReplacePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            persistReadPermissionSafely(uri)
            viewModel.replaceSelectedClipMedia(uri)
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            persistReadPermissionSafely(uri)
            viewModel.addAudioFileUriToTimeline(uri)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.startVoiceoverRecording()
    }

    fun launchMultiMediaPicker(mode: MediaPickIntentMode) {
        pickMode = mode
        try {
            multiMediaPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
            )
        } catch (_: Exception) {
            if (mode == MediaPickIntentMode.NEW_PROJECT || mode == MediaPickIntentMode.QUICK_TOOL_PROJECT) {
                val toolToExecute = if (mode == MediaPickIntentMode.QUICK_TOOL_PROJECT) pendingStudioTool else null
                pendingStudioTool = null
                viewModel.createNewProjectFromMedia(
                    uris = emptyList(),
                    initialTitle = toolToExecute?.titleEn ?: "My video project",
                    aspectRatio = if (mode == MediaPickIntentMode.QUICK_TOOL_PROJECT) pendingQuickToolAspect else "9:16",
                    initialBottomSheet = if (mode == MediaPickIntentMode.QUICK_TOOL_PROJECT) pendingQuickToolSheet else EditorBottomSheetType.NONE,
                    onReady = {
                        toolToExecute?.let { viewModel.executeStudioTool(it) }
                    }
                )
            }
        }
    }

    BackHandler(enabled = isEditorOpen || showAboutUpdateScreen || currentTab != MainTab.HOME) {
        when {
            isEditorOpen -> {
                if (editorState.activeBottomSheet != EditorBottomSheetType.NONE) {
                    viewModel.openBottomSheet(EditorBottomSheetType.NONE)
                } else if (editorState.isFullscreenPreview) {
                    viewModel.toggleFullscreenPreview()
                } else {
                    viewModel.closeEditorAndAutosave()
                }
            }
            showAboutUpdateScreen -> viewModel.closeAboutAndUpdatesScreen()
            currentTab != MainTab.HOME -> viewModel.selectTab(MainTab.HOME)
        }
    }

    if (isEditorOpen) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = AurisTheme.colors.bg
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EditorWorkspaceScreen(
                    state = editorState,
                    exportState = exportState,
                    isKhmer = preferences.isKhmerLocale,
                    viewModel = viewModel,
                    onRequestAddMedia = { asOverlay ->
                        launchMultiMediaPicker(
                            if (asOverlay) MediaPickIntentMode.ADD_PIP_OVERLAY
                            else MediaPickIntentMode.APPEND_TO_TIMELINE
                        )
                    },
                    onRequestReplaceMedia = {
                        try {
                            singleReplacePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        } catch (_: Exception) {
                        }
                    },
                    onRequestImportAudio = {
                        try {
                            audioFilePickerLauncher.launch(arrayOf("audio/*"))
                        } catch (_: Exception) {
                        }
                    },
                    onRequestVoicePermissionAndRecord = {
                        try {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } catch (_: Exception) {
                            viewModel.startVoiceoverRecording()
                        }
                    }
                )
            }
        }
        return
    }

    val destinations = remember {
        listOf(
            NavDestination(MainTab.HOME, "Home", "ទំព័រដើម", Icons.Outlined.Home, "nav_tab_home"),
            NavDestination(MainTab.PROJECTS, "Projects", "គម្រោង", Icons.Outlined.Folder, "nav_tab_projects"),
            NavDestination(MainTab.TEMPLATES, "Tools", "ឧបករណ៍", Icons.Outlined.Build, "nav_tab_templates"),
            NavDestination(MainTab.PROFILE, "Settings", "ការកំណត់", Icons.Outlined.Settings, "nav_tab_profile")
        )
    }

    val colors = AurisTheme.colors
    val spacing = AurisTheme.spacing
    val motion = AurisTheme.motion
    val reducedMotion = rememberReducedMotion()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = colors.bg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    Column {
                        HorizontalDivider(thickness = 0.5.dp, color = colors.divider.copy(alpha = 0.5f))
                        NavigationBar(
                            containerColor = colors.bg,
                            tonalElevation = 0.dp,
                            windowInsets = NavigationBarDefaults.windowInsets,
                            modifier = Modifier.testTag("bottom_navigation_bar")
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = dest.labelEn,
                                            modifier = Modifier.size(spacing.iconSize)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (preferences.isKhmerLocale) dest.labelKm else dest.labelEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.onAmber,
                                        selectedTextColor = colors.text,
                                        indicatorColor = colors.amber,
                                        unselectedIconColor = colors.muted,
                                        unselectedTextColor = colors.muted
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = colors.surface,
                        modifier = Modifier.testTag("side_navigation_rail")
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = dest.labelEn,
                                        modifier = Modifier.size(spacing.iconSize)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (preferences.isKhmerLocale) dest.labelKm else dest.labelEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.onAmber,
                                    selectedTextColor = colors.text,
                                    indicatorColor = colors.amber,
                                    unselectedIconColor = colors.muted,
                                    unselectedTextColor = colors.muted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(
                            durationMillis = if (reducedMotion) 0 else motion.fastMs,
                            easing = motion.easeOut
                        ),
                        label = "auris_tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    projects = activeProjects,
                                    isKhmer = preferences.isKhmerLocale,
                                    versionLabel = "v${installedBuild.versionName}",
                                    otaUpdateState = otaUpdateState,
                                    onUpdateBannerClick = {
                                        viewModel.showOtaUpdateDialog()
                                    },
                                    onNewProjectClick = {
                                        launchMultiMediaPicker(MediaPickIntentMode.NEW_PROJECT)
                                    },
                                    onQuickToolClick = { aspect, sheet ->
                                        pendingQuickToolAspect = aspect
                                        pendingQuickToolSheet = sheet
                                        launchMultiMediaPicker(MediaPickIntentMode.QUICK_TOOL_PROJECT)
                                    },
                                    onOpenProject = { project ->
                                        viewModel.openSavedProject(project)
                                    },
                                    onRenameProject = { id, newTitle ->
                                        viewModel.renameProject(id, newTitle)
                                    },
                                    onDuplicateProject = { id ->
                                        viewModel.duplicateProject(id)
                                    },
                                    onDeleteProject = { id ->
                                        viewModel.deleteProjectToTrash(id)
                                    },
                                    onViewAllProjectsClick = {
                                        viewModel.selectTab(MainTab.PROJECTS)
                                    },
                                    onSettingsClick = {
                                        viewModel.selectTab(MainTab.PROFILE)
                                    }
                                )
                            }

                            MainTab.TEMPLATES -> {
                                ToolsScreen(
                                    isKhmer = preferences.isKhmerLocale,
                                    hasActiveProject = activeProjects.isNotEmpty(),
                                    onExecuteTool = { tool ->
                                        val latestProject = activeProjects.firstOrNull()
                                        if (latestProject != null && !tool.requiresMediaPick) {
                                            viewModel.openSavedProject(latestProject)
                                            when {
                                                tool.requiresAudioPick -> {
                                                    try {
                                                        audioFilePickerLauncher.launch(arrayOf("audio/*"))
                                                    } catch (_: Exception) {
                                                        viewModel.executeStudioTool(tool)
                                                    }
                                                }
                                                tool.requiresOverlayPick -> {
                                                    launchMultiMediaPicker(MediaPickIntentMode.ADD_PIP_OVERLAY)
                                                }
                                                tool.requiresReplacePick -> {
                                                    try {
                                                        singleReplacePickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                                        )
                                                    } catch (_: Exception) {
                                                        viewModel.executeStudioTool(tool)
                                                    }
                                                }
                                                else -> {
                                                    viewModel.executeStudioTool(tool)
                                                }
                                            }
                                        } else {
                                            pendingQuickToolAspect = tool.defaultAspectRatio
                                            pendingQuickToolSheet = if (tool.openSheetAfterRun) {
                                                tool.targetSheet
                                            } else {
                                                EditorBottomSheetType.NONE
                                            }
                                            pendingStudioTool = tool
                                            launchMultiMediaPicker(MediaPickIntentMode.QUICK_TOOL_PROJECT)
                                        }
                                    }
                                )
                            }

                            MainTab.PROJECTS -> {
                                ProjectsScreen(
                                    activeProjects = activeProjects,
                                    trashProjects = trashProjects,
                                    isKhmer = preferences.isKhmerLocale,
                                    onNewProjectClick = {
                                        launchMultiMediaPicker(MediaPickIntentMode.NEW_PROJECT)
                                    },
                                    onOpenProject = { project -> viewModel.openSavedProject(project) },
                                    onRenameProject = { id, title -> viewModel.renameProject(id, title) },
                                    onDuplicateProject = { id -> viewModel.duplicateProject(id) },
                                    onDeleteToTrash = { id -> viewModel.deleteProjectToTrash(id) },
                                    onRestoreFromTrash = { id -> viewModel.restoreProjectFromTrash(id) },
                                    onPermanentDelete = { id -> viewModel.permanentDeleteProject(id) }
                                )
                            }

                            MainTab.PROFILE -> {
                                ProfileAndSettingsScreen(
                                    preferences = preferences,
                                    installedBuild = installedBuild,
                                    otaUpdateState = otaUpdateState,
                                    showDedicatedAboutUpdateSubscreen = showAboutUpdateScreen,
                                    appearanceMode = appearanceMode,
                                    activeProjectCount = activeProjects.size,
                                    exportState = exportState,
                                    onUpdateExportSettings = { transform -> viewModel.updateExportSettings(transform) },
                                    onOpenAboutSubscreen = { viewModel.openAboutAndUpdatesScreen() },
                                    onCloseAboutSubscreen = { viewModel.closeAboutAndUpdatesScreen() },
                                    onAppearanceModeChange = onAppearanceModeChange,
                                    onToggleDarkTheme = { dark ->
                                        onAppearanceModeChange(if (dark) "Dark" else "Light")
                                    },
                                    onToggleKhmerLocale = { viewModel.setKhmerLocale(it) },
                                    onToggleAutoCheckUpdates = { viewModel.setAutoCheckUpdates(it) },
                                    onToggleAutosave = { viewModel.setAutosaveEnabled(it) },
                                    onToggleHardwareAccel = { viewModel.setHardwareAccelEnabled(it) },
                                    onSaveGitHubRepo = { owner, repo -> viewModel.saveGitHubRepoConfig(owner, repo) },
                                    onCheckForUpdates = { owner, repo, simulated ->
                                        viewModel.checkForOtaUpdates(owner, repo, silent = false, simulatedOverride = simulated)
                                    },
                                    onStartOtaDownload = { manifest ->
                                        viewModel.startOtaDownload(manifest)
                                    },
                                    onPauseOtaDownload = {
                                        viewModel.pauseOtaDownload()
                                    },
                                    onResumeOtaDownload = {
                                        viewModel.resumeOtaDownload()
                                    },
                                    onCancelOtaDownload = {
                                        viewModel.cancelOtaDownload()
                                    },
                                    onInstallOtaApk = { manifest, apkFile ->
                                        viewModel.installOtaApk(manifest, apkFile)
                                    },
                                    onSaveApkToDownloads = { manifest, apkFile ->
                                        viewModel.saveVerifiedApkToDownloads(manifest, apkFile)
                                    },
                                    onUninstallCurrentApp = {
                                        viewModel.uninstallCurrentAppForReinstall()
                                    },
                                    onOpenUnknownSourcesSettings = {
                                        viewModel.openUnknownAppsSettings()
                                    },
                                    onDismissUpdateState = {
                                        viewModel.resetOtaUpdateState()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    OtaUpdateDialog(
        visible = otaDialogVisible && !suppressOtaModal,
        state = otaUpdateState,
        installed = installedBuild,
        onStartDownload = { manifest -> viewModel.startOtaDownload(manifest) },
        onPauseDownload = { viewModel.pauseOtaDownload() },
        onResumeDownload = { viewModel.resumeOtaDownload() },
        onCancelDownload = { viewModel.cancelOtaDownload() },
        onInstallApk = { manifest, apkFile -> viewModel.installOtaApk(manifest, apkFile) },
        onSaveApkToDownloads = { manifest, apkFile -> viewModel.saveVerifiedApkToDownloads(manifest, apkFile) },
        onUninstallCurrentApp = { viewModel.uninstallCurrentAppForReinstall() },
        onOpenPermissionSettings = { viewModel.openUnknownAppsSettings() },
        onRetryCheck = { viewModel.checkForOtaUpdates(silent = false) },
        onDismiss = { viewModel.dismissOtaUpdateDialog() }
    )
}
