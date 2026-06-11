package com.sillytavern.android.runner.domain.repository

import com.sillytavern.android.runner.domain.model.Script
import kotlinx.coroutines.flow.Flow

interface ScriptRepository {
    fun getAllScripts(): Flow<List<Script>>
    suspend fun getScript(name: String): Script?
    suspend fun saveScript(script: Script)
    suspend fun deleteScript(name: String)
    suspend fun executeScript(name: String, context: Map<String, Any>): String
}