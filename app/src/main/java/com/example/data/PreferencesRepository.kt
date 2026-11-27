package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auriscut_preferences")

data class AppPreferencesState(
    val isDarkTheme: Boolean = true,
    val isKhmerLocale: Boolean = false,
    val autoCheckUpdates: Boolean = false,
    val githubOwner: String = "auriscut-studio",
    val githubRepo: String = "auriscut-android",
    val lastCheckedTimeMs: Long = 0L,
    val lastKnownLatestVersion: String = "",
    val autosaveEnabled: Boolean = true,
    val hardwareAccelEnabled: Boolean = true,
    val defaultSocialPreset: String = "TikTok (9:16)"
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
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        AppPreferencesState(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            isKhmerLocale = prefs[Keys.KHMER_LOCALE] ?: false,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: false,
            githubOwner = prefs[Keys.GITHUB_OWNER] ?: "auriscut-studio",
            githubRepo = prefs[Keys.GITHUB_REPO] ?: "auriscut-android",
            lastCheckedTimeMs = prefs[Keys.LAST_CHECKED_MS] ?: 0L,
            lastKnownLatestVersion = prefs[Keys.LAST_KNOWN_LATEST] ?: "",
            autosaveEnabled = prefs[Keys.AUTOSAVE] ?: true,
            hardwareAccelEnabled = prefs[Keys.HW_ACCEL] ?: true,
            defaultSocialPreset = prefs[Keys.SOCIAL_PRESET] ?: "TikTok (9:16)"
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
            it[Keys.GITHUB_OWNER] = owner.trim().ifEmpty { "auriscut-studio" }
            it[Keys.GITHUB_REPO] = repo.trim().ifEmpty { "auriscut-android" }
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
}
