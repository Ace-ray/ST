package com.sillytavern.android.runner.domain.usecase

import com.sillytavern.android.runner.domain.model.Script
import com.sillytavern.android.runner.domain.repository.ScriptRepository
import kotlinx.coroutines.flow.Flow

class ManageScriptsUseCase(private val scriptRepository: ScriptRepository) {
    fun getAllScripts(): Flow<List<Script>> {
        return scriptRepository.getAllScripts()
    }

    suspend fun getScript(name: String): Script? {
        return scriptRepository.getScript(name)
    }

    suspend fun saveScript(script: Script) {
        scriptRepository.saveScript(script)
    }

    suspend fun deleteScript(name: String) {
        scriptRepository.deleteScript(name)
    }
}