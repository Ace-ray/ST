package com.sillytavern.android.tts.domain.repository

import com.sillytavern.android.tts.domain.model.TtsEngine
import kotlinx.coroutines.flow.Flow

interface TtsEngineRepository {
    fun getAvailableEngines(): Flow<List<TtsEngine>>
    suspend fun getEngineById(id: String): TtsEngine?
    suspend fun setSelectedEngine(engineId: String)
    suspend fun getSelectedEngine(): TtsEngine?
}