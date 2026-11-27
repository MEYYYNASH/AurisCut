package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.update.GitHubUpdateService
import com.example.update.ReleaseMetadata
import com.example.update.VersionComparator
import com.example.update.VersionComparisonOutcome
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
            apkDownloadUrl = "https://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_600_000L,
            releasePageUrl = "https://github.com/auriscut-studio/auriscut-android/releases"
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
            apkDownloadUrl = "https://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.1/AurisCut.apk",
            apkFileSizeBytes = 19_800_000L,
            releasePageUrl = "https://github.com/auriscut-studio/auriscut-android/releases"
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
            apkDownloadUrl = "https://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_800_000L,
            releasePageUrl = "https://github.com/auriscut-studio/auriscut-android/releases"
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
            apkDownloadUrl = "https://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.0/AurisCut.apk",
            apkFileSizeBytes = 19_600_000L,
            releasePageUrl = "https://github.com/auriscut-studio/auriscut-android/releases"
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
                "https://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.1/AurisCut.apk",
                "auriscut-studio",
                "auriscut-android"
            )
        )
        assertFalse(
            service.isTrustedGitHubAssetUrl(
                "http://github.com/auriscut-studio/auriscut-android/releases/download/v1.0.1/AurisCut.apk",
                "auriscut-studio",
                "auriscut-android"
            )
        )
        assertFalse(
            service.isTrustedGitHubAssetUrl(
                "https://malicious-mirror.example.com/AurisCut.apk",
                "auriscut-studio",
                "auriscut-android"
            )
        )
    }
}
