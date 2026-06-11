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

internal val Context.ttsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tts_settings")

class TtsSettings(private val context: Context) {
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
        val clamped = rate.coerceIn(MIN_SPEECH_RATE, MAX_SPEECH_RATE)
        context.ttsDataStore.edit { preferences ->
            preferences[SPEECH_RATE] = clamped
        }
    }

    suspend fun setPitch(pitch: Float) {
        val clamped = pitch.coerceIn(MIN_PITCH, MAX_PITCH)
        context.ttsDataStore.edit { preferences ->
            preferences[PITCH] = clamped
        }
    }

    companion object {
        private val VOICE_ID = stringPreferencesKey("voice_id")
        private val SPEECH_RATE = floatPreferencesKey("speech_rate")
        private val PITCH = floatPreferencesKey("pitch")

        const val MIN_SPEECH_RATE = 0.25f
        const val MAX_SPEECH_RATE = 4.0f
        const val MIN_PITCH = 0.25f
        const val MAX_PITCH = 4.0f
    }
}
