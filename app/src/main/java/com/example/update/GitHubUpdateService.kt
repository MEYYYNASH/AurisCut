package com.example.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

data class ReleaseMetadata(
    val versionName: String,
    val versionCode: Long,
    val releaseTitle: String,
    val releaseNotes: String,
    val publishedAt: String,
    val apkDownloadUrl: String,
    val apkFileSizeBytes: Long,
    val releasePageUrl: String,
    val minimumSupportedVersionCode: Long = 1L,
    val isDraft: Boolean = false,
    val isPrerelease: Boolean = false
)

enum class VersionComparisonOutcome {
    UP_TO_DATE,              // Scenario A: installedCode == latestCode
    UPDATE_AVAILABLE_VERSION,// Scenario B: installedCode < latestCode && versionName changed
    UPDATE_AVAILABLE_REBUILD,// Scenario C: installedCode < latestCode && versionName same
    NEWER_INSTALLED,         // Scenario D: installedCode > latestCode (no downgrade)
    UNPUBLISHED_OR_DRAFT,    // Draft or unsupported release
    INCOMPATIBLE_MIN_SDK     // Installed versionCode < minimumSupportedVersionCode check or invalid
}

data class VersionComparisonResult(
    val outcome: VersionComparisonOutcome,
    val installedVersionName: String,
    val installedVersionCode: Long,
    val latestRelease: ReleaseMetadata,
    val statusHeadline: String,
    val canUpdateNow: Boolean
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val comparison: VersionComparisonResult) : UpdateUiState
    data class NewerVersionInstalled(val comparison: VersionComparisonResult) : UpdateUiState
    data class UpdateAvailable(val comparison: VersionComparisonResult) : UpdateUiState
    data class Downloading(
        val release: ReleaseMetadata,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val speedBytesPerSec: Long
    ) : UpdateUiState
    data class DownloadPausedOrInterrupted(
        val release: ReleaseMetadata,
        val reason: String,
        val partialBytes: Long
    ) : UpdateUiState
    data class DownloadCompleted(
        val release: ReleaseMetadata,
        val apkFile: File
    ) : UpdateUiState
    data class PreparingInstallation(
        val release: ReleaseMetadata
    ) : UpdateUiState
    data class PermissionRequiredForInstall(
        val release: ReleaseMetadata,
        val apkFile: File
    ) : UpdateUiState
    data class InstallationLaunched(
        val release: ReleaseMetadata,
        val apkFile: File
    ) : UpdateUiState
    data class InstallationCancelled(
        val release: ReleaseMetadata
    ) : UpdateUiState
    data class NetworkUnavailable(
        val message: String = "Network connection unavailable. Please check your internet and retry."
    ) : UpdateUiState
    data class UpdateFailed(
        val errorTitle: String,
        val errorMessage: String
    ) : UpdateUiState
}

object VersionComparator {
    /**
     * Strictly compares installed versionCode with latest published release versionCode.
     * Covers Scenarios A, B, C, and D from requirements.
     */
    fun compare(
        installedVersionName: String,
        installedVersionCode: Long,
        release: ReleaseMetadata
    ): VersionComparisonResult {
        if (release.isDraft || release.apkDownloadUrl.isBlank() || release.versionCode <= 0L) {
            return VersionComparisonResult(
                outcome = VersionComparisonOutcome.UNPUBLISHED_OR_DRAFT,
                installedVersionName = installedVersionName,
                installedVersionCode = installedVersionCode,
                latestRelease = release,
                statusHeadline = "You're up to date.",
                canUpdateNow = false
            )
        }

        return when {
            installedVersionCode == release.versionCode -> {
                // Scenario A: Installed versionCode equals latest release versionCode
                VersionComparisonResult(
                    outcome = VersionComparisonOutcome.UP_TO_DATE,
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestRelease = release,
                    statusHeadline = "You're up to date.",
                    canUpdateNow = false
                )
            }
            installedVersionCode > release.versionCode -> {
                // Scenario D: Installed versionCode is greater than latest release versionCode
                VersionComparisonResult(
                    outcome = VersionComparisonOutcome.NEWER_INSTALLED,
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    latestRelease = release,
                    statusHeadline = "You're using a newer version.",
                    canUpdateNow = false
                )
            }
            else -> {
                // installedVersionCode < release.versionCode
                val sameVisibleName = installedVersionName.trim() == release.versionName.trim()
                if (sameVisibleName) {
                    // Scenario C: Same visible versionName but higher versionCode
                    VersionComparisonResult(
                        outcome = VersionComparisonOutcome.UPDATE_AVAILABLE_REBUILD,
                        installedVersionName = installedVersionName,
                        installedVersionCode = installedVersionCode,
                        latestRelease = release,
                        statusHeadline = "Update available — New build available.",
                        canUpdateNow = true
                    )
                } else {
                    // Scenario B: Newer versionName and higher versionCode
                    VersionComparisonResult(
                        outcome = VersionComparisonOutcome.UPDATE_AVAILABLE_VERSION,
                        installedVersionName = installedVersionName,
                        installedVersionCode = installedVersionCode,
                        latestRelease = release,
                        statusHeadline = "Update available — Version ${release.versionName}",
                        canUpdateNow = true
                    )
                }
            }
        }
    }
}

class GitHubUpdateService(private val context: Context) {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _uiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    @Volatile
    private var activeDownloadJob: Job? = null

    fun setActiveDownloadJob(job: Job?) {
        activeDownloadJob = job
    }

    fun cancelDownload(release: ReleaseMetadata? = null) {
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        val current = _uiState.value
        if (current is UpdateUiState.Downloading) {
            _uiState.value = UpdateUiState.DownloadPausedOrInterrupted(
                release = current.release,
                reason = "Download cancelled by user.",
                partialBytes = current.downloadedBytes
            )
        } else if (release != null) {
            _uiState.value = UpdateUiState.DownloadPausedOrInterrupted(
                release = release,
                reason = "Download cancelled.",
                partialBytes = 0L
            )
        }
    }

    fun resetState() {
        _uiState.value = UpdateUiState.Idle
    }

    fun getInstalledVersionInfo(): Pair<String, Long> {
        return try {
            val pm = context.packageManager
            val pkgInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            val versionName = pkgInfo.versionName ?: "1.0.0"
            val versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo)
            versionName to versionCode
        } catch (e: Exception) {
            "1.0.0" to 1L
        }
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Connects to https://api.github.com/repos/OWNER/REPO/releases/latest
     * Parses update.json asset if attached (Preferred approach from specification),
     * or inspects release metadata + APK asset directly.
     */
    suspend fun checkForUpdates(
        owner: String,
        repo: String,
        simulatedOverride: ReleaseMetadata? = null
    ): VersionComparisonResult? = withContext(Dispatchers.IO) {
        _uiState.value = UpdateUiState.Checking
        val (installedName, installedCode) = getInstalledVersionInfo()

        if (simulatedOverride != null) {
            val result = VersionComparator.compare(installedName, installedCode, simulatedOverride)
            applyComparisonToUiState(result)
            return@withContext result
        }

        if (!isNetworkAvailable()) {
            _uiState.value = UpdateUiState.NetworkUnavailable()
            return@withContext null
        }

        val cleanOwner = owner.trim()
        val cleanRepo = repo.trim()
        if (cleanOwner.isEmpty() || cleanRepo.isEmpty()) {
            _uiState.value = UpdateUiState.UpdateFailed(
                errorTitle = "Invalid Repository Configuration",
                errorMessage = "Please configure a valid GitHub Owner and Repository name in Settings > About AurisCut."
            )
            return@withContext null
        }

        val apiUrl = "https://api.github.com/repos/$cleanOwner/$cleanRepo/releases/latest"
        try {
            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "AurisCut-Android-Updater")
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                val code = response.code
                response.close()
                if (code == 404) {
                    _uiState.value = UpdateUiState.UpdateFailed(
                        errorTitle = "Unable to check for updates",
                        errorMessage = "No published GitHub Release found at $cleanOwner/$cleanRepo (HTTP 404). Ensure the repository is public and has a published release, or test scenarios with the Version Comparison Verification Bench below."
                    )
                } else {
                    _uiState.value = UpdateUiState.UpdateFailed(
                        errorTitle = "GitHub API Error (HTTP $code)",
                        errorMessage = "Unable to check for updates from GitHub Releases API."
                    )
                }
                return@withContext null
            }

            val bodyString = response.body?.string().orEmpty()
            response.close()
            val releaseJson = JSONObject(bodyString)

            val isDraft = releaseJson.optBoolean("draft", false)
            val isPrerelease = releaseJson.optBoolean("prerelease", false)
            val tagName = releaseJson.optString("tag_name", "").removePrefix("v").removePrefix("V")
            val releaseName = releaseJson.optString("name", "AurisCut $tagName")
            val releaseNotes = releaseJson.optString("body", "Bug fixes and performance improvements.")
            val publishedAt = releaseJson.optString("published_at", "Recently")
            val htmlUrl = releaseJson.optString("html_url", "https://github.com/$cleanOwner/$cleanRepo/releases")

            // Parse assets to locate actual .apk asset (never source zip/tarball) and optional update.json
            val assetsArray = releaseJson.optJSONArray("assets")
            var apkDownloadUrl = ""
            var apkSize = 0L
            var updateJsonUrl = ""

            if (assetsArray != null) {
                for (i in 0 until assetsArray.length()) {
                    val asset = assetsArray.getJSONObject(i)
                    val assetName = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "")
                    val size = asset.optLong("size", 0L)

                    if (assetName.equals("update.json", ignoreCase = true)) {
                        updateJsonUrl = downloadUrl
                    } else if (assetName.endsWith(".apk", ignoreCase = true)) {
                        // Select actual APK asset from the release
                        if (apkDownloadUrl.isEmpty() || assetName.contains("auriscut", ignoreCase = true)) {
                            apkDownloadUrl = downloadUrl
                            apkSize = size
                        }
                    }
                }
            }

            // Preferred approach: check release-attached update.json first, then repo-root update.json
            var parsedVersionName = tagName.ifEmpty { "1.0.0" }
            var parsedVersionCode = parseVersionCodeFallback(tagName, releaseNotes)
            var parsedReleaseNotes = releaseNotes
            var minSupportedCode = 1L

            val candidateMetadataUrls = buildList {
                if (updateJsonUrl.isNotBlank() && isTrustedGitHubAssetUrl(updateJsonUrl, cleanOwner, cleanRepo)) {
                    add(updateJsonUrl)
                }
                add("https://raw.githubusercontent.com/$cleanOwner/$cleanRepo/main/update.json")
            }

            for (metaUrl in candidateMetadataUrls) {
                if (!isTrustedGitHubAssetUrl(metaUrl, cleanOwner, cleanRepo)) continue
                try {
                    val metaReq = Request.Builder()
                        .url(metaUrl)
                        .header("User-Agent", "AurisCut-Android-Updater")
                        .build()
                    var loaded = false
                    okHttpClient.newCall(metaReq).execute().use { metaResp ->
                        if (metaResp.isSuccessful) {
                            val metaBody = metaResp.body?.string().orEmpty()
                            val metaObj = JSONObject(metaBody)
                            parsedVersionName = metaObj.optString("versionName", parsedVersionName)
                            parsedVersionCode = metaObj.optLong("versionCode", parsedVersionCode)
                            val customApkUrl = metaObj.optString("apkUrl", "")
                            if (customApkUrl.endsWith(".apk", ignoreCase = true) &&
                                isTrustedGitHubAssetUrl(customApkUrl, cleanOwner, cleanRepo)
                            ) {
                                apkDownloadUrl = customApkUrl
                            }
                            parsedReleaseNotes = metaObj.optString("releaseNotes", parsedReleaseNotes)
                            minSupportedCode = metaObj.optLong("minimumSupportedVersionCode", 1L)
                            loaded = true
                        }
                    }
                    if (loaded) break
                } catch (_: Exception) {
                    // Try next metadata source or continue with release asset metadata
                }
            }

            if (apkDownloadUrl.isBlank()) {
                _uiState.value = UpdateUiState.UpdateFailed(
                    errorTitle = "No APK Asset in Release",
                    errorMessage = "Release $parsedVersionName does not contain an attached .apk binary asset. Source code ZIP archives are ignored for security."
                )
                return@withContext null
            }

            val metadata = ReleaseMetadata(
                versionName = parsedVersionName,
                versionCode = parsedVersionCode,
                releaseTitle = releaseName,
                releaseNotes = parsedReleaseNotes,
                publishedAt = publishedAt,
                apkDownloadUrl = apkDownloadUrl,
                apkFileSizeBytes = apkSize,
                releasePageUrl = htmlUrl,
                minimumSupportedVersionCode = minSupportedCode,
                isDraft = isDraft,
                isPrerelease = isPrerelease
            )

            val result = VersionComparator.compare(installedName, installedCode, metadata)
            applyComparisonToUiState(result)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.value = UpdateUiState.UpdateFailed(
                errorTitle = "Unable to check for updates",
                errorMessage = e.localizedMessage ?: "Connection failed while querying GitHub Releases."
            )
            null
        }
    }

    private fun applyComparisonToUiState(result: VersionComparisonResult) {
        when (result.outcome) {
            VersionComparisonOutcome.UP_TO_DATE,
            VersionComparisonOutcome.UNPUBLISHED_OR_DRAFT -> {
                _uiState.value = UpdateUiState.UpToDate(result)
            }
            VersionComparisonOutcome.NEWER_INSTALLED -> {
                _uiState.value = UpdateUiState.NewerVersionInstalled(result)
            }
            VersionComparisonOutcome.UPDATE_AVAILABLE_VERSION,
            VersionComparisonOutcome.UPDATE_AVAILABLE_REBUILD -> {
                _uiState.value = UpdateUiState.UpdateAvailable(result)
            }
            VersionComparisonOutcome.INCOMPATIBLE_MIN_SDK -> {
                _uiState.value = UpdateUiState.UpdateFailed(
                    errorTitle = "Incompatible Release",
                    errorMessage = "This update requires a newer base installation."
                )
            }
        }
    }

    private fun parseVersionCodeFallback(tagName: String, releaseNotes: String): Long {
        // Look for explicit versionCode: N in release notes or tag suffix +N
        val regex = Regex("""versionCode\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE)
        val match = regex.find(releaseNotes)
        if (match != null) {
            return match.groupValues[1].toLongOrNull() ?: 1L
        }
        val plusMatch = Regex("""\+(\d+)$""").find(tagName)
        if (plusMatch != null) {
            return plusMatch.groupValues[1].toLongOrNull() ?: 1L
        }
        return 1L
    }

    /**
     * Security check: Only accept HTTPS APK files from trusted GitHub release domains.
     */
    fun isTrustedGitHubAssetUrl(url: String, owner: String, repo: String): Boolean {
        val uri = try {
            Uri.parse(url)
        } catch (_: Exception) {
            return false
        }
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        val isGitHubHost = host == "github.com" ||
            host == "api.github.com" ||
            host.endsWith(".githubusercontent.com")
        if (!isGitHubHost) return false
        val path = uri.path?.lowercase() ?: return false
        if (host == "github.com") {
            val expectedPrefix = "/${owner.lowercase()}/${repo.lowercase()}/releases/download/"
            if (!path.startsWith(expectedPrefix)) return false
        }
        return true
    }

    /**
     * Downloads the APK directly inside AurisCut with real progress, MB/total MB, speed,
     * cancellation handling, and post-download APK package/signature/versionCode verification.
     */
    suspend fun downloadAndVerifyApk(
        owner: String,
        repo: String,
        release: ReleaseMetadata
    ) = withContext(Dispatchers.IO) {
        if (_uiState.value is UpdateUiState.Downloading) {
            // Avoid downloading multiple copies simultaneously
            return@withContext
        }

        if (!isNetworkAvailable()) {
            _uiState.value = UpdateUiState.NetworkUnavailable()
            return@withContext
        }

        if (!isTrustedGitHubAssetUrl(release.apkDownloadUrl, owner, repo) ||
            !release.apkDownloadUrl.endsWith(".apk", ignoreCase = true)
        ) {
            _uiState.value = UpdateUiState.UpdateFailed(
                errorTitle = "Untrusted Download URL",
                errorMessage = "Security check failed: APK URL must be an HTTPS asset hosted on the configured GitHub repository release."
            )
            return@withContext
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val tempFile = File(updatesDir, "AurisCut_${release.versionCode}.apk.part")
        val targetApkFile = File(updatesDir, "AurisCut_${release.versionName}_${release.versionCode}.apk")

        try {
            _uiState.value = UpdateUiState.Downloading(
                release = release,
                downloadedBytes = 0L,
                totalBytes = release.apkFileSizeBytes,
                progressPercent = 0,
                speedBytesPerSec = 0L
            )

            val request = Request.Builder()
                .url(release.apkDownloadUrl)
                .header("User-Agent", "AurisCut-Android-Updater")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    _uiState.value = UpdateUiState.UpdateFailed(
                        errorTitle = "Download Failed (HTTP ${response.code})",
                        errorMessage = "Could not download the APK asset from GitHub Releases."
                    )
                    return@withContext
                }

                val body = response.body ?: run {
                    _uiState.value = UpdateUiState.UpdateFailed(
                        errorTitle = "Empty APK Response",
                        errorMessage = "GitHub returned an empty response stream."
                    )
                    return@withContext
                }

                val totalBytes = if (body.contentLength() > 0) body.contentLength() else release.apkFileSizeBytes
                var downloadedBytes = 0L
                val startTimeMs = System.currentTimeMillis()
                var lastUiUpdateMs = startTimeMs

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            val now = System.currentTimeMillis()
                            if (now - lastUiUpdateMs >= 100L || downloadedBytes == totalBytes) {
                                val elapsedSec = ((now - startTimeMs) / 1000.0).coerceAtLeast(0.1)
                                val speed = (downloadedBytes / elapsedSec).toLong()
                                val percent = if (totalBytes > 0) {
                                    ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                } else {
                                    0
                                }
                                _uiState.value = UpdateUiState.Downloading(
                                    release = release,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes,
                                    progressPercent = percent,
                                    speedBytesPerSec = speed
                                )
                                lastUiUpdateMs = now
                            }
                        }
                        output.flush()
                    }
                }

                // Verify that the downloaded file is complete before proceeding
                if (totalBytes > 0 && downloadedBytes != totalBytes) {
                    tempFile.delete()
                    _uiState.value = UpdateUiState.DownloadPausedOrInterrupted(
                        release = release,
                        reason = "Incomplete download ($downloadedBytes of $totalBytes bytes received).",
                        partialBytes = downloadedBytes
                    )
                    return@withContext
                }
            }

            if (targetApkFile.exists()) targetApkFile.delete()
            if (!tempFile.renameTo(targetApkFile)) {
                tempFile.copyTo(targetApkFile, overwrite = true)
                tempFile.delete()
            }

            _uiState.value = UpdateUiState.DownloadCompleted(release, targetApkFile)
            _uiState.value = UpdateUiState.PreparingInstallation(release)

            // Verify downloaded APK metadata (package name, signature compatibility, versionCode > installed)
            val verificationError = verifyDownloadedApkFile(targetApkFile)
            if (verificationError != null) {
                targetApkFile.delete()
                _uiState.value = UpdateUiState.UpdateFailed(
                    errorTitle = "APK Security Verification Failed",
                    errorMessage = verificationError
                )
                return@withContext
            }

            // Launch installation or prompt for unknown apps permission
            initiateAndroidPackageInstaller(release, targetApkFile)
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            _uiState.value = UpdateUiState.DownloadPausedOrInterrupted(
                release = release,
                reason = e.localizedMessage ?: "Network interruption during APK download.",
                partialBytes = if (tempFile.exists()) tempFile.length() else 0L
            )
        }
    }

    /**
     * Inspects the downloaded APK archive using PackageManager.getPackageArchiveInfo:
     * 1. Confirms the APK is a valid Android archive
     * 2. Confirms the APK belongs to AurisCut (matching packageName)
     * 3. Confirms the APK versionCode is strictly newer than the installed versionCode (prevents downgrades)
     * 4. Confirms signing certificate compatibility
     */
    fun verifyDownloadedApkFile(apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() < 64L) {
            return "Downloaded APK file is missing or corrupted."
        }
        return try {
            val pm = context.packageManager
            val archiveInfo: PackageInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
            }

            if (archiveInfo == null) {
                return "Downloaded file is not a valid Android APK archive."
            }

            // 1. Verify package name belongs to AurisCut
            if (archiveInfo.packageName != context.packageName) {
                return "Package mismatch: APK belongs to '${archiveInfo.packageName}', expected '${context.packageName}'."
            }

            // 2. Verify APK versionCode is newer than installed versionCode (no downgrades)
            val (_, installedCode) = getInstalledVersionInfo()
            val apkVersionCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
            if (apkVersionCode <= installedCode) {
                return "Downgrade or duplicate build blocked: APK versionCode ($apkVersionCode) is not newer than installed versionCode ($installedCode)."
            }

            // 3. Verify signing certificate compatibility
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        context.packageName,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                }
                val installedSigners = installedInfo.signingInfo?.apkContentsSigners
                    ?.map { it.toCharsString() }?.toSet().orEmpty()
                val archiveSigners = archiveInfo.signingInfo?.apkContentsSigners
                    ?.map { it.toCharsString() }?.toSet().orEmpty()

                if (installedSigners.isNotEmpty() && archiveSigners.isNotEmpty() &&
                    installedSigners.intersect(archiveSigners).isEmpty()
                ) {
                    return "APK signature mismatch: The downloaded APK is signed with a different certificate than the installed AurisCut app."
                }
            }
            null
        } catch (e: Exception) {
            "Failed to verify APK metadata: ${e.localizedMessage}"
        }
    }

    /**
     * Initiates the official Android Package Installer flow via FileProvider URI.
     * Checks canRequestPackageInstalls() on Android O+ and guides the user to settings if needed.
     */
    fun initiateAndroidPackageInstaller(release: ReleaseMetadata, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canInstall = context.packageManager.canRequestPackageInstalls()
            if (!canInstall) {
                _uiState.value = UpdateUiState.PermissionRequiredForInstall(release, apkFile)
                return
            }
        }

        try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            _uiState.value = UpdateUiState.InstallationLaunched(release, apkFile)
        } catch (e: Exception) {
            _uiState.value = UpdateUiState.UpdateFailed(
                errorTitle = "Installer Launch Failed",
                errorMessage = e.localizedMessage ?: "Unable to launch the Android Package Installer."
            )
        }
    }

    fun openInstallUnknownAppsSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
