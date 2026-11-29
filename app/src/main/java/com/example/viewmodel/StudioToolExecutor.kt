package com.example.viewmodel

import com.example.model.EditorBottomSheetType
import com.example.model.KeyframeInterpolation
import com.example.model.StudioToolCatalog200
import com.example.model.StudioToolDefinition
import com.example.model.TrackType
import com.example.model.TrackViewMode

/**
 * Executes any of the 200 registered tools in [StudioToolCatalog200] directly against
 * [AurisCutViewModel]'s real timeline, audio, typography, color, effects, transition,
 * keyframe, and canvas drawing engines.
 *
 * Returns true if the tool ID was recognized and executed cleanly.
 */
fun AurisCutViewModel.executeStudioTool(toolId: String): Boolean {
    val tool = StudioToolCatalog200.byId[toolId] ?: return false
    return executeStudioTool(tool)
}

fun AurisCutViewModel.executeStudioTool(tool: StudioToolDefinition): Boolean {
    val state = editorState.value
    val selected = state.selectedClip

    when (tool.id) {
        // =====================================================================
        // 1. EDITING & CUT (20)
        // =====================================================================
        "edit_split" -> splitSelectedClipAtPlayhead()
        "edit_trim_start" -> {
            val dur = (selected?.durationMs ?: 3000L) - 500L
            trimSelectedClip(newDurationMs = dur.coerceAtLeast(400L), shiftStartMs = 500L)
        }
        "edit_trim_end" -> {
            val dur = (selected?.durationMs ?: 3000L) - 500L
            trimSelectedClip(newDurationMs = dur.coerceAtLeast(400L), shiftStartMs = 0L)
        }
        "edit_extend_clip" -> {
            val dur = (selected?.durationMs ?: 3000L) + 1000L
            trimSelectedClip(newDurationMs = dur, shiftStartMs = 0L)
        }
        "edit_cut_section" -> cutSectionAtPlayhead(1000L)
        "edit_ripple_delete" -> deleteSelectedClip(ripple = true)
        "edit_delete_gap" -> deleteSelectedClip(ripple = false)
        "edit_duplicate" -> duplicateSelectedClip()
        "edit_copy" -> copySelectedClipToClipboard()
        "edit_paste" -> pasteClipAtPlayhead()
        "edit_freeze_2s" -> addFreezeFrameAtPlayhead(2000L)
        "edit_freeze_4s" -> addFreezeFrameAtPlayhead(4000L)
        "edit_reverse" -> mutateSelectedClip("Reversed clip") { it.copy(isReversed = !it.isReversed) }
        "edit_merge_next" -> mergeSelectedClipWithNext()
        "edit_replace_media" -> openBottomSheet(EditorBottomSheetType.EDIT)
        "edit_rotate_90" -> mutateSelectedClip("Rotated 90° CW") { it.copy(rotationDegrees = (it.rotationDegrees + 90f) % 360f) }
        "edit_rotate_ccw" -> mutateSelectedClip("Rotated 90° CCW") { it.copy(rotationDegrees = (it.rotationDegrees + 270f) % 360f) }
        "edit_flip_h" -> mutateSelectedClip("Flipped horizontally") { it.copy(flipHorizontal = !it.flipHorizontal) }
        "edit_flip_v" -> mutateSelectedClip("Flipped vertically") { it.copy(flipVertical = !it.flipVertical) }
        "edit_nudge_forward" -> nudgeSelectedClipPosition(500L)

        // =====================================================================
        // 2. TIMELINE & TRACK CONTROL (16)
        // =====================================================================
        "tl_nudge_back" -> nudgeSelectedClipPosition(-500L)
        "tl_step_next_frame" -> stepFrame(forward = true)
        "tl_step_prev_frame" -> stepFrame(forward = false)
        "tl_snap_toggle" -> toggleSnapToGrid()
        "tl_zoom_in" -> setTimelineZoom(state.timelineZoom + 0.35f)
        "tl_zoom_out" -> setTimelineZoom(state.timelineZoom - 0.35f)
        "tl_zoom_fit" -> setTimelineZoom(1f)
        "tl_focus_video" -> setTrackViewMode(TrackViewMode.VIDEO)
        "tl_focus_audio" -> setTrackViewMode(TrackViewMode.AUDIO)
        "tl_focus_text" -> setTrackViewMode(TrackViewMode.TEXT)
        "tl_focus_subs" -> setTrackViewMode(TrackViewMode.SUBS)
        "tl_show_all_tracks" -> setTrackViewMode(TrackViewMode.ALL)
        "tl_lock_video" -> toggleTrackLock(TrackType.VIDEO)
        "tl_mute_video" -> toggleTrackMute(TrackType.VIDEO)
        "tl_add_marker" -> addClipMarkerAtPlayhead("Cut Point")
        "tl_proxy_mode" -> toggleProxyMedia()

        // =====================================================================
        // 3. VIDEO TRANSFORM, SPEED & CANVAS (24)
        // =====================================================================
        "vid_speed_025" -> mutateSelectedClip("Speed 0.25x") { it.copy(speed = 0.25f, smoothSlowMo = true) }
        "vid_speed_050" -> mutateSelectedClip("Speed 0.5x") { it.copy(speed = 0.5f, smoothSlowMo = true) }
        "vid_speed_075" -> mutateSelectedClip("Speed 0.75x") { it.copy(speed = 0.75f, smoothSlowMo = true) }
        "vid_speed_100" -> mutateSelectedClip("Speed 1.0x") { it.copy(speed = 1.0f, speedRampPreset = "None") }
        "vid_speed_150" -> mutateSelectedClip("Speed 1.5x") { it.copy(speed = 1.5f) }
        "vid_speed_200" -> mutateSelectedClip("Speed 2.0x") { it.copy(speed = 2.0f) }
        "vid_speed_400" -> mutateSelectedClip("Speed 4.0x") { it.copy(speed = 4.0f) }
        "vid_ramp_montage" -> mutateSelectedClip("Ramp: Montage") { it.copy(speedRampPreset = "Montage") }
        "vid_ramp_hero" -> mutateSelectedClip("Ramp: Hero") { it.copy(speedRampPreset = "Hero") }
        "vid_ramp_bullet" -> mutateSelectedClip("Ramp: Bullet") { it.copy(speedRampPreset = "Bullet") }
        "vid_ramp_flash_in" -> mutateSelectedClip("Ramp: Flash In") { it.copy(speedRampPreset = "Flash In") }
        "vid_ramp_flash_out" -> mutateSelectedClip("Ramp: Flash Out") { it.copy(speedRampPreset = "Flash Out") }
        "vid_ratio_9_16" -> updateCanvasConfig { it.copy(aspectRatio = "9:16", socialPreset = "TikTok / Reels (9:16)") }
        "vid_ratio_16_9" -> updateCanvasConfig { it.copy(aspectRatio = "16:9", socialPreset = "YouTube (16:9)") }
        "vid_ratio_1_1" -> updateCanvasConfig { it.copy(aspectRatio = "1:1", socialPreset = "Square (1:1)") }
        "vid_ratio_4_3" -> updateCanvasConfig { it.copy(aspectRatio = "4:3", socialPreset = "Classic (4:3)") }
        "vid_ratio_3_4" -> updateCanvasConfig { it.copy(aspectRatio = "3:4", socialPreset = "Portrait (3:4)") }
        "vid_ratio_21_9" -> updateCanvasConfig { it.copy(aspectRatio = "21:9", socialPreset = "Cinema (21:9)") }
        "vid_scale_fit" -> updateCanvasConfig { it.copy(scaleMode = "Fit") }
        "vid_scale_fill" -> updateCanvasConfig { it.copy(scaleMode = "Fill") }
        "vid_scale_stretch" -> updateCanvasConfig { it.copy(scaleMode = "Stretch") }
        "vid_zoom_120" -> mutateSelectedClip("Zoom 120%") { it.copy(scale = 1.2f) }
        "vid_perspective_tilt" -> mutateSelectedClip("Perspective tilt 12°") { it.copy(perspectiveTilt = if (it.perspectiveTilt == 0f) 12f else 0f) }
        "vid_stabilize" -> mutateSelectedClip("Camera stabilization") { it.copy(isStabilized = !it.isStabilized, stabilizationStrength = 0.65f, scale = if (!it.isStabilized) it.scale.coerceAtLeast(1.08f) else 1f) }

        // =====================================================================
        // 4. AUDIO, MIXING, SFX & VOICE (24)
        // =====================================================================
        "aud_import_music" -> openBottomSheet(EditorBottomSheetType.AUDIO)
        "aud_voiceover" -> openBottomSheet(EditorBottomSheetType.AUDIO)
        "aud_extract" -> extractAudioFromSelectedVideo()
        "aud_detach" -> detachAudioFromSelectedVideo()
        "aud_vol_mute" -> mutateSelectedClip("Muted clip") { it.copy(volume = 0f, isMuted = true) }
        "aud_vol_50" -> mutateSelectedClip("Volume 50%") { it.copy(volume = 0.5f, isMuted = false) }
        "aud_vol_100" -> mutateSelectedClip("Volume 100%") { it.copy(volume = 1.0f, isMuted = false) }
        "aud_vol_150" -> mutateSelectedClip("Volume 150%") { it.copy(volume = 1.5f, isMuted = false) }
        "aud_fade_in_1s" -> mutateSelectedClip("Audio fade-in 1s") { it.copy(fadeInMs = 1000L) }
        "aud_fade_out_1s" -> mutateSelectedClip("Audio fade-out 1s") { it.copy(fadeOutMs = 1000L) }
        "aud_normalize" -> mutateSelectedClip("Normalized loudness") { it.copy(audioNormalized = true, volume = it.volume.coerceAtLeast(1.0f)) }
        "aud_ducking" -> mutateSelectedClip("Auto audio ducking") { it.copy(audioDucking = !it.audioDucking) }
        "aud_eq_bass" -> mutateSelectedClip("EQ: Bass Boost") { it.copy(eqPreset = "Bass Boost", bassBoostDb = 6f) }
        "aud_eq_vocal" -> mutateSelectedClip("EQ: Vocal Clarity") { it.copy(eqPreset = "Vocal Clarity", trebleBoostDb = 4f) }
        "aud_eq_podcast" -> mutateSelectedClip("EQ: Warm Podcast") { it.copy(eqPreset = "Podcast", bassBoostDb = 3f, trebleBoostDb = 2f) }
        "aud_pitch_up" -> mutateSelectedClip("Pitch +3") { it.copy(pitchSemitones = 3f) }
        "aud_pitch_down" -> mutateSelectedClip("Pitch -3") { it.copy(pitchSemitones = -3f) }
        "aud_beat_marker" -> addBeatMarkerAtPlayhead("Cut")
        "aud_sfx_whoosh" -> addSoundEffectAtPlayhead("Whoosh")
        "aud_sfx_riser" -> addSoundEffectAtPlayhead("Riser")
        "aud_sfx_pop" -> addSoundEffectAtPlayhead("Pop")
        "aud_sfx_impact" -> addSoundEffectAtPlayhead("Bass Impact")
        "aud_sfx_shutter" -> addSoundEffectAtPlayhead("Camera Shutter")
        "aud_sfx_glitch" -> addSoundEffectAtPlayhead("Glitch Zap")

        // =====================================================================
        // 5. TEXT & KHMER TYPOGRAPHY (20)
        // =====================================================================
        "txt_headline" -> addTextClip(text = "AurisCut Studio", fontName = "Kantumruy Pro (Khmer)", isSubtitle = false)
        "txt_khmer_koulen" -> addTextClip(text = "សួស្តីអ្នកបង្កើតមាតិកា", fontName = "Koulen (Khmer Display)", isSubtitle = false)
        "txt_khmer_battambang" -> addTextClip(text = "រឿងរ៉ាវប្រចាំថ្ងៃ", fontName = "Battambang (Khmer Serif)", isSubtitle = false)
        "txt_khmer_kantumruy" -> addTextClip(text = "ស្វាគមន៍មកកាន់វីដេអូ", fontName = "Kantumruy Pro (Khmer)", isSubtitle = false)
        "txt_space_grotesk" -> addTextClip(text = "STUDIO CUT", fontName = "Space Grotesk", isSubtitle = false)
        "txt_mono_timecode" -> addTextClip(text = "REC 00:00:01", fontName = "JetBrains Mono", isSubtitle = false)
        "txt_jakarta_clean" -> addTextClip(text = "Chapter One", fontName = "Plus Jakarta Sans", isSubtitle = false)
        "txt_color_amber" -> mutateSelectedClip("Text color amber") { it.copy(textColorHex = "#FFB020") }
        "txt_color_white" -> mutateSelectedClip("Text color white") { it.copy(textColorHex = "#FFFFFF") }
        "txt_color_cyan" -> mutateSelectedClip("Text color cyan") { it.copy(textColorHex = "#38BDF8") }
        "txt_color_emerald" -> mutateSelectedClip("Text color emerald") { it.copy(textColorHex = "#22B573") }
        "txt_color_rose" -> mutateSelectedClip("Text color rose") { it.copy(textColorHex = "#FB7185") }
        "txt_size_large" -> mutateSelectedClip("Font size 32sp") { it.copy(fontSizeSp = 32f) }
        "txt_size_compact" -> mutateSelectedClip("Font size 18sp") { it.copy(fontSizeSp = 18f) }
        "txt_align_start" -> mutateSelectedClip("Aligned left") { it.copy(textAlignment = "Start") }
        "txt_align_center" -> mutateSelectedClip("Aligned center") { it.copy(textAlignment = "Center") }
        "txt_align_end" -> mutateSelectedClip("Aligned right") { it.copy(textAlignment = "End") }
        "txt_glow_neon" -> mutateSelectedClip("Neon text glow") { it.copy(glowIntensity = 0.85f) }
        "txt_wide_tracking" -> mutateSelectedClip("Wide letter spacing") { it.copy(letterSpacingSp = 3.5f) }
        "txt_tts_speak" -> speakTextWithTts(selected?.textContent?.ifBlank { state.projectTitle } ?: state.projectTitle)

        // =====================================================================
        // 6. CAPTIONS & SUBTITLES (10)
        // =====================================================================
        "cap_add_subtitle" -> addTextClip(text = "Subtitle line", fontName = "Kantumruy Pro (Khmer)", isSubtitle = true)
        "cap_add_khmer_sub" -> addTextClip(text = "សូមស្វាគមន៍មកកាន់ឆានែល", fontName = "Kantumruy Pro (Khmer)", isSubtitle = true)
        "cap_karaoke_on" -> mutateSelectedClip("Karaoke highlight") { it.copy(isKaraokeHighlight = !it.isKaraokeHighlight) }
        "cap_speaker_host" -> mutateSelectedClip("Speaker: Host") { it.copy(speakerLabel = "Host") }
        "cap_speaker_guest" -> mutateSelectedClip("Speaker: Guest") { it.copy(speakerLabel = "Guest") }
        "cap_merge_next" -> mergeSelectedSubtitleWithNext()
        "cap_import_srt" -> importSrtContent(
            "1\n00:00:00,000 --> 00:00:02,000\nWelcome to AurisCut\n\n" +
                "2\n00:00:02,200 --> 00:00:04,500\nClean mobile editing\n\n" +
                "3\n00:00:04,700 --> 00:00:07,000\nReady to export"
        )
        "cap_export_srt" -> {
            val srt = exportSubtitlesToSrtString()
            val lines = srt.lines().count { it.contains("-->") }
            setBannerMessage(if (lines > 0) "Exported $lines SRT cues" else "Add captions first to export SRT")
        }
        "cap_style_yellow" -> mutateSelectedClip("Cinema yellow subs") { it.copy(textColorHex = "#FACC15", fontSizeSp = 22f) }
        "cap_style_white_box" -> mutateSelectedClip("Boxed high-contrast subs") { it.copy(textColorHex = "#FFFFFF", isKaraokeHighlight = true) }

        // =====================================================================
        // 7. VISUAL EFFECTS VAULT (24)
        // =====================================================================
        "fx_camera_shake" -> addEffectTrackClip("Camera Shake", "Motion")
        "fx_kinetic_zoom" -> addEffectTrackClip("Kinetic Zoom", "Motion")
        "fx_spin_pulse" -> addEffectTrackClip("Spin Pulse", "Motion")
        "fx_whip_pan" -> addEffectTrackClip("Whip Pan", "Motion")
        "fx_motion_blur" -> addEffectTrackClip("Motion Blur", "Motion")
        "fx_bokeh" -> addEffectTrackClip("Anamorphic Bokeh", "Blur")
        "fx_directional_blur" -> addEffectTrackClip("Directional Blur", "Blur")
        "fx_zoom_blur" -> addEffectTrackClip("Zoom Blur", "Blur")
        "fx_radial_blur" -> addEffectTrackClip("Radial Blur", "Blur")
        "fx_digital_glitch" -> addEffectTrackClip("Digital Glitch", "Glitch & RGB")
        "fx_rgb_split" -> addEffectTrackClip("RGB Split", "Glitch & RGB")
        "fx_datamosh" -> addEffectTrackClip("Datamosh", "Glitch & RGB")
        "fx_flicker" -> addEffectTrackClip("Flicker", "Glitch & RGB")
        "fx_lens_flare" -> addEffectTrackClip("Anamorphic Lens Flare", "Light & Cinematic")
        "fx_neon_glow" -> addEffectTrackClip("Neon Glow", "Light & Cinematic")
        "fx_bloom" -> addEffectTrackClip("Bloom", "Light & Cinematic")
        "fx_light_leak" -> addEffectTrackClip("Light Leak", "Light & Cinematic")
        "fx_vhs_1998" -> addEffectTrackClip("VHS 1998", "Retro & Film")
        "fx_film_grain" -> addEffectTrackClip("35mm Film Grain", "Retro & Film")
        "fx_crt_scanlines" -> addEffectTrackClip("CRT Scanlines", "Retro & Film")
        "fx_film_burn" -> addEffectTrackClip("Film Burn", "Retro & Film")
        "fx_wave" -> addEffectTrackClip("Wave", "Distortion")
        "fx_fisheye" -> addEffectTrackClip("Fisheye", "Distortion")
        "fx_golden_sparks" -> addEffectTrackClip("Golden Sparks", "Particles")

        // =====================================================================
        // 8. FILTERS & PRO COLOR GRADING (24)
        // =====================================================================
        "clr_filter_cinematic" -> setFilterPreset("Cinematic", 0.85f)
        "clr_filter_film" -> setFilterPreset("Film", 0.85f)
        "clr_filter_vintage" -> setFilterPreset("Vintage", 0.85f)
        "clr_filter_warm" -> setFilterPreset("Warm", 0.85f)
        "clr_filter_cool" -> setFilterPreset("Cool", 0.85f)
        "clr_filter_bw" -> setFilterPreset("Black & White", 1.0f)
        "clr_filter_portrait" -> setFilterPreset("Portrait", 0.8f)
        "clr_filter_nature" -> setFilterPreset("Nature", 0.85f)
        "clr_filter_night" -> setFilterPreset("Night", 0.85f)
        "clr_filter_urban" -> setFilterPreset("Urban", 0.85f)
        "clr_filter_moody" -> setFilterPreset("Moody", 0.9f)
        "clr_filter_retro" -> setFilterPreset("Retro", 0.85f)
        "clr_filter_fade" -> setFilterPreset("Fade", 0.8f)
        "clr_filter_none" -> setFilterPreset("None", 0f)
        "clr_auto_grade" -> applyAutoColorAdjust()
        "clr_color_match" -> applyColorMatch()
        "clr_bright_boost" -> updateColorAdjustment { it.copy(brightness = (it.brightness + 0.2f).coerceIn(-1f, 1f)) }
        "clr_contrast_punch" -> updateColorAdjustment { it.copy(contrast = (it.contrast + 0.3f).coerceIn(-1f, 1f)) }
        "clr_sat_vivid" -> updateColorAdjustment { it.copy(saturation = (it.saturation + 0.35f).coerceIn(-1f, 1f)) }
        "clr_temp_warm" -> updateColorAdjustment { it.copy(temperature = 0.35f) }
        "clr_temp_cool" -> updateColorAdjustment { it.copy(temperature = -0.35f) }
        "clr_vignette_cinema" -> updateColorAdjustment { it.copy(vignette = 0.55f) }
        "clr_compare_before" -> setBeforeAfterComparison(!state.showBeforeAfterComparison)
        "clr_reset_grade" -> resetColorAdjustments()

        // =====================================================================
        // 9. TRANSITIONS (16)
        // =====================================================================
        "trn_fade" -> applyTransitionToSelectedOrAll("Fade", 500L, false)
        "trn_dissolve" -> applyTransitionToSelectedOrAll("Dissolve", 500L, false)
        "trn_crossfade" -> applyTransitionToSelectedOrAll("Crossfade", 500L, false)
        "trn_wipe" -> applyTransitionToSelectedOrAll("Wipe", 450L, false)
        "trn_slide_left" -> applyTransitionToSelectedOrAll("Slide Left", 450L, false)
        "trn_slide_right" -> applyTransitionToSelectedOrAll("Slide Right", 450L, false)
        "trn_zoom_in" -> applyTransitionToSelectedOrAll("Zoom In", 400L, false)
        "trn_zoom_out" -> applyTransitionToSelectedOrAll("Zoom Out", 400L, false)
        "trn_spin" -> applyTransitionToSelectedOrAll("Spin", 400L, false)
        "trn_blur" -> applyTransitionToSelectedOrAll("Blur", 400L, false)
        "trn_glitch" -> applyTransitionToSelectedOrAll("Glitch", 350L, false)
        "trn_flash" -> applyTransitionToSelectedOrAll("Flash", 300L, false)
        "trn_shake" -> applyTransitionToSelectedOrAll("Shake", 350L, false)
        "trn_3d_cube" -> applyTransitionToSelectedOrAll("3D Cube", 600L, false)
        "trn_match_cut" -> applyTransitionToSelectedOrAll("Match Cut", 250L, false)
        "trn_apply_all" -> applyTransitionToSelectedOrAll("Dissolve", 500L, true)

        // =====================================================================
        // 10. KEYFRAMES & MOTION ANIMATION (10)
        // =====================================================================
        "kf_add_pos" -> addOrUpdateKeyframeOnSelectedClip("Position X", selected?.posX ?: 0f, KeyframeInterpolation.EASE_IN_OUT)
        "kf_add_scale" -> addOrUpdateKeyframeOnSelectedClip("Scale", selected?.scale ?: 1.15f, KeyframeInterpolation.EASE_IN_OUT)
        "kf_add_rot" -> addOrUpdateKeyframeOnSelectedClip("Rotation", selected?.rotationDegrees ?: 0f, KeyframeInterpolation.EASE_IN_OUT)
        "kf_add_opacity" -> addOrUpdateKeyframeOnSelectedClip("Opacity", selected?.opacity ?: 1f, KeyframeInterpolation.EASE_IN_OUT)
        "kf_jump_next" -> jumpToAdjacentKeyframe(next = true)
        "kf_jump_prev" -> jumpToAdjacentKeyframe(next = false)
        "kf_ken_burns_in" -> mutateSelectedClip("Ken Burns Zoom In") { it.copy(photoMotionPreset = "Ken Burns Subtle") }
        "kf_ken_burns_out" -> mutateSelectedClip("Ken Burns Zoom Out") { it.copy(photoMotionPreset = "Zoom Out") }
        "kf_opacity_50" -> mutateSelectedClip("Opacity 50%") { it.copy(opacity = 0.5f) }
        "kf_opacity_100" -> mutateSelectedClip("Opacity 100%") { it.copy(opacity = 1.0f) }

        // =====================================================================
        // 11. OVERLAY, MASKS, SHAPES & DRAWING (12)
        // =====================================================================
        "ovl_add_pip" -> openBottomSheet(EditorBottomSheetType.OVERLAY)
        "ovl_mask_circle" -> mutateSelectedClip("Circle mask") { it.copy(maskShape = "Circle") }
        "ovl_mask_rect" -> mutateSelectedClip("Rectangle mask") { it.copy(maskShape = "Rectangle") }
        "ovl_mask_clear" -> mutateSelectedClip("Mask cleared") { it.copy(maskShape = "None") }
        "ovl_bg_gradient" -> updateCanvasConfig { it.copy(backgroundType = "Gradient") }
        "ovl_bg_solid" -> updateCanvasConfig { it.copy(backgroundType = "Solid", backgroundColorHex = "#0E0E10") }
        "ovl_safe_guides" -> updateCanvasConfig { it.copy(showSafeAreaGuides = !it.showSafeAreaGuides) }
        "ovl_draw_pen" -> {
            setDrawingConfig(tool = "Pen", colorHex = "#FFB020", strokeWidth = 6f)
            setDrawingMode(true)
            setBannerMessage("Freehand Pen active — draw on preview")
        }
        "ovl_shape_arrow" -> addQuickShapeStroke("Arrow")
        "ovl_shape_star" -> addQuickShapeStroke("Star")
        "ovl_shape_circle" -> addQuickShapeStroke("Circle")
        "ovl_clear_drawings" -> clearDrawingStrokes()

        else -> return false
    }

    if (tool.openSheetAfterRun && tool.targetSheet != EditorBottomSheetType.NONE) {
        openBottomSheet(tool.targetSheet)
    }
    return true
}
