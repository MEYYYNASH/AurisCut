package com.example.model

import com.example.R

enum class TrackType(val labelEn: String, val labelKm: String) {
    VIDEO("Video", "វីដេអូ"),
    AUDIO("Audio", "សំឡេង"),
    OVERLAY("PIP / Overlay", "ផ្ទាំងលើ"),
    TEXT("Text", "អក្សរ"),
    SUBTITLE("Subtitles", "ចំណងជើងរង"),
    EFFECT("Effects", "បែបផែន")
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
    ADJUST("Pro Color Grading & HSL", "កែពណ៌កម្រិតខ្ពស់"),
    SPEED("Speed & Curve Ramping", "ល្បឿន និងខ្សែកោងល្បឿន"),
    STICKERS("Stickers & Khmer Badges", "ស្ទីគ័រ និងរូបតុបតែង"),
    AI_TOOLS("Smart & AI Studio Tools", "ឧបករណ៍ឆ្លាតវៃ AI"),
    EXPORT("Master Video Export", "នាំចេញវីដេអូ")
}

data class VideoTemplateItem(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val category: String, // "Trending", "Cinematic", "Khmer New Year", "Water Festival", "Pchum Ben", "Khmer Wedding", "Reels"
    val aspectRatio: String,
    val durationLabel: String,
    val clipCount: Int,
    val drawableResId: Int,
    val filterPreset: String,
    val defaultTextOverlay: String,
    val defaultFontName: String,
    val bpm: Int
)

object AurisCutCatalog {
    val templates = listOf(
        VideoTemplateItem(
            id = "tpl_trending_velocity",
            titleEn = "Velocity Beat Drop",
            titleKm = "ចង្វាក់ភ្លេងសម័យថ្មី",
            category = "Trending",
            aspectRatio = "9:16",
            durationLabel = "00:15",
            clipCount = 6,
            drawableResId = R.drawable.img_template_trending_1795814473383,
            filterPreset = "Urban",
            defaultTextOverlay = "FEEL THE RHYTHM ⚡",
            defaultFontName = "Space Grotesk",
            bpm = 128
        ),
        VideoTemplateItem(
            id = "tpl_cinematic_angkor",
            titleEn = "Angkor Golden Twilight",
            titleKm = "សម្រស់អង្គរពេលថ្ងៃលិច",
            category = "Cinematic",
            aspectRatio = "16:9",
            durationLabel = "00:24",
            clipCount = 5,
            drawableResId = R.drawable.img_template_cinematic_1795814474174,
            filterPreset = "Cinematic",
            defaultTextOverlay = "ដែនដីសុវណ្ណភូមិ • អង្គរវត្ត",
            defaultFontName = "Koulen (Khmer)",
            bpm = 96
        ),
        VideoTemplateItem(
            id = "tpl_water_festival",
            titleEn = "Bon Om Touk Royal Regatta",
            titleKm = "ពិធីបុណ្យអុំទូក បណ្តែតប្រទីប",
            category = "Water Festival",
            aspectRatio = "9:16",
            durationLabel = "00:18",
            clipCount = 4,
            drawableResId = R.drawable.img_template_khmer_festival_1795814475129,
            filterPreset = "Warm",
            defaultTextOverlay = "សួស្តីពិធីបុណ្យអុំទូក 🛶✨",
            defaultFontName = "Kantumruy Pro (Khmer)",
            bpm = 115
        ),
        VideoTemplateItem(
            id = "tpl_khmer_new_year",
            titleEn = "Choul Chnam Thmey Celebration",
            titleKm = "សួស្តីឆ្នាំថ្មី ប្រពៃណីជាតិខ្មែរ",
            category = "Khmer New Year",
            aspectRatio = "9:16",
            durationLabel = "00:20",
            clipCount = 5,
            drawableResId = R.drawable.img_template_khmer_festival_1795814475129,
            filterPreset = "Vintage",
            defaultTextOverlay = "សិរីសួស្តី ជ័យមង្គល ឆ្នាំថ្មី",
            defaultFontName = "Koulen (Khmer)",
            bpm = 120
        ),
        VideoTemplateItem(
            id = "tpl_pchum_ben",
            titleEn = "Pchum Ben Heritage Pagoda",
            titleKm = "ពិធីបុណ្យភ្ជុំបិណ្ឌ ប្រពៃណីខ្មែរ",
            category = "Pchum Ben",
            aspectRatio = "4:3",
            durationLabel = "00:22",
            clipCount = 4,
            drawableResId = R.drawable.img_template_cinematic_1795814474174,
            filterPreset = "Film",
            defaultTextOverlay = "បុណ្យភ្ជុំបិណ្ឌ • សេចក្តីកតញ្ញូ",
            defaultFontName = "Battambang (Khmer)",
            bpm = 88
        ),
        VideoTemplateItem(
            id = "tpl_khmer_wedding",
            titleEn = "Royal Khmer Wedding Montage",
            titleKm = "សិរីមង្គលអាពាហ៍ពិពាហ៍",
            category = "Khmer Wedding",
            aspectRatio = "16:9",
            durationLabel = "00:30",
            clipCount = 8,
            drawableResId = R.drawable.img_hero_studio_1795814471893,
            filterPreset = "Warm",
            defaultTextOverlay = "សិរីមង្គលអាពាហ៍ពិពាហ៍ 💍",
            defaultFontName = "Kantumruy Pro (Khmer)",
            bpm = 92
        )
    )

    val effectCategories = mapOf(
        "Motion" to listOf("Camera Shake", "Kinetic Zoom", "Spin Pulse", "Whip Pan"),
        "Blur" to listOf("Anamorphic Bokeh", "Motion Blur", "Radial Focus", "Tilt-Shift"),
        "Glitch & RGB" to listOf("Chromatic Aberration", "RGB Split", "Digital Glitch", "Datamosh"),
        "Light & Cinematic" to listOf("Anamorphic Lens Flare", "Golden Glow", "Strobe Flash", "Light Leak"),
        "Retro & Film" to listOf("VHS 1998", "35mm Film Grain", "CRT Scanlines", "Pixelation", "Ghosting"),
        "Particles" to listOf("Golden Sparks", "Khmer Lantern Embers", "Cyber Dust", "Rain Drops")
    )

    val filterPresets = listOf(
        "None", "Cinematic", "Film", "Vintage", "Warm", "Cool",
        "Black & White", "Portrait", "Nature", "Night", "Urban", "Moody", "Retro", "Fade"
    )

    val transitionPresets = listOf(
        "None", "Fade", "Dissolve", "Crossfade", "Slide Left", "Slide Right",
        "Zoom In", "Zoom Out", "Motion Blur", "Wipe", "Spin", "Push", "Glitch", "Flash", "Shake", "3D Cube"
    )

    val khmerTitlePresets = listOf(
        "សួស្តីឆ្នាំថ្មីប្រពៃណីជាតិខ្មែរ" to "Koulen (Khmer)",
        "ពិធីបុណ្យអុំទូក បណ្តែតប្រទីប" to "Kantumruy Pro (Khmer)",
        "សិរីមង្គលអាពាហ៍ពិពាហ៍" to "Koulen (Khmer)",
        "បុណ្យភ្ជុំបិណ្ឌប្រពៃណីខ្មែរ" to "Battambang (Khmer)",
        "សម្រស់ទឹកដីអង្គរ" to "Koulen (Khmer)",
        "វីដេអូខ្លីប្រចាំថ្ងៃ • Vlog" to "Kantumruy Pro (Khmer)"
    )

    val builtInMusicTracks = listOf(
        Triple("Phnom Penh Lo-Fi Sunset", 92, 18000L),
        Triple("Cyber Bass Velocity 128", 128, 15000L),
        Triple("Angkor Cinematic Orchestra", 84, 24000L),
        Triple("Mekong Festival Drums (Roamvong)", 112, 20000L),
        Triple("Trap Beat Drop Studio", 140, 16000L)
    )
}
