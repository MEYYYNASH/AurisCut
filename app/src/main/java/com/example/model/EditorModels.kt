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
    val property: String,
    val value: Float,
    val interpolation: KeyframeInterpolation = KeyframeInterpolation.EASE_IN_OUT
)

data class BeatMarker(
    val id: String,
    val timeMs: Long,
    val strength: Float = 0.85f,
    val actionOnBeat: String = "Marker"
)

data class ClipMarker(
    val id: String,
    val timeMs: Long,
    val label: String = "Marker",
    val colorHex: String = "#FFB020"
)

data class CanvasPoint(
    val x: Float,
    val y: Float
)

data class DrawingStroke(
    val id: String,
    val toolType: String = "Brush", // "Pen", "Brush", "Eraser", "Rectangle", "Circle", "Line", "Arrow", "Star"
    val colorHex: String = "#FFB020",
    val strokeWidthDp: Float = 6f,
    val opacity: Float = 1f,
    val points: List<CanvasPoint> = emptyList(),
    val shapeFilled: Boolean = false
)

data class TimelineClip(
    val id: String,
    val trackType: TrackType,
    val title: String,
    val mediaUri: String? = null,
    val groupId: String? = null,
    val startTimeMs: Long = 0L,
    val durationMs: Long = 5000L,
    val trimInMs: Long = 0L,
    val trimOutMs: Long = 5000L,
    // Speed & Time
    val speed: Float = 1.0f,
    val speedRampPreset: String = "None",
    val preservePitch: Boolean = true,
    val smoothSlowMo: Boolean = false,
    val frameBlendMode: String = "None", // "None", "Optical Flow", "Frame Blending"
    val motionBlurEnabled: Boolean = false,
    // Audio Mixing
    val volume: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val isMuted: Boolean = false,
    val reverbAmount: Float = 0f,
    val echoDelayMs: Long = 0L,
    val isMono: Boolean = false,
    // Transform & Canvas
    val opacity: Float = 1.0f,
    val rotationDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val scale: Float = 1.0f,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val anchorX: Float = 0.5f,
    val anchorY: Float = 0.5f,
    val perspectiveTilt: Float = 0f,
    val cropZoom: Float = 1.0f,
    // Clip Flags & Photo Motion
    val isReversed: Boolean = false,
    val isStabilized: Boolean = false,
    val stabilizationStrength: Float = 0.6f,
    val trackingTarget: String = "None", // "None", "Face", "Object", "Motion", "Auto Reframe"
    val lensCorrection: Boolean = false,
    val flickerRemoval: Boolean = false,
    val rollingShutterFix: Boolean = false,
    val photoMotionPreset: String = "None", // "None", "Zoom In", "Zoom Out", "Pan Left", "Pan Right"
    val isLooped: Boolean = false,
    val isLocked: Boolean = false,
    val isHidden: Boolean = false,
    // Animations & Transitions
    val animationIn: String = "None",
    val animationOut: String = "None",
    val animationCombo: String = "None",
    val transitionAfter: String = "None",
    val transitionDurationMs: Long = 500L,
    val transitionDirection: String = "Auto",
    val transitionIntensity: Float = 0.85f,
    // Audio EQ & Voice DSP
    val pitchSemitones: Float = 0f,
    val bassBoostDb: Float = 0f,
    val trebleBoostDb: Float = 0f,
    val eqPreset: String = "Flat",
    val voiceEffect: String = "Natural",
    val stereoBalance: Float = 0f,
    val audioDucking: Boolean = false,
    val audioNormalized: Boolean = false,
    // Text & Khmer Subtitle Styling
    val textContent: String = "",
    val speakerLabel: String = "",
    val fontFamilyName: String = "Kantumruy Pro (Khmer)",
    val fontSizeSp: Float = 24f,
    val textColorHex: String = "#FFFFFF",
    val strokeColorHex: String = "#000000",
    val strokeWidth: Float = 2f,
    val shadowRadius: Float = 4f,
    val glowIntensity: Float = 0f,
    val backgroundColorHex: String = "#80000000",
    val textAlignment: String = "Center", // "Start", "Center", "End"
    val textOpacity: Float = 1.0f,
    val letterSpacingSp: Float = 0f,
    val lineHeightScale: Float = 1.2f,
    val textPaddingDp: Float = 8f,
    val hasTextGradient: Boolean = false,
    val textAnimation: String = "None",
    val isKaraokeHighlight: Boolean = false,
    // Mask & Chroma Key & Blend
    val blendMode: String = "Normal",
    val maskShape: String = "None",
    val maskSize: Float = 0.85f,
    val maskFeather: Float = 0.15f,
    val maskRotation: Float = 0f,
    val maskOpacity: Float = 1f,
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
    val brightness: Float = 0f,
    val exposure: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val temperature: Float = 0f,
    val tint: Float = 0f,
    val highlights: Float = 0f,
    val shadows: Float = 0f,
    val whites: Float = 0f,
    val blacks: Float = 0f,
    val sharpen: Float = 0f,
    val fade: Float = 0f,
    val clarity: Float = 0f,
    val vibrance: Float = 0f,
    val vignette: Float = 0f,
    val grain: Float = 0f,
    val hueShift: Float = 0f,
    val activeCurveChannel: String = "RGB",
    val activeHslColor: String = "Cyan",
    val activeColorWheelZone: String = "Midtones", // "Shadows", "Midtones", "Highlights"
    val lutPreset: String = "None"
)

data class CanvasConfigState(
    val aspectRatio: String = "9:16",
    val socialPreset: String = "TikTok / Reels (9:16)",
    val scaleMode: String = "Fit", // "Fit", "Fill", "Stretch", "Auto Fit"
    val backgroundType: String = "Blur", // "Solid", "Gradient", "Blur"
    val backgroundColorHex: String = "#141414",
    val backgroundBlurRadius: Float = 24f,
    val showSafeAreaGuides: Boolean = false
)

enum class EditorBottomSheetType(val titleEn: String, val titleKm: String) {
    NONE("", ""),
    EDIT("Clip Edit & Timeline", "កែសម្រួលឃ្លីប"),
    AUDIO("Audio, Beats & Voice Studio", "ស្ទូឌីយោសំឡេង និងចង្វាក់"),
    TEXT("Text & Khmer Typography", "អក្សរ និងពុម្ពអក្សរខ្មែរ"),
    CAPTIONS("Subtitles, SRT & Karaoke", "ចំណងជើងរង និងខារ៉ាអូខេ"),
    OVERLAY("Overlay, PIP, Mask & Chroma", "ផ្ទាំងលើ ម៉ាស់ និងផ្ទៃបៃតង"),
    EFFECTS("Visual Effects Vault", "បែបផែនវីដេអូ"),
    FILTERS("Cinematic Filters", "តម្រងពណ៌"),
    TRANSITION("Clip Transitions", "ចលនាផ្លាស់ប្តូរ"),
    ANIMATION("Keyframes & Clip Motion", "ចលនា និងឃីហ្វ្រេម"),
    CANVAS("Canvas, Transform & Framing", "ទំហំផ្ទាំង និងបណ្តាញសង្គម"),
    ADJUST("Color Grading, Curves & HSL", "កែពណ៌កម្រិតខ្មស់"),
    SPEED("Speed, Time & Ramp Curves", "ល្បឿន និងខ្សែកោងល្បឿន"),
    STICKERS("Stickers, Shapes & Drawing", "ស្ទីគ័រ រូបរាង និងគំនូរ"),
    TRACKING("Camera, Stabilization & Tracking", "ស្ថេរភាព និងការតាមដាន"),
    AI_TOOLS("Smart & AI Studio Tools", "ឧបករណ៍ឆ្លាតវៃ AI"),
    EXPORT("Master Video & Audio Export", "នាំចេញវីដេអូ")
}

data class CatalogToolItem(
    val id: String,
    val name: String,
    val description: String,
    val targetSheet: EditorBottomSheetType,
    val opensMediaPicker: Boolean = false,
    val opensAudioPicker: Boolean = false
)

data class CatalogCategoryGroup(
    val categoryName: String,
    val summary: String,
    val tools: List<CatalogToolItem>
)

object AurisCutCatalog {
    val effectCategories = mapOf(
        "Motion" to listOf("Camera Shake", "Kinetic Zoom", "Spin Pulse", "Whip Pan", "Motion Blur"),
        "Blur" to listOf("Anamorphic Bokeh", "Directional Blur", "Zoom Blur", "Radial Blur", "Spin Blur", "Gaussian Blur", "Shake Blur", "Lens Blur"),
        "Glitch & RGB" to listOf("Digital Glitch", "RGB Split", "Pixel Glitch", "Digital Distortion", "Datamosh", "Signal Noise", "Flicker"),
        "Light & Cinematic" to listOf("Anamorphic Lens Flare", "Glow", "Neon Glow", "Bloom", "Flash", "Light Rays", "Light Leak"),
        "Retro & Film" to listOf("VHS 1998", "Retro Film", "35mm Film Grain", "CRT Scanlines", "Dust & Scratches", "Old Camera", "Film Burn", "Film Frame"),
        "Distortion" to listOf("Wave", "Ripple", "Fisheye", "Warp", "Swirl", "Stretch", "Lens Distortion"),
        "Stylized" to listOf("Cinematic", "Comic", "Dreamy", "Cyber", "Dramatic", "Soft", "Black & White"),
        "Particles" to listOf("Golden Sparks", "Light Embers", "Cyber Dust", "Rain Drops")
    )

    val filterPresets = listOf(
        "None", "Cinematic", "Film", "Vintage", "Warm", "Cool",
        "Black & White", "Portrait", "Nature", "Night", "Urban", "Moody", "Retro", "Fade"
    )

    val transitionPresets = listOf(
        "None", "Fade", "Dissolve", "Crossfade", "Wipe", "Slide Left", "Slide Right",
        "Zoom In", "Zoom Out", "Spin", "Blur", "Glitch", "Flash", "Shake",
        "Pull", "Push", "Split", "3D Cube", "Warp", "Ripple", "Mask",
        "Camera Movement", "Light", "Film", "Match Cut"
    )

    val referenceCategories: List<CatalogCategoryGroup> = listOf(
        CatalogCategoryGroup(
            categoryName = "Timeline & Clip Management",
            summary = "Trim, split, cut, ripple delete, merge, multi-select, group, detach audio, markers & relink",
            tools = listOf(
                CatalogToolItem("ref_import", "Import Media", "Add videos and photos from your device", EditorBottomSheetType.NONE, opensMediaPicker = true),
                CatalogToolItem("ref_trim_split", "Trim, Split & Cut Section", "Divide clips at playhead, cut sections, or ripple delete", EditorBottomSheetType.EDIT),
                CatalogToolItem("ref_merge_group", "Merge, Multi-Select & Group", "Combine clips or group multiple timeline items", EditorBottomSheetType.EDIT),
                CatalogToolItem("ref_markers", "Clip Markers, Freeze & Reverse", "Set timeline markers, freeze frames, or reverse clips", EditorBottomSheetType.EDIT)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Speed & Time",
            summary = "Speed slider, slow/fast motion, custom speed curves, optical flow, frame blending & motion blur",
            tools = listOf(
                CatalogToolItem("ref_speed", "Speed Slider & Slow/Fast Motion", "Adjust playback rate from 0.25x to 4.0x with pitch lock", EditorBottomSheetType.SPEED),
                CatalogToolItem("ref_ramp", "Velocity Curves & Optical Flow", "Apply speed ramps, frame blending, and motion blur", EditorBottomSheetType.SPEED)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Transform & Canvas",
            summary = "Position X/Y, scale, rotation, anchor point, fit/fill/stretch, perspective, aspect ratio & backgrounds",
            tools = listOf(
                CatalogToolItem("ref_aspect", "Aspect Ratio & Social Presets", "9:16, 16:9, 1:1, 4:3, 3:4, 2:1, 21:9 and custom ratios", EditorBottomSheetType.CANVAS),
                CatalogToolItem("ref_transform", "Transform, Anchor & Perspective", "Position X/Y, Fit/Fill/Stretch, blur/gradient/solid BG", EditorBottomSheetType.CANVAS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Keyframes & Animation",
            summary = "Position, scale, rotation, opacity, volume, color, mask & text keyframes with easing curves",
            tools = listOf(
                CatalogToolItem("ref_keyframes", "Keyframe Graph & Curves", "Animate properties with Linear, Ease In/Out, and Custom curves", EditorBottomSheetType.ANIMATION),
                CatalogToolItem("ref_anim_presets", "In / Out / Combo Motion Presets", "Apply Zoom, Shake, Bounce, and Spin animations", EditorBottomSheetType.ANIMATION)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Masking & Compositing",
            summary = "Geometric masks, feather, invert, blend modes, PIP, green screen chroma key & cutout",
            tools = listOf(
                CatalogToolItem("ref_overlay", "PIP, Blend Modes & Masks", "Circle, Rectangle, Linear, Mirror, Split masks with feathering", EditorBottomSheetType.OVERLAY),
                CatalogToolItem("ref_chroma", "Chroma Key & Background Isolation", "Key green/blue screens with tolerance and spill suppression", EditorBottomSheetType.OVERLAY)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Video Effects",
            summary = "Glitch, RGB split, blur, glow, VHS/film grain, wave/fisheye distortion, comic & cyber FX",
            tools = listOf(
                CatalogToolItem("ref_fx", "Visual Effects Vault", "40+ motion, blur, retro, distortion, and light effects", EditorBottomSheetType.EFFECTS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Transitions",
            summary = "Fade, dissolve, wipe, zoom, 3D, warp, match cut, direction & intensity controls",
            tools = listOf(
                CatalogToolItem("ref_transitions", "Clip Transitions & Match Cut", "Customize transition style, duration, direction, and intensity", EditorBottomSheetType.TRANSITION)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Color & Image Adjustment",
            summary = "Exposure, highlights/shadows, whites/blacks, sharpen, clarity, HSL, RGB curves, color wheels & LUTs",
            tools = listOf(
                CatalogToolItem("ref_adjust", "Pro Color Grading, Curves & HSL", "Adjust RGB/Luminance curves, color wheels, and HSL channels", EditorBottomSheetType.ADJUST),
                CatalogToolItem("ref_filters", "LUTs & Cinematic Filters", "Apply film looks with before/after compare and custom saves", EditorBottomSheetType.FILTERS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Audio Editing & Mixing",
            summary = "Import music, SFX, voiceover, extract/detach audio, beat markers, EQ, reverb/echo, ducking & normalize",
            tools = listOf(
                CatalogToolItem("ref_import_audio", "Import Audio / Music File", "Pick local audio or music tracks onto the Audio lane", EditorBottomSheetType.NONE, opensAudioPicker = true),
                CatalogToolItem("ref_audio_studio", "Audio Mixer, Beat Sync & Voice DSP", "Waveform mixing, parametric EQ, reverb, ducking & voiceover", EditorBottomSheetType.AUDIO)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Text & Typography",
            summary = "Bundled Khmer/Latin fonts, alignment, spacing, outline, shadow, glow, background box & text animation",
            tools = listOf(
                CatalogToolItem("ref_text", "Text & Khmer Typography Studio", "Style titles with outline, shadow, background, gradient, and TTS", EditorBottomSheetType.TEXT)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Captions & Subtitles",
            summary = "Auto captions, manual subtitles, split/merge, speaker labels, karaoke word highlight & SRT import/export",
            tools = listOf(
                CatalogToolItem("ref_captions", "Subtitles, Karaoke & SRT Studio", "Create timed subtitles, speaker labels, and import/export SRT", EditorBottomSheetType.CAPTIONS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Stickers, Shapes & Drawing",
            summary = "Stickers, emoji, rectangle/circle/line/arrow/star shapes, freehand pen, brush & eraser canvas",
            tools = listOf(
                CatalogToolItem("ref_draw_shapes", "Shapes, Stickers & Canvas Draw", "Draw directly on preview with Pen/Brush/Eraser or place shapes", EditorBottomSheetType.STICKERS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Photo & Image Editing",
            summary = "Photo zoom/pan motion, resize, crop, borders, shadows, image filters & cutouts",
            tools = listOf(
                CatalogToolItem("ref_photo_motion", "Photo Motion & Image Styling", "Ken Burns Zoom/Pan, opacity, blur, sharpen, and masks", EditorBottomSheetType.TRACKING)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "AI & Smart Editing",
            summary = "Auto captions, script writing, translation, highlights, smart color, auto beat, silence cut & scene detection",
            tools = listOf(
                CatalogToolItem("ref_ai", "Gemini AI & On-Device Smart DSP", "Generate scripts, hooks, translations, captions & beat cuts", EditorBottomSheetType.AI_TOOLS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Camera, Stabilization & Tracking",
            summary = "Video stabilization strength, face/object/motion tracking, auto reframe, lens & flicker correction",
            tools = listOf(
                CatalogToolItem("ref_tracking", "Stabilization, Tracking & Lens Fix", "Stabilize shake, track subjects, and fix fisheye or flicker", EditorBottomSheetType.TRACKING)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Export & Rendering",
            summary = "480p–4K export, 24–60 FPS, H.264/HEVC/VP9, MP4/MOV/Audio-only, HDR, watermark & background render",
            tools = listOf(
                CatalogToolItem("ref_export", "Master Video & Audio Exporter", "Configure resolution, FPS, codec, HDR, bitrate, and share", EditorBottomSheetType.EXPORT)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Templates & Presets",
            summary = "Reusable text styles, caption styles, LUTs, color looks, transitions, speed curves & social presets",
            tools = listOf(
                CatalogToolItem("ref_presets", "Saved Looks, Filters & Social Presets", "Save custom filter/color presets and social canvas layouts", EditorBottomSheetType.FILTERS)
            )
        ),
        CatalogCategoryGroup(
            categoryName = "Project & Editor Management",
            summary = "Autosave, undo/redo history log, proxy media mode, missing media detection & project recovery",
            tools = listOf(
                CatalogToolItem("ref_project_mgmt", "History Inspector, Proxy & Relink", "Inspect editing history, toggle proxy media, or relink clips", EditorBottomSheetType.EDIT)
            )
        )
    )
}
