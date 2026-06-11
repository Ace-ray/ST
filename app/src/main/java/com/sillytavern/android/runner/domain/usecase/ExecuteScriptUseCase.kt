package com.sillytavern.android.runner.domain.usecase

import com.sillytavern.android.runner.domain.repository.ScriptRepository

class ExecuteScriptUseCase(private val scriptRepository: ScriptRepository) {
    suspend operator fun invoke(
        scriptName: String,
        context: Map<String, Any> = emptyMap()
    ): Result<String> {
        return try {
            val result = scriptRepository.executeScript(scriptName, context)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}