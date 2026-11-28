package com.example.update

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

data class ReleaseManifest(
    val versionName: String,
    val versionCode: Long,
    val releaseDate: String,
    val releaseTimestampMs: Long,
    val apkUrl: String,
    val sha256: String = "",
    val mandatory: Boolean = false,
    val notes: List<String> = emptyList(),
    val releasePageUrl: String = "",
    val apkSizeBytes: Long = 0L,
    val isDraft: Boolean = false
)

enum class OtaComparisonVerdict {
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    UPDATE_AVAILABLE_SAME_VERSION_BUILD,
    NEWER_INSTALLED
}

data class InstalledBuildInfo(
    val versionName: String,
    val versionCode: Long,
    val releaseDate: String,
    val releaseTimestampMs: Long
)

sealed interface OtaUpdateState {
    data object Idle : OtaUpdateState

    data class Checking(val silent: Boolean = false) : OtaUpdateState

    data class UpToDate(
        val installed: InstalledBuildInfo,
        val latest: ReleaseManifest? = null,
        val headline: String = "You're up to date."
    ) : OtaUpdateState

    data class NewerInstalled(
        val installed: InstalledBuildInfo,
        val latest: ReleaseManifest,
        val headline: String = "You're using a newer version."
    ) : OtaUpdateState

    data class UpdateAvailable(
        val installed: InstalledBuildInfo,
        val manifest: ReleaseManifest,
        val isSameVersionBuild: Boolean = false,
        val headline: String = if (isSameVersionBuild) {
            "Update available — New build available."
        } else {
            "Update available — Version ${manifest.versionName}"
        },
        val partialBytesAvailable: Long = 0L
    ) : OtaUpdateState

    data class ReleaseBuildingCountdown(
        val secondsRemaining: Int,
        val message: String,
        val owner: String,
        val repo: String
    ) : OtaUpdateState

    data class Downloading(
        val manifest: ReleaseManifest,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val speedBytesPerSec: Long,
        val speedLabel: String
    ) : OtaUpdateState

    data class Paused(
        val manifest: ReleaseManifest,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val reason: String
    ) : OtaUpdateState

    data class Verifying(
        val manifest: ReleaseManifest,
        val apkFile: File
    ) : OtaUpdateState

    data class ReadyToInstall(
        val manifest: ReleaseManifest,
        val apkFile: File,
        val hasSigningCertMismatch: Boolean = false,
        val exportedPathMessage: String? = null
    ) : OtaUpdateState

    data class PermissionRequired(
        val manifest: ReleaseManifest,
        val apkFile: File
    ) : OtaUpdateState

    data class Installing(
        val manifest: ReleaseManifest,
        val apkFile: File,
        val exportedPathMessage: String? = null
    ) : OtaUpdateState

    data class Offline(
        val message: String = "You appear to be offline. Connect to the internet and try again."
    ) : OtaUpdateState

    data class Error(
        val title: String,
        val message: String,
        val manifest: ReleaseManifest? = null
    ) : OtaUpdateState
}

internal data class DownloadResumeMeta(
    val apkUrl: String,
    val sha256: String,
    val totalBytes: Long,
    val versionCode: Long,
    val releaseTimestampMs: Long,
    val eTag: String = ""
)

class UpdateManager(
    private val context: Context,
    private val client: OkHttpClient = defaultOkHttpClient()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<OtaUpdateState>(OtaUpdateState.Idle)
    val state: StateFlow<OtaUpdateState> = _state.asStateFlow()

    private val _dialogVisible = MutableStateFlow(false)
    val dialogVisible: StateFlow<Boolean> = _dialogVisible.asStateFlow()

    private var activeDownloadJob: Job? = null
    private var countdownJob: Job? = null

    @Volatile
    private var pauseRequested: Boolean = false

    @Volatile
    private var cancelRequested: Boolean = false

    @Volatile
    private var lastCheckedManifest: ReleaseManifest? = null

    private val updatesDir: File
        get() = File(context.cacheDir, "updates").apply { mkdirs() }

    fun getInstalledBuildInfo(): InstalledBuildInfo {
        return try {
            val pm = context.packageManager
            val pkgInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            InstalledBuildInfo(
                versionName = pkgInfo.versionName ?: BuildConfig.VERSION_NAME,
                versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo),
                releaseDate = BuildConfig.RELEASE_DATE,
                releaseTimestampMs = BuildConfig.RELEASE_TIMESTAMP_MS
            )
        } catch (_: Exception) {
            InstalledBuildInfo(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE.toLong(),
                releaseDate = BuildConfig.RELEASE_DATE,
                releaseTimestampMs = BuildConfig.RELEASE_TIMESTAMP_MS
            )
        }
    }

    fun showDialog() {
        _dialogVisible.value = true
    }

    fun dismissDialog() {
        val current = _state.value
        val mandatory = when (current) {
            is OtaUpdateState.UpdateAvailable -> current.manifest.mandatory
            is OtaUpdateState.Downloading -> current.manifest.mandatory
            is OtaUpdateState.Paused -> current.manifest.mandatory
            is OtaUpdateState.Verifying -> current.manifest.mandatory
            is OtaUpdateState.ReadyToInstall -> current.manifest.mandatory
            is OtaUpdateState.PermissionRequired -> current.manifest.mandatory
            is OtaUpdateState.Installing -> current.manifest.mandatory
            else -> false
        }
        if (!mandatory) {
            _dialogVisible.value = false
        }
    }

    fun resetState() {
        countdownJob?.cancel()
        _state.value = OtaUpdateState.Idle
        _dialogVisible.value = false
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun checkForUpdates(
        owner: String,
        repo: String,
        silent: Boolean = false,
        simulatedOverride: ReleaseManifest? = null
    ): ReleaseManifest? = withContext(Dispatchers.IO) {
        countdownJob?.cancel()
        val installed = getInstalledBuildInfo()
        cleanupObsoleteArtifacts(installed)

        if (simulatedOverride != null) {
            val verdict = compareManifest(installed, simulatedOverride)
            applyVerdict(installed, simulatedOverride, verdict, silent = false)
            return@withContext simulatedOverride
        }

        if (!silent) {
            _state.value = OtaUpdateState.Checking(silent = false)
        } else if (_state.value is OtaUpdateState.Idle) {
            _state.value = OtaUpdateState.Checking(silent = true)
        }

        if (!isNetworkAvailable()) {
            if (silent) {
                _state.value = OtaUpdateState.Idle
            } else {
                _state.value = OtaUpdateState.Offline()
            }
            return@withContext null
        }

        val cleanOwner = owner.trim()
        val cleanRepo = repo.trim()
        if (cleanOwner.isEmpty() || cleanRepo.isEmpty()) {
            if (!silent) {
                _state.value = OtaUpdateState.Error(
                    title = "Repository Not Configured",
                    message = "Enter a valid GitHub owner and repository name in Settings."
                )
            }
            return@withContext null
        }

        try {
            var saw404 = false
            var lastHttpCode = 0
            var manifest: ReleaseManifest? = null

            // 1. Primary: cache-bypassed raw.githubusercontent.com/<owner>/<repo>/main/version.json
            val rawUrl = "https://raw.githubusercontent.com/$cleanOwner/$cleanRepo/main/version.json?ts=${System.currentTimeMillis()}"
            val rawResult = fetchManifestJson(rawUrl)
            if (rawResult.statusCode == 404) saw404 = true
            if (rawResult.statusCode in 500..599) lastHttpCode = rawResult.statusCode
            manifest = rawResult.manifest

            // 2. Authoritative cross-check against release-tag attached version.json & .sha256
            if (manifest != null) {
                manifest = crossCheckWithReleaseTagAssets(cleanOwner, cleanRepo, manifest)
            }

            // 3. Automatic fallback to GitHub Releases API if raw GitHub returned 404/5xx or failed
            if (manifest == null) {
                val apiResult = fetchFromGitHubReleasesApi(cleanOwner, cleanRepo)
                if (apiResult.statusCode == 404) saw404 = true
                if (apiResult.statusCode >= 500) lastHttpCode = apiResult.statusCode
                manifest = apiResult.manifest
            }

            if (manifest == null) {
                if (silent) {
                    _state.value = OtaUpdateState.Idle
                } else if (saw404) {
                    startReleaseBuildingCountdown(
                        owner = cleanOwner,
                        repo = cleanRepo,
                        reason = "Release assets are still building or not yet published (HTTP 404)."
                    )
                } else if (lastHttpCode >= 500) {
                    _state.value = OtaUpdateState.Error(
                        title = "GitHub Server Error ($lastHttpCode)",
                        message = "GitHub returned HTTP $lastHttpCode while checking for updates. Please retry shortly."
                    )
                } else {
                    _state.value = OtaUpdateState.Error(
                        title = "Unable to Check for Updates",
                        message = "Could not retrieve a valid version manifest from $cleanOwner/$cleanRepo."
                    )
                }
                return@withContext null
            }

            lastCheckedManifest = manifest
            val verdict = compareManifest(installed, manifest)
            applyVerdict(installed, manifest, verdict, silent)
            manifest
        } catch (e: CancellationException) {
            throw e
        } catch (_: UnknownHostException) {
            if (silent) _state.value = OtaUpdateState.Idle else _state.value = OtaUpdateState.Offline()
            null
        } catch (_: SocketTimeoutException) {
            if (silent) {
                _state.value = OtaUpdateState.Idle
            } else {
                _state.value = OtaUpdateState.Error(
                    title = "Connection Timed Out",
                    message = "Request to GitHub timed out. Check your connection and try again."
                )
            }
            null
        } catch (e: Exception) {
            if (silent) {
                _state.value = OtaUpdateState.Idle
            } else {
                _state.value = OtaUpdateState.Error(
                    title = "Update Check Failed",
                    message = e.localizedMessage ?: "Unexpected error while checking for updates."
                )
            }
            null
        }
    }

    private fun startReleaseBuildingCountdown(owner: String, repo: String, reason: String) {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            for (sec in 30 downTo 1) {
                ensureActive()
                _state.value = OtaUpdateState.ReleaseBuildingCountdown(
                    secondsRemaining = sec,
                    message = reason,
                    owner = owner,
                    repo = repo
                )
                delay(1000L)
            }
            checkForUpdates(owner, repo, silent = false)
        }
    }

    private fun applyVerdict(
        installed: InstalledBuildInfo,
        manifest: ReleaseManifest,
        verdict: OtaComparisonVerdict,
        silent: Boolean
    ) {
        if (manifest.isDraft) {
            if (!silent) {
                _state.value = OtaUpdateState.UpToDate(installed, manifest, "You're up to date.")
            } else {
                _state.value = OtaUpdateState.Idle
            }
            return
        }
        when (verdict) {
            OtaComparisonVerdict.UP_TO_DATE -> {
                cleanupObsoleteArtifacts(installed, keepManifest = null)
                if (!silent) {
                    _state.value = OtaUpdateState.UpToDate(installed, manifest, "You're up to date.")
                } else {
                    _state.value = OtaUpdateState.Idle
                }
            }
            OtaComparisonVerdict.NEWER_INSTALLED -> {
                if (!silent) {
                    _state.value = OtaUpdateState.NewerInstalled(
                        installed = installed,
                        latest = manifest,
                        headline = "You're using a newer version."
                    )
                } else {
                    _state.value = OtaUpdateState.Idle
                }
            }
            OtaComparisonVerdict.UPDATE_AVAILABLE,
            OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD -> {
                val isSameVersionBuild = verdict == OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD
                val readyApk = apkFileFor(manifest)
                val partFile = partFileFor(manifest)
                val partialBytes = if (partFile.exists()) partFile.length() else 0L

                if (readyApk.exists() && isValidDownloadedApk(readyApk, manifest)) {
                    val certMismatch = !hasMatchingSigningCertificate(readyApk)
                    _state.value = OtaUpdateState.ReadyToInstall(
                        manifest = manifest,
                        apkFile = readyApk,
                        hasSigningCertMismatch = certMismatch
                    )
                } else {
                    _state.value = OtaUpdateState.UpdateAvailable(
                        installed = installed,
                        manifest = manifest,
                        isSameVersionBuild = isSameVersionBuild,
                        partialBytesAvailable = partialBytes
                    )
                }
                if (silent || manifest.mandatory) {
                    _dialogVisible.value = true
                }
            }
        }
    }

    fun startOrResumeDownload(manifest: ReleaseManifest, owner: String, repo: String) {
        if (activeDownloadJob?.isActive == true) return
        if (!isNetworkAvailable()) {
            _state.value = OtaUpdateState.Offline()
            return
        }
        if (!isTrustedReleaseUrl(manifest.apkUrl, owner, repo)) {
            _state.value = OtaUpdateState.Error(
                title = "Untrusted Download Source",
                message = "APK download URL must use HTTPS on GitHub Releases for $owner/$repo.",
                manifest = manifest
            )
            return
        }

        val readyApk = apkFileFor(manifest)
        if (readyApk.exists() && isValidDownloadedApk(readyApk, manifest)) {
            val certMismatch = !hasMatchingSigningCertificate(readyApk)
            if (certMismatch) {
                _dialogVisible.value = true
                _state.value = OtaUpdateState.ReadyToInstall(
                    manifest = manifest,
                    apkFile = readyApk,
                    hasSigningCertMismatch = true
                )
            } else {
                proceedToInstall(manifest, readyApk)
            }
            return
        }

        pauseRequested = false
        cancelRequested = false
        _dialogVisible.value = true

        activeDownloadJob = scope.launch {
            executeResumableDownload(manifest)
        }
    }

    fun pauseDownload() {
        val current = _state.value
        if (current is OtaUpdateState.Downloading) {
            pauseRequested = true
            activeDownloadJob?.cancel()
            activeDownloadJob = null
            _state.value = OtaUpdateState.Paused(
                manifest = current.manifest,
                downloadedBytes = current.downloadedBytes,
                totalBytes = current.totalBytes,
                progressPercent = current.progressPercent,
                reason = "Download paused."
            )
        }
    }

    fun resumeDownload(owner: String, repo: String) {
        val current = _state.value
        val manifest = when (current) {
            is OtaUpdateState.Paused -> current.manifest
            is OtaUpdateState.Error -> current.manifest
            is OtaUpdateState.UpdateAvailable -> current.manifest
            else -> lastCheckedManifest
        } ?: return
        startOrResumeDownload(manifest, owner, repo)
    }

    fun cancelDownload() {
        cancelRequested = true
        pauseRequested = false
        val manifest = when (val current = _state.value) {
            is OtaUpdateState.Downloading -> current.manifest
            is OtaUpdateState.Paused -> current.manifest
            is OtaUpdateState.ReadyToInstall -> current.manifest
            is OtaUpdateState.PermissionRequired -> current.manifest
            else -> lastCheckedManifest
        }
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        if (manifest != null) {
            partFileFor(manifest).delete()
            metaFileFor(manifest).delete()
            apkFileFor(manifest).delete()
            val installed = getInstalledBuildInfo()
            val verdict = compareManifest(installed, manifest)
            if (verdict == OtaComparisonVerdict.UPDATE_AVAILABLE ||
                verdict == OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD
            ) {
                _state.value = OtaUpdateState.UpdateAvailable(
                    installed = installed,
                    manifest = manifest,
                    isSameVersionBuild = verdict == OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD,
                    partialBytesAvailable = 0L
                )
            } else {
                _state.value = OtaUpdateState.Idle
            }
        } else {
            _state.value = OtaUpdateState.Idle
        }
    }

    private suspend fun executeResumableDownload(manifest: ReleaseManifest) {
        val partFile = partFileFor(manifest)
        val metaFile = metaFileFor(manifest)
        val finalApk = apkFileFor(manifest)

        try {
            val savedMeta = readResumeMeta(metaFile)
            if (savedMeta != null && (savedMeta.apkUrl != manifest.apkUrl ||
                    savedMeta.versionCode != manifest.versionCode ||
                    savedMeta.releaseTimestampMs != manifest.releaseTimestampMs)
            ) {
                partFile.delete()
                metaFile.delete()
            }

            var existingBytes = if (partFile.exists()) partFile.length() else 0L
            val knownTotal = savedMeta?.totalBytes?.takeIf { it > 0L } ?: manifest.apkSizeBytes

            if (!hasEnoughStorageSpace(knownTotal - existingBytes)) {
                _state.value = OtaUpdateState.Error(
                    title = "Insufficient Storage",
                    message = "Free up at least 50 MB of device storage before downloading this update.",
                    manifest = manifest
                )
                return
            }

            val reqBuilder = Request.Builder()
                .url(manifest.apkUrl)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .header("User-Agent", "AurisCut-Android-OTA")
            if (existingBytes > 0L) {
                reqBuilder.header("Range", "bytes=$existingBytes-")
            }

            client.newCall(reqBuilder.build()).execute().use { response ->
                if (response.code == 416) {
                    // Range not satisfiable -> reset partial file and retry from 0
                    partFile.delete()
                    metaFile.delete()
                    existingBytes = 0L
                    _state.value = OtaUpdateState.Paused(
                        manifest = manifest,
                        downloadedBytes = 0L,
                        totalBytes = knownTotal,
                        progressPercent = 0,
                        reason = "Server range reset. Tap Resume to restart download."
                    )
                    return
                }

                if (response.code == 404) {
                    _state.value = OtaUpdateState.Error(
                        title = "APK Not Ready Yet (404)",
                        message = "The release APK is still uploading on GitHub. Please retry in a moment.",
                        manifest = manifest
                    )
                    return
                }

                if (!response.isSuccessful && response.code != 206) {
                    _state.value = OtaUpdateState.Error(
                        title = "Download Failed (HTTP ${response.code})",
                        message = "GitHub returned HTTP ${response.code} while downloading the update.",
                        manifest = manifest
                    )
                    return
                }

                val isPartial = response.code == 206
                if (!isPartial && existingBytes > 0L) {
                    // Server ignored Range and sent full body -> overwrite from byte 0
                    partFile.delete()
                    existingBytes = 0L
                }

                val body = response.body ?: run {
                    _state.value = OtaUpdateState.Error(
                        title = "Empty Response",
                        message = "Download stream from GitHub was empty.",
                        manifest = manifest
                    )
                    return
                }

                val contentLength = body.contentLength()
                val totalBytes = when {
                    isPartial && contentLength > 0L -> existingBytes + contentLength
                    contentLength > 0L -> contentLength
                    knownTotal > 0L -> knownTotal
                    else -> 0L
                }

                if (!hasEnoughStorageSpace((totalBytes - existingBytes).coerceAtLeast(10_000_000L))) {
                    _state.value = OtaUpdateState.Error(
                        title = "Insufficient Storage",
                        message = "Not enough free storage space to complete the APK download.",
                        manifest = manifest
                    )
                    return
                }

                val eTag = response.header("ETag").orEmpty()
                writeResumeMeta(
                    metaFile,
                    DownloadResumeMeta(
                        apkUrl = manifest.apkUrl,
                        sha256 = manifest.sha256,
                        totalBytes = totalBytes,
                        versionCode = manifest.versionCode,
                        releaseTimestampMs = manifest.releaseTimestampMs,
                        eTag = eTag
                    )
                )

                var downloaded = existingBytes
                var windowBytes = 0L
                var windowStartMs = System.currentTimeMillis()
                var lastEmitMs = windowStartMs

                _state.value = OtaUpdateState.Downloading(
                    manifest = manifest,
                    downloadedBytes = downloaded,
                    totalBytes = totalBytes,
                    progressPercent = computePercent(downloaded, totalBytes),
                    speedBytesPerSec = 0L,
                    speedLabel = "0 KB/s"
                )

                RandomAccessFile(partFile, "rw").use { raf ->
                    raf.seek(existingBytes)
                    body.byteStream().use { input ->
                        val buffer = ByteArray(32 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            raf.write(buffer, 0, read)
                            downloaded += read
                            windowBytes += read

                            val now = System.currentTimeMillis()
                            val elapsedMs = now - lastEmitMs
                            if (elapsedMs >= 150L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                val speedWindowSec = ((now - windowStartMs) / 1000.0).coerceAtLeast(0.15)
                                val speedBps = (windowBytes / speedWindowSec).toLong()
                                if (now - windowStartMs >= 1500L) {
                                    windowBytes = 0L
                                    windowStartMs = now
                                }
                                _state.value = OtaUpdateState.Downloading(
                                    manifest = manifest,
                                    downloadedBytes = downloaded,
                                    totalBytes = totalBytes,
                                    progressPercent = computePercent(downloaded, totalBytes),
                                    speedBytesPerSec = speedBps,
                                    speedLabel = formatSpeed(speedBps)
                                )
                                lastEmitMs = now
                            }
                        }
                    }
                }

                if (totalBytes > 0L && partFile.length() < totalBytes) {
                    val curLen = partFile.length()
                    _state.value = OtaUpdateState.Paused(
                        manifest = manifest,
                        downloadedBytes = curLen,
                        totalBytes = totalBytes,
                        progressPercent = computePercent(curLen, totalBytes),
                        reason = "Download interrupted before completion. Tap Resume to continue."
                    )
                    return
                }
            }

            if (finalApk.exists()) finalApk.delete()
            if (!partFile.renameTo(finalApk)) {
                partFile.copyTo(finalApk, overwrite = true)
                partFile.delete()
            }
            metaFile.delete()

            _state.value = OtaUpdateState.Verifying(manifest, finalApk)

            val shaError = verifyChecksum(finalApk, manifest.sha256)
            if (shaError != null) {
                finalApk.delete()
                _state.value = OtaUpdateState.Error(
                    title = "SHA-256 Verification Failed",
                    message = shaError,
                    manifest = manifest
                )
                return
            }

            val pkgError = validateApkPackage(finalApk)
            if (pkgError != null) {
                finalApk.delete()
                _state.value = OtaUpdateState.Error(
                    title = "APK Integrity Verification Failed",
                    message = pkgError,
                    manifest = manifest
                )
                return
            }

            val certMismatch = !hasMatchingSigningCertificate(finalApk)
            _state.value = OtaUpdateState.ReadyToInstall(
                manifest = manifest,
                apkFile = finalApk,
                hasSigningCertMismatch = certMismatch
            )
            if (!certMismatch) {
                proceedToInstall(manifest, finalApk)
            }
        } catch (e: CancellationException) {
            if (cancelRequested) {
                partFile.delete()
                metaFile.delete()
            } else if (pauseRequested) {
                val curLen = if (partFile.exists()) partFile.length() else 0L
                val total = readResumeMeta(metaFile)?.totalBytes ?: manifest.apkSizeBytes
                _state.value = OtaUpdateState.Paused(
                    manifest = manifest,
                    downloadedBytes = curLen,
                    totalBytes = total,
                    progressPercent = computePercent(curLen, total),
                    reason = "Download paused."
                )
            }
            throw e
        } catch (_: SocketTimeoutException) {
            val curLen = if (partFile.exists()) partFile.length() else 0L
            val total = readResumeMeta(metaFile)?.totalBytes ?: manifest.apkSizeBytes
            _state.value = OtaUpdateState.Paused(
                manifest = manifest,
                downloadedBytes = curLen,
                totalBytes = total,
                progressPercent = computePercent(curLen, total),
                reason = "Connection timed out. Tap Resume to continue from ${formatBytesMb(curLen)}."
            )
        } catch (e: Exception) {
            val curLen = if (partFile.exists()) partFile.length() else 0L
            val total = readResumeMeta(metaFile)?.totalBytes ?: manifest.apkSizeBytes
            _state.value = OtaUpdateState.Paused(
                manifest = manifest,
                downloadedBytes = curLen,
                totalBytes = total,
                progressPercent = computePercent(curLen, total),
                reason = e.localizedMessage ?: "Download interrupted. Tap Resume to continue."
            )
        }
    }

    fun proceedToInstall(manifest: ReleaseManifest, apkFile: File) {
        if (!apkFile.exists()) {
            _state.value = OtaUpdateState.Error(
                title = "Installer File Missing",
                message = "The downloaded APK could not be located. Please download again.",
                manifest = manifest
            )
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            _state.value = OtaUpdateState.PermissionRequired(manifest, apkFile)
            return
        }

        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            _state.value = OtaUpdateState.Installing(manifest, apkFile)
        } catch (e: Exception) {
            _state.value = OtaUpdateState.Error(
                title = "Package Installer Failed",
                message = e.localizedMessage ?: "Unable to launch system APK installer.",
                manifest = manifest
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

    private fun verifyChecksum(file: File, expectedSha256: String): String? {
        val cleanExpected = expectedSha256.trim().lowercase(Locale.US)
        if (cleanExpected.isBlank()) return null
        if (cleanExpected.length != 64 || !cleanExpected.all { it in '0'..'9' || it in 'a'..'f' }) {
            return "Release manifest contains an invalid SHA-256 checksum."
        }
        val actual = computeSha256(file).lowercase(Locale.US)
        return if (actual == cleanExpected) {
            null
        } else {
            "SHA-256 mismatch (expected ${cleanExpected.take(12)}…, got ${actual.take(12)}…)."
        }
    }

    fun exportVerifiedApkToDownloads(manifest: ReleaseManifest, apkFile: File) {
        if (!apkFile.exists()) {
            _state.value = OtaUpdateState.Error(
                title = "Installer File Missing",
                message = "The downloaded APK could not be located. Please download again.",
                manifest = manifest
            )
            return
        }
        scope.launch {
            val fileName = "AurisCut-v${manifest.versionName}.apk"
            val savedLabel: String? = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use { out ->
                            FileInputStream(apkFile).use { input -> input.copyTo(out) }
                        }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        "Saved to Downloads/$fileName"
                    } else {
                        null
                    }
                } else {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/vnd.android.package-archive"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Save $fileName").apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                    "Opened save/share sheet for $fileName"
                }
            } catch (_: Exception) {
                null
            }

            val current = _state.value
            val msg = savedLabel
                ?: "Could not save automatically. Open the GitHub release page to download $fileName."
            when (current) {
                is OtaUpdateState.ReadyToInstall -> {
                    _state.value = current.copy(exportedPathMessage = msg)
                }
                is OtaUpdateState.Installing -> {
                    _state.value = current.copy(exportedPathMessage = msg)
                }
                else -> Unit
            }
        }
    }

    fun uninstallCurrentPackage() {
        try {
            val intent = Intent(
                Intent.ACTION_DELETE,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun validateApkPackage(apkFile: File): String? {
        if (!apkFile.exists() || apkFile.length() < 64L) {
            return "Downloaded APK file is empty or corrupted."
        }
        return try {
            val pm = context.packageManager
            val archiveInfo: PackageInfo? = getArchivePackageInfo(pm, apkFile)
            if (archiveInfo == null) {
                return "File is not a valid Android APK package."
            }
            if (archiveInfo.packageName != context.packageName) {
                return "Package ID mismatch (${archiveInfo.packageName})."
            }
            val installed = getInstalledBuildInfo()
            val archiveCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
            if (archiveCode < installed.versionCode) {
                return "Downgrade blocked (APK build $archiveCode < installed ${installed.versionCode})."
            }
            null
        } catch (e: Exception) {
            "Failed to inspect APK archive: ${e.localizedMessage}"
        }
    }

    internal fun hasMatchingSigningCertificate(apkFile: File): Boolean {
        return try {
            val pm = context.packageManager
            val installedSigners = getInstalledCertSha256Set(pm)
            if (installedSigners.isEmpty()) return true

            val archiveSigners = getArchiveCertSha256Set(pm, apkFile)
            if (archiveSigners.isEmpty()) {
                true
            } else {
                installedSigners.intersect(archiveSigners).isNotEmpty()
            }
        } catch (_: Exception) {
            true
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledCertSha256Set(pm: PackageManager): Set<String> {
        val result = linkedSetOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES.toLong() or PackageManager.GET_SIGNATURES.toLong()
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags))
                .let { result.addAll(extractPackageCertSha256s(it)) }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            pm.getPackageInfo(context.packageName, flags)
                .let { result.addAll(extractPackageCertSha256s(it)) }
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                .let { result.addAll(extractPackageCertSha256s(it)) }
        }
        return result
    }

    @Suppress("DEPRECATION")
    private fun getArchiveCertSha256Set(pm: PackageManager, apkFile: File): Set<String> {
        val result = linkedSetOf<String>()
        val archiveInfo = getArchivePackageInfo(pm, apkFile)
        if (archiveInfo != null) {
            result.addAll(extractPackageCertSha256s(archiveInfo))
        }
        // Some Android versions return empty signingInfo on getPackageArchiveInfo with combined flags;
        // try GET_SIGNATURES alone if nothing was extracted yet.
        if (result.isEmpty()) {
            val legacyArchiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkFile.absolutePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNATURES.toLong())
                )
            } else {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
            }
            if (legacyArchiveInfo != null) {
                result.addAll(extractPackageCertSha256s(legacyArchiveInfo))
            }
        }
        // Fallback: inspect JAR v1 signature block entries directly if PackageManager omitted signers
        if (result.isEmpty()) {
            result.addAll(extractJarCertSha256s(apkFile))
        }
        return result
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(pm: PackageManager, apkFile: File): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES.toLong() or PackageManager.GET_SIGNATURES.toLong()
            pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.PackageInfoFlags.of(flags)
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
        }
    }

    @Suppress("DEPRECATION")
    private fun extractPackageCertSha256s(packageInfo: PackageInfo): Set<String> {
        val digests = linkedSetOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.signingInfo?.let { info ->
                info.apkContentsSigners?.forEach { digests.add(sha256Hex(it.toByteArray())) }
                info.signingCertificateHistory?.forEach { digests.add(sha256Hex(it.toByteArray())) }
            }
        }
        packageInfo.signatures?.forEach { digests.add(sha256Hex(it.toByteArray())) }
        return digests
    }

    private fun extractJarCertSha256s(apkFile: File): Set<String> {
        val digests = linkedSetOf<String>()
        try {
            java.util.jar.JarFile(apkFile, true).use { jar ->
                val entries = jar.entries()
                val buffer = ByteArray(8192)
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (entry.isDirectory || entry.name.startsWith("META-INF/")) continue
                    jar.getInputStream(entry).use { input ->
                        while (input.read(buffer) != -1) {
                            // Drain entry stream so JarEntry populates certificates
                        }
                    }
                    entry.certificates?.forEach { cert ->
                        digests.add(sha256Hex(cert.encoded))
                    }
                    if (digests.isNotEmpty()) break
                }
            }
        } catch (_: Exception) {
        }
        return digests
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(bytes).joinToString("") { "%02x".format(it) }
    }

    private fun isValidDownloadedApk(file: File, manifest: ReleaseManifest): Boolean {
        return verifyChecksum(file, manifest.sha256) == null && validateApkPackage(file) == null
    }

    private fun cleanupObsoleteArtifacts(
        installed: InstalledBuildInfo,
        keepManifest: ReleaseManifest? = lastCheckedManifest
    ) {
        val dir = updatesDir
        val files = dir.listFiles() ?: return
        val keepName = keepManifest?.let { apkFileFor(it).name }
        val keepPart = keepManifest?.let { partFileFor(it).name }
        val keepMeta = keepManifest?.let { metaFileFor(it).name }

        for (file in files) {
            val name = file.name
            if (name == keepName || name == keepPart || name == keepMeta) continue
            if (name.endsWith(".apk") || name.endsWith(".part") || name.endsWith(".meta.json")) {
                // Remove old APK artifacts once installed version reaches or passes them
                val codeMatch = Regex("""_b(\d+)""").find(name)?.groupValues?.getOrNull(1)?.toLongOrNull()
                if (codeMatch == null || codeMatch <= installed.versionCode) {
                    file.delete()
                }
            }
        }
    }

    private fun hasEnoughStorageSpace(requiredBytes: Long): Boolean {
        return try {
            val stat = StatFs(updatesDir.absolutePath)
            val bufferBytes = 25L * 1024L * 1024L
            stat.availableBytes >= requiredBytes.coerceAtLeast(10L * 1024L * 1024L) + bufferBytes
        } catch (_: Exception) {
            true
        }
    }

    private data class FetchResult(
        val statusCode: Int,
        val manifest: ReleaseManifest?
    )

    private fun fetchManifestJson(url: String): FetchResult {
        val request = Request.Builder()
            .url(url)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .header("Cache-Control", "no-cache, no-store, must-revalidate")
            .header("Pragma", "no-cache")
            .header("User-Agent", "AurisCut-Android-OTA")
            .build()

        client.newCall(request).execute().use { response ->
            val code = response.code
            if (!response.isSuccessful) {
                return FetchResult(code, null)
            }
            val body = response.body?.string().orEmpty()
            return FetchResult(code, parseVersionJson(body))
        }
    }

    private fun crossCheckWithReleaseTagAssets(
        owner: String,
        repo: String,
        rawManifest: ReleaseManifest
    ): ReleaseManifest {
        val tag = "v${rawManifest.versionName.removePrefix("v")}"
        val tagVersionUrl = "https://github.com/$owner/$repo/releases/download/$tag/version.json?ts=${System.currentTimeMillis()}"
        var authoritative = rawManifest

        try {
            val tagRes = fetchManifestJson(tagVersionUrl)
            if (tagRes.manifest != null) {
                authoritative = tagRes.manifest
            }
        } catch (_: Exception) {
        }

        if (authoritative.sha256.isBlank() || authoritative.sha256.all { it == '0' }) {
            val shaUrl = "https://github.com/$owner/$repo/releases/download/$tag/AurisCut-$tag.apk.sha256?ts=${System.currentTimeMillis()}"
            try {
                val req = Request.Builder()
                    .url(shaUrl)
                    .cacheControl(CacheControl.FORCE_NETWORK)
                    .header("User-Agent", "AurisCut-Android-OTA")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val shaText = resp.body?.string().orEmpty().trim().split(Regex("\\s+")).firstOrNull().orEmpty()
                        if (shaText.length == 64 && shaText.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                            authoritative = authoritative.copy(sha256 = shaText.lowercase(Locale.US))
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
        return authoritative
    }

    private fun fetchFromGitHubReleasesApi(owner: String, repo: String): FetchResult {
        val apiUrl = "https://api.github.com/repos/$owner/$repo/releases/latest"
        val req = Request.Builder()
            .url(apiUrl)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "AurisCut-Android-OTA")
            .build()

        client.newCall(req).execute().use { resp ->
            val code = resp.code
            if (!resp.isSuccessful) return FetchResult(code, null)
            val releaseObj = JSONObject(resp.body?.string().orEmpty())
            val isDraft = releaseObj.optBoolean("draft", false)
            val tagName = releaseObj.optString("tag_name", "")
            val cleanVer = tagName.removePrefix("v").removePrefix("V").ifBlank { "1.0.0" }
            val bodyNotes = releaseObj.optString("body", "")
            val publishedAt = releaseObj.optString("published_at", "").take(10)
            val htmlUrl = releaseObj.optString("html_url", "https://github.com/$owner/$repo/releases")

            var apkUrl = ""
            var apkSize = 0L
            var versionJsonAssetUrl = ""
            var shaAssetUrl = ""

            val assets = releaseObj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    val url = asset.optString("browser_download_url", "")
                    val size = asset.optLong("size", 0L)
                    when {
                        name.equals("version.json", ignoreCase = true) -> versionJsonAssetUrl = url
                        name.endsWith(".apk.sha256", ignoreCase = true) -> shaAssetUrl = url
                        name.endsWith(".apk", ignoreCase = true) -> {
                            if (apkUrl.isBlank() || name.startsWith("AurisCut-", ignoreCase = true)) {
                                apkUrl = url
                                apkSize = size
                            }
                        }
                    }
                }
            }

            if (versionJsonAssetUrl.isNotBlank()) {
                val assetManifest = fetchManifestJson(versionJsonAssetUrl).manifest
                if (assetManifest != null) {
                    return FetchResult(
                        code,
                        assetManifest.copy(
                            apkSizeBytes = if (apkSize > 0L) apkSize else assetManifest.apkSizeBytes,
                            isDraft = isDraft
                        )
                    )
                }
            }

            var sha256 = ""
            if (shaAssetUrl.isNotBlank()) {
                try {
                    val shaReq = Request.Builder().url(shaAssetUrl).cacheControl(CacheControl.FORCE_NETWORK).build()
                    client.newCall(shaReq).execute().use { shaResp ->
                        if (shaResp.isSuccessful) {
                            sha256 = shaResp.body?.string().orEmpty().trim().split(Regex("\\s+")).firstOrNull().orEmpty()
                        }
                    }
                } catch (_: Exception) {
                }
            }

            if (apkUrl.isBlank()) return FetchResult(code, null)

            val parsedCode = Regex("""versionCode\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE)
                .find(bodyNotes)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 1L
            val parsedNotes = bodyNotes.lines()
                .map { it.trim().removePrefix("- ").removePrefix("* ").removePrefix("• ") }
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .take(8)

            return FetchResult(
                code,
                ReleaseManifest(
                    versionName = cleanVer,
                    versionCode = parsedCode,
                    releaseDate = publishedAt.ifBlank { BuildConfig.RELEASE_DATE },
                    releaseTimestampMs = System.currentTimeMillis(),
                    apkUrl = apkUrl,
                    sha256 = sha256,
                    mandatory = false,
                    notes = parsedNotes,
                    releasePageUrl = htmlUrl,
                    apkSizeBytes = apkSize,
                    isDraft = isDraft
                )
            )
        }
    }

    private fun apkFileFor(manifest: ReleaseManifest): File =
        File(updatesDir, "AurisCut-v${manifest.versionName}_b${manifest.versionCode}.apk")

    private fun partFileFor(manifest: ReleaseManifest): File =
        File(updatesDir, "AurisCut-v${manifest.versionName}_b${manifest.versionCode}.apk.part")

    private fun metaFileFor(manifest: ReleaseManifest): File =
        File(updatesDir, "AurisCut-v${manifest.versionName}_b${manifest.versionCode}.apk.meta.json")

    companion object {
        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

        fun compareManifest(
            installed: InstalledBuildInfo,
            remote: ReleaseManifest
        ): OtaComparisonVerdict {
            return when {
                remote.versionCode > installed.versionCode -> OtaComparisonVerdict.UPDATE_AVAILABLE
                remote.versionCode < installed.versionCode -> OtaComparisonVerdict.NEWER_INSTALLED
                remote.releaseTimestampMs > installed.releaseTimestampMs ->
                    OtaComparisonVerdict.UPDATE_AVAILABLE_SAME_VERSION_BUILD
                else -> OtaComparisonVerdict.UP_TO_DATE
            }
        }

        fun parseVersionJson(rawJson: String): ReleaseManifest? {
            if (rawJson.isBlank()) return null
            return try {
                val obj = JSONObject(rawJson)
                val versionName = obj.optString("versionName", "").trim()
                val versionCode = obj.optLong("versionCode", 0L)
                val apkUrl = obj.optString("apkUrl", "").trim()
                if (versionName.isBlank() || versionCode <= 0L || apkUrl.isBlank()) return null

                val notesArray = obj.optJSONArray("notes")
                val notes = buildList {
                    if (notesArray != null) {
                        for (i in 0 until notesArray.length()) {
                            val item = notesArray.optString(i, "").trim()
                            if (item.isNotBlank()) add(item)
                        }
                    } else {
                        val fallback = obj.optString("releaseNotes", "")
                        fallback.lines().map { it.trim().removePrefix("- ") }.filter { it.isNotBlank() }.forEach { add(it) }
                    }
                }

                ReleaseManifest(
                    versionName = versionName,
                    versionCode = versionCode,
                    releaseDate = obj.optString("releaseDate", ""),
                    releaseTimestampMs = obj.optLong("releaseTimestampMs", 0L),
                    apkUrl = apkUrl,
                    sha256 = obj.optString("sha256", "").trim(),
                    mandatory = obj.optBoolean("mandatory", false),
                    notes = notes,
                    releasePageUrl = obj.optString("releasePageUrl", ""),
                    apkSizeBytes = obj.optLong("apkSizeBytes", 0L)
                )
            } catch (_: Exception) {
                null
            }
        }

        fun computeSha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { input ->
                val buffer = ByteArray(16 * 1024)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        fun isTrustedReleaseUrl(url: String, owner: String, repo: String): Boolean {
            val uri = try {
                Uri.parse(url)
            } catch (_: Exception) {
                return false
            }
            if (!uri.scheme.equals("https", ignoreCase = true)) return false
            val host = uri.host?.lowercase(Locale.US) ?: return false
            val validHost = host == "github.com" ||
                host == "api.github.com" ||
                host.endsWith(".githubusercontent.com")
            if (!validHost) return false
            val path = uri.path?.lowercase(Locale.US) ?: return false
            if (host == "github.com") {
                val expectedPrefix = "/${owner.lowercase(Locale.US)}/${repo.lowercase(Locale.US)}/releases/download/"
                if (!path.startsWith(expectedPrefix)) return false
            }
            return path.endsWith(".apk") || path.endsWith(".json") || path.endsWith(".sha256")
        }

        internal fun writeResumeMeta(file: File, meta: DownloadResumeMeta) {
            val json = JSONObject().apply {
                put("apkUrl", meta.apkUrl)
                put("sha256", meta.sha256)
                put("totalBytes", meta.totalBytes)
                put("versionCode", meta.versionCode)
                put("releaseTimestampMs", meta.releaseTimestampMs)
                put("eTag", meta.eTag)
            }
            file.writeText(json.toString())
        }

        internal fun readResumeMeta(file: File): DownloadResumeMeta? {
            if (!file.exists()) return null
            return try {
                val obj = JSONObject(file.readText())
                DownloadResumeMeta(
                    apkUrl = obj.optString("apkUrl", ""),
                    sha256 = obj.optString("sha256", ""),
                    totalBytes = obj.optLong("totalBytes", 0L),
                    versionCode = obj.optLong("versionCode", 0L),
                    releaseTimestampMs = obj.optLong("releaseTimestampMs", 0L),
                    eTag = obj.optString("eTag", "")
                )
            } catch (_: Exception) {
                null
            }
        }

        fun formatSpeed(bytesPerSec: Long): String {
            return if (bytesPerSec >= 1024L * 1024L) {
                String.format(Locale.US, "%.1f MB/s", bytesPerSec / (1024.0 * 1024.0))
            } else {
                String.format(Locale.US, "%.0f KB/s", (bytesPerSec / 1024.0).coerceAtLeast(0.0))
            }
        }

        fun formatBytesMb(bytes: Long): String =
            String.format(Locale.US, "%.1f MB", bytes.coerceAtLeast(0L) / (1024.0 * 1024.0))

        private fun computePercent(downloaded: Long, total: Long): Int =
            if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
    }
}
