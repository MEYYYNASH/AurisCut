package com.example

import android.media.AudioDeviceInfo
import android.media.AudioManager
import com.example.media.AudioFocusState
import com.example.media.AudioOutputDeviceInfo
import com.example.media.AudioOutputRouteType
import com.example.media.computeAudioFocusTransition
import com.example.media.computeClipSourcePositionMs
import com.example.media.computeEffectiveStereoVolume
import com.example.media.hasAudioExtension
import com.example.media.hasVideoExtension
import com.example.media.resolveMediaOutputRouteType
import com.example.media.selectBestMediaOutputDevice
import com.example.model.TimelineClip
import com.example.model.TrackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioMediaPlaybackTest {

    @Test
    fun sourcePosition_respectsTrimInAndSpeed() {
        val clip = TimelineClip(
            id = "v1",
            trackType = TrackType.VIDEO,
            title = "Split B",
            startTimeMs = 4000L,
            durationMs = 6000L,
            trimInMs = 2500L,
            speed = 2.0f
        )
        assertEquals(5500L, computeClipSourcePositionMs(clip, playheadMs = 5500L))
        assertEquals(2500L, computeClipSourcePositionMs(clip, playheadMs = 1000L))
    }

    @Test
    fun effectiveVolume_handlesMuteFadeStereoBalanceAndDucking() {
        val clip = TimelineClip(
            id = "a1",
            trackType = TrackType.AUDIO,
            title = "Music",
            startTimeMs = 1000L,
            durationMs = 10_000L,
            volume = 1.0f,
            fadeInMs = 1000L,
            fadeOutMs = 1000L,
            stereoBalance = 0f
        )
        val muted = computeEffectiveStereoVolume(clip, isTrackMuted = true, playheadMs = 5000L)
        assertEquals(0f, muted.left, 0.001f)
        assertEquals(0f, muted.right, 0.001f)

        val fadeIn = computeEffectiveStereoVolume(clip, isTrackMuted = false, playheadMs = 1500L)
        assertEquals(0.5f, fadeIn.left, 0.01f)
        assertEquals(0.5f, fadeIn.right, 0.01f)

        val mid = computeEffectiveStereoVolume(clip, isTrackMuted = false, playheadMs = 5000L)
        assertEquals(1.0f, mid.left, 0.001f)
        assertEquals(1.0f, mid.right, 0.001f)

        // Session ducking multiplier (0.25x during transient-can-duck focus loss)
        val ducked = computeEffectiveStereoVolume(
            clip = clip,
            isTrackMuted = false,
            playheadMs = 5000L,
            sessionDuckingMultiplier = 0.25f
        )
        assertEquals(0.25f, ducked.left, 0.001f)
        assertEquals(0.25f, ducked.right, 0.001f)

        val fadeOut = computeEffectiveStereoVolume(clip, isTrackMuted = false, playheadMs = 10_500L)
        assertEquals(0.5f, fadeOut.left, 0.01f)
        assertEquals(0.5f, fadeOut.right, 0.01f)

        val panRight = computeEffectiveStereoVolume(
            clip.copy(stereoBalance = 1.0f),
            isTrackMuted = false,
            playheadMs = 5000L
        )
        assertEquals(0f, panRight.left, 0.001f)
        assertEquals(1.0f, panRight.right, 0.001f)

        val boosted = computeEffectiveStereoVolume(
            clip.copy(volume = 1.6f),
            isTrackMuted = false,
            playheadMs = 5000L
        )
        assertEquals(1.0f, boosted.left, 0.001f)
        assertTrue(boosted.boostGainMb > 0)
    }

    @Test
    fun extensionDetectors_classifyCommonMediaFormats() {
        assertTrue(hasVideoExtension("content://media/external/video/clip_01.MP4"))
        assertTrue(hasVideoExtension("camera_recording.mov?foo=1"))
        assertFalse(hasVideoExtension("photo.jpg"))
        assertTrue(hasAudioExtension("file:///data/user/0/app/files/voiceovers/vo_123.m4a"))
        assertTrue(hasAudioExtension("bgm_track.mp3"))
        assertFalse(hasAudioExtension("clip.mp4"))
    }

    @Test
    fun audioSessionRouteClassification_excludesEarpieceAndRanksMediaRoutes() {
        // Call earpiece must NOT be chosen as media playback route
        assertNull(resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE))
        assertNull(resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_TELEPHONY))

        assertEquals(AudioOutputRouteType.SPEAKER, resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
        assertEquals(AudioOutputRouteType.WIRED_HEADSET, resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
        assertEquals(AudioOutputRouteType.BLUETOOTH, resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
        assertEquals(AudioOutputRouteType.USB_AUDIO, resolveMediaOutputRouteType(AudioDeviceInfo.TYPE_USB_HEADSET))

        val speaker = AudioOutputDeviceInfo(1, "Phone Speaker", AudioOutputRouteType.SPEAKER, isBuiltIn = true)
        val bt = AudioOutputDeviceInfo(2, "Galaxy Buds", AudioOutputRouteType.BLUETOOTH)
        val usb = AudioOutputDeviceInfo(3, "USB-C DAC", AudioOutputRouteType.USB_AUDIO)

        // Automatic mode prefers USB > Wired > Bluetooth > Speaker
        assertEquals(usb, selectBestMediaOutputDevice(listOf(speaker, bt, usb), preferredDeviceId = null))
        assertEquals(bt, selectBestMediaOutputDevice(listOf(speaker, bt), preferredDeviceId = null))

        // Explicit user preference overrides priority if device is connected
        assertEquals(speaker, selectBestMediaOutputDevice(listOf(speaker, bt, usb), preferredDeviceId = 1))

        // Disconnected preferred device falls back cleanly to best available route
        assertEquals(bt, selectBestMediaOutputDevice(listOf(speaker, bt), preferredDeviceId = 999))
    }

    @Test
    fun audioFocusStateMachine_handlesDuckingTransientLossAndResume() {
        // Duck on AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK without pausing playback
        val duck = computeAudioFocusTransition(
            currentState = AudioFocusState.GRANTED,
            isCurrentlyPlaying = true,
            resumeOnFocusGain = false,
            focusChange = AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
        )
        assertEquals(AudioFocusState.DUCKED, duck.nextState)
        assertEquals(0.25f, duck.duckingGainMultiplier, 0.001f)
        assertFalse(duck.shouldPausePlayback)

        // Transient interruption pauses and remembers to auto-resume
        val transientLoss = computeAudioFocusTransition(
            currentState = AudioFocusState.GRANTED,
            isCurrentlyPlaying = true,
            resumeOnFocusGain = false,
            focusChange = AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
        )
        assertEquals(AudioFocusState.LOST_TRANSIENT, transientLoss.nextState)
        assertTrue(transientLoss.shouldPausePlayback)
        assertTrue(transientLoss.nextResumeOnFocusGain)

        // Regaining focus after transient loss resumes playback and restores full gain
        val regain = computeAudioFocusTransition(
            currentState = transientLoss.nextState,
            isCurrentlyPlaying = false,
            resumeOnFocusGain = transientLoss.nextResumeOnFocusGain,
            focusChange = AudioManager.AUDIOFOCUS_GAIN
        )
        assertEquals(AudioFocusState.GRANTED, regain.nextState)
        assertEquals(1.0f, regain.duckingGainMultiplier, 0.001f)
        assertTrue(regain.shouldResumePlayback)
        assertFalse(regain.nextResumeOnFocusGain)

        // Permanent loss pauses and does NOT auto-resume
        val permanentLoss = computeAudioFocusTransition(
            currentState = AudioFocusState.GRANTED,
            isCurrentlyPlaying = true,
            resumeOnFocusGain = false,
            focusChange = AudioManager.AUDIOFOCUS_LOSS
        )
        assertEquals(AudioFocusState.LOST, permanentLoss.nextState)
        assertTrue(permanentLoss.shouldPausePlayback)
        assertFalse(permanentLoss.nextResumeOnFocusGain)
    }
}
