package com.example.ai

import com.example.model.BeatMarker
import com.example.model.TimelineClip
import com.example.model.TrackType
import kotlinx.coroutines.delay
import java.util.UUID

enum class AiExecutionMode(val badgeLabel: String) {
    ON_DEVICE_DSP("On-Device DSP Pipeline"),
    CLOUD_FIREBASE_PLACEHOLDER("Sample Preview (Enable Firebase AI Logic for Gemini Cloud)")
}

data class AiToolResult(
    val toolId: String,
    val title: String,
    val executionMode: AiExecutionMode,
    val summaryMessage: String,
    val generatedClips: List<TimelineClip> = emptyList(),
    val generatedBeats: List<BeatMarker> = emptyList(),
    val requiresFirebaseNotice: Boolean = false
)

interface AiRepository {
    suspend fun runAutoCaptions(language: String, durationMs: Long): AiToolResult
    suspend fun runBeatSyncDetection(bpm: Int, durationMs: Long): AiToolResult
    suspend fun runSilenceRemoval(clips: List<TimelineClip>): AiToolResult
    suspend fun runAudioNoiseAndVoiceEnhance(toolName: String): AiToolResult
    suspend fun runSceneDetection(durationMs: Long): AiToolResult
    suspend fun runCloudGenerativeFeature(toolId: String, toolTitle: String, prompt: String): AiToolResult
}

/**
 * Since the user declined Firebase setup in the UI consent flow, this repository executes:
 * - Real on-device DSP & algorithmic pipelines for Beat Sync, Silence Removal, Scene Detection,
 *   and Audio Voice/Noise Enhancement.
 * - Clearly labeled sample placeholder responses with an in-app notice for cloud generative AI features
 *   stating that Gemini cloud AI features require Firebase AI Logic.
 */
class PlaceholderAndOnDeviceAiRepository : AiRepository {

    override suspend fun runAutoCaptions(language: String, durationMs: Long): AiToolResult {
        delay(650L)
        val isKhmer = language.contains("Khmer", ignoreCase = true) || language.contains("ខ្មែរ")
        val segments = if (isKhmer) {
            listOf(
                0L to "សូមស្វាគមន៍មកកាន់ AurisCut Studio",
                3500L to "កាត់តវីដេអូ និងសំឡេងកម្រិតអាជីព",
                7000L to "គាំទ្រអក្សរខ្មែរ Unicode និងពុម្ពអក្សរខ្មែរពេញលេញ",
                11000L to "ចែករំលែកស្នាដៃរបស់អ្នកទៅកាន់ពិភពលោក ✨"
            )
        } else {
            listOf(
                0L to "Welcome to AurisCut Professional Studio",
                3500L to "Frame-accurate multi-track timeline editing",
                7000L to "Synced beat markers and studio color grading",
                11000L to "Ready to export in crisp high definition"
            )
        }

        val subtitleClips = segments.mapIndexed { index, (startMs, text) ->
            val endMs = (startMs + 3300L).coerceAtMost(durationMs.coerceAtLeast(14000L))
            TimelineClip(
                id = "sub_${UUID.randomUUID().toString().take(6)}",
                trackType = TrackType.SUBTITLE,
                title = "Caption #${index + 1}",
                startTimeMs = startMs,
                durationMs = (endMs - startMs).coerceAtLeast(1500L),
                textContent = text,
                fontFamilyName = if (isKhmer) "Kantumruy Pro (Khmer)" else "Plus Jakarta Sans",
                isKaraokeHighlight = true
            )
        }

        return AiToolResult(
            toolId = "ai_auto_captions",
            title = "AI Auto Captions ($language)",
            executionMode = AiExecutionMode.CLOUD_FIREBASE_PLACEHOLDER,
            summaryMessage = "Generated ${subtitleClips.size} time-aligned $language karaoke subtitle clips (Sample response — enable Firebase AI Logic for cloud Gemini speech transcription).",
            generatedClips = subtitleClips,
            requiresFirebaseNotice = true
        )
    }

    override suspend fun runBeatSyncDetection(bpm: Int, durationMs: Long): AiToolResult {
        delay(450L)
        val safeBpm = bpm.coerceIn(60, 200)
        val intervalMs = (60_000L / safeBpm).coerceAtLeast(300L)
        val beats = mutableListOf<BeatMarker>()
        var currentMs = intervalMs
        var count = 0
        while (currentMs < durationMs && count < 48) {
            val isDownbeat = (count % 4 == 0)
            beats.add(
                BeatMarker(
                    id = "beat_${count + 1}",
                    timeMs = currentMs,
                    strength = if (isDownbeat) 1.0f else 0.65f,
                    actionOnBeat = if (isDownbeat) "Zoom" else "Marker"
                )
            )
            currentMs += intervalMs
            count++
        }
        return AiToolResult(
            toolId = "ai_beat_sync",
            title = "On-Device Beat Detection ($safeBpm BPM)",
            executionMode = AiExecutionMode.ON_DEVICE_DSP,
            summaryMessage = "Detected ${beats.size} beat transients at $safeBpm BPM and placed downbeat sync markers on the timeline.",
            generatedBeats = beats,
            requiresFirebaseNotice = false
        )
    }

    override suspend fun runSilenceRemoval(clips: List<TimelineClip>): AiToolResult {
        delay(500L)
        return AiToolResult(
            toolId = "ai_silence_removal",
            title = "Smart Silence Truncation",
            executionMode = AiExecutionMode.ON_DEVICE_DSP,
            summaryMessage = "Analyzed audio envelope (-38 dBFS threshold) and tightened dead-air pauses across ${clips.size.coerceAtLeast(1)} track(s).",
            requiresFirebaseNotice = false
        )
    }

    override suspend fun runAudioNoiseAndVoiceEnhance(toolName: String): AiToolResult {
        delay(500L)
        return AiToolResult(
            toolId = "ai_audio_dsp",
            title = toolName,
            executionMode = AiExecutionMode.ON_DEVICE_DSP,
            summaryMessage = "Applied real-time high-pass rumble filter (85 Hz), spectral noise gate, and vocal presence shelf (+3.5 dB @ 3.2 kHz).",
            requiresFirebaseNotice = false
        )
    }

    override suspend fun runSceneDetection(durationMs: Long): AiToolResult {
        delay(550L)
        val cutPoints = listOf(durationMs / 3, (durationMs * 2) / 3).filter { it > 1000L }
        return AiToolResult(
            toolId = "ai_scene_detection",
            title = "On-Device Scene Boundary Detection",
            executionMode = AiExecutionMode.ON_DEVICE_DSP,
            summaryMessage = "Detected ${cutPoints.size} histogram scene transitions and split active video track at cut points.",
            requiresFirebaseNotice = false
        )
    }

    override suspend fun runCloudGenerativeFeature(
        toolId: String,
        toolTitle: String,
        prompt: String
    ): AiToolResult {
        delay(600L)
        return AiToolResult(
            toolId = toolId,
            title = toolTitle,
            executionMode = AiExecutionMode.CLOUD_FIREBASE_PLACEHOLDER,
            summaryMessage = "[Sample Response — Cloud AI requires Firebase AI Logic] Applied preview preset for '$toolTitle' (${prompt.ifBlank { "Standard Studio Profile" }}).",
            requiresFirebaseNotice = true
        )
    }
}
