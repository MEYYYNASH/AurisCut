package com.example.media

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference
import java.util.concurrent.CopyOnWriteArrayList

enum class AudioOutputRouteType(val defaultLabel: String, val priorityRank: Int) {
    USB_AUDIO("USB Audio", 400),
    WIRED_HEADSET("Headphones", 350),
    BLUETOOTH("Bluetooth", 300),
    HDMI_EXTERNAL("External Audio", 250),
    SPEAKER("Speaker", 100),
    OTHER("Audio Output", 50)
}

data class AudioOutputDeviceInfo(
    val id: Int,
    val name: String,
    val routeType: AudioOutputRouteType,
    val isBuiltIn: Boolean = false
)

enum class AudioFocusState {
    IDLE,
    GRANTED,
    DUCKED,
    LOST_TRANSIENT,
    LOST
}

enum class AudioSessionMode {
    IDLE,
    PLAYBACK,
    RECORDING
}

data class AudioSessionState(
    val focusState: AudioFocusState = AudioFocusState.IDLE,
    val sessionMode: AudioSessionMode = AudioSessionMode.IDLE,
    val activeRoute: AudioOutputDeviceInfo = AudioOutputDeviceInfo(
        id = -1,
        name = "Speaker",
        routeType = AudioOutputRouteType.SPEAKER,
        isBuiltIn = true
    ),
    val availableOutputs: List<AudioOutputDeviceInfo> = emptyList(),
    val preferredOutputDeviceId: Int? = null,
    val duckingGainMultiplier: Float = 1.0f,
    val mediaVolumePercent: Int = 100,
    val isSystemMediaMuted: Boolean = false,
    val lastRouteEventMessage: String? = null
)

data class AudioFocusTransition(
    val nextState: AudioFocusState,
    val duckingGainMultiplier: Float,
    val shouldPausePlayback: Boolean,
    val shouldResumePlayback: Boolean,
    val nextResumeOnFocusGain: Boolean
)

/**
 * Pure-Kotlin helper classifying Android [AudioDeviceInfo] types into media playback routes.
 * Returns null for non-media outputs (e.g., phone earpiece or telephony voice channel) so media
 * audio never gets routed to a quiet call earpiece.
 */
fun resolveMediaOutputRouteType(deviceType: Int): AudioOutputRouteType? {
    return when (deviceType) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE -> AudioOutputRouteType.SPEAKER

        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> AudioOutputRouteType.WIRED_HEADSET

        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_USB_ACCESSORY,
        AudioDeviceInfo.TYPE_USB_HEADSET -> AudioOutputRouteType.USB_AUDIO

        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_HEARING_AID -> AudioOutputRouteType.BLUETOOTH

        AudioDeviceInfo.TYPE_HDMI,
        AudioDeviceInfo.TYPE_HDMI_ARC,
        AudioDeviceInfo.TYPE_LINE_ANALOG,
        AudioDeviceInfo.TYPE_LINE_DIGITAL,
        AudioDeviceInfo.TYPE_AUX_LINE,
        AudioDeviceInfo.TYPE_DOCK -> AudioOutputRouteType.HDMI_EXTERNAL

        else -> {
            // Android 12+ BLE Audio & HDMI eARC types
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    (deviceType == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        deviceType == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
                        deviceType == AudioDeviceInfo.TYPE_BLE_BROADCAST) -> AudioOutputRouteType.BLUETOOTH
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    deviceType == AudioDeviceInfo.TYPE_HDMI_EARC -> AudioOutputRouteType.HDMI_EXTERNAL
                else -> null
            }
        }
    }
}

/**
 * Pure-Kotlin route selection policy: respects user-selected preferred output if still connected,
 * otherwise selects the highest-priority connected media output (USB > Wired > Bluetooth > HDMI > Speaker).
 */
fun selectBestMediaOutputDevice(
    availableOutputs: List<AudioOutputDeviceInfo>,
    preferredDeviceId: Int?
): AudioOutputDeviceInfo {
    if (availableOutputs.isEmpty()) {
        return AudioOutputDeviceInfo(
            id = -1,
            name = "Speaker",
            routeType = AudioOutputRouteType.SPEAKER,
            isBuiltIn = true
        )
    }
    if (preferredDeviceId != null) {
        availableOutputs.firstOrNull { it.id == preferredDeviceId }?.let { return it }
    }
    return availableOutputs.maxByOrNull { it.routeType.priorityRank } ?: availableOutputs.first()
}

/**
 * Pure-Kotlin state machine for Android AudioFocus transitions (gain, duck, transient loss, permanent loss).
 */
fun computeAudioFocusTransition(
    currentState: AudioFocusState,
    isCurrentlyPlaying: Boolean,
    resumeOnFocusGain: Boolean,
    focusChange: Int
): AudioFocusTransition {
    return when (focusChange) {
        AudioManager.AUDIOFOCUS_GAIN,
        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT,
        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK -> AudioFocusTransition(
            nextState = AudioFocusState.GRANTED,
            duckingGainMultiplier = 1.0f,
            shouldPausePlayback = false,
            shouldResumePlayback = resumeOnFocusGain && currentState == AudioFocusState.LOST_TRANSIENT,
            nextResumeOnFocusGain = false
        )

        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> AudioFocusTransition(
            nextState = AudioFocusState.DUCKED,
            duckingGainMultiplier = 0.25f,
            shouldPausePlayback = false,
            shouldResumePlayback = false,
            nextResumeOnFocusGain = resumeOnFocusGain
        )

        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> AudioFocusTransition(
            nextState = AudioFocusState.LOST_TRANSIENT,
            duckingGainMultiplier = 1.0f,
            shouldPausePlayback = isCurrentlyPlaying,
            shouldResumePlayback = false,
            nextResumeOnFocusGain = isCurrentlyPlaying || resumeOnFocusGain
        )

        AudioManager.AUDIOFOCUS_LOSS -> AudioFocusTransition(
            nextState = AudioFocusState.LOST,
            duckingGainMultiplier = 1.0f,
            shouldPausePlayback = isCurrentlyPlaying,
            shouldResumePlayback = false,
            nextResumeOnFocusGain = false
        )

        else -> AudioFocusTransition(
            nextState = currentState,
            duckingGainMultiplier = if (currentState == AudioFocusState.DUCKED) 0.25f else 1.0f,
            shouldPausePlayback = false,
            shouldResumePlayback = false,
            nextResumeOnFocusGain = resumeOnFocusGain
        )
    }
}

/**
 * Dedicated AudioSession service managing Android AudioManager focus, output routing,
 * becoming-noisy disconnect handling, media volume telemetry, and MediaPlayer route binding.
 */
class AudioSessionService(context: Context) {

    private val appContext: Context = context.applicationContext
    private val audioManager: AudioManager? =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(AudioSessionState())
    val state: StateFlow<AudioSessionState> = _state.asStateFlow()

    private val trackedPlayers = CopyOnWriteArrayList<WeakReference<MediaPlayer>>()
    private var deviceInfoById: Map<Int, AudioDeviceInfo> = emptyMap()

    private var activeFocusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain: Boolean = false
    private var playbackActiveProvider: () -> Boolean = { false }
    private var onPausePlayback: () -> Unit = {}
    private var onResumePlayback: () -> Unit = {}
    private var isReleased: Boolean = false
    private var isReceiverRegistered: Boolean = false

    val videoAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
        .build()

    val musicAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    val speechAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        mainHandler.post {
            if (isReleased) return@post
            val current = _state.value
            val transition = computeAudioFocusTransition(
                currentState = current.focusState,
                isCurrentlyPlaying = playbackActiveProvider(),
                resumeOnFocusGain = resumeOnFocusGain,
                focusChange = change
            )
            resumeOnFocusGain = transition.nextResumeOnFocusGain
            _state.value = current.copy(
                focusState = transition.nextState,
                duckingGainMultiplier = transition.duckingGainMultiplier,
                lastRouteEventMessage = when (transition.nextState) {
                    AudioFocusState.DUCKED -> "Audio ducked for system notification"
                    AudioFocusState.LOST_TRANSIENT -> "Playback paused for audio interruption"
                    AudioFocusState.LOST -> "Audio focus taken by another app"
                    else -> current.lastRouteEventMessage
                }
            )
            if (transition.shouldPausePlayback) {
                onPausePlayback()
            } else if (transition.shouldResumePlayback) {
                onResumePlayback()
            }
        }
    }

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            refreshOutputDevicesAndVolume(announceChange = true)
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            refreshOutputDevicesAndVolume(announceChange = true)
        }
    }

    private val systemAudioReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (isReleased || intent == null) return
            when (intent.action) {
                AudioManager.ACTION_AUDIO_BECOMING_NOISY -> {
                    if (playbackActiveProvider()) {
                        resumeOnFocusGain = false
                        _state.value = _state.value.copy(
                            lastRouteEventMessage = "Audio output disconnected — playback paused"
                        )
                        onPausePlayback()
                    }
                    refreshOutputDevicesAndVolume(announceChange = false)
                }
                "android.media.VOLUME_CHANGED_ACTION",
                AudioManager.ACTION_HEADSET_PLUG -> {
                    refreshOutputDevicesAndVolume(announceChange = false)
                }
            }
        }
    }

    init {
        registerSystemCallbacks()
        refreshOutputDevicesAndVolume(announceChange = false)
    }

    fun bindPlaybackCallbacks(
        isPlayingProvider: () -> Boolean,
        onPause: () -> Unit,
        onResume: () -> Unit
    ) {
        playbackActiveProvider = isPlayingProvider
        onPausePlayback = onPause
        onResumePlayback = onResume
    }

    /**
     * Activates the audio session for media playback:
     * - Normalizes AudioManager mode to MODE_NORMAL so output never gets trapped in the earpiece
     * - Requests AUDIOFOCUS_GAIN with USAGE_MEDIA attributes
     * - Refreshes connected output devices and system media volume
     */
    fun activateForPlayback(): Boolean {
        if (isReleased) return false
        val am = audioManager ?: return true
        normalizeRoutingForMediaPlayback(am)
        refreshOutputDevicesAndVolume(announceChange = false)

        val granted = requestFocusInternal(
            am = am,
            focusGain = AudioManager.AUDIOFOCUS_GAIN,
            attrs = videoAudioAttributes
        )
        _state.value = _state.value.copy(
            sessionMode = AudioSessionMode.PLAYBACK,
            focusState = if (granted) AudioFocusState.GRANTED else AudioFocusState.IDLE,
            duckingGainMultiplier = 1.0f
        )
        applyPreferredRouteToAllTrackedPlayers()
        return granted
    }

    /**
     * Deactivates playback audio focus when playback stops or pauses.
     */
    fun deactivatePlayback(userInitiated: Boolean) {
        if (isReleased) return
        if (userInitiated) {
            resumeOnFocusGain = false
        }
        // Only abandon focus if we aren't holding transient-loss resume state
        if (userInitiated || _state.value.focusState != AudioFocusState.LOST_TRANSIENT) {
            abandonFocusInternal()
            _state.value = _state.value.copy(
                sessionMode = AudioSessionMode.IDLE,
                focusState = AudioFocusState.IDLE,
                duckingGainMultiplier = 1.0f
            )
        }
    }

    /**
     * Activates exclusive audio focus while recording a studio voiceover so other media apps pause.
     */
    fun activateForRecording(): Boolean {
        if (isReleased) return false
        val am = audioManager ?: return true
        resumeOnFocusGain = false
        val granted = requestFocusInternal(
            am = am,
            focusGain = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE,
            attrs = speechAudioAttributes
        )
        _state.value = _state.value.copy(
            sessionMode = AudioSessionMode.RECORDING,
            focusState = if (granted) AudioFocusState.GRANTED else AudioFocusState.IDLE,
            duckingGainMultiplier = 1.0f
        )
        return granted
    }

    fun deactivateRecording() {
        if (isReleased) return
        abandonFocusInternal()
        audioManager?.let { normalizeRoutingForMediaPlayback(it) }
        _state.value = _state.value.copy(
            sessionMode = AudioSessionMode.IDLE,
            focusState = AudioFocusState.IDLE,
            duckingGainMultiplier = 1.0f
        )
    }

    /**
     * Configures a MediaPlayer with consistent USAGE_MEDIA AudioAttributes and preferred output routing,
     * and tracks it weakly so live route switches apply automatically.
     */
    fun configureAndTrackPlayer(player: MediaPlayer, isVideo: Boolean) {
        if (isReleased) return
        try {
            player.setAudioAttributes(if (isVideo) videoAudioAttributes else musicAudioAttributes)
            applyPreferredRouteToPlayer(player)
        } catch (_: Exception) {
        }
        cleanupDeadPlayers()
        if (trackedPlayers.none { it.get() === player }) {
            trackedPlayers.add(WeakReference(player))
        }
    }

    fun untrackPlayer(player: MediaPlayer?) {
        if (player == null) return
        trackedPlayers.removeAll { ref ->
            val p = ref.get()
            p == null || p === player
        }
    }

    /**
     * Selects a specific output device by Android AudioDeviceInfo id, or null for Automatic best routing.
     */
    fun selectPreferredOutputDevice(deviceId: Int?) {
        val current = _state.value
        val nextActive = selectBestMediaOutputDevice(current.availableOutputs, deviceId)
        val label = if (deviceId == null) {
            "Audio route: Automatic (${nextActive.name})"
        } else {
            "Audio routed to ${nextActive.name}"
        }
        _state.value = current.copy(
            preferredOutputDeviceId = deviceId,
            activeRoute = nextActive,
            lastRouteEventMessage = label
        )
        applyPreferredRouteToAllTrackedPlayers()
    }

    /**
     * Raises system STREAM_MUSIC volume to a comfortable audible level (50%) when the device is muted,
     * showing the standard Android system volume HUD.
     */
    fun ensureAudibleMediaVolume() {
        val am = audioManager ?: return
        try {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (curVol <= 0) {
                val target = (maxVol * 0.55f).toInt().coerceIn(1, maxVol)
                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, AudioManager.FLAG_SHOW_UI)
            } else {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            }
            refreshOutputDevicesAndVolume(announceChange = false)
        } catch (_: Exception) {
        }
    }

    fun clearRouteEventMessage() {
        _state.value = _state.value.copy(lastRouteEventMessage = null)
    }

    fun refreshOutputDevicesAndVolume(announceChange: Boolean = false) {
        val am = audioManager ?: return
        try {
            val rawDevices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            val mapped = mutableListOf<AudioOutputDeviceInfo>()
            val lookup = mutableMapOf<Int, AudioDeviceInfo>()

            for (dev in rawDevices) {
                val routeType = resolveMediaOutputRouteType(dev.type) ?: continue
                lookup[dev.id] = dev
                val rawName = dev.productName?.toString()?.trim().orEmpty()
                val displayName = when {
                    routeType == AudioOutputRouteType.SPEAKER -> "Phone Speaker"
                    rawName.isNotBlank() && !rawName.equals(Build.MODEL, ignoreCase = true) -> rawName
                    else -> routeType.defaultLabel
                }
                mapped.add(
                    AudioOutputDeviceInfo(
                        id = dev.id,
                        name = displayName,
                        routeType = routeType,
                        isBuiltIn = routeType == AudioOutputRouteType.SPEAKER
                    )
                )
            }

            deviceInfoById = lookup
            val distinctDevices = mapped
                .sortedByDescending { it.routeType.priorityRank }
                .distinctBy { "${it.routeType.name}:${it.name}" }

            val current = _state.value
            val validPreferredId = current.preferredOutputDeviceId?.takeIf { id ->
                distinctDevices.any { it.id == id }
            }
            val activeRoute = selectBestMediaOutputDevice(distinctDevices, validPreferredId)

            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, maxVol)
            val volPct = ((curVol.toFloat() / maxVol.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val isStreamMuted = curVol == 0 ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && am.isStreamMute(AudioManager.STREAM_MUSIC))

            val routeChanged = announceChange && activeRoute.id != current.activeRoute.id
            _state.value = current.copy(
                activeRoute = activeRoute,
                availableOutputs = distinctDevices,
                preferredOutputDeviceId = validPreferredId,
                mediaVolumePercent = volPct,
                isSystemMediaMuted = isStreamMuted,
                lastRouteEventMessage = if (routeChanged) {
                    "Audio output: ${activeRoute.name}"
                } else {
                    current.lastRouteEventMessage
                }
            )
            applyPreferredRouteToAllTrackedPlayers()
        } catch (_: Exception) {
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        abandonFocusInternal()
        trackedPlayers.clear()
        try {
            audioManager?.unregisterAudioDeviceCallback(audioDeviceCallback)
        } catch (_: Exception) {
        }
        if (isReceiverRegistered) {
            try {
                appContext.unregisterReceiver(systemAudioReceiver)
            } catch (_: Exception) {
            }
            isReceiverRegistered = false
        }
    }

    private fun normalizeRoutingForMediaPlayback(am: AudioManager) {
        try {
            if (am.mode != AudioManager.MODE_NORMAL) {
                am.mode = AudioManager.MODE_NORMAL
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.communicationDevice != null) {
                    am.clearCommunicationDevice()
                }
            } else {
                @Suppress("DEPRECATION")
                if (am.isBluetoothScoOn) {
                    am.stopBluetoothSco()
                    am.isBluetoothScoOn = false
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun requestFocusInternal(
        am: AudioManager,
        focusGain: Int,
        attrs: AudioAttributes
    ): Boolean {
        return try {
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val request = AudioFocusRequest.Builder(focusGain)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setWillPauseWhenDucked(false)
                    .setOnAudioFocusChangeListener(focusChangeListener, mainHandler)
                    .build()
                activeFocusRequest = request
                am.requestAudioFocus(request)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(focusChangeListener, AudioManager.STREAM_MUSIC, focusGain)
            }
            result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } catch (_: Exception) {
            true
        }
    }

    private fun abandonFocusInternal() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                activeFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (_: Exception) {
        }
    }

    private fun applyPreferredRouteToAllTrackedPlayers() {
        cleanupDeadPlayers()
        trackedPlayers.forEach { ref ->
            ref.get()?.let { applyPreferredRouteToPlayer(it) }
        }
    }

    private fun applyPreferredRouteToPlayer(player: MediaPlayer) {
        try {
            val preferredId = _state.value.preferredOutputDeviceId
            val targetDevice = preferredId?.let { deviceInfoById[it] }
            // Passing null resets to Android automatic best media route (Bluetooth/Headphones/Speaker)
            player.preferredDevice = targetDevice
        } catch (_: Exception) {
        }
    }

    private fun cleanupDeadPlayers() {
        trackedPlayers.removeAll { it.get() == null }
    }

    private fun registerSystemCallbacks() {
        try {
            audioManager?.registerAudioDeviceCallback(audioDeviceCallback, mainHandler)
        } catch (_: Exception) {
        }
        try {
            val filter = IntentFilter().apply {
                addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                addAction("android.media.VOLUME_CHANGED_ACTION")
                addAction(AudioManager.ACTION_HEADSET_PLUG)
            }
            ContextCompat.registerReceiver(
                appContext,
                systemAudioReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            isReceiverRegistered = true
        } catch (_: Exception) {
        }
    }
}
