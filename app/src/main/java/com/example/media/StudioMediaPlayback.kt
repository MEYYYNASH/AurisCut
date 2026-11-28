package com.example.media

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.OpenableColumns
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.viewmodel.EditorWorkspaceState
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class MediaProbeResult(
    val isVideo: Boolean = false,
    val isAudio: Boolean = false,
    val hasAudioStream: Boolean = false,
    val durationMs: Long? = null,
    val displayName: String? = null,
    val width: Int = 0,
    val height: Int = 0
)

data class StereoVolume(
    val left: Float,
    val right: Float,
    val boostGainMb: Int = 0
)

private val videoUriTypeCache = ConcurrentHashMap<String, Boolean>()

private val videoExtensions = setOf("mp4", "mov", "mkv", "webm", "3gp", "3gpp", "m4v", "avi", "ts", "mts")
private val audioExtensions = setOf("mp3", "m4a", "wav", "aac", "ogg", "oga", "flac", "opus", "amr", "3ga")

fun hasVideoExtension(nameOrUri: String?): Boolean {
    if (nameOrUri.isNullOrBlank()) return false
    val clean = nameOrUri.substringBefore('?').substringBefore('#')
    val ext = clean.substringAfterLast('.', "").lowercase(Locale.US)
    return ext in videoExtensions
}

fun hasAudioExtension(nameOrUri: String?): Boolean {
    if (nameOrUri.isNullOrBlank()) return false
    val clean = nameOrUri.substringBefore('?').substringBefore('#')
    val ext = clean.substringAfterLast('.', "").lowercase(Locale.US)
    return ext in audioExtensions
}

fun probeMediaUri(context: Context, uri: Uri): MediaProbeResult {
    val resolver = context.contentResolver
    val mimeType = try {
        resolver.getType(uri)
    } catch (_: Exception) {
        null
    }

    var displayName: String? = null
    try {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    displayName = cursor.getString(idx)
                }
            }
        }
    } catch (_: Exception) {
    }
    if (displayName.isNullOrBlank()) {
        displayName = uri.lastPathSegment?.substringAfterLast('/')
    }

    var durationMs: Long? = null
    var hasVideo = mimeType?.startsWith("video/", ignoreCase = true) == true ||
        hasVideoExtension(displayName) ||
        hasVideoExtension(uri.toString())
    var hasAudio = mimeType?.startsWith("audio/", ignoreCase = true) == true ||
        hasAudioExtension(displayName) ||
        hasAudioExtension(uri.toString())
    var width = 0
    var height = 0

    // Skip MediaMetadataRetriever for known static image MIME types
    val isKnownImage = mimeType?.startsWith("image/", ignoreCase = true) == true
    if (!isKnownImage) {
        val retriever = MediaMetadataRetriever()
        try {
            if (uri.scheme.equals("file", ignoreCase = true) && !uri.path.isNullOrBlank()) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationMs = durStr?.toLongOrNull()?.takeIf { it > 0L }
            val hasVidMeta = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
            val hasAudMeta = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            if (hasVidMeta.equals("yes", ignoreCase = true)) hasVideo = true
            if (hasAudMeta.equals("yes", ignoreCase = true)) hasAudio = true
            width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            if (width > 0 && height > 0 && durationMs != null && durationMs > 0L) {
                hasVideo = true
            }
        } catch (_: Exception) {
            // Gracefully fall back to MIME/extension detection
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    videoUriTypeCache[uri.toString()] = hasVideo

    return MediaProbeResult(
        isVideo = hasVideo,
        isAudio = hasAudio && !hasVideo,
        hasAudioStream = hasAudio,
        durationMs = durationMs,
        displayName = displayName,
        width = width,
        height = height
    )
}

fun isVideoMediaUri(context: Context, uriString: String?): Boolean {
    if (uriString.isNullOrBlank()) return false
    videoUriTypeCache[uriString]?.let { return it }

    val uri = try {
        Uri.parse(uriString)
    } catch (_: Exception) {
        return false
    }
    val mime = try {
        context.contentResolver.getType(uri)
    } catch (_: Exception) {
        null
    }
    if (mime != null) {
        if (mime.startsWith("video/", ignoreCase = true)) {
            videoUriTypeCache[uriString] = true
            return true
        }
        if (mime.startsWith("image/", ignoreCase = true) || mime.startsWith("audio/", ignoreCase = true)) {
            videoUriTypeCache[uriString] = false
            return false
        }
    }
    if (hasVideoExtension(uriString)) {
        videoUriTypeCache[uriString] = true
        return true
    }
    val probed = probeMediaUri(context, uri)
    videoUriTypeCache[uriString] = probed.isVideo
    return probed.isVideo
}

fun computeClipSourcePositionMs(clip: TimelineClip, playheadMs: Long): Long {
    val elapsedTimelineMs = (playheadMs - clip.startTimeMs).coerceAtLeast(0L)
    val speed = clip.speed.coerceIn(0.1f, 8.0f)
    return (clip.trimInMs + (elapsedTimelineMs * speed).toLong()).coerceAtLeast(0L)
}

fun computeEffectiveStereoVolume(
    clip: TimelineClip,
    isTrackMuted: Boolean,
    playheadMs: Long,
    sessionDuckingMultiplier: Float = 1.0f
): StereoVolume {
    if (isTrackMuted || clip.isMuted || clip.isHidden || clip.volume <= 0.001f || sessionDuckingMultiplier <= 0.001f) {
        return StereoVolume(0f, 0f, 0)
    }
    val elapsedMs = (playheadMs - clip.startTimeMs).coerceAtLeast(0L)
    val remainingMs = (clip.endTimeMs - playheadMs).coerceAtLeast(0L)

    var envelope = 1.0f
    if (clip.fadeInMs > 0L && elapsedMs < clip.fadeInMs) {
        envelope *= (elapsedMs.toFloat() / clip.fadeInMs.toFloat()).coerceIn(0f, 1f)
    }
    if (clip.fadeOutMs > 0L && remainingMs < clip.fadeOutMs) {
        envelope *= (remainingMs.toFloat() / clip.fadeOutMs.toFloat()).coerceIn(0f, 1f)
    }

    val ducking = sessionDuckingMultiplier.coerceIn(0f, 1.0f)
    val rawGain = (clip.volume * envelope * ducking).coerceIn(0f, 2.0f)
    val baseGain = rawGain.coerceIn(0f, 1.0f)
    val balance = clip.stereoBalance.coerceIn(-1f, 1f)
    val left = if (balance > 0f) baseGain * (1f - balance) else baseGain
    val right = if (balance < 0f) baseGain * (1f + balance) else baseGain
    val boostMb = if (rawGain > 1.02f) {
        ((rawGain - 1.0f) * 900f).toInt().coerceIn(0, 900)
    } else {
        0
    }
    return StereoVolume(
        left = left.coerceIn(0f, 1f),
        right = right.coerceIn(0f, 1f),
        boostGainMb = boostMb
    )
}

private fun configureMediaPlayerSource(
    context: Context,
    player: MediaPlayer,
    uriString: String,
    isVideo: Boolean,
    audioSessionService: AudioSessionService? = null
) {
    if (audioSessionService != null) {
        audioSessionService.configureAndTrackPlayer(player, isVideo = isVideo)
    } else {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(if (isVideo) AudioAttributes.CONTENT_TYPE_MOVIE else AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        player.setAudioAttributes(attrs)
    }

    val uri = Uri.parse(uriString)
    when {
        uri.scheme.equals("file", ignoreCase = true) && !uri.path.isNullOrBlank() -> {
            player.setDataSource(uri.path)
        }
        uri.scheme.isNullOrBlank() && File(uriString).exists() -> {
            player.setDataSource(uriString)
        }
        else -> {
            player.setDataSource(context, uri)
        }
    }
}

private fun seekPlayerSafely(player: MediaPlayer, positionMs: Long, accurate: Boolean) {
    try {
        val dur = player.duration
        val clamped = if (dur > 0) {
            positionMs.coerceIn(0L, (dur - 20).coerceAtLeast(0).toLong())
        } else {
            positionMs.coerceAtLeast(0L)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && accurate) {
            player.seekTo(clamped, MediaPlayer.SEEK_CLOSEST)
        } else {
            player.seekTo(clamped.toInt())
        }
    } catch (_: Exception) {
    }
}

private fun applyPlayerSpeedSafely(player: MediaPlayer, speed: Float, shouldBePlaying: Boolean) {
    val clamped = speed.coerceIn(0.25f, 4.0f)
    try {
        val currentSpeed = try {
            player.playbackParams.speed
        } catch (_: Exception) {
            1.0f
        }
        if (abs(currentSpeed - clamped) > 0.02f) {
            if (shouldBePlaying) {
                val params = try {
                    player.playbackParams
                } catch (_: Exception) {
                    PlaybackParams()
                }
                player.playbackParams = params.setSpeed(clamped)
            }
        }
    } catch (_: Exception) {
    }
}

private fun updateTextureViewTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int,
    scaleMode: String
) {
    val viewW = textureView.width.toFloat()
    val viewH = textureView.height.toFloat()
    if (viewW <= 0f || viewH <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val matrix = Matrix()
    if (scaleMode == "Stretch") {
        textureView.setTransform(matrix)
        return
    }

    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val viewAspect = viewW / viewH

    var scaleX = 1f
    var scaleY = 1f
    if (scaleMode == "Fill") {
        if (videoAspect > viewAspect) {
            scaleX = videoAspect / viewAspect
        } else {
            scaleY = viewAspect / videoAspect
        }
    } else {
        // Fit
        if (videoAspect > viewAspect) {
            scaleY = viewAspect / videoAspect
        } else {
            scaleX = videoAspect / viewAspect
        }
    }

    val pivotX = viewW / 2f
    val pivotY = viewH / 2f
    matrix.setScale(scaleX, scaleY, pivotX, pivotY)
    textureView.setTransform(matrix)
}

private class VideoSurfaceController {
    var textureView: TextureView? = null
    var surface: Surface? = null
    var player: MediaPlayer? = null
    var loudnessEnhancer: LoudnessEnhancer? = null
    var activeUri: String? = null
    var isPrepared: Boolean = false
    var videoWidth: Int = 0
    var videoHeight: Int = 0
    var lastSyncSeekElapsedMs: Long = 0L
    var lastPausedSeekTargetMs: Long = -1L
    var lastClipId: String? = null

    fun releasePlayerOnly() {
        isPrepared = false
        activeUri = null
        lastPausedSeekTargetMs = -1L
        try {
            loudnessEnhancer?.release()
        } catch (_: Exception) {
        }
        loudnessEnhancer = null
        try {
            player?.setSurface(null)
            if (player?.isPlaying == true) {
                player?.stop()
            }
            player?.reset()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    fun releaseAll() {
        releasePlayerOnly()
        try {
            surface?.release()
        } catch (_: Exception) {
        }
        surface = null
        textureView = null
    }

    fun applyVolume(vol: StereoVolume) {
        val mp = player ?: return
        if (!isPrepared) return
        try {
            mp.setVolume(vol.left, vol.right)
            if (vol.boostGainMb > 0) {
                if (loudnessEnhancer == null) {
                    loudnessEnhancer = LoudnessEnhancer(mp.audioSessionId).apply { enabled = true }
                }
                loudnessEnhancer?.setTargetGain(vol.boostGainMb)
                loudnessEnhancer?.enabled = true
            } else {
                loudnessEnhancer?.enabled = false
            }
        } catch (_: Exception) {
        }
    }
}

@Composable
fun StudioVideoPlayerSurface(
    clip: TimelineClip,
    isPlaying: Boolean,
    playheadMs: Long,
    isTrackMuted: Boolean,
    scaleMode: String,
    audioSessionService: AudioSessionService,
    sessionDuckingMultiplier: Float = 1.0f,
    modifier: Modifier = Modifier,
    forceMute: Boolean = false,
    onPlaybackError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val controller = remember { VideoSurfaceController() }
    var surfaceAvailable by remember { mutableStateOf(false) }

    val latestClip by rememberUpdatedState(clip)
    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestPlayheadMs by rememberUpdatedState(playheadMs)
    val latestIsTrackMuted by rememberUpdatedState(isTrackMuted || forceMute)
    val latestScaleMode by rememberUpdatedState(scaleMode)
    val latestDucking by rememberUpdatedState(sessionDuckingMultiplier)
    val latestOnError by rememberUpdatedState(onPlaybackError)

    val uriString = clip.mediaUri

    fun preparePlayerForUri(targetUri: String) {
        audioSessionService.untrackPlayer(controller.player)
        controller.releasePlayerOnly()
        val mp = MediaPlayer()
        controller.player = mp
        controller.activeUri = targetUri
        try {
            configureMediaPlayerSource(
                context = context,
                player = mp,
                uriString = targetUri,
                isVideo = true,
                audioSessionService = audioSessionService
            )
            controller.surface?.let { if (it.isValid) mp.setSurface(it) }
            mp.setOnVideoSizeChangedListener { _, w, h ->
                controller.videoWidth = w
                controller.videoHeight = h
                controller.textureView?.let { tv ->
                    updateTextureViewTransform(tv, w, h, latestScaleMode)
                }
            }
            mp.setOnPreparedListener { preparedMp ->
                if (controller.player !== preparedMp) return@setOnPreparedListener
                controller.isPrepared = true
                controller.videoWidth = preparedMp.videoWidth
                controller.videoHeight = preparedMp.videoHeight
                controller.textureView?.let { tv ->
                    updateTextureViewTransform(tv, preparedMp.videoWidth, preparedMp.videoHeight, latestScaleMode)
                }
                val currentClip = latestClip
                val targetPos = computeClipSourcePositionMs(currentClip, latestPlayheadMs)
                val vol = computeEffectiveStereoVolume(
                    clip = currentClip,
                    isTrackMuted = latestIsTrackMuted,
                    playheadMs = latestPlayheadMs,
                    sessionDuckingMultiplier = latestDucking
                )
                controller.applyVolume(vol)

                val shouldPlayNow = latestIsPlaying &&
                    latestPlayheadMs in currentClip.startTimeMs until currentClip.endTimeMs
                if (shouldPlayNow) {
                    seekPlayerSafely(preparedMp, targetPos, accurate = false)
                    applyPlayerSpeedSafely(preparedMp, currentClip.speed, shouldBePlaying = true)
                    try {
                        preparedMp.start()
                    } catch (_: Exception) {
                    }
                } else {
                    // Render an exact preview frame while paused
                    seekPlayerSafely(preparedMp, max(targetPos, 1L), accurate = true)
                    controller.lastPausedSeekTargetMs = targetPos
                }
            }
            mp.setOnErrorListener { _, what, extra ->
                controller.isPrepared = false
                latestOnError("Video decoder error ($what/$extra).")
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            controller.releasePlayerOnly()
            latestOnError(e.message ?: "Unable to open video clip.")
        }
    }

    LaunchedEffect(uriString, surfaceAvailable) {
        if (!uriString.isNullOrBlank() && surfaceAvailable) {
            if (controller.activeUri != uriString || controller.player == null) {
                preparePlayerForUri(uriString)
            }
        } else if (uriString.isNullOrBlank()) {
            controller.releasePlayerOnly()
        }
    }

    LaunchedEffect(scaleMode, surfaceAvailable) {
        controller.textureView?.let { tv ->
            updateTextureViewTransform(tv, controller.videoWidth, controller.videoHeight, scaleMode)
        }
    }

    LaunchedEffect(
        isPlaying,
        playheadMs,
        clip.id,
        clip.startTimeMs,
        clip.durationMs,
        clip.trimInMs,
        clip.speed,
        clip.volume,
        clip.isMuted,
        clip.isHidden,
        clip.fadeInMs,
        clip.fadeOutMs,
        clip.stereoBalance,
        isTrackMuted,
        forceMute,
        sessionDuckingMultiplier
    ) {
        val mp = controller.player ?: return@LaunchedEffect
        if (!controller.isPrepared) return@LaunchedEffect

        val vol = computeEffectiveStereoVolume(
            clip = clip,
            isTrackMuted = isTrackMuted || forceMute,
            playheadMs = playheadMs,
            sessionDuckingMultiplier = sessionDuckingMultiplier
        )
        controller.applyVolume(vol)

        val clipActiveAtPlayhead = playheadMs in clip.startTimeMs until clip.endTimeMs
        val targetSourceMs = computeClipSourcePositionMs(clip, playheadMs)
        val clipChanged = controller.lastClipId != clip.id
        controller.lastClipId = clip.id
        val nowElapsed = SystemClock.elapsedRealtime()

        try {
            val mpDuration = mp.duration.takeIf { it > 0 }?.toLong() ?: Long.MAX_VALUE
            if (isPlaying && clipActiveAtPlayhead && targetSourceMs < mpDuration - 40L) {
                if (!mp.isPlaying) {
                    seekPlayerSafely(mp, targetSourceMs, accurate = false)
                    applyPlayerSpeedSafely(mp, clip.speed, shouldBePlaying = true)
                    mp.start()
                    controller.lastSyncSeekElapsedMs = nowElapsed
                } else {
                    applyPlayerSpeedSafely(mp, clip.speed, shouldBePlaying = true)
                    val drift = abs(mp.currentPosition.toLong() - targetSourceMs)
                    if (clipChanged || (drift > 420L && (nowElapsed - controller.lastSyncSeekElapsedMs) > 450L)) {
                        seekPlayerSafely(mp, targetSourceMs, accurate = false)
                        controller.lastSyncSeekElapsedMs = nowElapsed
                    }
                }
            } else {
                if (mp.isPlaying) {
                    mp.pause()
                }
                if (clipChanged || (abs(controller.lastPausedSeekTargetMs - targetSourceMs) > 55L &&
                        (nowElapsed - controller.lastSyncSeekElapsedMs) > 75L)
                ) {
                    seekPlayerSafely(mp, max(targetSourceMs, 1L), accurate = true)
                    controller.lastPausedSeekTargetMs = targetSourceMs
                    controller.lastSyncSeekElapsedMs = nowElapsed
                }
            }
        } catch (_: Exception) {
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioSessionService.untrackPlayer(controller.player)
            controller.releaseAll()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    controller.textureView = this
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                            controller.surface?.release()
                            val newSurface = Surface(st)
                            controller.surface = newSurface
                            try {
                                controller.player?.setSurface(newSurface)
                            } catch (_: Exception) {
                            }
                            updateTextureViewTransform(this@apply, controller.videoWidth, controller.videoHeight, latestScaleMode)
                            surfaceAvailable = true
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                            updateTextureViewTransform(this@apply, controller.videoWidth, controller.videoHeight, latestScaleMode)
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            surfaceAvailable = false
                            try {
                                controller.player?.setSurface(null)
                            } catch (_: Exception) {
                            }
                            try {
                                controller.surface?.release()
                            } catch (_: Exception) {
                            }
                            controller.surface = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    }
                }
            }
        )
    }
}

private class AudioTrackHandle(
    val uri: String,
    val player: MediaPlayer
) {
    var isPrepared: Boolean = false
    var durationMs: Long = Long.MAX_VALUE
    var lastSyncSeekElapsedMs: Long = 0L
    var loudnessEnhancer: LoudnessEnhancer? = null

    fun applyVolume(vol: StereoVolume) {
        if (!isPrepared) return
        try {
            player.setVolume(vol.left, vol.right)
            if (vol.boostGainMb > 0) {
                if (loudnessEnhancer == null) {
                    loudnessEnhancer = LoudnessEnhancer(player.audioSessionId).apply { enabled = true }
                }
                loudnessEnhancer?.setTargetGain(vol.boostGainMb)
                loudnessEnhancer?.enabled = true
            } else {
                loudnessEnhancer?.enabled = false
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        isPrepared = false
        try {
            loudnessEnhancer?.release()
        } catch (_: Exception) {
        }
        loudnessEnhancer = null
        try {
            if (player.isPlaying) player.stop()
            player.reset()
            player.release()
        } catch (_: Exception) {
        }
    }
}

@Composable
fun StudioMultiTrackAudioEffect(
    state: EditorWorkspaceState,
    audioSessionService: AudioSessionService,
    audioSessionState: AudioSessionState,
    onRequestPause: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val handles = remember { mutableMapOf<String, AudioTrackHandle>() }
    val latestState by rememberUpdatedState(state)
    val latestSessionState by rememberUpdatedState(audioSessionState)
    val latestOnRequestPause by rememberUpdatedState(onRequestPause)

    // Pause cleanly and release audio focus whenever the Activity goes to background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                latestOnRequestPause()
                handles.values.forEach { h ->
                    try {
                        if (h.isPrepared && h.player.isPlaying) h.player.pause()
                    } catch (_: Exception) {
                    }
                }
                audioSessionService.deactivatePlayback(userInitiated = true)
            } else if (event == Lifecycle.Event.ON_RESUME) {
                audioSessionService.refreshOutputDevicesAndVolume(announceChange = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Reconcile MediaPlayers for every AUDIO track clip that has a playable mediaUri
    val audioClips = remember(state.clips) {
        state.clips.filter { it.trackType == TrackType.AUDIO && !it.mediaUri.isNullOrBlank() }
    }

    LaunchedEffect(audioClips) {
        val activeIds = audioClips.map { it.id }.toSet()
        val removedIds = handles.keys.filter { it !in activeIds }
        removedIds.forEach { id ->
            val removed = handles.remove(id)
            audioSessionService.untrackPlayer(removed?.player)
            removed?.release()
        }

        for (clip in audioClips) {
            val uri = clip.mediaUri ?: continue
            val existing = handles[clip.id]
            if (existing != null && existing.uri == uri) continue
            audioSessionService.untrackPlayer(existing?.player)
            existing?.release()

            val mp = MediaPlayer()
            val handle = AudioTrackHandle(uri = uri, player = mp)
            handles[clip.id] = handle
            try {
                configureMediaPlayerSource(
                    context = context,
                    player = mp,
                    uriString = uri,
                    isVideo = false,
                    audioSessionService = audioSessionService
                )
                mp.setOnPreparedListener { preparedMp ->
                    if (handles[clip.id] !== handle) return@setOnPreparedListener
                    handle.isPrepared = true
                    handle.durationMs = preparedMp.duration.takeIf { it > 0 }?.toLong() ?: Long.MAX_VALUE
                    val curState = latestState
                    val curClip = curState.clips.firstOrNull { it.id == clip.id } ?: clip
                    val vol = computeEffectiveStereoVolume(
                        clip = curClip,
                        isTrackMuted = curState.isTrackMuted(TrackType.AUDIO),
                        playheadMs = curState.currentPlayheadMs,
                        sessionDuckingMultiplier = latestSessionState.duckingGainMultiplier
                    )
                    handle.applyVolume(vol)
                    val activeNow = curState.isPlaying &&
                        !curClip.isHidden &&
                        curState.currentPlayheadMs in curClip.startTimeMs until curClip.endTimeMs
                    if (activeNow) {
                        val pos = computeClipSourcePositionMs(curClip, curState.currentPlayheadMs)
                        if (pos < handle.durationMs - 40L) {
                            seekPlayerSafely(preparedMp, pos, accurate = false)
                            applyPlayerSpeedSafely(preparedMp, curClip.speed, shouldBePlaying = true)
                            try {
                                preparedMp.start()
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
                mp.setOnErrorListener { _, _, _ ->
                    handle.isPrepared = false
                    true
                }
                mp.prepareAsync()
            } catch (_: Exception) {
                audioSessionService.untrackPlayer(mp)
                handle.release()
                handles.remove(clip.id)
            }
        }
    }

    // Synchronize all audio track players with playhead, play state, volume, fades, ducking, and mute
    LaunchedEffect(
        state.isPlaying,
        state.currentPlayheadMs,
        state.clips,
        state.trackStates,
        audioSessionState.duckingGainMultiplier
    ) {
        val isAudioTrackMuted = state.isTrackMuted(TrackType.AUDIO)
        val nowElapsed = SystemClock.elapsedRealtime()
        for (clip in audioClips) {
            val handle = handles[clip.id] ?: continue
            if (!handle.isPrepared) continue
            val mp = handle.player
            val vol = computeEffectiveStereoVolume(
                clip = clip,
                isTrackMuted = isAudioTrackMuted,
                playheadMs = state.currentPlayheadMs,
                sessionDuckingMultiplier = audioSessionState.duckingGainMultiplier
            )
            handle.applyVolume(vol)

            val activeNow = state.isPlaying &&
                !clip.isHidden &&
                state.currentPlayheadMs in clip.startTimeMs until clip.endTimeMs
            val targetPos = computeClipSourcePositionMs(clip, state.currentPlayheadMs)

            try {
                if (activeNow && targetPos < handle.durationMs - 40L) {
                    if (!mp.isPlaying) {
                        seekPlayerSafely(mp, targetPos, accurate = false)
                        applyPlayerSpeedSafely(mp, clip.speed, shouldBePlaying = true)
                        mp.start()
                        handle.lastSyncSeekElapsedMs = nowElapsed
                    } else {
                        applyPlayerSpeedSafely(mp, clip.speed, shouldBePlaying = true)
                        val drift = abs(mp.currentPosition.toLong() - targetPos)
                        if (drift > 420L && (nowElapsed - handle.lastSyncSeekElapsedMs) > 450L) {
                            seekPlayerSafely(mp, targetPos, accurate = false)
                            handle.lastSyncSeekElapsedMs = nowElapsed
                        }
                    }
                } else {
                    if (mp.isPlaying) {
                        mp.pause()
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            handles.values.forEach { h ->
                audioSessionService.untrackPlayer(h.player)
                h.release()
            }
            handles.clear()
            audioSessionService.deactivatePlayback(userInitiated = true)
        }
    }
}

/**
 * Generates a real studio PCM WAV sound effect on device storage so inserted SFX clips
 * produce audible sound immediately during timeline playback without requiring internet.
 */
fun ensureSynthesizedSfxUri(context: Context, sfxName: String): String? {
    return try {
        val slug = sfxName.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "sfx" }
        val dir = File(context.filesDir, "sfx").apply { mkdirs() }
        val outFile = File(dir, "auris_$slug.wav")
        if (!outFile.exists() || outFile.length() < 44L) {
            val sampleRate = 22050
            val durationSec = when {
                slug.contains("click") || slug.contains("pop") || slug.contains("shutter") -> 0.35
                slug.contains("whoosh") || slug.contains("riser") || slug.contains("swipe") -> 1.1
                slug.contains("bass") || slug.contains("drop") || slug.contains("boom") -> 1.3
                else -> 0.9
            }
            val numSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(numSamples)
            val rng = Random(slug.hashCode())
            var lp = 0.0
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate.toDouble()
                val progress = i.toDouble() / numSamples.toDouble()
                val sample = when {
                    slug.contains("whoosh") || slug.contains("swipe") || slug.contains("riser") -> {
                        val env = sin(progress * PI)
                        val noise = rng.nextDouble(-1.0, 1.0)
                        val alpha = 0.04 + 0.25 * env
                        lp += alpha * (noise - lp)
                        val sweepFreq = 160.0 + 480.0 * progress
                        (lp * 0.75 + sin(2.0 * PI * sweepFreq * t) * 0.25) * env
                    }
                    slug.contains("bass") || slug.contains("drop") || slug.contains("boom") -> {
                        val env = exp(-2.8 * progress)
                        val freq = 145.0 * exp(-2.2 * progress) + 38.0
                        sin(2.0 * PI * freq * t) * env
                    }
                    slug.contains("pop") || slug.contains("click") || slug.contains("shutter") -> {
                        val env = exp(-14.0 * progress)
                        val freq = 520.0 + 380.0 * (1.0 - progress)
                        (sin(2.0 * PI * freq * t) * 0.75 + rng.nextDouble(-0.25, 0.25)) * env
                    }
                    else -> {
                        // Warm studio chime / ding
                        val env = exp(-4.2 * progress)
                        (sin(2.0 * PI * 587.33 * t) * 0.55 +
                            sin(2.0 * PI * 880.0 * t) * 0.30 +
                            sin(2.0 * PI * 1174.66 * t) * 0.15) * env
                    }
                }
                val clamped = (sample * 0.85 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[i] = clamped.toShort()
            }
            writeMonoWavFile(outFile, pcm, sampleRate)
        }
        Uri.fromFile(outFile).toString()
    } catch (_: Exception) {
        null
    }
}

private fun writeMonoWavFile(file: File, samples: ShortArray, sampleRate: Int) {
    val dataSize = samples.size * 2
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray(Charsets.US_ASCII))
        putInt(36 + dataSize)
        put("WAVE".toByteArray(Charsets.US_ASCII))
        put("fmt ".toByteArray(Charsets.US_ASCII))
        putInt(16) // PCM chunk size
        putShort(1) // PCM format
        putShort(1) // Mono
        putInt(sampleRate)
        putInt(sampleRate * 2) // Byte rate
        putShort(2) // Block align
        putShort(16) // Bits per sample
        put("data".toByteArray(Charsets.US_ASCII))
        putInt(dataSize)
    }.array()

    val data = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
    for (s in samples) {
        data.putShort(s)
    }

    FileOutputStream(file).use { out ->
        out.write(header)
        out.write(data.array())
    }
}
