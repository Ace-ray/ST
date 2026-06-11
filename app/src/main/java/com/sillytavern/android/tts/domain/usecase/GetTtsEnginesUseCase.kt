package com.sillytavern.android.tts.domain.usecase

import com.sillytavern.android.tts.domain.model.TtsEngine
import com.sillytavern.android.tts.domain.repository.TtsEngineRepository
import kotlinx.coroutines.flow.Flow

class GetTtsEnginesUseCase(private val ttsEngineRepository: TtsEngineRepository) {
    operator fun invoke(): Flow<List<TtsEngine>> {
        return ttsEngineRepository.getAvailableEngines()
    }
}