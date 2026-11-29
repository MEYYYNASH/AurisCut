package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.update.GitHubUpdateService
import com.example.update.ReleaseMetadata
import com.example.update.VersionComparator
import com.example.update.VersionComparisonOutcome
import com.example.viewmodel.executeStudioTool
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read AurisCut app_name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AurisCut", appName)
    }

    @Test
    fun `Scenario A - installed versionCode equals latest release versionCode`() {
        val release = ReleaseMetadata(
            versionName = "1.0.0",
            versionCode = 1L,
            releaseTitle = "AurisCut 1.0.0",
            releaseNotes = "Initial release",
            publishedAt = "2026-11-27",
            apkDownloadUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_600_000L,
            releasePageUrl = "https://github.com/MEYYYNASH/AurisCut/releases"
        )
        val result = VersionComparator.compare(
            installedVersionName = "1.0.0",
            installedVersionCode = 1L,
            release = release
        )
        assertEquals(VersionComparisonOutcome.UP_TO_DATE, result.outcome)
        assertEquals("You're up to date.", result.statusHeadline)
        assertFalse(result.canUpdateNow)
    }

    @Test
    fun `Scenario B - installed versionCode lower than release and newer versionName`() {
        val release = ReleaseMetadata(
            versionName = "1.0.1",
            versionCode = 2L,
            releaseTitle = "AurisCut 1.0.1",
            releaseNotes = "Bug fixes",
            publishedAt = "2026-11-27",
            apkDownloadUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.1/AurisCut.apk",
            apkFileSizeBytes = 19_800_000L,
            releasePageUrl = "https://github.com/MEYYYNASH/AurisCut/releases"
        )
        val result = VersionComparator.compare(
            installedVersionName = "1.0.0",
            installedVersionCode = 1L,
            release = release
        )
        assertEquals(VersionComparisonOutcome.UPDATE_AVAILABLE_VERSION, result.outcome)
        assertEquals("Update available — Version 1.0.1", result.statusHeadline)
        assertTrue(result.canUpdateNow)
    }

    @Test
    fun `Scenario C - installed versionCode lower than release with same versionName rebuild`() {
        val release = ReleaseMetadata(
            versionName = "1.0.0",
            versionCode = 2L,
            releaseTitle = "AurisCut 1.0.0 Rebuild",
            releaseNotes = "Hotfix rebuild",
            publishedAt = "2026-11-27",
            apkDownloadUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_800_000L,
            releasePageUrl = "https://github.com/MEYYYNASH/AurisCut/releases"
        )
        val result = VersionComparator.compare(
            installedVersionName = "1.0.0",
            installedVersionCode = 1L,
            release = release
        )
        assertEquals(VersionComparisonOutcome.UPDATE_AVAILABLE_REBUILD, result.outcome)
        assertEquals("Update available — New build available.", result.statusHeadline)
        assertTrue(result.canUpdateNow)
    }

    @Test
    fun `Scenario D - installed versionCode greater than latest release blocks downgrade`() {
        val release = ReleaseMetadata(
            versionName = "1.0.0",
            versionCode = 1L,
            releaseTitle = "AurisCut 1.0.0",
            releaseNotes = "Older build",
            publishedAt = "2026-11-27",
            apkDownloadUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_600_000L,
            releasePageUrl = "https://github.com/MEYYYNASH/AurisCut/releases"
        )
        val result = VersionComparator.compare(
            installedVersionName = "1.0.1",
            installedVersionCode = 2L,
            release = release
        )
        assertEquals(VersionComparisonOutcome.NEWER_INSTALLED, result.outcome)
        assertEquals("You're using a newer version.", result.statusHeadline)
        assertFalse(result.canUpdateNow)
    }

    @Test
    fun `Trusted GitHub asset URL validation rejects untrusted domains and HTTP`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = GitHubUpdateService(context)
        assertTrue(
            service.isTrustedGitHubAssetUrl(
                "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.1/AurisCut.apk",
                "MEYYYNASH",
                "AurisCut"
            )
        )
        assertFalse(
            service.isTrustedGitHubAssetUrl(
                "http://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.1/AurisCut.apk",
                "MEYYYNASH",
                "AurisCut"
            )
        )
        assertFalse(
            service.isTrustedGitHubAssetUrl(
                "https://malicious-mirror.example.com/AurisCut.apk",
                "MEYYYNASH",
                "AurisCut"
            )
        )
    }

    @Test
    fun `UpdateManager parses version json manifest accurately`() {
        val raw = """
            {
              "versionName": "1.2.0",
              "versionCode": 5,
              "releaseDate": "2026-12-01",
              "releaseTimestampMs": 1796160000000,
              "apkUrl": "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.2.0/AurisCut-v1.2.0.apk",
              "sha256": "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
              "mandatory": true,
              "notes": [
                "Added 4K HDR export.",
                "Fixed audio beat alignment."
              ],
              "releasePageUrl": "https://github.com/MEYYYNASH/AurisCut/releases/tag/v1.2.0"
            }
        """.trimIndent()
        val manifest = com.example.update.UpdateManager.parseVersionJson(raw)
        assertEquals("1.2.0", manifest?.versionName)
        assertEquals(5L, manifest?.versionCode)
        assertEquals("2026-12-01", manifest?.releaseDate)
        assertEquals(1796160000000L, manifest?.releaseTimestampMs)
        assertTrue(manifest?.mandatory == true)
        assertEquals(2, manifest?.notes?.size)
    }

    @Test
    fun `UpdateManager compares versionCode and same-version releaseTimestampMs`() {
        val installed = com.example.update.InstalledBuildInfo(
            versionName = "1.0.0",
            versionCode = 2L,
            releaseDate = "2026-11-27",
            releaseTimestampMs = 1795814400000L
        )
        val sameBuild = com.example.update.ReleaseManifest(
            versionName = "1.0.0",
            versionCode = 2L,
            releaseDate = "2026-11-27",
            releaseTimestampMs = 1795814400000L,
            apkUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.0/AurisCut-v1.0.0.apk"
        )
        val rebuild = sameBuild.copy(releaseTimestampMs = 1795814900000L)
        val newerCode = sameBuild.copy(versionName = "1.0.1", versionCode = 3L)
        val olderCode = sameBuild.copy(versionName = "0.9.9", versionCode = 1L)

        assertEquals(
            com.example.update.OtaComparisonVerdict.UP_TO_DATE,
            com.example.update.UpdateManager.compareManifest(installed, sameBuild)
        )
        assertEquals(
            com.example.update.OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD,
            com.example.update.UpdateManager.compareManifest(installed, rebuild)
        )
        assertEquals(
            com.example.update.OtaComparisonVerdict.UPDATE_AVAILABLE,
            com.example.update.UpdateManager.compareManifest(installed, newerCode)
        )
        assertEquals(
            com.example.update.OtaComparisonVerdict.NEWER_INSTALLED,
            com.example.update.UpdateManager.compareManifest(installed, olderCode)
        )
    }

    @Test
    fun `UpdateManager computes SHA-256 and formats speed strings`() {
        val temp = java.io.File.createTempFile("auriscut_sha_test", ".bin")
        try {
            temp.writeBytes("AurisCut-OTA-Test".toByteArray())
            val digest = com.example.update.UpdateManager.computeSha256(temp)
            assertEquals(64, digest.length)
            assertEquals("512 KB/s", com.example.update.UpdateManager.formatSpeed(512L * 1024L))
            assertEquals("2.0 MB/s", com.example.update.UpdateManager.formatSpeed(2L * 1024L * 1024L))
        } finally {
            temp.delete()
        }
    }

    @Test
    fun `UpdateManager validates trusted GitHub release URLs`() {
        assertTrue(
            com.example.update.UpdateManager.isTrustedReleaseUrl(
                "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.1/AurisCut-v1.0.1.apk",
                "MEYYYNASH",
                "AurisCut"
            )
        )
        assertFalse(
            com.example.update.UpdateManager.isTrustedReleaseUrl(
                "https://evil.example.com/AurisCut-v1.0.1.apk",
                "MEYYYNASH",
                "AurisCut"
            )
        )
    }

    @Test
    fun `ReadyToInstall supports signing certificate mismatch recovery state`() {
        val manifest = com.example.update.ReleaseManifest(
            versionName = "1.0.1",
            versionCode = 2L,
            releaseDate = "2026-11-27",
            releaseTimestampMs = 1795814400000L,
            apkUrl = "https://github.com/MEYYYNASH/AurisCut/releases/download/v1.0.1/AurisCut-v1.0.1.apk"
        )
        val dummyApk = java.io.File.createTempFile("auriscut_ready_test", ".apk")
        try {
            val state = com.example.update.OtaUpdateState.ReadyToInstall(
                manifest = manifest,
                apkFile = dummyApk,
                hasSigningCertMismatch = true,
                exportedPathMessage = "Saved to Downloads/AurisCut-v1.0.1.apk"
            )
            assertTrue(state.hasSigningCertMismatch)
            assertEquals("Saved to Downloads/AurisCut-v1.0.1.apk", state.exportedPathMessage)
        } finally {
            dummyApk.delete()
        }
    }

    @Test
    fun `AurisSplashConfig holds native splash only until ready or failsafe timeout`() {
        assertEquals(220L, com.example.ui.screens.AurisSplashConfig.EXIT_ANIMATION_DURATION_MS)
        assertEquals(1500L, com.example.ui.screens.AurisSplashConfig.STARTUP_FAILSAFE_TIMEOUT_MS)
        assertTrue(com.example.ui.screens.AurisSplashConfig.shouldKeepSplashOnScreen(isInitialDataReady = false, elapsedSinceLaunchMs = 80L))
        assertFalse(com.example.ui.screens.AurisSplashConfig.shouldKeepSplashOnScreen(isInitialDataReady = true, elapsedSinceLaunchMs = 80L))
        assertFalse(com.example.ui.screens.AurisSplashConfig.shouldKeepSplashOnScreen(isInitialDataReady = false, elapsedSinceLaunchMs = 1500L))
    }

    @Test
    fun `TrackViewMode filters track types accurately and maps headers back to ALL`() {
        assertTrue(com.example.model.TrackViewMode.ALL.matchesTrack(com.example.model.TrackType.VIDEO))
        assertTrue(com.example.model.TrackViewMode.ALL.matchesTrack(com.example.model.TrackType.AUDIO))
        assertTrue(com.example.model.TrackViewMode.VIDEO.matchesTrack(com.example.model.TrackType.VIDEO))
        assertFalse(com.example.model.TrackViewMode.VIDEO.matchesTrack(com.example.model.TrackType.AUDIO))
        assertTrue(com.example.model.TrackViewMode.AUDIO.matchesTrack(com.example.model.TrackType.AUDIO))
        assertTrue(com.example.model.TrackViewMode.TEXT.matchesTrack(com.example.model.TrackType.TEXT))
        assertTrue(com.example.model.TrackViewMode.SUBS.matchesTrack(com.example.model.TrackType.SUBTITLE))
        assertEquals(
            com.example.model.TrackViewMode.AUDIO,
            com.example.model.TrackViewMode.fromTrackType(com.example.model.TrackType.AUDIO)
        )
    }

    @Test
    fun `PreferencesRepository parses and clamps track order and heights safely`() {
        val parsedOrder = com.example.data.PreferencesRepository.parseTrackOrderCsv("AUDIO,TEXT,INVALID,VIDEO")
        assertEquals(com.example.model.TrackType.AUDIO, parsedOrder[0])
        assertEquals(com.example.model.TrackType.TEXT, parsedOrder[1])
        assertEquals(com.example.model.TrackType.VIDEO, parsedOrder[2])
        assertEquals(com.example.model.TrackType.entries.size, parsedOrder.size)

        val parsedHeights = com.example.data.PreferencesRepository.parseTrackHeightsJson(
            """{"AUDIO": 110.0, "VIDEO": 12.0, "TEXT": 300.0}"""
        )
        assertEquals(110f, parsedHeights[com.example.model.TrackType.AUDIO] ?: 0f, 0.01f)
        assertEquals(
            com.example.model.TimelineTrackDefaults.TRACK_MIN_HEIGHT_DP,
            parsedHeights[com.example.model.TrackType.VIDEO] ?: 0f,
            0.01f
        )
        assertEquals(
            com.example.model.TimelineTrackDefaults.TRACK_MAX_HEIGHT_DP,
            parsedHeights[com.example.model.TrackType.TEXT] ?: 0f,
            0.01f
        )
    }

    @Test
    fun `AurisCutViewModel track switching, reorder, and lock controls preserve timeline clips`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.AurisCutViewModel(app)

        // Default initial state should have zero hardcoded demo clips
        assertTrue(vm.editorState.value.clips.isEmpty())

        // Add a text clip to the timeline
        vm.addTextClip("Hello Studio")
        val initialClipCount = vm.editorState.value.clips.size
        assertEquals(1, initialClipCount)
        val clipId = vm.editorState.value.clips.first().id

        // Click TEXT track header focuses TEXT view, clicking again returns to ALL without changing clips
        vm.onTrackHeaderClicked(com.example.model.TrackType.TEXT)
        assertEquals(com.example.model.TrackViewMode.TEXT, vm.editorState.value.trackViewMode)
        assertEquals(initialClipCount, vm.editorState.value.clips.size)

        vm.onTrackHeaderClicked(com.example.model.TrackType.TEXT)
        assertEquals(com.example.model.TrackViewMode.ALL, vm.editorState.value.trackViewMode)

        // Locking TEXT track prevents moving or deleting clips on TEXT track
        vm.toggleTrackLock(com.example.model.TrackType.TEXT)
        assertTrue(vm.editorState.value.isTrackLocked(com.example.model.TrackType.TEXT))
        vm.moveClipPosition(clipId, 4000L, commitHistory = true)
        assertEquals(0L, vm.editorState.value.clips.first().startTimeMs)

        // Unlocking TEXT track allows repositioning
        vm.toggleTrackLock(com.example.model.TrackType.TEXT)
        vm.moveClipPosition(clipId, 4000L, commitHistory = true)
        assertEquals(4000L, vm.editorState.value.clips.first().startTimeMs)

        // Reordering track lines moves AUDIO before VIDEO
        val beforeFirst = vm.editorState.value.trackOrder[0]
        val beforeSecond = vm.editorState.value.trackOrder[1]
        vm.reorderTrackLines(1, 0, persist = false)
        assertEquals(beforeSecond, vm.editorState.value.trackOrder[0])
        assertEquals(beforeFirst, vm.editorState.value.trackOrder[1])
    }

    @Test
    fun `AurisCutCatalog defines all 18 functional studio categories without dead-end entries`() {
        val categories = com.example.model.AurisCutCatalog.referenceCategories
        assertEquals(18, categories.size)
        categories.forEach { group ->
            assertTrue("Category ${group.categoryName} has no tools", group.tools.isNotEmpty())
            group.tools.forEach { tool ->
                val validTarget = tool.opensMediaPicker ||
                    tool.opensAudioPicker ||
                    tool.targetSheet != com.example.model.EditorBottomSheetType.NONE
                assertTrue("Tool ${tool.name} must have a valid launcher", validTarget)
            }
        }
    }

    @Test
    fun `AurisCutViewModel supports clip markers, grouping, detach audio, canvas shapes, and audio-only export sizing`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.AurisCutViewModel(app)

        vm.addTextClip("Title One")
        vm.addTextClip("Title Two")
        assertEquals(2, vm.editorState.value.clips.size)

        val clipA = vm.editorState.value.clips[0]
        val clipB = vm.editorState.value.clips[1]
        vm.toggleClipMultiSelect(clipA.id)
        vm.toggleClipMultiSelect(clipB.id)
        vm.groupSelectedClips()
        assertTrue(vm.editorState.value.clips.all { !it.groupId.isNullOrBlank() })

        vm.selectClip(clipA.id)
        vm.ungroupSelectedClips()
        assertTrue(vm.editorState.value.clips.all { it.groupId == null })

        vm.addClipMarkerAtPlayhead("Beat Drop")
        assertEquals(1, vm.editorState.value.clipMarkers.size)

        vm.detachAudioFromSelectedVideo()
        assertTrue(vm.editorState.value.clips.any { it.trackType == com.example.model.TrackType.AUDIO && it.title.startsWith("Detached Audio") })

        vm.addQuickShapeStroke("Arrow")
        vm.addQuickShapeStroke("Star")
        assertEquals(2, vm.editorState.value.drawingStrokes.size)
        vm.undoLastDrawingStroke()
        assertEquals(1, vm.editorState.value.drawingStrokes.size)
        vm.clearDrawingStrokes()
        assertTrue(vm.editorState.value.drawingStrokes.isEmpty())

        vm.applyAutoColorAdjust()
        assertTrue(vm.editorState.value.colorAdjust.clarity > 0f)

        val videoEstimate = vm.estimateExportFileSizeMb()
        vm.updateExportSettings { it.copy(selectedFormat = "Audio Only (M4A)") }
        val audioEstimate = vm.estimateExportFileSizeMb()
        assertTrue(audioEstimate < videoEstimate)
    }

    @Test
    fun `UpdateManager signing certificate check allows safe true when archive is unreadable mock file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = com.example.update.UpdateManager(context)
        val fakeApk = java.io.File.createTempFile("auriscut_fake_apk", ".apk")
        try {
            fakeApk.writeText("not-a-zip")
            assertTrue(manager.hasMatchingSigningCertificate(fakeApk))
        } finally {
            fakeApk.delete()
        }
    }

    @Test
    fun `StudioToolCatalog200 registers exactly 200 unique tools and every single one executes cleanly`() {
        val allTools = com.example.model.StudioToolCatalog200.allTools
        assertEquals(200, allTools.size)
        assertEquals(200, com.example.model.StudioToolCatalog200.byId.size)

        val sumByCategory = com.example.model.StudioToolCategory.entries.sumOf { cat ->
            com.example.model.StudioToolCatalog200.toolsForCategory(cat).size
        }
        assertEquals(200, sumByCategory)

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.viewmodel.AurisCutViewModel(app)
        vm.addTextClip(text = "Base Title", isSubtitle = false)
        vm.addTextClip(text = "Base Subtitle", isSubtitle = true)

        allTools.forEach { tool ->
            // Ensure there is always a selected clip available even after delete tools run
            if (vm.editorState.value.clips.isEmpty()) {
                vm.addTextClip(text = "Re-seeded clip", isSubtitle = false)
            }
            if (vm.editorState.value.selectedClipId == null) {
                vm.selectClip(vm.editorState.value.clips.firstOrNull()?.id)
            }
            val executed = vm.executeStudioTool(tool)
            assertTrue("Tool ${tool.id} failed to execute", executed)
        }

        // Verify concrete engine mutations across representative categories
        assertTrue(vm.executeStudioTool("vid_ratio_16_9"))
        assertEquals("16:9", vm.editorState.value.canvasConfig.aspectRatio)

        assertTrue(vm.executeStudioTool("clr_filter_cinematic"))
        assertEquals("Cinematic", vm.editorState.value.activeFilterPreset)

        assertTrue(vm.executeStudioTool("fx_digital_glitch"))
        assertTrue(vm.editorState.value.clips.any { it.trackType == com.example.model.TrackType.EFFECT && it.title.startsWith("Digital Glitch") })

        assertTrue(vm.executeStudioTool("vid_speed_050"))
        assertEquals(0.5f, vm.editorState.value.selectedClip?.speed ?: 0f, 0.01f)

        assertTrue(vm.executeStudioTool("aud_eq_bass"))
        assertEquals("Bass Boost", vm.editorState.value.selectedClip?.eqPreset)

        assertTrue(vm.executeStudioTool("trn_3d_cube"))
        assertEquals("3D Cube", vm.editorState.value.selectedClip?.transitionAfter)

        assertTrue(vm.executeStudioTool("kf_add_scale"))
        assertTrue(vm.editorState.value.selectedClip?.keyframes?.any { it.property == "Scale" } == true)

        assertTrue(vm.executeStudioTool("ovl_shape_star"))
        assertTrue(vm.editorState.value.drawingStrokes.isNotEmpty())
    }
}
