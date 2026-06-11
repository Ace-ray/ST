package com.sillytavern.android.vn.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.vnDataStore: DataStore<Preferences> by preferencesDataStore(name = "vn_settings")

class VnSettings(private val context: Context) {
    companion object {
        private val DIALOGUE_BOX_OPACITY = floatPreferencesKey("dialogue_box_opacity")
        private val DIALOGUE_BOX_POSITION = stringPreferencesKey("dialogue_box_position")
        private val BGM_VOLUME = floatPreferencesKey("bgm_volume")
        private val SFX_VOLUME = floatPreferencesKey("sfx_volume")
    }

    val dialogueBoxOpacity: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[DIALOGUE_BOX_OPACITY] ?: 0.8f
    }

    val dialogueBoxPosition: Flow<String> = context.vnDataStore.data.map { preferences ->
        preferences[DIALOGUE_BOX_POSITION] ?: "bottom"
    }

    val bgmVolume: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[BGM_VOLUME] ?: 0.7f
    }

    val sfxVolume: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[SFX_VOLUME] ?: 1.0f
    }

    suspend fun setDialogueBoxOpacity(opacity: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[DIALOGUE_BOX_OPACITY] = opacity.coerceIn(0f, 1f)
        }
    }

    suspend fun setDialogueBoxPosition(position: String) {
        context.vnDataStore.edit { preferences ->
            preferences[DIALOGUE_BOX_POSITION] = position
        }
    }

    suspend fun setBgmVolume(volume: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[BGM_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[SFX_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }
}
