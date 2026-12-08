package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "squrantwi_prefs")

data class UserPreferences(
    val defaultPlaybackSpeed: Float = 1.0f,
    val autoResumeLastPosition: Boolean = true,
    val keepScreenOn: Boolean = false,
    val confirmDeleteDownloads: Boolean = true,
    val lastPlayedAudioId: String? = null
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_SPEED = floatPreferencesKey("default_playback_speed")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume_last_position")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val CONFIRM_DELETE = booleanPreferencesKey("confirm_delete_downloads")
        val LAST_AUDIO_ID = stringPreferencesKey("last_played_audio_id")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            defaultPlaybackSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            autoResumeLastPosition = prefs[Keys.AUTO_RESUME] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            confirmDeleteDownloads = prefs[Keys.CONFIRM_DELETE] ?: true,
            lastPlayedAudioId = prefs[Keys.LAST_AUDIO_ID]
        )
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setAutoResume(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_RESUME] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setConfirmDelete(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_DELETE] = enabled }
    }

    suspend fun setLastPlayedAudioId(audioId: String?) {
        context.dataStore.edit { prefs ->
            if (audioId == null) prefs.remove(Keys.LAST_AUDIO_ID)
            else prefs[Keys.LAST_AUDIO_ID] = audioId
        }
    }
}
