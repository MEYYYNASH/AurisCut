package com.example.model

enum class TrackType(val labelEn: String, val labelKm: String) {
    VIDEO("Video", "វីដេអូ"),
    AUDIO("Audio", "សំឡេង"),
    OVERLAY("PIP / Overlay", "ផ្ទាំងលើ"),
    TEXT("Text", "អក្សរ"),
    SUBTITLE("Subtitles", "ចំណងជើងរង"),
    EFFECT("Effects", "បែបផែន")
}

enum class TrackViewMode(val shortLabel: String, val displayLabel: String) {
    ALL("ALL", "All Tracks"),
    VIDEO("VIDEO", "Video"),
    AUDIO("AUDIO", "Audio"),
    TEXT("TEXT", "Text"),
    SUBS("SUBS", "Subtitles");

    fun matchesTrack(trackType: TrackType): Boolean = when (this) {
        ALL -> true
        VIDEO -> trackType == TrackType.VIDEO
        AUDIO -> trackType == TrackType.AUDIO
        TEXT -> trackType == TrackType.TEXT
        SUBS -> trackType == TrackType.SUBTITLE
    }

    companion object {
        fun fromTrackType(trackType: TrackType): TrackViewMode? = when (trackType) {
            TrackType.VIDEO -> VIDEO
            TrackType.AUDIO -> AUDIO
            TrackType.TEXT -> TEXT
            TrackType.SUBTITLE -> SUBS
            TrackType.OVERLAY, TrackType.EFFECT -> null
        }
    }
}

data class TrackHeaderState(
    val isVisible: Boolean = true,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isCollapsed: Boolean = false,
    val heightDp: Float = 52f
)

object TimelineTrackDefaults {
    const val SIDEBAR_MIN_WIDTH_DP = 52f
    const val SIDEBAR_NORMAL_THRESHOLD_DP = 74f
    const val SIDEBAR_EXPANDED_THRESHOLD_DP = 118f
    const val SIDEBAR_MAX_WIDTH_DP = 172f
    const val SIDEBAR_DEFAULT_WIDTH_DP = 86f

    const val TRACK_MIN_HEIGHT_DP = 36f
    const val TRACK_COLLAPSED_HEIGHT_DP = 32f
    const val TRACK_MAX_HEIGHT_DP = 144f

    val defaultOrder: List<TrackType> = listOf(
        TrackType.VIDEO,
        TrackType.AUDIO,
        TrackType.TEXT,
        TrackType.SUBTITLE,
        TrackType.OVERLAY,
        TrackType.EFFECT
    )

    fun defaultHeightDp(trackType: TrackType): Float = when (trackType) {
        TrackType.VIDEO -> 54f
        TrackType.AUDIO -> 54f
        TrackType.TEXT -> 48f
        TrackType.SUBTITLE -> 48f
        TrackType.OVERLAY -> 46f
        TrackType.EFFECT -> 44f
    }

    fun focusedMinHeightDp(trackType: TrackType): Float = when (trackType) {
        TrackType.AUDIO -> 88f
        TrackType.VIDEO -> 80f
        TrackType.TEXT -> 74f
        TrackType.SUBTITLE -> 74f
        else -> 64f
    }

    fun defaultStates(customHeights: Map<TrackType, Float> = emptyMap()): Map<TrackType, TrackHeaderState> =
        defaultOrder.associateWith { track ->
            TrackHeaderState(
                heightDp = (customHeights[track] ?: defaultHeightDp(track))
                    .coerceIn(TRACK_MIN_HEIGHT_DP, TRACK_MAX_HEIGHT_DP)
            )
        }
}

enum class KeyframeInterpolation(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In-Out"),
    CUSTOM_CURVE("Custom Curve")
}

data class KeyframePoint(
    val id: String,
    val timeMs: Long,
    val property: String, // "Position", "Scale", "Rotation", "Opacity", "Volume", "Crop", "Color", "Effects"
    val value: Float,
    val interpolation: KeyframeInterpolation = KeyframeInterpolation.EASE_IN_OUT
)

data class BeatMarker(
    val id: String,
    val timeMs: Long,
    val strength: Float = 0.85f,
    val actionOnBeat: String = "Marker" // "Marker", "Auto Cut", "Flash", "Shake", "Zoom", "Speed Ramp"
)

data class TimelineClip(
    val id: String,
    val trackType: TrackType,
    val title: String,
    val mediaUri: String? = null,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 5000L,
    val trimInMs: Long = 0L,
    val trimOutMs: Long = 5000L,
    val speed: Float = 1.0f,
    val speedRampPreset: String = "None", // "None", "Montage", "Hero", "Bullet", "Jump Cut", "Flash In"
    val preservePitch: Boolean = true,
    val smoothSlowMo: Boolean = false,
    val volume: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val isMuted: Boolean = false,
    val opacity: Float = 1.0f,
    val rotationDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val scale: Float = 1.0f,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val isReversed: Boolean = false,
    val isStabilized: Boolean = false,
    val isLooped: Boolean = false,
    val isLocked: Boolean = false,
    val isHidden: Boolean = false,
    val animationIn: String = "None",
    val animationOut: String = "None",
    val animationCombo: String = "None",
    val transitionAfter: String = "None",
    val transitionDurationMs: Long = 500L,
    // Audio EQ & Voice DSP
    val pitchSemitones: Float = 0f,
    val bassBoostDb: Float = 0f,
    val trebleBoostDb: Float = 0f,
    val eqPreset: String = "Flat", // "Flat", "Bass Boost", "Vocal Clarity", "Cinema Surround", "Lo-Fi Radio", "Podcast"
    val voiceEffect: String = "Natural", // "Natural", "Studio Enhance", "Noise Reduction", "Vocal Isolation", "Echo Hall", "Deep Reverb"
    val stereoBalance: Float = 0f, // -1.0 Left to +1.0 Right
    val audioDucking: Boolean = false,
    val audioNormalized: Boolean = false,
    // Text & Khmer Subtitle Styling
    val textContent: String = "",
    val fontFamilyName: String = "Kantumruy Pro (Khmer)", // "Kantumruy Pro (Khmer)", "Battambang (Khmer)", "Koulen (Khmer)", "Space Grotesk", "Plus Jakarta Sans", "JetBrains Mono"
    val fontSizeSp: Float = 24f,
    val textColorHex: String = "#FFFFFF",
    val strokeColorHex: String = "#000000",
    val strokeWidth: Float = 2f,
    val shadowRadius: Float = 4f,
    val glowIntensity: Float = 0f,
    val backgroundColorHex: String = "#80000000",
    val isKaraokeHighlight: Boolean = false,
    // Mask & Chroma Key & Blend
    val blendMode: String = "Normal", // "Normal", "Screen", "Multiply", "Overlay", "Lighten", "Darken"
    val maskShape: String = "None", // "None", "Circle", "Rectangle", "Linear", "Mirror", "Split"
    val maskFeather: Float = 0.15f,
    val maskInvert: Boolean = false,
    val chromaKeyEnabled: Boolean = false,
    val chromaKeyColorHex: String = "#00FF00",
    val chromaTolerance: Float = 0.35f,
    val chromaEdgeSoftness: Float = 0.2f,
    val chromaSpillRemoval: Float = 0.25f,
    // Keyframes
    val keyframes: List<KeyframePoint> = emptyList()
) {
    val endTimeMs: Long get() = startTimeMs + durationMs
}

data class ColorAdjustmentState(
    val brightness: Float = 0f,      // -1f..1f
    val exposure: Float = 0f,        // -1f..1f
    val contrast: Float = 0f,        // -1f..1f
    val saturation: Float = 0f,      // -1f..1f
    val temperature: Float = 0f,     // -1f..1f (Cool to Warm)
    val tint: Float = 0f,            // -1f..1f
    val highlights: Float = 0f,      // -1f..1f
    val shadows: Float = 0f,         // -1f..1f
    val whites: Float = 0f,          // -1f..1f
    val blacks: Float = 0f,          // -1f..1f
    val sharpen: Float = 0f,         // 0f..1f
    val fade: Float = 0f,            // 0f..1f
    val vibrance: Float = 0f,        // -1f..1f
    val vignette: Float = 0f,        // 0f..1f
    val grain: Float = 0f,           // 0f..1f
    val hueShift: Float = 0f,        // -180f..180f
    val activeCurveChannel: String = "RGB", // "RGB", "Red", "Green", "Blue"
    val activeHslColor: String = "Cyan",
    val lutPreset: String = "None"
)

data class CanvasConfigState(
    val aspectRatio: String = "9:16", // "16:9", "9:16", "1:1", "4:3", "3:4", "21:9", "Custom"
    val socialPreset: String = "TikTok / Reels (9:16)",
    val scaleMode: String = "Fit", // "Fit", "Fill"
    val backgroundType: String = "Blur", // "Solid", "Gradient", "Blur", "Image"
    val backgroundColorHex: String = "#0A0C10",
    val backgroundBlurRadius: Float = 24f,
    val showSafeAreaGuides: Boolean = false
)

enum class EditorBottomSheetType(val titleEn: String, val titleKm: String) {
    NONE("", ""),
    EDIT("Clip Edit & Transform", "កែសម្រួលឃ្លីប"),
    AUDIO("Audio, Beats & Voice Studio", "ស្ទូឌីយោសំឡេង និងចង្វាក់"),
    TEXT("Text & Khmer Typography", "អក្សរ និងពុម្ពអក្សរខ្មែរ"),
    CAPTIONS("Subtitles, SRT & Karaoke", "ចំណងជើងរង និងខារ៉ាអូខេ"),
    OVERLAY("Overlay, PIP, Mask & Chroma", "ផ្ទាំងលើ ម៉ាស់ និងផ្ទៃបៃតង"),
    EFFECTS("Visual Effects Vault", "បែបផែនវីដេអូ"),
    FILTERS("Cinematic Filters", "តម្រងពណ៌"),
    TRANSITION("Clip Transitions", "ចលនាផ្លាស់ប្តូរ"),
    ANIMATION("Keyframes & Clip Motion", "ចលនា និងឃីហ្វ្រេម"),
    CANVAS("Canvas & Social Presets", "ទំហំផ្ទាំង និងបណ្តាញសង្គម"),
    ADJUST("Pro Color Grading & HSL", "កែពណ៌កម្រិតខ្មស់"),
    SPEED("Speed & Curve Ramping", "ល្បឿន និងខ្សែកោងល្បឿន"),
    STICKERS("Stickers & Badges", "ស្ទីគ័រ និងរូបតុបតែង"),
    AI_TOOLS("Smart & AI Studio Tools", "ឧបករណ៍ឆ្លាតវៃ AI"),
    EXPORT("Master Video Export", "នាំចេញវីដេអូ")
}

object AurisCutCatalog {
    val effectCategories = mapOf(
        "Motion" to listOf("Camera Shake", "Kinetic Zoom", "Spin Pulse", "Whip Pan"),
        "Blur" to listOf("Anamorphic Bokeh", "Motion Blur", "Radial Focus", "Tilt-Shift"),
        "Glitch & RGB" to listOf("Chromatic Aberration", "RGB Split", "Digital Glitch", "Datamosh"),
        "Light & Cinematic" to listOf("Anamorphic Lens Flare", "Golden Glow", "Strobe Flash", "Light Leak"),
        "Retro & Film" to listOf("VHS 1998", "35mm Film Grain", "CRT Scanlines", "Pixelation", "Ghosting"),
        "Particles" to listOf("Golden Sparks", "Light Embers", "Cyber Dust", "Rain Drops")
    )

    val filterPresets = listOf(
        "None", "Cinematic", "Film", "Vintage", "Warm", "Cool",
        "Black & White", "Portrait", "Nature", "Night", "Urban", "Moody", "Retro", "Fade"
    )

    val transitionPresets = listOf(
        "None", "Fade", "Dissolve", "Crossfade", "Slide Left", "Slide Right",
        "Zoom In", "Zoom Out", "Motion Blur", "Wipe", "Spin", "Push", "Glitch", "Flash", "Shake", "3D Cube"
    )
}
