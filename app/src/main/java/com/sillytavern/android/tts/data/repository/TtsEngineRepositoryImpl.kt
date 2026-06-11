package com.sillytavern.android.tts.data.repository

import com.sillytavern.android.tts.data.local.TtsSettings
import com.sillytavern.android.tts.domain.model.TtsEngine
import com.sillytavern.android.tts.domain.model.TtsEngineType
import com.sillytavern.android.tts.domain.repository.TtsEngineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class TtsEngineRepositoryImpl(
    private val ttsSettings: TtsSettings
) : TtsEngineRepository {

    private val builtInEngines = listOf(
        TtsEngine(
            id = "system",
            name = "系统TTS",
            type = TtsEngineType.SYSTEM
        ),
        TtsEngine(
            id = "online",
            name = "在线TTS",
            type = TtsEngineType.ONLINE
        )
    )

    override fun getAvailableEngines(): Flow<List<TtsEngine>> {
        return flowOf(builtInEngines)
    }

    override suspend fun getEngineById(id: String): TtsEngine? {
        return builtInEngines.find { it.id == id }
    }

    override suspend fun setSelectedEngine(engineId: String) {
        ttsSettings.setVoiceId(engineId)
    }

    override suspend fun getSelectedEngine(): TtsEngine? {
        val savedId = ttsSettings.voiceId.first()
        return savedId?.let { id -> builtInEngines.find { it.id == id } }
            ?: builtInEngines.firstOrNull()
    }
}
