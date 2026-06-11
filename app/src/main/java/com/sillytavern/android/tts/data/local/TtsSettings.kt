package com.sillytavern.android.tts.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.ttsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tts_settings")

class TtsSettings(private val context: Context) {
    companion object {
        private val VOICE_ID = stringPreferencesKey("voice_id")
        private val SPEECH_RATE = floatPreferencesKey("speech_rate")
        private val PITCH = floatPreferencesKey("pitch")
    }

    val voiceId: Flow<String?> = context.ttsDataStore.data.map { preferences ->
        preferences[VOICE_ID]
    }

    val speechRate: Flow<Float> = context.ttsDataStore.data.map { preferences ->
        preferences[SPEECH_RATE] ?: 1.0f
    }

    val pitch: Flow<Float> = context.ttsDataStore.data.map { preferences ->
        preferences[PITCH] ?: 1.0f
    }

    suspend fun setVoiceId(voiceId: String) {
        context.ttsDataStore.edit { preferences ->
            preferences[VOICE_ID] = voiceId
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.ttsDataStore.edit { preferences ->
            preferences[SPEECH_RATE] = rate
        }
    }

    suspend fun setPitch(pitch: Float) {
        context.ttsDataStore.edit { preferences ->
            preferences[PITCH] = pitch
        }
    }
}
