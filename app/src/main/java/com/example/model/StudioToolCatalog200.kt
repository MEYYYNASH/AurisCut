package com.example.model

enum class StudioToolCategory(val labelEn: String, val labelKm: String) {
    EDITING("Editing", "កាត់ត"),
    TIMELINE("Timeline", "តារាងពេល"),
    VIDEO("Video & Speed", "វីដេអូ និងល្បឿន"),
    AUDIO("Audio & SFX", "សំឡេង និង SFX"),
    TEXT("Text & Khmer", "អក្សរខ្មែរ"),
    CAPTIONS("Captions", "ចំណងជើងរង"),
    EFFECTS("Effects", "បែបផែន"),
    COLOR("Filters & Color", "ពណ៌ និង Filter"),
    TRANSITIONS("Transitions", "ចលនាប្តូរ"),
    KEYFRAMES("Keyframes", "ឃីហ្វ្រេម"),
    OVERLAY("Overlay & Draw", "ផ្ទាំងលើ និងគូរ")
}

data class StudioToolDefinition(
    val id: String,
    val category: StudioToolCategory,
    val titleEn: String,
    val titleKm: String,
    val descEn: String,
    val descKm: String,
    val targetSheet: EditorBottomSheetType = EditorBottomSheetType.NONE,
    val defaultAspectRatio: String = "9:16",
    val requiresMediaPick: Boolean = false,
    val requiresOverlayPick: Boolean = false,
    val requiresAudioPick: Boolean = false,
    val requiresReplacePick: Boolean = false,
    val openSheetAfterRun: Boolean = false
)

/**
 * Registry of 200 real, functional AurisCut editing operations across 11 categories.
 * Every single entry maps to an executable state/engine command in StudioToolExecutor.kt.
 */
object StudioToolCatalog200 {

    val allTools: List<StudioToolDefinition> = listOf(
        // =====================================================================
        // 1. EDITING & CUT (20 tools)
        // =====================================================================
        StudioToolDefinition("edit_split", StudioToolCategory.EDITING, "Split at Playhead", "បំបែកត្រង់ក្បាលចាក់", "Cut the selected clip into two segments at playhead", "បំបែកឈុតវីដេអូជាពីរត្រង់ទីតាំងក្បាលចាក់", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_trim_start", StudioToolCategory.EDITING, "Trim Start -0.5s", "កាត់ដើម -0.5 វិនាទី", "Trim 500ms off the beginning of the selected clip", "កាត់បន្ថយ 0.5 វិនាទីពីដើមឈុត", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_trim_end", StudioToolCategory.EDITING, "Trim End -0.5s", "កាត់ចុង -0.5 វិនាទី", "Trim 500ms off the end of the selected clip", "កាត់បន្ថយ 0.5 វិនាទីពីចុងឈុត", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_extend_clip", StudioToolCategory.EDITING, "Extend Clip +1.0s", "ពន្លាយឈុត +1.0 វិនាទី", "Increase selected clip duration by one second", "បន្ថែមរយៈពេលឈុត 1 វិនាទី", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_cut_section", StudioToolCategory.EDITING, "Cut 1s Section", "កាត់ចោល 1 វិនាទី", "Excise a 1-second chunk cleanly at the playhead", "កាត់ចោលចន្លោះ 1 វិនាទីត្រង់ក្បាលចាក់", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_ripple_delete", StudioToolCategory.EDITING, "Ripple Delete Clip", "លុប និងបង្រួមចន្លោះ", "Delete clip and close timeline gap automatically", "លុបឈុត និងបង្រួមចន្លោះស្វ័យប្រវត្តិ", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_delete_gap", StudioToolCategory.EDITING, "Delete Leave Gap", "លុបទុកចន្លោះ", "Remove selected clip without shifting neighbors", "លុបឈុតដោយទុកទីតាំងឈុតផ្សេងដដែល", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_duplicate", StudioToolCategory.EDITING, "Duplicate Clip", "ចម្លងឈុត", "Create an exact copy right after the selected clip", "បង្កើតឈុតដូចគ្នាមួយទៀតបន្តពីក្រោយ", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_copy", StudioToolCategory.EDITING, "Copy to Clipboard", "ចម្លងទុក", "Store selected clip properties in studio clipboard", "ចម្លងឈុតទុកក្នុង Clipboard", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_paste", StudioToolCategory.EDITING, "Paste at Playhead", "បិទភ្ជាប់ត្រង់ក្បាលចាក់", "Insert copied clip onto the timeline at playhead", "បិទភ្ជាប់ឈុតដែលបានចម្លងត្រង់ក្បាលចាក់", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_freeze_2s", StudioToolCategory.EDITING, "Freeze Frame (2s)", "បង្កករូបភាព 2 វិនាទី", "Insert a 2-second still freeze frame at playhead", "បន្ថែមឈុតបង្កករូបភាព 2 វិនាទី", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_freeze_4s", StudioToolCategory.EDITING, "Freeze Frame (4s)", "បង្កករូបភាព 4 វិនាទី", "Insert a 4-second dramatic hold frame at playhead", "បន្ថែមឈុតបង្កករូបភាព 4 វិនាទី", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_reverse", StudioToolCategory.EDITING, "Reverse Clip", "ចាក់បញ្រ្ចាស", "Toggle reverse playback direction on selected clip", "បើក ឬបិទការចាក់វីដេអូបញ្រ្ចាស", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_merge_next", StudioToolCategory.EDITING, "Merge With Next", "រួមបញ្ចូលឈុតបន្ទាប់", "Combine selected clip with the next adjacent clip", "រួមបញ្ចូលឈុតជាមួយឈុតបន្ទាប់", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_replace_media", StudioToolCategory.EDITING, "Replace Clip Media", "ជំនួសវីដេអូ/រូបភាព", "Swap media file while preserving edits and timing", "ប្តូរឯកសារវីដេអូ ឬរូបភាពថ្មីជំនួស", EditorBottomSheetType.EDIT, requiresReplacePick = true),
        StudioToolDefinition("edit_rotate_90", StudioToolCategory.EDITING, "Rotate 90° CW", "បង្វិល 90° ស្តាំ", "Rotate selected clip 90 degrees clockwise", "បង្វិលឈុត 90 ដឺក្រេតាមទ្រនិចនាឡិកា", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_rotate_ccw", StudioToolCategory.EDITING, "Rotate 90° CCW", "បង្វិល 90° ឆ្វេង", "Rotate selected clip 90 degrees counter-clockwise", "បង្វិលឈុត 90 ដឺក្រេបញ្រ្ចាសទ្រនិចនាឡិកា", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_flip_h", StudioToolCategory.EDITING, "Flip Horizontal", "ត្រឡប់ផ្ដេក", "Mirror clip left-to-right horizontally", "ឆ្លុះរូបភាពឆ្វេងទៅស្តាំ", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_flip_v", StudioToolCategory.EDITING, "Flip Vertical", "ត្រឡប់បញ្ឈរ", "Flip clip upside-down vertically", "ត្រឡប់រូបភាពលើចុះក្រោម", EditorBottomSheetType.EDIT),
        StudioToolDefinition("edit_nudge_forward", StudioToolCategory.EDITING, "Nudge Clip +0.5s", "រំកិលទៅមុខ +0.5s", "Shift selected clip 500ms later on timeline", "រំកិលឈុតទៅមុខ 0.5 វិនាទី", EditorBottomSheetType.EDIT),

        // =====================================================================
        // 2. TIMELINE & TRACK CONTROL (16 tools)
        // =====================================================================
        StudioToolDefinition("tl_nudge_back", StudioToolCategory.TIMELINE, "Nudge Clip -0.5s", "រំកិលថយក្រោយ -0.5s", "Shift selected clip 500ms earlier on timeline", "រំកិលឈុតថយក្រោយ 0.5 វិនាទី", EditorBottomSheetType.EDIT),
        StudioToolDefinition("tl_step_next_frame", StudioToolCategory.TIMELINE, "Step Next Frame", "ទៅមុខ 1 ស៊ុម", "Advance playhead by one single video frame", "រំកិលក្បាលចាក់ទៅមុខ 1 ស៊ុម", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_step_prev_frame", StudioToolCategory.TIMELINE, "Step Prev Frame", "ថយក្រោយ 1 ស៊ុម", "Move playhead back by one single video frame", "រំកិលក្បាលចាក់ថយក្រោយ 1 ស៊ុម", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_snap_toggle", StudioToolCategory.TIMELINE, "Toggle Snap Grid", "បើក/បិទ Snap", "Enable or disable magnetic clip edge snapping", "បើក ឬបិទការភ្ជាប់ឈុតស្វ័យប្រវត្តិ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_zoom_in", StudioToolCategory.TIMELINE, "Zoom Timeline In", "ពង្រីកតារាងពេល", "Magnify timeline scale for frame-accurate cuts", "ពង្រីកតារាងពេលសម្រាប់កាត់លម្អិត", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_zoom_out", StudioToolCategory.TIMELINE, "Zoom Timeline Out", "បង្រួមតារាងពេល", "Zoom out to overview the full sequence", "បង្រួមតារាងពេលដើម្បីមើលឈុតទាំងអស់", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_zoom_fit", StudioToolCategory.TIMELINE, "Reset Timeline Zoom", "កំណត់ទំហំតារាងដើម", "Restore timeline magnification back to 1.0x", "កំណត់ពង្រីកតារាងពេលទៅ 1.0x វិញ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_focus_video", StudioToolCategory.TIMELINE, "Focus Video Track", "ផ្តោតលើគន្លងវីដេអូ", "Isolate the Video track lane for clean cutting", "បង្ហាញតែគន្លងវីដេអូ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_focus_audio", StudioToolCategory.TIMELINE, "Focus Audio Track", "ផ្តោតលើគន្លងសំឡេង", "Isolate the Audio track lane for waveform mixing", "បង្ហាញតែគន្លងសំឡេង", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_focus_text", StudioToolCategory.TIMELINE, "Focus Text Track", "ផ្តោតលើគន្លងអក្សរ", "Isolate the Text track lane for title timing", "បង្ហាញតែគន្លងអក្សរ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_focus_subs", StudioToolCategory.TIMELINE, "Focus Captions Track", "ផ្តោតលើចំណងជើងរង", "Isolate the Subtitles lane for caption timing", "បង្ហាញតែគន្លងចំណងជើងរង", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_show_all_tracks", StudioToolCategory.TIMELINE, "Show All Tracks", "បង្ហាញគន្លងទាំងអស់", "Return timeline to full multi-track view", "ត្រឡប់ទៅការបង្ហាញគន្លងទាំងអស់", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_lock_video", StudioToolCategory.TIMELINE, "Lock/Unlock Video", "ចាក់សោគន្លងវីដេអូ", "Protect Video track from accidental moves", "ចាក់សោ ឬដោះសោគន្លងវីដេអូ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_mute_video", StudioToolCategory.TIMELINE, "Mute/Unmute Video", "បិទ/បើកសំឡេងវីដេអូ", "Toggle original audio output on Video track", "បិទ ឬបើកសំឡេងដើមរបស់វីដេអូ", EditorBottomSheetType.NONE),
        StudioToolDefinition("tl_add_marker", StudioToolCategory.TIMELINE, "Drop Cut Marker", "ដាក់សញ្ញាសម្គាល់", "Place a named timeline cut marker at playhead", "ដាក់សញ្ញាសម្គាល់ត្រង់ក្បាលចាក់", EditorBottomSheetType.EDIT),
        StudioToolDefinition("tl_proxy_mode", StudioToolCategory.TIMELINE, "Toggle Proxy Mode", "បើក/បិទ Proxy", "Switch proxy editing mode for smoother scrubbing", "បើក ឬបិទមុខងារ Proxy សម្រាប់ការកាត់រលូន", EditorBottomSheetType.EDIT),

        // =====================================================================
        // 3. VIDEO TRANSFORM, SPEED & CANVAS (24 tools)
        // =====================================================================
        StudioToolDefinition("vid_speed_025", StudioToolCategory.VIDEO, "Ultra Slow-Mo 0.25x", "ចាក់យឺតខ្លាំង 0.25x", "Quarter-speed slow motion with pitch lock", "បន្ថយល្បឿនដល់ 0.25x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_050", StudioToolCategory.VIDEO, "Slow Motion 0.5x", "ចាក់យឺត 0.5x", "Half-speed smooth cinematic slow motion", "បន្ថយល្បឿនដល់ 0.5x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_075", StudioToolCategory.VIDEO, "Smooth Slow 0.75x", "ចាក់យឺតតិច 0.75x", "Subtle 0.75x dreamy slow pace", "បន្ថយល្បឿនដល់ 0.75x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_100", StudioToolCategory.VIDEO, "Normal Speed 1.0x", "ល្បឿនធម្មតា 1.0x", "Reset clip speed back to real-time 1.0x", "កំណត់ល្បឿនឈុតទៅ 1.0x វិញ", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_150", StudioToolCategory.VIDEO, "Fast Pace 1.5x", "លឿន 1.5x", "Energetic 1.5x vlog pacing with pitch preserve", "បង្កើនល្បឿនឈុតដល់ 1.5x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_200", StudioToolCategory.VIDEO, "Double Speed 2.0x", "លឿនទ្វេដង 2.0x", "2x hyper-cut pacing for montage clips", "បង្កើនល្បឿនឈុតដល់ 2.0x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_speed_400", StudioToolCategory.VIDEO, "Timelapse 4.0x", "លឿនខ្លាំង 4.0x", "4x timelapse velocity boost", "បង្កើនល្បឿនឈុតដល់ 4.0x", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ramp_montage", StudioToolCategory.VIDEO, "Ramp: Montage Curve", "ខ្សែកោង Montage", "Apply Montage velocity ramp preset", "ប្រើខ្សែកោងល្បឿន Montage", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ramp_hero", StudioToolCategory.VIDEO, "Ramp: Hero Slow", "ខ្សែកោង Hero", "Fast entry dropping into dramatic slow-mo peak", "ប្រើខ្សែកោងល្បឿន Hero", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ramp_bullet", StudioToolCategory.VIDEO, "Ramp: Bullet Time", "ខ្សែកោង Bullet", "Sharp speed drop for impact freeze feel", "ប្រើខ្សែកោងល្បឿន Bullet", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ramp_flash_in", StudioToolCategory.VIDEO, "Ramp: Flash In", "ខ្សែកោង Flash In", "Fast whip ramp-in settling to normal speed", "ប្រើខ្សែកោងល្បឿន Flash In", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ramp_flash_out", StudioToolCategory.VIDEO, "Ramp: Flash Out", "ខ្សែកោង Flash Out", "Accelerate out cleanly into the next cut", "ប្រើខ្សែកោងល្បឿន Flash Out", EditorBottomSheetType.SPEED),
        StudioToolDefinition("vid_ratio_9_16", StudioToolCategory.VIDEO, "Canvas 9:16 Reels", "ខ្នាត 9:16 Reels", "Vertical 9:16 format for TikTok, Reels & Shorts", "ប្តូរខ្នាតបញ្ឈរ 9:16", EditorBottomSheetType.CANVAS, defaultAspectRatio = "9:16"),
        StudioToolDefinition("vid_ratio_16_9", StudioToolCategory.VIDEO, "Canvas 16:9 YouTube", "ខ្នាត 16:9 YouTube", "Widescreen 16:9 landscape format", "ប្តូរខ្នាតផ្តេក 16:9", EditorBottomSheetType.CANVAS, defaultAspectRatio = "16:9"),
        StudioToolDefinition("vid_ratio_1_1", StudioToolCategory.VIDEO, "Canvas 1:1 Square", "ខ្នាត 1:1 ការ៉េ", "Square 1:1 social feed canvas", "ប្តូរខ្នាតការ៉េ 1:1", EditorBottomSheetType.CANVAS, defaultAspectRatio = "1:1"),
        StudioToolDefinition("vid_ratio_4_3", StudioToolCategory.VIDEO, "Canvas 4:3 Classic", "ខ្នាត 4:3 បុរាណ", "Retro 4:3 film academy framing", "ប្តូរខ្នាត 4:3", EditorBottomSheetType.CANVAS, defaultAspectRatio = "4:3"),
        StudioToolDefinition("vid_ratio_3_4", StudioToolCategory.VIDEO, "Canvas 3:4 Portrait", "ខ្នាត 3:4 បញ្ឈរ", "Tall 3:4 portrait social card framing", "ប្តូរខ្នាត 3:4", EditorBottomSheetType.CANVAS, defaultAspectRatio = "3:4"),
        StudioToolDefinition("vid_ratio_21_9", StudioToolCategory.VIDEO, "Canvas 21:9 Cinema", "ខ្នាត 21:9 ភាពយន្ត", "Ultra-wide anamorphic 21:9 cinema frame", "ប្តូរខ្នាតភាពយន្ត 21:9", EditorBottomSheetType.CANVAS, defaultAspectRatio = "21:9"),
        StudioToolDefinition("vid_scale_fit", StudioToolCategory.VIDEO, "Scale Mode: Fit", "សមល្មមស៊ុម (Fit)", "Show entire clip inside frame without cropping", "បង្ហាញរូបភាពពេញក្នុងស៊ុម", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("vid_scale_fill", StudioToolCategory.VIDEO, "Scale Mode: Fill", "ពេញស៊ុម (Fill)", "Crop cleanly to fill entire viewport edge-to-edge", "ពង្រីករូបភាពឱ្យពេញស៊ុម", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("vid_scale_stretch", StudioToolCategory.VIDEO, "Scale Mode: Stretch", "ពន្លាតពេញ (Stretch)", "Stretch frame bounds to match canvas", "ពន្លាតរូបភាពពេញផ្ទៃ", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("vid_zoom_120", StudioToolCategory.VIDEO, "Punch-In Zoom 120%", "ពង្រីកឈុត 120%", "Scale selected clip up 1.2x for punch-in cut", "ពង្រីកឈុតឡើង 120%", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("vid_perspective_tilt", StudioToolCategory.VIDEO, "3D Perspective Tilt", "បត់ផ្ទៃ 3D", "Apply dynamic 12-degree 3D perspective tilt", "បន្ថែមមុំបត់ផ្ទៃ 3D", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("vid_stabilize", StudioToolCategory.VIDEO, "Camera Stabilize", "ទប់លំនឹងកាមេរ៉ា", "Enable smooth stabilization & 1.08x safe crop", "បើកមុខងារទប់លំនឹងវីដេអូ", EditorBottomSheetType.TRACKING),

        // =====================================================================
        // 4. AUDIO, MIXING, SFX & VOICE (24 tools)
        // =====================================================================
        StudioToolDefinition("aud_import_music", StudioToolCategory.AUDIO, "Import Local Music", "បញ្ចូលភ្លេងពីទូរសព្ទ", "Pick MP3/WAV/M4A music onto the Audio lane", "ជ្រើសរើសឯកសារភ្លេងបញ្ចូលក្នុងតារាងពេល", EditorBottomSheetType.AUDIO, requiresAudioPick = true),
        StudioToolDefinition("aud_voiceover", StudioToolCategory.AUDIO, "Voiceover Recorder", "ថតសំឡេងបញ្ចូល", "Open studio microphone voiceover recording deck", "បើកឧបករណ៍ថតសំឡេងផ្ទាល់", EditorBottomSheetType.AUDIO, openSheetAfterRun = true),
        StudioToolDefinition("aud_extract", StudioToolCategory.AUDIO, "Extract Audio Copy", "ទាញយកសំឡេងចេញ", "Copy audio track from selected video onto Audio lane", "ចម្លងសំឡេងពីវីដេអូមកគន្លងសំឡេង", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_detach", StudioToolCategory.AUDIO, "Detach Video Audio", "ផ្តាច់សំឡេងពីវីដេអូ", "Separate audio onto Audio lane and mute video clip", "ផ្តាច់សំឡេងទៅគន្លងដាច់ដោយឡែក", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_vol_mute", StudioToolCategory.AUDIO, "Mute Selected Clip", "បិទសំឡេងឈុត", "Silence audio output on selected clip", "បិទសំឡេងឈុតដែលបានជ្រើស", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_vol_50", StudioToolCategory.AUDIO, "Volume 50% Bed", "សំឡេង 50%", "Set balanced background music level at 50%", "កំណត់កម្រិតសំឡេង 50%", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_vol_100", StudioToolCategory.AUDIO, "Volume 100% Reset", "សំឡេង 100%", "Restore clip volume to full 100%", "កំណត់សំឡេងទៅ 100% វិញ", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_vol_150", StudioToolCategory.AUDIO, "Volume Boost 150%", "បង្កើនសំឡេង 150%", "Boost quiet audio clips up to 150% gain", "បង្កើនកម្រិតសំឡេងដល់ 150%", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_fade_in_1s", StudioToolCategory.AUDIO, "Audio Fade In (1s)", "សំឡេងលេចឡើង 1s", "Apply smooth 1-second audio fade-in ramp", "បន្ថែមសំឡេងលេចឡើងបន្តិចម្តងៗ 1 វិនាទី", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_fade_out_1s", StudioToolCategory.AUDIO, "Audio Fade Out (1s)", "សំឡេងបន្ថយចុះ 1s", "Apply smooth 1-second audio fade-out ramp", "បន្ថែមសំឡេងបន្ថយចុះបន្តិចម្តងៗ 1 វិនាទី", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_normalize", StudioToolCategory.AUDIO, "Normalize Loudness", "សម្រួលកម្រិតសំឡេង", "Auto-balance loudness and enable audio normalization", "សម្រួលកម្រិតសំឡេងឱ្យស្មើគ្នា", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_ducking", StudioToolCategory.AUDIO, "Auto Audio Ducking", "បន្ថយភ្លេងពេលនិយាយ", "Automatically lower music under speech/voiceover", "បន្ថយសំឡេងភ្លេងស្វ័យប្រវត្តិពេលមានសំឡេងនិយាយ", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_eq_bass", StudioToolCategory.AUDIO, "EQ: Bass Boost", "EQ បង្កើនបាស", "Enhance low-end punch (+6dB bass EQ preset)", "បង្កើនសំឡេងបាសឱ្យធ្ងន់", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_eq_vocal", StudioToolCategory.AUDIO, "EQ: Vocal Clarity", "EQ សំឡេងច្បាស់", "Crisp voice presence boost for talking-head videos", "ធ្វើឱ្យសំឡេងនិយាយច្បាស់ជាងមុន", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_eq_podcast", StudioToolCategory.AUDIO, "EQ: Warm Podcast", "EQ ផតខាស់កក់ក្តៅ", "Warm broadcast vocal tone with subtle bass lift", "ស្ទីលសំឡេងផតខាស់កក់ក្តៅ", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_pitch_up", StudioToolCategory.AUDIO, "Pitch Shift +3", "បង្កើនសូរ +3", "Raise audio pitch by 3 semitones", "ដំឡើងកម្រិតសូរសំឡេង +3", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_pitch_down", StudioToolCategory.AUDIO, "Pitch Shift -3", "បន្ថយសូរ -3", "Deepen audio pitch by 3 semitones", "បន្ថយកម្រិតសូរសំឡេង -3", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_beat_marker", StudioToolCategory.AUDIO, "Drop Beat Marker", "ដាក់ចំណុចចង្វាក់", "Mark a music beat cut point at the playhead", "ដាក់សញ្ញាចង្វាក់ភ្លេងត្រង់ក្បាលចាក់", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_whoosh", StudioToolCategory.AUDIO, "SFX: Cinematic Whoosh", "សំឡេង Whoosh", "Add offline synthesized transition whoosh WAV", "បន្ថែមសំឡេង Whoosh ប្តូរឈុត", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_riser", StudioToolCategory.AUDIO, "SFX: Tension Riser", "សំឡេង Riser", "Add synthesized upward tension build-up WAV", "បន្ថែមសំឡេងឡើងកម្រិត Riser", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_pop", StudioToolCategory.AUDIO, "SFX: UI Pop", "សំឡេង Pop", "Add crisp notification/title pop sound effect", "បន្ថែមសំឡេងលោត Pop", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_impact", StudioToolCategory.AUDIO, "SFX: Sub Impact", "សំឡេង Bass Impact", "Add deep cinematic sub-bass drop impact WAV", "បន្ថែមសំឡេងបុកបាសខ្លាំង", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_shutter", StudioToolCategory.AUDIO, "SFX: Camera Shutter", "សំឡេងថតរូប", "Add realistic camera click shutter sound effect", "បន្ថែមសំឡេងចុចកាមេរ៉ា", EditorBottomSheetType.AUDIO),
        StudioToolDefinition("aud_sfx_glitch", StudioToolCategory.AUDIO, "SFX: Glitch Zap", "សំឡេង Glitch", "Add electronic glitch zap sound effect WAV", "បន្ថែមសំឡេង Glitch អេឡិចត្រូនិក", EditorBottomSheetType.AUDIO),

        // =====================================================================
        // 5. TEXT & KHMER TYPOGRAPHY (20 tools)
        // =====================================================================
        StudioToolDefinition("txt_headline", StudioToolCategory.TEXT, "Add Studio Headline", "បន្ថែមចំណងជើងធំ", "Insert crisp headline title onto the Text track", "បន្ថែមអក្សរចំណងជើងថ្មីលើតារាងពេល", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_khmer_koulen", StudioToolCategory.TEXT, "Khmer Koulen Poster", "អក្សរខ្មែរ Koulen", "Bold Khmer display title using Koulen typeface", "បន្ថែមអក្សរខ្មែរពុម្ព Koulen", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_khmer_battambang", StudioToolCategory.TEXT, "Khmer Battambang", "អក្សរខ្មែរ Battambang", "Classic Khmer storytelling serif title", "បន្ថែមអក្សរខ្មែរពុម្ព Battambang", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_khmer_kantumruy", StudioToolCategory.TEXT, "Khmer Kantumruy", "អក្សរខ្មែរ Kantumruy", "Clean modern Khmer sans-serif title", "បន្ថែមអក្សរខ្មែរពុម្ព Kantumruy Pro", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_space_grotesk", StudioToolCategory.TEXT, "Modern Tech Title", "អក្សរ Space Grotesk", "Geometric Space Grotesk display heading", "បន្ថែមអក្សរពុម្ព Space Grotesk", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_mono_timecode", StudioToolCategory.TEXT, "Mono Timecode Stamp", "អក្សរម៉ោង Mono", "JetBrains Mono camera REC timestamp badge", "បន្ថែមអក្សរម៉ោងកាមេរ៉ា Mono", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_jakarta_clean", StudioToolCategory.TEXT, "Editorial Clean Title", "អក្សរ Plus Jakarta", "Minimal Plus Jakarta Sans chapter title", "បន្ថែមអក្សរពុម្ព Plus Jakarta Sans", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_color_amber", StudioToolCategory.TEXT, "Text Color: Amber", "ពណ៌អក្សរ លឿងមាស", "Style selected text in warm studio amber #FFB020", "ប្តូរពណ៌អក្សរទៅជាលឿងមាស", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_color_white", StudioToolCategory.TEXT, "Text Color: White", "ពណ៌អក្សរ ស", "Style selected text in crisp pure white", "ប្តូរពណ៌អក្សរទៅជាពណ៌ស", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_color_cyan", StudioToolCategory.TEXT, "Text Color: Neon Cyan", "ពណ៌អក្សរ ខៀវភ្លឺ", "Style selected text in electric cyan #38BDF8", "ប្តូរពណ៌អក្សរទៅជាខៀវភ្លឺ", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_color_emerald", StudioToolCategory.TEXT, "Text Color: Emerald", "ពណ៌អក្សរ បៃតង", "Style selected text in emerald green #22B573", "ប្តូរពណ៌អក្សរទៅជាបៃតង", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_color_rose", StudioToolCategory.TEXT, "Text Color: Rose Pink", "ពណ៌អក្សរ ផ្កាឈូក", "Style selected text in vibrant rose #FB7185", "ប្តូរពណ៌អក្សរទៅជាផ្កាឈូក", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_size_large", StudioToolCategory.TEXT, "Big Title Size (32sp)", "ទំហំអក្សរធំ 32sp", "Set bold impact display font size to 32sp", "ដំឡើងទំហំអក្សរដល់ 32sp", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_size_compact", StudioToolCategory.TEXT, "Compact Text (18sp)", "ទំហំអក្សរតូច 18sp", "Set subtle editorial font size to 18sp", "កំណត់ទំហំអក្សរតូច 18sp", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_align_start", StudioToolCategory.TEXT, "Align Text Left", "តម្រឹមអក្សរឆ្វេង", "Left-align selected text or caption clip", "តម្រឹមអក្សរទៅខាងឆ្វេង", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_align_center", StudioToolCategory.TEXT, "Align Text Center", "តម្រឹមអក្សរកណ្តាល", "Center-align selected text or caption clip", "តម្រឹមអក្សរនៅកណ្តាល", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_align_end", StudioToolCategory.TEXT, "Align Text Right", "តម្រឹមអក្សរស្តាំ", "Right-align selected text or caption clip", "តម្រឹមអក្សរទៅខាងស្តាំ", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_glow_neon", StudioToolCategory.TEXT, "Neon Text Glow", "ពន្លឺជុំវិញអក្សរ", "Add bright outer neon glow halo around text", "បន្ថែមពន្លឺរស្មីជុំវិញអក្សរ", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_wide_tracking", StudioToolCategory.TEXT, "Cinema Wide Tracking", "គម្លាតអក្សរភាពយន្ត", "Apply 3.5sp cinematic wide letter spacing", "ពង្រីកគម្លាតតួអក្សរបែបភាពយន្ត", EditorBottomSheetType.TEXT),
        StudioToolDefinition("txt_tts_speak", StudioToolCategory.TEXT, "Text-to-Speech Read", "អានអក្សរជាសំឡេង", "Speak selected text aloud via Android TTS engine", "អានអក្សរដោយប្រើសំឡេង TTS", EditorBottomSheetType.TEXT),

        // =====================================================================
        // 6. CAPTIONS & SUBTITLES (10 tools)
        // =====================================================================
        StudioToolDefinition("cap_add_subtitle", StudioToolCategory.CAPTIONS, "Add Timed Subtitle", "បន្ថែមចំណងជើងរង", "Place a new subtitle caption at current playhead", "បន្ថែមចំណងជើងរងថ្មីត្រង់ក្បាលចាក់", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_add_khmer_sub", StudioToolCategory.CAPTIONS, "Add Khmer Subtitle", "ចំណងជើងរងភាសាខ្មែរ", "Insert Khmer caption styled with Kantumruy Pro", "បន្ថែមចំណងជើងរងភាសាខ្មែរ", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_karaoke_on", StudioToolCategory.CAPTIONS, "Karaoke Highlight", "រចនាបថខារ៉ាអូខេ", "Enable amber bordered karaoke word-box style", "បើកស៊ុមពណ៌លឿងបែបខារ៉ាអូខេ", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_speaker_host", StudioToolCategory.CAPTIONS, "Tag Speaker: Host", "ស្លាកអ្នកនិយាយ Host", "Prefix subtitle line with Host speaker label", "ដាក់ឈ្មោះអ្នកនិយាយ Host", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_speaker_guest", StudioToolCategory.CAPTIONS, "Tag Speaker: Guest", "ស្លាកអ្នកនិយាយ Guest", "Prefix subtitle line with Guest speaker label", "ដាក់ឈ្មោះអ្នកនិយាយ Guest", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_merge_next", StudioToolCategory.CAPTIONS, "Merge Next Subtitle", "រួមចំណងជើងរងបន្ទាប់", "Join selected subtitle with the following caption", "រួមបញ្ចូលចំណងជើងរងពីរជាមួយគ្នា", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_import_srt", StudioToolCategory.CAPTIONS, "Generate 3-Cue SRT", "បញ្ចូលគំរូ .SRT", "Import a 3-segment timed SRT sequence onto track", "បញ្ចូលចំណងជើងរង 3 ឈុតតាមទម្រង់ SRT", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_export_srt", StudioToolCategory.CAPTIONS, "Export .SRT File", "នាំចេញឯកសារ .SRT", "Compile all timeline captions into standard .SRT", "បម្លែងចំណងជើងរងទាំងអស់ជាទម្រង់ .SRT", EditorBottomSheetType.CAPTIONS, openSheetAfterRun = true),
        StudioToolDefinition("cap_style_yellow", StudioToolCategory.CAPTIONS, "Cinema Yellow Subs", "ចំណងជើងពណ៌លឿង", "Classic movie yellow subtitle typography", "រចនាចំណងជើងរងពណ៌លឿងបែបភាពយន្ត", EditorBottomSheetType.CAPTIONS),
        StudioToolDefinition("cap_style_white_box", StudioToolCategory.CAPTIONS, "High-Contrast Boxed", "ប្រអប់អក្សរច្បាស់", "Crisp white subtitles on dark frosted pill box", "អក្សរសក្នុងប្រអប់ងងឹតច្បាស់ល្អ", EditorBottomSheetType.CAPTIONS),

        // =====================================================================
        // 7. VISUAL EFFECTS VAULT (24 tools)
        // =====================================================================
        StudioToolDefinition("fx_camera_shake", StudioToolCategory.EFFECTS, "FX: Camera Shake", "បែបផែន រញ្ជួយកាមេរ៉ា", "Add dynamic handheld impact shake effect clip", "បន្ថែមបែបផែនរញ្ជួយកាមេរ៉ា", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_kinetic_zoom", StudioToolCategory.EFFECTS, "FX: Kinetic Zoom", "បែបផែន ពង្រីករហ័ស", "Add punchy rhythmic zoom-pulse effect clip", "បន្ថែមបែបផែនពង្រីកលោតតាមចង្វាក់", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_spin_pulse", StudioToolCategory.EFFECTS, "FX: Spin Pulse", "បែបផែន បង្វិលញ័រ", "Add rotational beat pulse effect clip", "បន្ថែមបែបផែនបង្វិលញ័រ", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_whip_pan", StudioToolCategory.EFFECTS, "FX: Whip Pan", "បែបផែន បោកឆ្វេងស្តាំ", "Add high-speed horizontal whip pan streak", "បន្ថែមបែបផែនបោកផ្ដេករហ័ស", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_motion_blur", StudioToolCategory.EFFECTS, "FX: Motion Blur", "បែបផែន ព្រាលចលនា", "Add smooth directional motion blur overlay", "បន្ថែមបែបផែនព្រាលតាមចលនា", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_bokeh", StudioToolCategory.EFFECTS, "FX: Anamorphic Bokeh", "បែបផែន Bokeh", "Add dreamy cinema out-of-focus bokeh layer", "បន្ថែមបែបផែនព្រាល Bokeh", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_directional_blur", StudioToolCategory.EFFECTS, "FX: Directional Blur", "បែបផែន ព្រាលទិសដៅ", "Add sleek directional speed blur effect", "បន្ថែមបែបផែនព្រាលតាមទិសដៅ", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_zoom_blur", StudioToolCategory.EFFECTS, "FX: Zoom Blur", "បែបផែន ព្រាលពង្រីក", "Add radial speed-tunnel zoom blur effect", "បន្ថែមបែបផែនព្រាលពង្រីកពីកណ្តាល", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_radial_blur", StudioToolCategory.EFFECTS, "FX: Radial Blur", "បែបផែន ព្រាលរង្វង់", "Add circular halo focus blur effect", "បន្ថែមបែបផែនព្រាលជារង្វង់", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_digital_glitch", StudioToolCategory.EFFECTS, "FX: Digital Glitch", "បែបផែន Glitch", "Add cyberpunk digital glitch disruption clip", "បន្ថែមបែបផែន Glitch ឌីជីថល", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_rgb_split", StudioToolCategory.EFFECTS, "FX: RGB Split", "បែបផែន បំបែកពណ៌ RGB", "Add chromatic red/blue channel separation FX", "បន្ថែមបែបផែនបំបែកពណ៌ RGB", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_datamosh", StudioToolCategory.EFFECTS, "FX: Datamosh", "បែបផែន Datamosh", "Add stylized compression smear effect clip", "បន្ថែមបែបផែន Datamosh", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_flicker", StudioToolCategory.EFFECTS, "FX: Strobe Flicker", "បែបផែន ភ្លឹបភ្លែត", "Add high-energy music video strobe flicker", "បន្ថែមបែបផែនភ្លឹបភ្លែត", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_lens_flare", StudioToolCategory.EFFECTS, "FX: Lens Flare", "បែបផែន ពន្លឺឡេន", "Add horizontal anamorphic lens flare streak", "បន្ថែមបែបផែនពន្លឺឡេនភាពយន្ត", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_neon_glow", StudioToolCategory.EFFECTS, "FX: Neon Glow", "បែបផែន ពន្លឺណេអុង", "Add radiant electric highlight glow effect", "បន្ថែមបែបផែនពន្លឺណេអុង", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_bloom", StudioToolCategory.EFFECTS, "FX: Soft Bloom", "បែបផែន ពន្លឺទន់", "Add dreamy halation bloom over bright areas", "បន្ថែមបែបផែនពន្លឺទន់", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_light_leak", StudioToolCategory.EFFECTS, "FX: Warm Light Leak", "បែបផែន ពន្លឺធ្លាយ", "Add analog 35mm golden amber light leak", "បន្ថែមបែបផែនពន្លឺធ្លាយបែបហ្វីល", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_vhs_1998", StudioToolCategory.EFFECTS, "FX: VHS 1998", "បែបផែន កាសែត VHS", "Add retro camcorder scanlines & VHS look", "បន្ថែមបែបផែនកាសែត VHS ឆ្នាំ 1998", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_film_grain", StudioToolCategory.EFFECTS, "FX: 35mm Film Grain", "បែបផែន គ្រាប់ហ្វីល", "Add organic cinema grain texture overlay", "បន្ថែមគ្រាប់ហ្វីល 35mm", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_crt_scanlines", StudioToolCategory.EFFECTS, "FX: CRT Scanlines", "បែបផែន ឆ្នូត CRT", "Add authentic CRT television scanline bands", "បន្ថែមឆ្នូតទូរទស្សន៍ CRT", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_film_burn", StudioToolCategory.EFFECTS, "FX: Film Burn", "បែបផែន ឆេះហ្វីល", "Add warm orange celluloid film burn flash", "បន្ថែមបែបផែនឆេះហ្វីល", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_wave", StudioToolCategory.EFFECTS, "FX: Wave Distortion", "បែបផែន រលក", "Add fluid aquatic ripple wave warp effect", "បន្ថែមបែបផែនរលកទឹក", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_fisheye", StudioToolCategory.EFFECTS, "FX: Fisheye Lens", "បែបផែន ភ្នែកត្រី", "Add wide-angle skate-video fisheye warp", "បន្ថែមបែបផែនឡេនភ្នែកត្រី", EditorBottomSheetType.EFFECTS),
        StudioToolDefinition("fx_golden_sparks", StudioToolCategory.EFFECTS, "FX: Golden Sparks", "បែបផែន ផ្កាភ្លើងមាស", "Add floating warm golden ember particles", "បន្ថែមផ្កាភ្លើងពណ៌មាស", EditorBottomSheetType.EFFECTS),

        // =====================================================================
        // 8. FILTERS & PRO COLOR GRADING (24 tools)
        // =====================================================================
        StudioToolDefinition("clr_filter_cinematic", StudioToolCategory.COLOR, "Filter: Cinematic", "តម្រង ភាពយន្ត", "Rich contrast & cool shadows cinema grade", "តម្រងពណ៌បែបភាពយន្ត", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_film", StudioToolCategory.COLOR, "Filter: 35mm Film", "តម្រង ហ្វីល 35mm", "Balanced analog film emulsion color tone", "តម្រងពណ៌ហ្វីល 35mm", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_vintage", StudioToolCategory.COLOR, "Filter: Vintage", "តម្រង បុរាណ", "Warm nostalgic golden-hour vintage palette", "តម្រងពណ៌បុរាណកក់ក្តៅ", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_warm", StudioToolCategory.COLOR, "Filter: Golden Warm", "តម្រង កក់ក្តៅ", "Sun-kissed warm skin and amber glow", "តម្រងពណ៌កក់ក្តៅ", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_cool", StudioToolCategory.COLOR, "Filter: Arctic Cool", "តម្រង ត្រជាក់", "Clean crisp blue-tinted modern look", "តម្រងពណ៌ត្រជាក់ស្រទន់", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_bw", StudioToolCategory.COLOR, "Filter: Black & White", "តម្រង ស ខ្មៅ", "Classic monochrome high-contrast black & white", "តម្រងពណ៌ស ខ្មៅ", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_portrait", StudioToolCategory.COLOR, "Filter: Portrait Skin", "តម្រង រូបមនុស្ស", "Flattering natural tones tuned for faces", "តម្រងពណ៌សម្រាប់រូបមនុស្ស", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_nature", StudioToolCategory.COLOR, "Filter: Vivid Nature", "តម្រង ធម្មជាតិ", "Fresh vibrant greens and sky blues", "តម្រងពណ៌ធម្មជាតិស្រស់ស្អាត", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_night", StudioToolCategory.COLOR, "Filter: Cyber Night", "តម្រង រាត្រី", "Deep night shadows with neon city contrast", "តម្រងពណ៌ពេលយប់", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_urban", StudioToolCategory.COLOR, "Filter: Urban Street", "តម្រង ទីក្រុង", "Punchy desaturated street-photography grade", "តម្រងពណ៌បែបទីក្រុង", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_moody", StudioToolCategory.COLOR, "Filter: Moody Dark", "តម្រង ងងឹតស៊ីជម្រៅ", "Dramatic moody shadows with muted highlights", "តម្រងពណ៌ងងឹតស៊ីជម្រៅ", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_retro", StudioToolCategory.COLOR, "Filter: Retro Matte", "តម្រង Retro", "Lifted matte blacks and faded retro color", "តម្រងពណ៌ Retro", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_fade", StudioToolCategory.COLOR, "Filter: Soft Fade", "តម្រង ស្រទន់", "Airy matte film fade with gentle contrast", "តម្រងពណ៌ស្រទន់", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_filter_none", StudioToolCategory.COLOR, "Clear Filter Preset", "លុបតម្រងពណ៌", "Remove active LUT/filter back to original", "ដកតម្រងពណ៌ចេញវិញ", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_auto_grade", StudioToolCategory.COLOR, "Auto Color Enhance", "កែពណ៌ស្វ័យប្រវត្តិ", "One-tap balanced exposure, contrast & clarity", "កែពន្លឺ និងពណ៌ស្វ័យប្រវត្តិ", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_color_match", StudioToolCategory.COLOR, "Match Shot Color", "ផ្គូផ្គងពណ៌ឈុត", "Harmonize color balance across adjacent cuts", "ផ្គូផ្គងពណ៌ឱ្យស៊ីគ្នារវាងឈុត", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_bright_boost", StudioToolCategory.COLOR, "Brightness +20%", "បន្ថែមពន្លឺ +20%", "Lift dark footage brightness cleanly", "បង្កើនពន្លឺវីដេអូ +20%", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_contrast_punch", StudioToolCategory.COLOR, "Contrast Punch +30%", "បង្កើនកម្រិតពណ៌ +30%", "Add rich dynamic contrast punch", "បង្កើនកម្រិតពណ៌ +30%", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_sat_vivid", StudioToolCategory.COLOR, "Vivid Saturation +35%", "ពណ៌ដិតច្បាស់ +35%", "Boost color richness and vibrance", "បង្កើនភាពដិតនៃពណ៌ +35%", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_temp_warm", StudioToolCategory.COLOR, "Warm Sunset Temp", "សីតុណ្ហភាពកក់ក្តៅ", "Shift white balance toward golden sunset", "ប្តូរសីតុណ្ហភាពពណ៌ទៅកក់ក្តៅ", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_temp_cool", StudioToolCategory.COLOR, "Cool Blue Temp", "សីតុណ្ហភាពត្រជាក់", "Shift white balance toward crisp steel blue", "ប្តូរសីតុណ្ហភាពពណ៌ទៅត្រជាក់", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_vignette_cinema", StudioToolCategory.COLOR, "Cinema Vignette", "ស្រមោលជ្រុងភាពយន្ត", "Apply subtle 55% edge darkening spotlight", "បន្ថែមស្រមោលងងឹតជុំវិញជ្រុង", EditorBottomSheetType.ADJUST),
        StudioToolDefinition("clr_compare_before", StudioToolCategory.COLOR, "Before / After Toggle", "ប្រៀបធៀបពណ៌ដើម", "Toggle raw original vs graded preview instantly", "បើក ឬបិទការប្រៀបធៀបពណ៌ដើម", EditorBottomSheetType.FILTERS),
        StudioToolDefinition("clr_reset_grade", StudioToolCategory.COLOR, "Reset All Color", "កំណត់ពណ៌ដើមវិញ", "Zero out all color grading sliders cleanly", "កំណត់ការកែពណ៌ទាំងអស់ទៅដើមវិញ", EditorBottomSheetType.ADJUST),

        // =====================================================================
        // 9. TRANSITIONS (16 tools)
        // =====================================================================
        StudioToolDefinition("trn_fade", StudioToolCategory.TRANSITIONS, "Transition: Fade", "ប្តូរឈុត Fade", "Smooth fade to black between clips", "បន្ថែមចលនាប្តូរឈុត Fade", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_dissolve", StudioToolCategory.TRANSITIONS, "Transition: Dissolve", "ប្តូរឈុត Dissolve", "Classic seamless cross-dissolve blend", "បន្ថែមចលនាប្តូរឈុត Dissolve", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_crossfade", StudioToolCategory.TRANSITIONS, "Transition: Crossfade", "ប្តូរឈុត Crossfade", "Soft optical crossfade transition", "បន្ថែមចលនាប្តូរឈុត Crossfade", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_wipe", StudioToolCategory.TRANSITIONS, "Transition: Wipe", "ប្តូរឈុត Wipe", "Clean directional linear edge wipe", "បន្ថែមចលនាប្តូរឈុត Wipe", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_slide_left", StudioToolCategory.TRANSITIONS, "Transition: Slide Left", "ប្តូរឈុត រំកិលឆ្វេង", "Dynamic left-sliding push cut", "បន្ថែមចលនាប្តូរឈុតរំកិលឆ្វេង", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_slide_right", StudioToolCategory.TRANSITIONS, "Transition: Slide Right", "ប្តូរឈុត រំកិលស្តាំ", "Dynamic right-sliding push cut", "បន្ថែមចលនាប្តូរឈុតរំកិលស្តាំ", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_zoom_in", StudioToolCategory.TRANSITIONS, "Transition: Zoom In", "ប្តូរឈុត ពង្រីកចូល", "Fast punch-in zoom transition cut", "បន្ថែមចលនាប្តូរឈុតពង្រីកចូល", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_zoom_out", StudioToolCategory.TRANSITIONS, "Transition: Zoom Out", "ប្តូរឈុត បង្រួមចេញ", "Smooth pull-back zoom-out transition", "បន្ថែមចលនាប្តូរឈុតបង្រួមចេញ", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_spin", StudioToolCategory.TRANSITIONS, "Transition: Spin", "ប្តូរឈុត បង្វិល", "Energetic 180-degree whip spin cut", "បន្ថែមចលនាប្តូរឈុតបង្វិល", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_blur", StudioToolCategory.TRANSITIONS, "Transition: Blur Whip", "ប្តូរឈុត ព្រាលរហ័ស", "Optical blur-whip camera transition", "បន្ថែមចលនាប្តូរឈុតព្រាលរហ័ស", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_glitch", StudioToolCategory.TRANSITIONS, "Transition: Glitch Cut", "ប្តូរឈុត Glitch", "Digital RGB glitch jump transition", "បន្ថែមចលនាប្តូរឈុត Glitch", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_flash", StudioToolCategory.TRANSITIONS, "Transition: White Flash", "ប្តូរឈុត ពន្លឺស", "Bright camera flash cut between beats", "បន្ថែមចលនាប្តូរឈុតពន្លឺស", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_shake", StudioToolCategory.TRANSITIONS, "Transition: Impact Shake", "ប្តូរឈុត រញ្ជួយ", "Heavy beat-drop impact shake cut", "បន្ថែមចលនាប្តូរឈុតរញ្ជួយ", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_3d_cube", StudioToolCategory.TRANSITIONS, "Transition: 3D Cube", "ប្តូរឈុត ប្រអប់ 3D", "Rotating 3D perspective cube flip", "បន្ថែមចលនាប្តូរឈុត 3D Cube", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_match_cut", StudioToolCategory.TRANSITIONS, "Transition: Match Cut", "ប្តូរឈុត Match Cut", "Tight 250ms rhythmic match-cut blend", "បន្ថែមចលនាប្តូរឈុត Match Cut", EditorBottomSheetType.TRANSITION),
        StudioToolDefinition("trn_apply_all", StudioToolCategory.TRANSITIONS, "Dissolve All Cuts", "ដាក់ Dissolve ទាំងអស់", "Apply smooth 500ms Dissolve to every video clip", "ដាក់ចលនា Dissolve លើគ្រប់ឈុតវីដេអូ", EditorBottomSheetType.TRANSITION),

        // =====================================================================
        // 10. KEYFRAMES & MOTION ANIMATION (10 tools)
        // =====================================================================
        StudioToolDefinition("kf_add_pos", StudioToolCategory.KEYFRAMES, "Add Position Keyframe", "បន្ថែម Keyframe ទីតាំង", "Record Position X/Y keyframe at current playhead", "កត់ត្រា Keyframe ទីតាំងត្រង់ក្បាលចាក់", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_add_scale", StudioToolCategory.KEYFRAMES, "Add Scale Keyframe", "បន្ថែម Keyframe ទំហំ", "Record Scale Zoom keyframe at current playhead", "កត់ត្រា Keyframe ទំហំត្រង់ក្បាលចាក់", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_add_rot", StudioToolCategory.KEYFRAMES, "Add Rotation Keyframe", "បន្ថែម Keyframe បង្វិល", "Record Rotation angle keyframe at playhead", "កត់ត្រា Keyframe បង្វិលត្រង់ក្បាលចាក់", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_add_opacity", StudioToolCategory.KEYFRAMES, "Add Opacity Keyframe", "បន្ថែម Keyframe ភាពថ្លា", "Record Opacity fade keyframe at playhead", "កត់ត្រា Keyframe ភាពថ្លាត្រង់ក្បាលចាក់", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_jump_next", StudioToolCategory.KEYFRAMES, "Jump Next Keyframe", "ទៅ Keyframe បន្ទាប់", "Snap playhead forward to the next keyframe", "រំកិលក្បាលចាក់ទៅ Keyframe បន្ទាប់", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_jump_prev", StudioToolCategory.KEYFRAMES, "Jump Prev Keyframe", "ទៅ Keyframe មុន", "Snap playhead backward to the previous keyframe", "រំកិលក្បាលចាក់ទៅ Keyframe មុន", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_ken_burns_in", StudioToolCategory.KEYFRAMES, "Ken Burns Zoom In", "ចលនា Ken Burns ចូល", "Smooth slow zoom-in motion for photos & clips", "បន្ថែមចលនាពង្រីកចូលយឺតៗ", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_ken_burns_out", StudioToolCategory.KEYFRAMES, "Ken Burns Zoom Out", "ចលនា Ken Burns ចេញ", "Smooth slow pull-out motion for photos & clips", "បន្ថែមចលនាបង្រួមចេញយឺតៗ", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_opacity_50", StudioToolCategory.KEYFRAMES, "Clip Opacity 50%", "ភាពថ្លាឈុត 50%", "Set selected clip to 50% translucent ghost blend", "កំណត់ភាពថ្លាឈុត 50%", EditorBottomSheetType.ANIMATION),
        StudioToolDefinition("kf_opacity_100", StudioToolCategory.KEYFRAMES, "Reset Opacity 100%", "ភាពថ្លាឈុត 100%", "Restore selected clip to full 100% opacity", "កំណត់ភាពថ្លាឈុតទៅ 100% វិញ", EditorBottomSheetType.ANIMATION),

        // =====================================================================
        // 11. OVERLAY, MASKS, SHAPES & DRAWING (12 tools)
        // =====================================================================
        StudioToolDefinition("ovl_add_pip", StudioToolCategory.OVERLAY, "Add PIP Overlay", "បន្ថែមផ្ទាំងត្រួត PIP", "Import photo or video onto the Picture-in-Picture lane", "បន្ថែមវីដេអូ ឬរូបភាពត្រួតពីលើ", EditorBottomSheetType.OVERLAY, requiresOverlayPick = true),
        StudioToolDefinition("ovl_mask_circle", StudioToolCategory.OVERLAY, "Circle Mask", "ម៉ាស់រង្វង់", "Crop overlay or clip into a crisp circular badge", "កាត់ឈុតជារូបរង្វង់", EditorBottomSheetType.OVERLAY),
        StudioToolDefinition("ovl_mask_rect", StudioToolCategory.OVERLAY, "Rectangle Mask", "ម៉ាស់ចតុកោណ", "Crop overlay or clip into rounded rectangle mask", "កាត់ឈុតជារូបចតុកោណ", EditorBottomSheetType.OVERLAY),
        StudioToolDefinition("ovl_mask_clear", StudioToolCategory.OVERLAY, "Clear Mask", "លុបម៉ាស់", "Remove active mask shape from selected clip", "ដកម៉ាស់ចេញពីឈុត", EditorBottomSheetType.OVERLAY),
        StudioToolDefinition("ovl_bg_gradient", StudioToolCategory.OVERLAY, "Gradient Backdrop", "ផ្ទៃក្រោយ Gradient", "Set warm cinematic gradient canvas backdrop", "ប្តូរផ្ទៃក្រោយជា Gradient", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("ovl_bg_solid", StudioToolCategory.OVERLAY, "Obsidian Backdrop", "ផ្ទៃក្រោយខ្មៅដិត", "Set pure matte obsidian #0E0E10 canvas backdrop", "ប្តូរផ្ទៃក្រោយជាពណ៌ខ្មៅដិត", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("ovl_safe_guides", StudioToolCategory.OVERLAY, "Safe Area Guides", "ខ្សែជំនួយស៊ុម", "Toggle rule-of-thirds & social safe zone overlay", "បើក ឬបិទខ្សែជំនួយស៊ុម", EditorBottomSheetType.CANVAS),
        StudioToolDefinition("ovl_draw_pen", StudioToolCategory.OVERLAY, "Freehand Pen Mode", "គូរដៃលើវីដេអូ", "Enable direct finger drawing right on video preview", "បើកមុខងារគូរដោយផ្ទាល់លើផ្ទៃវីដេអូ", EditorBottomSheetType.STICKERS),
        StudioToolDefinition("ovl_shape_arrow", StudioToolCategory.OVERLAY, "Stamp Arrow Shape", "បន្ថែមសញ្ញាព្រួញ", "Place a bold vector callout arrow onto canvas", "បន្ថែមរូបសញ្ញាព្រួញលើវីដេអូ", EditorBottomSheetType.STICKERS),
        StudioToolDefinition("ovl_shape_star", StudioToolCategory.OVERLAY, "Stamp Star Shape", "បន្ថែមរូបផ្កាយ", "Place a crisp vector star highlight onto canvas", "បន្ថែមរូបផ្កាយលើវីដេអូ", EditorBottomSheetType.STICKERS),
        StudioToolDefinition("ovl_shape_circle", StudioToolCategory.OVERLAY, "Stamp Circle Callout", "បន្ថែមរង្វង់គូស", "Place a vector circle callout onto canvas", "បន្ថែមរង្វង់គូសចំណាំលើវីដេអូ", EditorBottomSheetType.STICKERS),
        StudioToolDefinition("ovl_clear_drawings", StudioToolCategory.OVERLAY, "Clear Canvas Drawings", "លុបគំនូរទាំងអស់", "Erase all freehand strokes and shapes from canvas", "លុបគំនូរ និងរូបរាងទាំងអស់ពីវីដេអូ", EditorBottomSheetType.STICKERS)
    )

    val byId: Map<String, StudioToolDefinition> = allTools.associateBy { it.id }

    fun toolsForCategory(category: StudioToolCategory): List<StudioToolDefinition> =
        allTools.filter { it.category == category }
}
