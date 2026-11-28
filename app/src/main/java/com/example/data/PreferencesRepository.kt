package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.TimelineTrackDefaults
import com.example.model.TrackType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "auriscut_preferences")

data class AppPreferencesState(
    val isDarkTheme: Boolean = true,
    val isKhmerLocale: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val githubOwner: String = "MEYYYNASH",
    val githubRepo: String = "AurisCut",
    val lastCheckedTimeMs: Long = 0L,
    val lastKnownLatestVersion: String = "",
    val autosaveEnabled: Boolean = true,
    val hardwareAccelEnabled: Boolean = true,
    val defaultSocialPreset: String = "TikTok (9:16)",
    val timelineSidebarWidthDp: Float = TimelineTrackDefaults.SIDEBAR_DEFAULT_WIDTH_DP,
    val timelineTrackOrderCsv: String = "",
    val timelineTrackHeightsJson: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val KHMER_LOCALE = booleanPreferencesKey("khmer_locale")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val GITHUB_OWNER = stringPreferencesKey("github_owner")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
        val LAST_CHECKED_MS = longPreferencesKey("last_checked_ms")
        val LAST_KNOWN_LATEST = stringPreferencesKey("last_known_latest")
        val AUTOSAVE = booleanPreferencesKey("autosave_enabled")
        val HW_ACCEL = booleanPreferencesKey("hw_accel_enabled")
        val SOCIAL_PRESET = stringPreferencesKey("social_preset")
        val TIMELINE_SIDEBAR_WIDTH_DP = floatPreferencesKey("timeline_sidebar_width_dp")
        val TIMELINE_TRACK_ORDER_CSV = stringPreferencesKey("timeline_track_order_csv")
        val TIMELINE_TRACK_HEIGHTS_JSON = stringPreferencesKey("timeline_track_heights_json")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        AppPreferencesState(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            isKhmerLocale = prefs[Keys.KHMER_LOCALE] ?: false,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            githubOwner = prefs[Keys.GITHUB_OWNER] ?: "MEYYYNASH",
            githubRepo = prefs[Keys.GITHUB_REPO] ?: "AurisCut",
            lastCheckedTimeMs = prefs[Keys.LAST_CHECKED_MS] ?: 0L,
            lastKnownLatestVersion = prefs[Keys.LAST_KNOWN_LATEST] ?: "",
            autosaveEnabled = prefs[Keys.AUTOSAVE] ?: true,
            hardwareAccelEnabled = prefs[Keys.HW_ACCEL] ?: true,
            defaultSocialPreset = prefs[Keys.SOCIAL_PRESET] ?: "TikTok (9:16)",
            timelineSidebarWidthDp = (prefs[Keys.TIMELINE_SIDEBAR_WIDTH_DP]
                ?: TimelineTrackDefaults.SIDEBAR_DEFAULT_WIDTH_DP)
                .coerceIn(
                    TimelineTrackDefaults.SIDEBAR_MIN_WIDTH_DP,
                    TimelineTrackDefaults.SIDEBAR_MAX_WIDTH_DP
                ),
            timelineTrackOrderCsv = prefs[Keys.TIMELINE_TRACK_ORDER_CSV] ?: "",
            timelineTrackHeightsJson = prefs[Keys.TIMELINE_TRACK_HEIGHTS_JSON] ?: ""
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setKhmerLocale(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KHMER_LOCALE] = enabled }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setGitHubRepository(owner: String, repo: String) {
        context.dataStore.edit {
            it[Keys.GITHUB_OWNER] = owner.trim().ifEmpty { "MEYYYNASH" }
            it[Keys.GITHUB_REPO] = repo.trim().ifEmpty { "AurisCut" }
        }
    }

    suspend fun recordUpdateCheck(timestampMs: Long, latestVersion: String) {
        context.dataStore.edit {
            it[Keys.LAST_CHECKED_MS] = timestampMs
            if (latestVersion.isNotBlank()) {
                it[Keys.LAST_KNOWN_LATEST] = latestVersion
            }
        }
    }

    suspend fun setAutosave(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTOSAVE] = enabled }
    }

    suspend fun setHardwareAccel(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HW_ACCEL] = enabled }
    }

    suspend fun setDefaultSocialPreset(preset: String) {
        context.dataStore.edit { it[Keys.SOCIAL_PRESET] = preset }
    }

    suspend fun setTimelineSidebarWidthDp(widthDp: Float) {
        val safe = widthDp.coerceIn(
            TimelineTrackDefaults.SIDEBAR_MIN_WIDTH_DP,
            TimelineTrackDefaults.SIDEBAR_MAX_WIDTH_DP
        )
        context.dataStore.edit { it[Keys.TIMELINE_SIDEBAR_WIDTH_DP] = safe }
    }

    suspend fun setTimelineTrackOrder(order: List<TrackType>) {
        val normalized = (order + TimelineTrackDefaults.defaultOrder).distinct()
        context.dataStore.edit {
            it[Keys.TIMELINE_TRACK_ORDER_CSV] = normalized.joinToString(",") { track -> track.name }
        }
    }

    suspend fun setTimelineTrackHeights(heights: Map<TrackType, Float>) {
        val obj = JSONObject()
        heights.forEach { (track, h) ->
            obj.put(
                track.name,
                h.coerceIn(
                    TimelineTrackDefaults.TRACK_MIN_HEIGHT_DP,
                    TimelineTrackDefaults.TRACK_MAX_HEIGHT_DP
                ).toDouble()
            )
        }
        context.dataStore.edit { it[Keys.TIMELINE_TRACK_HEIGHTS_JSON] = obj.toString() }
    }

    companion object {
        fun parseTrackOrderCsv(csv: String): List<TrackType> {
            if (csv.isBlank()) return TimelineTrackDefaults.defaultOrder
            val parsed = csv.split(",")
                .mapNotNull { token ->
                    runCatching { TrackType.valueOf(token.trim()) }.getOrNull()
                }
            return (parsed + TimelineTrackDefaults.defaultOrder).distinct()
        }

        fun parseTrackHeightsJson(json: String): Map<TrackType, Float> {
            if (json.isBlank()) return emptyMap()
            return try {
                val obj = JSONObject(json)
                val map = mutableMapOf<TrackType, Float>()
                for (track in TimelineTrackDefaults.defaultOrder) {
                    if (obj.has(track.name)) {
                        val h = obj.optDouble(
                            track.name,
                            TimelineTrackDefaults.defaultHeightDp(track).toDouble()
                        ).toFloat()
                        map[track] = h.coerceIn(
                            TimelineTrackDefaults.TRACK_MIN_HEIGHT_DP,
                            TimelineTrackDefaults.TRACK_MAX_HEIGHT_DP
                        )
                    }
                }
                map
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }
}
